package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;

/**
 * Holiday table block. Four blocks placed in a 2x2 square form one multiblock table; right-clicking the completed
 * structure with a required dish delivers as many portions as the held stack can cover.
 */
public class BlockYuleTable extends BlockContainer {

    private IIcon icon;

    public BlockYuleTable() {
        super(Material.wood);
        setBlockName("yule_table");
        setHardness(2.0F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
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
        icon = register.registerIcon("thaumicyule:yule_table");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleTable();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        if (!world.isRemote) {
            markTableArea(world, x, y, z);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTable) {
                ((TileEntityYuleTable) tile).clearIfStructureBroken();
            }
            markTableArea(world, x, y, z);
        }
    }

    private static void markTableArea(World world, int x, int y, int z) {
        world.markBlockRangeForRenderUpdate(x - 2, y - 1, z - 2, x + 2, y + 1, z + 2);
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventParam) {
        if (world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTable) {
                ((TileEntityYuleTable) tile).triggerAnimation(eventId, eventParam);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityYuleTable)) {
            return false;
        }
        TileEntityYuleTable table = (TileEntityYuleTable) tile;
        // The holiday table only responds to right-clicks once all four blocks form the 2x2 structure.
        if (!table.isStructureComplete()) {
            return false;
        }
        if (!world.isRemote) {
            if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && YuleDishes.indexOf(held) >= 0 && table.deliverHeld(player, held)) {
                return true;
            }
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_TABLE, world, x, y, z);
        }
        return true;
    }
}
