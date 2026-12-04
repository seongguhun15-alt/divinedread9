package com.divinedread.event;

import com.divinedread.block.CrucifixBlock;
import com.divinedread.block.StoneCrossBlock;
import com.divinedread.config.DreadConfig;
import com.divinedread.entity.ChoirMemberEntity;
import com.divinedread.entity.WatcherEntity;
import com.divinedread.godus.ChoirTrial;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.network.DreadPacket;
import com.divinedread.network.ModNetwork;
import com.divinedread.registry.ModBlocks;
import com.divinedread.registry.ModEntities;
import com.divinedread.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Случайные события в обычном мире:
 *  - кресты молча вырастают из земли за спиной игрока;
 *  - большой белый крест, вокруг семь безликих водят хоровод, потом все поворачиваются - и игрок в измерении Хора.
 */
public final class WorldEvents {
    private static final String CROSS_COUNTDOWN = "divinedread_cross_countdown";
    private static final String CHOIR_COUNTDOWN = "divinedread_choir_countdown";
    private static final String WATCHER_COUNTDOWN = "divinedread_watcher_countdown";
    private static final String MYSTIC_STARTED = "divinedread_mystic_started";
    /** Первые три дня тихо. На четвёртый день мистика начинается гарантированно. */
    public static final int MYSTIC_DAY = 4;

    public static boolean mysticDay(ServerPlayer player) {
        return player.server.overworld().getDayTime() / 24000L + 1 >= MYSTIC_DAY;
    }

    private static final int DANCE_TICKS = 300;   // 15 секунд хоровода
    private static final int STARE_TICKS = 50;    // все смотрят на игрока
    private static final int FADE_TICKS = 30;

    private static final class Dance {
        Vec3 center;
        final List<UUID> members = new ArrayList<>();
        int ticks;
    }

    private static final Map<UUID, Dance> DANCES = new HashMap<>();

    public static boolean isDancer(ServerPlayer player, ChoirMemberEntity member) {
        Dance dance = DANCES.get(player.getUUID());
        return dance != null && dance.members.contains(member.getUUID());
    }

    public static boolean isDancing(ServerPlayer player) {
        return DANCES.containsKey(player.getUUID());
    }

    public static void clearAll() {
        DANCES.clear();
    }

    // ------------------------------------------------------------------ тик

    public static void tick(ServerPlayer player) {
        Dance dance = DANCES.get(player.getUUID());
        if (dance != null) {
            tickDance(player, dance);
            return;
        }
        if (player.level().dimension() != Level.OVERWORLD || player.isSpectator() || player.isCreative()
                || GodUsTrial.isActive(player) || ChoirTrial.isActive(player) || HollowGodEvent.isActive(player)
                || com.divinedread.hotel.HotelTrial.isActive(player)) {
            return;
        }
        if (!mysticDay(player)) {
            return; // первые три дня - тишина
        }
        CompoundTag data = PlayerData.persisted(player);
        if (!data.getBoolean(MYSTIC_STARTED)) {
            // день четвёртый: кресты сразу, Пустой Бог - через пару минут
            data.putBoolean(MYSTIC_STARTED, true);
            spawnCrosses(player);
            HollowGodEvent.setCountdown(player, (2 + player.getRandom().nextInt(3)) * 60 * 20);
            return;
        }
        if (DreadConfig.CROSSES_ENABLED.get() && countdown(player, data, CROSS_COUNTDOWN,
                DreadConfig.CROSSES_MIN_MINUTES.get(), DreadConfig.CROSSES_MAX_MINUTES.get())) {
            spawnCrosses(player);
        }
        if (player.level().isNight() && countdown(player, data, WATCHER_COUNTDOWN, 15, 35)) {
            spawnWatcher(player);
        }
        if (DreadConfig.CHOIR_ENABLED.get() && countdown(player, data, CHOIR_COUNTDOWN,
                DreadConfig.CHOIR_MIN_MINUTES.get(), DreadConfig.CHOIR_MAX_MINUTES.get())) {
            startDance(player);
        }
    }

    /** true, когда отсчёт дошёл до нуля (и сразу заводится новый). */
    private static boolean countdown(ServerPlayer player, CompoundTag data, String key, int min, int max) {
        int left = data.getInt(key);
        if (left <= 0) {
            data.putInt(key, randomTicks(player, min, max));
            return false;
        }
        if (--left <= 0) {
            data.putInt(key, randomTicks(player, min, max));
            return true;
        }
        data.putInt(key, left);
        return false;
    }

