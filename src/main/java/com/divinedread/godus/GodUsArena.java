package com.divinedread.godus;

import com.divinedread.DivineDread;
import com.divinedread.block.AltarBlock;
import com.divinedread.block.DecalBlock;
import com.divinedread.block.FootprintBlock;
import com.divinedread.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.List;

/**
 * Арена God Us вокруг точки прибытия. Каждое испытание строит свежую арену в новом месте измерения.
 *
 * Постройки:
 *  1. Дом Инновации (странный сундук, окровавленная кровать, подвал с лутом)
 *  2. Башня Символов (странные символы, три бога, сундуки)
 *  3. Пирамида (внутри выход)
 *  4. Колодец Молитв (сундук на дне)
 *  5. Кладбище Верующих (открытая могила с сундуком)
 *  6. Круг Веры (алтарь среди обломков колонн)
 *  7. Виселицы Сомнений
 *  8. Пустой Трон (лик за троном, книга на кафедре)
 */
public final class GodUsArena {
    private record Site(int x, int z, int radius) {}

    static final ResourceLocation LOOT_HOUSE = loot("house");
    static final ResourceLocation LOOT_STRANGE = loot("strange");
    static final ResourceLocation LOOT_BASEMENT = loot("basement");
    static final ResourceLocation LOOT_TOWER = loot("tower");
    static final ResourceLocation LOOT_WELL = loot("well");
    static final ResourceLocation LOOT_GRAVE = loot("grave");
    static final ResourceLocation LOOT_GALLOWS = loot("gallows");
    static final ResourceLocation LOOT_THRONE = loot("throne");
    static final ResourceLocation LOOT_PYRAMID = loot("pyramid");

    public static final String STRANGE_TAG = "divinedread_strange";

    private static ResourceLocation loot(String name) {
        return DivineDread.id("chests/god_us/" + name);
    }

    public static void build(ServerLevel level, int cx, int cz, RandomSource random) {
        long start = System.nanoTime();
        List<Site> sites = new ArrayList<>();
        sites.add(new Site(cx, cz, 7));

        double angle = random.nextDouble() * Math.PI * 2.0;
        int distance = 92 + random.nextInt(22);
        Site pyramid = new Site(cx + (int) Math.round(Math.cos(angle) * distance),
                cz + (int) Math.round(Math.sin(angle) * distance), 16);
        sites.add(pyramid);
        pyramid(builder(level, random, pyramid, cx, cz));

        Site house = place(random, sites, cx, cz, 8, 30, 70);
        house(builder(level, random, house, cx, cz), hint(house, pyramid));

        Site tower = place(random, sites, cx, cz, 8, 30, 95);
        tower(builder(level, random, tower, cx, cz), hint(tower, pyramid));

        Site well = place(random, sites, cx, cz, 6, 24, 95);
        well(builder(level, random, well, cx, cz), hint(well, pyramid));

        Site graveyard = place(random, sites, cx, cz, 11, 30, 100);
        graveyard(builder(level, random, graveyard, cx, cz), hint(graveyard, pyramid));

        Site circle = place(random, sites, cx, cz, 10, 30, 100);
        circle(builder(level, random, circle, cx, cz), hint(circle, pyramid));

        Site gallows = place(random, sites, cx, cz, 9, 30, 100);
        gallows(builder(level, random, gallows, cx, cz), hint(gallows, pyramid));

        Site throne = place(random, sites, cx, cz, 10, 30, 100);
        throne(builder(level, random, throne, cx, cz), hint(throne, pyramid));

        for (int i = 0; i < 28; i++) {
            Site deco = place(random, sites, cx, cz, 3, 10, 118);
            decoration(new Builder(level, random, deco.x(), GodUsTrial.GROUND_Y, deco.z(),
                    Rotation.getRandom(random)), random.nextInt(9));
        }

        arrival(new Builder(level, random, cx, GodUsTrial.GROUND_Y, cz, Rotation.NONE));
        DivineDread.LOGGER.info("God Us arena built at {} {} in {} ms", cx, cz, (System.nanoTime() - start) / 1_000_000);
    }

