package com.divinedread.godus;

import com.divinedread.block.WardrobeBlock;
import com.divinedread.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Лабиринт бункеров Хора. Сетка GRID x GRID комнат по CELL блоков, стены общие.
 * Путь строится «бэктрекером»: между любыми двумя комнатами ровно один путь, выход один,
 * в самой дальней от старта комнате. Комнаты жилые: здесь когда-то кипела жизнь.
 */
public final class ChoirMaze {
    public static final int GRID = 9;
    public static final int CELL = 8;
    public static final int FLOOR_Y = 40;
    public static final int HEIGHT = 5; // от пола до потолка

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public record Result(BlockPos start, BlockPos exit, BlockPos fillerSpawn) {}

    private enum Room { BARRACKS, KITCHEN, MESS, STORAGE, RADIO, INFIRMARY, WORKSHOP, SHOWERS, CHAPEL, CORRIDOR }

    /** Центр случайной комнаты (для блужданий Filler). */
    public static Vec3 randomCellCenter(BlockPos origin, RandomSource random) {
        int i = random.nextInt(GRID);
        int j = random.nextInt(GRID);
        return new Vec3(origin.getX() + i * CELL + CELL / 2.0 + 0.5, FLOOR_Y + 1, origin.getZ() + j * CELL + CELL / 2.0 + 0.5);
    }

    private static BlockPos cellCenter(BlockPos origin, int i, int j) {
        return new BlockPos(origin.getX() + i * CELL + CELL / 2, FLOOR_Y + 1, origin.getZ() + j * CELL + CELL / 2);
    }

