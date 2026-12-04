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
 * Бункеры Хора: огромные бетонные туннели 5x5 между узлами, с арками и кабелями,
 * а по бокам туннелей - двери в жилые комнаты (как номера в отеле). Связи узлов - лабиринт с петлями,
 * выход один, в самом дальнем узле. Здесь когда-то кипела жизнь.
 */
public final class ChoirMaze {
    /** Узлы туннелей: NODES x NODES, расстояние между узлами SPACING. */
    public static final int NODES = 6;
    public static final int SPACING = 26;
    public static final int FLOOR_Y = 40;
    private static final int TUNNEL_HALF = 2;   // туннель 5 блоков шириной
    private static final int TUNNEL_HEIGHT = 5;
    private static final int MARGIN = 16;

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public record Result(BlockPos start, BlockPos exit, BlockPos fillerSpawn) {}

    private enum Room { BARRACKS, KITCHEN, MESS, STORAGE, RADIO, INFIRMARY, WORKSHOP, SHOWERS, CHAPEL, CORRIDOR }

    private static int nodeX(BlockPos origin, int i) {
        return origin.getX() + MARGIN + i * SPACING;
    }

    private static int nodeZ(BlockPos origin, int j) {
        return origin.getZ() + MARGIN + j * SPACING;
    }

    /** Центр случайного узла туннелей (для блужданий Filler). */
    public static Vec3 randomCellCenter(BlockPos origin, RandomSource random) {
        return new Vec3(nodeX(origin, random.nextInt(NODES)) + 0.5, FLOOR_Y + 1, nodeZ(origin, random.nextInt(NODES)) + 0.5);
    }

    public static Result build(ServerLevel level, BlockPos origin, RandomSource random) {
        // ---- связи между узлами: остовное дерево (бэктрекер) + несколько петель
        boolean[][] east = new boolean[NODES][NODES];
        boolean[][] south = new boolean[NODES][NODES];
        boolean[][] seen = new boolean[NODES][NODES];
        ArrayDeque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{0, 0});
        seen[0][0] = true;
        while (!stack.isEmpty()) {
            int[] c = stack.peek();
            List<int[]> next = new ArrayList<>();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int ni = c[0] + d[0];
                int nj = c[1] + d[1];
                if (ni >= 0 && nj >= 0 && ni < NODES && nj < NODES && !seen[ni][nj]) {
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
        for (int k = 0; k < 3; k++) { // петли, чтобы от Filler можно было уйти кругом
            int i = random.nextInt(NODES - 1);
            int j = random.nextInt(NODES - 1);
            if (random.nextBoolean()) east[i][j] = true; else south[i][j] = true;
        }

        // ---- самый дальний узел от старта
        int[][] dist = new int[NODES][NODES];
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
                    {i + 1, j, (i < NODES - 1 && east[i][j]) ? 1 : 0},
                    {i - 1, j, (i > 0 && east[i - 1][j]) ? 1 : 0},
                    {i, j + 1, (j < NODES - 1 && south[i][j]) ? 1 : 0},
                    {i, j - 1, (j > 0 && south[i][j - 1]) ? 1 : 0}};
            for (int[] l : links) {
                if (l[2] == 1 && dist[l[0]][l[1]] < 0) {
                    dist[l[0]][l[1]] = dist[i][j] + 1;
                    queue.add(new int[]{l[0], l[1]});
                }
            }
        }

