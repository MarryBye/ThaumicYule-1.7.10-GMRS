package com.marrybye.thaumicyule.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/**
 * Holiday decorations. The base block keeps metadata 0..8 stable and adds mistletoe, gumdrops, a tea kettle, a lantern
 * and a mini spruce at 9..15; {@link BlockYuleDecorFestive} holds the second decoration block, and
 * {@link BlockYuleDecorCozy} / {@link BlockYuleDecorExtra} hold the cozy and connectable sets. Every variant has a
 * model-fitted selection and collision box built from its baked model bounds, transformed by its placement mount
 * (floor, ceiling or a wall face) and horizontal rotation.
 */
public class BlockYuleDecor extends BlockContainer {

    public static final String[] NAMES = { "wreath", "stocking", "candle", "candy_cane", "gingerbread_house",
        "fir_candle", "sled", "snowman", "present", "mistletoe", "red_gumdrop", "green_gumdrop", "blue_gumdrop",
        "tea_kettle", "lantern", "mini_spruce" };

    public static final String[] MODELS = { "yule_wreath", "yule_stocking", "yule_candle", "yule_candy_cane",
        "yule_gingerbread_house_big", "yule_fir_candle", "yule_sled_big", "yule_snowman_big", "yule_present",
        "yule_mistletoe", "yule_gumdrop_red", "yule_gumdrop_green", "yule_gumdrop_blue", "yule_tea_kettle",
        "yule_lantern", "yule_mini_spruce_big" };

    /** Model bounds in block units (minX, minY, minZ, maxX, maxY, maxZ), generated from the baked model bounds. */
    public static final float[][] BOUNDS = { { 0.0F, 0.0F, 0.3672F, 1.0F, 1.0F, 0.6328F }, // wreath
        { 0.1248F, 0.0F, 0.4688F, 0.892F, 0.9522F, 0.5313F }, // stocking
        { 0.375F, 0.0F, 0.375F, 0.625F, 0.9F, 0.625F }, // candle
        { 0.3906F, 0.0F, 0.2811F, 0.6094F, 0.9414F, 0.7187F }, // candy_cane
        { 0.0938F, 0.0F, 0.2232F, 1.9063F, 1.6992F, 1.7768F }, // gingerbread_house 2x2
        { 0.152F, 0.0F, 0.0082F, 0.9102F, 0.8875F, 0.95F }, // fir_candle
        { 0.2638F, 0.0F, 0.0469F, 1.7362F, 0.8824F, 0.9531F }, // sled 2x1
        { 0.0938F, 0.0F, 0.1563F, 0.9063F, 1.875F, 0.8438F }, // snowman 1x2
        { 0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F }, // present
        { 0.1094F, 0.0002F, 0.1406F, 0.8594F, 1.0F, 0.8906F }, // mistletoe
        { 0.1094F, 0.0F, 0.1094F, 0.8906F, 0.625F, 0.8906F }, // red_gumdrop
        { 0.1094F, 0.0F, 0.1094F, 0.8906F, 0.625F, 0.8906F }, // green_gumdrop
        { 0.1094F, 0.0F, 0.1094F, 0.8906F, 0.625F, 0.8906F }, // blue_gumdrop
        { 0.1375F, 0.0F, 0.0346F, 0.8625F, 0.6797F, 0.9652F }, // tea_kettle
        { 0.2375F, 0.0F, 0.2375F, 0.7625F, 0.875F, 0.7625F }, // lantern
        { 0.0625F, 0.0F, 0.125F, 0.9375F, 1.875F, 0.875F }, // mini_spruce 1x2
    };

    public static final int[] LIGHT = { 0, 0, 12, 0, 0, 11, 0, 0, 0, 0, 0, 0, 0, 0, 13, 0 };

    private final String[] names;
    private final String[] models;
    private final float[][] bounds;
    private final int[] light;
    private final IIcon[] icons;
    private final String iconPrefix;

    public BlockYuleDecor() {
        this("yule_decor", NAMES, MODELS, BOUNDS, LIGHT, "decor_");
    }

