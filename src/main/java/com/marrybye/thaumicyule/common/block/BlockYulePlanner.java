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
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlannerPart;

/**
 * Holiday Planning Table: a wall-mounted 3-wide x 2-high wooden investigation board with pinned papers and red strings.
 * The master block is the bottom-centre cell and owns the region / planner tile; the other five cells are part blocks
 * linked to the master. Right-clicking any cell opens the region screen.
 */
public class BlockYulePlanner extends BlockContainer {

    /** Direction from this block toward the wall it hangs on. */
    public static final int WALL_NORTH = 0;
    public static final int WALL_SOUTH = 1;
    public static final int WALL_WEST = 2;
    public static final int WALL_EAST = 3;
    /** Metadata high bit: this cell is one of the five invisible board parts around the master cell. */
    public static final int PART_BIT = 4;
    public static final float BOARD_THICKNESS = 0.1875F;

    private static final int[] DX = { 0, 0, -1, 1 };
    private static final int[] DZ = { -1, 1, 0, 0 };
    /** ForgeDirection value pointing from the wall block back toward this block. */
    private static final int[] WALL_TO_BLOCK_SIDE = { 3, 2, 5, 4 };
    private static boolean cleaningBoard;
    private static boolean placingBoard;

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

    public static boolean isPartMeta(int meta) {
        return (meta & PART_BIT) != 0;
    }

    public static int getWallOffsetX(int meta) {
        return DX[getWallDir(meta)];
    }

    public static int getWallOffsetZ(int meta) {
        return DZ[getWallDir(meta)];
    }

    static void setPlacingBoard(boolean placing) {
        placingBoard = placing;
    }

    /** Board wall direction for the clicked placement face (or the nearest supporting wall as fallback). */
    public static int wallDirForPlacement(World world, int x, int y, int z, int side) {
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
                return dir >= 0 ? dir : -1;
        }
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

    /**
     * All six cells of the 3x2 board relative to its master cell (bottom-centre, listed first):
     * {dx, dy, dz}. The board is 3 wide horizontally along the wall and 2 tall.
     */
    public static int[][] getBoardCells(int wallDir) {
        boolean alongX = wallDir == WALL_NORTH || wallDir == WALL_SOUTH;
        int[][] cells = new int[6][];
        int index = 0;
        cells[index++] = new int[] { 0, 0, 0 };
        for (int dy = 0; dy <= 1; dy++) {
            for (int off = -1; off <= 1; off++) {
                if (off == 0 && dy == 0) {
                    continue;
                }
                cells[index++] = alongX ? new int[] { off, dy, 0 } : new int[] { 0, dy, off };
            }
        }
        return cells;
    }

    /** All six board cells must be against a solid wall block behind them. */
    public static boolean canBoardStay(World world, int masterX, int masterY, int masterZ, int wallDir) {
        if (world == null || wallDir < 0 || wallDir > 3) {
            return false;
        }
        int[][] cells = getBoardCells(wallDir);
        for (int[] cell : cells) {
            int wx = masterX + cell[0] + DX[wallDir];
            int wy = masterY + cell[1];
            int wz = masterZ + cell[2] + DZ[wallDir];
            if (!isWallSolid(world, wx, wy, wz, WALL_TO_BLOCK_SIDE[wallDir])) {
                return false;
            }
        }
        return true;
    }

    public static boolean canPlaceBoard(World world, int masterX, int masterY, int masterZ, int wallDir) {
        if (world == null || wallDir < 0 || masterY < 0 || masterY + 1 >= world.getHeight()) {
            return false;
        }
        if (!canBoardStay(world, masterX, masterY, masterZ, wallDir)) {
            return false;
        }
        int[][] cells = getBoardCells(wallDir);
        for (int[] cell : cells) {
            int nx = masterX + cell[0];
            int ny = masterY + cell[1];
            int nz = masterZ + cell[2];
            Block existing = world.getBlock(nx, ny, nz);
            if (existing == null || !existing.isReplaceable(world, nx, ny, nz)) {
                return false;
            }
        }
        return true;
    }

