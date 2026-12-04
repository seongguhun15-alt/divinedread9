package com.divinedread.entity;

import com.divinedread.godus.ChoirMaze;
import com.divinedread.godus.ChoirTrial;
import com.divinedread.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Filler. Полностью чёрный человек, который живёт в бункерах Хора и слушает.
 * Бродит по лабиринту, идёт на шум, гонится за тем, кого видит. Не видит того, кто спрятался в шкафу.
 */
public class FillerEntity extends PathfinderMob {
    public enum State { WANDER, INVESTIGATE, LISTEN, CHASE }

    @Nullable
    private UUID targetId;
    private BlockPos mazeOrigin = BlockPos.ZERO;
    private State state = State.WANDER;
    private int stateTicks;
    private int lostTicks;
    private int noticeCooldown;
    private Vec3 goal = Vec3.ZERO;
    private int heardTicks;

    public FillerEntity(EntityType<? extends FillerEntity> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 96.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public void setup(ServerPlayer target, BlockPos mazeOrigin) {
        this.targetId = target.getUUID();
        this.mazeOrigin = mazeOrigin;
    }

    public State state() {
        return state;
    }

    /** Услышал шум в точке pos. */
    public void hear(ServerPlayer player, Vec3 pos) {
        if (state == State.CHASE) {
            return;
        }
        setState(State.INVESTIGATE);
        goal = pos;
    }

    public boolean isChasing() {
        return state == State.CHASE;
    }

    /** Шкала красная: точно знает, где игрок, и идёт прямо к нему. */
    public void hunt(ServerPlayer player) {
        setState(State.CHASE);
        goal = player.position();
        lostTicks = 0;
        heardTicks = 3;
    }

    private void setState(State next) {
        if (state != next) {
            state = next;
            stateTicks = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        Player raw = targetId == null ? null : level().getPlayerByUUID(targetId);
        if (!(raw instanceof ServerPlayer player) || !ChoirTrial.isFillerOf(player, this)) {
            if (tickCount > 200) {
                discard();
            }
            return;
        }
        stateTicks++;
        if (noticeCooldown > 0) {
            noticeCooldown--;
        }
        boolean hidden = ChoirTrial.isHidden(player);
        double dist = Math.sqrt(distanceToSqr(player));
        int light = level().getMaxLocalRawBrightness(player.blockPosition());
        boolean sees = !hidden && dist < 20.0 && (light > 3 || dist < 7.0) && hasLineOfSight(player);

        if (sees && state != State.CHASE) {
            setState(State.CHASE);
        }
        boolean heard = heardTicks > 0;
        if (heardTicks > 0) {
            heardTicks--;
        }
        switch (state) {
            case CHASE -> {
                if (sees || heard) {
                    lostTicks = 0;
                    goal = player.position();
                    getNavigation().moveTo(player, 1.35D);
                    getLookControl().setLookAt(player, 30.0F, 30.0F);
                    if (dist < 1.5 && !hidden) {
                        ChoirTrial.onFillerCatch(player, this);
                        setState(State.WANDER);
                    }
                } else if (++lostTicks > 50) {
                    setState(State.INVESTIGATE); // идёт туда, где видел в последний раз
                } else {
                    getNavigation().moveTo(goal.x, goal.y, goal.z, 1.2D);
                }
            }
            case INVESTIGATE -> {
                getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0D);
                if (position().distanceToSqr(goal) < 4.0 || (stateTicks > 20 && getNavigation().isDone())
                        || stateTicks > 400) {
                    setState(State.LISTEN);
                    getNavigation().stop();
                }
            }
            case LISTEN -> {
                // Стоит и вертит головой
                float yaw = getYRot() + (float) Math.sin(stateTicks * 0.08) * 70.0F;
                getLookControl().setLookAt(getX() - Math.sin(Math.toRadians(yaw)) * 3, getEyeY(),
                        getZ() + Math.cos(Math.toRadians(yaw)) * 3);
                if (stateTicks > 90) {
                    setState(State.WANDER);
                }
            }
            case WANDER -> {
                if (stateTicks == 1 || (getNavigation().isDone() && stateTicks % 60 == 0)) {
                    goal = ChoirMaze.randomCellCenter(mazeOrigin, getRandom());
                    getNavigation().moveTo(goal.x, goal.y, goal.z, 0.75D);
                }
            }
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(ModSounds.FILLER_STEP.get(), 0.5F, 0.8F + getRandom().nextFloat() * 0.2F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetId != null) {
            tag.putUUID("FillerTarget", targetId);
        }
        tag.putLong("MazeOrigin", mazeOrigin.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        targetId = tag.hasUUID("FillerTarget") ? tag.getUUID("FillerTarget") : null;
        mazeOrigin = BlockPos.of(tag.getLong("MazeOrigin"));
    }
}
