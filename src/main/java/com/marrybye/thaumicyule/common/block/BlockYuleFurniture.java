package com.marrybye.thaumicyule.common.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleSeating;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/**
 * Small wooden furniture: three chairs, three stools and three connectable tables (oak, spruce, dark oak).
 * Chairs and stools are sittable. Tables connect orthogonally into groups up to 3x3 and keep their legs at the outer
 * corners; chairs connect into groups up to four blocks in a 2x2 square.
 */
public final class BlockYuleFurniture extends BlockYuleDecor {

    public static final String[] NAMES = { "chair_oak", "chair_spruce", "chair_dark_oak", "stool_oak", "stool_spruce",
        "stool_dark_oak", "table_oak", "table_spruce", "table_dark_oak", "chair_plain_oak", "chair_plain_spruce",
        "chair_plain_dark_oak", "stool_plain_oak", "stool_plain_spruce", "stool_plain_dark_oak" };

    public static final String[] MODELS = { "yule_chair_oak", "yule_chair_spruce", "yule_chair_dark_oak",
        "yule_stool_oak", "yule_stool_spruce", "yule_stool_dark_oak", "yule_furniture_table_oak",
        "yule_furniture_table_spruce", "yule_furniture_table_dark_oak", "yule_chair_plain_oak",
        "yule_chair_plain_spruce", "yule_chair_plain_dark_oak", "yule_stool_plain_oak", "yule_stool_plain_spruce",
        "yule_stool_plain_dark_oak" };

    public static final String[] WOODS = { "oak", "spruce", "dark_oak" };

