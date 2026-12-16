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

/** Holiday Almanac, a craftable non-stacking book item (registry id remains frozen_star). */
public class ItemYuleStar extends Item {

    public ItemYuleStar() {
        setUnlocalizedName("frozen_star");
        setTextureName("thaumicyule:frozen_star");
        setMaxStackSize(1);
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            com.marrybye.thaumicyule.common.game.YuleSounds.playAt(
                world,
                player.posX,
                player.posY,
                player.posZ,
                com.marrybye.thaumicyule.common.game.YuleSounds.GUI_OPEN,
                0.75F,
                1.0F);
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
