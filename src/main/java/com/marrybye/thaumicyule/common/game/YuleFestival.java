package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Computes one planning-table region. A region exists from the moment the planning table is placed (base 5x5), but the
 * holiday mood stays inactive (level 0) until a Thaum-Yolka is placed inside it. The mood level expands the square
 * region, sets gift capacity/spawn speed and unlocks region passives.
 */
public final class YuleFestival {

    public static final int MAX_LEVEL = 10;
    private static final int[] LEVEL_THRESHOLDS = { 0, 100, 210, 330, 460, 590, 710, 810, 875, 900 };

    /** Point budget: snow 20 + decorations 64 + ornaments 240 + tables 280 + tree 300 = 904 maximum. */
    public static final int SNOW_CAP = 20;
    public static final int SNOW_POINTS = 1;
    public static final int DECORATION_CAP = 32;
    public static final int DECORATION_POINTS = 2;
    public static final int TABLE_CAP = 4;
    public static final int TABLE_EMPTY_POINTS = 20;
    public static final int TABLE_SET_BONUS = 50;
    public static final int TREE_BASE_POINTS = 25;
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
        public int halfExtent = 2;
        public int regionMinY;
        public int regionMaxY;
        public int treeX;
        public int treeY;
        public int treeZ;
        public int treeStage;
        public int treePoints;
        public int ornamentPoints;
        public int decorationCount;
        public int decorationPoints;
        public int snowCount;
        public int snowPoints;
        public int tableCount;
        public int setTableCount;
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
        int scanLevel = Math.max(1, planner.getMoodLevel());
        int scanHalf = getHalfExtent(scanLevel);
        int cx = planner.xCoord;
        int cy = planner.yCoord;
        int cz = planner.zCoord;

        TileEntityYuleTree tree = findStrongestTree(world, cx, cy, cz, scanHalf);
        int baseMinY = cy - 8;
        int baseMaxY = cy + 16;
        int minY = baseMinY;
        int maxY = baseMaxY;
        int treeHeight = 0;
        if (tree != null) {
            treeHeight = (int) Math.ceil(
                TileEntityYuleTree.TREE_HEIGHTS[Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()))]);
            minY = Math.min(cy, tree.yCoord) - 8;
            maxY = Math.max(cy, tree.yCoord) + Math.max(16, treeHeight + 4);
        }
        snap.regionMinY = minY;
        snap.regionMaxY = maxY;

        int snow = 0;
        int decorations = 0;
        int gifts = 0;
        int setTablesInRegion = 0;
        int unsetTablesInRegion = 0;

        if (world != null) {
            for (int dx = -scanHalf; dx <= scanHalf; dx++) {
                for (int dz = -scanHalf; dz <= scanHalf; dz++) {
                    int x = cx + dx;
                    int z = cz + dz;
                    if (!world.blockExists(x, cy, z)) {
                        continue;
                    }
                    for (int y = minY; y <= maxY; y++) {
                        if (!world.blockExists(x, y, z)) {
                            continue;
                        }
                        Block block = world.getBlock(x, y, z);
                        if (block == Blocks.snow || block == Blocks.snow_layer) {
                            if (snow < SNOW_CAP) {
                                snow++;
                            }
                        } else if (ModBlocks.isYuleDecoration(block)) {
                            if (decorations < DECORATION_CAP) {
                                decorations++;
                            }
                        } else if (block == ModBlocks.yuleTable) {
                            TileEntity tile = world.getTileEntity(x, y, z);
                            if (tile instanceof TileEntityYuleTable && ((TileEntityYuleTable) tile).isSetTable()) {
                                setTablesInRegion++;
                            } else {
                                unsetTablesInRegion++;
                            }
                        } else if (block == ModBlocks.yuleGift) {
                            gifts++;
                        }
                    }
                }
            }
        }

        int tables = Math.min(TABLE_CAP, setTablesInRegion + unsetTablesInRegion);
        int setTables = Math.min(TABLE_CAP, setTablesInRegion);

        snap.snowCount = snow;
        snap.snowPoints = snow * SNOW_POINTS;
        snap.decorationCount = decorations;
        snap.decorationPoints = decorations * DECORATION_POINTS;
        snap.tableCount = tables;
        snap.setTableCount = setTables;
        snap.tablePoints = tables * TABLE_EMPTY_POINTS + setTables * TABLE_SET_BONUS;
        snap.giftsCount = gifts;

        if (tree == null) {
            snap.active = false;
            snap.level = 0;
            snap.points = 0;
            snap.pointsForCurrent = 0;
            snap.pointsForNext = getPointsForNextLevel(1);
            snap.pointsToNext = 0;
            snap.halfExtent = getHalfExtent(1);
            snap.treeX = 0;
            snap.treeY = 0;
            snap.treeZ = 0;
            snap.treeStage = 0;
            snap.treePoints = 0;
            snap.ornamentPoints = 0;
            snap.giftsMax = 0;
            snap.giftsRemaining = 0;
            snap.giftIntervalTicks = 0;
            return snap;
        }

        snap.active = true;
        snap.treeX = tree.xCoord;
        snap.treeY = tree.yCoord;
        snap.treeZ = tree.zCoord;
        snap.treeStage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        snap.treePoints = getTreePoints(snap.treeStage);
        snap.ornamentPoints = tree.getOrnamentMoodPoints();
        snap.points = snap.treePoints + snap.ornamentPoints
            + snap.snowPoints
            + snap.decorationPoints
            + snap.tablePoints;
        snap.level = getLevelForPoints(snap.points);
        snap.pointsForCurrent = getPointsForLevel(snap.level);
        snap.pointsForNext = getPointsForNextLevel(snap.level);
        snap.pointsToNext = pointsToNext(snap.points);
        snap.halfExtent = getHalfExtent(snap.level);
        boolean bounty = YulePassive.BOUNTY.isUnlocked(snap.level)
            && (planner.getPassiveMask() & YulePassive.BOUNTY.getBit()) != 0;
        snap.giftsMax = getGiftsMax(snap.level, bounty);
        snap.giftsRemaining = Math.max(0, snap.giftsMax - snap.giftsCount);
        snap.giftIntervalTicks = getGiftIntervalTicks(snap.level, bounty);
        return snap;
    }

    private static TileEntityYuleTree findStrongestTree(World world, int cx, int cy, int cz, int halfExtent) {
        if (world == null) {
            return null;
        }
        TileEntityYuleTree best = null;
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return null;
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

    /** Weighted rarity roll for a gift spawned by a region tree; fortuneBonus is added to stage + mood score. */
    public static YuleMailboxRarity rollGiftRarity(Random rand, int treeStage, int moodLevel, int fortuneBonus) {
        int score = Math.max(1, treeStage + moodLevel + fortuneBonus);
        int commonWeight = Math.max(4, 46 - score * 3);
        int rareWeight = Math.max(8, 20 + score);
        int epicWeight = Math.max(0, score * 2 - 8);
        int legendaryWeight = Math.max(0, (score - 9) * 4);
        int total = commonWeight + rareWeight + epicWeight + legendaryWeight;
        int roll = rand.nextInt(Math.max(1, total));
        if (roll < legendaryWeight) {
            return YuleMailboxRarity.LEGENDARY;
        }
        roll -= legendaryWeight;
        if (roll < epicWeight) {
            return YuleMailboxRarity.EPIC;
        }
        roll -= epicWeight;
        if (roll < rareWeight) {
            return YuleMailboxRarity.RARE;
        }
        return YuleMailboxRarity.COMMON;
    }
}
