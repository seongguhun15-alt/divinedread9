package com.divinedread.entity;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Монстры мода, чей смертельный удар с шансом 50% уносит в Forever Hotel вместо смерти. */
public final class DreadMonsters {
    public static boolean isModMonster(@Nullable Entity entity) {
        return entity instanceof AngelEntity || entity instanceof CrawlerEntity;
    }

    private DreadMonsters() {}
}
