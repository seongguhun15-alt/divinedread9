package com.divinedread.item;

import com.divinedread.lore.LoreProgress;
import com.divinedread.lore.Milestone;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Терновый венец: даёт видеть во тьме и силу, но берёт кровь и силы.
 * Побочный эффект: раз в ~7 секунд 1 урон (не опускает ниже 2 сердец) и усиленный голод.
 */
public class ThornCrownItem extends ArmorItem {
    public ThornCrownItem(Properties properties) {
        super(ModArmorMaterials.THORN, Type.HELMET, properties);
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (level.isClientSide) {
            return;
        }
        long time = level.getGameTime();

        if (time % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, true, false, true));
            if (player instanceof ServerPlayer serverPlayer) {
                LoreProgress.unlock(serverPlayer, Milestone.THORN_CROWN);
            }
        }
        if (time % 40 == 0) {
            player.causeFoodExhaustion(0.5F);
        }
        if (time % 140 == 0 && player.getHealth() > 4.0F) {
            player.hurt(level.damageSources().magic(), 1.0F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.divinedread.thorn_crown.1").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.divinedread.thorn_crown.2").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
