package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Catalog of all player-hung Thaum-Yolka decoration variants. Every category has 120 variants: for each tree level
 * 1..8 there are 3 colour/styles for each of the five rarities (Common, Uncommon, Rare, Super Rare, Unique).
 * Meta layout: ((level - 1) * 5 + rarityOrdinal) * 3 + style.
 */
public final class YuleHangingRegistry {

    public static final int LEVELS = 8;
    public static final int RARITIES = 5;
    public static final int STYLES_PER_RARITY = 3;
    public static final int VARIANT_COUNT = LEVELS * RARITIES * STYLES_PER_RARITY;

    private static final String[] COLOR_IDS = { "red", "gold", "blue", "green", "purple", "orange", "aqua", "rose",
        "amber", "silver", "crimson", "jade", "radiant", "prismatic", "midnight", "emerald", "ice", "coral", "violet",
        "lime", "teal", "bronze", "ivory", "obsidian" };
    private static final int[] COLOR_RGBS = { 0xC83036, 0xF5BE44, 0x447AE8, 0x3EA85E, 0xA262DA, 0xF58064, 0x4ECADA,
        0xF080AE, 0xFAA83A, 0xC8D2DC, 0xB42244, 0x44B494, 0xFFE18C, 0xE074FF, 0x4E44B2, 0x26C080, 0xAAE8FF, 0xFF8070,
        0x885CE0, 0xA8E054, 0x30B0AC, 0xC08044, 0xEEE4CC, 0x3E3658 };

    private static final YuleOrnamentAnimation[] GARLAND_POOL = { YuleOrnamentAnimation.STEADY,
        YuleOrnamentAnimation.BLINK, YuleOrnamentAnimation.CHASE, YuleOrnamentAnimation.TWINKLE,
        YuleOrnamentAnimation.WAVE, YuleOrnamentAnimation.RAINBOW, YuleOrnamentAnimation.SPARKLE };
    private static final YuleOrnamentAnimation[] GARLAND_UNIQUE = { YuleOrnamentAnimation.BOREALIS,
        YuleOrnamentAnimation.HEARTBEAT, YuleOrnamentAnimation.DISCO };
    private static final YuleOrnamentAnimation[] TINSEL_UNIQUE = { YuleOrnamentAnimation.BOREALIS,
        YuleOrnamentAnimation.RAINBOW, YuleOrnamentAnimation.SPARKLE };
    private static final YuleOrnamentAnimation[] BAUBLE_UNIQUE = { YuleOrnamentAnimation.SPIN,
        YuleOrnamentAnimation.PULSE, YuleOrnamentAnimation.BOB };
    private static final YuleOrnamentAnimation[] TOPPER_UNIQUE = { YuleOrnamentAnimation.SPIN,
        YuleOrnamentAnimation.PULSE, YuleOrnamentAnimation.RAINBOW };

    private static final Map<YuleHangingCategory, List<YuleHangingVariant>> VARIANTS = new EnumMap<YuleHangingCategory, List<YuleHangingVariant>>(
        YuleHangingCategory.class);

