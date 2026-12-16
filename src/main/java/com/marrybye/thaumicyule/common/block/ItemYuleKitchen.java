package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** ItemBlock for full-block standing kitchen furniture; always placed with floor orientation. */
public class ItemYuleKitchen extends ItemYuleDecor {

    public ItemYuleKitchen(Block block) {
        super(block);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        if (side == 0) {
            return false;
        }
        // Treat side placements as floor placement so standing cabinets always rotate with the player.
        return super.placeBlockAt(stack, player, world, x, y, z, 1, hitX, hitY, hitZ, metadata);
    }
}
