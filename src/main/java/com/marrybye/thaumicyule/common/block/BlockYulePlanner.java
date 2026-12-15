package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

/**
 * Holiday Planning Table: a wall-mounted 3D calendar/board. Placing it creates the 5x5 starting mood region; right
 * clicking opens the region screen where holiday effects, passive upgrades and the 3D region display are controlled.
 */
public class BlockYulePlanner extends BlockContainer {

    /** Direction from this block toward the wall it hangs on. */
    public static final int WALL_NORTH = 0;
    public static final int WALL_SOUTH = 1;
    public static final int WALL_WEST = 2;
    public static final int WALL_EAST = 3;

    private static final int[] DX = { 0, 0, -1, 1 };
    private static final int[] DZ = { -1, 1, 0, 0 };
    /** ForgeDirection value pointing from the wall block back toward this block. */
    private static final int[] WALL_TO_BLOCK_SIDE = { 3, 2, 5, 4 };

    private IIcon icon;

    public BlockYulePlanner() {
        super(Material.wood);
        setBlockName("yule_planner");
        setHardness(0.8F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public static int getWallDir(int meta) {
        int safe = meta & 3;
        return safe >= WALL_NORTH && safe <= WALL_EAST ? safe : WALL_NORTH;
    }

    public static int getWallOffsetX(int meta) {
        return DX[getWallDir(meta)];
    }

    public static int getWallOffsetZ(int meta) {
        return DZ[getWallDir(meta)];
    }

    private static int findWallDir(World world, int x, int y, int z) {
        for (int dir = 0; dir < 4; dir++) {
            int wx = x + DX[dir];
            int wz = z + DZ[dir];
            if (isWallSolid(world, wx, y, wz, WALL_TO_BLOCK_SIDE[dir])) {
                return dir;
            }
        }
        return -1;
    }

    private static boolean isWallSolid(World world, int x, int y, int z, int sideTowardBlock) {
        Block block = world.getBlock(x, y, z);
        if (block == null || block.getMaterial() == null
            || !block.getMaterial()
                .isSolid()) {
            return false;
        }
        return block.isSideSolid(world, x, y, z, ForgeDirection.getOrientation(sideTowardBlock));
    }

    private static float[] getMetaBounds(int meta) {
        switch (getWallDir(meta)) {
            case WALL_SOUTH:
                return new float[] { 0.0625F, 0.0625F, 0.875F, 0.9375F, 0.9375F, 1.0F };
            case WALL_WEST:
                return new float[] { 0.0F, 0.0625F, 0.0625F, 0.125F, 0.9375F, 0.9375F };
            case WALL_EAST:
                return new float[] { 0.875F, 0.0625F, 0.0625F, 1.0F, 0.9375F, 0.9375F };
            case WALL_NORTH:
            default:
                return new float[] { 0.0625F, 0.0625F, 0.0F, 0.9375F, 0.9375F, 0.125F };
        }
    }

    private AxisAlignedBB getBoundsForMeta(World world, int x, int y, int z) {
        float[] b = getMetaBounds(world.getBlockMetadata(x, y, z));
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
        icon = register.registerIcon("thaumicyule:yule_planner");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        if (!super.canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        return findWallDir(world, x, y, z) >= 0;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        switch (side) {
            case 2:
                return WALL_SOUTH;
            case 3:
                return WALL_NORTH;
            case 4:
                return WALL_EAST;
            case 5:
                return WALL_WEST;
            default:
                int dir = findWallDir(world, x, y, z);
                return dir >= 0 ? dir : WALL_NORTH;
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYulePlanner) {
            TileEntityYulePlanner planner = (TileEntityYulePlanner) tile;
            if (placer instanceof EntityPlayer) {
                planner.setOwner(placer.getCommandSenderName());
            }
            planner.refreshRegionNow();
            planner.sync();
        }
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return canBlockStay(world, x, y, z, world.getBlockMetadata(x, y, z));
    }

    public boolean canBlockStay(World world, int x, int y, int z, int meta) {
        int dir = getWallDir(meta);
        return isWallSolid(world, x + DX[dir], y, z + DZ[dir], WALL_TO_BLOCK_SIDE[dir]);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote && !canBlockStay(world, x, y, z)) {
            int meta = world.getBlockMetadata(x, y, z);
            dropBlockAsItem(world, x, y, z, meta, 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float[] b = getMetaBounds(world.getBlockMetadata(x, y, z));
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
        return new TileEntityYulePlanner();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYulePlanner) {
                TileEntityYulePlanner planner = (TileEntityYulePlanner) tile;
                planner.ensureOwner(player);
                if (!planner.canPlayerAccess(player)) {
                    YuleAccess.sendDenied(player);
                    return true;
                }
                planner.refreshRegionNow();
                planner.sync();
            }
            world.addBlockEvent(x, y, z, this, com.marrybye.thaumicyule.common.game.YuleAnim.BOUNCE, 0);
            com.marrybye.thaumicyule.common.game.YuleSounds.playAt(
                world,
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                com.marrybye.thaumicyule.common.game.YuleSounds.PLANNER_OPEN,
                0.75F,
                1.0F);
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_PLANNER, world, x, y, z);
        }
        return true;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventParam) {
        if (world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYulePlanner) {
                ((TileEntityYulePlanner) tile).triggerAnimation(eventId, eventParam);
            }
            return true;
        }
        return false;
    }
}
