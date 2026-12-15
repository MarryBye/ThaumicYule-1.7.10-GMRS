package com.marrybye.thaumicyule.common.game;

/** Static metadata for one hangable tree decoration variant. */
public final class YuleHangingVariant {

    private final YuleHangingCategory category;
    private final int meta;
    private final String id;
    private final String modelName;
    private final String iconName;
    private final int minTreeStage;
    private final int minFestivalLevel;
    private final int festivalPoints;
    private final boolean emissive;

    public YuleHangingVariant(YuleHangingCategory category, int meta, String id, String modelName, String iconName,
        int minTreeStage, int minFestivalLevel, int festivalPoints, boolean emissive) {
        this.category = category;
        this.meta = meta;
        this.id = id;
        this.modelName = modelName;
        this.iconName = iconName;
        this.minTreeStage = minTreeStage;
        this.minFestivalLevel = minFestivalLevel;
        this.festivalPoints = festivalPoints;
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

    public int getMinTreeStage() {
        return minTreeStage;
    }

    public int getMinFestivalLevel() {
        return minFestivalLevel;
    }

    public int getFestivalPoints() {
        return festivalPoints;
    }

    public boolean isEmissive() {
        return emissive;
    }

    public String getNameKey() {
        return "item." + category.getItemName() + "." + meta + ".name";
    }

    public String getRequirementKey() {
        return "tooltip.thaumicyule.hanging.requirement";
    }
}
