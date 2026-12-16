package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/** Stand variants for the Thaum-Yolka stand slot. Stands are cosmetic and never change mood points. */
public final class YuleStandRegistry {

    public static final class Variant {

        private final int meta;
        private final String id;
        private final YuleRarity rarity;

        Variant(int meta, String id, YuleRarity rarity) {
            this.meta = meta;
            this.id = id;
            this.rarity = rarity;
        }

        public int getMeta() {
            return meta;
        }

        public String getId() {
            return id;
        }

        public YuleRarity getRarity() {
            return rarity;
        }

        public boolean isUnique() {
            return rarity == YuleRarity.UNIQUE;
        }

        public String getNameKey() {
            return "item.yule_stand." + meta + ".name";
        }

        public String getIconName() {
            return "yule_stand_" + id;
        }

        public String getPropertyKey() {
            return "tooltip.thaumicyule.stand.prop." + id;
        }

        /** Stage-specific standalone stand model (never baked into the tree model). */
        public String getModelName(int stage) {
            return "yule_stand_" + id + "_" + Math.max(0, Math.min(8, stage));
        }
    }

    private static final String[] IDS = { "wood", "cloth", "red", "green", "snow", "gold", "silver", "crimson",
        "emerald", "prismatic", "starlight", "aurora" };
    private static final YuleRarity[] RARITY = { YuleRarity.COMMON, YuleRarity.COMMON, YuleRarity.UNCOMMON,
        YuleRarity.UNCOMMON, YuleRarity.UNCOMMON, YuleRarity.RARE, YuleRarity.RARE, YuleRarity.RARE, YuleRarity.RARE,
        YuleRarity.SUPER_RARE, YuleRarity.SUPER_RARE, YuleRarity.UNIQUE };

    private static final List<Variant> VARIANTS;

    static {
        List<Variant> list = new ArrayList<Variant>(IDS.length);
        for (int i = 0; i < IDS.length; i++) {
            list.add(new Variant(i, IDS[i], RARITY[i]));
        }
        VARIANTS = Collections.unmodifiableList(list);
    }

    private YuleStandRegistry() {}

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
        if (stack == null || stack.getItem() != ModItems.yuleStand) {
            return null;
        }
        return byMeta(stack.getItemDamage());
    }

    public static List<Variant> getVariants() {
        return VARIANTS;
    }

    /** Random stand of the requested rarity, for loot pools and audits. */
    public static ItemStack randomStack(Random rand, YuleRarity rarity) {
        List<Variant> candidates = new ArrayList<Variant>();
        for (Variant variant : VARIANTS) {
            if (variant.getRarity() == rarity) {
                candidates.add(variant);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return new ItemStack(
            ModItems.yuleStand,
            1,
            candidates.get(rand.nextInt(candidates.size()))
                .getMeta());
    }
}
