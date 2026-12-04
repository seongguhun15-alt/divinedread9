package com.divinedread.godus;

import com.divinedread.DivineDread;
import com.divinedread.config.DreadConfig;
import com.divinedread.entity.HollowGodEntity;
import com.divinedread.event.HollowGodEvent;
import com.divinedread.event.PlayerData;
import com.divinedread.lore.LoreProgress;
import com.divinedread.lore.Milestone;
import com.divinedread.network.DreadPacket;
import com.divinedread.network.ModNetwork;
import com.divinedread.registry.ModBlocks;
import com.divinedread.registry.ModEntities;
import com.divinedread.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Испытание God Us. Состояние хранится в PlayerPersisted -> "divinedread_trial",
 * поэтому выход из игры посреди испытания ничего не сбрасывает.
 */
public final class GodUsTrial {
    public static final ResourceKey<Level> GOD_US = ResourceKey.create(Registries.DIMENSION, DivineDread.id("god_us"));
    /** Y верхнего слоя травы. Игрок стоит на GROUND_Y + 1. */
    public static final int GROUND_Y = 44;

    private static final String KEY = "divinedread_trial";
    /** 3D-скример длится столько тиков, потом показывается финальный экран. */
    private static final int SCARE_TICKS = 62;
    private static final int DOOM_KILL_DELAY = SCARE_TICKS + 160; // после финального экрана (150 тиков)

    /** Игрок -> текущий охотник. Не сохраняется: после перезапуска охотник создаётся заново. */
    private static final Map<UUID, UUID> HUNTERS = new HashMap<>();
    /** Игрок -> последняя клетка, где оставлен след. */
    private static final Map<UUID, Long> LAST_STEP = new HashMap<>();

    // ------------------------------------------------------------------ состояние

    private static CompoundTag trial(ServerPlayer player) {
        CompoundTag persisted = PlayerData.persisted(player);
        return persisted.contains(KEY) ? persisted.getCompound(KEY) : null;
    }

    public static boolean isActive(ServerPlayer player) {
        CompoundTag t = trial(player);
        return t != null && t.getBoolean("active");
    }

