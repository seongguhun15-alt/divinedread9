package com.divinedread.item;

import com.divinedread.hotel.HotelTrial;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Ключ от номера (Отель): поворот в пустоте - и ты снова в лобби. Три поворота, потом ломается. */
public class HotelKeyItem extends DreadItem {
    public HotelKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.success(stack);
        }
        BlockPos lobby = HotelTrial.lobby(sp);
        if (lobby == null || sp.level().dimension() != HotelTrial.HOTEL) {
            level.playSound(null, sp.blockPosition(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.5F, 1.6F);
            sp.getCooldowns().addCooldown(this, 20);
            return InteractionResultHolder.fail(stack);
        }
        level.playSound(null, sp.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.8F, 0.6F);
        sp.teleportTo(sp.serverLevel(), lobby.getX() + 0.5, lobby.getY(), lobby.getZ() + 0.5, sp.getYRot(), sp.getXRot());
        sp.fallDistance = 0.0F;
        stack.hurtAndBreak(1, sp, p -> p.broadcastBreakEvent(hand));
        sp.getCooldowns().addCooldown(this, 20 * 30);
        return InteractionResultHolder.success(stack);
    }
}
