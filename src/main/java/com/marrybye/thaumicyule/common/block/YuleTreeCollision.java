package com.marrybye.thaumicyule.common.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Tracks loaded Thaum-Yolka bases so the collision and ray-trace mixins can test the whole multi-block tree.
 * A single 1.7.10 block is only queried for collision in the one-block vertical slice around an entity, so a giant
 * tree whose bounds extend upwards would otherwise only be solid next to its base block.
 */
public final class YuleTreeCollision {

    private static final Map<World, Set<Long>> TREES = new WeakHashMap<World, Set<Long>>();

    private YuleTreeCollision() {}

    public static synchronized void register(World world, int x, int y, int z) {
        if (world == null) {
            return;
        }
        Set<Long> set = TREES.get(world);
        if (set == null) {
            set = new HashSet<Long>();
            TREES.put(world, set);
        }
        set.add(encode(x, y, z));
    }

    public static synchronized void unregister(World world, int x, int y, int z) {
        if (world == null) {
            return;
        }
        Set<Long> set = TREES.get(world);
        if (set != null) {
            set.remove(encode(x, y, z));
            if (set.isEmpty()) {
                TREES.remove(world);
            }
        }
    }

    private static long encode(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (y & 0xFFF) << 26) | (z & 0x3FFFFFFL);
    }

    /** Adds every tree box intersecting the query box. Called from the World collision mixin. */
    public static void addCollisionBoxes(World world, AxisAlignedBB mask, List<AxisAlignedBB> out, Entity entity) {
        List<int[]> positions = nearby(world, mask);
        for (int[] pos : positions) {
            Block block = world.getBlock(pos[0], pos[1], pos[2]);
            if (block instanceof BlockYuleTree) {
                ((BlockYuleTree) block).addTreeCollisionBoxes(world, pos[0], pos[1], pos[2], mask, out, entity);
            }
        }
    }

    private static synchronized List<int[]> nearby(World world, AxisAlignedBB mask) {
        List<int[]> result = new ArrayList<int[]>();
        Set<Long> set = TREES.get(world);
        if (set == null || set.isEmpty()) {
            return result;
        }
        Iterator<Long> iterator = set.iterator();
        while (iterator.hasNext()) {
            long key = iterator.next();
            int x = (int) (key >> 38);
            if ((x & 0x2000000) != 0) {
                x |= ~0x3FFFFFF;
            }
            int y = (int) ((key >> 26) & 0xFFF);
            int z = (int) (key & 0x3FFFFFF);
            if ((z & 0x2000000) != 0) {
                z |= ~0x3FFFFFF;
            }
            if (!world.blockExists(x, y, z)) {
                iterator.remove();
                continue;
            }
            if (world.getBlock(x, y, z) instanceof BlockYuleTree) {
                double maxRadius = 20.0D;
                double maxHeight = 58.0D;
                if (mask.maxX >= x + 0.5D - maxRadius && mask.minX <= x + 0.5D + maxRadius
                    && mask.maxZ >= z + 0.5D - maxRadius
                    && mask.minZ <= z + 0.5D + maxRadius
                    && mask.maxY >= y
                    && mask.minY <= y + maxHeight) {
                    result.add(new int[] { x, y, z });
                }
            } else {
                iterator.remove();
            }
        }
        return result;
    }

    /** Nearest Thaum-Yolka shape hit along the ray, or null. Called from the World ray-trace mixin. */
    public static MovingObjectPosition rayTrace(World world, Vec3 start, Vec3 end) {
        AxisAlignedBB swept = AxisAlignedBB.getBoundingBox(
            Math.min(start.xCoord, end.xCoord) - 20.0D,
            Math.min(start.yCoord, end.yCoord) - 1.0D,
            Math.min(start.zCoord, end.zCoord) - 20.0D,
            Math.max(start.xCoord, end.xCoord) + 20.0D,
            Math.max(start.yCoord, end.yCoord) + 1.0D,
            Math.max(start.zCoord, end.zCoord) + 20.0D);
        List<int[]> positions = nearby(world, swept);
        MovingObjectPosition best = null;
        double bestDist = Double.MAX_VALUE;
        for (int[] pos : positions) {
            Block block = world.getBlock(pos[0], pos[1], pos[2]);
            if (!(block instanceof BlockYuleTree)) {
                continue;
            }
            MovingObjectPosition hit = ((BlockYuleTree) block).rayTraceTree(world, pos[0], pos[1], pos[2], start, end);
            if (hit != null && hit.hitVec != null) {
                double dx = hit.hitVec.xCoord - start.xCoord;
                double dy = hit.hitVec.yCoord - start.yCoord;
                double dz = hit.hitVec.zCoord - start.zCoord;
                double dist = dx * dx + dy * dy + dz * dz;
                if (dist < bestDist) {
                    bestDist = dist;
                    best = hit;
                }
            }
        }
        return best;
    }
}
