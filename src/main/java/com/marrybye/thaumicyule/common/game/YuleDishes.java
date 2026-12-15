package com.marrybye.thaumicyule.common.game;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/** The four festive dishes that have to cover the Yule table. */
public final class YuleDishes {

    public static final int COUNT = 4;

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
            default:
                return null;
        }
    }

    public static ItemStack getDishStack(int index) {
        Item item = getDishItem(index);
        return item == null ? null : new ItemStack(item, 1);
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
        return "item." + getDishItem(index).getUnlocalizedName()
            .replaceFirst("^item\\.", "") + ".name";
    }

    public static String getEffectKey(int index) {
        return "tooltip.thaumicyule." + getDishItem(index).getUnlocalizedName()
            .replaceFirst("^item\\.", "");
    }
}
