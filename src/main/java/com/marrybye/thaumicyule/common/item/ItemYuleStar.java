package com.marrybye.thaumicyule.common.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;

/** Frozen Star, the holiday currency and crafting catalyst. Tinted icy blue at runtime. */
public class ItemYuleStar extends Item {

    public ItemYuleStar() {
        setUnlocalizedName("frozen_star");
        setTextureName("thaumicyule:items/frozen_star");
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        return 0xBFE9FF;
    }
}