    protected BlockYuleDecor(String blockName, String[] names, String[] models, float[][] bounds, int[] light,
        String iconPrefix) {
        super(Material.wood);
        this.names = names;
        this.models = models;
        this.bounds = bounds;
        this.light = light;
        this.icons = new IIcon[names.length];
        this.iconPrefix = iconPrefix;
        setBlockName(blockName);
        setHardness(0.8F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public int getVariantCount() {
        return names.length;
    }

    public String getVariantName(int meta) {
        return names[clampMeta(meta)];
    }

    public String getModelName(int meta) {
        return models[clampMeta(meta)];
    }

    public int clampMeta(int meta) {
        return Math.max(0, Math.min(names.length - 1, meta));
    }

    /** Wreaths lie flat when placed on a floor or ceiling instead of standing on their rim. */
    public boolean isFlatOnHorizontal(int meta) {
        return getClass() == BlockYuleDecor.class && clampMeta(meta) == 0;
    }

    /** Cleared while removing the other cells of a multi-block decoration so cleanup does not recurse. */
    private static boolean cleaningMulti;

    /** Footprint in model cells (width X, height Y, depth Z) for enlarged multi-block decorations, or null. */
    public int[] getMultiSize(int meta) {
        if (getClass() == BlockYuleDecor.class) {
            switch (clampMeta(meta)) {
                case 4:
                    return new int[] { 2, 2, 2 }; // gingerbread house 2x2 footprint, 2 blocks tall
                case 6:
                    return new int[] { 2, 1, 1 }; // sled 2x1
                case 7:
                    return new int[] { 1, 2, 1 }; // snowman 1x2
                case 15:
                    return new int[] { 1, 2, 1 }; // miniature spruce 1x2
                default:
                    return null;
            }
        }
        return null;
    }

    /**
     * Returns all cells of a multi-block decoration relative to its master cell:
     * {worldOffsetX, yOffset, worldOffsetZ, modelCellX, cellY, modelCellZ}. The master cell comes first.
     */
    public int[][] getMultiCells(int meta, int rotation) {
        int[] size = getMultiSize(meta);
        if (size == null) {
            return new int[0][];
        }
        int width = size[0];
        int height = size[1];
        int depth = size[2];
        int[][] cells = new int[width * height * depth][];
        int index = 0;
        for (int cy = 0; cy < height; cy++) {
            for (int cx = 0; cx < width; cx++) {
                for (int cz = 0; cz < depth; cz++) {
                    float[] p = rotatePointPx(8.0F + cx * 16.0F, 0.0F, 8.0F + cz * 16.0F, rotation, false);
                    int dx = Math.round((p[0] - 8.0F) / 16.0F);
                    int dz = Math.round((p[2] - 8.0F) / 16.0F);
                    cells[index++] = new int[] { dx, cy, dz, cx, cy, cz };
                }
            }
        }
        return cells;
    }

    private float[] getMultiBlockBounds(World world, int x, int y, int z, int meta, TileEntityYuleDecor tile) {
        float[] basePx = getBaseBoundsPx(meta);
        int cellY = tile == null ? 0 : tile.getMultiCellY();
        float maxY = basePx[4] / 16.0F - cellY;
        maxY = Math.max(0.125F, Math.min(1.0F, maxY));
        return new float[] { 0.0F, 0.0F, 0.0F, 1.0F, maxY, 1.0F };
    }

    // ---- placement orientation and model-space transforms ----

    /** Face of this block that touches its supporting block/floor/ceiling: 0 floor, 1 ceiling, 2..5 walls. */
    public static int mountFaceForPlacement(int clickedSide) {
        return clickedSide ^ 1;
    }

    /** Rotation in 90-degree steps: walls follow the wall, floor/ceiling decor faces the placing player. */
    public static int rotationForPlacement(int mountFace, float playerYaw) {
        switch (mountFace) {
            case 2:
                return 0;
            case 3:
                return 2;
            case 4:
                return 1;
            case 5:
                return 3;
            default:
                return ((int) Math.floor((180.0F - playerYaw) / 90.0F + 0.5F)) & 3;
        }
    }

    public float[] getBaseBoundsPx(int meta) {
        float[] b = bounds[clampMeta(meta)];
        return new float[] { b[0] * 16.0F, b[1] * 16.0F, b[2] * 16.0F, b[3] * 16.0F, b[4] * 16.0F, b[5] * 16.0F };
    }

    private static float[] rotatePointPx(float x, float y, float z, int rotation, boolean flat) {
        if (flat) {
            // Lay the vertical model plane flat around the model's (y=8, z=8) axis.
            float ny = 16.0F - z;
            float nz = y;
            y = ny;
            z = nz;
        }
        double angle = Math.toRadians((rotation & 3) * 90.0D);
        double cos = Math.round(Math.cos(angle) * 1.0E6D) / 1.0E6D;
        double sin = Math.round(Math.sin(angle) * 1.0E6D) / 1.0E6D;
        double dx = x - 8.0D;
        double dz = z - 8.0D;
        float rx = (float) (8.0D + dx * cos + dz * sin);
        float rz = (float) (8.0D - dx * sin + dz * cos);
        return new float[] { rx, y, rz };
    }

    private static float[] rotateBoundsPx(float[] basePx, int rotation, boolean flat) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? basePx[0] : basePx[3];
            float y = (i & 2) == 0 ? basePx[1] : basePx[4];
            float z = (i & 4) == 0 ? basePx[2] : basePx[5];
            float[] p = rotatePointPx(x, y, z, rotation, flat);
            minX = Math.min(minX, p[0]);
            minY = Math.min(minY, p[1]);
            minZ = Math.min(minZ, p[2]);
            maxX = Math.max(maxX, p[0]);
            maxY = Math.max(maxY, p[1]);
            maxZ = Math.max(maxZ, p[2]);
        }
        return new float[] { minX, minY, minZ, maxX, maxY, maxZ };
    }

