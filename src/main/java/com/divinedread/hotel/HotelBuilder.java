package com.divinedread.hotel;

import com.divinedread.block.WardrobeBlock;
import com.divinedread.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.List;

/**
 * Forever Hotel. Лобби с ресепшеном, пятью пьедесталами и запертой дверью; три длинных коридора
 * с номерами по обе стороны, соединённые по краям. Обои, узорный ковёр, тусклые лампы, половина перегорела.
 */
public final class HotelBuilder {
    public static final int FLOOR_Y = 40;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int HALF_X = 46;
    private static final int HALF_Z = 30;
    private static final int[] CORRIDORS_Z = {-20, 0, 20};

    public record Result(BlockPos spawn, BlockPos exit, List<BlockPos> pedestals, BlockPos baristaSpawn) {}

    private final ServerLevel level;
    private final RandomSource random;
    private final int ox;
    private final int oz;

    private HotelBuilder(ServerLevel level, RandomSource random, int ox, int oz) {
        this.level = level;
        this.random = random;
        this.ox = ox;
        this.oz = oz;
    }

    public static Result build(ServerLevel level, BlockPos origin, RandomSource random) {
        return new HotelBuilder(level, random, origin.getX(), origin.getZ()).build();
    }

    private void set(int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(ox + x, FLOOR_Y + y, oz + z), state, FLAGS);
    }

    private void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    private void box(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    set(x, y, z, state);
                }
            }
        }
    }

    private BlockState wall() {
        return (random.nextInt(9) == 0 ? ModBlocks.HOTEL_WALLPAPER_TORN : ModBlocks.HOTEL_WALLPAPER).get()
                .defaultBlockState();
    }

    private Result build() {
        // Оболочка: пол-ковёр, стены-обои, потолок
        for (int x = -HALF_X; x <= HALF_X; x++) {
            for (int z = -HALF_Z; z <= HALF_Z; z++) {
                set(x, 0, z, ModBlocks.HOTEL_CARPET.get());
                for (int y = 1; y <= 4; y++) {
                    set(x, y, z, wall());
                }
                set(x, 5, z, Blocks.DARK_OAK_PLANKS);
            }
        }
        // Коридоры (ширина 3, высота 4)
        for (int cz : CORRIDORS_Z) {
            corridor(-41, cz - 1, 41, cz + 1);
        }
        for (int cx : new int[]{-40, 0, 40}) {
            corridor(cx - 1, -21, cx + 1, 21);
        }
        // Номера вдоль коридоров
        List<BlockPos> rooms = new ArrayList<>();
        for (int cz : CORRIDORS_Z) {
            for (int x0 = -38; x0 <= 32; x0 += 6) {
                for (int side = -1; side <= 1; side += 2) {
                    if (Math.abs(x0 + 3) <= 2) {
                        continue; // центральный коридор
                    }
                    if (cz == 0 && x0 + 6 >= -12 && x0 <= 12) {
                        continue; // лобби
                    }
                    rooms.add(room(x0, cz, side));
                }
            }
        }
        // Лобби
        lobby();
        // Тусклые лампы в потолке коридоров, половина перегорела
        for (int cz : CORRIDORS_Z) {
            for (int x = -40; x <= 40; x += 8) {
                lamp(x, cz);
            }
        }
        for (int cx : new int[]{-40, 40}) {
            for (int z = -16; z <= 16; z += 8) {
                lamp(cx, z);
            }
        }
        // Несколько звоночков уже лежат в номерах
        for (int i = 0; i < 4 && !rooms.isEmpty(); i++) {
            BlockPos r = rooms.get(random.nextInt(rooms.size()));
            set(r.getX(), 1, r.getZ(), ModBlocks.SERVICE_BELL.get());
        }

        List<BlockPos> pedestals = new ArrayList<>();
        for (int i = -2; i <= 2; i++) {
            pedestals.add(new BlockPos(ox + i * 2, FLOOR_Y + 1, oz + 6));
        }
        return new Result(new BlockPos(ox, FLOOR_Y + 1, oz + 1), new BlockPos(ox, FLOOR_Y + 1, oz + 8),
                pedestals, new BlockPos(ox + 2, FLOOR_Y + 1, oz - 6)); // за стойкой ресепшена
    }

    private void corridor(int x1, int z1, int x2, int z2) {
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                for (int y = 1; y <= 4; y++) {
                    set(x, y, z, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private void lamp(int x, int z) {
        boolean lit = random.nextInt(10) < 5;
        set(x, 5, z, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, lit));
    }

    /** Номер: 5 x 6 внутри, дверной проём в коридор. Возвращает точку в середине номера. */
    private BlockPos room(int x0, int cz, int side) {
        int zDoor = cz + side * 2;
        int zNear = cz + side * 3;
        int zFar = cz + side * 8;
        for (int x = x0 + 1; x <= x0 + 5; x++) {
            for (int z = Math.min(zNear, zFar); z <= Math.max(zNear, zFar); z++) {
                for (int y = 1; y <= 4; y++) {
                    set(x, y, z, Blocks.AIR.defaultBlockState());
                }
                set(x, 0, z, random.nextInt(4) == 0 ? Blocks.BROWN_CARPET.defaultBlockState()
                        : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
        // дверной проём с открытой дверью
        Direction toRoom = side > 0 ? Direction.SOUTH : Direction.NORTH;
        set(x0 + 3, 1, zDoor, Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, toRoom)
                .setValue(BlockStateProperties.OPEN, true)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        set(x0 + 3, 2, zDoor, Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, toRoom)
                .setValue(BlockStateProperties.OPEN, true)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));

        boolean trashed = random.nextInt(5) == 0;
        // кровать изголовьем к дальней стене
        Direction bedFacing = side > 0 ? Direction.SOUTH : Direction.NORTH;
        Block bed = trashed ? Blocks.RED_BED : random.nextBoolean() ? Blocks.WHITE_BED : Blocks.LIGHT_GRAY_BED;
        set(x0 + 2, 1, zFar - side, bed.defaultBlockState().setValue(BedBlock.FACING, bedFacing)
                .setValue(BedBlock.PART, BedPart.FOOT));
        set(x0 + 2, 1, zFar, bed.defaultBlockState().setValue(BedBlock.FACING, bedFacing)
                .setValue(BedBlock.PART, BedPart.HEAD));
        // тумбочка с лампой
        set(x0 + 1, 1, zFar, Blocks.BARREL);
        if (random.nextInt(3) != 0) { // в тумбочке - вещи постояльцев
            net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.setLootTable(level, random,
                    new BlockPos(ox + x0 + 1, FLOOR_Y + 1, oz + zFar), com.divinedread.DivineDread.id("chests/hotel/room"));
        }
        set(x0 + 1, 2, zFar, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, false));
        if (!trashed && random.nextBoolean()) {
            // шкаф в углу - в нём можно спрятаться от Баристы
            BlockState w = ModBlocks.WARDROBE.get().defaultBlockState()
                    .setValue(WardrobeBlock.FACING, Direction.WEST).setValue(WardrobeBlock.OPEN, true);
            set(x0 + 5, 1, zFar, w.setValue(WardrobeBlock.HALF, DoubleBlockHalf.LOWER));
            set(x0 + 5, 2, zFar, w.setValue(WardrobeBlock.HALF, DoubleBlockHalf.UPPER));
        } else {
            set(x0 + 5, 1, zFar, Blocks.WATER_CAULDRON.defaultBlockState()
                    .setValue(BlockStateProperties.LEVEL_CAULDRON, 1 + random.nextInt(3)));
        }
        // кресло и «окно» в ночь
        set(x0 + 5, 1, zNear + side, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.HALF, Half.BOTTOM));
        set(x0 + 3, 2, zFar + side, Blocks.BLACK_STAINED_GLASS.defaultBlockState());
        set(x0 + 3, 3, zFar + side, Blocks.BLACK_STAINED_GLASS.defaultBlockState());
        if (trashed) {
            set(x0 + 4, 1, zNear + side * 2, ModBlocks.BLOOD_SPLATTER.get().defaultBlockState());
            set(x0 + 1, 4, zNear, Blocks.COBWEB);
            set(x0 + 4, 4, zFar, Blocks.COBWEB);
        } else if (random.nextInt(3) == 0) {
            set(x0 + 4, 1, zFar, Blocks.FLOWER_POT);
        }
        return new BlockPos(x0 + 3, 0, cz + side * 5);
    }

    private void lobby() {
        // зал 21 x 15, шахматный пол
        for (int x = -10; x <= 10; x++) {
            for (int z = -7; z <= 7; z++) {
                for (int y = 1; y <= 4; y++) {
                    set(x, y, z, Blocks.AIR.defaultBlockState());
                }
                set(x, 0, z, ((x + z) & 1) == 0 ? Blocks.BLACK_CONCRETE.defaultBlockState()
                        : Blocks.WHITE_CONCRETE.defaultBlockState());
            }
        }
        // колонны
        for (int[] c : new int[][]{{-9, -6}, {9, -6}, {-9, 6}, {9, 6}}) {
            box(c[0], 1, c[1], c[0], 4, c[1], Blocks.QUARTZ_PILLAR.defaultBlockState());
        }
        // ресепшен у северной стены
        for (int x = -4; x <= 4; x++) {
            set(x, 1, -5, Blocks.DARK_OAK_PLANKS);
            set(x, 2, -5, Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        }
        set(-2, 3, -5, ModBlocks.SERVICE_BELL.get().defaultBlockState()); // звоночек на стойке - только для вида
        set(3, 3, -5, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        for (int x = -3; x <= 3; x += 2) {
            set(x, 3, -7, Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        }
        set(0, 1, -7, Blocks.DARK_OAK_LOG); // старые часы
        set(0, 2, -7, Blocks.NOTE_BLOCK);
        set(0, 3, -7, Blocks.DARK_OAK_LOG);
        // диваны вдоль стен
        for (int z = -3; z <= 3; z++) {
            if (z == 0) {
                continue;
            }
            set(-9, 1, z, Blocks.RED_WOOL.defaultBlockState());
            set(-8, 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST)
                    .setValue(StairBlock.HALF, Half.BOTTOM));
            set(9, 1, z, Blocks.RED_WOOL.defaultBlockState());
            set(8, 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)
                    .setValue(StairBlock.HALF, Half.BOTTOM));
        }
        set(-9, 1, -5, Blocks.POTTED_FERN.defaultBlockState());
        set(9, 1, -5, Blocks.POTTED_DEAD_BUSH.defaultBlockState());
        // люстра
        set(0, 4, 0, Blocks.CHAIN);
        set(0, 3, 0, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        set(-1, 3, 0, Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        set(1, 3, 0, Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        // запертая дверь-выход в южной стене и пять пьедесталов перед ней
        box(-2, 1, 8, 2, 4, 8, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        set(0, 1, 8, ModBlocks.HOTEL_EXIT.get());
        set(0, 2, 8, ModBlocks.HOTEL_EXIT.get());
        set(-1, 3, 8, Blocks.GILDED_BLACKSTONE);
        set(1, 3, 8, Blocks.GILDED_BLACKSTONE);
        for (int i = -2; i <= 2; i++) {
            set(i * 2, 1, 6, ModBlocks.BELL_PEDESTAL.get());
        }
        // проходы из лобби в боковые коридоры
        for (int z = -1; z <= 1; z++) {
            for (int y = 1; y <= 3; y++) {
                set(-10, y, z, Blocks.AIR.defaultBlockState());
                set(10, y, z, Blocks.AIR.defaultBlockState());
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) {
                set(x, y, -8, Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static BlockState face(Block block, Direction facing) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
    }
}