    public static Result build(ServerLevel level, BlockPos origin, RandomSource random) {
        // ---- лабиринт: east[i][j] - проход в (i+1, j), south[i][j] - проход в (i, j+1)
        boolean[][] east = new boolean[GRID][GRID];
        boolean[][] south = new boolean[GRID][GRID];
        boolean[][] seen = new boolean[GRID][GRID];
        ArrayDeque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{0, 0});
        seen[0][0] = true;
        while (!stack.isEmpty()) {
            int[] c = stack.peek();
            List<int[]> next = new ArrayList<>();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int ni = c[0] + d[0];
                int nj = c[1] + d[1];
                if (ni >= 0 && nj >= 0 && ni < GRID && nj < GRID && !seen[ni][nj]) {
                    next.add(new int[]{ni, nj, d[0], d[1]});
                }
            }
            if (next.isEmpty()) {
                stack.pop();
                continue;
            }
            int[] n = next.get(random.nextInt(next.size()));
            if (n[2] == 1) east[c[0]][c[1]] = true;
            if (n[2] == -1) east[n[0]][n[1]] = true;
            if (n[3] == 1) south[c[0]][c[1]] = true;
            if (n[3] == -1) south[n[0]][n[1]] = true;
            seen[n[0]][n[1]] = true;
            stack.push(new int[]{n[0], n[1]});
        }

        // ---- самая дальняя комната от старта (поиск в ширину)
        int[][] dist = new int[GRID][GRID];
        for (int[] row : dist) {
            java.util.Arrays.fill(row, -1);
        }
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0});
        dist[0][0] = 0;
        int[] far = {0, 0};
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            int i = c[0];
            int j = c[1];
            if (dist[i][j] > dist[far[0]][far[1]]) {
                far = c;
            }
            int[][] links = {
                    {i + 1, j, (i < GRID - 1 && east[i][j]) ? 1 : 0},
                    {i - 1, j, (i > 0 && east[i - 1][j]) ? 1 : 0},
                    {i, j + 1, (j < GRID - 1 && south[i][j]) ? 1 : 0},
                    {i, j - 1, (j > 0 && south[i][j - 1]) ? 1 : 0}};
            for (int[] l : links) {
                if (l[2] == 1 && dist[l[0]][l[1]] < 0) {
                    dist[l[0]][l[1]] = dist[i][j] + 1;
                    queue.add(new int[]{l[0], l[1]});
                }
            }
        }

        // ---- оболочка: весь объём - бетон, потом вырезаем комнаты
        int size = GRID * CELL;
        int ox = origin.getX();
        int oz = origin.getZ();
        for (int x = 0; x <= size; x++) {
            for (int z = 0; z <= size; z++) {
                set(level, ox + x, FLOOR_Y, oz + z, floor(random));
                for (int y = 1; y < HEIGHT; y++) {
                    set(level, ox + x, FLOOR_Y + y, oz + z, y == 1 ? Blocks.GRAY_CONCRETE.defaultBlockState()
                            : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
                }
                set(level, ox + x, FLOOR_Y + HEIGHT, oz + z, Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }

        // ---- комнаты и проходы
        for (int i = 0; i < GRID; i++) {
            for (int j = 0; j < GRID; j++) {
                int x0 = ox + i * CELL;
                int z0 = oz + j * CELL;
                for (int x = 1; x < CELL; x++) {
                    for (int z = 1; z < CELL; z++) {
                        for (int y = 1; y < HEIGHT; y++) {
                            set(level, x0 + x, FLOOR_Y + y, z0 + z, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                if (i < GRID - 1 && east[i][j]) {
                    doorway(level, x0 + CELL, z0 + 3, true);
                }
                if (j < GRID - 1 && south[i][j]) {
                    doorway(level, x0 + 3, z0 + CELL, false);
                }
            }
        }

        // ---- обстановка
        List<Room> rooms = new ArrayList<>();
        for (Room r : Room.values()) {
            rooms.add(r);
        }
        for (int i = 0; i < GRID; i++) {
            for (int j = 0; j < GRID; j++) {
                int x0 = ox + i * CELL;
                int z0 = oz + j * CELL;
                boolean lit = random.nextInt(10) < 6;
                if (lit) {
                    set(level, x0 + 4, FLOOR_Y + HEIGHT, z0 + 4, Blocks.SEA_LANTERN.defaultBlockState());
                } else if (random.nextBoolean()) {
                    set(level, x0 + 4, FLOOR_Y + HEIGHT - 1, z0 + 4, Blocks.LANTERN.defaultBlockState()
                            .setValue(BlockStateProperties.HANGING, true));
                }
                if (i == 0 && j == 0) {
                    startRoom(level, x0, z0);
                } else if (i == far[0] && j == far[1]) {
                    exitRoom(level, x0, z0, east, south, i, j);
                } else {
                    Collections.shuffle(rooms, new java.util.Random(random.nextLong()));
                    furnish(level, random, rooms.get(0), x0, z0);
                }
            }
        }

        BlockPos start = cellCenter(origin, 0, 0);
        BlockPos exit = cellCenter(origin, far[0], far[1]);
        // Filler появляется в комнате на полпути к выходу, чтобы не сразу у старта
        int[] mid = far;
        for (int i = 0; i < GRID; i++) {
            for (int j = 0; j < GRID; j++) {
                if (dist[i][j] >= dist[far[0]][far[1]] / 2 && dist[i][j] <= dist[far[0]][far[1]] / 2 + 2
                        && (i + j) > 4) {
                    mid = new int[]{i, j};
                }
            }
        }
        return new Result(start, exit, cellCenter(origin, mid[0], mid[1]));
    }

    private static BlockState floor(RandomSource random) {
        int k = random.nextInt(10);
        return (k < 6 ? Blocks.POLISHED_ANDESITE : k < 9 ? Blocks.SMOOTH_STONE : Blocks.CRACKED_STONE_BRICKS)
                .defaultBlockState();
    }

    /** Проход 2 блока шириной и 3 высотой; рама из гладкого камня. */
    private static void doorway(ServerLevel level, int x, int z, boolean alongZ) {
        for (int k = 0; k < 2; k++) {
            for (int y = 1; y <= 3; y++) {
                if (alongZ) {
                    set(level, x, FLOOR_Y + y, z + k, Blocks.AIR.defaultBlockState());
                } else {
                    set(level, x + k, FLOOR_Y + y, z, Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int k = -1; k <= 2; k++) {
            if (alongZ) {
                set(level, x, FLOOR_Y + 4, z + k, Blocks.IRON_BLOCK.defaultBlockState());
            } else {
                set(level, x + k, FLOOR_Y + 4, z, Blocks.IRON_BLOCK.defaultBlockState());
            }
        }
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, FLAGS);
    }

    private static void set(ServerLevel level, int x0, int z0, int x, int y, int z, BlockState state) {
        set(level, x0 + x, FLOOR_Y + y, z0 + z, state);
    }

    private static BlockState face(Block block, Direction facing) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    /** Шкаф у стены: x, z - угол комнаты (1..7), facing - куда открыта дверца. */
    private static void wardrobe(ServerLevel level, int x0, int z0, int x, int z, Direction facing) {
        BlockState base = ModBlocks.WARDROBE.get().defaultBlockState()
                .setValue(WardrobeBlock.FACING, facing)
                .setValue(WardrobeBlock.OPEN, true);
        set(level, x0, z0, x, 1, z, base.setValue(WardrobeBlock.HALF, DoubleBlockHalf.LOWER));
        set(level, x0, z0, x, 2, z, base.setValue(WardrobeBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private static void chest(ServerLevel level, RandomSource random, int x0, int z0, int x, int z, Direction facing) {
        set(level, x0, z0, x, 1, z, face(Blocks.CHEST, facing));
        RandomizableContainerBlockEntity.setLootTable(level, random, new BlockPos(x0 + x, FLOOR_Y + 1, z0 + z),
                com.divinedread.DivineDread.id("chests/choir/bunker"));
    }

    private static void bed(ServerLevel level, int x0, int z0, int x, int z, Block bed) {
        set(level, x0, z0, x, 1, z, bed.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH)
                .setValue(BedBlock.PART, BedPart.FOOT));
        set(level, x0, z0, x, 1, z + 1, bed.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH)
                .setValue(BedBlock.PART, BedPart.HEAD));
    }

    // Мебель ставится по углам и вдоль стен, середины стен (3..5) свободны - там проходы.
    private static void furnish(ServerLevel level, RandomSource random, Room room, int x0, int z0) {
        switch (room) {
            case BARRACKS -> {
                bed(level, x0, z0, 1, 1, Blocks.GREEN_BED);
                set(level, x0, z0, 1, 3, 1, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
                bed(level, x0, z0, 7, 1, Blocks.GREEN_BED);
                bed(level, x0, z0, 7, 6, Blocks.BROWN_BED);
                wardrobe(level, x0, z0, 1, 7, Direction.NORTH);
                wardrobe(level, x0, z0, 2, 7, Direction.NORTH);
                set(level, x0, z0, 6, 1, 7, Blocks.BARREL.defaultBlockState());
                set(level, x0, z0, 2, 1, 1, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
            }
            case KITCHEN -> {
                set(level, x0, z0, 1, 1, 1, face(Blocks.SMOKER, Direction.SOUTH));
                set(level, x0, z0, 2, 1, 1, face(Blocks.FURNACE, Direction.SOUTH));
                set(level, x0, z0, 6, 1, 1, Blocks.WATER_CAULDRON.defaultBlockState()
                        .setValue(BlockStateProperties.LEVEL_CAULDRON, 2));
                set(level, x0, z0, 7, 1, 1, Blocks.BARREL.defaultBlockState());
                set(level, x0, z0, 7, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
                set(level, x0, z0, 1, 1, 6, Blocks.SPRUCE_PLANKS.defaultBlockState());
                set(level, x0, z0, 1, 2, 6, Blocks.CAKE.defaultBlockState().setValue(CakeBlock.BITES, 3));
                set(level, x0, z0, 1, 1, 7, Blocks.SPRUCE_PLANKS.defaultBlockState());
                set(level, x0, z0, 1, 2, 7, Blocks.FLOWER_POT.defaultBlockState());
                chest(level, random, x0, z0, 7, 7, Direction.WEST);
                wardrobe(level, x0, z0, 7, 6, Direction.WEST);
            }
            case MESS -> {
                for (int x = 2; x <= 6; x++) {
                    set(level, x0, z0, x, 1, 4, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                    if (x != 4) {
                        set(level, x0, z0, x, 1, 3, Blocks.SPRUCE_STAIRS.defaultBlockState()
                                .setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.BOTTOM));
                        set(level, x0, z0, x, 1, 5, Blocks.SPRUCE_STAIRS.defaultBlockState()
                                .setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.BOTTOM));
                    }
                }
                set(level, x0, z0, 3, 2, 4, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
                set(level, x0, z0, 5, 2, 4, Blocks.FLOWER_POT.defaultBlockState());
                set(level, x0, z0, 1, 1, 1, Blocks.BARREL.defaultBlockState());
                wardrobe(level, x0, z0, 7, 7, Direction.WEST);
            }
            case STORAGE -> {
                for (int[] c : new int[][]{{1, 1}, {2, 1}, {1, 2}, {7, 1}, {7, 2}, {6, 7}, {7, 7}}) {
                    set(level, x0, z0, c[0], 1, c[1], random.nextBoolean() ? Blocks.BARREL.defaultBlockState()
                            : Blocks.OAK_PLANKS.defaultBlockState());
                    if (random.nextBoolean()) {
                        set(level, x0, z0, c[0], 2, c[1], Blocks.BARREL.defaultBlockState());
                    }
                }
                chest(level, random, x0, z0, 1, 7, Direction.EAST);
                wardrobe(level, x0, z0, 2, 7, Direction.NORTH);
            }
            case RADIO -> {
                set(level, x0, z0, 1, 1, 1, Blocks.NOTE_BLOCK.defaultBlockState());
                set(level, x0, z0, 2, 1, 1, Blocks.JUKEBOX.defaultBlockState());
                set(level, x0, z0, 1, 2, 1, Blocks.REDSTONE_LAMP.defaultBlockState());
                set(level, x0, z0, 2, 2, 1, Blocks.BLACK_STAINED_GLASS.defaultBlockState());
                set(level, x0, z0, 6, 1, 1, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                set(level, x0, z0, 6, 2, 1, Blocks.DAYLIGHT_DETECTOR.defaultBlockState());
                set(level, x0, z0, 7, 1, 1, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.WEST));
                set(level, x0, z0, 7, 1, 7, Blocks.TARGET.defaultBlockState());
                wardrobe(level, x0, z0, 1, 7, Direction.EAST);
            }
            case INFIRMARY -> {
                bed(level, x0, z0, 1, 1, Blocks.WHITE_BED);
                bed(level, x0, z0, 7, 1, Blocks.WHITE_BED);
                set(level, x0, z0, 2, 1, 1, Blocks.BREWING_STAND.defaultBlockState());
                set(level, x0, z0, 6, 1, 1, Blocks.WATER_CAULDRON.defaultBlockState()
                        .setValue(BlockStateProperties.LEVEL_CAULDRON, 1));
                for (int x = 1; x <= 7; x++) {
                    if (x < 3 || x > 5) {
                        set(level, x0, z0, x, 1, 7, Blocks.WHITE_CARPET.defaultBlockState());
                    }
                }
                wardrobe(level, x0, z0, 7, 6, Direction.WEST);
                set(level, x0, z0, 1, 1, 6, ModBlocks.BLOOD_SPLATTER.get().defaultBlockState());
            }
            case WORKSHOP -> {
                set(level, x0, z0, 1, 1, 1, face(Blocks.ANVIL, Direction.EAST));
                set(level, x0, z0, 2, 1, 1, Blocks.SMITHING_TABLE.defaultBlockState());
                set(level, x0, z0, 7, 1, 1, face(Blocks.GRINDSTONE, Direction.WEST));
                set(level, x0, z0, 7, 1, 2, face(Blocks.STONECUTTER, Direction.WEST));
                set(level, x0, z0, 1, 4, 4, Blocks.CHAIN.defaultBlockState());
                set(level, x0, z0, 1, 3, 4, Blocks.CHAIN.defaultBlockState());
                chest(level, random, x0, z0, 7, 7, Direction.WEST);
                wardrobe(level, x0, z0, 1, 7, Direction.EAST);
            }
            case SHOWERS -> {
                for (int x : new int[]{1, 2, 6, 7}) {
                    set(level, x0, z0, x, 0, 1, Blocks.WHITE_CONCRETE.defaultBlockState());
                    set(level, x0, z0, x, 1, 1, Blocks.WATER_CAULDRON.defaultBlockState()
                            .setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
                    set(level, x0, z0, x, 4, 1, Blocks.LIGHTNING_ROD.defaultBlockState()
                            .setValue(BlockStateProperties.FACING, Direction.DOWN));
                }
                for (int x = 1; x <= 7; x++) {
                    if (x < 3 || x > 5) {
                        set(level, x0, z0, x, 1, 7, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                                .setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.NORTH));
                    }
                }
            }
            case CHAPEL -> {
                for (int z = 2; z <= 6; z += 2) {
                    for (int x : new int[]{2, 3, 5, 6}) {
                        set(level, x0, z0, x, 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                                .setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.BOTTOM));
                    }
                }
                set(level, x0, z0, 4, 1, 7, ModBlocks.STONE_CROSS.get().defaultBlockState());
                set(level, x0, z0, 3, 1, 7, ModBlocks.RELIC_CANDLE.get().defaultBlockState());
                set(level, x0, z0, 5, 1, 7, ModBlocks.RELIC_CANDLE.get().defaultBlockState());
                wardrobe(level, x0, z0, 1, 1, Direction.SOUTH);
            }
            case CORRIDOR -> {
                for (int x = 1; x <= 7; x++) {
                    set(level, x0, z0, x, 4, 1, Blocks.CUT_COPPER_SLAB.defaultBlockState()
                            .setValue(SlabBlock.TYPE, SlabType.TOP));
                }
                set(level, x0, z0, 7, 1, 7, Blocks.BARREL.defaultBlockState());
                if (random.nextBoolean()) {
                    wardrobe(level, x0, z0, 1, 7, Direction.EAST);
                }
            }
        }
    }

    private static void startRoom(ServerLevel level, int x0, int z0) {
        set(level, x0, z0, 1, 1, 1, Blocks.LECTERN.defaultBlockState()
                .setValue(LecternBlock.FACING, Direction.SOUTH).setValue(LecternBlock.HAS_BOOK, true));
        if (level.getBlockEntity(new BlockPos(x0 + 1, FLOOR_Y + 1, z0 + 1)) instanceof LecternBlockEntity lectern) {
            lectern.setBook(LoreBooks.note("choir", 3));
        }
        set(level, x0, z0, 7, 1, 1, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        wardrobe(level, x0, z0, 1, 7, Direction.EAST);
        bed(level, x0, z0, 7, 6, Blocks.GRAY_BED);
    }

    private static void exitRoom(ServerLevel level, int x0, int z0, boolean[][] east, boolean[][] south, int i, int j) {
        // Тяжёлая гермодверь: выход в центре комнаты, вокруг зелёный свет
        set(level, x0, z0, 4, 1, 4, ModBlocks.CHOIR_EXIT.get().defaultBlockState());
        set(level, x0, z0, 4, 2, 4, ModBlocks.CHOIR_EXIT.get().defaultBlockState());
        for (int[] c : new int[][]{{3, 4}, {5, 4}}) {
            set(level, x0, z0, c[0], 1, c[1], Blocks.IRON_BLOCK.defaultBlockState());
            set(level, x0, z0, c[0], 2, c[1], Blocks.IRON_BLOCK.defaultBlockState());
        }
        set(level, x0, z0, 4, 3, 4, Blocks.IRON_BLOCK.defaultBlockState());
        set(level, x0, z0, 4, 4, 4, Blocks.VERDANT_FROGLIGHT.defaultBlockState());
    }

    private ChoirMaze() {}
}
