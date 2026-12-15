package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;

/** The classic lump of coal for the naughty list. */
public class ItemNaughtyCoal extends Item {

    public ItemNaughtyCoal() {
        setUnlocalizedName("naughty_coal");
        setTextureName("thaumicyule:items/naughty_coal");
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("\u00A77" + StatCollector.translateToLocal("tooltip.thaumicyule.naughty_coal"));
    }
}
