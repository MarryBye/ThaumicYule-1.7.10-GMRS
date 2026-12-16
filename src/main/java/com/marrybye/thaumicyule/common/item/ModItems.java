package com.marrybye.thaumicyule.common.item;

import net.minecraft.item.Item;
import net.minecraft.potion.Potion;

import com.marrybye.thaumicyule.common.game.YuleHangingCategory;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModItems {

    public static Item frozenStar;
    public static Item naughtyCoal;
    public static Item magicMandarin;
    public static Item mulledWine;
    public static Item mageOlivier;
    public static Item iceGingerbread;
    public static Item yuleCake;
    public static Item yuleGoose;
    public static Item glazedHam;
    public static Item starCookies;
    public static Item snowberryPunch;
    public static Item yuleBauble;
    public static Item yuleGarland;
    public static Item yuleTinsel;
    public static Item yuleTopper;
    public static Item yulePaint;
    public static Item yuleStand;
    public static Item yuleTrunkPaint;
    public static Item yuleAura;
    public static Item yuleTreat;
    public static Item yuleStarTreat;
    public static Item giftFinder;

    private ModItems() {}

    public static void init() {
        frozenStar = new ItemYuleStar();
        GameRegistry.registerItem(frozenStar, "frozen_star");

        naughtyCoal = new ItemNaughtyCoal();
        GameRegistry.registerItem(naughtyCoal, "naughty_coal");

        magicMandarin = new ItemYuleFood(
            "magic_mandarin",
            3,
            0.4F,
            "tooltip.thaumicyule.magic_mandarin",
            Potion.nightVision.id,
            15,
            0).withExtraTooltip("tooltip.thaumicyule.magic_mandarin.source");
        GameRegistry.registerItem(magicMandarin, "magic_mandarin");

        mulledWine = new ItemYuleFood(
            "mulled_wine",
            5,
            0.7F,
            "tooltip.thaumicyule.mulled_wine",
            Potion.fireResistance.id,
            30,
            0);
        GameRegistry.registerItem(mulledWine, "mulled_wine");

        mageOlivier = new ItemYuleFood(
            "mage_olivier",
            8,
            1.0F,
            "tooltip.thaumicyule.mage_olivier",
            Potion.field_76443_y.id,
            2,
            0);
        GameRegistry.registerItem(mageOlivier, "mage_olivier");

        iceGingerbread = new ItemYuleFood(
            "ice_gingerbread",
            4,
            0.5F,
            "tooltip.thaumicyule.ice_gingerbread",
            Potion.moveSpeed.id,
            20,
            0);
        GameRegistry.registerItem(iceGingerbread, "ice_gingerbread");

        yuleCake = new ItemYuleFood(
            "yule_cake",
            7,
            0.9F,
            "tooltip.thaumicyule.yule_cake",
            Potion.regeneration.id,
            15,
            0);
        GameRegistry.registerItem(yuleCake, "yule_cake");

        yuleGoose = new ItemYuleFood(
            "yule_goose",
            10,
            1.2F,
            "tooltip.thaumicyule.yule_goose",
            Potion.resistance.id,
            25,
            0);
        GameRegistry.registerItem(yuleGoose, "yule_goose");

        glazedHam = new ItemYuleFood(
            "glazed_ham",
            9,
            1.0F,
            "tooltip.thaumicyule.glazed_ham",
            Potion.damageBoost.id,
            25,
            0);
        GameRegistry.registerItem(glazedHam, "glazed_ham");

        starCookies = new ItemYuleFood(
            "star_cookies",
            5,
            0.6F,
            "tooltip.thaumicyule.star_cookies",
            Potion.digSpeed.id,
            20,
            0);
        GameRegistry.registerItem(starCookies, "star_cookies");

        snowberryPunch = new ItemYuleFood(
            "snowberry_punch",
            4,
            0.5F,
            "tooltip.thaumicyule.snowberry_punch",
            Potion.moveSpeed.id,
            20,
            0);
        GameRegistry.registerItem(snowberryPunch, "snowberry_punch");

        yuleBauble = new ItemYuleHanging(YuleHangingCategory.BAUBLE);
        GameRegistry.registerItem(yuleBauble, "yule_bauble");

        yuleGarland = new ItemYuleHanging(YuleHangingCategory.GARLAND);
        GameRegistry.registerItem(yuleGarland, "yule_garland");

        yuleTinsel = new ItemYuleHanging(YuleHangingCategory.TINSEL);
        GameRegistry.registerItem(yuleTinsel, "yule_tinsel");

        yuleTopper = new ItemYuleHanging(YuleHangingCategory.TOPPER);
        GameRegistry.registerItem(yuleTopper, "yule_topper");

        yulePaint = new ItemYulePaint();
        GameRegistry.registerItem(yulePaint, "yule_paint");

        yuleStand = new ItemYuleStand();
        GameRegistry.registerItem(yuleStand, "yule_stand");

        yuleTrunkPaint = new ItemYuleTrunkPaint();
        GameRegistry.registerItem(yuleTrunkPaint, "yule_trunk_paint");

        yuleAura = new ItemYuleAura();
        GameRegistry.registerItem(yuleAura, "yule_aura");

        yuleTreat = new ItemYuleTreat();
        GameRegistry.registerItem(yuleTreat, "yule_treat");

        yuleStarTreat = new ItemYuleStarTreat();
        GameRegistry.registerItem(yuleStarTreat, "yule_star_treat");

        giftFinder = new ItemGiftFinder();
        GameRegistry.registerItem(giftFinder, "gift_finder");
    }
}
