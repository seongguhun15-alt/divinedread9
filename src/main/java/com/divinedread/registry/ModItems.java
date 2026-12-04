package com.divinedread.registry;

import com.divinedread.DivineDread;
import com.divinedread.item.AngelsTearItem;
import com.divinedread.item.CensorBladeItem;
import com.divinedread.item.DreadArmorItem;
import com.divinedread.item.DreadDrinkItem;
import com.divinedread.item.DreadItem;
import com.divinedread.item.FaithCompassItem;
import com.divinedread.item.GraveShovelItem;
import com.divinedread.item.HolyWaterItem;
import com.divinedread.item.HotelKeyItem;
import com.divinedread.item.ModArmorMaterials;
import com.divinedread.item.SacredBookItem;
import com.divinedread.item.TuningForkItem;
import com.divinedread.item.ThornCrownItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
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

    // ---- Вещи локаций
    private static Item.Properties one() {
        return new Item.Properties().stacksTo(1);
    }

    // God Us
    public static final RegistryObject<Item> CENSOR_BLADE = ITEMS.register("censor_blade",
            () -> new CensorBladeItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> PYRAMID_SHARD = ITEMS.register("pyramid_shard",
            () -> new DreadItem(new Item.Properties()));
    public static final RegistryObject<Item> FAITH_COMPASS = ITEMS.register("faith_compass",
            () -> new FaithCompassItem(one().rarity(Rarity.UNCOMMON)));
    // Бункеры Хора
    public static final RegistryObject<Item> GAS_MASK = ITEMS.register("gas_mask",
            () -> new DreadArmorItem(ModArmorMaterials.GAS, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> SILENT_BOOTS = ITEMS.register("silent_boots",
            () -> new DreadArmorItem(ModArmorMaterials.SILENT, ArmorItem.Type.BOOTS, new Item.Properties()));
    public static final RegistryObject<Item> TUNING_FORK = ITEMS.register("tuning_fork",
            () -> new TuningForkItem(new Item.Properties().durability(24)));
    public static final RegistryObject<Item> BUNKER_RATION = ITEMS.register("bunker_ration",
            () -> new DreadItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationMod(0.7F)
                    .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 25, 0), 1.0F).build())));
    // Forever Hotel
    public static final RegistryObject<Item> HOTEL_KEY = ITEMS.register("hotel_key",
            () -> new HotelKeyItem(new Item.Properties().durability(3).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BARISTA_COFFEE = ITEMS.register("barista_coffee",
            () -> new DreadDrinkItem(new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(2)
                    .saturationMod(0.3F).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 40, 1), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 40, 0), 1.0F).build())));
    // Кладбища и обычный мир
    public static final RegistryObject<Item> GRAVE_SHOVEL = ITEMS.register("grave_shovel",
            () -> new GraveShovelItem(new Item.Properties()));
    public static final RegistryObject<Item> HOLY_WATER = ITEMS.register("holy_water",
            () -> new HolyWaterItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ANGELS_TEAR = ITEMS.register("angels_tear",
            () -> new AngelsTearItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    private ModItems() {}
}
