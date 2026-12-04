package com.divinedread.godus;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Постройка God Us при генерации мира. Ставится в центр чанка, чтобы не вылезать за разрешённую область
 * (генерация может писать в соседние чанки, до 16 блоков от краёв своего).
 * Частота задаётся в placed_feature (rarity_filter).
 */
public class GodUsStructureFeature extends Feature<NoneFeatureConfiguration> {
    private final GodUsArena.Kind kind;

    public GodUsStructureFeature(Codec<NoneFeatureConfiguration> codec, GodUsArena.Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int x = (origin.getX() & ~15) + 8;
        int z = (origin.getZ() & ~15) + 8;
        if (kind == GodUsArena.Kind.DECORATION) {
            x += context.random().nextInt(9) - 4;
            z += context.random().nextInt(9) - 4;
        }
        Builder b = new Builder(level, context.random(), x, GodUsTrial.GROUND_Y, z, Rotation.getRandom(context.random()));
        GodUsArena.generate(kind, b);
        return true;
    }
}
