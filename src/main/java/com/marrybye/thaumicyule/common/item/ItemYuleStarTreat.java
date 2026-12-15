package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleTreats;

/** Rare Winter Star treat: feeds every tree treat bar at once. */
public class ItemYuleStarTreat extends Item {

    public ItemYuleStarTreat() {
        setUnlocalizedName("yule_star_treat");
        setTextureName("thaumicyule:treat_star");
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(
            "\u00A7e"
                + StatCollector.translateToLocalFormatted("tooltip.thaumicyule.treat.star", YuleTreats.STAR_VALUE));
    }
}
