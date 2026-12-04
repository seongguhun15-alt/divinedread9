package com.divinedread.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Снаряжение бункеров: противогаз (тише дыхание, не берёт яд) и бесшумные сапоги (тише шаги).
 * Сама тишина считается в ChoirTrial.
 */
public class DreadArmorItem extends ArmorItem {
    public DreadArmorItem(ModArmorMaterials material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!level.isClientSide && getType() == Type.HELMET && level.getGameTime() % 10 == 0) {
            player.removeEffect(MobEffects.POISON);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        DreadItem.describe(stack, tooltip);
    }
}
