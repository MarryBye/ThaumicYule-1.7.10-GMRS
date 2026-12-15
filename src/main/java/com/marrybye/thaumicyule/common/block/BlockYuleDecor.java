package com.marrybye.thaumicyule.common.block;

import java.util.List;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/**
 * Holiday decorations. The base block keeps metadata 0..8 stable and adds mistletoe, gumdrops, a tea kettle, a lantern
 * and a mini spruce at 9..15; {@link BlockYuleDecorFestive} holds the second 16-variant decoration block. Every variant
 * has a model-fitted selection and collision box built from its baked model bounds.
 */
public class BlockYuleDecor extends BlockContainer {

    public static final String[] NAMES = { "wreath", "stocking", "candle", "candy_cane", "gingerbread_house",
        "fir_candle", "sled", "snowman", "present", "mistletoe", "red_gumdrop", "green_gumdrop", "blue_gumdrop",
        "tea_kettle", "lantern", "mini_spruce" };

    public static final String[] MODELS = { "yule_wreath", "yule_stocking", "yule_candle", "yule_candy_cane",
        "yule_gingerbread_house", "yule_fir_candle", "yule_sled", "yule_snowman", "yule_present", "yule_mistletoe",
        "yule_gumdrop_red", "yule_gumdrop_green", "yule_gumdrop_blue", "yule_tea_kettle", "yule_lantern",
        "yule_mini_spruce" };

    /** Model bounds in block units (minX, minY, minZ, maxX, maxY, maxZ), generated from the baked model bounds. */
    public static final float[][] BOUNDS = { { 0.0F, 0.0F, 0.3672F, 1.0F, 1.0F, 0.6328F }, // wreath
        { 0.1874F, 0.0F, 0.4688F, 0.8266F, 0.8501F, 0.5313F }, // stocking
        { 0.4063F, 0.0F, 0.4063F, 0.5938F, 0.8438F, 0.5938F }, // candle
        { 0.4562F, 0.0F, 0.2887F, 0.5437F, 0.8237F, 0.7112F }, // candy_cane
        { 0.0625F, 0.0F, 0.125F, 0.9375F, 0.6563F, 0.875F }, // gingerbread_house
        { 0.3272F, 0.0F, 0.0082F, 0.7037F, 0.3936F, 0.95F }, // fir_candle
        { 0.3212F, 0.0008F, 0.0125F, 0.6787F, 0.3296F, 0.9619F }, // sled
        { 0.1962F, 0.0011F, 0.2874F, 0.8042F, 0.9867F, 0.7126F }, // snowman
        { 0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F }, // present
        { 0.1094F, 0.0002F, 0.1406F, 0.8594F, 1.0F, 0.8906F }, // mistletoe
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.5F, 0.8125F }, // red_gumdrop
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.5F, 0.8125F }, // green_gumdrop
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.5F, 0.8125F }, // blue_gumdrop
        { 0.25F, 0.0F, 0.1791F, 0.75F, 0.4688F, 0.8208F }, // tea_kettle
        { 0.3125F, 0.0F, 0.3125F, 0.6875F, 0.625F, 0.6875F }, // lantern
        { 0.1911F, 0.0F, 0.3011F, 0.8087F, 0.8438F, 0.6989F }, // mini_spruce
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

    private int clampMeta(int meta) {
        return Math.max(0, Math.min(names.length - 1, meta));
    }

    private AxisAlignedBB getBoundsForMeta(World world, int x, int y, int z) {
        int meta = clampMeta(world.getBlockMetadata(x, y, z));
        float[] b = bounds[meta];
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
        float[] b = bounds[clampMeta(world.getBlockMetadata(x, y, z))];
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

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleDecor();
    }
}
