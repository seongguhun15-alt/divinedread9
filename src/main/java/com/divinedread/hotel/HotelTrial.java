package com.divinedread.hotel;

import com.divinedread.DivineDread;
import com.divinedread.block.BellPedestalBlock;
import com.divinedread.block.HotelExitBlock;
import com.divinedread.entity.BaristaEntity;
import com.divinedread.event.HollowGodEvent;
import com.divinedread.event.PlayerData;
import com.divinedread.event.ReturnPoint;
import com.divinedread.event.WorldEvents;
import com.divinedread.godus.ChoirTrial;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.network.DreadPacket;
import com.divinedread.network.ModNetwork;
import com.divinedread.registry.ModBlocks;
import com.divinedread.registry.ModEntities;
import com.divinedread.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Forever Hotel. Сюда с шансом 50% уносит любой монстр мода.
 * По коридорам хромает Бариста и оставляет звоночки. Собери пять, положи на пьедесталы в лобби -
 * дверь откроется. Умер здесь - вернёшься туда, где тебя поймали.
 */
public final class HotelTrial {
    public static final ResourceKey<Level> HOTEL = ResourceKey.create(Registries.DIMENSION, DivineDread.id("forever_hotel"));
    private static final String KEY = "divinedread_hotel";
    private static final Map<UUID, UUID> BARISTAS = new HashMap<>();

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persisted = PlayerData.persisted(player);
        return persisted.contains(KEY) ? persisted.getCompound(KEY) : null;
    }

    public static boolean isActive(ServerPlayer player) {
        CompoundTag t = data(player);
        return t != null && t.getBoolean("active");
    }

    public static void clearAll() {
        BARISTAS.clear();
    }

    public static void begin(ServerPlayer player) {
        MinecraftServer server = player.server;
        ServerLevel hotel = server.getLevel(HOTEL);
        if (hotel == null) {
            DivineDread.LOGGER.error("Dimension {} is missing", HOTEL.location());
            return;
        }
        // Если игрок уже в другом испытании - закрыть его, место возврата сохранится прежнее
        HollowGodEvent.cancel(player);
        WorldEvents.cancelDance(player);
        GodUsTrial.endSilently(player);
        ChoirTrial.endSilently(player);
        ReturnPoint.remember(player);

        RandomSource random = RandomSource.create(player.getRandom().nextLong() ^ server.overworld().getGameTime());
        BlockPos origin = new BlockPos((random.nextInt(800) - 400) * 1024 + 512, HotelBuilder.FLOOR_Y,
                (random.nextInt(800) - 400) * 1024 + 512);
        HotelBuilder.Result hotelPlan = HotelBuilder.build(hotel, origin, random);

        CompoundTag t = new CompoundTag();
        t.putBoolean("active", true);
        t.putLong("spawn", hotelPlan.spawn().asLong());
        t.putLong("exit", hotelPlan.exit().asLong());
        t.putLong("barista", hotelPlan.baristaSpawn().asLong());
        t.put("pedestals", new LongArrayTag(hotelPlan.pedestals().stream().mapToLong(BlockPos::asLong).toArray()));
        t.putBoolean("opened", false);
        PlayerData.persisted(player).put(KEY, t);

        BlockPos s = hotelPlan.spawn();
        player.teleportTo(hotel, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, 180.0F, 0.0F);
        player.fallDistance = 0.0F;
        ModNetwork.send(player, DreadPacket.FADE, 40);
        spawnBarista(player, hotel, t);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 70, 30));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("title.divinedread.hotel.sub")
                .withStyle(ChatFormatting.GRAY)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("title.divinedread.hotel")
                .withStyle(ChatFormatting.GOLD)));
        player.sendSystemMessage(Component.translatable("message.divinedread.hotel.arrive")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    private static void spawnBarista(ServerPlayer player, ServerLevel level, CompoundTag t) {
        BaristaEntity barista = ModEntities.BARISTA.get().create(level);
        if (barista == null) {
            return;
        }
        BlockPos pos = BlockPos.of(t.getLong("barista"));
        barista.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        BARISTAS.put(player.getUUID(), barista.getUUID());
        level.addFreshEntity(barista);
    }

    public static void tick(ServerPlayer player) {
        CompoundTag t = data(player);
        if (t == null || !t.getBoolean("active")) {
            return;
        }
        if (player.level().dimension() != HOTEL) {
            if (player.isCreative() || player.isSpectator()) {
                end(player);
            } else {
                ServerLevel hotel = player.server.getLevel(HOTEL);
                BlockPos s = BlockPos.of(t.getLong("spawn"));
                if (hotel != null) {
                    player.teleportTo(hotel, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, player.getYRot(), 0.0F);
                }
            }
            return;
        }
        if (player.tickCount % 40 == 0) {
            UUID id = BARISTAS.get(player.getUUID());
            Entity e = id == null ? null : player.serverLevel().getEntity(id);
            if (e == null || !e.isAlive()) {
                spawnBarista(player, player.serverLevel(), t);
            }
        }
        if (player.tickCount % 20 == 0 && !t.getBoolean("opened") && countRung(player, t) >= 5) {
            open(player, t);
        }
    }

    private static int countRung(ServerPlayer player, CompoundTag t) {
        int rung = 0;
        for (long l : t.getLongArray("pedestals")) {
            BlockState state = player.level().getBlockState(BlockPos.of(l));
            if (state.is(ModBlocks.BELL_PEDESTAL.get()) && state.getValue(BellPedestalBlock.RUNG)) {
                rung++;
            }
        }
        return rung;
    }

    public static void onPedestalFilled(ServerPlayer player) {
        CompoundTag t = data(player);
        if (t == null) {
            return;
        }
        int rung = countRung(player, t);
        player.displayClientMessage(Component.translatable("message.divinedread.hotel.bells", rung, 5)
                .withStyle(ChatFormatting.GOLD), true);
        if (rung >= 5 && !t.getBoolean("opened")) {
            open(player, t);
        }
    }

    private static void open(ServerPlayer player, CompoundTag t) {
        t.putBoolean("opened", true);
        BlockPos exit = BlockPos.of(t.getLong("exit"));
        for (BlockPos p : new BlockPos[]{exit, exit.above()}) {
            BlockState state = player.level().getBlockState(p);
            if (state.is(ModBlocks.HOTEL_EXIT.get())) {
                player.level().setBlock(p, state.setValue(HotelExitBlock.OPEN, true), Block.UPDATE_ALL);
            }
        }
        player.level().playSound(null, exit, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.5F);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("title.divinedread.hotel.open.sub")
                .withStyle(ChatFormatting.GRAY)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.empty()));
    }

    public static void tryExit(ServerPlayer player) {
        CompoundTag t = data(player);
        if (t == null || !t.getBoolean("active") || !t.getBoolean("opened")) {
            return;
        }
        end(player);
        player.playNotifySound(ModSounds.EXIT.get(), SoundSource.MASTER, 1.0F, 0.9F);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 30));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("title.divinedread.hotel.escaped.sub")
                .withStyle(ChatFormatting.GRAY)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("title.divinedread.hotel.escaped")
                .withStyle(ChatFormatting.WHITE)));
    }

    public static boolean onDeath(ServerPlayer player) {
        if (!isActive(player)) {
            return false;
        }
        end(player);
        return true;
    }

    public static boolean release(ServerPlayer player) {
        if (!isActive(player)) {
            return false;
        }
        end(player);
        return true;
    }

    public static void onLogin(ServerPlayer player) {
    }

    public static void onLogout(ServerPlayer player) {
        UUID id = BARISTAS.remove(player.getUUID());
        if (id != null) {
            for (ServerLevel level : player.server.getAllLevels()) {
                Entity e = level.getEntity(id);
                if (e != null) {
                    e.discard();
                }
            }
        }
    }

    private static void end(ServerPlayer player) {
        onLogout(player);
        PlayerData.persisted(player).remove(KEY);
        ReturnPoint.restore(player);
    }

    private HotelTrial() {}
}