    public static final float[][] BOUNDS = { { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.9F, 0.825F }, // chair_oak
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.9F, 0.825F }, // chair_spruce
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.9F, 0.825F }, // chair_dark_oak
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.55F, 0.825F }, // stool_oak
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.55F, 0.825F }, // stool_spruce
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.55F, 0.825F }, // stool_dark_oak
        { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F }, // table_oak
        { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F }, // table_spruce
        { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F }, // table_dark_oak
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.9F, 0.8375F }, // chair_plain_oak
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.9F, 0.8375F }, // chair_plain_spruce
        { 0.1563F, 0.0F, 0.1875F, 0.8438F, 0.9F, 0.8375F }, // chair_plain_dark_oak
        { 0.1563F, 0.0F, 0.1563F, 0.8438F, 0.4625F, 0.8438F }, // stool_plain_oak
        { 0.1563F, 0.0F, 0.1563F, 0.8438F, 0.4625F, 0.8438F }, // stool_plain_spruce
        { 0.1563F, 0.0F, 0.1563F, 0.8438F, 0.4625F, 0.8438F }, // stool_plain_dark_oak
    };

    private static final int[] LIGHT = new int[NAMES.length];

    public BlockYuleFurniture() {
        super("yule_furniture", NAMES, MODELS, BOUNDS, LIGHT, "furniture_");
    }

    public static boolean isChairMeta(int meta) {
        return (meta >= 0 && meta < 3) || (meta >= 9 && meta < 12);
    }

    public static boolean isStoolMeta(int meta) {
        return (meta >= 3 && meta < 6) || (meta >= 12 && meta < 15);
    }

    public static boolean isTableMeta(int meta) {
        return meta >= 6 && meta < 9;
    }

    public static double getSeatTop(int meta) {
        if (meta >= 0 && meta < 3) {
            return 0.6125D; // cushioned chair
        }
        if (meta >= 3 && meta < 6) {
            return 0.55D; // cushioned stool
        }
        if (meta >= 9 && meta < 12) {
            return 0.5375D; // plain wooden chair
        }
        if (meta >= 12 && meta < 15) {
            return 0.4625D; // plain wooden stool
        }
        return 0.5D;
    }

    public static String getWoodName(int meta) {
        return WOODS[Math.max(0, Math.min(2, meta % 3))];
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int meta = world.getBlockMetadata(x, y, z);
        boolean chair = isChairMeta(meta);
        boolean stool = isStoolMeta(meta);
        if (!chair && !stool) {
            return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
        }
        if (player.isSneaking()) {
            return false;
        }
        if (!world.isRemote) {
            if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            TileEntity tile = world.getTileEntity(x, y, z);
            int rotation = tile instanceof TileEntityYuleDecor ? ((TileEntityYuleDecor) tile).getRotation() : 0;
            double seatTop = getSeatTop(meta);
            if (!YuleSeating.sit(world, x, y, z, player, seatTop, rotation) && player.ridingEntity == null) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.seat.occupied"));
            }
        }
        return true;
    }

    // ---- table connectivity (up to 3x3) ----

    /** Returns connected table coordinates in the same 3x3 component, or a set containing only this block. */
    private static Set<Long> getTableComponent(World world, int x, int y, int z) {
        return getComponent(world, x, y, z, true, 3);
    }

    /**
     * Same-kind furniture connected to the cell, or just the cell when the group does not fit the maximum square. The
     * walk stops as soon as the group is too large, so rendering huge table rows stays cheap.
     */
    private static Set<Long> getComponent(World world, int x, int y, int z, boolean tables, int maxSide) {
        Set<Long> visited = new HashSet<Long>();
        List<int[]> queue = new ArrayList<int[]>();
        queue.add(new int[] { x, z });
        visited.add(pack(x, y, z));
        int minX = x, maxX = x, minZ = z, maxZ = z;
        int[] dxs = { 1, -1, 0, 0 };
        int[] dzs = { 0, 0, 1, -1 };
        for (int index = 0; index < queue.size(); index++) {
            int[] cur = queue.get(index);
            for (int dir = 0; dir < 4; dir++) {
                int nx = cur[0] + dxs[dir];
                int nz = cur[1] + dzs[dir];
                long key = pack(nx, y, nz);
                if (visited.contains(key) || world.getBlock(nx, y, nz) != ModBlocks.yuleFurniture) {
                    continue;
                }
                int meta = world.getBlockMetadata(nx, y, nz);
                if (tables ? !isTableMeta(meta) : !isChairMeta(meta)) {
                    continue;
                }
                minX = Math.min(minX, nx);
                maxX = Math.max(maxX, nx);
                minZ = Math.min(minZ, nz);
                maxZ = Math.max(maxZ, nz);
                if (maxX - minX >= maxSide || maxZ - minZ >= maxSide) {
                    return Collections.singleton(pack(x, y, z));
                }
                visited.add(key);
                queue.add(new int[] { nx, nz });
            }
        }
        return visited;
    }

    /** Whether a hex table/counter block sits next to this table cell and hides the shared leg. */
    private static boolean isCounterNeighbour(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block == ModBlocks.yuleCrate || block == ModBlocks.yuleKitchen;
    }

    /** Whether the table at x,y,z needs a leg at the given local corner (cornerX/cornerZ are -1 or +1). */
    public static boolean hasTableLegAt(World world, int x, int y, int z, int cornerX, int cornerZ) {
        Set<Long> component = getTableComponent(world, x, y, z);
        int nx = x + (cornerX < 0 ? -1 : 1);
        int nz = z + (cornerZ < 0 ? -1 : 1);
        return !component.contains(pack(nx, y, z)) && !component.contains(pack(x, y, nz))
            && !isCounterNeighbour(world, nx, y, z)
            && !isCounterNeighbour(world, x, y, nz);
    }

    // ---- chair connectivity (up to 4 chairs in a 2x2 square) ----

    public static boolean isChairConnected(World world, int x, int y, int z, int dx, int dz) {
        return getComponent(world, x, y, z, false, 2).contains(pack(x + dx, y, z + dz));
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (y & 0xFFF) << 26) | (long) (z & 0x3FFFFFF);
    }
}
