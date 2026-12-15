package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/** Metadata ItemBlock for the wooden storage crates. */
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
}
