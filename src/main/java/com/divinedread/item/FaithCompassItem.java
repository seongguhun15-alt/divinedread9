package com.divinedread.item;

import com.divinedread.godus.GodUsTrial;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Компас веры (God Us): поворачивает взгляд к пирамиде с выходом и стелет к ней дорожку из душ.
 * В обычном мире - к точке появления мира.
 */
public class FaithCompassItem extends DreadItem {
    public FaithCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.success(stack);
        }
        BlockPos target = GodUsTrial.pyramid(sp);
        if (target == null) {
            target = sp.serverLevel().getSharedSpawnPos();
        }
        Vec3 aim = Vec3.atCenterOf(target).with(net.minecraft.core.Direction.Axis.Y, sp.getEyeY());
        sp.lookAt(EntityAnchorArgument.Anchor.EYES, aim);
        Vec3 dir = aim.subtract(sp.getEyePosition()).normalize();
        ServerLevel sl = sp.serverLevel();
        for (int i = 2; i < 14; i++) {
            Vec3 p = sp.position().add(dir.scale(i)).add(0, 0.1, 0);
            sl.sendParticles(sp, ParticleTypes.SOUL, true, p.x, p.y, p.z, 1, 0.05, 0.02, 0.05, 0.0);
        }
        level.playSound(null, sp.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 0.6F, 0.5F);
        sp.getCooldowns().addCooldown(this, 20 * 20);
        return InteractionResultHolder.success(stack);
    }
}
