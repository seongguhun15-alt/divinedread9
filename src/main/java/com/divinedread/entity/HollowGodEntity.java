package com.divinedread.entity;

import com.divinedread.config.DreadConfig;
import com.divinedread.event.HollowGodEvent;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.registry.ModBlocks;
import com.divinedread.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Пустой Бог. Великан с белым кубом вместо головы.
 *
 * Обычной физикой и поиском пути не пользуется: сам двигает себя к цели и ломает всё на пути.
 * Фазы: STARE (стоит и смотрит 30 секунд, каждую секунду пишет «Believe in me»), HUNT (идёт на игрока).
 * Режим OVERWORLD: поймал - игрок уходит в God Us. Режим TRIAL: поймал в God Us - конец.
 */
public class HollowGodEntity extends PathfinderMob {
    public static final int PHASE_STARE = 0;
    public static final int PHASE_HUNT = 1;
    /** Поймал: стоит, срывает квадрат с лица. Живёт REVEAL_TICKS, пока длится 3D-скример. */
    public static final int PHASE_REVEAL = 2;
    public static final int STARE_TICKS = 30 * 20;
    public static final int REVEAL_TICKS = 70;
    /** Такт шага: полный цикл анимации ходьбы - два шага. Совпадает с HollowGodModel (0.045 рад/тик). */
    public static final int STEP_TICKS = 70;

    /** Масштаб модели в рендерере (единица модели = 1/16 блока). */
    public static final float MODEL_SCALE = 25.0F;
    /** Центр лица над ногами и вперёд от центра, в блоках (по модели). */
    public static final double FACE_HEIGHT = 88.5 / 16.0 * MODEL_SCALE; // лицо на 64.5 единицы выше бёдер
    public static final double FACE_FORWARD = 10.1 / 16.0 * MODEL_SCALE;
    /** Ноги стоят в стороны от центра на столько блоков. */
    private static final double LEG_OFFSET = 4.5 / 16.0 * MODEL_SCALE;
    private static final int LEG_RADIUS = 5;
    private static final int BREAK_HEIGHT = 16;

    public static final int MODE_OVERWORLD = 0;
    public static final int MODE_TRIAL = 1;

    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(HollowGodEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID targetId;
    private int mode = MODE_OVERWORLD;
    private int phaseTicks;
    private int lostTicks;
    private double targetY = Double.NaN;

    // Только на клиенте: плавность анимаций
    private float walkAmount;
    private float prevWalkAmount;
    private int revealTicks;

    public HollowGodEntity(EntityType<? extends HollowGodEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1024.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D);
    }

