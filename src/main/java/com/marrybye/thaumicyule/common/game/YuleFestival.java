package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Computes one planning-table region. A region exists from the moment the planning table is placed; mood can be raised
 * without a tree from snow, decorations and tables, but the top level cannot be reached without a tree. Snow and
 * decoration caps grow with mood level, while tree count, table cap and region size rules stay fixed by level.
 */
public final class YuleFestival {

    public static final int MAX_LEVEL = 10;
    /** Level 10 at 1700 points: close to the old 1596 setup, but only reachable with active tables and full decor. */
    private static final int[] LEVEL_THRESHOLDS = { 0, 150, 320, 540, 780, 1000, 1200, 1400, 1560, 1700 };

    /**
     * Point budget: snow 54 x 3 = 162 + decorations 54 x 5 = 270 + ornaments 660 (9 slots x 60 + topper 120) +
     * active tables 5 x 50 = 250 + tree level 8 480 (40 + 8 x 55) = 1822 maximum. Level 10 is at 1700, still below
     * the 1572 / 1552 / 1660 ceilings for missing tables / decorations / snow and far below the ornament and tree
     * limits, so every category stays mandatory while the old 42 snow + 42 decor + 4 active tables setup lands
     * almost exactly at the top level.
     */
    public static final int SNOW_CAP_PER_LEVEL = 6;
    public static final int SNOW_POINTS = 3;
    public static final int DECORATION_CAP_PER_LEVEL = 6;
    public static final int DECORATION_POINTS = 5;
    /** Snow and decoration caps plateau here so the fully maxed level-10 region is reachable from level 9. */
    public static final int CAP_PLATEAU_LEVEL = 9;
    public static final int TABLE_MAX_CAP = 5;
    /** Only active 2x2 tables count; one active table is worth 50 mood points. */
    public static final int TABLE_ACTIVE_POINTS = 50;
    public static final int TREE_BASE_POINTS = 40;
    public static final int TREE_POINTS_PER_STAGE = 55;
    public static final int BOUNTY_GIFT_BONUS = 2;

    private YuleFestival() {}

    public static final class Snapshot {

        public boolean active;
        public int level;
        public int points;
        public int pointsForCurrent;
        public int pointsForNext = -1;
        public int pointsToNext;
        public int halfExtent = 7;
        public int regionMinY;
        public int regionMaxY;
        public boolean treePresent;
        public int treeX;
        public int treeY;
        public int treeZ;
        public int treeStage;
        public int treePoints;
        public int ornamentCount;
        public int ornamentPoints;
        public int decorationCount;
        public int decorationCap;
        public int decorationPoints;
        public int snowCount;
        public int snowCap;
        public int snowPoints;
        public int tableCount;
        public int tableCap;
        public int tablePoints;
        public int giftsCount;
        public int giftsMax;
        public int giftsRemaining;
        public int giftIntervalTicks;
    }

    public static int getHalfExtent(int level) {
        int effective = Math.max(1, level);
        return Math.max(1, Config.festivalBaseRadius + (effective - 1) * Config.festivalRadiusPerLevel);
    }

    public static int getRegionSize(int level) {
        return getHalfExtent(level) * 2 + 1;
    }

    public static int getSnowCap(int level) {
        return Math.max(0, Math.min(CAP_PLATEAU_LEVEL, level)) * SNOW_CAP_PER_LEVEL;
    }

    public static int getDecorationCap(int level) {
        return Math.max(0, Math.min(CAP_PLATEAU_LEVEL, level)) * DECORATION_CAP_PER_LEVEL;
    }

    /** Table cap scales with mood level: 1 table at level 1, 4 around level 4 and up to 5 from level 5 on. */
    public static int getTableCap(int level) {
        return Math.max(1, Math.min(TABLE_MAX_CAP, level));
    }

    public static int getTreePoints(int stage) {
        return TREE_BASE_POINTS + Math.max(0, stage) * TREE_POINTS_PER_STAGE;
    }

    public static int getLevelForPoints(int points) {
        int level = 1;
        for (int i = 1; i < LEVEL_THRESHOLDS.length; i++) {
            if (points >= LEVEL_THRESHOLDS[i]) {
                level = i + 1;
            }
        }
        return Math.min(MAX_LEVEL, level);
    }

    public static int getPointsForLevel(int level) {
        int index = Math.max(0, Math.min(LEVEL_THRESHOLDS.length - 1, level - 1));
        return LEVEL_THRESHOLDS[index];
    }

