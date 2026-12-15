package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/** ItemBlock for the metadata-based decoration blocks. */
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
}