        // ---- вырезаем туннели и узлы; стены ставим вокруг вырезанного
        java.util.Set<Long> air = new java.util.HashSet<>();
        for (int i = 0; i < NODES; i++) {
            for (int j = 0; j < NODES; j++) {
                int nx = nodeX(origin, i);
                int nz = nodeZ(origin, j);
                carve(air, nx - 3, nz - 3, nx + 3, nz + 3, TUNNEL_HEIGHT);
                if (i < NODES - 1 && east[i][j]) {
                    carve(air, nx, nz - TUNNEL_HALF, nx + SPACING, nz + TUNNEL_HALF, TUNNEL_HEIGHT);
                }
                if (j < NODES - 1 && south[i][j]) {
                    carve(air, nx - TUNNEL_HALF, nz, nx + TUNNEL_HALF, nz + SPACING, TUNNEL_HEIGHT);
                }
            }
        }
        for (long l : air) {
            BlockPos p = BlockPos.of(l);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), FLAGS);
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
                BlockPos q = p.relative(d);
                if (air.contains(q.asLong())) {
                    continue;
                }
                BlockState shell = d == net.minecraft.core.Direction.DOWN ? floor(random)
                        : d == net.minecraft.core.Direction.UP ? Blocks.SMOOTH_STONE.defaultBlockState()
                        : (q.getY() == FLOOR_Y + 1 ? Blocks.GRAY_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE).defaultBlockState();
                level.setBlock(q, shell, FLAGS);
            }
        }

        // ---- рёбра-арки, кабели, мусор вдоль туннелей; комнаты по бокам
        List<Room> kinds = new ArrayList<>(java.util.Arrays.asList(Room.values()));
        List<int[]> rooms = new ArrayList<>();
        for (int i = 0; i < NODES; i++) {
            for (int j = 0; j < NODES; j++) {
                int nx = nodeX(origin, i);
                int nz = nodeZ(origin, j);
                if (i < NODES - 1 && east[i][j]) {
                    tunnelDetails(level, random, nx, nz, true);
                    for (int t : new int[]{5, 14}) {
                        for (int side = -1; side <= 1; side += 2) {
                            Collections.shuffle(kinds, new java.util.Random(random.nextLong()));
                            sideRoom(level, random, rooms, kinds.get(0), nx + t, nz, side, true);
                        }
                    }
                }
                if (j < NODES - 1 && south[i][j]) {
                    tunnelDetails(level, random, nx, nz, false);
                    for (int t : new int[]{5, 14}) {
                        for (int side = -1; side <= 1; side += 2) {
                            Collections.shuffle(kinds, new java.util.Random(random.nextLong()));
                            sideRoom(level, random, rooms, kinds.get(0), nx, nz + t, side, false);
                        }
                    }
                }
            }
        }

        int sx = nodeX(origin, 0);
        int sz = nodeZ(origin, 0);
        startNode(level, sx, sz);
        int ex = nodeX(origin, far[0]);
        int ez = nodeZ(origin, far[1]);
        exitNode(level, ex, ez);

        int[] mid = far;
        for (int i = 0; i < NODES; i++) {
            for (int j = 0; j < NODES; j++) {
                if (dist[i][j] == dist[far[0]][far[1]] / 2 && (i + j) > 2) {
                    mid = new int[]{i, j};
                }
            }
        }
        return new Result(new BlockPos(sx, FLOOR_Y + 1, sz), new BlockPos(ex, FLOOR_Y + 1, ez),
                new BlockPos(nodeX(origin, mid[0]), FLOOR_Y + 1, nodeZ(origin, mid[1])));
    }

    private static void carve(java.util.Set<Long> air, int x1, int z1, int x2, int z2, int height) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                for (int y = 1; y <= height; y++) {
                    air.add(BlockPos.asLong(x, FLOOR_Y + y, z));
                }
            }
        }
    }

    /** Арки из железа каждые 6 блоков, кабели под потолком, рельсы и мусор. */
    private static void tunnelDetails(ServerLevel level, RandomSource random, int nx, int nz, boolean alongX) {
        for (int t = 4; t < SPACING - 3; t++) {
            int x = alongX ? nx + t : nx;
            int z = alongX ? nz : nz + t;
            if (t % 6 == 0) {
                for (int k = -TUNNEL_HALF - 1; k <= TUNNEL_HALF + 1; k++) {
                    int ax = alongX ? x : x + k;
                    int az = alongX ? z + k : z;
                    set(level, ax, FLOOR_Y + TUNNEL_HEIGHT + 1, az, Blocks.IRON_BLOCK.defaultBlockState());
                }
                for (int y = 1; y <= TUNNEL_HEIGHT; y++) {
                    int w = TUNNEL_HALF + 1;
                    set(level, alongX ? x : x - w, FLOOR_Y + y, alongX ? z - w : z, Blocks.IRON_BLOCK.defaultBlockState());
                    set(level, alongX ? x : x + w, FLOOR_Y + y, alongX ? z + w : z, Blocks.IRON_BLOCK.defaultBlockState());
                }
            }
            // два кабеля вдоль потолка
            Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
            for (int k : new int[]{-TUNNEL_HALF, TUNNEL_HALF}) {
                set(level, alongX ? x : x + k, FLOOR_Y + TUNNEL_HEIGHT, alongX ? z + k : z,
                        Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, axis));
            }
            // жёлтая разметка по центру пола
            if (t % 3 != 0) {
                set(level, x, FLOOR_Y, z, Blocks.YELLOW_CONCRETE.defaultBlockState());
            }
            if (random.nextInt(14) == 0) {
                int k = random.nextBoolean() ? TUNNEL_HALF : -TUNNEL_HALF;
                BlockState junk = switch (random.nextInt(5)) {
                    case 0 -> Blocks.BARREL.defaultBlockState();
                    case 1 -> Blocks.COBWEB.defaultBlockState();
                    case 2 -> Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
                    case 3 -> Blocks.CANDLE.defaultBlockState();
                    default -> Blocks.OAK_PLANKS.defaultBlockState();
                };
                set(level, alongX ? x : x + k, FLOOR_Y + 1, alongX ? z + k : z, junk);
            }
        }
    }

    /**
     * Комната 7x7 сбоку туннеля (как номер в отеле). t - начало комнаты вдоль туннеля,
     * side - с какой стороны. Обстановку ставит furnish(), дверь - посередине стены у туннеля.
     */
    private static void sideRoom(ServerLevel level, RandomSource random, List<int[]> rooms, Room kind, int tx, int tz,
                                 int side, boolean alongX) {
        int wall = TUNNEL_HALF + 1; // стена туннеля
        int x0;
        int z0;
        if (alongX) {
            x0 = tx - 1;
            z0 = side > 0 ? tz + wall : tz - wall - 8;
        } else {
            z0 = tz - 1;
            x0 = side > 0 ? tx + wall : tx - wall - 8;
        }
        for (int[] r : rooms) { // комнаты из соседних туннелей не должны налезать друг на друга
            if (x0 <= r[0] + 8 && r[0] <= x0 + 8 && z0 <= r[1] + 8 && r[1] <= z0 + 8) {
                return;
            }
        }
        rooms.add(new int[]{x0, z0});
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                boolean edge = x == 0 || x == 8 || z == 0 || z == 8;
                set(level, x0, z0, x, 0, z, floor(random));
                for (int y = 1; y <= 4; y++) {
                    set(level, x0, z0, x, y, z, edge ? (y == 1 ? Blocks.GRAY_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE)
                            .defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
                set(level, x0, z0, x, 5, z, Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        // дверной проём 2x3 в стене, обращённой к туннелю
        for (int k = 3; k <= 4; k++) {
            for (int y = 1; y <= 3; y++) {
                if (alongX) {
                    set(level, x0, z0, k, y, side > 0 ? 0 : 8, Blocks.AIR.defaultBlockState());
                } else {
                    set(level, x0, z0, side > 0 ? 0 : 8, y, k, Blocks.AIR.defaultBlockState());
                }
            }
        }
        furnish(level, random, kind, x0, z0);
    }

    private static void startNode(ServerLevel level, int nx, int nz) {
        set(level, nx - 3, FLOOR_Y + 1, nz - 3, Blocks.LECTERN.defaultBlockState()
                .setValue(LecternBlock.FACING, Direction.SOUTH).setValue(LecternBlock.HAS_BOOK, true));
        if (level.getBlockEntity(new BlockPos(nx - 3, FLOOR_Y + 1, nz - 3)) instanceof LecternBlockEntity lectern) {
            lectern.setBook(LoreBooks.note("choir", 3));
        }
        set(level, nx + 3, FLOOR_Y + 1, nz - 3, Blocks.CANDLE.defaultBlockState());
        set(level, nx + 3, FLOOR_Y + 1, nz + 3, Blocks.BARREL.defaultBlockState());
    }

    /** Гермодверь: выход в центре дальнего узла. */
    private static void exitNode(ServerLevel level, int nx, int nz) {
        for (int y = 1; y <= 3; y++) {
            set(level, nx - 1, FLOOR_Y + y, nz, Blocks.IRON_BLOCK.defaultBlockState());
            set(level, nx + 1, FLOOR_Y + y, nz, Blocks.IRON_BLOCK.defaultBlockState());
        }
        set(level, nx, FLOOR_Y + 3, nz, Blocks.IRON_BLOCK.defaultBlockState());
        set(level, nx, FLOOR_Y + 1, nz, ModBlocks.CHOIR_EXIT.get().defaultBlockState());
        set(level, nx, FLOOR_Y + 2, nz, ModBlocks.CHOIR_EXIT.get().defaultBlockState());
    }

    private static BlockState floor(RandomSource random) {
        int k = random.nextInt(10);
        return (k < 6 ? Blocks.POLISHED_ANDESITE : k < 9 ? Blocks.SMOOTH_STONE : Blocks.CRACKED_STONE_BRICKS)
                .defaultBlockState();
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
                set(level, x0, z0, 2, 1, 1, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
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
                set(level, x0, z0, 3, 2, 4, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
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

    private ChoirMaze() {}
}