    public static int getPointsForNextLevel(int level) {
        if (level >= MAX_LEVEL) {
            return -1;
        }
        int index = Math.max(1, Math.min(LEVEL_THRESHOLDS.length - 1, level));
        return LEVEL_THRESHOLDS[index];
    }

    public static int pointsToNext(int points) {
        int level = getLevelForPoints(points);
        if (level >= MAX_LEVEL) {
            return 0;
        }
        return Math.max(0, LEVEL_THRESHOLDS[level] - points);
    }

    public static float progress(int points) {
        int level = getLevelForPoints(points);
        if (level >= MAX_LEVEL) {
            return 1.0F;
        }
        int start = LEVEL_THRESHOLDS[level - 1];
        int next = LEVEL_THRESHOLDS[level];
        if (next <= start) {
            return 1.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (float) (points - start) / (float) (next - start)));
    }

    public static int getGiftIntervalTicks(int level, boolean bounty) {
        int interval = Math.max(
            40,
            Config.treeGiftIntervalTicks
                - Math.max(0, Math.max(1, level) - 1) * Math.max(0, Config.treeGiftIntervalPerLevel));
        if (bounty) {
            interval = Math.max(40, (int) Math.round(interval * 0.8D));
        }
        return interval;
    }

    public static int getGiftsMax(int level, boolean bounty) {
        if (level <= 0) {
            return 0;
        }
        return Math.max(0, Config.treeBaseGifts + level * Config.treeGiftsPerLevel + (bounty ? BOUNTY_GIFT_BONUS : 0));
    }

    public static Snapshot compute(TileEntityYulePlanner planner) {
        Snapshot snap = new Snapshot();
        World world = planner.getWorldObj();
        int cx = planner.xCoord;
        int cy = planner.yCoord;
        int cz = planner.zCoord;
        int maxHalf = getHalfExtent(MAX_LEVEL);

        List<TileEntityYuleTree> trees = findTrees(world, cx, cy, cz, maxHalf);
        TileEntityYuleTree scanTree = strongestTree(trees, cx, cz, maxHalf);
        int scanMinY;
        int scanMaxY;
        if (scanTree != null) {
            scanMinY = Math.min(cy, scanTree.yCoord) - 8;
            scanMaxY = Math.max(cy, scanTree.yCoord) + Math.max(16, treeHeight(scanTree) + 4);
        } else {
            scanMinY = cy - 8;
            scanMaxY = cy + 16;
        }

        int[] snowByDist = new int[maxHalf + 1];
        int[] decorByDist = new int[maxHalf + 1];
        int[] activeTableByDist = new int[maxHalf + 1];

        if (world != null) {
            for (int dx = -maxHalf; dx <= maxHalf; dx++) {
                for (int dz = -maxHalf; dz <= maxHalf; dz++) {
                    int x = cx + dx;
                    int z = cz + dz;
                    if (!world.blockExists(x, cy, z)) {
                        continue;
                    }
                    int dist = Math.max(Math.abs(dx), Math.abs(dz));
                    for (int y = scanMinY; y <= scanMaxY; y++) {
                        if (!world.blockExists(x, y, z)) {
                            continue;
                        }
                        Block block = world.getBlock(x, y, z);
                        if (block == Blocks.snow || block == Blocks.snow_layer) {
                            snowByDist[dist]++;
                        } else if (ModBlocks.isYuleDecoration(block)) {
                            decorByDist[dist]++;
                        } else if (block == ModBlocks.yuleTable) {
                            TileEntity tile = world.getTileEntity(x, y, z);
                            if (tile instanceof TileEntityYuleTable) {
                                TileEntityYuleTable table = (TileEntityYuleTable) tile;
                                if (table.isOriginTile() && table.isActive()) {
                                    activeTableByDist[dist]++;
                                }
                            }
                        }
                    }
                }
            }
        }

        // World gifts spawn around the planning table within a fixed radius regardless of the region size/level.
        int spawnGifts = countSpawnedGifts(world, cx, cy, cz, Math.max(1, Config.treeGiftSpawnRadius));
        int level = 1;
        Snapshot result = null;
        for (int iteration = 0; iteration < 12; iteration++) {
            int half = getHalfExtent(level);
            TileEntityYuleTree tree = strongestTree(trees, cx, cz, half);
            int actualSnow = sumWithin(snowByDist, half);
            int actualDecor = sumWithin(decorByDist, half);
            int snowCap = getSnowCap(level);
            int decorCap = getDecorationCap(level);
            int snow = Math.min(actualSnow, snowCap);
            int decor = Math.min(actualDecor, decorCap);
            int tableCap = getTableCap(level);
            int activeTablesActual = sumWithin(activeTableByDist, half);
            int tables = Math.min(tableCap, activeTablesActual);
            int tablePoints = tables * TABLE_ACTIVE_POINTS;
            int gifts = spawnGifts;
            int treePoints = tree != null ? getTreePoints(tree.getStage()) : 0;
            int ornamentPoints = tree != null ? tree.getOrnamentMoodPoints() : 0;
            int points = treePoints + ornamentPoints + snow * SNOW_POINTS + decor * DECORATION_POINTS + tablePoints;
            int newLevel = getLevelForPoints(points);

            Snapshot candidate = new Snapshot();
            candidate.active = true;
            candidate.level = level;
            candidate.points = points;
            candidate.pointsForCurrent = getPointsForLevel(level);
            candidate.pointsForNext = getPointsForNextLevel(level);
            candidate.pointsToNext = pointsToNext(points);
            candidate.halfExtent = half;
            candidate.treePresent = tree != null;
            candidate.treeX = tree != null ? tree.xCoord : 0;
            candidate.treeY = tree != null ? tree.yCoord : 0;
            candidate.treeZ = tree != null ? tree.zCoord : 0;
            candidate.treeStage = tree != null ? Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()))
                : 0;
            candidate.treePoints = treePoints;
            candidate.ornamentCount = tree != null ? tree.getOrnamentCount() : 0;
            candidate.ornamentPoints = ornamentPoints;
            candidate.decorationCount = decor;
            candidate.decorationCap = decorCap;
            candidate.decorationPoints = decor * DECORATION_POINTS;
            candidate.snowCount = snow;
            candidate.snowCap = snowCap;
            candidate.snowPoints = snow * SNOW_POINTS;
            candidate.tableCount = tables;
            candidate.tableCap = tableCap;
            candidate.tablePoints = tablePoints;
            candidate.giftsCount = gifts;
            if (tree != null) {
                candidate.regionMinY = Math.min(cy, tree.yCoord) - 8;
                candidate.regionMaxY = Math.max(cy, tree.yCoord) + Math.max(16, treeHeight(tree) + 4);
            } else {
                candidate.regionMinY = cy - 8;
                candidate.regionMaxY = cy + 16;
            }
            boolean bounty = YulePassive.BOUNTY.isUnlocked(level)
                && (planner.getPassiveMask() & YulePassive.BOUNTY.getBit()) != 0;
            candidate.giftsMax = getGiftsMax(level, bounty);
            candidate.giftsRemaining = Math.max(0, candidate.giftsMax - gifts);
            candidate.giftIntervalTicks = getGiftIntervalTicks(level, bounty);
            result = candidate;
            if (newLevel == level) {
                break;
            }
            level = newLevel;
        }
        return result != null ? result : new Snapshot();
    }

    private static int sumWithin(int[] byDist, int halfExtent) {
        int sum = 0;
        int max = Math.min(halfExtent, byDist.length - 1);
        for (int i = 0; i <= max; i++) {
            sum += byDist[i];
        }
        return sum;
    }

    /** Counts surface gifts spawned by this planner inside the fixed gift radius around its center. */
    private static int countSpawnedGifts(World world, int cx, int cy, int cz, int radius) {
        if (world == null) {
            return 0;
        }
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return 0;
        }
        double radiusSq = (double) radius * (double) radius;
        int count = 0;
        for (int i = 0; i < tiles.size(); i++) {
            Object entry = tiles.get(i);
            if (!(entry instanceof TileEntityYuleDecor)) {
                continue;
            }
            TileEntityYuleDecor decor = (TileEntityYuleDecor) entry;
            if (decor.getWorldObj() != world || !decor.hasGiftPlanner()) {
                continue;
            }
            if (decor.getGiftPlannerX() != cx || decor.getGiftPlannerY() != cy || decor.getGiftPlannerZ() != cz) {
                continue;
            }
            if (world.getBlock(decor.xCoord, decor.yCoord, decor.zCoord) != ModBlocks.yuleGift) {
                continue;
            }
            double dx = decor.xCoord + 0.5D - (cx + 0.5D);
            double dz = decor.zCoord + 0.5D - (cz + 0.5D);
            if (dx * dx + dz * dz <= radiusSq) {
                count++;
            }
        }
        return count;
    }

    private static int treeHeight(TileEntityYuleTree tree) {
        return (int) Math.ceil(
            TileEntityYuleTree.TREE_HEIGHTS[Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()))]);
    }

    private static List<TileEntityYuleTree> findTrees(World world, int cx, int cy, int cz, int halfExtent) {
        List<TileEntityYuleTree> trees = new ArrayList<TileEntityYuleTree>();
        if (world == null) {
            return trees;
        }
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return trees;
        }
        for (Object entry : tiles) {
            if (!(entry instanceof TileEntityYuleTree)) {
                continue;
            }
            TileEntityYuleTree tree = (TileEntityYuleTree) entry;
            if (tree.getWorldObj() != world) {
                continue;
            }
            int dx = tree.xCoord - cx;
            int dz = tree.zCoord - cz;
            if (Math.abs(dx) > halfExtent || Math.abs(dz) > halfExtent || Math.abs(tree.yCoord - cy) > 24) {
                continue;
            }
            trees.add(tree);
        }
        return trees;
    }

    private static TileEntityYuleTree strongestTree(List<TileEntityYuleTree> trees, int cx, int cz, int halfExtent) {
        TileEntityYuleTree best = null;
        for (TileEntityYuleTree tree : trees) {
            int dx = tree.xCoord - cx;
            int dz = tree.zCoord - cz;
            if (Math.abs(dx) > halfExtent || Math.abs(dz) > halfExtent) {
                continue;
            }
            if (best == null || tree.getStage() > best.getStage()
                || (tree.getStage() == best.getStage()
                    && (tree.xCoord < best.xCoord || (tree.xCoord == best.xCoord && tree.zCoord < best.zCoord)))) {
                best = tree;
            }
        }
        return best;
    }

    /** Finds the strongest planning-table region covering the given position, or null when outside every region. */
    public static TileEntityYulePlanner findPlannerAt(World world, double x, double y, double z) {
        if (world == null) {
            return null;
        }
        TileEntityYulePlanner best = null;
        int bestLevel = -1;
        int bestPoints = -1;
        double bestDist = Double.MAX_VALUE;
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return null;
        }
        for (Object entry : tiles) {
            if (!(entry instanceof TileEntityYulePlanner)) {
                continue;
            }
            TileEntityYulePlanner planner = (TileEntityYulePlanner) entry;
            if (planner.getWorldObj() != world || !isInsideRegion(planner, x, y, z)) {
                continue;
            }
            int level = planner.getMoodLevel();
            int points = planner.getMoodPoints();
            double dx = x - (planner.xCoord + 0.5D);
            double dz = z - (planner.zCoord + 0.5D);
            double dist = dx * dx + dz * dz;
            if (level > bestLevel
                || (level == bestLevel && (points > bestPoints || (points == bestPoints && dist < bestDist)))) {
                best = planner;
                bestLevel = level;
                bestPoints = points;
                bestDist = dist;
            }
        }
        return best;
    }

    public static boolean isInsideRegion(TileEntityYulePlanner planner, double x, double y, double z) {
        int half = planner.getRegionHalfExtent();
        if (half <= 0) {
            half = getHalfExtent(Math.max(1, planner.getMoodLevel()));
        }
        double centerX = planner.xCoord + 0.5D;
        double centerZ = planner.zCoord + 0.5D;
        if (Math.abs(x - centerX) > half + 0.5D || Math.abs(z - centerZ) > half + 0.5D) {
            return false;
        }
        return y >= planner.getRegionMinY() && y <= planner.getRegionMaxY() + 1;
    }

    public static int findMoodLevelAt(World world, double x, double y, double z) {
        TileEntityYulePlanner planner = findPlannerAt(world, x, y, z);
        return planner == null ? 0 : planner.getMoodLevel();
    }

    /** Returns whether the strongest region covering the position has the given passive enabled. */
    public static boolean isPassiveAt(World world, double x, double y, double z, YulePassive passive) {
        TileEntityYulePlanner planner = findPlannerAt(world, x, y, z);
        return planner != null && planner.isPassiveEnabled(passive);
    }

}
