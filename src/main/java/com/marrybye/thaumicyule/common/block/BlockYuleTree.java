package com.marrybye.thaumicyule.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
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
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Keep in sync with RenderYuleTree.TIERS: y0, y1, bottom radius, top radius in model pixels. */
    private static final float[][] COLLISION_TIERS = { { 2.5F, 10.5F, 8.8F, 5.2F }, { 8.0F, 16.0F, 7.4F, 4.1F },
        { 13.5F, 21.5F, 6.0F, 3.1F }, { 19.0F, 26.5F, 4.7F, 2.2F }, { 24.0F, 32.0F, 3.3F, 0.12F } };

    private static int getTreeStage(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            return Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, ((TileEntityYuleTree) tile).getStage()));
        }
        return 0;
    }

    private static float getTreeHeight(int stage) {
        return TileEntityYuleTree.TREE_HEIGHTS[Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, stage))];
    }

    private static float getSelectionRadius(int stage) {
        // Bottom-tier model radius 8.8 px at scale = height / 2 and 16 px per block.
        return 8.8F * getTreeHeight(stage) / 32.0F;
    }

    private static AxisAlignedBB getTreeSelectionBounds(World world, int x, int y, int z, int stage) {
        float radius = getSelectionRadius(stage);
        float height = getTreeHeight(stage);
        return AxisAlignedBB
            .getBoundingBox(x + 0.5D - radius, y, z + 0.5D - radius, x + 0.5D + radius, y + height, z + 0.5D + radius);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int stage = getTreeStage(world, x, y, z);
        float radius = getSelectionRadius(stage);
        float height = getTreeHeight(stage);
        setBlockBounds(0.5F - radius, 0.0F, 0.5F - radius, 0.5F + radius, height, 0.5F + radius);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        return getTreeSelectionBounds(world, x, y, z, getTreeStage(world, x, y, z));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        int stage = getTreeStage(world, x, y, z);
        float height = getTreeHeight(stage);
        float half = Math.max(0.25F, 1.15F * height / 32.0F);
        float baseTop = Math.min(height, Math.max(0.8F, 5.0F * height / 32.0F));
        return AxisAlignedBB
            .getBoundingBox(x + 0.5D - half, y, z + 0.5D - half, x + 0.5D + half, y + baseTop, z + 0.5D + half);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity collider) {
        int stage = getTreeStage(world, x, y, z);
        float height = getTreeHeight(stage);
        float pixel = height / 32.0F;
        float half = Math.max(0.25F, 1.15F * height / 32.0F);
        float baseTop = Math.min(height, Math.max(0.8F, 5.0F * height / 32.0F));
        AxisAlignedBB trunk = AxisAlignedBB
            .getBoundingBox(x + 0.5D - half, y, z + 0.5D - half, x + 0.5D + half, y + baseTop, z + 0.5D + half);
        if (mask.intersectsWith(trunk)) {
            list.add(trunk);
        }
        for (float[] tier : COLLISION_TIERS) {
            float radius = tier[2] * pixel;
            double minY = y + tier[0] * pixel;
            double maxY = y + tier[1] * pixel;
            if (minY >= y + height) {
                break;
            }
            if (maxY > y + height) {
                maxY = y + height;
            }
            AxisAlignedBB box = AxisAlignedBB
                .getBoundingBox(x + 0.5D - radius, minY, z + 0.5D - radius, x + 0.5D + radius, maxY, z + 0.5D + radius);
            if (mask.intersectsWith(box)) {
                list.add(box);
            }
        }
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
