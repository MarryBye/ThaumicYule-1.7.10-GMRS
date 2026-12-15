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
 * Catalog of all player-hung Thaum-Yolka decoration variants. Every hanging category has 15 variants (3 colour
 * variants for each of 5 tiers); baubles have 3 extra tier-3 candle ornaments at metas 15..17, and the topper category
 * has 5 star tiers. The tier is the minimum tree stage and the mood points grow with it. Each hanging category has
 * three slots and the tree has one topper slot.
 */
public final class YuleHangingRegistry {

    private static final int HANGING_TIERS = 5;
    private static final int VARIANTS_PER_TIER = 3;
    private static final int HANGING_POINTS[] = { 10, 20, 30, 45, 60 };
    private static final int TOPPER_POINTS[] = { 20, 40, 60, 90, 120 };

    private static final Map<YuleHangingCategory, List<YuleHangingVariant>> VARIANTS = new EnumMap<YuleHangingCategory, List<YuleHangingVariant>>(
        YuleHangingCategory.class);

    static {
        String[] baubleColors = { "red", "gold", "blue", "green", "purple", "orange", "aqua", "rose", "amber", "ice",
            "crimson", "jade", "emerald", "prismatic", "midnight" };
        String[] silverLineColors = { "red", "gold", "blue", "green", "purple", "orange", "aqua", "rose", "amber",
            "silver", "crimson", "jade", "radiant", "prismatic", "midnight" };
        List<YuleHangingVariant> baubles = new ArrayList<YuleHangingVariant>(
            buildHanging(YuleHangingCategory.BAUBLE, "yule_bauble_", baubleColors, false));
        // Three glowing candle ornaments unlock at tree level 3 as extra bauble-category variants (metas 15..17).
        String[] candleColors = { "red", "gold", "green" };
        for (int i = 0; i < candleColors.length; i++) {
            String name = "yule_candle_ornament_" + candleColors[i];
            baubles.add(
                new YuleHangingVariant(
                    YuleHangingCategory.BAUBLE,
                    15 + i,
                    "candle_" + candleColors[i],
                    name,
                    name,
                    3,
                    HANGING_POINTS[2],
                    true));
        }
        VARIANTS.put(YuleHangingCategory.BAUBLE, Collections.unmodifiableList(baubles));
        VARIANTS.put(
            YuleHangingCategory.GARLAND,
            buildHanging(YuleHangingCategory.GARLAND, "yule_lights_", silverLineColors, true));
        VARIANTS.put(
            YuleHangingCategory.TINSEL,
            buildHanging(YuleHangingCategory.TINSEL, "yule_tinsel_", silverLineColors, false));
        VARIANTS.put(YuleHangingCategory.TOPPER, buildToppers());
    }

    private YuleHangingRegistry() {}

    private static List<YuleHangingVariant> buildHanging(YuleHangingCategory category, String modelPrefix,
        String[] colors, boolean emissive) {
        List<YuleHangingVariant> list = new ArrayList<YuleHangingVariant>();
        for (int meta = 0; meta < HANGING_TIERS * VARIANTS_PER_TIER; meta++) {
            int tier = meta / VARIANTS_PER_TIER + 1;
            String color = colors[meta % colors.length];
            String name = modelPrefix + color;
            list.add(
                new YuleHangingVariant(category, meta, color, name, name, tier, HANGING_POINTS[tier - 1], emissive));
        }
        return Collections.unmodifiableList(list);
    }

    private static List<YuleHangingVariant> buildToppers() {
        String[] ids = { "crimson", "gold", "azure", "emerald", "frost" };
        List<YuleHangingVariant> list = new ArrayList<YuleHangingVariant>();
        for (int i = 0; i < ids.length; i++) {
            String name = "yule_topper_" + ids[i];
            list.add(
                new YuleHangingVariant(
                    YuleHangingCategory.TOPPER,
                    i,
                    ids[i],
                    name,
                    name,
                    i + 1,
                    TOPPER_POINTS[i],
                    true));
        }
        return Collections.unmodifiableList(list);
    }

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
            case TOPPER:
                return ModItems.yuleTopper;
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
        if (item == ModItems.yuleTopper) {
            return YuleHangingCategory.TOPPER;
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
