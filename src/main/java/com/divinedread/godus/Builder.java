package com.divinedread.godus;

import com.divinedread.block.DecalBlock;
import com.divinedread.block.GlyphBlock;
import com.divinedread.block.StoneCrossBlock;
import com.divinedread.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Ставит блоки в локальных координатах постройки с поворотом.
 * Локально «перед» постройки смотрит на -Z (север), y = 0 - слой травы, y = 1 - первый слой воздуха.
 */
final class Builder {
    /** Отправить клиентам, но не трогать соседей (вода не течёт, ничего не осыпается). */
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    final ServerLevel level;
    final RandomSource random;
    private final int ox;
    private final int oy;
    private final int oz;
    private final Rotation rotation;
    private final List<BlockPos> connectables = new ArrayList<>();

    Builder(ServerLevel level, RandomSource random, int ox, int oy, int oz, Rotation rotation) {
        this.level = level;
        this.random = random;
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        this.rotation = rotation;
    }

    BlockPos at(int x, int y, int z) {
        int wx;
        int wz;
        switch (rotation) {
            case CLOCKWISE_90 -> { wx = -z; wz = x; }
            case CLOCKWISE_180 -> { wx = -x; wz = -z; }
            case COUNTERCLOCKWISE_90 -> { wx = z; wz = -x; }
            default -> { wx = x; wz = z; }
        }
        return new BlockPos(ox + wx, oy + y, oz + wz);
    }

    Direction dir(Direction local) {
        return rotation.rotate(local);
    }

    void set(int x, int y, int z, BlockState state) {
        BlockPos pos = at(x, y, z);
        BlockState placed = state.rotate(rotation);
        level.setBlock(pos, placed, FLAGS);
        Block block = placed.getBlock();
        if (block instanceof CrossCollisionBlock || block instanceof WallBlock
                || block instanceof net.minecraft.world.level.block.FenceGateBlock) {
            connectables.add(pos);
        }
    }

