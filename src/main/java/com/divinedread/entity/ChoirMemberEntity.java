package com.divinedread.entity;

import com.divinedread.event.WorldEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Один из семи безликих певчих. Лицо замазано белым квадратом.
 * Водит хоровод вокруг большого креста, держась за руки, потом все разом поворачиваются к игроку.
 */
public class ChoirMemberEntity extends PathfinderMob {
    public static final int COUNT = 7;
    private static final double RADIUS = 5.0;
    private static final EntityDataAccessor<Boolean> STARING =
            SynchedEntityData.defineId(ChoirMemberEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID targetId;
    private int index;
    private Vec3 center = Vec3.ZERO;
    private int age;

    public ChoirMemberEntity(EntityType<? extends ChoirMemberEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.MOVEMENT_SPEED, 0.2D);
    }

    public void setup(ServerPlayer target, Vec3 center, int index) {
        this.targetId = target.getUUID();
        this.center = center;
        this.index = index;
        placeOnCircle();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STARING, false);
    }

    public boolean isStaring() {
        return this.entityData.get(STARING);
    }

    public void setStaring(boolean staring) {
        this.entityData.set(STARING, staring);
    }

    private double angle() {
        return index * Math.PI * 2.0 / COUNT + age * 0.03;
    }

    private void placeOnCircle() {
        double a = angle();
        double x = center.x + Math.cos(a) * RADIUS;
        double z = center.z + Math.sin(a) * RADIUS;
        setPos(x, center.y, z);
        lookAtPoint(center.x, z == center.z ? z + 1 : center.z);
    }

    private void lookAtPoint(double x, double z) {
        float yaw = (float) (Mth.atan2(z - getZ(), x - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (level().isClientSide) {
            return;
        }
        Player target = targetId == null ? null : level().getPlayerByUUID(targetId);
        if (!(target instanceof ServerPlayer player) || !WorldEvents.isDancer(player, this)) {
            if (++age > 40) {
                discard();
            }
            return;
        }
        if (isStaring()) {
            lookAtPoint(player.getX(), player.getZ());
            double dy = player.getEyeY() - getEyeY();
            double dist = Math.sqrt(distanceToSqr(player));
            setXRot((float) (-Mth.atan2(dy, dist) * Mth.RAD_TO_DEG));
        } else {
            age++;
            placeOnCircle();
        }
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
    public void push(Entity entity) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetId != null) {
            tag.putUUID("ChoirTarget", targetId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        targetId = tag.hasUUID("ChoirTarget") ? tag.getUUID("ChoirTarget") : null;
    }
}