    private static float[] shiftForBounds(float[] rotatedPx, int mountFace) {
        switch (mountFace) {
            case 1:
                return new float[] { 0.0F, 16.0F - rotatedPx[4], 0.0F };
            case 2:
                return new float[] { 0.0F, 0.0F, -rotatedPx[2] };
            case 3:
                return new float[] { 0.0F, 0.0F, 16.0F - rotatedPx[5] };
            case 4:
                return new float[] { -rotatedPx[0], 0.0F, 0.0F };
            case 5:
                return new float[] { 16.0F - rotatedPx[3], 0.0F, 0.0F };
            case 0:
            default:
                return new float[] { 0.0F, -rotatedPx[1], 0.0F };
        }
    }

    /** Translation in model pixels that puts the rotated model flush against its floor/ceiling/wall. */
    public float[] getTransformShiftPx(int meta, int mountFace, int rotation) {
        boolean flat = isFlatOnHorizontal(meta) && (mountFace == 0 || mountFace == 1);
        float[] rotated = rotateBoundsPx(getBaseBoundsPx(meta), rotation, flat);
        return shiftForBounds(rotated, mountFace);
    }

    /** Transformed selection/collision bounds in block units (0..1). */
    public float[] getTransformedBounds(int meta, int mountFace, int rotation) {
        boolean flat = isFlatOnHorizontal(meta) && (mountFace == 0 || mountFace == 1);
        float[] rotated = rotateBoundsPx(getBaseBoundsPx(meta), rotation, flat);
        float[] shift = shiftForBounds(rotated, mountFace);
        return new float[] { (rotated[0] + shift[0]) / 16.0F, (rotated[1] + shift[1]) / 16.0F,
            (rotated[2] + shift[2]) / 16.0F, (rotated[3] + shift[0]) / 16.0F, (rotated[4] + shift[1]) / 16.0F,
            (rotated[5] + shift[2]) / 16.0F };
    }

