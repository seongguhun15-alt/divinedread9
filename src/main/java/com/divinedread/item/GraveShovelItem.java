package com.divinedread.item;

import com.divinedread.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Лопата гробовщика (кладбища): могильную землю копает мгновенно и иногда находит в ней больше. */
public class GraveShovelItem extends ShovelItem {
    public GraveShovelItem(Properties properties) {
        super(Tiers.IRON, 1.5F, -3.0F, properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return state.is(ModBlocks.GRAVE_SOIL.get()) ? 16.0F : super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.is(ModBlocks.GRAVE_SOIL.get()) && level.random.nextFloat() < 0.35F) {
            ItemStack find = switch (level.random.nextInt(6)) {
                case 0, 1 -> new ItemStack(Items.BONE, 1 + level.random.nextInt(2));
                case 2, 3 -> new ItemStack(Items.GOLD_NUGGET, 1 + level.random.nextInt(4));
                case 4 -> new ItemStack(Items.EMERALD);
                default -> new ItemStack(Items.SKELETON_SKULL);
            };
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, find));
        }
        return super.mineBlock(stack, level, state, pos, miner);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        DreadItem.describe(stack, tooltip);
    }
}
