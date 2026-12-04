package com.divinedread.item;

import com.divinedread.entity.DreadMonsters;
import com.divinedread.godus.ChoirTrial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Камертон (Хор): звенит там, куда смотришь (до 24 блоков). Filler и прочие твари идут на звон, а не на тебя.
 */
public class TuningForkItem extends DreadItem {
    public TuningForkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.success(stack);
        }
        Vec3 eye = sp.getEyePosition();
        Vec3 end = eye.add(sp.getLookAngle().scale(24.0));
        HitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        Vec3 pos = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2.0F, 0.6F);
        sp.serverLevel().sendParticles(ParticleTypes.NOTE, pos.x, pos.y + 0.5, pos.z, 3, 0.3, 0.3, 0.3, 0.0);

        ChoirTrial.decoy(sp, pos);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, sp.getBoundingBox().inflate(32.0), DreadMonsters::isCreature)) {
            if (mob.getTarget() == null) {
                mob.getNavigation().moveTo(pos.x, pos.y, pos.z, 1.0);
            }
        }
        stack.hurtAndBreak(1, sp, p -> p.broadcastBreakEvent(hand));
        sp.getCooldowns().addCooldown(this, 20 * 15);
        return InteractionResultHolder.success(stack);
    }
}
