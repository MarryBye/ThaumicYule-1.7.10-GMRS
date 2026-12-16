package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/** Metadata ItemBlock for the wooden storage crates, recording their facing on placement. */
public class ItemYuleCrate extends ItemBlock {

    public ItemYuleCrate(Block block) {
        super(block);
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return BlockYuleCrate.clampMeta(damage);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + "." + BlockYuleCrate.clampMeta(stack.getItemDamage());
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        boolean placed = super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata);
        if (!placed) {
            return false;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleCrate) {
            int rotation = BlockYuleDecor.rotationForPlacement(0, player == null ? 0.0F : player.rotationYaw);
            // Snap beside an existing matching crate so two side-by-side crates always merge into one large crate.
            int[][] neighbours = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
            for (int[] offset : neighbours) {
                int nx = x + offset[0];
                int nz = z + offset[1];
                if (world.getBlock(nx, y, nz) != ModBlocks.yuleCrate || world.getBlockMetadata(nx, y, nz) != metadata) {
                    continue;
                }
                TileEntity neighbour = world.getTileEntity(nx, y, nz);
                if (!(neighbour instanceof TileEntityYuleCrate)) {
                    continue;
                }
                int neighbourRotation = ((TileEntityYuleCrate) neighbour).getRotation();
                int[] right = BlockYuleCrate.getLocalRight(neighbourRotation);
                int dx = x - nx;
                int dz = z - nz;
                if ((dx == right[0] && dz == right[1]) || (dx == -right[0] && dz == -right[1])) {
                    rotation = neighbourRotation;
                    break;
                }
            }
            TileEntityYuleCrate crate = (TileEntityYuleCrate) tile;
            crate.setPlacement(0, rotation);
            if (!world.isRemote) {
                crate.markDirty();
                world.markBlockForUpdate(x, y, z);
                world.markBlockRangeForRenderUpdate(x - 2, y, z - 2, x + 2, y, z + 2);
            } else {
                world.markBlockRangeForRenderUpdate(x - 2, y, z - 2, x + 2, y, z + 2);
            }
        }
        return true;
    }
}