    /** Вызывается сразу после создания, до addFreshEntity. */
    public void setup(ServerPlayer target, int mode, int phase) {
        this.targetId = target.getUUID();
        this.mode = mode;
        this.phaseTicks = 0;
        this.targetY = target.getY();
        this.setPhase(phase);
        faceTarget(target, 360.0F); // при появлении сразу лицом к игроку
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PHASE, PHASE_STARE);
    }

    public int getPhase() {
        return this.entityData.get(PHASE);
    }

    public void setPhase(int phase) {
        this.entityData.set(PHASE, phase);
    }

    /** Для рендера: красные глаза и шаги включаются только во время охоты. */
    public boolean isHunting() {
        return getPhase() == PHASE_HUNT;
    }

    @Nullable
    public UUID getTargetId() {
        return targetId;
    }

    // ------------------------------------------------------------------ логика

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide) {
            prevWalkAmount = walkAmount;
            walkAmount = Mth.approach(walkAmount, getPhase() == PHASE_HUNT ? 1.0F : 0.0F, 0.08F);
            revealTicks = getPhase() == PHASE_REVEAL ? revealTicks + 1 : 0;
            return;
        }

        if (getPhase() == PHASE_REVEAL) {
            setXRot(Mth.approach(getXRot(), 0.0F, 2.0F));
            if (++phaseTicks >= REVEAL_TICKS) {
                discard();
            }
            return;
        }

        ServerPlayer target = findTarget();
        if (target == null) {
            if (++lostTicks > 100) {
                discard();
            }
            return;
        }
        lostTicks = 0;

        boolean stillWanted = mode == MODE_OVERWORLD
                ? HollowGodEvent.isCurrentGod(target, this)
                : GodUsTrial.isCurrentHunter(target, this);
        if (!stillWanted) {
            discard();
            return;
        }

        phaseTicks++;
        faceTarget(target);

        if (getPhase() == PHASE_STARE) {
            if (phaseTicks % 20 == 0) {
                speak(target);
            }
            if (phaseTicks >= STARE_TICKS) {
                setPhase(PHASE_HUNT);
                phaseTicks = 0;
            }
            return;
        }

        moveTowards(target);
        if (phaseTicks % STEP_TICKS == 0) {
            this.level().playSound(null, getX(), getY(), getZ(), ModSounds.STEP.get(), SoundSource.HOSTILE,
                    16.0F, 0.6F + this.random.nextFloat() * 0.1F);
        }
        if (hasCaught(target)) {
            setPhase(PHASE_REVEAL);
            phaseTicks = 0;
            if (mode == MODE_OVERWORLD) {
                HollowGodEvent.onCaught(target, this);
            } else {
                GodUsTrial.onCaught(target, this);
            }
        }
    }

    @Nullable
    private ServerPlayer findTarget() {
        if (targetId == null) {
            return null;
        }
        Player player = this.level().getPlayerByUUID(targetId);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.isAlive() && !serverPlayer.isSpectator()) {
            return serverPlayer;
        }
        return null;
    }

    private static void speak(ServerPlayer target) {
        MutableComponent message = Component.literal("<").withStyle(ChatFormatting.DARK_RED)
                .append(Component.literal("God Us").withStyle(ChatFormatting.DARK_RED, ChatFormatting.OBFUSCATED))
                .append(Component.literal("> ").withStyle(ChatFormatting.DARK_RED))
                .append(Component.literal("Believe in me").withStyle(ChatFormatting.RED));
        target.sendSystemMessage(message);
        target.playNotifySound(ModSounds.WHISPER.get(), SoundSource.HOSTILE, 0.5F,
                0.85F + target.getRandom().nextFloat() * 0.2F);
    }

    /** Великан поворачивается медленно, как махина: не больше нескольких градусов за тик. */
    private void faceTarget(Player target) {
        faceTarget(target, getPhase() == PHASE_STARE ? 0.8F : 1.4F);
    }

    private void faceTarget(Player target, float maxTurn) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getEyeY() - (getY() + FACE_HEIGHT);
        float wantYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float wantPitch = (float) (-(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG));
        float yaw = Mth.approachDegrees(getYRot(), wantYaw, maxTurn);
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
        setXRot(Mth.approach(getXRot(), Mth.clamp(wantPitch, -55.0F, 55.0F), maxTurn * 0.6F));
    }

    private void moveTowards(ServerPlayer target) {
        // Высоту цели обновляем, когда игрок стоит на земле: так великан не прыгает вслед за каждым прыжком.
        if (Double.isNaN(targetY) || target.onGround() || target.isInWater() || target.getAbilities().flying
                || Math.abs(target.getY() - targetY) > 4.0) {
            targetY = target.getY();
        }
        double speed = mode == MODE_OVERWORLD ? 0.32 : 0.27;
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        double nx = getX();
        double nz = getZ();
        if (dist > 0.3) {
            double step = Math.min(speed, dist);
            nx += dx / dist * step;
            nz += dz / dist * step;
        }
        double ny = getY() + Mth.clamp(targetY - getY(), -0.35, 0.35);
        ny = Math.max(ny, this.level().getMinBuildHeight() + 1);
        setPos(nx, ny, nz);

        if (DreadConfig.BREAK_BLOCKS.get()) {
            breakBlocksInWay();
        }
    }

    /** Ломает только то, что на уровне ног (до колен): выше великан просто проходит сквозь. */
    private void breakBlocksInWay() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        double rightX = Mth.cos(yaw);
        double rightZ = Mth.sin(yaw);
        int minY = Mth.floor(getY() + 0.05);
        int broken = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int side = -1; side <= 1; side += 2) {
            int cx = Mth.floor(getX() + rightX * LEG_OFFSET * side);
            int cz = Mth.floor(getZ() + rightZ * LEG_OFFSET * side);
            for (int y = minY; y < minY + BREAK_HEIGHT; y++) {
                for (int x = cx - LEG_RADIUS; x <= cx + LEG_RADIUS; x++) {
                    for (int z = cz - LEG_RADIUS; z <= cz + LEG_RADIUS; z++) {
                        int dx = x - cx;
                        int dz = z - cz;
                        if (dx * dx + dz * dz > LEG_RADIUS * LEG_RADIUS) {
                            continue;
                        }
                        pos.set(x, y, z);
                        BlockState state = this.level().getBlockState(pos);
                        if (state.isAir() || state.getBlock() instanceof LiquidBlock) {
                            continue;
                        }
                        if (state.getDestroySpeed(this.level(), pos) < 0.0F || state.is(ModBlocks.GOD_US_EXIT.get())) {
                            continue;
                        }
                        if (broken % 6 == 0) {
                            this.level().destroyBlock(pos.immutable(), false); // с частицами и звуком
                        } else {
                            this.level().setBlock(pos.immutable(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        }
                        if (++broken >= 220) {
                            return;
                        }
                    }
                }
            }
        }
    }

    private boolean hasCaught(Player target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        return dx * dx + dz * dz < 10.0 * 10.0 && Math.abs(target.getY() - getY()) < 24.0;
    }

    // ------------------------------------------------------------------ для клиента

    /** 0..1: насколько он сейчас идёт (плавно). */
    public float walkBlend(float partialTick) {
        return Mth.lerp(partialTick, prevWalkAmount, walkAmount);
    }

    /** 0..1: прогресс срывания квадрата с лица. */
    public float revealProgress(float partialTick) {
        if (getPhase() != PHASE_REVEAL) {
            return 0.0F;
        }
        return Mth.clamp((revealTicks + partialTick) / 40.0F, 0.0F, 1.0F);
    }

    /** Мировая точка центра лица (для камеры скримера). */
    public Vec3 facePosition(float partialTick) {
        float yaw = Mth.rotLerp(partialTick, this.yHeadRotO, this.getYHeadRot()) * Mth.DEG_TO_RAD;
        double x = Mth.lerp(partialTick, this.xo, this.getX()) - Mth.sin(yaw) * FACE_FORWARD;
        double z = Mth.lerp(partialTick, this.zo, this.getZ()) + Mth.cos(yaw) * FACE_FORWARD;
        return new Vec3(x, Mth.lerp(partialTick, this.yo, this.getY()) + FACE_HEIGHT, z);
    }

    /** Направление, куда он смотрит (горизонтально). */
    public Vec3 forward(float partialTick) {
        float yaw = Mth.rotLerp(partialTick, this.yHeadRotO, this.getYHeadRot()) * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
    }

    // ------------------------------------------------------------------ неуязвимость и поведение моба

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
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
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    // ------------------------------------------------------------------ сохранение

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetId != null) {
            tag.putUUID("GodTarget", targetId);
        }
        tag.putInt("GodMode", mode);
        tag.putInt("GodPhase", getPhase());
        tag.putInt("GodPhaseTicks", phaseTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        targetId = tag.hasUUID("GodTarget") ? tag.getUUID("GodTarget") : null;
        mode = tag.getInt("GodMode");
        setPhase(tag.getInt("GodPhase"));
        phaseTicks = tag.getInt("GodPhaseTicks");
    }
}
