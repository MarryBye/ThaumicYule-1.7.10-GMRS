package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/**
 * Wall-mounted kitchen cabinets in oak, spruce and dark oak with pull-out drawers, opening doors or a drawer + door
 * hybrid. Each is one block wide and tall and half a block deep, flush with the wall; right-click opens storage and
 * animates the front.
 */
public final class BlockYuleWallCabinet extends BlockYuleDecor {

    public static final String[] STYLES = { "drawers", "doors", "hybrid" };
    public static final String[] WOODS = { "oak", "spruce", "dark_oak" };

    public static final String[] NAMES = { "wall_drawers_oak", "wall_drawers_spruce", "wall_drawers_dark_oak",
        "wall_doors_oak", "wall_doors_spruce", "wall_doors_dark_oak", "wall_hybrid_oak", "wall_hybrid_spruce",
        "wall_hybrid_dark_oak" };

    public static final String[] MODELS = buildModels();
    public static final float[][] BOUNDS = buildBounds();
    private static final int[] LIGHT = new int[NAMES.length];

    public BlockYuleWallCabinet() {
        super("yule_wall_cabinet", NAMES, MODELS, BOUNDS, LIGHT, "furniture_");
    }

    private static String[] buildModels() {
        String[] out = new String[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) {
            out[i] = "yule_wall_cabinet_" + NAMES[i].substring("wall_".length());
        }
        return out;
    }

    private static float[][] buildBounds() {
        float[][] out = new float[NAMES.length][];
        for (int i = 0; i < NAMES.length; i++) {
            float depth = i < 3 ? 0.5125F : 0.5188F;
            out[i] = new float[] { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, depth };
        }
        return out;
    }

    public static int safeMeta(int meta) {
        return Math.max(0, Math.min(NAMES.length - 1, meta));
    }

    public static int getStyle(int meta) {
        return safeMeta(meta) / 3;
    }

    public static int getWoodIndex(int meta) {
        return safeMeta(meta) % 3;
    }

    public static String getVariantKey(int meta) {
        return STYLES[getStyle(meta)] + "_" + WOODS[getWoodIndex(meta)];
    }

    public static boolean hasDrawer(int meta) {
        int style = getStyle(meta);
        return style == 0 || style == 2;
    }

    public static boolean hasDoors(int meta) {
        int style = getStyle(meta);
        return style == 1 || style == 2;
    }

    public static String getBodyModel(int meta) {
        return "yule_wall_cabinet_body_" + getVariantKey(meta);
    }

    public static String getDrawerModel(int meta) {
        return "yule_wall_cabinet_drawer_" + getVariantKey(meta);
    }

    public static String getDoorLeftModel(int meta) {
        return "yule_wall_cabinet_door_left_" + getVariantKey(meta);
    }

    public static String getDoorRightModel(int meta) {
        return "yule_wall_cabinet_door_right_" + getVariantKey(meta);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleCrate();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
            YuleAccess.sendDenied(player);
            return true;
        }
        int meta = safeMeta(world.getBlockMetadata(x, y, z));
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityYuleCrate)) {
            return false;
        }
        String sound = hasDrawer(meta) ? YuleSounds.CABINET_OPEN : YuleSounds.DOOR_CREAK;
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.GUI_OPEN, 0.65F, 1.0F);
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, sound, 0.65F, 1.05F);
        player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_CRATE, world, x, y, z);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world != null && !world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof IInventory) {
                IInventory inventory = (IInventory) tile;
                for (int i = 0; i < inventory.getSizeInventory(); i++) {
                    ItemStack stack = inventory.getStackInSlot(i);
                    if (stack != null) {
                        dropBlockAsItem(world, x, y, z, stack);
                    }
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
