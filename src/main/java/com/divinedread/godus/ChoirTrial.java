package com.divinedread.godus;

import com.divinedread.DivineDread;
import com.divinedread.block.WardrobeBlock;
import com.divinedread.entity.FillerEntity;
import com.divinedread.event.PlayerData;
import com.divinedread.event.WorldEvents;
import com.divinedread.network.DreadPacket;
import com.divinedread.network.ModNetwork;
import com.divinedread.registry.ModEntities;
import com.divinedread.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Измерение Хора: лабиринт бункеров с одним выходом. Таймера нет.
 * Шкала громкости: бег громкий, ходьба тише, присед почти бесшумен. Filler слышит шум и идёт на него.
 * В шкафу с закрытой дверцей Filler тебя не видит. Поймал - скример, и всё сначала от входа.
 */
public final class ChoirTrial {
    public static final ResourceKey<Level> CHOIR = ResourceKey.create(Registries.DIMENSION, DivineDread.id("choir"));
    private static final String KEY = "divinedread_choir";

    private static final Map<UUID, Float> NOISE = new HashMap<>();
    private static final Map<UUID, Vec3> LAST_POS = new HashMap<>();
    private static final Map<UUID, Boolean> HIDDEN = new HashMap<>();
    private static final Map<UUID, UUID> FILLERS = new HashMap<>();

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persisted = PlayerData.persisted(player);
        return persisted.contains(KEY) ? persisted.getCompound(KEY) : null;
    }

    public static boolean isActive(ServerPlayer player) {
        CompoundTag t = data(player);
        return t != null && t.getBoolean("active");
    }

    public static boolean isHidden(ServerPlayer player) {
        return HIDDEN.getOrDefault(player.getUUID(), false);
    }

    public static boolean isFillerOf(ServerPlayer player, FillerEntity filler) {
        return isActive(player) && filler.getUUID().equals(FILLERS.get(player.getUUID()));
    }

    public static void clearAll() {
        NOISE.clear();
        LAST_POS.clear();
        HIDDEN.clear();
        FILLERS.clear();
    }

    /** Добавить шум (прыжок, удар, сломанный блок, хлопнувшая дверь). */
    public static void addNoise(ServerPlayer player, float amount) {
        if (!isActive(player)) {
            return;
        }
        NOISE.merge(player.getUUID(), amount, (a, b) -> Math.min(100.0F, a + b));
    }

    // ------------------------------------------------------------------ начало

    public static void begin(ServerPlayer player) {
        MinecraftServer server = player.server;
        ServerLevel choir = server.getLevel(CHOIR);
        if (choir == null) {
            DivineDread.LOGGER.error("Dimension {} is missing, Choir cannot start", CHOIR.location());
            return;
        }
        RandomSource random = RandomSource.create(player.getRandom().nextLong() ^ server.overworld().getGameTime());
        BlockPos origin = new BlockPos((random.nextInt(800) - 400) * 1024, ChoirMaze.FLOOR_Y,
                (random.nextInt(800) - 400) * 1024);
        long start = System.nanoTime();
        ChoirMaze.Result maze = ChoirMaze.build(choir, origin, random);
        DivineDread.LOGGER.info("Choir maze built in {} ms", (System.nanoTime() - start) / 1_000_000);

        CompoundTag t = new CompoundTag();
        t.putBoolean("active", true);
        t.putLong("origin", origin.asLong());
        t.putLong("start", maze.start().asLong());
        t.putLong("filler", maze.fillerSpawn().asLong());
        if (player.level().dimension() != CHOIR) {
            t.putString("retDim", player.level().dimension().location().toString());
            t.putDouble("retX", player.getX());
            t.putDouble("retY", player.getY());
            t.putDouble("retZ", player.getZ());
        }
        PlayerData.persisted(player).put(KEY, t);

        BlockPos s = maze.start();
        player.teleportTo(choir, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, player.getYRot(), 0.0F);
        player.fallDistance = 0.0F;
        NOISE.put(player.getUUID(), 0.0F);
        LAST_POS.remove(player.getUUID());
        spawnFiller(player, choir, t);

        title(player, Component.translatable("title.divinedread.choir").withStyle(ChatFormatting.GRAY),
                Component.translatable("title.divinedread.choir.sub").withStyle(ChatFormatting.DARK_GRAY));
        player.sendSystemMessage(Component.translatable("message.divinedread.choir.arrive")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        ModNetwork.send(player, DreadPacket.NOISE, 0);
    }

    private static void spawnFiller(ServerPlayer player, ServerLevel level, CompoundTag t) {
        UUID old = FILLERS.remove(player.getUUID());
        if (old != null) {
            Entity e = level.getEntity(old);
            if (e != null) {
                e.discard();
            }
        }
        FillerEntity filler = ModEntities.FILLER.get().create(level);
        if (filler == null) {
            return;
        }
        BlockPos pos = BlockPos.of(t.getLong("filler"));
        filler.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        filler.setup(player, BlockPos.of(t.getLong("origin")));
        FILLERS.put(player.getUUID(), filler.getUUID());
        level.addFreshEntity(filler);
    }

    // ------------------------------------------------------------------ тик

    public static void tick(ServerPlayer player) {
        CompoundTag t = data(player);
        if (t == null || !t.getBoolean("active")) {
            return;
        }
        if (player.level().dimension() != CHOIR) {
            if (player.isCreative() || player.isSpectator()) {
                end(player, t);
            } else {
                ServerLevel choir = player.server.getLevel(CHOIR);
                BlockPos s = BlockPos.of(t.getLong("start"));
                if (choir != null) {
                    player.teleportTo(choir, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, player.getYRot(), 0.0F);
                }
            }
            return;
        }

        // Шум от движения: к уровню «бег / шаг / присед / стоишь» плавно, плюс всплески
        UUID id = player.getUUID();
        Vec3 now = player.position();
        Vec3 last = LAST_POS.put(id, now);
        double moved = last == null ? 0.0 : Math.sqrt(Mth.square(now.x - last.x) + Mth.square(now.z - last.z));
        boolean hidden = WardrobeBlock.isHidingSpot(player.level(), player.blockPosition());
        float base = 0.0F;
        if (!hidden && moved > 0.02) {
            base = player.isSprinting() ? 80.0F : player.isShiftKeyDown() ? 6.0F : 32.0F;
        }
        float noise = NOISE.getOrDefault(id, 0.0F);
        noise = Mth.clamp(noise + (base - noise) * 0.07F, 0.0F, 100.0F);
        NOISE.put(id, noise);

        Boolean wasHidden = HIDDEN.put(id, hidden);
        if (wasHidden == null || wasHidden != hidden) {
            ModNetwork.send(player, DreadPacket.HIDDEN, hidden ? 1 : 0);
        }
        if (player.tickCount % 2 == 0) {
            ModNetwork.send(player, DreadPacket.NOISE, Math.round(noise));
        }

        // Filler слышит в радиусе, который растёт с громкостью
        UUID fillerId = FILLERS.get(id);
        Entity e = fillerId == null ? null : player.serverLevel().getEntity(fillerId);
        if (e instanceof FillerEntity filler) {
            double radius = noise * 0.42;
            if (noise > 12.0F && filler.distanceTo(player) < radius) {
                filler.hear(player, now);
            }
        } else if (player.tickCount % 40 == 0) {
            spawnFiller(player, player.serverLevel(), t);
        }
    }

    // ------------------------------------------------------------------ исходы

    public static void onFillerCatch(ServerPlayer player, FillerEntity filler) {
        CompoundTag t = data(player);
        if (t == null) {
            return;
        }
        ModNetwork.send(player, DreadPacket.FILLER_SCARE, 0);
        player.playNotifySound(ModSounds.FILLER_SCREAM.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        BlockPos s = BlockPos.of(t.getLong("start"));
        player.teleportTo(player.serverLevel(), s.getX() + 0.5, s.getY(), s.getZ() + 0.5, player.getYRot(), 0.0F);
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 3, false, false));
        NOISE.put(player.getUUID(), 0.0F);
        BlockPos far = BlockPos.of(t.getLong("filler"));
        filler.getNavigation().stop();
        filler.teleportTo(far.getX() + 0.5, far.getY(), far.getZ() + 0.5);
        player.sendSystemMessage(Component.translatable("message.divinedread.choir.caught")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    public static void tryExit(ServerPlayer player) {
        CompoundTag t = data(player);
        if (t == null || !t.getBoolean("active") || player.level().dimension() != CHOIR) {
            return;
        }
        end(player, t);
        player.playNotifySound(ModSounds.EXIT.get(), SoundSource.MASTER, 1.0F, 0.8F);
        title(player, Component.translatable("title.divinedread.choir.escaped").withStyle(ChatFormatting.WHITE),
                Component.translatable("title.divinedread.choir.escaped.sub").withStyle(ChatFormatting.GRAY));
        WorldEvents.resetChoirCountdown(player);
    }

    public static boolean release(ServerPlayer player) {
        CompoundTag t = data(player);
        if (t == null || !t.getBoolean("active")) {
            return false;
        }
        end(player, t);
        return true;
    }

    public static void onLogin(ServerPlayer player) {
        if (isActive(player)) {
            ModNetwork.send(player, DreadPacket.NOISE, 0);
        }
    }

    public static void onLogout(ServerPlayer player) {
        UUID fillerId = FILLERS.remove(player.getUUID());
        if (fillerId != null) {
            for (ServerLevel level : player.server.getAllLevels()) {
                Entity e = level.getEntity(fillerId);
                if (e != null) {
                    e.discard();
                }
            }
        }
        LAST_POS.remove(player.getUUID());
        HIDDEN.remove(player.getUUID());
    }

    private static void end(ServerPlayer player, CompoundTag t) {
        onLogout(player);
        NOISE.remove(player.getUUID());
        PlayerData.persisted(player).remove(KEY);
        ModNetwork.send(player, DreadPacket.NOISE, -1);
        ModNetwork.send(player, DreadPacket.HIDDEN, 0);

        MinecraftServer server = player.server;
        ServerLevel target = null;
        if (t.contains("retDim")) {
            ResourceLocation dim = ResourceLocation.tryParse(t.getString("retDim"));
            if (dim != null) {
                target = server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            }
        }
        if (target != null && target.dimension() != CHOIR) {
            player.teleportTo(target, t.getDouble("retX"), t.getDouble("retY"), t.getDouble("retZ"),
                    player.getYRot(), player.getXRot());
        } else if (player.level().dimension() == CHOIR) {
            ServerLevel overworld = server.overworld();
            BlockPos spawn = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                    player.getYRot(), player.getXRot());
        }
        player.fallDistance = 0.0F;
    }

    private static void title(ServerPlayer player, Component title, Component subtitle) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 60, 30));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    private ChoirTrial() {}
}
