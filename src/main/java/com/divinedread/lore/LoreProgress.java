package com.divinedread.lore;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Прогресс игрока хранится в persistent data (переживает смерть). */
public final class LoreProgress {
    // Совпадает с Player.PERSISTED_NBT_TAG в Forge: эти данные копируются при смерти.
    private static final String PERSISTED = "PlayerPersisted";
    private static final String KEY = "divinedread_milestones";

    public static int mask(Player player) {
        return player.getPersistentData().getCompound(PERSISTED).getInt(KEY);
    }

    public static boolean has(Player player, Milestone milestone) {
        return (mask(player) & milestone.bit()) != 0;
    }

    /** @return true, если веха открыта только что. */
    public static boolean unlock(ServerPlayer player, Milestone milestone) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(PERSISTED);
        int current = persisted.getInt(KEY);
        if ((current & milestone.bit()) != 0) {
            return false;
        }
        persisted.putInt(KEY, current | milestone.bit());
        root.put(PERSISTED, persisted);
        player.displayClientMessage(
                Component.translatable("message.divinedread.page_unlocked").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC),
                true);
        return true;
    }

    private LoreProgress() {}
}
