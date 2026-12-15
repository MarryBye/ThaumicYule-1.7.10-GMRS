package com.marrybye.thaumicyule.common.game;

/** Static metadata for one hangable tree decoration variant. Its tier is the minimum tree stage required. */
public final class YuleHangingVariant {

    private final YuleHangingCategory category;
    private final int meta;
    private final String id;
    private final String modelName;
    private final String iconName;
    private final int tier;
    private final int moodPoints;
    private final boolean emissive;

    public YuleHangingVariant(YuleHangingCategory category, int meta, String id, String modelName, String iconName,
        int tier, int moodPoints, boolean emissive) {
        this.category = category;
        this.meta = meta;
        this.id = id;
        this.modelName = modelName;
        this.iconName = iconName;
        this.tier = tier;
        this.moodPoints = moodPoints;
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

    /** Ornament tier 1..5. A tree must be at least this stage to accept it. */
    public int getTier() {
        return tier;
    }

    public int getMinTreeStage() {
        return tier;
    }

    public int getMoodPoints() {
        return moodPoints;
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
