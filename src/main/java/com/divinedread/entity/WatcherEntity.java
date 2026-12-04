package com.divinedread.entity;

import com.divinedread.block.StoneCrossBlock;
import com.divinedread.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Наблюдатель. Очень высокий, безликий. Ночью стоит вдали и смотрит.
 * Если подойти или долго смотреть на него - исчезает, а на его месте остаётся крест.
 */
public class WatcherEntity extends PathfinderMob {
    private static final int LIFETIME = 1800;
    @Nullable
    private UUID targetId;
    private int lookTicks;

    public WatcherEntity(EntityType<? extends WatcherEntity> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    public void setTarget(Player player) {
        this.targetId = player.getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
        if (level().isClientSide) {
            return;
        }
        Player player = targetId == null ? null : level().getPlayerByUUID(targetId);
        if (player == null || tickCount > LIFETIME || level().isDay()) {
            vanish(false);
            return;
        }
        double dx = player.getX() - getX();
        double dz = player.getZ() - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 to = new Vec3(getX() - player.getX(), getEyeY() - player.getEyeY(), getZ() - player.getZ()).normalize();
        if (look.dot(to) > 0.97 && player.hasLineOfSight(this)) {
            lookTicks++;
        }
        if (lookTicks > 50 || player.distanceToSqr(this) < 22 * 22) {
            vanish(true);
        }
    }

    private void vanish(boolean leaveCross) {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.6, getZ(), 30, 0.3, 1.2, 0.3, 0.01);
            BlockPos pos = blockPosition();
            if (leaveCross && level().getBlockState(pos).canBeReplaced()) {
                level().setBlock(pos, ModBlocks.STONE_CROSS.get().defaultBlockState()
                        .setValue(StoneCrossBlock.FACING, getDirection()), Block.UPDATE_ALL);
            }
        }
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetId != null) {
            tag.putUUID("WatcherTarget", targetId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        targetId = tag.hasUUID("WatcherTarget") ? tag.getUUID("WatcherTarget") : null;
    }
}