    private static Site place(RandomSource random, List<Site> sites, int cx, int cz, int radius, int min, int max) {
        Site candidate = null;
        for (int attempt = 0; attempt < 80; attempt++) {
            double a = random.nextDouble() * Math.PI * 2.0;
            int d = min + random.nextInt(Math.max(1, max - min));
            candidate = new Site(cx + (int) Math.round(Math.cos(a) * d), cz + (int) Math.round(Math.sin(a) * d), radius);
            boolean free = true;
            for (Site other : sites) {
                double dx = other.x() - candidate.x();
                double dz = other.z() - candidate.z();
                if (Math.sqrt(dx * dx + dz * dz) < other.radius() + radius + 5) {
                    free = false;
                    break;
                }
            }
            if (free) {
                break;
            }
        }
        sites.add(candidate);
        return candidate;
    }

    private static Builder builder(ServerLevel level, RandomSource random, Site site, int cx, int cz) {
        int dx = cx - site.x();
        int dz = cz - site.z();
        Rotation rotation;
        if (Math.abs(dx) > Math.abs(dz)) {
            rotation = dx > 0 ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90;
        } else {
            rotation = dz > 0 ? Rotation.CLOCKWISE_180 : Rotation.NONE;
        }
        return new Builder(level, random, site.x(), GodUsTrial.GROUND_Y, site.z(), rotation);
    }

    private static Component hint(Site from, Site pyramid) {
        return LoreBooks.direction(pyramid.x() - from.x(), pyramid.z() - from.z());
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("sign.divinedread." + key, args);
    }

