package com.divinedread.registry;

import com.divinedread.DivineDread;
import com.divinedread.block.AltarBlock;
import com.divinedread.block.BellPedestalBlock;
import com.divinedread.block.HotelExitBlock;
import com.divinedread.block.ServiceBellBlock;
import com.divinedread.block.ChoirExitBlock;
import com.divinedread.block.WardrobeBlock;
import com.divinedread.block.CrucifixBlock;
import com.divinedread.block.DecalBlock;
import com.divinedread.block.FootprintBlock;
import com.divinedread.block.GlyphBlock;
import com.divinedread.block.GodUsExitBlock;
import com.divinedread.block.RelicCandleBlock;
import com.divinedread.block.StoneCrossBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, DivineDread.MODID);

    private static BlockBehaviour.Properties crossProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .strength(2.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .noOcclusion()
                .sound(SoundType.STONE);
    }

    public static final RegistryObject<Block> STONE_CROSS = BLOCKS.register("stone_cross",
            () -> new StoneCrossBlock(crossProps(), StoneCrossBlock.Variant.PLAIN));
    public static final RegistryObject<Block> RUSTED_STONE_CROSS = BLOCKS.register("rusted_stone_cross",
            () -> new StoneCrossBlock(crossProps(), StoneCrossBlock.Variant.RUSTED));
    public static final RegistryObject<Block> BLOODY_STONE_CROSS = BLOCKS.register("bloody_stone_cross",
            () -> new StoneCrossBlock(crossProps(), StoneCrossBlock.Variant.BLOODY));

    public static final RegistryObject<Block> CRUCIFIX = BLOCKS.register("crucifix",
            () -> new CrucifixBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(3.0F, 1200.0F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
                    .lightLevel(state -> state.getValue(CrucifixBlock.PART) == CrucifixBlock.Part.TOP ? 5 : 0)));

    public static final RegistryObject<Block> ALTAR = BLOCKS.register("altar",
            () -> new AltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.5F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.DEEPSLATE)
                    .lightLevel(state -> state.getValue(AltarBlock.LIT) ? 9 : 0)));

    public static final RegistryObject<Block> RELIC_CANDLE = BLOCKS.register("relic_candle",
            () -> new RelicCandleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(0.2F)
                    .noOcclusion()
                    .sound(SoundType.CANDLE)
                    .lightLevel(state -> 12)));

    // ---- Этап «Пустой Бог / God Us» ----
    private static BlockBehaviour.Properties decalProps(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .noCollission()
                .instabreak()
                .noOcclusion()
                .replaceable()
                .noLootTable()
                .pushReaction(PushReaction.DESTROY)
                .sound(SoundType.MUD);
    }

    public static final RegistryObject<Block> FOOTPRINT = BLOCKS.register("footprint",
            () -> new FootprintBlock(decalProps(MapColor.DIRT)));
    public static final RegistryObject<Block> BLOOD_SPLATTER = BLOCKS.register("blood_splatter",
            () -> new DecalBlock(decalProps(MapColor.COLOR_RED)));

    public static final RegistryObject<Block> GLYPH_STONE = BLOCKS.register("glyph_stone",
            () -> new GlyphBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .lightLevel(state -> 4)));

    public static final RegistryObject<Block> GOD_US_EXIT = BLOCKS.register("god_us_exit",
            () -> new GodUsExitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(-1.0F, 3600000.0F)
                    .noCollission()
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 15)));

    /** Могильная земля: под ней гроб. Копается лопатой, иногда отдаёт кости и мелочь. */
    public static final RegistryObject<Block> GRAVE_SOIL = BLOCKS.register("grave_soil",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.6F)
                    .sound(SoundType.ROOTED_DIRT)));

    /** Шкаф, чтобы прятаться от Filler. */
    public static final RegistryObject<Block> WARDROBE = BLOCKS.register("wardrobe",
            () -> new WardrobeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    public static final RegistryObject<Block> CHOIR_EXIT = BLOCKS.register("choir_exit",
            () -> new ChoirExitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(-1.0F, 3600000.0F)
                    .noCollission()
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 8)));

    // ---- Forever Hotel
    public static final RegistryObject<Block> SERVICE_BELL = BLOCKS.register("service_bell",
            () -> new ServiceBellBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .instabreak()
                    .noCollission()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.METAL)));
    public static final RegistryObject<Block> BELL_PEDESTAL = BLOCKS.register("bell_pedestal",
            () -> new BellPedestalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0F, 3600000.0F)
                    .noOcclusion()
                    .noLootTable()
                    .sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(BellPedestalBlock.RUNG) ? 6 : 0)));
    public static final RegistryObject<Block> HOTEL_EXIT = BLOCKS.register("hotel_exit",
            () -> new HotelExitBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(-1.0F, 3600000.0F)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.WOOD)
                    .lightLevel(state -> state.getValue(HotelExitBlock.OPEN) ? 13 : 0)));
    public static final RegistryObject<Block> HOTEL_WALLPAPER = BLOCKS.register("hotel_wallpaper",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.5F)
                    .sound(SoundType.WOOL)));
    public static final RegistryObject<Block> HOTEL_WALLPAPER_TORN = BLOCKS.register("hotel_wallpaper_torn",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.5F)
                    .sound(SoundType.WOOL)));
    public static final RegistryObject<Block> HOTEL_CARPET = BLOCKS.register("hotel_carpet",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.8F)
                    .sound(SoundType.WOOL)));

    private ModBlocks() {}
}
