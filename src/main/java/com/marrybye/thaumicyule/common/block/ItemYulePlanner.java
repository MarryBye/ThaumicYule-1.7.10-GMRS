package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlannerPart;

/** ItemBlock for the 3x2 Holiday Planning Table multi-block board. */
public class ItemYulePlanner extends ItemBlock {

    private final BlockYulePlanner plannerBlock;

    public ItemYulePlanner(Block block) {
        super(block);
        this.plannerBlock = (BlockYulePlanner) block;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        BlockYulePlanner planner = plannerBlock;
        int wallDir = BlockYulePlanner.wallDirForPlacement(world, x, y, z, side);
        if (wallDir < 0 || !BlockYulePlanner.canPlaceBoard(world, x, y, z, wallDir)) {
            return false;
        }
        if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
            if (!world.isRemote) {
                YuleAccess.sendDenied(player);
            }
            return false;
        }
        BlockYulePlanner.setPlacingBoard(true);
        try {
            boolean placed = super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, wallDir);
            if (!placed) {
                return false;
            }
            int[][] cells = BlockYulePlanner.getBoardCells(wallDir);
            for (int i = 1; i < cells.length; i++) {
                int[] cell = cells[i];
                int nx = x + cell[0];
                int ny = y + cell[1];
                int nz = z + cell[2];
                world.setBlock(nx, ny, nz, planner, wallDir | BlockYulePlanner.PART_BIT, 3);
                TileEntity partTile = world.getTileEntity(nx, ny, nz);
                if (!(partTile instanceof TileEntityYulePlannerPart)) {
                    partTile = planner.createNewTileEntity(world, wallDir | BlockYulePlanner.PART_BIT);
                    if (partTile != null) {
                        world.setTileEntity(nx, ny, nz, partTile);
                    }
                }
                if (partTile instanceof TileEntityYulePlannerPart) {
                    TileEntityYulePlannerPart part = (TileEntityYulePlannerPart) partTile;
                    part.setMaster(x, y, z);
                    if (!world.isRemote) {
                        part.markDirty();
                        world.markBlockForUpdate(nx, ny, nz);
                    } else {
                        world.markBlockRangeForRenderUpdate(nx - 1, ny - 1, nz - 1, nx + 1, ny + 1, nz + 1);
                    }
                }
            }
            world.markBlockRangeForRenderUpdate(x - 1, y - 1, z - 1, x + 2, y + 2, z + 2);
            return true;
        } finally {
            BlockYulePlanner.setPlacingBoard(false);
        }
    }
}
