package com.divinedread.entity;

import com.divinedread.hotel.HotelTrial;
import com.divinedread.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Бариста. Длинный, черты Стива, руки и ноги вывернуты. Ходит хромая (рывками) и оставляет звоночки:
 * наступишь - ранит. Звоночки нужны, чтобы открыть выход из отеля.
 */
public class BaristaEntity extends Monster {
    private static final int MAX_BELLS_NEAR = 14;
    private int bellTimer = 120;

    public BaristaEntity(EntityType<? extends BaristaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        // хромота: каждый второй шаг почти на месте
        double limp = 0.3 + 0.7 * Math.abs(Mth.sin(tickCount * 0.16F));
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x * limp, v.y, v.z * limp);

        if (level().dimension() == HotelTrial.HOTEL && --bellTimer <= 0) {
            bellTimer = 160 + getRandom().nextInt(200);
            dropBell();
        }
    }

    private void dropBell() {
        BlockPos pos = blockPosition();
        if (!level().getBlockState(pos).isAir()
                || !level().getBlockState(pos.below()).isFaceSturdy(level(), pos.below(), Direction.UP)) {
            return;
        }
        AABB area = new AABB(pos).inflate(40.0, 4.0, 40.0);
        long bells = BlockPos.betweenClosedStream(area).filter(p -> level().getBlockState(p).is(ModBlocks.SERVICE_BELL.get()))
                .limit(MAX_BELLS_NEAR).count();
        if (bells >= MAX_BELLS_NEAR) {
            return;
        }
        level().setBlock(pos, ModBlocks.SERVICE_BELL.get().defaultBlockState(), Block.UPDATE_ALL);
        level().playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 0.6F, 2.0F);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }
}
