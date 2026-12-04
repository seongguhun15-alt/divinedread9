package com.divinedread.entity;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Монстры мода, чей смертельный удар с шансом 50% уносит в Forever Hotel вместо смерти. */
public final class DreadMonsters {
    public static boolean isModMonster(@Nullable Entity entity) {
        return entity instanceof AngelEntity || entity instanceof CrawlerEntity;
    }

    /** Все существа мода (их нельзя ранить, но можно задержать святой водой или обмануть камертоном). */
    public static boolean isCreature(@Nullable Entity entity) {
        return entity instanceof AngelEntity || entity instanceof CrawlerEntity || entity instanceof BaristaEntity
                || entity instanceof FillerEntity || entity instanceof WatcherEntity;
    }

    private DreadMonsters() {}
}
