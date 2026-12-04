package com.divinedread.godus;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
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
    /** Одна возможная точка на квадрат SPACING x SPACING чанков; точки не ближе SEPARATION чанков (~3 км). */
    private static final int SPACING = 220;
    private static final int SEPARATION = 188;
    private static final float CHANCE = 0.10F;

    private final GodUsArena.Kind kind;

    public GodUsStructureFeature(Codec<NoneFeatureConfiguration> codec, GodUsArena.Kind kind) {
        super(codec);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (kind == GodUsArena.Kind.RANDOM && !isChosenChunk(level.getSeed(), origin.getX() >> 4, origin.getZ() >> 4)) {
            return false;
        }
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

    /** Как раскладка деревень: в каждом квадрате один кандидат в зоне SPACING-SEPARATION, и он выпадает с шансом 10%. */
    private static boolean isChosenChunk(long seed, int chunkX, int chunkZ) {
        int rx = Math.floorDiv(chunkX, SPACING);
        int rz = Math.floorDiv(chunkZ, SPACING);
        RandomSource random = RandomSource.create(seed + rx * 341873128712L + rz * 132897987541L + 14357617L);
        int cx = rx * SPACING + random.nextInt(SPACING - SEPARATION);
        int cz = rz * SPACING + random.nextInt(SPACING - SEPARATION);
        return chunkX == cx && chunkZ == cz && random.nextFloat() < CHANCE;
    }
}
