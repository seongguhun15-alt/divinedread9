package com.divinedread.item;

import com.divinedread.entity.DreadMonsters;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Святая вода (кладбища): плеснуть вокруг - твари в 10 блоках застывают на 6 секунд. Убить их всё равно нельзя. */
public class HolyWaterItem extends DreadItem {
    public HolyWaterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(10.0), DreadMonsters::isCreature)) {
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 10, false, false));
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 4, false, false));
                mob.getNavigation().stop();
                mob.setTarget(null);
                sl.sendParticles(ParticleTypes.FALLING_WATER, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(),
                        24, 0.4, 0.6, 0.4, 0.0);
            }
            sl.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 1.0, player.getZ(), 60, 1.5, 0.4, 1.5, 0.2);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.8F, 0.7F);
            player.getCooldowns().addCooldown(this, 40);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if (stack.isEmpty()) {
                    return InteractionResultHolder.success(bottle);
                }
                if (!player.getInventory().add(bottle)) {
                    player.drop(bottle, false);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
