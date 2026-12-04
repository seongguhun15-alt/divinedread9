package com.divinedread.worldgen;

import com.divinedread.DivineDread;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Ключи worldgen-объектов. Сами структуры описаны в JSON (data/divinedread/worldgen). */
public final class ModWorldgen {
    public static final ResourceKey<Structure> ABANDONED_CHAPEL =
            ResourceKey.create(Registries.STRUCTURE, DivineDread.id("abandoned_chapel"));

    private ModWorldgen() {}
}