    public static boolean isCurrentHunter(ServerPlayer player, HollowGodEntity god) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active") || !t.getBoolean("hunted") || t.getBoolean("doomed")) {
            return false;
        }
        return god.getUUID().equals(HUNTERS.get(player.getUUID()));
    }

    public static void clearAll() {
        HUNTERS.clear();
        LAST_STEP.clear();
    }

    // ------------------------------------------------------------------ начало

    /** Забрать игрока в God Us: построить новую арену и перенести его туда. */
    public static void begin(ServerPlayer player) {
        MinecraftServer server = player.server;
        ServerLevel godUs = server.getLevel(GOD_US);
        if (godUs == null) {
            DivineDread.LOGGER.error("Dimension {} is missing, God Us trial cannot start", GOD_US.location());
            return;
        }
        HollowGodEvent.cancel(player);

        RandomSource random = RandomSource.create(player.getRandom().nextLong() ^ server.overworld().getGameTime());
        int cx = (random.nextInt(1000) - 500) * 2048 + 8;
        int cz = (random.nextInt(1000) - 500) * 2048 + 8;

        CompoundTag t = new CompoundTag();
        t.putBoolean("active", true);
        t.putInt("ticks", DreadConfig.TRIAL_SECONDS.get() * 20);
        t.putBoolean("hunted", false);
        t.putBoolean("doomed", false);
        t.putInt("cx", cx);
        t.putInt("cz", cz);
        if (player.level().dimension() != GOD_US) {
            t.putString("retDim", player.level().dimension().location().toString());
            t.putDouble("retX", player.getX());
            t.putDouble("retY", player.getY());
            t.putDouble("retZ", player.getZ());
        }
        PlayerData.persisted(player).put(KEY, t);

        GodUsArena.build(godUs, cx, cz, random);

        player.teleportTo(godUs, cx + 0.5, GROUND_Y + 1, cz + 0.5, player.getYRot(), 0.0F);
        player.fallDistance = 0.0F;
        HUNTERS.remove(player.getUUID());
        LAST_STEP.remove(player.getUUID());

        title(player, Component.literal("God Us").withStyle(ChatFormatting.WHITE),
                Component.translatable("title.divinedread.god_us.sub").withStyle(ChatFormatting.GRAY), 20, 70, 30);
        player.sendSystemMessage(Component.translatable("message.divinedread.god_us.arrive")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        ModNetwork.send(player, DreadPacket.HUNTED, 0);
        ModNetwork.send(player, DreadPacket.TIMER, t.getInt("ticks"));
    }

    // ------------------------------------------------------------------ тик

    public static void tick(ServerPlayer player) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active")) {
            return;
        }
        if (t.getBoolean("doomed")) {
            tickDoom(player, t);
            return;
        }
        if (player.level().dimension() != GOD_US) {
            if (player.isCreative() || player.isSpectator()) {
                end(player, t);
                ModNetwork.send(player, DreadPacket.TIMER, -1);
            } else {
                // Порталы и прочие уловки не помогают: God Us возвращает своё.
                ServerLevel godUs = player.server.getLevel(GOD_US);
                if (godUs != null) {
                    player.teleportTo(godUs, t.getInt("cx") + 0.5, GROUND_Y + 1, t.getInt("cz") + 0.5,
                            player.getYRot(), 0.0F);
                }
            }
            return;
        }

        leaveFootprint(player);

        if (!t.getBoolean("hunted")) {
            int ticks = t.getInt("ticks") - 1;
            t.putInt("ticks", ticks);
            if (ticks == 30 * 20) {
                player.sendSystemMessage(Component.translatable("message.divinedread.god_us.wakes")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
            }
            if (ticks <= 10 * 20 && ticks > 0 && ticks % 20 == 0) {
                player.playNotifySound(ModSounds.CLOCK.get(), SoundSource.MASTER, 0.8F, 1.0F);
            }
            if (ticks % 20 == 0) {
                ModNetwork.send(player, DreadPacket.TIMER, Math.max(0, ticks));
            }
            if (ticks <= 0) {
                t.putBoolean("hunted", true);
                ModNetwork.send(player, DreadPacket.HUNTED, 1);
                ModNetwork.send(player, DreadPacket.MUSIC, 1);
                title(player, Component.translatable("title.divinedread.hunt").withStyle(ChatFormatting.DARK_RED),
                        Component.translatable("title.divinedread.hunt.sub").withStyle(ChatFormatting.RED), 5, 50, 20);
                spawnHunter(player);
            }
        } else if (player.tickCount % 20 == 0) {
            ensureHunter(player);
        }
    }

    private static void leaveFootprint(ServerPlayer player) {
        if (!player.onGround() || player.isSpectator()) {
            return;
        }
        BlockPos pos = player.blockPosition();
        long key = pos.asLong();
        Long last = LAST_STEP.get(player.getUUID());
        if (last != null && last == key) {
            return;
        }
        LAST_STEP.put(player.getUUID(), key);
        ServerLevel level = player.serverLevel();
        BlockState below = level.getBlockState(pos.below());
        if (!level.getBlockState(pos).isAir() || !below.isFaceSturdy(level, pos.below(), Direction.UP)) {
            return;
        }
        boolean left = (pos.getX() + pos.getZ()) % 2 == 0;
        level.setBlock(pos, ModBlocks.FOOTPRINT.get().defaultBlockState()
                .setValue(com.divinedread.block.DecalBlock.FACING, player.getDirection())
                .setValue(com.divinedread.block.FootprintBlock.LEFT, left), 3);
    }

    // ------------------------------------------------------------------ охотник

    private static void ensureHunter(ServerPlayer player) {
        UUID id = HUNTERS.get(player.getUUID());
        if (id != null) {
            Entity existing = player.serverLevel().getEntity(id);
            if (existing != null && existing.isAlive()) {
                return;
            }
        }
        spawnHunter(player);
    }

    private static void spawnHunter(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        RandomSource random = player.getRandom();
        Vec3 look = player.getLookAngle();
        double base = Math.atan2(-look.z, -look.x); // за спиной
        for (double distance : new double[]{46.0, 36.0, 26.0, 16.0}) {
            double angle = base + (random.nextDouble() - 0.5) * 1.4;
            int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
            if (!level.hasChunkAt(new BlockPos(x, GROUND_Y, z))) {
                continue;
            }
            HollowGodEntity god = ModEntities.HOLLOW_GOD.get().create(level);
            if (god == null) {
                return;
            }
            god.moveTo(x + 0.5, Math.max(GROUND_Y + 1, player.getY()), z + 0.5, 0.0F, 0.0F);
            god.setup(player, HollowGodEntity.MODE_TRIAL, HollowGodEntity.PHASE_HUNT);
            HUNTERS.put(player.getUUID(), god.getUUID());
            level.addFreshEntity(god);
            return;
        }
    }

    private static void discardHunter(ServerPlayer player) {
        UUID id = HUNTERS.remove(player.getUUID());
        if (id == null) {
            return;
        }
        for (ServerLevel level : player.server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity != null) {
                entity.discard();
            }
        }
    }

    // ------------------------------------------------------------------ исходы

    /** Игрок коснулся выхода в пирамиде. */
    public static void tryExit(ServerPlayer player) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active") || t.getBoolean("doomed") || player.level().dimension() != GOD_US) {
            return;
        }
        end(player, t);
        ModNetwork.send(player, DreadPacket.TIMER, -1);
        ModNetwork.send(player, DreadPacket.HUNTED, 0);
        ModNetwork.send(player, DreadPacket.MUSIC, 0);
        player.playNotifySound(ModSounds.EXIT.get(), SoundSource.MASTER, 1.0F, 1.0F);
        title(player, Component.translatable("title.divinedread.escaped").withStyle(ChatFormatting.WHITE),
                Component.translatable("title.divinedread.escaped.sub").withStyle(ChatFormatting.GRAY), 10, 60, 30);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        LoreProgress.unlock(player, Milestone.GOD_US_ESCAPED);
        HollowGodEvent.resetCountdown(player);
    }

    /** Игрок погиб в God Us: без 3D-скримера, сразу финал. */
    public static void onCaught(ServerPlayer player) {
        onCaught(player, null);
    }

    /** Охотник догнал игрока: 3D-скример, потом финал. */
    public static void onCaught(ServerPlayer player, @org.jetbrains.annotations.Nullable HollowGodEntity god) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active") || t.getBoolean("doomed")) {
            return;
        }
        t.putBoolean("doomed", true);
        t.putInt("doomTicks", god != null ? 0 : SCARE_TICKS);
        HUNTERS.remove(player.getUUID()); // сам исчезнет после скримера
        if (god == null) {
            discardHunter(player);
        }
        ModNetwork.send(player, DreadPacket.MUSIC, 0);
        ModNetwork.send(player, DreadPacket.TIMER, -1);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 9, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 4, false, false));
        if (god != null) {
            ModNetwork.send(player, DreadPacket.SCARE_3D, god.getId());
        } else {
            sendDoom(player);
        }
    }

    /** true, если пойманного игрока ждёт удаление мира (одиночная игра, владелец мира, включено в конфиге). */
    private static boolean deletesWorld(ServerPlayer player) {
        MinecraftServer server = player.server;
        return DreadConfig.DELETE_WORLD.get() && !server.isDedicatedServer()
                && server.isSingleplayerOwner(player.getGameProfile());
    }

    private static void sendDoom(ServerPlayer player) {
        ModNetwork.send(player, DreadPacket.SCARE,
                deletesWorld(player) ? DreadPacket.SCARE_DOOM_DELETE : DreadPacket.SCARE_DOOM_KILL);
    }

    private static void tickDoom(ServerPlayer player, CompoundTag t) {
        int doomTicks = t.getInt("doomTicks") + 1;
        t.putInt("doomTicks", doomTicks);
        if (doomTicks == SCARE_TICKS) {
            sendDoom(player);
        }
        if (deletesWorld(player)) {
            return; // мир удалит клиент после финального экрана
        }
        if (doomTicks >= DOOM_KILL_DELAY) {
            // На сервере мир не удалить: Он забирает всё, что было при игроке, и его жизнь.
            end(player, t);
            player.getInventory().clearContent();
            player.sendSystemMessage(Component.translatable("message.divinedread.god_us.taken")
                    .withStyle(ChatFormatting.DARK_RED));
            player.kill();
        }
    }

    /** Повторно показать финал или таймер после перезахода. */
    public static void onLogin(ServerPlayer player) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active")) {
            return;
        }
        if (t.getBoolean("doomed")) {
            t.putInt("doomTicks", SCARE_TICKS);
            sendDoom(player);
            return;
        }
        ModNetwork.send(player, DreadPacket.TIMER, Math.max(0, t.getInt("ticks")));
        if (t.getBoolean("hunted")) {
            ModNetwork.send(player, DreadPacket.HUNTED, 1);
            ModNetwork.send(player, DreadPacket.MUSIC, 1);
        }
    }

    public static void onLogout(ServerPlayer player) {
        discardHunter(player);
        LAST_STEP.remove(player.getUUID());
    }

    /** Смерть в God Us во время испытания засчитывается как поимка. @return true, если смерть надо отменить. */
    public static boolean onDeath(ServerPlayer player) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active") || player.level().dimension() != GOD_US) {
            return false;
        }
        player.setHealth(1.0F);
        onCaught(player);
        return true;
    }

    /** Снять отнятые секунды (странный сундук). */
    public static void stealTime(ServerPlayer player, int ticks) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active") || t.getBoolean("hunted") || t.getBoolean("doomed")) {
            return;
        }
        int left = Math.max(20, t.getInt("ticks") - ticks);
        t.putInt("ticks", left);
        ModNetwork.send(player, DreadPacket.TIMER, left);
    }

    /** Прервать испытание командой и вернуть игрока. */
    public static boolean release(ServerPlayer player) {
        CompoundTag t = trial(player);
        if (t == null || !t.getBoolean("active")) {
            return false;
        }
        end(player, t);
        ModNetwork.send(player, DreadPacket.TIMER, -1);
        ModNetwork.send(player, DreadPacket.HUNTED, 0);
        ModNetwork.send(player, DreadPacket.MUSIC, 0);
        return true;
    }

    /** Завершить испытание и вернуть игрока туда, откуда Он его забрал. */
    private static void end(ServerPlayer player, CompoundTag t) {
        discardHunter(player);
        LAST_STEP.remove(player.getUUID());
        PlayerData.persisted(player).remove(KEY);

        MinecraftServer server = player.server;
        ServerLevel target = null;
        if (t.contains("retDim")) {
            ResourceLocation dim = ResourceLocation.tryParse(t.getString("retDim"));
            if (dim != null) {
                target = server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            }
        }
        if (target != null && target.dimension() != GOD_US) {
            player.teleportTo(target, t.getDouble("retX"), t.getDouble("retY"), t.getDouble("retZ"),
                    player.getYRot(), player.getXRot());
        } else if (player.level().dimension() == GOD_US) {
            ServerLevel overworld = server.overworld();
            BlockPos spawn = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                    player.getYRot(), player.getXRot());
        }
        player.fallDistance = 0.0F;
    }

    private static void title(ServerPlayer player, Component title, Component subtitle, int in, int stay, int out) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(in, stay, out));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    private GodUsTrial() {}
}
