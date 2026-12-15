package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

public class BlockYuleTree extends BlockContainer {

    private IIcon icon;

    public BlockYuleTree() {
        super(Material.wood);
        setBlockName("yule_tree");
        setHardness(2.0F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 1.0F, 0.75F);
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
        icon = register.registerIcon("thaumicyule:yule_tree");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            TileEntityYuleTree tree = (TileEntityYuleTree) tile;
            int light = 0;
            if (tree.getStage() >= 3) {
                light = 8;
            }
            if (tree.getStage() >= 4) {
                light = Math.max(light, 11);
            }
            if (tree.hasGlowingGarland()) {
                light = Math.max(light, 13);
            }
            return light;
        }
        return 0;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleTree();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTree) {
                TileEntityYuleTree tree = (TileEntityYuleTree) tile;
                ItemStack held = player.getCurrentEquippedItem();
                if (held != null && held.getItem() == ModItems.frozenStar) {
                    if (tree.applyStarSpark()) {
                        if (!player.capabilities.isCreativeMode) {
                            held.stackSize--;
                            if (held.stackSize <= 0) {
                                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                            }
                        }
                        player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.tree.spark"));
                    } else {
                        player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.tree.awakened"));
                    }
                    return true;
                }
                tree.refreshFestivalNow();
                tree.sync();
            }
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_TREE, world, x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            TileEntityYuleTree tree = (TileEntityYuleTree) tile;
            for (int i = 0; i < tree.getSizeInventory(); i++) {
                ItemStack stack = tree.getStackInSlot(i);
                if (stack != null) {
                    world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack.copy()));
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
