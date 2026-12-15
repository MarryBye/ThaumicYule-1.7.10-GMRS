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
 * Holiday decorations. One block id with nine metadata variants; all of them count towards a mailbox's gift rarity.
 */
public class BlockYuleDecor extends BlockContainer {

    public static final String[] NAMES = { "wreath", "stocking", "candle", "candy_cane", "gingerbread_house",
        "fir_candle", "sled", "snowman", "present" };
    public static final String[] MODELS = { "yule_wreath", "yule_stocking", "yule_candle", "yule_candy_cane",
        "yule_gingerbread_house", "yule_fir_candle", "yule_sled", "yule_snowman", "yule_present" };
    public static final int COUNT = NAMES.length;

    private final IIcon[] icons = new IIcon[COUNT];

    public BlockYuleDecor() {
        super(Material.wood);
        setBlockName("yule_decor");
        setHardness(0.8F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.15F, 0.0F, 0.15F, 0.85F, 0.85F, 0.85F);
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
        for (int i = 0; i < COUNT; i++) {
            icons[i] = register.registerIcon("thaumicyule:items/decor_" + NAMES[i]);
        }
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        int safe = Math.max(0, Math.min(COUNT - 1, meta));
        return icons[safe];
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 2) {
            return 12;
        }
        if (meta == 5) {
            return 11;
        }
        return 0;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < COUNT; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(this, 1, world.getBlockMetadata(x, y, z));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 0 || meta == 1 || meta == 2) {
            return null;
        }
        return AxisAlignedBB.getBoundingBox(x + 0.2D, y, z + 0.2D, x + 0.8D, y + 0.65D, z + 0.8D);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleDecor();
    }

    public static String getModelName(int meta) {
        int safe = Math.max(0, Math.min(COUNT - 1, meta));
        return MODELS[safe];
    }
}
