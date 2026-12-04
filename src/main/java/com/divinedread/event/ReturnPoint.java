package com.divinedread.event;

import com.divinedread.godus.ChoirTrial;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.hotel.HotelTrial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Место, откуда игрока забрали в измерение мода. Одно на все измерения:
 * если из Хора попасть в Отель, вернёт всё равно туда, где тебя поймали в обычном мире.
 */
public final class ReturnPoint {
    private static final String KEY = "divinedread_return";

    public static boolean isModDimension(ResourceKey<Level> dim) {
        return dim == GodUsTrial.GOD_US || dim == ChoirTrial.CHOIR || dim == HotelTrial.HOTEL;
    }

    /** Запомнить текущее место, если игрок сейчас в обычном измерении. */
    public static void remember(ServerPlayer player) {
        if (isModDimension(player.level().dimension())) {
            return;
        }
        CompoundTag t = new CompoundTag();
        t.putString("dim", player.level().dimension().location().toString());
        t.putDouble("x", player.getX());
        t.putDouble("y", player.getY());
        t.putDouble("z", player.getZ());
        t.putFloat("yaw", player.getYRot());
        PlayerData.persisted(player).put(KEY, t);
    }

    /** Вернуть игрока туда, где его забрали (на безопасную высоту), и забыть место. */
    public static void restore(ServerPlayer player) {
        CompoundTag t = PlayerData.persisted(player).getCompound(KEY);
        PlayerData.persisted(player).remove(KEY);
        ServerLevel target = null;
        if (t.contains("dim")) {
            ResourceLocation dim = ResourceLocation.tryParse(t.getString("dim"));
            if (dim != null) {
                target = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            }
        }
        Vec3 pos;
        float yaw = player.getYRot();
        if (target == null || isModDimension(target.dimension())) {
            target = player.server.overworld();
            BlockPos spawn = target.getSharedSpawnPos();
            pos = new Vec3(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
        } else {
            pos = new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
            yaw = t.getFloat("yaw");
        }
        pos = safe(target, pos);
        player.teleportTo(target, pos.x, pos.y, pos.z, yaw, 0.0F);
        player.fallDistance = 0.0F;
    }

    /** То же место, но если там стена или под ногами яма - на поверхность в той же точке. */
    private static Vec3 safe(ServerLevel level, Vec3 pos) {
        BlockPos feet = BlockPos.containing(pos);
        level.getChunk(feet.getX() >> 4, feet.getZ() >> 4);
        boolean free = level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty();
        boolean ground = false;
        for (int i = 1; i <= 3 && !ground; i++) {
            BlockPos below = feet.below(i);
            ground = !level.getBlockState(below).getCollisionShape(level, below).isEmpty();
        }
        if (free && ground) {
            return pos;
        }
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ());
        return new Vec3(pos.x, top, pos.z);
    }

    private ReturnPoint() {}
}
