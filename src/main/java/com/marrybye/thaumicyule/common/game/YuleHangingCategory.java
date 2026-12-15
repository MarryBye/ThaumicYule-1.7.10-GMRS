package com.marrybye.thaumicyule.common.game;

/** Slot categories on the Thaum-Yolka for player-hung decorations. */
public enum YuleHangingCategory {

    BAUBLE("bauble", "yule_bauble"),
    GARLAND("garland", "yule_garland"),
    TINSEL("tinsel", "yule_tinsel"),
    TOPPER("topper", "yule_topper");

    private final String id;
    private final String itemName;

    YuleHangingCategory(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public String getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public String getLabelKey() {
        return "gui.thaumicyule.tree.slot." + id;
    }
}
