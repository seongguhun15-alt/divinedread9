package com.divinedread.registry;

import com.divinedread.DivineDread;
import com.divinedread.item.SacredBookItem;
import com.divinedread.item.ThornCrownItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DivineDread.MODID);

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static final RegistryObject<Item> STONE_CROSS = blockItem("stone_cross", ModBlocks.STONE_CROSS);
    public static final RegistryObject<Item> RUSTED_STONE_CROSS = blockItem("rusted_stone_cross", ModBlocks.RUSTED_STONE_CROSS);
    public static final RegistryObject<Item> BLOODY_STONE_CROSS = blockItem("bloody_stone_cross", ModBlocks.BLOODY_STONE_CROSS);
    public static final RegistryObject<Item> CRUCIFIX = blockItem("crucifix", ModBlocks.CRUCIFIX);
    public static final RegistryObject<Item> ALTAR = blockItem("altar", ModBlocks.ALTAR);
    public static final RegistryObject<Item> RELIC_CANDLE = blockItem("relic_candle", ModBlocks.RELIC_CANDLE);

    public static final RegistryObject<Item> FOOTPRINT = blockItem("footprint", ModBlocks.FOOTPRINT);
    public static final RegistryObject<Item> BLOOD_SPLATTER = blockItem("blood_splatter", ModBlocks.BLOOD_SPLATTER);
    public static final RegistryObject<Item> GLYPH_STONE = blockItem("glyph_stone", ModBlocks.GLYPH_STONE);
    public static final RegistryObject<Item> GOD_US_EXIT = blockItem("god_us_exit", ModBlocks.GOD_US_EXIT);

    public static final RegistryObject<Item> GRAVE_SOIL = blockItem("grave_soil", ModBlocks.GRAVE_SOIL);

    public static final RegistryObject<Item> WARDROBE = ITEMS.register("wardrobe",
            () -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.WARDROBE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CHOIR_EXIT = blockItem("choir_exit", ModBlocks.CHOIR_EXIT);

    public static final RegistryObject<Item> SERVICE_BELL = blockItem("service_bell", ModBlocks.SERVICE_BELL);
    public static final RegistryObject<Item> BELL_PEDESTAL = blockItem("bell_pedestal", ModBlocks.BELL_PEDESTAL);
    public static final RegistryObject<Item> HOTEL_EXIT = blockItem("hotel_exit", ModBlocks.HOTEL_EXIT);
    public static final RegistryObject<Item> HOTEL_WALLPAPER = blockItem("hotel_wallpaper", ModBlocks.HOTEL_WALLPAPER);
    public static final RegistryObject<Item> HOTEL_WALLPAPER_TORN = blockItem("hotel_wallpaper_torn", ModBlocks.HOTEL_WALLPAPER_TORN);
    public static final RegistryObject<Item> HOTEL_CARPET = blockItem("hotel_carpet", ModBlocks.HOTEL_CARPET);

    public static final RegistryObject<Item> SACRED_BOOK = ITEMS.register("sacred_book",
            () -> new SacredBookItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THORN_CROWN = ITEMS.register("thorn_crown",
            () -> new ThornCrownItem(new Item.Properties().rarity(Rarity.RARE)));

    private ModItems() {}
}
