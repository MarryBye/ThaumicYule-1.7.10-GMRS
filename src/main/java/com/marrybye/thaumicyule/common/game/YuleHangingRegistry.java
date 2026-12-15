package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Catalog of all player-hung Thaum-Yolka decoration variants. Each category has five tiers; the tier is the minimum
 * tree stage and the mood points grow with it (10, 20, 35, 55, 80).
 */
public final class YuleHangingRegistry {

    private static final Map<YuleHangingCategory, List<YuleHangingVariant>> VARIANTS = new EnumMap<YuleHangingCategory, List<YuleHangingVariant>>(
        YuleHangingCategory.class);

    static {
        List<YuleHangingVariant> baubles = new ArrayList<YuleHangingVariant>();
        baubles.add(
            new YuleHangingVariant(
                YuleHangingCategory.BAUBLE,
                0,
                "red",
                "yule_bauble_red",
                "yule_bauble_red",
                1,
                10,
                false));
        baubles.add(
            new YuleHangingVariant(
                YuleHangingCategory.BAUBLE,
                1,
                "gold",
                "yule_bauble_gold",
                "yule_bauble_gold",
                2,
                20,
                false));
        baubles.add(
            new YuleHangingVariant(
                YuleHangingCategory.BAUBLE,
                2,
                "blue",
                "yule_bauble_blue",
                "yule_bauble_blue",
                3,
                35,
                false));
        baubles.add(
            new YuleHangingVariant(
                YuleHangingCategory.BAUBLE,
                3,
                "green",
                "yule_bauble_green",
                "yule_bauble_green",
                4,
                55,
                false));
        baubles.add(
            new YuleHangingVariant(
                YuleHangingCategory.BAUBLE,
                4,
                "ice",
                "yule_bauble_ice",
                "yule_bauble_ice",
                5,
                80,
                false));
        baubles.add(
            new YuleHangingVariant(
                YuleHangingCategory.BAUBLE,
                5,
                "emerald",
                "yule_bauble_emerald",
                "yule_bauble_emerald",
                5,
                80,
                false));
        VARIANTS.put(YuleHangingCategory.BAUBLE, Collections.unmodifiableList(baubles));

        List<YuleHangingVariant> garlands = new ArrayList<YuleHangingVariant>();
        garlands.add(
            new YuleHangingVariant(
                YuleHangingCategory.GARLAND,
                0,
                "red",
                "yule_lights_red",
                "yule_lights_red",
                1,
                10,
                true));
        garlands.add(
            new YuleHangingVariant(
                YuleHangingCategory.GARLAND,
                1,
                "gold",
                "yule_lights_gold",
                "yule_lights_gold",
                2,
                20,
                true));
        garlands.add(
            new YuleHangingVariant(
                YuleHangingCategory.GARLAND,
                2,
                "blue",
                "yule_lights_blue",
                "yule_lights_blue",
                3,
                35,
                true));
        garlands.add(
            new YuleHangingVariant(
                YuleHangingCategory.GARLAND,
                3,
                "green",
                "yule_lights_green",
                "yule_lights_green",
                4,
                55,
                true));
        garlands.add(
            new YuleHangingVariant(
                YuleHangingCategory.GARLAND,
                4,
                "silver",
                "yule_lights_silver",
                "yule_lights_silver",
                5,
                80,
                true));
        VARIANTS.put(YuleHangingCategory.GARLAND, Collections.unmodifiableList(garlands));

        List<YuleHangingVariant> tinsels = new ArrayList<YuleHangingVariant>();
        tinsels.add(
            new YuleHangingVariant(
                YuleHangingCategory.TINSEL,
                0,
                "red",
                "yule_tinsel_red",
                "yule_tinsel_red",
                1,
                10,
                false));
        tinsels.add(
            new YuleHangingVariant(
                YuleHangingCategory.TINSEL,
                1,
                "gold",
                "yule_tinsel_gold",
                "yule_tinsel_gold",
                2,
                20,
                false));
        tinsels.add(
            new YuleHangingVariant(
                YuleHangingCategory.TINSEL,
                2,
                "green",
                "yule_tinsel_green",
                "yule_tinsel_green",
                3,
                35,
                false));
        tinsels.add(
            new YuleHangingVariant(
                YuleHangingCategory.TINSEL,
                3,
                "blue",
                "yule_tinsel_blue",
                "yule_tinsel_blue",
                4,
                55,
                false));
        tinsels.add(
            new YuleHangingVariant(
                YuleHangingCategory.TINSEL,
                4,
                "silver",
                "yule_tinsel_silver",
                "yule_tinsel_silver",
                5,
                80,
                false));
        VARIANTS.put(YuleHangingCategory.TINSEL, Collections.unmodifiableList(tinsels));
    }

    private YuleHangingRegistry() {}

    public static List<YuleHangingVariant> getVariants(YuleHangingCategory category) {
        return VARIANTS.get(category);
    }

    public static YuleHangingVariant byCategoryMeta(YuleHangingCategory category, int meta) {
        List<YuleHangingVariant> list = VARIANTS.get(category);
        if (list == null || meta < 0 || meta >= list.size()) {
            return null;
        }
        return list.get(meta);
    }

    public static Item getItem(YuleHangingCategory category) {
        switch (category) {
            case BAUBLE:
                return ModItems.yuleBauble;
            case GARLAND:
                return ModItems.yuleGarland;
            case TINSEL:
                return ModItems.yuleTinsel;
            default:
                return null;
        }
    }

    public static YuleHangingCategory getCategory(Item item) {
        if (item == null) {
            return null;
        }
        if (item == ModItems.yuleBauble) {
            return YuleHangingCategory.BAUBLE;
        }
        if (item == ModItems.yuleGarland) {
            return YuleHangingCategory.GARLAND;
        }
        if (item == ModItems.yuleTinsel) {
            return YuleHangingCategory.TINSEL;
        }
        return null;
    }

    public static YuleHangingVariant byItemStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return null;
        }
        YuleHangingCategory category = getCategory(stack.getItem());
        if (category == null) {
            return null;
        }
        return byCategoryMeta(category, stack.getItemDamage());
    }

    public static boolean isCategory(ItemStack stack, YuleHangingCategory category) {
        YuleHangingVariant variant = byItemStack(stack);
        return variant != null && variant.getCategory() == category;
    }

    public static int getVariantCount(YuleHangingCategory category) {
        List<YuleHangingVariant> list = VARIANTS.get(category);
        return list == null ? 0 : list.size();
    }
}