    private static BlockState stairs(Block block, Direction facing) {
        return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, Half.BOTTOM);
    }

    private static BlockState log(Block block, Direction.Axis axis) {
        return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static void hintSign(Builder b, int x, int z, Component direction) {
        b.standingSign(x, 1, z, Direction.NORTH, t("hint.0"), t("hint.1"), direction, Component.empty());
    }

    // ================================================================== 0. Точка прибытия

    private static void arrival(Builder b) {
        b.air(-2, 1, -2, 2, 4, 2);
        b.fill(-1, 0, -1, 1, 0, 1, Blocks.COARSE_DIRT);
        b.candle(-2, 1, 0);
        b.candle(2, 1, 0);
        b.candle(0, 1, -2);
        b.blood(1, 1, 1);
        b.standingSign(0, 1, 2, Direction.NORTH, t("arrival.0"), t("arrival.1"), t("arrival.2"), t("arrival.3"));
        b.finish();
    }

    // ================================================================== 1. Дом Инновации

    private static void house(Builder b, Component hint) {
        b.clearSite(-6, -6, 6, 6, 12);

        // Подвал: оболочка x -4..4, y -5..-1, z -3..3
        b.fillMix(-4, -5, -3, 4, -1, 3, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
        b.air(-3, -4, -2, 3, -2, 2);
        b.fill(-3, -5, -2, 3, -5, 2, Blocks.COBBLED_DEEPSLATE);

        // Пол и стены
        b.fillMix(-4, 0, -3, 4, 0, 3, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS);
        for (int y = 1; y <= 3; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -3; z <= 3; z++) {
                    boolean edgeX = x == -4 || x == 4;
                    boolean edgeZ = z == -3 || z == 3;
                    if (edgeX && edgeZ) {
                        b.set(x, y, z, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
                    } else if (edgeX || edgeZ) {
                        b.set(x, y, z, y == 1 && b.random.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.SPRUCE_PLANKS);
                    } else {
                        b.set(x, y, z, Blocks.AIR);
                    }
                }
            }
        }
        b.air(0, 1, -3, 0, 2, -3); // дверной проём
        b.set(-4, 2, -1, Blocks.GLASS_PANE);
        b.set(-4, 2, 1, Blocks.AIR);
        b.set(4, 2, -1, Blocks.GLASS_PANE);
        b.set(4, 2, 1, Blocks.GLASS_PANE);
        b.set(-2, 2, -3, Blocks.GLASS_PANE);
        b.set(2, 2, -3, Blocks.AIR);
        b.set(-2, 2, 3, Blocks.GLASS_PANE);

        // Крыша и труба
        b.fill(-4, 4, -3, 4, 4, 3, Blocks.DARK_OAK_PLANKS);
        b.fill(-3, 5, -2, 3, 5, 2, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        b.fill(3, 5, 2, 3, 6, 2, Blocks.COBBLESTONE);
        b.set(3, 7, 2, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));

        // Окровавленная кровать
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
        b.set(-2, 1, 1, bed.setValue(BedBlock.PART, BedPart.FOOT));
        b.set(-2, 1, 2, bed.setValue(BedBlock.PART, BedPart.HEAD));
        b.blood(-1, 1, 1);
        b.blood(-1, 1, 2);
        b.blood(-2, 1, 0);
        b.blood(-3, 1, 0);

        // Странный сундук
        b.chest(2, 1, 2, Direction.NORTH, LOOT_STRANGE, false);
        BlockEntity strange = b.blockEntity(2, 1, 2);
        if (strange instanceof ChestBlockEntity chest) {
            chest.setCustomName(Component.translatable("container.divinedread.strange_chest")
                    .withStyle(ChatFormatting.DARK_PURPLE));
            chest.getPersistentData().putBoolean(STRANGE_TAG, true);
        }

        // «Инновации»: верстак изобретателя и его машина
        b.set(2, 1, -2, Blocks.CRAFTING_TABLE);
        b.set(3, 1, -2, Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.WEST));
        b.set(3, 1, -1, Blocks.OXIDIZED_COPPER);
        b.set(3, 2, -1, Blocks.LIGHTNING_ROD);
        b.set(3, 1, 0, Blocks.BREWING_STAND);
        b.set(3, 2, -2, Blocks.REDSTONE_LAMP);
        b.set(-3, 1, -2, Blocks.BARREL);
        b.chest(-3, 1, -1, Direction.EAST, LOOT_HOUSE, false);
        b.lectern(0, 1, 2, Direction.NORTH, LoreBooks.note("innovator", 3));
        b.hangingLantern(0, 3, 0, false);
        b.set(-3, 3, -2, Blocks.COBWEB);
        b.set(3, 3, 2, Blocks.COBWEB);

        // Люк и лестница в подвал
        b.set(3, 0, 2, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                .setValue(TrapDoorBlock.FACING, Direction.NORTH)
                .setValue(TrapDoorBlock.HALF, Half.TOP)
                .setValue(TrapDoorBlock.OPEN, false));
        for (int y = -4; y <= -1; y++) {
            b.set(3, y, 2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }

        // Подвал
        b.chest(-3, -4, 0, Direction.EAST, LOOT_BASEMENT, false, LoreBooks.note("basement", 2, hint));
        b.candle(-3, -4, -2);
        b.candle(-3, -4, 2);
        b.set(0, -4, -2, ModBlocks.BLOODY_STONE_CROSS.get().defaultBlockState()
                .setValue(com.divinedread.block.StoneCrossBlock.FACING, Direction.SOUTH));
        b.chain(0, -2, 0, Direction.Axis.Y);
        b.chain(0, -3, 0, Direction.Axis.Y);
        b.skull(0, -4, 0, Direction.NORTH, false);
        b.set(3, -2, -2, Blocks.COBWEB);
        b.set(-3, -2, 2, Blocks.COBWEB);
        b.standingLantern(2, -4, -2, true);
        b.blood(1, -4, 0);
        b.blood(-1, -4, 1);
        b.wallSign(-1, -3, -2, Direction.SOUTH, t("basement.0"), t("basement.1"), t("basement.2"), t("basement.3"));

        // Снаружи
        b.wallSign(1, 2, -4, Direction.NORTH, Component.empty(), t("house.0"), t("house.1"), Component.empty());
        hintSign(b, -3, -5, hint);
        b.finish();
    }

    // ================================================================== 2. Башня Символов

    private static void tower(Builder b, Component hint) {
        b.clearSite(-6, -6, 6, 6, 22);
        b.fill(-4, 0, -4, 4, 0, 4, Blocks.POLISHED_DEEPSLATE);

        for (int y = 1; y <= 17; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    boolean edge = x == -4 || x == 4 || z == -4 || z == 4;
                    if (!edge) {
                        b.set(x, y, z, Blocks.AIR);
                    } else if ((x == -4 || x == 4) && (z == -4 || z == 4)) {
                        b.set(x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS);
                    } else if (y > 1 && b.random.nextInt(10) < 3) {
                        b.glyph(x, y, z);
                    } else {
                        b.set(x, y, z, b.pick(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS,
                                Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES));
                    }
                }
            }
        }
        // Перекрытия этажей и крыша
        b.fill(-3, 6, -3, 3, 6, 3, Blocks.DARK_OAK_PLANKS);
        b.fill(-3, 12, -3, 3, 12, 3, Blocks.DARK_OAK_PLANKS);
        b.fill(-4, 18, -4, 4, 18, 4, Blocks.DEEPSLATE_TILES);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                boolean edge = x == -4 || x == 4 || z == -4 || z == 4;
                if (edge && (x + z) % 2 == 0) {
                    b.set(x, 19, z, Blocks.DEEPSLATE_BRICK_WALL);
                }
            }
        }
        b.standingLantern(0, 19, 0, true);
        // Лестница сквозь все этажи
        for (int y = 1; y <= 18; y++) {
            b.set(0, y, 3, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
        // Вход и бойницы
        b.air(0, 1, -4, 0, 2, -4);
        for (int y : new int[]{3, 9, 15}) {
            b.set(-4, y, 0, Blocks.IRON_BARS);
            b.set(4, y, 0, Blocks.IRON_BARS);
            b.set(0, y + 1, -4, Blocks.IRON_BARS);
        }

        // Этаж 1: Бог, который видел
        b.set(0, 1, 0, Blocks.POLISHED_BLACKSTONE);
        b.fill(0, 2, 0, 0, 3, 0, Blocks.GILDED_BLACKSTONE);
        b.chain(-1, 3, 0, Direction.Axis.X);
        b.chain(1, 3, 0, Direction.Axis.X);
        b.set(0, 4, 0, Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.NORTH));
        b.wallSign(0, 1, -1, Direction.NORTH, Component.empty(), t("god.seeing.0"), t("god.seeing.1"), Component.empty());
        b.chest(-3, 1, 3, Direction.EAST, LOOT_TOWER, false, LoreBooks.note("tower", 2));
        b.hangingLantern(2, 5, -2, true);

        // Этаж 2: Бог, который молчал
        b.set(0, 7, 0, Blocks.POLISHED_BLACKSTONE);
        b.fill(0, 8, 0, 0, 9, 0, log(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
        b.skull(0, 10, 0, Direction.NORTH, true);
        b.candle(-1, 7, -1);
        b.candle(1, 7, -1);
        b.candle(-1, 7, 1);
        b.candle(1, 7, 1);
        b.wallSign(0, 7, -1, Direction.NORTH, Component.empty(), t("god.silent.0"), t("god.silent.1"), Component.empty());
        b.chest(3, 7, 3, Direction.WEST, LOOT_TOWER, false);
        b.hangingLantern(-2, 11, 2, true);

        // Этаж 3: Бог, который ушёл (пустой постамент)
        b.set(0, 13, 0, Blocks.POLISHED_BLACKSTONE);
        b.wallSign(0, 13, -1, Direction.NORTH, Component.empty(), t("god.gone.0"), t("god.gone.1"), Component.empty());
        b.blood(1, 13, 1);
        b.chest(-3, 13, -3, Direction.EAST, LOOT_TOWER, false);
        b.hangingLantern(2, 17, -2, true);
        for (int i = 0; i < 6; i++) {
            b.glyph(-3 + b.random.nextInt(7), 12, -3 + b.random.nextInt(3)); // символы в полу
        }

        hintSign(b, -2, -6, hint);
        b.finish();
    }

    // ================================================================== 3. Пирамида с выходом

    private static void pyramid(Builder b) {
        b.clearSite(-15, -15, 15, 15, 16);
        for (int k = 0; k <= 11; k++) {
            int h = 11 - k;
            for (int x = -h; x <= h; x++) {
                for (int z = -h; z <= h; z++) {
                    Block block = b.random.nextInt(14) == 0 ? Blocks.GILDED_BLACKSTONE
                            : b.pick(Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS,
                            Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
                    b.set(x, 1 + k, z, block);
                }
            }
        }
        b.set(0, 13, 0, Blocks.CRYING_OBSIDIAN);
        b.standingLantern(0, 14, 0, true);

        // Пол внутри
        b.fill(-10, 0, -10, 10, 0, 10, Blocks.POLISHED_BLACKSTONE);

        // Коридор: вход -> поворот -> обход -> зал. Плюс тупик с сундуком.
        corridor(b, 0, -12, 0, -6);
        corridor(b, 0, -6, -6, -6);
        corridor(b, -6, -6, -6, 0);
        corridor(b, -6, 0, -4, 0);
        corridor(b, 0, -6, 6, -6);   // ложный путь
        corridor(b, 6, -6, 6, -1);
        b.chest(6, 1, -1, Direction.NORTH, LOOT_PYRAMID, false, LoreBooks.note("pyramid", 2));
        b.skull(6, 2, -1, Direction.NORTH, false);
        b.glyph(-7, 2, -6);
        b.glyph(-6, 2, -7);
        b.glyph(7, 2, -4);
        b.glyph(-7, 2, -2);

        // Зал выхода
        b.air(-3, 1, -3, 3, 4, 3);
        b.fill(-3, 0, -3, 3, 0, 3, Blocks.POLISHED_BLACKSTONE_BRICKS);
        b.fill(-1, 0, -1, 1, 0, 1, Blocks.QUARTZ_BLOCK);
        b.set(0, 1, 0, ModBlocks.GOD_US_EXIT.get());
        b.set(0, 2, 0, ModBlocks.GOD_US_EXIT.get());
        b.candle(-3, 1, -3);
        b.candle(3, 1, -3);
        b.candle(-3, 1, 3);
        b.candle(3, 1, 3);
        for (int i = -3; i <= 3; i += 2) {
            b.glyph(i, 2, 4);
            b.glyph(4, 2, i);
            b.glyph(-4, 3, i);
        }
        b.wallSign(0, 2, 3, Direction.NORTH, t("exit.0"), t("exit.1"), t("exit.2"), t("exit.3"));

        // Вход: колонны и лампы
        for (int x : new int[]{-2, 2}) {
            b.fill(x, 1, -13, x, 3, -13, Blocks.POLISHED_BLACKSTONE_WALL);
            b.standingLantern(x, 4, -13, true);
        }
        b.standingSign(1, 1, -14, Direction.NORTH, t("pyramid.0"), t("pyramid.1"), t("pyramid.2"), Component.empty());
        b.finish();
    }

    /** Коридор шириной 1 и высотой 2 по прямой между двумя точками (x или z совпадает). */
    private static void corridor(Builder b, int x1, int z1, int x2, int z2) {
        b.air(x1, 1, z1, x2, 2, z2);
    }

    // ================================================================== 4. Колодец Молитв

    private static void well(Builder b, Component hint) {
        b.clearSite(-5, -5, 5, 5, 8);
        b.fill(-3, 0, -3, 3, 0, 3, Blocks.COBBLESTONE);
        b.fillMix(-2, -5, -2, 2, 1, 2, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
        b.fill(-1, -4, -1, 1, 0, 1, Blocks.WATER);
        b.set(0, 1, 0, Blocks.AIR);
        b.set(-1, 1, 0, Blocks.AIR);
        b.set(1, 1, 0, Blocks.AIR);
        b.set(0, 1, -1, Blocks.AIR);
        b.set(0, 1, 1, Blocks.AIR);
        b.fill(-1, 1, -1, 1, 1, 1, Blocks.AIR);
        b.chest(0, -4, 0, Direction.NORTH, LOOT_WELL, true);
        // Навес и цепь
        b.fill(-2, 2, 0, -2, 3, 0, Blocks.DARK_OAK_FENCE);
        b.fill(2, 2, 0, 2, 3, 0, Blocks.DARK_OAK_FENCE);
        b.fill(-2, 4, 0, 2, 4, 0, log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        b.fill(-2, 5, -1, 2, 5, 1, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        b.chain(0, 3, 0, Direction.Axis.Y);
        b.chain(0, 2, 0, Direction.Axis.Y);
        // Молельщики: ступени лицом к колодцу и свечи
        b.set(0, 1, -4, stairs(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
        b.set(0, 1, 4, stairs(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH));
        b.set(-4, 1, 0, stairs(Blocks.STONE_BRICK_STAIRS, Direction.WEST));
        b.set(4, 1, 0, stairs(Blocks.STONE_BRICK_STAIRS, Direction.EAST));
        b.candle(-3, 1, -3);
        b.candle(3, 1, 3);
        b.candle(-3, 1, 3);
        b.standingSign(2, 1, -4, Direction.NORTH, t("well.0"), t("well.1"), t("well.2"), Component.empty());
        hintSign(b, -2, -4, hint);
        b.finish();
    }

    // ================================================================== 5. Кладбище Верующих

    private static void graveyard(Builder b, Component hint) {
        b.clearSite(-9, -8, 9, 8, 8);
        for (int x = -7; x <= 7; x++) {
            for (int z = -6; z <= 6; z++) {
                if (b.random.nextInt(4) == 0) {
                    b.set(x, 0, z, b.pick(Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT));
                }
                boolean edge = x == -7 || x == 7 || z == -6 || z == 6;
                if (edge) {
                    b.set(x, 1, z, b.random.nextInt(9) == 0 ? Blocks.AIR : Blocks.DARK_OAK_FENCE);
                }
            }
        }
        b.set(0, 1, -6, Blocks.DARK_OAK_FENCE_GATE.defaultBlockState()
                .setValue(FenceGateBlock.FACING, Direction.NORTH)
                .setValue(FenceGateBlock.OPEN, true));
        for (int x : new int[]{-7, 7}) {
            for (int z : new int[]{-6, 6}) {
                b.set(x, 2, z, Blocks.DARK_OAK_FENCE);
                b.standingLantern(x, 3, z, true);
            }
        }
        // Могилы
        for (int gx : new int[]{-5, -2, 2, 5}) {
            for (int gz : new int[]{-4, -1, 2}) {
                if (gx == 5 && gz == 2) {
                    continue; // открытая могила
                }
                b.cross(gx, 1, gz, Direction.NORTH);
                b.set(gx, 0, gz + 1, Blocks.COARSE_DIRT);
                if (b.random.nextInt(3) == 0) {
                    b.candle(gx + 1, 1, gz);
                }
            }
        }
        // Открытая могила
        b.set(5, 1, 2, ModBlocks.BLOODY_STONE_CROSS.get().defaultBlockState()
                .setValue(com.divinedread.block.StoneCrossBlock.FACING, Direction.NORTH));
        b.air(5, -1, 3, 5, 0, 4);
        b.chest(5, -2, 3, Direction.NORTH, LOOT_GRAVE, false, LoreBooks.note("grave", 2));
        b.skull(5, -2, 4, Direction.NORTH, false);
        b.set(5, 1, 5, Blocks.COARSE_DIRT);
        b.set(4, 1, 4, Blocks.DIRT);
        b.blood(4, 1, 3);
        // Распятие в глубине
        b.crucifix(0, 1, 5, Direction.NORTH);
        b.standingSign(2, 1, -7, Direction.NORTH, t("grave.0"), t("grave.1"), t("grave.2"), Component.empty());
        hintSign(b, -2, -7, hint);
        b.finish();
    }

    // ================================================================== 6. Круг Веры

    private static void circle(Builder b, Component hint) {
        b.clearSite(-9, -9, 9, 9, 10);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            int x = (int) Math.round(Math.cos(a) * 7);
            int z = (int) Math.round(Math.sin(a) * 7);
            int height = 2 + b.random.nextInt(4);
            if (b.random.nextInt(4) == 0) {
                // поваленная колонна
                for (int k = 0; k < height; k++) {
                    b.set(x + (x > 0 ? k : x < 0 ? -k : 0), 1, z + (z > 0 ? k : z < 0 ? -k : 0),
                            b.pick(Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS));
                }
            } else {
                for (int y = 1; y <= height; y++) {
                    b.set(x, y, z, b.pick(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS));
                }
                if (b.random.nextBoolean()) {
                    b.candle(x, height + 1, z);
                }
            }
        }
        b.fill(-2, 0, -2, 2, 0, 2, Blocks.POLISHED_BLACKSTONE_BRICKS);
        b.fill(-1, 0, -1, 1, 0, 1, Blocks.CHISELED_POLISHED_BLACKSTONE);
        b.set(0, 1, 0, ModBlocks.ALTAR.get().defaultBlockState().setValue(AltarBlock.LIT, true));
        b.candle(-1, 1, 0);
        b.candle(1, 1, 0);
        b.candle(0, 1, -1);
        b.crucifix(0, 1, 3, Direction.NORTH);
        b.set(-2, 1, 2, ModBlocks.BLOODY_STONE_CROSS.get().defaultBlockState()
                .setValue(com.divinedread.block.StoneCrossBlock.FACING, Direction.NORTH));
        b.set(2, 1, 2, ModBlocks.BLOODY_STONE_CROSS.get().defaultBlockState()
                .setValue(com.divinedread.block.StoneCrossBlock.FACING, Direction.NORTH));
        b.blood(0, 1, -2);
        b.blood(1, 1, -3);
        b.standingSign(0, 1, -4, Direction.NORTH, t("circle.0"), t("circle.1"), t("circle.2"), t("circle.3"));
        hintSign(b, 3, -5, hint);
        b.finish();
    }

    // ================================================================== 7. Виселицы Сомнений

    private static void gallows(Builder b, Component hint) {
        b.clearSite(-8, -5, 8, 5, 10);
        b.fill(-6, 0, -2, 6, 0, 2, Blocks.COARSE_DIRT);
        for (int gx : new int[]{-4, 0, 4}) {
            b.fill(gx - 1, 1, 0, gx - 1, 4, 0, log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
            b.fill(gx + 1, 1, 0, gx + 1, 4, 0, log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
            b.fill(gx - 1, 5, 0, gx + 1, 5, 0, log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
            b.chain(gx, 4, 0, Direction.Axis.Y);
            b.chain(gx, 3, 0, Direction.Axis.Y);
            if (gx != 4) {
                b.skull(gx, 2, 0, Direction.NORTH, gx == 0);
            }
            b.blood(gx, 1, -1);
        }
        b.set(-6, 1, 2, log(Blocks.HAY_BLOCK, Direction.Axis.Y));
        b.set(-6, 2, 2, log(Blocks.HAY_BLOCK, Direction.Axis.X));
        b.set(-5, 1, 2, log(Blocks.HAY_BLOCK, Direction.Axis.Z));
        b.standingLantern(6, 1, -2, false);
        b.chest(6, 1, 2, Direction.WEST, LOOT_GALLOWS, false, LoreBooks.note("gallows", 2));
        b.standingSign(0, 1, -3, Direction.NORTH, t("gallows.0"), t("gallows.1"), t("gallows.2"), Component.empty());
        hintSign(b, -3, -4, hint);
        b.finish();
    }

    // ================================================================== 8. Пустой Трон

    private static void throne(Builder b, Component hint) {
        b.clearSite(-7, -9, 7, 9, 12);
        b.fill(-4, 1, -3, 4, 1, 6, Blocks.POLISHED_BLACKSTONE_BRICKS);
        for (int x = -4; x <= 4; x++) {
            b.set(x, 1, -4, stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.SOUTH));
        }
        // Дорожка
        for (int z = -8; z <= -5; z++) {
            b.set(0, 1, z, Blocks.RED_CARPET);
        }
        for (int z = -3; z <= 2; z++) {
            b.set(0, 2, z, Blocks.RED_CARPET);
        }
        b.blood(1, 2, -1);
        b.blood(-1, 2, 1);
        // Трон
        b.set(0, 2, 3, stairs(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.SOUTH));
        b.set(-1, 2, 3, Blocks.POLISHED_BLACKSTONE_WALL);
        b.set(1, 2, 3, Blocks.POLISHED_BLACKSTONE_WALL);
        b.fill(-1, 2, 4, 1, 5, 4, Blocks.POLISHED_BLACKSTONE);
        b.fill(0, 6, 4, 0, 6, 4, Blocks.GILDED_BLACKSTONE);
        b.set(-1, 6, 4, Blocks.POLISHED_BLACKSTONE_WALL);
        b.set(1, 6, 4, Blocks.POLISHED_BLACKSTONE_WALL);
        // Лик за троном: белый куб, как Его голова
        b.fill(-2, 3, 6, 2, 7, 6, Blocks.WHITE_CONCRETE);
        b.fill(-1, 8, 6, 1, 8, 6, Blocks.WHITE_CONCRETE);
        b.fill(-2, 2, 6, 2, 2, 6, Blocks.POLISHED_BLACKSTONE);
        // Колонны
        for (int x : new int[]{-4, 4}) {
            for (int z : new int[]{-3, 5}) {
                b.fill(x, 2, z, x, 5, z, Blocks.POLISHED_BLACKSTONE_BRICKS);
                b.standingLantern(x, 6, z, true);
            }
        }
        b.lectern(-2, 2, 0, Direction.EAST, LoreBooks.note("throne", 3));
        b.chest(2, 2, 5, Direction.WEST, LOOT_THRONE, false);
        b.standingSign(3, 1, -6, Direction.NORTH, t("throne.0"), t("throne.1"), t("throne.2"), Component.empty());
        hintSign(b, -3, -6, hint);
        b.finish();
    }

    // ================================================================== Декор

    private static void decoration(Builder b, int kind) {
        switch (kind) {
            case 0 -> { // одинокий крест
                b.air(0, 1, 0, 0, 2, 0);
                b.cross(0, 1, 0, Direction.from2DDataValue(b.random.nextInt(4)));
                b.set(0, 0, 1, Blocks.COARSE_DIRT);
                if (b.random.nextBoolean()) {
                    b.candle(1, 1, 0);
                }
            }
            case 1 -> { // фонарный столб
                b.air(0, 1, 0, 0, 4, 0);
                b.fill(0, 1, 0, 0, 2, 0, Blocks.DARK_OAK_FENCE);
                b.standingLantern(0, 3, 0, b.random.nextBoolean());
            }
            case 2 -> { // мёртвые кусты
                for (int i = 0; i < 4; i++) {
                    int x = b.random.nextInt(5) - 2;
                    int z = b.random.nextInt(5) - 2;
                    b.set(x, 0, z, Blocks.COARSE_DIRT);
                    b.set(x, 1, z, Blocks.DEAD_BUSH);
                }
            }
            case 3 -> { // коленопреклонённый камень и свеча
                b.air(-1, 1, -1, 1, 2, 1);
                b.set(0, 1, 0, stairs(Blocks.COBBLESTONE_STAIRS, Direction.NORTH));
                b.candle(0, 1, -1);
                b.blood(1, 1, 0);
            }
            case 4 -> { // груда черепов
                b.air(-1, 1, -1, 1, 2, 1);
                b.fill(-1, 0, -1, 1, 0, 1, Blocks.COARSE_DIRT);
                b.set(0, 1, 0, Blocks.BONE_BLOCK);
                b.skull(0, 2, 0, Direction.NORTH, false);
                b.skull(1, 1, 0, Direction.EAST, false);
                b.skull(-1, 1, 1, Direction.SOUTH, b.random.nextInt(3) == 0);
            }
            case 5 -> { // следы прошлой жертвы, обрываются у черепа
                Direction heading = Direction.from2DDataValue(b.random.nextInt(4));
                int x = 0;
                int z = 0;
                int steps = 8 + b.random.nextInt(10);
                for (int i = 0; i < steps; i++) {
                    b.air(x, 1, z, x, 2, z);
                    b.set(x, 1, z, ModBlocks.FOOTPRINT.get().defaultBlockState()
                            .setValue(DecalBlock.FACING, heading)
                            .setValue(FootprintBlock.LEFT, i % 2 == 0));
                    x += heading.getStepX();
                    z += heading.getStepZ();
                    if (b.random.nextInt(5) == 0) {
                        heading = b.random.nextBoolean() ? heading.getClockWise() : heading.getCounterClockWise();
                    }
                }
                b.air(x, 1, z, x, 2, z);
                b.skull(x, 1, z, heading, false);
                b.blood(x + heading.getStepX(), 1, z + heading.getStepZ());
            }
            case 6 -> { // столб с цепями
                b.air(-1, 1, -1, 1, 5, 1);
                b.fill(0, 1, 0, 0, 4, 0, log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
                b.set(1, 4, 0, log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
                b.chain(1, 3, 0, Direction.Axis.Y);
                b.chain(1, 2, 0, Direction.Axis.Y);
                b.blood(1, 1, 0);
            }
            case 7 -> { // табличка с шёпотом
                b.air(0, 1, 0, 0, 2, 0);
                int line = b.random.nextInt(6);
                b.standingSign(0, 1, 0, Direction.from2DDataValue(b.random.nextInt(4)),
                        t("whisper." + line + ".0"), t("whisper." + line + ".1"), t("whisper." + line + ".2"),
                        Component.empty());
            }
            default -> { // потухший костёр
                b.air(-1, 1, -1, 1, 2, 1);
                b.set(0, 1, 0, Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
                b.set(1, 1, 0, log(Blocks.SPRUCE_LOG, Direction.Axis.Z));
                b.set(-1, 1, 1, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
            }
        }
        b.finish();
    }

    private GodUsArena() {}
}
