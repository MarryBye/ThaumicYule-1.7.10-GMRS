package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/** Wooden storage crates in oak, spruce and dark oak; they open a 27-slot chest screen. */
public class BlockYuleCrate extends BlockContainer {

    public static final String[] NAMES = { "oak", "spruce", "dark_oak" };
    public static final String[] MODELS = { "yule_crate_oak", "yule_crate_spruce", "yule_crate_dark_oak" };

    private final IIcon[] icons = new IIcon[NAMES.length];

    public BlockYuleCrate() {
        super(Material.wood);
        setBlockName("yule_crate");
        setHardness(2.0F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.0375F, 0.0F, 0.0375F, 0.9625F, 0.7625F, 0.9625F);
    }

    public static int clampMeta(int meta) {
        return Math.max(0, Math.min(NAMES.length - 1, meta));
    }

    public static String getModelName(int meta) {
        return MODELS[clampMeta(meta)];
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
        for (int i = 0; i < NAMES.length; i++) {
            icons[i] = register.registerIcon("thaumicyule:furniture_crate_" + NAMES[i]);
        }
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icons[clampMeta(meta)];
    }

    @Override
    public int damageDropped(int meta) {
        return clampMeta(meta);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubBlocks(Item item, CreativeTabs tab, java.util.List list) {
        for (int i = 0; i < NAMES.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(this, 1, clampMeta(world.getBlockMetadata(x, y, z)));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleCrate();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            world.playSoundEffect(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                "random.chestopen",
                0.8F,
                1.0F + world.rand.nextFloat() * 0.1F);
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_CRATE, world, x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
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
        super.breakBlock(world, x, y, z, block, meta);
    }
}
