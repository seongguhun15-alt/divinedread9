package com.divinedread.block;

import com.divinedread.lore.LoreProgress;
import com.divinedread.lore.Milestone;
import com.divinedread.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Алтарь для ритуалов. LIT = на нём горит свеча-реликвия (основа ритуала в этапах 3-4). */
public class AltarBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 2, 15),
            Block.box(4, 2, 4, 12, 10, 12),
            Block.box(0, 10, 0, 16, 14, 16));

    public AltarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean lit = state.getValue(LIT);

        if (!lit && held.is(ModItems.RELIC_CANDLE.get())) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 0.6F);
                if (player instanceof ServerPlayer serverPlayer) {
                    LoreProgress.unlock(serverPlayer, Milestone.ALTAR_LIT);
                }
                player.displayClientMessage(Component.translatable("message.divinedread.altar.lit")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (lit && held.isEmpty()) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.7F);
                    Block.popResource(level, pos.above(), new ItemStack(ModItems.RELIC_CANDLE.get()));
                } else {
                    player.displayClientMessage(Component.translatable("message.divinedread.altar.waits")
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 1.32;
            double z = pos.getZ() + 0.5;
            level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.0, 0.0);
            if (random.nextInt(6) == 0) {
                level.addParticle(ParticleTypes.SMOKE, x, y + 0.1, z, 0.0, 0.01, 0.0);
            }
        }
    }
}
