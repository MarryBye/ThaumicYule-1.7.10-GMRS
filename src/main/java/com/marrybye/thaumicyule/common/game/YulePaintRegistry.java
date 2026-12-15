package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Foliage paint variants for the Thaum-Yolka paint slot. Simple solid colours are common; pattern/gradient paints are
 * rare and only appear in higher-rarity gifts and mailbox letters.
 */
public final class YulePaintRegistry {

    public static final class Variant {

        private final int meta;
        private final String id;
        private final boolean rare;

        Variant(int meta, String id, boolean rare) {
            this.meta = meta;
            this.id = id;
            this.rare = rare;
        }

        public int getMeta() {
            return meta;
        }

        public String getId() {
            return id;
        }

        public boolean isRare() {
            return rare;
        }

        public String getNameKey() {
            return "item.yule_paint." + meta + ".name";
        }

        public String getIconName() {
            return "yule_paint_" + id;
        }

        public String getTreeTextureName() {
            return "yule_tree_paint_" + id + ".png";
        }
    }

    private static final String[] IDS = { "green", "blue", "cyan", "gold", "silver", "crimson", "purple", "frost",
        "aurora", "sunset", "dots", "candy", "royal", "rainbow", "midnight" };
    private static final boolean[] RARE = { false, false, false, false, false, false, false, false, true, true, true,
        true, true, true, true };

    private static final List<Variant> VARIANTS;

    static {
        List<Variant> list = new ArrayList<Variant>(IDS.length);
        for (int i = 0; i < IDS.length; i++) {
            list.add(new Variant(i, IDS[i], RARE[i]));
        }
        VARIANTS = Collections.unmodifiableList(list);
    }

    private YulePaintRegistry() {}

    public static int getCount() {
        return VARIANTS.size();
    }

    public static Variant byMeta(int meta) {
        if (meta < 0 || meta >= VARIANTS.size()) {
            return null;
        }
        return VARIANTS.get(meta);
    }

    public static Variant byItemStack(ItemStack stack) {
        if (stack == null || stack.getItem() != ModItems.yulePaint) {
            return null;
        }
        return byMeta(stack.getItemDamage());
    }

    public static List<Variant> getVariants() {
        return VARIANTS;
    }
}
