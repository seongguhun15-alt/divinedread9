package com.divinedread.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Еда, которую пьют (кофе Баристы). */
public class DreadDrinkItem extends DreadItem {
    public DreadDrinkItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }
}
