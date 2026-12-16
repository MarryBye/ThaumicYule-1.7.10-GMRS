package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Tree aura variants for the cosmetic Thaum-Yolka aura slot. Each of the five rarities has three effects, from simple
 * drifting sparkles to orbiting, spiral and flying patterns rendered around the tree. Auras never change mood points.
 */
public final class YuleAuraRegistry {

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
            return "item.yule_aura." + meta + ".name";
        }

        public String getIconName() {
            return "yule_aura_" + id;
        }

        public String getPropertyKey() {
            return "tooltip.thaumicyule.aura.prop." + id;
        }
    }

    private static final String[] IDS = { "warm_embers", "frost_kisses", "candle_sparks", "star_drift", "snow_ring",
        "golden_orbit", "spiral_lights", "winter_roses", "rainbow_ribbon", "aurora_veil", "constellation",
        "meteor_trail", "celestial_halo", "phoenix_flight", "galaxy_dance" };
    private static final YuleRarity[] RARITY = { YuleRarity.COMMON, YuleRarity.COMMON, YuleRarity.COMMON,
        YuleRarity.UNCOMMON, YuleRarity.UNCOMMON, YuleRarity.UNCOMMON, YuleRarity.RARE, YuleRarity.RARE,
        YuleRarity.RARE, YuleRarity.SUPER_RARE, YuleRarity.SUPER_RARE, YuleRarity.SUPER_RARE, YuleRarity.UNIQUE,
        YuleRarity.UNIQUE, YuleRarity.UNIQUE };

    private static final List<Variant> VARIANTS;

    static {
        List<Variant> list = new ArrayList<Variant>(IDS.length);
        for (int i = 0; i < IDS.length; i++) {
            list.add(new Variant(i, IDS[i], RARITY[i]));
        }
        VARIANTS = Collections.unmodifiableList(list);
    }

    private YuleAuraRegistry() {}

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
        if (stack == null || stack.getItem() != ModItems.yuleAura) {
            return null;
        }
        return byMeta(stack.getItemDamage());
    }

    public static List<Variant> getVariants() {
        return VARIANTS;
    }

    /** Random aura of the requested rarity, for loot pools and audits. */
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
            ModItems.yuleAura,
            1,
            candidates.get(rand.nextInt(candidates.size()))
                .getMeta());
    }
}