    public static int[] getMasterCoords(IBlockAccess world, int x, int y, int z) {
        if (world == null) {
            return null;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYulePlanner) {
            return new int[] { x, y, z };
        }
        if (tile instanceof TileEntityYulePlannerPart && ((TileEntityYulePlannerPart) tile).hasMaster()) {
            TileEntityYulePlannerPart part = (TileEntityYulePlannerPart) tile;
            return new int[] { part.getMasterX(), part.getMasterY(), part.getMasterZ() };
        }
        return null;
    }

    public static TileEntityYulePlanner getMasterPlanner(World world, int x, int y, int z) {
        int[] master = getMasterCoords(world, x, y, z);
        if (master == null) {
            return null;
        }
        TileEntity tile = world.getTileEntity(master[0], master[1], master[2]);
        return tile instanceof TileEntityYulePlanner ? (TileEntityYulePlanner) tile : null;
    }

    public static AxisAlignedBB getBoardBounds(int masterX, int masterY, int masterZ, int wallDir) {
        float t = BOARD_THICKNESS;
        switch (wallDir) {
            case WALL_SOUTH:
                return AxisAlignedBB
                    .getBoundingBox(masterX - 1, masterY, masterZ + 1.0D - t, masterX + 2, masterY + 2, masterZ + 1.0D);
            case WALL_WEST:
                return AxisAlignedBB
                    .getBoundingBox(masterX, masterY, masterZ - 1, masterX + t, masterY + 2, masterZ + 2);
            case WALL_EAST:
                return AxisAlignedBB
                    .getBoundingBox(masterX + 1.0D - t, masterY, masterZ - 1, masterX + 1.0D, masterY + 2, masterZ + 2);
            case WALL_NORTH:
            default:
                return AxisAlignedBB
                    .getBoundingBox(masterX - 1, masterY, masterZ, masterX + 2, masterY + 2, masterZ + t);
        }
    }