    static {
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            List<YuleHangingVariant> list = new ArrayList<YuleHangingVariant>(VARIANT_COUNT);
            for (int levelIndex = 0; levelIndex < LEVELS; levelIndex++) {
                int level = levelIndex + 1;
                for (int rarityIndex = 0; rarityIndex < RARITIES; rarityIndex++) {
                    YuleRarity rarity = YuleRarity.byOrdinal(rarityIndex);
                    for (int style = 0; style < STYLES_PER_RARITY; style++) {
                        int meta = (levelIndex * RARITIES + rarityIndex) * STYLES_PER_RARITY + style;
                        int paletteIndex = levelIndex * STYLES_PER_RARITY + style;
                        String colorId = COLOR_IDS[paletteIndex];
                        int rgb = COLOR_RGBS[paletteIndex];
                        String id = colorId + "_" + rarity.getId() + "_" + level;
                        String modelName = modelNameFor(category, levelIndex, style, rarity, colorId);
                        String iconName = "yule_" + category.getId() + "_icon_" + meta;
                        YuleOrnamentAnimation animation = animationFor(category, levelIndex, rarity, style);
                        boolean emissive = emissiveFor(category, rarity);
                        list.add(
                            new YuleHangingVariant(
                                category,
                                meta,
                                id,
                                modelName,
                                iconName,
                                level,
                                rarity,
                                animation,
                                colorId,
                                rgb,
                                style,
                                emissive));
                    }
                }
            }
            VARIANTS.put(category, Collections.unmodifiableList(list));
        }
    }

    private YuleHangingRegistry() {}

    private static String modelNameFor(YuleHangingCategory category, int levelIndex, int style, YuleRarity rarity,
        String colorId) {
        switch (category) {
            case BAUBLE:
                return rarity == YuleRarity.UNIQUE ? "yule_bauble_unique_" + (levelIndex * STYLES_PER_RARITY + style)
                    : "yule_bauble_" + colorId;
            case GARLAND:
                return "yule_lights_" + colorId;
            case TINSEL:
                return "yule_tinsel_" + colorId;
            case TOPPER:
                return "yule_topper_" + colorId;
            default:
                return "yule_bauble_" + colorId;
        }
    }

    private static YuleOrnamentAnimation animationFor(YuleHangingCategory category, int levelIndex, YuleRarity rarity,
        int style) {
        switch (category) {
            case GARLAND:
                if (rarity == YuleRarity.UNIQUE) {
                    return GARLAND_UNIQUE[style % GARLAND_UNIQUE.length];
                }
                return GARLAND_POOL[(levelIndex + rarity.ordinal() * 2 + style) % GARLAND_POOL.length];
            case TINSEL:
                if (rarity == YuleRarity.UNIQUE) {
                    return TINSEL_UNIQUE[style % TINSEL_UNIQUE.length];
                }
                if (rarity == YuleRarity.SUPER_RARE) {
                    return style == 0 ? YuleOrnamentAnimation.RAINBOW : YuleOrnamentAnimation.TWINKLE;
                }
                if (rarity == YuleRarity.RARE) {
                    return style % 2 == 0 ? YuleOrnamentAnimation.WAVE : YuleOrnamentAnimation.TWINKLE;
                }
                if (rarity == YuleRarity.UNCOMMON) {
                    return YuleOrnamentAnimation.SHIMMER;
                }
                return YuleOrnamentAnimation.STEADY;
            case BAUBLE:
                return rarity == YuleRarity.UNIQUE ? BAUBLE_UNIQUE[style % BAUBLE_UNIQUE.length]
                    : YuleOrnamentAnimation.NONE;
            case TOPPER:
                return rarity == YuleRarity.UNIQUE ? TOPPER_UNIQUE[style % TOPPER_UNIQUE.length]
                    : YuleOrnamentAnimation.NONE;
            default:
                return YuleOrnamentAnimation.NONE;
        }
    }

    private static boolean emissiveFor(YuleHangingCategory category, YuleRarity rarity) {
        switch (category) {
            case GARLAND:
            case TOPPER:
                return true;
            case BAUBLE:
            case TINSEL:
                return rarity == YuleRarity.UNIQUE;
            default:
                return false;
        }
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

    public static int colorRgb(int index) {
        return COLOR_RGBS[((index % COLOR_RGBS.length) + COLOR_RGBS.length) % COLOR_RGBS.length];
    }

    public static String colorId(int index) {
        return COLOR_IDS[((index % COLOR_IDS.length) + COLOR_IDS.length) % COLOR_IDS.length];
    }

    /** Random metadata for loot pools: any level in 1..maxLevel and style of the given rarity. */
    public static int randomMeta(Random rand, YuleRarity rarity, int maxLevel) {
        int cap = Math.max(1, Math.min(LEVELS, maxLevel));
        int levelIndex = rand.nextInt(cap);
        int style = rand.nextInt(STYLES_PER_RARITY);
        return (levelIndex * RARITIES + rarity.ordinal()) * STYLES_PER_RARITY + style;
    }

    /** Random stack for loot pools: any variant of the category with the given rarity and level in 1..maxLevel. */
    public static ItemStack randomStack(Random rand, YuleHangingCategory category, YuleRarity rarity, int maxLevel) {
        List<YuleHangingVariant> candidates = new ArrayList<YuleHangingVariant>();
        List<YuleHangingVariant> list = VARIANTS.get(category);
        if (list != null) {
            for (YuleHangingVariant variant : list) {
                if (variant.getRarity() == rarity && variant.getLevel() <= Math.max(1, maxLevel)) {
                    candidates.add(variant);
                }
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return new ItemStack(
            getItem(category),
            1,
            candidates.get(rand.nextInt(candidates.size()))
                .getMeta());
    }
}
