package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;

/** Frozen Star, the holiday currency, almanac key and crafting catalyst. Tinted icy blue at runtime. */
public class ItemYuleStar extends Item {

    public ItemYuleStar() {
        setUnlocalizedName("frozen_star");
        setTextureName("thaumicyule:frozen_star");
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        return 0xBFE9FF;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_ALMANAC, world, 0, 0, 0);
        }
        return stack;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("\u00A77" + StatCollector.translateToLocal("tooltip.thaumicyule.frozen_star"));
    }
}
