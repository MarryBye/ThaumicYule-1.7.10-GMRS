package com.marrybye.thaumicyule.common.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModItems {

    public static Item frozenStar;
    public static Item naughtyCoal;
    public static Item magicMandarin;
    public static Item mulledWine;
    public static Item mageOlivier;
    public static Item iceGingerbread;
    public static Item yuleCake;

    private ModItems() {}

    public static void init() {
        frozenStar = new ItemYuleStar();
        GameRegistry.registerItem(frozenStar, "frozen_star");

        naughtyCoal = new ItemNaughtyCoal();
        GameRegistry.registerItem(naughtyCoal, "naughty_coal");

        magicMandarin = new ItemFood(3, 0.4F, false).setUnlocalizedName("magic_mandarin")
            .setTextureName("thaumicyule:items/magic_mandarin")
            .setCreativeTab(ModCreativeTabs.TAB);
        GameRegistry.registerItem(magicMandarin, "magic_mandarin");

        mulledWine = new ItemFood(5, 0.7F, false).setUnlocalizedName("mulled_wine")
            .setTextureName("thaumicyule:items/mulled_wine")
            .setCreativeTab(ModCreativeTabs.TAB);
        GameRegistry.registerItem(mulledWine, "mulled_wine");

        mageOlivier = new ItemFood(8, 1.0F, false).setUnlocalizedName("mage_olivier")
            .setTextureName("thaumicyule:items/mage_olivier")
            .setCreativeTab(ModCreativeTabs.TAB);
        GameRegistry.registerItem(mageOlivier, "mage_olivier");

        iceGingerbread = new ItemFood(4, 0.5F, false).setUnlocalizedName("ice_gingerbread")
            .setTextureName("thaumicyule:items/ice_gingerbread")
            .setCreativeTab(ModCreativeTabs.TAB);
        GameRegistry.registerItem(iceGingerbread, "ice_gingerbread");

        yuleCake = new ItemFood(7, 0.9F, false).setUnlocalizedName("yule_cake")
            .setTextureName("thaumicyule:items/yule_cake")
            .setCreativeTab(ModCreativeTabs.TAB);
        GameRegistry.registerItem(yuleCake, "yule_cake");
    }
}
