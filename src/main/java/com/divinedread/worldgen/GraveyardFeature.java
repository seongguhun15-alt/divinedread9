package com.divinedread.worldgen;

import com.divinedread.DivineDread;
import com.divinedread.block.CrucifixBlock;
import com.divinedread.block.StoneCrossBlock;
import com.divinedread.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

/**
 * Кладбище в обычном мире: маленькое, большое или гигантское.
 * Каждая могила: надгробие, два блока могильной земли, под ними гроб (сундук) со своим лутом.
 * Чтобы достать лут, могилу нужно раскопать.
 */
public class GraveyardFeature extends Feature<NoneFeatureConfiguration> {
    public enum Size {
        SMALL(4, 1, 2), LARGE(9, 4, 8), GIANT(18, 10, 16);

        final int radius;
        final int minGraves;
        final int maxGraves;

        Size(int radius, int minGraves, int maxGraves) {
            this.radius = radius;
            this.minGraves = minGraves;
            this.maxGraves = maxGraves;
        }
    }

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private final Size size;

    public GraveyardFeature(Codec<NoneFeatureConfiguration> codec, Size size) {
        super(codec);
        this.size = size;
    }

    private ResourceLocation graveLoot() {
        return DivineDread.id("chests/graves/" + size.name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int cx = (context.origin().getX() & ~15) + 8;
        int cz = (context.origin().getZ() & ~15) + 8;
        int r = size.radius;

        // Ровная ли земля и не вода ли под ногами
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        List<Integer> heights = new ArrayList<>();
        for (int x = -r; x <= r; x += 2) {
            for (int z = -r; z <= r; z += 2) {
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + x, cz + z);
                BlockPos below = new BlockPos(cx + x, y - 1, cz + z);
                if (!level.getFluidState(below).isEmpty() || level.getFluidState(below).is(Fluids.WATER)) {
                    return false;
                }
                min = Math.min(min, y);
                max = Math.max(max, y);
                heights.add(y);
            }
        }
        if (max - min > 6 + r / 3) {
            return false;
        }
        heights.sort(Integer::compareTo);
        int ground = heights.get(heights.size() / 2) - 1; // уровень травы

        // Выровнять площадку: снизу земля, сверху воздух
        for (int x = -r - 1; x <= r + 1; x++) {
            for (int z = -r - 1; z <= r + 1; z++) {
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(cx + x, ground, cz + z);
                set(level, pos, Blocks.GRASS_BLOCK.defaultBlockState());
                for (int y = ground - 1; y > ground - 5; y--) {
                    pos.setY(y);
                    if (level.getBlockState(pos).isAir() || !level.getFluidState(pos).isEmpty()) {
                        set(level, pos, Blocks.DIRT.defaultBlockState());
                    }
                }
                for (int y = ground + 1; y < ground + 9; y++) {
                    pos.setY(y);
                    set(level, pos, Blocks.AIR.defaultBlockState());
                }
                if (random.nextInt(5) == 0) {
                    set(level, new BlockPos(cx + x, ground, cz + z),
                            (random.nextBoolean() ? Blocks.COARSE_DIRT : Blocks.PODZOL).defaultBlockState());
                }
            }
        }

        List<BlockPos> connect = new ArrayList<>();
        fence(level, random, cx, cz, ground, connect);

        // Могилы рядами
        int count = size.minGraves + random.nextInt(size.maxGraves - size.minGraves + 1);
        int placed = 0;
        int spacingX = size == Size.SMALL ? 3 : 3;
        int spacingZ = 4;
        int inner = r - 2;
        outer:
        for (int z = -inner + 1; z <= inner - 3; z += spacingZ) {
            for (int x = -inner + 1; x <= inner - 1; x += spacingX) {
                if (placed >= count) {
                    break outer;
                }
                if (size == Size.GIANT && Math.abs(x) <= 4 && Math.abs(z) <= 4) {
                    continue; // место под склеп
                }
                if (size != Size.SMALL && random.nextInt(5) == 0) {
                    continue; // пропуски в рядах
                }
                grave(level, random, cx + x, ground, cz + z);
                placed++;
            }
        }
        if (placed == 0) {
            grave(level, random, cx, ground, cz - 1);
        }

        // Детали
        if (size == Size.SMALL) {
            lantern(level, cx + r - 1, ground, cz - r + 1, connect);
        } else {
            for (int[] c : new int[][]{{-r, -r}, {r, -r}, {-r, r}, {r, r}}) {
                lantern(level, cx + c[0], ground, cz + c[1], connect);
            }
            crucifix(level, cx, ground + 1, cz + r - 2);
            deadTree(level, random, cx - r + 2, ground, cz + r - 3);
        }
        if (size == Size.GIANT) {
            crypt(level, random, cx, ground, cz, connect);
            for (int z = -r; z <= -5; z++) { // дорожка к склепу
                set(level, new BlockPos(cx, ground, cz + z), Blocks.GRAVEL.defaultBlockState());
            }
        }

        for (BlockPos pos : connect) {
            BlockState state = level.getBlockState(pos);
            BlockState updated = Block.updateFromNeighbourShapes(state, level, pos);
            if (updated != state) {
                set(level, pos, updated);
            }
        }
        return true;
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, FLAGS);
    }

    private void fence(WorldGenLevel level, RandomSource random, int cx, int cz, int ground, List<BlockPos> connect) {
        int r = size.radius;
        BlockState wall = size == Size.GIANT ? Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState()
                : Blocks.DARK_OAK_FENCE.defaultBlockState();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (Math.abs(x) != r && Math.abs(z) != r) {
                    continue;
                }
                if (random.nextInt(size == Size.SMALL ? 3 : 8) == 0) {
                    continue; // забор местами обвалился
                }
                BlockPos pos = new BlockPos(cx + x, ground + 1, cz + z);
                if (z == -r && x == 0) {
                    set(level, pos, Blocks.DARK_OAK_FENCE_GATE.defaultBlockState()
                            .setValue(FenceGateBlock.FACING, Direction.NORTH).setValue(FenceGateBlock.OPEN, true));
                } else if (z == -r && Math.abs(x) == 1 && size != Size.SMALL) {
                    set(level, pos, Blocks.STONE_BRICKS.defaultBlockState()); // столбы ворот
                    set(level, pos.above(), Blocks.STONE_BRICK_WALL.defaultBlockState());
                    connect.add(pos.above());
                    continue;
                } else {
                    set(level, pos, wall);
                }
                connect.add(pos);
            }
        }
    }

    private void grave(WorldGenLevel level, RandomSource random, int x, int ground, int z) {
        BlockPos head = new BlockPos(x, ground + 1, z);
        Block cross = switch (random.nextInt(5)) {
            case 0 -> ModBlocks.RUSTED_STONE_CROSS.get();
            case 1 -> ModBlocks.BLOODY_STONE_CROSS.get();
            case 2 -> Blocks.COBBLESTONE_WALL;
            default -> ModBlocks.STONE_CROSS.get();
        };
        BlockState stone = cross instanceof StoneCrossBlock
                ? cross.defaultBlockState().setValue(StoneCrossBlock.FACING, Direction.SOUTH)
                : cross.defaultBlockState();
        set(level, head, stone);
        set(level, head.below(), Blocks.STONE_BRICKS.defaultBlockState());
        // Могильная земля, под ней земля и гроб
        for (int i = 1; i <= 2; i++) {
            set(level, new BlockPos(x, ground, z + i), ModBlocks.GRAVE_SOIL.get().defaultBlockState());
            set(level, new BlockPos(x, ground - 1, z + i), Blocks.DIRT.defaultBlockState());
        }
        BlockPos coffin = new BlockPos(x, ground - 2, z + 1);
        set(level, coffin, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        RandomizableContainerBlockEntity.setLootTable(level, random, coffin, graveLoot());
        set(level, coffin.south(), Blocks.BONE_BLOCK.defaultBlockState());
        if (random.nextInt(3) == 0) {
            set(level, new BlockPos(x + 1, ground + 1, z), Blocks.CANDLE.defaultBlockState()
                    .setValue(BlockStateProperties.CANDLES, 1 + random.nextInt(3))
                    .setValue(BlockStateProperties.LIT, false));
        } else if (random.nextInt(3) == 0) {
            set(level, new BlockPos(x - 1, ground + 1, z + 1), Blocks.WITHER_ROSE.defaultBlockState());
        }
    }

    private static void lantern(WorldGenLevel level, int x, int ground, int z, List<BlockPos> connect) {
        BlockPos base = new BlockPos(x, ground + 1, z);
        set(level, base, Blocks.DARK_OAK_FENCE.defaultBlockState());
        set(level, base.above(), Blocks.DARK_OAK_FENCE.defaultBlockState());
        set(level, base.above(2), Blocks.SOUL_LANTERN.defaultBlockState());
        connect.add(base);
        connect.add(base.above());
    }

    private static void crucifix(WorldGenLevel level, int x, int y, int z) {
        BlockState base = ModBlocks.CRUCIFIX.get().defaultBlockState().setValue(CrucifixBlock.FACING, Direction.NORTH);
        set(level, new BlockPos(x, y, z), base.setValue(CrucifixBlock.PART, CrucifixBlock.Part.BOTTOM));
        set(level, new BlockPos(x, y + 1, z), base.setValue(CrucifixBlock.PART, CrucifixBlock.Part.MIDDLE));
        set(level, new BlockPos(x, y + 2, z), base.setValue(CrucifixBlock.PART, CrucifixBlock.Part.TOP));
    }

    private static void deadTree(WorldGenLevel level, RandomSource random, int x, int ground, int z) {
        int h = 4 + random.nextInt(3);
        for (int y = 1; y <= h; y++) {
            set(level, new BlockPos(x, ground + y, z), Blocks.DARK_OAK_LOG.defaultBlockState());
        }
        set(level, new BlockPos(x + 1, ground + h - 1, z), Blocks.DARK_OAK_LOG.defaultBlockState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        set(level, new BlockPos(x - 1, ground + h, z), Blocks.DARK_OAK_LOG.defaultBlockState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        set(level, new BlockPos(x + 1, ground + h - 2, z), Blocks.CHAIN.defaultBlockState());
    }

    /** Склеп гигантского кладбища: каменный домик, внутри люк в крипту с саркофагом. */
    private void crypt(WorldGenLevel level, RandomSource random, int cx, int ground, int cz, List<BlockPos> connect) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = 0; y <= 6; y++) {
                    boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
                    BlockPos pos = new BlockPos(cx + x, ground + y, cz + z);
                    if (y == 0) {
                        set(level, pos, Blocks.POLISHED_ANDESITE.defaultBlockState());
                    } else if (y == 6 || (y == 5 && wall)) {
                        set(level, pos, (random.nextInt(4) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS)
                                .defaultBlockState());
                    } else if (wall) {
                        set(level, pos, (random.nextInt(3) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS)
                                .defaultBlockState());
                    } else {
                        set(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        // Вход
        for (int y = 1; y <= 3; y++) {
            set(level, new BlockPos(cx, ground + y, cz - 3), Blocks.AIR.defaultBlockState());
        }
        set(level, new BlockPos(cx, ground + 7, cz), Blocks.STONE_BRICKS.defaultBlockState());
        crucifixSmall(level, cx, ground + 8, cz);
        // Крипта под полом: 5x5, лестница вниз, саркофаг
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -5; y <= -1; y++) {
                    BlockPos pos = new BlockPos(cx + x, ground + y, cz + z);
                    boolean shell = y == -5 || y == -1;
                    set(level, pos, shell ? Blocks.DEEPSLATE_TILES.defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int y = -4; y <= 0; y++) {
            set(level, new BlockPos(cx + 2, ground + y, cz - 2), Blocks.LADDER.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
            set(level, new BlockPos(cx + 3, ground + y, cz - 2), Blocks.STONE_BRICKS.defaultBlockState());
        }
        BlockPos coffin = new BlockPos(cx, ground - 4, cz + 1);
        set(level, coffin, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        RandomizableContainerBlockEntity.setLootTable(level, random, coffin, DivineDread.id("chests/graves/crypt"));
        set(level, coffin.west(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        set(level, coffin.east(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        set(level, new BlockPos(cx - 2, ground - 4, cz - 2), ModBlocks.RELIC_CANDLE.get().defaultBlockState());
        set(level, new BlockPos(cx - 2, ground - 4, cz + 2), ModBlocks.RELIC_CANDLE.get().defaultBlockState());
        set(level, new BlockPos(cx + 1, ground - 4, cz + 2), Blocks.SKELETON_SKULL.defaultBlockState()
                .setValue(BlockStateProperties.ROTATION_16, RotationSegment.convertToSegment(Direction.NORTH)));
        set(level, new BlockPos(cx, ground + 1, cz + 2), ModBlocks.ALTAR.get().defaultBlockState());
    }

    private static void crucifixSmall(WorldGenLevel level, int x, int y, int z) {
        set(level, new BlockPos(x, y, z), ModBlocks.STONE_CROSS.get().defaultBlockState()
                .setValue(StoneCrossBlock.FACING, Direction.NORTH));
    }
}