    private static int randomTicks(ServerPlayer player, int min, int max) {
        int hi = Math.max(min, max);
        return (min + player.getRandom().nextInt(hi - min + 1)) * 60 * 20;
    }

    public static void resetChoirCountdown(ServerPlayer player) {
        PlayerData.persisted(player).putInt(CHOIR_COUNTDOWN, randomTicks(player,
                DreadConfig.CHOIR_MIN_MINUTES.get(), DreadConfig.CHOIR_MAX_MINUTES.get()));
    }

    // ------------------------------------------------------------------ кресты

    /** Несколько крестов вырастают за спиной игрока. */
    public static int spawnCrosses(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        RandomSource random = player.getRandom();
        int count = 1 + random.nextInt(4);
        int placed = 0;
        double behind = Math.toRadians(player.getYRot() + 90.0); // противоположно взгляду
        for (int attempt = 0; attempt < count * 6 && placed < count; attempt++) {
            double angle = behind + (random.nextDouble() - 0.5) * Math.toRadians(140);
            double dist = 8 + random.nextDouble() * 14;
            int x = Mth.floor(player.getX() + Math.cos(angle) * dist);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * dist);
            BlockPos probe = new BlockPos(x, player.getBlockY(), z);
            if (!level.hasChunkAt(probe)) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos below = pos.below();
            if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                    || !level.getFluidState(pos).isEmpty()) {
                continue;
            }
            Direction facing = Direction.fromYRot(Math.toDegrees(Math.atan2(player.getZ() - z, player.getX() - x)) - 90.0);
            if (random.nextInt(6) == 0 && level.getBlockState(pos.above()).isAir() && level.getBlockState(pos.above(2)).isAir()) {
                BlockState base = ModBlocks.CRUCIFIX.get().defaultBlockState().setValue(CrucifixBlock.FACING, facing);
                level.setBlock(pos, base.setValue(CrucifixBlock.PART, CrucifixBlock.Part.BOTTOM), Block.UPDATE_ALL);
                level.setBlock(pos.above(), base.setValue(CrucifixBlock.PART, CrucifixBlock.Part.MIDDLE), Block.UPDATE_ALL);
                level.setBlock(pos.above(2), base.setValue(CrucifixBlock.PART, CrucifixBlock.Part.TOP), Block.UPDATE_ALL);
            } else {
                Block cross = switch (random.nextInt(4)) {
                    case 0 -> ModBlocks.RUSTED_STONE_CROSS.get();
                    case 1 -> ModBlocks.BLOODY_STONE_CROSS.get();
                    default -> ModBlocks.STONE_CROSS.get();
                };
                level.setBlock(pos, cross.defaultBlockState().setValue(StoneCrossBlock.FACING, facing), Block.UPDATE_ALL);
            }
            placed++;
        }
        if (placed > 0) {
            player.playNotifySound(ModSounds.WHISPER.get(), SoundSource.AMBIENT, 0.35F, 0.7F);
        }
        return placed;
    }

    // ------------------------------------------------------------------ Наблюдатель

    /** Ночью вдали встаёт Наблюдатель и смотрит на игрока. */
    public static boolean spawnWatcher(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        RandomSource random = player.getRandom();
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double dist = 42 + random.nextDouble() * 18;
            int x = Mth.floor(player.getX() + Math.cos(angle) * dist);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * dist);
            if (!level.hasChunkAt(new BlockPos(x, player.getBlockY(), z))) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!level.getFluidState(new BlockPos(x, y - 1, z)).isEmpty()) {
                continue;
            }
            WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
            if (watcher == null) {
                return false;
            }
            watcher.moveTo(x + 0.5, y, z + 0.5, 0.0F, 0.0F);
            watcher.setTarget(player);
            level.addFreshEntity(watcher);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ хоровод

    public static boolean startDance(ServerPlayer player) {
        if (DANCES.containsKey(player.getUUID()) || player.level().dimension() != Level.OVERWORLD) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        double len = Math.max(1.0E-3, Math.sqrt(look.x * look.x + look.z * look.z));
        int cx = Mth.floor(player.getX() + look.x / len * 24);
        int cz = Mth.floor(player.getZ() + look.z / len * 24);
        if (!level.hasChunkAt(new BlockPos(cx, player.getBlockY(), cz))) {
            return false;
        }
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz) - 1;
        buildCross(level, cx, ground, cz);

        Dance dance = new Dance();
        dance.center = new Vec3(cx + 0.5, ground + 1, cz + 0.5);
        for (int i = 0; i < ChoirMemberEntity.COUNT; i++) {
            ChoirMemberEntity member = ModEntities.CHOIR_MEMBER.get().create(level);
            if (member == null) {
                continue;
            }
            member.setup(player, dance.center, i);
            dance.members.add(member.getUUID());
            level.addFreshEntity(member);
        }
        DANCES.put(player.getUUID(), dance);
        return true;
    }

    /** Большой белый крест с золотом, свечами и фонарями на цепях. */
    private static void buildCross(ServerLevel level, int cx, int g, int cz) {
        // расчистить круг для хоровода
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                if (x * x + z * z > 49) {
                    continue;
                }
                for (int y = 1; y <= 4; y++) {
                    BlockPos p = new BlockPos(cx + x, g + y, cz + z);
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                BlockPos floor = new BlockPos(cx + x, g, cz + z);
                if (level.getBlockState(floor).canBeReplaced()) {
                    level.setBlock(floor, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        // ступенчатое основание
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                boolean edge = Math.abs(x) == 2 || Math.abs(z) == 2;
                put(level, cx + x, g, cz + z, edge ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_BRICKS);
                if (!edge) {
                    put(level, cx + x, g + 1, cz + z, Blocks.QUARTZ_BRICKS);
                }
            }
        }
        put(level, cx, g + 2, cz, Blocks.GOLD_BLOCK);
        for (int[] c : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            level.setBlock(new BlockPos(cx + c[0], g + 1, cz + c[1]), ModBlocks.RELIC_CANDLE.get().defaultBlockState(),
                    Block.UPDATE_ALL);
        }
        // ствол, перекладина, навершие
        for (int y = 3; y <= 14; y++) {
            put(level, cx, g + y, cz, Blocks.QUARTZ_PILLAR);
        }
        for (int x = -4; x <= 4; x++) {
            if (x != 0) {
                level.setBlock(new BlockPos(cx + x, g + 11, cz), Blocks.QUARTZ_PILLAR.defaultBlockState()
                        .setValue(BlockStateProperties.AXIS, Direction.Axis.X), Block.UPDATE_ALL);
            }
        }
        put(level, cx, g + 11, cz, Blocks.GOLD_BLOCK);
        put(level, cx - 5, g + 11, cz, Blocks.GOLD_BLOCK);
        put(level, cx + 5, g + 11, cz, Blocks.GOLD_BLOCK);
        put(level, cx, g + 15, cz, Blocks.GOLD_BLOCK);
        // фонари на цепях
        for (int x : new int[]{-4, 4}) {
            level.setBlock(new BlockPos(cx + x, g + 10, cz), Blocks.CHAIN.defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(new BlockPos(cx + x, g + 9, cz), Blocks.SOUL_LANTERN.defaultBlockState()
                    .setValue(BlockStateProperties.HANGING, true), Block.UPDATE_ALL);
        }
    }

    private static void put(ServerLevel level, int x, int y, int z, Block block) {
        level.setBlock(new BlockPos(x, y, z), block.defaultBlockState(), Block.UPDATE_ALL);
    }

    private static void tickDance(ServerPlayer player, Dance dance) {
        if (!player.isAlive() || player.level().dimension() != Level.OVERWORLD) {
            cancelDance(player);
            return;
        }
        ServerLevel level = player.serverLevel();
        dance.ticks++;
        if (dance.ticks < DANCE_TICKS && dance.ticks % 70 == 1) {
            level.playSound(null, dance.center.x, dance.center.y, dance.center.z, ModSounds.CHOIR_CHANT.get(),
                    SoundSource.HOSTILE, 3.0F, 1.0F);
        }
        if (dance.ticks == DANCE_TICKS) {
            for (UUID id : dance.members) {
                if (level.getEntity(id) instanceof ChoirMemberEntity member) {
                    member.setStaring(true);
                }
            }
            player.playNotifySound(ModSounds.WHISPER.get(), SoundSource.HOSTILE, 1.0F, 0.5F);
        }
        if (dance.ticks == DANCE_TICKS + STARE_TICKS) {
            ModNetwork.send(player, DreadPacket.FADE, FADE_TICKS + 20);
        }
        if (dance.ticks >= DANCE_TICKS + STARE_TICKS + FADE_TICKS) {
            cancelDance(player);
            ChoirTrial.begin(player);
        }
    }

    public static void cancelDance(ServerPlayer player) {
        Dance dance = DANCES.remove(player.getUUID());
        if (dance == null) {
            return;
        }
        for (UUID id : dance.members) {
            Entity e = player.serverLevel().getEntity(id);
            if (e != null) {
                e.discard();
            }
        }
    }

    private WorldEvents() {}
}
