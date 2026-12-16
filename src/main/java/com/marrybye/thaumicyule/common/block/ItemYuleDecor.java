package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/** ItemBlock for the metadata-based decoration blocks, recording mount, rotation and multi-block cells on placement. */
public class ItemYuleDecor extends ItemBlock {

    private final BlockYuleDecor decorBlock;

    public ItemYuleDecor(Block block) {
        super(block);
        this.decorBlock = (BlockYuleDecor) block;
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = Math.max(0, Math.min(decorBlock.getVariantCount() - 1, stack.getItemDamage()));
        return super.getUnlocalizedName(stack) + "." + meta;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        int[] multiSize = decorBlock.getMultiSize(metadata);
        int mountFace = BlockYuleDecor.mountFaceForPlacement(side);
        if (multiSize != null) {
            mountFace = 0;
        }
        int rotation = BlockYuleDecor.rotationForPlacement(mountFace, player == null ? 0.0F : player.rotationYaw);
        int[][] cells = null;
        if (multiSize != null) {
            if (side != 1) {
                return false;
            }
            cells = decorBlock.getMultiCells(metadata, rotation);
            for (int[] cell : cells) {
                int nx = x + cell[0];
                int ny = y + cell[1];
                int nz = z + cell[2];
                if (ny < 1 || ny > 254) {
                    return false;
                }
                Block existing = world.getBlock(nx, ny, nz);
                if (!existing.isReplaceable(world, nx, ny, nz)) {
                    return false;
                }
            }
        }
        boolean placed = super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata);
        if (!placed) {
            return false;
        }
        if (decorBlock instanceof BlockYuleFurniture && BlockYuleFurniture.isTableMeta(metadata)) {
            rotation = 0;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleDecor) {
            TileEntityYuleDecor decorTile = (TileEntityYuleDecor) tile;
            decorTile.setPlacement(mountFace, rotation);
            if (multiSize != null) {
                decorTile.setMultiData(x, y, z, 0, 0, 0, false);
            }
            markTilePlaced(world, decorTile, x, y, z);
        }
        if (cells != null) {
            for (int i = 1; i < cells.length; i++) {
                int[] cell = cells[i];
                int nx = x + cell[0];
                int ny = y + cell[1];
                int nz = z + cell[2];
                world.setBlock(nx, ny, nz, decorBlock, metadata, 3);
                TileEntity partTile = world.getTileEntity(nx, ny, nz);
                if (!(partTile instanceof TileEntityYuleDecor)) {
                    partTile = decorBlock.createNewTileEntity(world, metadata);
                    if (partTile != null) {
                        world.setTileEntity(nx, ny, nz, partTile);
                    }
                }
                if (partTile instanceof TileEntityYuleDecor) {
                    TileEntityYuleDecor partDecor = (TileEntityYuleDecor) partTile;
                    partDecor.setPlacement(0, rotation);
                    partDecor.setMultiData(x, y, z, cell[3], cell[4], cell[5], true);
                    markTilePlaced(world, partDecor, nx, ny, nz);
                }
            }
            if (!world.isRemote) {
                world.markBlockRangeForRenderUpdate(x - 1, y - 1, z - 1, x + 3, y + 3, z + 3);
            } else {
                world.markBlockRangeForRenderUpdate(x - 2, y - 1, z - 2, x + 2, y + 2, z + 2);
            }
        }
        return true;
    }

    private static void markTilePlaced(World world, TileEntityYuleDecor tile, int x, int y, int z) {
        if (!world.isRemote) {
            tile.markDirty();
            world.markBlockForUpdate(x, y, z);
        } else {
            world.markBlockRangeForRenderUpdate(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);
        }
    }
}
