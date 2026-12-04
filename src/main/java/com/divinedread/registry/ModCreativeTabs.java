package com.divinedread.registry;

import com.divinedread.DivineDread;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DivineDread.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.divinedread"))
                    .icon(() -> new ItemStack(ModItems.CRUCIFIX.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.STONE_CROSS.get());
                        output.accept(ModItems.RUSTED_STONE_CROSS.get());
                        output.accept(ModItems.BLOODY_STONE_CROSS.get());
                        output.accept(ModItems.CRUCIFIX.get());
                        output.accept(ModItems.ALTAR.get());
                        output.accept(ModItems.RELIC_CANDLE.get());
                        output.accept(ModItems.SACRED_BOOK.get());
                        output.accept(ModItems.THORN_CROWN.get());
                        output.accept(ModItems.GLYPH_STONE.get());
                        output.accept(ModItems.FOOTPRINT.get());
                        output.accept(ModItems.BLOOD_SPLATTER.get());
                        output.accept(ModItems.GOD_US_EXIT.get());
                        output.accept(ModItems.GRAVE_SOIL.get());
                        output.accept(ModItems.WARDROBE.get());
                        output.accept(ModItems.CHOIR_EXIT.get());
                        output.accept(ModItems.SERVICE_BELL.get());
                        output.accept(ModItems.BELL_PEDESTAL.get());
                        output.accept(ModItems.HOTEL_EXIT.get());
                        output.accept(ModItems.HOTEL_WALLPAPER.get());
                        output.accept(ModItems.HOTEL_WALLPAPER_TORN.get());
                        output.accept(ModItems.HOTEL_CARPET.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
