package com.divinedread.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

/** Данные игрока в PlayerPersisted (Forge копирует их при смерти и сохраняет с игроком). */
public final class PlayerData {
    private static final String PERSISTED = "PlayerPersisted";

    /** Возвращает живой (изменяемый) тег PlayerPersisted. */
    public static CompoundTag persisted(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(PERSISTED, Tag.TAG_COMPOUND)) {
            root.put(PERSISTED, new CompoundTag());
        }
        return root.getCompound(PERSISTED);
    }

    /** Возвращает живой подтег, создавая его при необходимости. */
    public static CompoundTag section(Player player, String key) {
        CompoundTag persisted = persisted(player);
        if (!persisted.contains(key, Tag.TAG_COMPOUND)) {
            persisted.put(key, new CompoundTag());
        }
        return persisted.getCompound(key);
    }

    private PlayerData() {}
}
