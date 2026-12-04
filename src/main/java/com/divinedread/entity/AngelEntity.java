package com.divinedread.entity;

import com.divinedread.event.ReturnPoint;
import com.divinedread.hotel.HotelTrial;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ангел. Каменная статуя с крыльями. Двигается, только когда на неё никто не смотрит, и очень быстро.
 * Коснулся: с шансом 50% уносит в Forever Hotel, иначе сильно ранит и ослепляет.
 */
public class AngelEntity extends Monster {
    private static final EntityDataAccessor<Boolean> OBSERVED =
            SynchedEntityData.defineId(AngelEntity.class, EntityDataSerializers.BOOLEAN);
    private int touchCooldown;

    public AngelEntity(EntityType<? extends AngelEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)
                .add(Attributes.ARMOR, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OBSERVED, true);
    }

    public boolean isObserved() {
        return this.entityData.get(OBSERVED);
    }

    /** Смотрит ли хоть один игрок на ангела. */
    private boolean watched() {
        for (Player player : level().players()) {
            if (player.isSpectator() || player.distanceToSqr(this) > 64 * 64) {
                continue;
            }
            Vec3 look = player.getViewVector(1.0F);
            Vec3 to = new Vec3(getX() - player.getX(), getEyeY() - player.getEyeY(), getZ() - player.getZ()).normalize();
            if (look.dot(to) > 0.55 && player.hasLineOfSight(this)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void tick() {
        boolean watched = !level().isClientSide && watched();
        if (!level().isClientSide) {
            this.entityData.set(OBSERVED, watched);
        }
        if (isObserved()) {
            // камень: не двигается и не поворачивается
            getNavigation().stop();
            setDeltaMovement(0.0, Math.min(0.0, getDeltaMovement().y), 0.0);
            float yaw = getYRot();
            super.tick();
            setYRot(yaw);
            setYHeadRot(yaw);
            setYBodyRot(yaw);
            yRotO = yaw;
            yHeadRotO = yaw;
            yBodyRotO = yaw;
            return;
        }
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (touchCooldown > 0) {
            touchCooldown--;
        }
        Player target = level().getNearestPlayer(this, 40.0);
        if (target instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
            getNavigation().moveTo(player, 1.6D);
            if (distanceTo(player) < 1.7F && touchCooldown <= 0) {
                touch(player);
            }
        }
    }

    private void touch(ServerPlayer player) {
        touchCooldown = 60;
        if (!ReturnPoint.isModDimension(player.level().dimension()) && player.getRandom().nextBoolean()) {
            HotelTrial.begin(player);
            discard();
            return;
        }
        player.hurt(damageSources().mobAttack(this), 8.0F);
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false));
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return !isObserved();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STONE_BREAK;
    }

    /** Монстров мода нельзя ранить: от них можно только бежать и прятаться. */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }
}
