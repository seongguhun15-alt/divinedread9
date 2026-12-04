package com.divinedread.event;

import com.divinedread.DivineDread;
import com.divinedread.config.DreadConfig;
import com.divinedread.entity.HollowGodEntity;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.lore.LoreProgress;
import com.divinedread.lore.Milestone;
import com.divinedread.network.DreadPacket;
import com.divinedread.network.ModNetwork;
import com.divinedread.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Явление Пустого Бога в Верхнем мире.
 *
 * GATHERING (10 с): пасмурно, туман, тихий дождь.
 * PRESENCE: Он стоит 30 с и смотрит, потом идёт на игрока (логика в самой сущности).
 * TAKEN: Он поймал игрока, скример, через 1.5 с игрок оказывается в God Us.
 */
public final class HollowGodEvent {
    public static final int GATHER_TICKS = 10 * 20;
    /** Столько длится 3D-скример перед переносом в God Us. */
    private static final int TAKEN_TICKS = 64;
    private static final String COUNTDOWN = "divinedread_god_countdown";

    private enum Stage { GATHERING, PRESENCE, TAKEN }

    private static final class Active {
        Stage stage = Stage.GATHERING;
        int ticks;
        int missingTicks;
        UUID godId;
    }

    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    public static boolean isActive(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    /** Начать явление прямо сейчас (с 10-секундной пасмурной прелюдией). */
    public static boolean start(ServerPlayer player) {
        if (ACTIVE.containsKey(player.getUUID()) || GodUsTrial.isActive(player)
                || com.divinedread.godus.ChoirTrial.isActive(player) || WorldEvents.isDancing(player)
                || player.level().dimension() != Level.OVERWORLD) {
            return false;
        }
        ACTIVE.put(player.getUUID(), new Active());
        ModNetwork.send(player, DreadPacket.ATMOSPHERE, 1);
        return true;
    }

    /** Прервать явление (смерть, выход, смена измерения, команда). */
    public static void cancel(ServerPlayer player) {
        Active active = ACTIVE.remove(player.getUUID());
        if (active == null) {
            return;
        }
        discardGod(player, active);
        ModNetwork.send(player, DreadPacket.ATMOSPHERE, 0);
        ModNetwork.send(player, DreadPacket.MUSIC, 0);
    }

    public static void clearAll() {
        ACTIVE.clear();
    }

    /** Сущность спрашивает, ждут ли её ещё. */
    public static boolean isCurrentGod(ServerPlayer player, HollowGodEntity god) {
        Active active = ACTIVE.get(player.getUUID());
        return active != null && active.stage == Stage.PRESENCE && god.getUUID().equals(active.godId);
    }

    public static void onCaught(ServerPlayer player, HollowGodEntity god) {
        Active active = ACTIVE.get(player.getUUID());
        if (active == null || active.stage != Stage.PRESENCE) {
            return;
        }
        active.stage = Stage.TAKEN;
        active.ticks = 0;
        ModNetwork.send(player, DreadPacket.MUSIC, 0);
        ModNetwork.send(player, DreadPacket.SCARE_3D, god.getId());
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TAKEN_TICKS + 10, 9, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, TAKEN_TICKS + 10, 4, false, false));
    }

    /** Каждый тик игрока на сервере. */
    public static void tick(ServerPlayer player) {
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) {
            tickCountdown(player);
            return;
        }
        if (!player.isAlive() || player.level().dimension() != Level.OVERWORLD) {
            if (active.stage != Stage.TAKEN) {
                cancel(player);
                return;
            }
        }
        active.ticks++;
        switch (active.stage) {
            case GATHERING -> {
                if (active.ticks >= GATHER_TICKS) {
                    HollowGodEntity god = spawnGod(player);
                    if (god == null) {
                        cancel(player);
                        setCountdown(player, 60 * 20);
                        return;
                    }
                    active.godId = god.getUUID();
                    active.stage = Stage.PRESENCE;
                    active.ticks = 0;
                    ModNetwork.send(player, DreadPacket.MUSIC, 1);
                    LoreProgress.unlock(player, Milestone.HOLLOW_GOD);
                }
            }
            case PRESENCE -> {
                Entity god = player.serverLevel().getEntity(active.godId);
                if (god == null || !god.isAlive()) {
                    if (++active.missingTicks > 40) {
                        cancel(player);
                    }
                } else {
                    active.missingTicks = 0;
                }
            }
            case TAKEN -> {
                if (active.ticks >= TAKEN_TICKS) {
                    ACTIVE.remove(player.getUUID());
                    ModNetwork.send(player, DreadPacket.ATMOSPHERE, 0);
                    if (player.isAlive()) {
                        // 50% - God Us, 50% - Forever Hotel
                        if (player.getRandom().nextBoolean()) {
                            GodUsTrial.begin(player);
                        } else {
                            com.divinedread.hotel.HotelTrial.begin(player);
                        }
                    }
                }
            }
        }
    }

    private static HollowGodEntity spawnGod(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        double lx = look.x;
        double lz = look.z;
        double len = Math.sqrt(lx * lx + lz * lz);
        if (len < 1.0E-3) {
            float yaw = player.getYRot() * Mth.DEG_TO_RAD;
            lx = -Mth.sin(yaw);
            lz = Mth.cos(yaw);
            len = 1.0;
        }
        lx /= len;
        lz /= len;
        for (double distance : new double[]{82.0, 64.0, 48.0, 32.0}) {
            int x = Mth.floor(player.getX() + lx * distance);
            int z = Mth.floor(player.getZ() + lz * distance);
            if (!level.hasChunkAt(new BlockPos(x, player.getBlockY(), z))) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            HollowGodEntity god = ModEntities.HOLLOW_GOD.get().create(level);
            if (god == null) {
                return null;
            }
            god.moveTo(x + 0.5, y, z + 0.5, 0.0F, 0.0F);
            god.setup(player, HollowGodEntity.MODE_OVERWORLD, HollowGodEntity.PHASE_STARE);
            level.addFreshEntity(god);
            return god;
        }
        DivineDread.LOGGER.warn("Hollow God: no loaded chunk to appear near {}", player.getGameProfile().getName());
        return null;
    }

    private static void discardGod(ServerPlayer player, Active active) {
        if (active.godId != null) {
            Entity god = player.serverLevel().getEntity(active.godId);
            if (god != null) {
                god.discard();
            }
        }
    }

    // ------------------------------------------------------------------ таймер до прихода

    private static void tickCountdown(ServerPlayer player) {
        if (!DreadConfig.HOLLOW_GOD_ENABLED.get() || player.isSpectator()
                || (player.isCreative() && !DreadConfig.IN_CREATIVE.get())
                || player.level().dimension() != Level.OVERWORLD
                || GodUsTrial.isActive(player) || com.divinedread.hotel.HotelTrial.isActive(player)
                || com.divinedread.godus.ChoirTrial.isActive(player)) {
            return;
        }
        if (!WorldEvents.mysticDay(player)) {
            return;
        }
        CompoundTag data = PlayerData.persisted(player);
        int left = data.getInt(COUNTDOWN);
        if (left <= 0) {
            resetCountdown(player);
            return;
        }
        left--;
        if (left == 0) {
            data.putInt(COUNTDOWN, 0);
            if (start(player)) {
                resetCountdown(player);
            } else {
                setCountdown(player, 60 * 20);
            }
            return;
        }
        data.putInt(COUNTDOWN, left);
    }

    public static void resetCountdown(ServerPlayer player) {
        int min = DreadConfig.MIN_MINUTES.get();
        int max = Math.max(min, DreadConfig.MAX_MINUTES.get());
        int minutes = min + player.getRandom().nextInt(max - min + 1);
        setCountdown(player, minutes * 60 * 20);
    }

    public static void setCountdown(ServerPlayer player, int ticks) {
        PlayerData.persisted(player).putInt(COUNTDOWN, Math.max(1, ticks));
    }

    public static int getCountdown(ServerPlayer player) {
        return PlayerData.persisted(player).getInt(COUNTDOWN);
    }

    private HollowGodEvent() {}
}
