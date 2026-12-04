package com.divinedread.block;

import com.divinedread.lore.LoreProgress;
import com.divinedread.lore.Milestone;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Распятие высотой в три блока (как дверь): нижняя часть, середина (руки), верх (голова).
 * Модель каждой части - в models/block/crucifix_*.json.
 */
public class CrucifixBlock extends HorizontalDirectionalBlock {
    public enum Part implements StringRepresentable {
        BOTTOM("bottom"), MIDDLE("middle"), TOP("top");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    // Формы для FACING = north (лицо фигуры смотрит на -Z).
    private static final Map<Part, VoxelShape> NORTH_SHAPES = new EnumMap<>(Part.class);
    private static final Map<Part, Map<Direction, VoxelShape>> SHAPES = new EnumMap<>(Part.class);

    static {
        NORTH_SHAPES.put(Part.BOTTOM, Shapes.or(
                Block.box(2, 0, 5, 14, 3, 14),
                Block.box(6, 3, 8, 10, 16, 11),
                Block.box(6.5, 7, 6, 9.5, 16, 8)));
        NORTH_SHAPES.put(Part.MIDDLE, Shapes.or(
                Block.box(6, 0, 8, 10, 16, 11),
                Block.box(0, 9, 8, 16, 13, 11),
                Block.box(0, 7, 6, 16, 12.5, 8.5),
                Block.box(5.5, 0, 6, 10.5, 12, 8.5)));
        NORTH_SHAPES.put(Part.TOP, Shapes.or(
                Block.box(6, 0, 8, 10, 9, 11),
                Block.box(5, 0, 5.5, 11, 8, 8.5)));
        for (Part part : Part.values()) {
            Map<Direction, VoxelShape> byDir = new EnumMap<>(Direction.class);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                byDir.put(dir, ShapeUtil.rotateFromNorth(NORTH_SHAPES.get(part), dir));
            }
            SHAPES.put(part, byDir);
        }
    }

    public CrucifixBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, Part.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (pos.getY() > level.getMaxBuildHeight() - 3) {
            return null;
        }
        if (!level.getBlockState(pos.above()).canBeReplaced(context)
                || !level.getBlockState(pos.above(2)).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(PART, Part.BOTTOM);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(PART, Part.MIDDLE), Block.UPDATE_ALL);
        level.setBlock(pos.above(2), state.setValue(PART, Part.TOP), Block.UPDATE_ALL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(PART)).get(state.getValue(FACING));
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(PART) == Part.BOTTOM) {
            return Block.canSupportCenter(level, pos.below(), Direction.UP);
        }
        return true;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Part part = state.getValue(PART);
        if (direction == Direction.UP && part != Part.TOP) {
            Part expected = Part.values()[part.ordinal() + 1];
            if (!neighborState.is(this) || neighborState.getValue(PART) != expected) {
                return Blocks.AIR.defaultBlockState();
            }
        } else if (direction == Direction.DOWN) {
            if (part != Part.BOTTOM) {
                Part expected = Part.values()[part.ordinal() - 1];
                if (!neighborState.is(this) || neighborState.getValue(PART) != expected) {
                    return Blocks.AIR.defaultBlockState();
                }
            } else if (!state.canSurvive(level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            Part part = state.getValue(PART);
            if (part != Part.BOTTOM) {
                // Дроп описан только для нижней части, поэтому выдаём его вручную.
                BlockPos bottomPos = pos.below(part.ordinal());
                BlockState bottom = level.getBlockState(bottomPos);
                if (bottom.is(this) && bottom.getValue(PART) == Part.BOTTOM) {
                    if (!player.isCreative() && player.hasCorrectToolForDrops(bottom)) {
                        Block.dropResources(bottom, level, bottomPos, null, player, player.getMainHandItem());
                    }
                    level.setBlock(bottomPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_ALL);
                    level.levelEvent(player, 2001, bottomPos, Block.getId(bottom));
                }
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            LoreProgress.unlock(serverPlayer, Milestone.CRUCIFIX);
            player.displayClientMessage(
                    Component.translatable("message.divinedread.crucifix." + level.random.nextInt(4))
                            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC),
                    true);
            level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.0F, 0.6F);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PART) == Part.TOP && random.nextInt(8) == 0) {
            double x = pos.getX() + 0.35 + random.nextDouble() * 0.3;
            double y = pos.getY() + 0.2 + random.nextDouble() * 0.5;
            double z = pos.getZ() + 0.35 + random.nextDouble() * 0.3;
            level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.SOUL : ParticleTypes.ASH, x, y, z, 0.0, 0.01, 0.0);
        }
    }
}
