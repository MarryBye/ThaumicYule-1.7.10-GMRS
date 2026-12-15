package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Computes the shared Holiday Festival zone around a Thaum-Yolka. The tree is the centre; tree height, hung ornaments,
 * placed decorations and holiday tables contribute points. Other trees never add points to the same zone.
 */
public final class YuleFestival {

    public static final int MAX_LEVEL = 10;
    private static final int[] LEVEL_THRESHOLDS = { 0, 20, 45, 75, 110, 150, 195, 245, 300, 360 };

    private YuleFestival() {}

    public static final class Snapshot {

        public int level = 1;
        public int points;
        public int pointsForCurrent;
        public int pointsForNext = -1;
        public int pointsToNext;
        public int radius;
        public int treePoints;
        public int ornamentPoints;
        public int decorationCount;
        public int decorationPoints;
        public int tableCount;
        public int setTableCount;
        public int tablePoints;
        public int giftsCount;
        public int giftsMax;
        public int giftsRemaining;
    }

    public static int getRadius(int stage) {
        return Math.max(3, Config.festivalBaseRadius + Math.max(0, stage) * Config.festivalRadiusPerStage);
    }

    public static int getTreePoints(int stage) {
        return 5 + Math.max(0, stage) * 10;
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

    public static Snapshot compute(TileEntityYuleTree tree) {
        Snapshot snap = new Snapshot();
        int stage = tree.getStage();
        World world = tree.getWorldObj();
        snap.radius = getRadius(stage);
        snap.treePoints = getTreePoints(stage);
        snap.ornamentPoints = tree.getHangingPoints();

        int decorations = 0;
        int tables = 0;
        int setTables = 0;
        int gifts = 0;
        if (world != null) {
            int radius = snap.radius;
            int radiusSq = radius * radius;
            int cx = tree.xCoord;
            int cy = tree.yCoord;
            int cz = tree.zCoord;
            int minY = cy - 8;
            int maxY = cy + Math.max(14, Math.min(32, (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage]) + 4));
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radiusSq) {
                        continue;
                    }
                    int x = cx + dx;
                    int z = cz + dz;
                    if (!world.blockExists(x, cy, z)) {
                        continue;
                    }
                    for (int y = minY; y <= maxY; y++) {
                        Block block = world.getBlock(x, y, z);
                        if (ModBlocks.isYuleDecoration(block)) {
                            decorations++;
                        } else if (block == ModBlocks.yuleTable) {
                            tables++;
                            TileEntity tile = world.getTileEntity(x, y, z);
                            if (tile instanceof TileEntityYuleTable && ((TileEntityYuleTable) tile).isSetTable()) {
                                setTables++;
                            }
                        } else if (block == ModBlocks.yuleGift) {
                            gifts++;
                        }
                    }
                }
            }
        }
        snap.decorationCount = decorations;
        snap.decorationPoints = decorations * 2;
        snap.tableCount = tables;
        snap.setTableCount = setTables;
        snap.tablePoints = tables * 3 + setTables * 5;
        snap.points = snap.treePoints + snap.ornamentPoints + snap.decorationPoints + snap.tablePoints;
        snap.level = getLevelForPoints(snap.points);
        snap.pointsForCurrent = getPointsForLevel(snap.level);
        snap.pointsForNext = getPointsForNextLevel(snap.level);
        snap.pointsToNext = pointsToNext(snap.points);
        snap.giftsMax = Math.max(1, Config.treeBaseGifts + stage * Config.treeGiftsPerStage + snap.level);
        snap.giftsCount = gifts;
        snap.giftsRemaining = Math.max(0, snap.giftsMax - gifts);
        return snap;
    }

    /** Finds the strongest festival tree whose zone covers the given position, or null when outside every zone. */
    public static TileEntityYuleTree findFestivalTreeAt(World world, double x, double y, double z) {
        if (world == null) {
            return null;
        }
        TileEntityYuleTree best = null;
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
            if (!(entry instanceof TileEntityYuleTree)) {
                continue;
            }
            TileEntityYuleTree tree = (TileEntityYuleTree) entry;
            if (tree.getWorldObj() != world) {
                continue;
            }
            int stage = tree.getStage();
            int radius = tree.getFestivalRadius();
            if (radius <= 0) {
                radius = getRadius(stage);
            }
            double dx = x - (tree.xCoord + 0.5D);
            double dz = z - (tree.zCoord + 0.5D);
            if (dx * dx + dz * dz > (double) radius * radius) {
                continue;
            }
            int minY = tree.yCoord - 12;
            int maxY = tree.yCoord + Math.max(20, (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage]) + 8);
            if (y < minY || y > maxY) {
                continue;
            }
            int level = tree.getFestivalLevel();
            int points = tree.getFestivalPoints();
            double dist = dx * dx + dz * dz;
            if (level > bestLevel
                || (level == bestLevel && (points > bestPoints || (points == bestPoints && dist < bestDist)))) {
                best = tree;
                bestLevel = level;
                bestPoints = points;
                bestDist = dist;
            }
        }
        return best;
    }

    /** Weighted rarity roll for a gift spawned by a tree at the given stage and festival level. */
    public static YuleMailboxRarity rollGiftRarity(Random rand, int stage, int festivalLevel) {
        int score = Math.max(1, stage + festivalLevel);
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
