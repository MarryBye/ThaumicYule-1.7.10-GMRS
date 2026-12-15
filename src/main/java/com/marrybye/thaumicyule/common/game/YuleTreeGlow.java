package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Client-side dynamic glow around decorated Thaum-Yolkas. Vanilla 1.7.10 block light is capped at level 15 from a
 * single block, so a 28-block tree only lit its base. The renderer/entity light mixins ask this registry for a soft
 * light contribution that scales with the tree stage and the number and glow of its ornaments, illuminating a much
 * larger radius and the full height of the tree without modifying world blocks.
 */
public final class YuleTreeGlow {

    private static final class Entry {

        final int x;
        final int y;
        final int z;
        final int stage;
        final int ornamentCount;
        final int glowingCount;
        final int level;
        final float radius;

        Entry(int x, int y, int z, int stage, int ornamentCount, int glowingCount) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.stage = stage;
            this.ornamentCount = ornamentCount;
            this.glowingCount = glowingCount;
            this.level = computeLightLevel(stage, ornamentCount, glowingCount);
            this.radius = 8.0F + this.level * 1.45F + ornamentCount * 0.9F;
        }
    }

    private static final Map<World, List<Entry>> TREES = new WeakHashMap<World, List<Entry>>();

    private YuleTreeGlow() {}

    /** Glow strength 0..15 used both for the base block light value and the aura. */
    public static int computeLightLevel(int stage, int ornamentCount, int glowingCount) {
        int base = stage >= 8 ? 12
            : stage >= 7 ? 11 : stage >= 6 ? 10 : stage >= 5 ? 8 : stage >= 4 ? 6 : stage >= 3 ? 4 : stage >= 2 ? 2 : 0;
        return Math.min(15, base + ornamentCount + glowingCount * 2);
    }

    public static synchronized void update(World world, int x, int y, int z, int stage, int ornamentCount,
        int glowingCount) {
        if (world == null) {
            return;
        }
        List<Entry> list = TREES.get(world);
        if (list == null) {
            list = new ArrayList<Entry>();
            TREES.put(world, list);
        }
        for (int i = 0; i < list.size(); i++) {
            Entry entry = list.get(i);
            if (entry.x == x && entry.y == y && entry.z == z) {
                list.set(i, new Entry(x, y, z, stage, ornamentCount, glowingCount));
                return;
            }
        }
        list.add(new Entry(x, y, z, stage, ornamentCount, glowingCount));
    }

    public static synchronized void remove(World world, int x, int y, int z) {
        if (world == null) {
            return;
        }
        List<Entry> list = TREES.get(world);
        if (list == null) {
            return;
        }
        Iterator<Entry> iterator = list.iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (entry.x == x && entry.y == y && entry.z == z) {
                iterator.remove();
            }
        }
        if (list.isEmpty()) {
            TREES.remove(world);
        }
    }

    /** Radius in blocks marked for a client render update when the tree's glow changes. */
    public static synchronized int getUpdateRadius(World world, int x, int y, int z) {
        List<Entry> list = TREES.get(world);
        if (list != null) {
            for (Entry entry : list) {
                if (entry.x == x && entry.y == y && entry.z == z) {
                    return (int) Math.ceil(entry.radius) + 2;
                }
            }
        }
        return 24;
    }

    /** Extra block light (0..15) contributed at a world position by nearby decorated trees. */
    public static synchronized int getLight(World world, int blockX, int blockY, int blockZ) {
        if (world == null) {
            return 0;
        }
        List<Entry> list = TREES.get(world);
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int best = 0;
        double px = blockX + 0.5D;
        double py = blockY + 0.5D;
        double pz = blockZ + 0.5D;
        for (int i = 0; i < list.size(); i++) {
            Entry entry = list.get(i);
            double height = TileEntityYuleTree.TREE_HEIGHTS[Math
                .max(0, Math.min(TileEntityYuleTree.MAX_STAGE, entry.stage))];
            double pixel = height / 32.0D;
            double dx = px - (entry.x + 0.5D);
            double dz = pz - (entry.z + 0.5D);
            double radial = Math.sqrt(dx * dx + dz * dz);
            double cy = py - entry.y;
            // Keep in sync with BlockYuleTree/generate_tree.mjs (tier0.y0 - 0.35px droop = 2.15px).
            double canopyBottom = 2.15D * pixel;
            double verticalGap = 0.0D;
            double coneRadius = 0.0D;
            if (cy < canopyBottom) {
                verticalGap = canopyBottom - cy;
            } else if (cy > height) {
                verticalGap = cy - height;
            } else {
                double modelY = cy / pixel;
                double f = Math.max(0.0D, Math.min(1.0D, (modelY - 2.15D) / (32.0D - 2.15D)));
                coneRadius = (8.8D + (0.12D - 8.8D) * f) * pixel;
            }
            double radialGap = Math.max(0.0D, radial - coneRadius);
            double dist = Math.sqrt(radialGap * radialGap + verticalGap * verticalGap);
            if (dist >= entry.radius) {
                continue;
            }
            int value = dist <= 0.0001D ? entry.level : (int) Math.round(entry.level * (1.0D - dist / entry.radius));
            if (value > best) {
                best = value;
            }
        }
        return best;
    }
}