    void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    set(x, y, z, state);
                }
            }
        }
    }

    void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        fill(x1, y1, z1, x2, y2, z2, block.defaultBlockState());
    }

    /** Заполнить случайным блоком из списка. */
    void fillMix(int x1, int y1, int z1, int x2, int y2, int z2, Block... blocks) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    set(x, y, z, pick(blocks));
                }
            }
        }
    }

    Block pick(Block... blocks) {
        return blocks[random.nextInt(blocks.length)];
    }

    void air(int x1, int y1, int z1, int x2, int y2, int z2) {
        fill(x1, y1, z1, x2, y2, z2, Blocks.AIR);
    }

    /** Убрать деревья и выровнять траву под постройкой и вокруг неё. */
    void clearSite(int x1, int z1, int x2, int z2, int height) {
        air(x1, 1, z1, x2, height, z2);
        fill(x1, 0, z1, x2, 0, z2, Blocks.GRASS_BLOCK);
    }

    // ------------------------------------------------------------------ готовые элементы

    void chest(int x, int y, int z, Direction facing, ResourceLocation lootTable, boolean waterlogged,
               ItemStack... extras) {
        set(x, y, z, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, facing)
                .setValue(ChestBlock.TYPE, ChestType.SINGLE)
                .setValue(ChestBlock.WATERLOGGED, waterlogged));
        BlockEntity be = level.getBlockEntity(at(x, y, z));
        if (be instanceof RandomizableContainerBlockEntity container) {
            int slot = random.nextInt(9);
            for (ItemStack extra : extras) {
                container.setItem(slot, extra);
                slot = (slot + 7) % container.getContainerSize();
            }
            container.setLootTable(lootTable, random.nextLong());
        }
    }

    @Nullable
    BlockEntity blockEntity(int x, int y, int z) {
        return level.getBlockEntity(at(x, y, z));
    }

    /** Табличка на стене. facing - куда смотрит лицевая сторона (локально). */
    void wallSign(int x, int y, int z, Direction facing, Component... lines) {
        set(x, y, z, Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, facing));
        writeSign(x, y, z, lines);
    }

    /** Отдельно стоящая табличка. facing - куда смотрит лицевая сторона (локально). */
    void standingSign(int x, int y, int z, Direction facing, Component... lines) {
        set(x, y, z, Blocks.DARK_OAK_SIGN.defaultBlockState()
                .setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(facing)));
        writeSign(x, y, z, lines);
    }

    private void writeSign(int x, int y, int z, Component... lines) {
        BlockPos pos = at(x, y, z);
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = new SignText().setColor(DyeColor.LIGHT_GRAY).setHasGlowingText(true);
            for (int i = 0; i < Math.min(4, lines.length); i++) {
                text = text.setMessage(i, lines[i]);
            }
            sign.setText(text, true);
            sign.setWaxed(true);
            sign.setChanged();
            level.sendBlockUpdated(pos, sign.getBlockState(), sign.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    void lectern(int x, int y, int z, Direction facing, ItemStack book) {
        set(x, y, z, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, facing));
        BlockPos pos = at(x, y, z);
        LecternBlock.tryPlaceBook(null, level, pos, level.getBlockState(pos), book);
    }

    void cross(int x, int y, int z, Direction facing) {
        Block block = switch (random.nextInt(4)) {
            case 0 -> ModBlocks.RUSTED_STONE_CROSS.get();
            case 1 -> ModBlocks.BLOODY_STONE_CROSS.get();
            default -> ModBlocks.STONE_CROSS.get();
        };
        set(x, y, z, block.defaultBlockState().setValue(StoneCrossBlock.FACING, facing));
    }

    void crucifix(int x, int y, int z, Direction facing) {
        BlockState base = ModBlocks.CRUCIFIX.get().defaultBlockState()
                .setValue(com.divinedread.block.CrucifixBlock.FACING, facing);
        set(x, y, z, base.setValue(com.divinedread.block.CrucifixBlock.PART, com.divinedread.block.CrucifixBlock.Part.BOTTOM));
        set(x, y + 1, z, base.setValue(com.divinedread.block.CrucifixBlock.PART, com.divinedread.block.CrucifixBlock.Part.MIDDLE));
        set(x, y + 2, z, base.setValue(com.divinedread.block.CrucifixBlock.PART, com.divinedread.block.CrucifixBlock.Part.TOP));
    }

    void glyph(int x, int y, int z) {
        set(x, y, z, ModBlocks.GLYPH_STONE.get().defaultBlockState().setValue(GlyphBlock.GLYPH, random.nextInt(4)));
    }

    void blood(int x, int y, int z) {
        set(x, y, z, ModBlocks.BLOOD_SPLATTER.get().defaultBlockState()
                .setValue(DecalBlock.FACING, Direction.from2DDataValue(random.nextInt(4))));
    }

    void hangingLantern(int x, int y, int z, boolean soul) {
        set(x, y, z, (soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState()
                .setValue(BlockStateProperties.HANGING, true));
    }

    void standingLantern(int x, int y, int z, boolean soul) {
        set(x, y, z, (soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState()
                .setValue(BlockStateProperties.HANGING, false));
    }

    void candle(int x, int y, int z) {
        set(x, y, z, ModBlocks.RELIC_CANDLE.get());
    }

    void chain(int x, int y, int z, Direction.Axis axis) {
        set(x, y, z, Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, axis));
    }

    void skull(int x, int y, int z, Direction facing, boolean wither) {
        set(x, y, z, (wither ? Blocks.WITHER_SKELETON_SKULL : Blocks.SKELETON_SKULL).defaultBlockState()
                .setValue(BlockStateProperties.ROTATION_16, RotationSegment.convertToSegment(facing)));
    }

    /** Соединить заборы, решётки и стены с соседями после постройки. */
    void finish() {
        for (BlockPos pos : connectables) {
            BlockState state = level.getBlockState(pos);
            BlockState updated = Block.updateFromNeighbourShapes(state, level, pos);
            if (updated != state) {
                level.setBlock(pos, updated, FLAGS);
            }
        }
        connectables.clear();
    }
}