    private static boolean hasAnyPartCell(World world, int masterX, int masterY, int masterZ, int wallDir) {
        int[][] cells = getBoardCells(wallDir);
        for (int i = 1; i < cells.length; i++) {
            int[] cell = cells[i];
            if (world.getBlock(masterX + cell[0], masterY + cell[1], masterZ + cell[2]) == ModBlocks.yulePlanner) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBoardIntact(World world, int x, int y, int z) {
        int[] master = getMasterCoords(world, x, y, z);
        if (master == null) {
            return true;
        }
        int mx = master[0], my = master[1], mz = master[2];
        int wallDir = getWallDir(world.getBlockMetadata(mx, my, mz));
        if (!canBoardStay(world, mx, my, mz, wallDir)) {
            // Legacy single-block planner from before the 3x2 board: only its own wall support is required.
            if (!hasAnyPartCell(world, mx, my, mz, wallDir)) {
                return isWallSolid(world, mx + DX[wallDir], my, mz + DZ[wallDir], WALL_TO_BLOCK_SIDE[wallDir]);
            }
            return false;
        }
        int[][] cells = getBoardCells(wallDir);
        for (int[] cell : cells) {
            int nx = mx + cell[0];
            int ny = my + cell[1];
            int nz = mz + cell[2];
            if (world.getBlock(nx, ny, nz) != ModBlocks.yulePlanner) {
                return hasAnyPartCell(world, mx, my, mz, wallDir) ? false
                    : world.getBlock(mx, my, mz) == ModBlocks.yulePlanner;
            }
            if (getWallDir(world.getBlockMetadata(nx, ny, nz)) != wallDir) {
                return false;
            }
        }
        return true;
    }

    private static void removeBoard(World world, int masterX, int masterY, int masterZ, int wallDir) {
        int[][] cells = getBoardCells(wallDir);
        cleaningBoard = true;
        try {
            for (int[] cell : cells) {
                int nx = masterX + cell[0];
                int ny = masterY + cell[1];
                int nz = masterZ + cell[2];
                if (world.getBlock(nx, ny, nz) == ModBlocks.yulePlanner) {
                    world.setBlockToAir(nx, ny, nz);
                }
            }
        } finally {
            cleaningBoard = false;
        }
    }

    private static float[] getCellBounds(int meta) {
        float t = BOARD_THICKNESS;
        switch (getWallDir(meta)) {
            case WALL_SOUTH:
                return new float[] { 0.0F, 0.0F, 1.0F - t, 1.0F, 1.0F, 1.0F };
            case WALL_WEST:
                return new float[] { 0.0F, 0.0F, 0.0F, t, 1.0F, 1.0F };
            case WALL_EAST:
                return new float[] { 1.0F - t, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F };
            case WALL_NORTH:
            default:
                return new float[] { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, t };
        }
    }

    private AxisAlignedBB getBoundsForMeta(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        int[] master = getMasterCoords(world, x, y, z);
        if (master != null) {
            int masterMeta = world.getBlockMetadata(master[0], master[1], master[2]);
            return getBoardBounds(master[0], master[1], master[2], getWallDir(masterMeta));
        }
        float[] b = getCellBounds(meta);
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
        return super.canPlaceBlockAt(world, x, y, z) && findWallDir(world, x, y, z) >= 0;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        int dir = wallDirForPlacement(world, x, y, z, side);
        if (dir < 0) {
            dir = findWallDir(world, x, y, z);
        }
        return (dir >= 0 ? dir : WALL_NORTH) & 3;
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
        if (!isPartMeta(meta)) {
            if (canBoardStay(world, x, y, z, dir)) {
                return true;
            }
            return !hasAnyPartCell(world, x, y, z, dir)
                && isWallSolid(world, x + DX[dir], y, z + DZ[dir], WALL_TO_BLOCK_SIDE[dir]);
        }
        int[] master = getMasterCoords(world, x, y, z);
        if (master != null) {
            return canBoardStay(world, master[0], master[1], master[2], dir);
        }
        return isWallSolid(world, x + DX[dir], y, z + DZ[dir], WALL_TO_BLOCK_SIDE[dir]);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote || placingBoard || cleaningBoard) {
            return;
        }
        if (isBoardIntact(world, x, y, z)) {
            return;
        }
        int[] master = getMasterCoords(world, x, y, z);
        int mx = master != null ? master[0] : x;
        int my = master != null ? master[1] : y;
        int mz = master != null ? master[2] : z;
        int wallDir = getWallDir(world.getBlockMetadata(mx, my, mz));
        dropBlockAsItem(world, mx, my, mz, 0, 0);
        removeBoard(world, mx, my, mz, wallDir);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float[] b = getCellBounds(world.getBlockMetadata(x, y, z));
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
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(ModBlocks.yulePlanner, 1, 0);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        if (!world.isRemote && !cleaningBoard) {
            dropBlockAsItem(world, x, y, z, 0, 0);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote && !cleaningBoard && !placingBoard) {
            int[] master = getMasterCoords(world, x, y, z);
            int mx = master != null ? master[0] : x;
            int my = master != null ? master[1] : y;
            int mz = master != null ? master[2] : z;
            int wallDir = getWallDir(meta);
            int[][] cells = getBoardCells(wallDir);
            cleaningBoard = true;
            try {
                for (int[] cell : cells) {
                    int nx = mx + cell[0];
                    int ny = my + cell[1];
                    int nz = mz + cell[2];
                    if (nx == x && ny == y && nz == z) {
                        continue;
                    }
                    if (world.getBlock(nx, ny, nz) == this) {
                        world.setBlockToAir(nx, ny, nz);
                    }
                }
            } finally {
                cleaningBoard = false;
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return isPartMeta(meta) ? new TileEntityYulePlannerPart() : new TileEntityYulePlanner();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            int[] master = getMasterCoords(world, x, y, z);
            int mx = master != null ? master[0] : x;
            int my = master != null ? master[1] : y;
            int mz = master != null ? master[2] : z;
            TileEntity tile = world.getTileEntity(mx, my, mz);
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
            world.addBlockEvent(mx, my, mz, this, com.marrybye.thaumicyule.common.game.YuleAnim.BOUNCE, 0);
            com.marrybye.thaumicyule.common.game.YuleSounds.playAt(
                world,
                mx + 0.5D,
                my + 1.0D,
                mz + 0.5D,
                com.marrybye.thaumicyule.common.game.YuleSounds.GUI_OPEN,
                0.75F,
                1.0F);
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_PLANNER, world, mx, my, mz);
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
        }
        return true;
    }
}
