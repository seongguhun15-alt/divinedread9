package com.divinedread.registry;

import com.divinedread.DivineDread;
import com.divinedread.godus.GodUsArena;
import com.divinedread.godus.GodUsStructureFeature;
import com.divinedread.worldgen.GraveyardFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, DivineDread.MODID);

    static {
        for (GodUsArena.Kind kind : GodUsArena.Kind.values()) {
            FEATURES.register("god_us_" + kind.name().toLowerCase(Locale.ROOT),
                    () -> new GodUsStructureFeature(NoneFeatureConfiguration.CODEC, kind));
        }
    }

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GRAVEYARD_SMALL = FEATURES.register(
            "graveyard_small", () -> new GraveyardFeature(NoneFeatureConfiguration.CODEC, GraveyardFeature.Size.SMALL));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GRAVEYARD_LARGE = FEATURES.register(
            "graveyard_large", () -> new GraveyardFeature(NoneFeatureConfiguration.CODEC, GraveyardFeature.Size.LARGE));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GRAVEYARD_GIANT = FEATURES.register(
            "graveyard_giant", () -> new GraveyardFeature(NoneFeatureConfiguration.CODEC, GraveyardFeature.Size.GIANT));

    private ModFeatures() {}
}