    /** Transforms a model-space pixel point into block-local pixel coordinates (0..16). */
    public float[] transformPointPx(int meta, float px, float py, float pz, int mountFace, int rotation) {
        boolean flat = isFlatOnHorizontal(meta) && (mountFace == 0 || mountFace == 1);
        float[] p = rotatePointPx(px, py, pz, rotation, flat);
        float[] shift = getTransformShiftPx(meta, mountFace, rotation);
        return new float[] { p[0] + shift[0], p[1] + shift[1], p[2] + shift[2] };
    }

    private TileEntityYuleDecor getTile(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityYuleDecor ? (TileEntityYuleDecor) tile : null;
    }

    private AxisAlignedBB getBoundsForMeta(World world, int x, int y, int z) {
        int meta = clampMeta(world.getBlockMetadata(x, y, z));
        TileEntityYuleDecor tile = getTile(world, x, y, z);
        if (getMultiSize(meta) != null) {
            float[] b = getMultiBlockBounds(world, x, y, z, meta, tile);
            return AxisAlignedBB.getBoundingBox(x + b[0], y + b[1], z + b[2], x + b[3], y + b[4], z + b[5]);
        }
        int mountFace = tile == null ? 0 : tile.getMountFace();
        int rotation = tile == null ? 0 : tile.getRotation();
        float[] b = getTransformedBounds(meta, mountFace, rotation);
        return AxisAlignedBB.getBoundingBox(x + b[0], y + b[1], z + b[2], x + b[3], y + b[4], z + b[5]);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        for (int i = 0; i < names.length; i++) {
            icons[i] = register.registerIcon("thaumicyule:" + iconPrefix + names[i]);
        }
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icons[clampMeta(meta)];
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int meta = clampMeta(world.getBlockMetadata(x, y, z));
        return meta < light.length ? light[meta] : 0;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < names.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(this, 1, world.getBlockMetadata(x, y, z));
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = clampMeta(world.getBlockMetadata(x, y, z));
        TileEntityYuleDecor tile = getTile(world, x, y, z);
        if (getMultiSize(meta) != null) {
            float[] multi = getMultiBlockBounds(null, x, y, z, meta, tile);
            setBlockBounds(multi[0], multi[1], multi[2], multi[3], multi[4], multi[5]);
            return;
        }
        int mountFace = tile == null ? 0 : tile.getMountFace();
        int rotation = tile == null ? 0 : tile.getRotation();
        float[] b = getTransformedBounds(meta, mountFace, rotation);
        setBlockBounds(b[0], b[1], b[2], b[3], b[4], b[5]);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        return getBoundsForMeta(world, x, y, z);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return getBoundsForMeta(world, x, y, z);
    }

