package com.divinedread;

import com.divinedread.config.DreadConfig;
import com.divinedread.network.ModNetwork;
import com.divinedread.registry.ModBlocks;
import com.divinedread.registry.ModCreativeTabs;
import com.divinedread.registry.ModEntities;
import com.divinedread.registry.ModFeatures;
import com.divinedread.registry.ModItems;
import com.divinedread.registry.ModParticles;
import com.divinedread.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DivineDread.MODID)
public class DivineDread {
    public static final String MODID = "divinedread";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DivineDread() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DreadConfig.SPEC);
        ModNetwork.register();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
