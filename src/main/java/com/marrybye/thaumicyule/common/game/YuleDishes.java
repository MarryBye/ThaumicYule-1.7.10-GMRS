package com.marrybye.thaumicyule.common.game;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * The eight festive dishes that have to cover the 2x2 Yule table. Cheap dishes require larger quantities while
 * expensive centrepiece dishes require only a few portions.
 */
public final class YuleDishes {

    public static final int COUNT = 8;

    /** Portions required for one active table. Cheap foods need many, expensive foods only two or three. */
    public static final int[] REQUIREMENTS = { 6, 4, 10, 3, 2, 2, 10, 4 };

    public static final String[] MODELS = { "dish_mulled_wine", "dish_mage_olivier", "dish_ice_gingerbread",
        "dish_yule_cake", "dish_yule_goose", "dish_glazed_ham", "dish_star_cookies", "dish_snowberry_punch" };

    private YuleDishes() {}

    public static Item getDishItem(int index) {
        switch (index) {
            case 0:
                return ModItems.mulledWine;
            case 1:
                return ModItems.mageOlivier;
            case 2:
                return ModItems.iceGingerbread;
            case 3:
                return ModItems.yuleCake;
            case 4:
                return ModItems.yuleGoose;
            case 5:
                return ModItems.glazedHam;
            case 6:
                return ModItems.starCookies;
            case 7:
                return ModItems.snowberryPunch;
            default:
                return null;
        }
    }

    public static ItemStack getDishStack(int index) {
        Item item = getDishItem(index);
        return item == null ? null : new ItemStack(item, 1);
    }

    public static String getDishModel(int index) {
        return index >= 0 && index < MODELS.length ? MODELS[index] : MODELS[0];
    }

    public static int getRequirement(int index) {
        return index >= 0 && index < REQUIREMENTS.length ? REQUIREMENTS[index] : 0;
    }

    public static int indexOf(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return -1;
        }
        for (int i = 0; i < COUNT; i++) {
            if (stack.getItem() == getDishItem(i)) {
                return i;
            }
        }
        return -1;
    }

    public static String getNameKey(int index) {
        Item item = getDishItem(index);
        return item == null ? ""
            : "item." + item.getUnlocalizedName()
                .replaceFirst("^item\\.", "") + ".name";
    }

    public static String getEffectKey(int index) {
        Item item = getDishItem(index);
        return item == null ? ""
            : "tooltip.thaumicyule." + item.getUnlocalizedName()
                .replaceFirst("^item\\.", "");
    }
}
