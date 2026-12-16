package com.marrybye.thaumicyule.common.game;

import net.minecraft.util.StatCollector;

/**
 * Static metadata for one hangable tree decoration variant. Every variant has a native tree level (1..8), a rarity
 * tier (three variants per rarity per level per category), an optional animation and a colour from the shared palette.
 * Mood points depend on rarity; hanging the ornament on a tree of its native level adds a bonus.
 */
public final class YuleHangingVariant {

    private final YuleHangingCategory category;
    private final int meta;
    private final String id;
    private final String modelName;
    private final String iconName;
    private final int level;
    private final YuleRarity rarity;
    private final YuleOrnamentAnimation animation;
    private final String colorId;
    private final int colorRgb;
    private final int style;
    private final boolean emissive;

    public YuleHangingVariant(YuleHangingCategory category, int meta, String id, String modelName, String iconName,
        int level, YuleRarity rarity, YuleOrnamentAnimation animation, String colorId, int colorRgb, int style,
        boolean emissive) {
        this.category = category;
        this.meta = meta;
        this.id = id;
        this.modelName = modelName;
        this.iconName = iconName;
        this.level = level;
        this.rarity = rarity;
        this.animation = animation == null ? YuleOrnamentAnimation.NONE : animation;
        this.colorId = colorId;
        this.colorRgb = colorRgb;
        this.style = style;
        this.emissive = emissive;
    }

    public YuleHangingCategory getCategory() {
        return category;
    }

    public int getMeta() {
        return meta;
    }

    public String getId() {
        return id;
    }

    public String getModelName() {
        return modelName;
    }

    public String getIconName() {
        return iconName;
    }

    /** Native tree level 1..8. A tree must be at least this level to hang the ornament. */
    public int getTier() {
        return level;
    }

    public int getLevel() {
        return level;
    }

    public int getMinTreeStage() {
        return level;
    }

    public YuleRarity getRarity() {
        return rarity;
    }

    public YuleOrnamentAnimation getAnimation() {
        return animation;
    }

    public String getColorId() {
        return colorId;
    }

    public int getColorRgb() {
        return colorRgb;
    }

    public int getStyle() {
        return style;
    }

    /** Mood points for this ornament, including the native-level bonus when hung on a matching tree level. */
    public int getMoodPoints(int treeStage) {
        int points = rarity.getBasePoints() + (treeStage == level ? YuleRarity.NATIVE_BONUS : 0);
        return category == YuleHangingCategory.TOPPER ? points * 2 : points;
    }

    /** Base points before the native-level bonus. */
    public int getBaseMoodPoints() {
        return getMoodPoints(-1);
    }

    /** Points awarded when hung on a tree of the variant's native level. */
    public int getNativeMoodPoints() {
        return getMoodPoints(level);
    }

    public boolean isUnique() {
        return rarity == YuleRarity.UNIQUE;
    }

    public boolean isEmissive() {
        return emissive;
    }

    public String getNameKey() {
        return "item." + category.getItemName() + "." + meta + ".name";
    }

    public String getDisplayNameKey() {
        return "item." + category.getItemName() + ".name";
    }

    public String getColorName() {
        return StatCollector.translateToLocal("ornament.thaumicyule.color." + colorId);
    }

    /** Concise extra property line (rarity/material style or animation description). */
    public String getPropertyKey() {
        if (category == YuleHangingCategory.GARLAND) {
            return "tooltip.thaumicyule.ornament.property.garland";
        }
        if (category == YuleHangingCategory.TINSEL) {
            return rarity == YuleRarity.UNIQUE ? "tooltip.thaumicyule.ornament.animated"
                : "tooltip.thaumicyule.ornament.property.tinsel";
        }
        if (animation != YuleOrnamentAnimation.NONE) {
            return "tooltip.thaumicyule.ornament.animated";
        }
        if (category == YuleHangingCategory.TOPPER) {
            return "tooltip.thaumicyule.ornament.property.glowing";
        }
        if (rarity == YuleRarity.UNIQUE) {
            return "tooltip.thaumicyule.ornament.unique";
        }
        switch (rarity) {
            case COMMON:
                return "tooltip.thaumicyule.ornament.property.common";
            case UNCOMMON:
                return "tooltip.thaumicyule.ornament.property.uncommon";
            case RARE:
                return "tooltip.thaumicyule.ornament.property.rare";
            case SUPER_RARE:
                return "tooltip.thaumicyule.ornament.property.super_rare";
            default:
                return "tooltip.thaumicyule.ornament.property.unique";
        }
    }

    public String getRequirementKey() {
        return "tooltip.thaumicyule.hanging.requirement";
    }
}