    /** Pure decorative tables and foods do nothing on right-click: no animation, no sound, no GUI. */
    public static boolean isSilentInteraction(Block block, int meta) {
        if (block == ModBlocks.yuleDecorFestive && meta >= 10 && meta <= 13) {
            return true;
        }
        if (block == ModBlocks.yuleDecorExtra && meta == 4) {
            return true;
        }
        return block == ModBlocks.yuleFurniture && BlockYuleFurniture.isTableMeta(meta);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (isSilentInteraction(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z))) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
            YuleAccess.sendDenied(player);
            return true;
        }
        TileEntityYuleDecor tile = getTile(world, x, y, z);
        if (tile == null) {
            return false;
        }
        int meta = clampMeta(world.getBlockMetadata(x, y, z));
        int mx = x;
        int my = y;
        int mz = z;
        if (tile.isMultiStructure()) {
            if (tile.isMultiPart()) {
                mx = tile.getMultiMasterX();
                my = tile.getMultiMasterY();
                mz = tile.getMultiMasterZ();
            }
            TileEntityYuleDecor masterTile = getTile(world, mx, my, mz);
            if (masterTile != null) {
                tile = masterTile;
            }
        }
        Block actual = world.getBlock(mx, my, mz);
        if (actual == ModBlocks.yuleDecorFestive && meta == 15) {
            YuleSounds.playAt(world, mx + 0.5D, my + 0.5D, mz + 0.5D, YuleSounds.GUI_OPEN, 0.75F, 1.0F);
            player.openGui(
                ThaumicYule.instance,
                com.marrybye.thaumicyule.common.handler.YuleGuiHandler.GUI_MUSIC_BOX,
                world,
                mx,
                my,
                mz);
            return true;
        }
        triggerDecorReaction(world, mx, my, mz, actual, meta, tile);
        return true;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventParam) {
        if (world.isRemote) {
            TileEntityYuleDecor tile = getTile(world, x, y, z);
            if (tile != null) {
                tile.triggerAnimation(eventId, eventParam);
            }
            ThaumicYule.proxy.onYuleBlockEvent(world, x, y, z, eventId, eventParam);
        }
        // Returning true on the server is required for WorldServer to broadcast the S24 block event packet.
        return true;
    }

    private static void triggerDecorReaction(World world, int x, int y, int z, Block block, int meta,
        TileEntityYuleDecor tile) {
        if (block == ModBlocks.yuleDecor) {
            switch (meta) {
                case 0:
                    sound(world, x, y, z, YuleSounds.LEAF_RUSTLE, 0.55F, 1.25F);
                    return;
                case 1:
                    react(world, x, y, z, block, YuleAnim.SWAY, 1, YuleSounds.CLOTH_RUSTLE, 0.55F, 1.35F);
                    return;
                case 2:
                    sound(world, x, y, z, YuleSounds.CANDLE_WHOOSH, 0.6F, 1.2F);
                    return;
                case 3:
                    sound(world, x, y, z, YuleSounds.CANDY_TAP, 0.65F, 1.3F);
                    return;
                case 4:
                    sound(world, x, y, z, YuleSounds.COOKIE_CRUNCH, 0.8F, 1.0F);
                    return;
                case 5:
                    sound(world, x, y, z, YuleSounds.CANDLE_WHOOSH, 0.6F, 1.1F);
                    return;
                case 6:
                    sound(world, x, y, z, YuleSounds.SLEIGH_BELL, 0.75F, 1.0F);
                    return;
                case 7:
                    sound(world, x, y, z, YuleSounds.FROST_PUFF, 0.75F, 0.95F);
                    return;
                case 8:
                    sound(world, x, y, z, YuleSounds.WRAP_RUSTLE, 0.75F, 1.2F);
                    return;
                case 9:
                    sound(world, x, y, z, YuleSounds.LEAF_RUSTLE, 0.5F, 1.4F);
                    return;
                case 10:
                case 11:
                case 12:
                    sound(world, x, y, z, YuleSounds.CANDY_TAP, 0.6F, 1.15F + (meta - 10) * 0.12F);
                    return;
                case 13:
                    sound(world, x, y, z, YuleSounds.KETTLE_WHISTLE, 0.8F, 1.0F);
                    return;
                case 14:
                    sound(world, x, y, z, YuleSounds.METAL_CLINK, 0.65F, 1.0F);
                    return;
                case 15:
                    sound(world, x, y, z, YuleSounds.LEAF_RUSTLE, 0.6F, 1.15F);
                    return;
                default:
                    break;
            }
        } else if (block == ModBlocks.yuleDecorFestive) {
            if (meta >= 0 && meta <= 3) {
                sound(world, x, y, z, YuleSounds.GLASS_CHIME, 0.85F, 0.95F + meta * 0.05F);
                return;
            }
            if (meta >= 4 && meta <= 7) {
                react(
                    world,
                    x,
                    y,
                    z,
                    block,
                    YuleAnim.BELL,
                    meta,
                    YuleSounds.BELL_RING,
                    0.9F,
                    1.0F + (meta - 4) * 0.08F);
                return;
            }
            if (meta == 8) {
                react(world, x, y, z, block, YuleAnim.CHOMP, 0, YuleSounds.NUTCRACKER_CLACK, 0.9F, 1.0F);
                return;
            }
            if (meta == 9) {
                react(world, x, y, z, block, YuleAnim.DANCE, 1, YuleSounds.SLEIGH_BELL, 0.75F, 1.25F);
                return;
            }
            if (meta >= 10 && meta <= 13) {
                return;
            }
            if (meta == 14) {
                sound(world, x, y, z, YuleSounds.WRAP_RUSTLE, 0.85F, 1.0F);
                return;
            }
            if (meta == 15) {
                return;
            }
        } else if (block == ModBlocks.yuleDecorCozy) {
            if (meta == 0 || meta == 1) {
                sound(world, x, y, z, YuleSounds.FIRE_STOKE, 0.8F, 1.0F);
                return;
            }
            if (meta >= 2 && meta <= 6) {
                react(
                    world,
                    x,
                    y,
                    z,
                    block,
                    YuleAnim.SWAY,
                    meta,
                    YuleSounds.CLOTH_RUSTLE,
                    0.55F,
                    1.2F + (meta - 2) * 0.04F);
                return;
            }
            if (meta >= 7 && meta <= 9) {
                sound(world, x, y, z, YuleSounds.WRAP_RUSTLE, 0.65F, 1.15F);
                return;
            }
            if (meta == 10) {
                sound(world, x, y, z, YuleSounds.WOOD_CREAK, 0.7F, 0.7F);
                return;
            }
            if (meta == 11) {
                react(world, x, y, z, block, YuleAnim.SHAKE, 0, YuleSounds.SNOW_GLOBE_SHAKE, 0.85F, 1.0F);
                return;
            }
            if (meta == 12) {
                sound(world, x, y, z, YuleSounds.CANDLE_WHOOSH, 0.6F, 1.05F);
                return;
            }
        } else if (block == ModBlocks.yuleDecorExtra) {
            if (meta == 0) {
                sound(world, x, y, z, YuleSounds.LEAF_RUSTLE, 0.55F, 1.25F);
                return;
            }
            if (meta == 1 || meta == 2) {
                sound(world, x, y, z, YuleSounds.CLOTH_RUSTLE, 0.55F, 1.25F);
                return;
            }
            if (meta == 4) {
                return;
            }
        } else if (block == ModBlocks.yuleFurniture) {
            return;
        }
        sound(world, x, y, z, YuleSounds.SPARKLE, 0.55F, 1.2F);
    }

    private static void react(World world, int x, int y, int z, Block block, int anim, int param, String sound,
        float volume, float pitch) {
        world.addBlockEvent(x, y, z, block, anim, param);
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, sound, volume, pitch);
    }

    private static void sound(World world, int x, int y, int z, String sound, float volume, float pitch) {
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, sound, volume, pitch);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world != null && !world.isRemote && !cleaningMulti) {
            TileEntityYuleDecor tile = getTile(world, x, y, z);
            if (tile != null && getMultiSize(meta) != null) {
                int mx = tile.isMultiPart() ? tile.getMultiMasterX() : x;
                int my = tile.isMultiPart() ? tile.getMultiMasterY() : y;
                int mz = tile.isMultiPart() ? tile.getMultiMasterZ() : z;
                TileEntityYuleDecor masterTile = getTile(world, mx, my, mz);
                int rotation = masterTile != null ? masterTile.getRotation() : tile.getRotation();
                int[][] cells = getMultiCells(meta, rotation);
                cleaningMulti = true;
                try {
                    for (int[] cell : cells) {
                        int px = mx + cell[0];
                        int py = my + cell[1];
                        int pz = mz + cell[2];
                        if (px == x && py == y && pz == z) {
                            continue;
                        }
                        if (world.getBlock(px, py, pz) == this) {
                            world.setBlockToAir(px, py, pz);
                        }
                    }
                } finally {
                    cleaningMulti = false;
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        if (getMultiSize(meta) != null) {
            dropBlockAsItem(world, x, y, z, meta, 0);
            return;
        }
        super.harvestBlock(world, player, x, y, z, meta);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleDecor();
    }
}
