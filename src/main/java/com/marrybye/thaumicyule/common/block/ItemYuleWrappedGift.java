package com.marrybye.thaumicyule.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.game.YulePlayerGift;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleWrappedGift;

/** ItemBlock for player-wrapped gifts; keeps the wrapped stack in NBT through placement, pickup and tooltips. */
public class ItemYuleWrappedGift extends ItemBlock {

    public ItemYuleWrappedGift(Block block) {
        super(block);
        setMaxStackSize(1);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        boolean placed = super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata);
        if (!placed) {
            return false;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleWrappedGift) {
            TileEntityYuleWrappedGift gift = (TileEntityYuleWrappedGift) tile;
            gift.setWrappedStack(YulePlayerGift.getWrappedStack(stack));
            if (!world.isRemote) {
                gift.markDirty();
                world.markBlockForUpdate(x, y, z);
            } else {
                world.markBlockRangeForRenderUpdate(x - 1, y - 1, z - 1, x + 1, y + 2, z + 1);
            }
        }
        return true;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        super.addInformation(stack, player, list, advanced);
        list.add(StatCollector.translateToLocal("tooltip.thaumicyule.wrapped_gift.unwrap"));
        ItemStack wrapped = YulePlayerGift.getWrappedStack(stack);
        if (wrapped != null) {
            list.add(
                StatCollector.translateToLocalFormatted(
                    "tooltip.thaumicyule.wrapped_gift.contains",
                    wrapped.getDisplayName(),
                    wrapped.stackSize));
        }
    }
}
