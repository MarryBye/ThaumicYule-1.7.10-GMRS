package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.common.item.ModItems;

/** Trunk paint variants for the Thaum-Yolka trunk paint slot (cosmetic, never changes mood points). */
public final class YuleTrunkPaintRegistry {

    public static final int ANIMATED_FRAMES = 8;
    public static final int ANIMATED_FRAME_TICKS = 4;

    public static final class Variant {

        private final int meta;
        private final String id;
        private final YuleRarity rarity;
        private final boolean animated;

        Variant(int meta, String id, YuleRarity rarity, boolean animated) {
            this.meta = meta;
            this.id = id;
            this.rarity = rarity;
            this.animated = animated;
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

        public boolean isRare() {
            return rarity.ordinal() >= YuleRarity.RARE.ordinal();
        }

        public boolean isAnimated() {
            return animated;
        }

        public int getFrameCount() {
            return animated ? ANIMATED_FRAMES : 1;
        }

        public int getFrameTicks() {
            return ANIMATED_FRAME_TICKS;
        }

        public String getNameKey() {
            return "item.yule_trunk_paint." + meta + ".name";
        }

        public String getIconName() {
            return "yule_trunk_paint_" + id;
        }

        public String getPropertyKey() {
            return "tooltip.thaumicyule.trunk_paint.prop." + id;
        }

        public String getTreeTextureName() {
            return getTreeTextureName(0);
        }

        public String getTreeTextureName(int frame) {
            if (!animated || frame <= 0) {
                return "yule_tree_trunk_paint_" + id + ".png";
            }
            int safe = ((frame % ANIMATED_FRAMES) + ANIMATED_FRAMES) % ANIMATED_FRAMES;
            return "yule_tree_trunk_paint_" + id + "_" + safe + ".png";
        }
    }

    private static final String[] IDS = { "whitewash", "gold", "silver", "crimson", "blue", "frost", "candy", "royal",
        "rainbow", "midnight", "emerald", "bronze", "ivory", "obsidian", "birch", "sakura", "checker", "starlight",
        "plasma", "nebula" };
    private static final YuleRarity[] RARITY = { YuleRarity.COMMON, YuleRarity.COMMON, YuleRarity.COMMON,
        YuleRarity.UNCOMMON, YuleRarity.UNCOMMON, YuleRarity.UNCOMMON, YuleRarity.RARE, YuleRarity.RARE,
        YuleRarity.UNIQUE, YuleRarity.SUPER_RARE, YuleRarity.COMMON, YuleRarity.UNCOMMON, YuleRarity.RARE,
        YuleRarity.RARE, YuleRarity.RARE, YuleRarity.SUPER_RARE, YuleRarity.SUPER_RARE, YuleRarity.SUPER_RARE,
        YuleRarity.UNIQUE, YuleRarity.UNIQUE };
    private static final boolean[] ANIMATED = { false, false, false, false, false, false, false, false, true, true,
        false, false, false, false, false, false, false, true, true, true };

    private static final List<Variant> VARIANTS;

    static {
        List<Variant> list = new ArrayList<Variant>(IDS.length);
        for (int i = 0; i < IDS.length; i++) {
            list.add(new Variant(i, IDS[i], RARITY[i], ANIMATED[i]));
        }
        VARIANTS = Collections.unmodifiableList(list);
    }

    private YuleTrunkPaintRegistry() {}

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
        if (stack == null || stack.getItem() != ModItems.yuleTrunkPaint) {
            return null;
        }
        return byMeta(stack.getItemDamage());
    }

    public static List<Variant> getVariants() {
        return VARIANTS;
    }

    /** Random trunk paint of the requested rarity, for loot pools and audits. */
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
            ModItems.yuleTrunkPaint,
            1,
            candidates.get(rand.nextInt(candidates.size()))
                .getMeta());
    }
}
