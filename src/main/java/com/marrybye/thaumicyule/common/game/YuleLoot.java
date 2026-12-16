package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.item.ModItems;

/**
 * Shared reward tables for Frost's Mailbox and world gifts. Reward rarity tiers unlock with holiday mood level and
 * each unlocked tier keeps a concrete weighted chance; the mailbox gives noticeably better rare-tier odds than gifts.
 * Every tier can roll ornaments, auras, paints, trunk paints, stands and logically grouped resources of that rarity.
 */
public final class YuleLoot {

    public enum Source {
        MAILBOX,
        GIFT
    }

    private static final int TIERS = YuleMailboxRarity.values().length;
    private static final int MAX_LEVEL = 10;

    /** Percent chances per mood level 1..10, columns in YuleMailboxRarity order. Rows sum to 100. */
    private static final int[][] MAILBOX_CHANCES = { { 100, 0, 0, 0, 0 }, { 82, 18, 0, 0, 0 }, { 65, 25, 10, 0, 0 },
        { 54, 29, 17, 0, 0 }, { 46, 30, 19, 5, 0 }, { 40, 30, 20, 10, 0 }, { 36, 29, 21, 10, 4 }, { 33, 28, 22, 12, 5 },
        { 30, 27, 23, 13, 7 }, { 28, 26, 24, 14, 8 } };

    /** Gift chances are lower on every non-common tier than mailbox chances at the same level. Rows sum to 100. */
    private static final int[][] GIFT_CHANCES = { { 100, 0, 0, 0, 0 }, { 95, 5, 0, 0, 0 }, { 88, 9, 3, 0, 0 },
        { 83, 12, 5, 0, 0 }, { 78, 15, 6, 1, 0 }, { 74, 17, 7, 2, 0 }, { 71, 18, 8, 2, 1 }, { 68, 19, 9, 3, 1 },
        { 66, 19, 10, 4, 1 }, { 64, 20, 10, 4, 2 } };

    private abstract static class LootEntry {

        final int weight;

        LootEntry(int weight) {
            this.weight = weight;
        }

        abstract ItemStack create(Random rand);

        abstract String describe();

        abstract boolean covers(ItemStack stack);
    }

    private static final class OrnamentEntry extends LootEntry {

        private final YuleHangingCategory category;
        private final YuleRarity rarity;

        OrnamentEntry(YuleHangingCategory category, YuleRarity rarity, int weight) {
            super(weight);
            this.category = category;
            this.rarity = rarity;
        }

        @Override
        ItemStack create(Random rand) {
            return YuleHangingRegistry.randomStack(rand, category, rarity, YuleHangingRegistry.LEVELS);
        }

        @Override
        String describe() {
            return StatCollector.translateToLocal("tooltip.thaumicyule.loot.ornament." + category.getId());
        }

        @Override
        boolean covers(ItemStack stack) {
            YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
            return variant != null && variant.getCategory() == category && variant.getRarity() == rarity;
        }
    }

    private static final class AuraEntry extends LootEntry {

        private final YuleRarity rarity;

        AuraEntry(YuleRarity rarity, int weight) {
            super(weight);
            this.rarity = rarity;
        }

        @Override
        ItemStack create(Random rand) {
            return YuleAuraRegistry.randomStack(rand, rarity);
        }

        @Override
        String describe() {
            return StatCollector.translateToLocal("tooltip.thaumicyule.loot.aura");
        }

        @Override
        boolean covers(ItemStack stack) {
            YuleAuraRegistry.Variant variant = YuleAuraRegistry.byItemStack(stack);
            return variant != null && variant.getRarity() == rarity;
        }
    }

    private static final class PaintEntry extends LootEntry {

        private final YuleRarity rarity;

        PaintEntry(YuleRarity rarity, int weight) {
            super(weight);
            this.rarity = rarity;
        }

        @Override
        ItemStack create(Random rand) {
            return YulePaintRegistry.randomStack(rand, rarity);
        }

        @Override
        String describe() {
            return StatCollector.translateToLocal("tooltip.thaumicyule.loot.paint");
        }

        @Override
        boolean covers(ItemStack stack) {
            YulePaintRegistry.Variant variant = YulePaintRegistry.byItemStack(stack);
            return variant != null && variant.getRarity() == rarity;
        }
    }

    private static final class TrunkPaintEntry extends LootEntry {

        private final YuleRarity rarity;

        TrunkPaintEntry(YuleRarity rarity, int weight) {
            super(weight);
            this.rarity = rarity;
        }

        @Override
        ItemStack create(Random rand) {
            return YuleTrunkPaintRegistry.randomStack(rand, rarity);
        }

        @Override
        String describe() {
            return StatCollector.translateToLocal("tooltip.thaumicyule.loot.trunk_paint");
        }

        @Override
        boolean covers(ItemStack stack) {
            YuleTrunkPaintRegistry.Variant variant = YuleTrunkPaintRegistry.byItemStack(stack);
            return variant != null && variant.getRarity() == rarity;
        }
    }

    private static final class StandEntry extends LootEntry {

        private final YuleRarity rarity;

        StandEntry(YuleRarity rarity, int weight) {
            super(weight);
            this.rarity = rarity;
        }

        @Override
        ItemStack create(Random rand) {
            return YuleStandRegistry.randomStack(rand, rarity);
        }

        @Override
        String describe() {
            return StatCollector.translateToLocal("tooltip.thaumicyule.loot.stand");
        }

        @Override
        boolean covers(ItemStack stack) {
            YuleStandRegistry.Variant variant = YuleStandRegistry.byItemStack(stack);
            return variant != null && variant.getRarity() == rarity;
        }
    }

    private static final class ResourceEntry extends LootEntry {

        private final ItemStack sample;
        private final int minCount;
        private final int maxCount;

        ResourceEntry(Item item, int damage, int minCount, int maxCount, int weight) {
            super(weight);
            this.sample = new ItemStack(item, 1, damage);
            this.minCount = Math.max(1, minCount);
            this.maxCount = Math.max(this.minCount, maxCount);
        }

        @Override
        ItemStack create(Random rand) {
            ItemStack stack = sample.copy();
            stack.stackSize = minCount + rand.nextInt(maxCount - minCount + 1);
            return stack;
        }

        @Override
        String describe() {
            return sample.getDisplayName();
        }

        @Override
        boolean covers(ItemStack stack) {
            return stack != null && stack.getItem() == sample.getItem()
                && stack.getItemDamage() == sample.getItemDamage();
        }
    }

    private static final List<List<LootEntry>> POOLS = buildPools();

    private YuleLoot() {}

    private static List<List<LootEntry>> buildPools() {
        List<List<LootEntry>> pools = new ArrayList<List<LootEntry>>();
        for (int i = 0; i < TIERS; i++) {
            pools.add(new ArrayList<LootEntry>());
        }
        addCosmeticTier(pools.get(0), YuleRarity.COMMON);
        addCosmeticTier(pools.get(1), YuleRarity.UNCOMMON);
        addCosmeticTier(pools.get(2), YuleRarity.RARE);
        addCosmeticTier(pools.get(3), YuleRarity.SUPER_RARE);
        addCosmeticTier(pools.get(4), YuleRarity.UNIQUE);

        // Common: everyday food and basic crafting materials.
        List<LootEntry> common = pools.get(0);
        addResource(common, Items.cookie, 0, 4, 8, 10);
        addResource(common, Items.snowball, 0, 6, 12, 10);
        addResource(common, Items.apple, 0, 2, 4, 8);
        addResource(common, Items.paper, 0, 4, 8, 7);
        addResource(common, Items.string, 0, 4, 8, 7);
        addResource(common, Items.wheat, 0, 2, 6, 7);
        addResource(common, Items.sugar, 0, 2, 6, 7);
        addResource(common, Items.stick, 0, 4, 8, 5);
        addResource(common, Items.gold_nugget, 0, 2, 4, 5);
        addResource(common, Items.coal, 0, 2, 4, 4);
        addResource(common, ModItems.naughtyCoal, 0, 1, 2, 6);

        // Uncommon: iron, redstone, glowstone, bottles and a few festive extras.
        List<LootEntry> uncommon = pools.get(1);
        addResource(uncommon, Items.iron_ingot, 0, 1, 3, 10);
        addResource(uncommon, Items.redstone, 0, 4, 8, 8);
        addResource(uncommon, Items.glowstone_dust, 0, 3, 6, 8);
        addResource(uncommon, Items.experience_bottle, 0, 2, 5, 6);
        addResource(uncommon, Items.quartz, 0, 2, 4, 6);
        addResource(uncommon, Items.gunpowder, 0, 2, 4, 5);
        addResource(uncommon, Items.slime_ball, 0, 1, 3, 5);
        addResource(uncommon, ModItems.magicMandarin, 0, 1, 3, 7);

        // Rare: precious metals, gems, pearls and blaze rods.
        List<LootEntry> rare = pools.get(2);
        addResource(rare, Items.gold_ingot, 0, 1, 3, 10);
        addResource(rare, Items.diamond, 0, 1, 2, 6);
        addResource(rare, Items.emerald, 0, 1, 3, 7);
        addResource(rare, Items.ender_pearl, 0, 1, 2, 6);
        addResource(rare, Items.blaze_rod, 0, 1, 2, 5);
        addResource(rare, Items.golden_apple, 0, 1, 1, 3);

        // Super Rare: high-value gems, enchanted apples, ghast tears and experience.
        List<LootEntry> superRare = pools.get(3);
        addResource(superRare, Items.diamond, 0, 2, 4, 8);
        addResource(superRare, Items.emerald, 0, 3, 6, 8);
        addResource(superRare, Items.golden_apple, 1, 1, 1, 2);
        addResource(superRare, Items.ghast_tear, 0, 2, 4, 5);
        addResource(superRare, Items.experience_bottle, 0, 12, 20, 5);
        addResource(superRare, Item.getItemFromBlock(Blocks.diamond_block), 0, 1, 1, 1);

        // Unique: trophy materials, enchanted apples, emerald blocks and experience.
        List<LootEntry> unique = pools.get(4);
        addResource(unique, Items.golden_apple, 1, 1, 2, 3);
        addResource(unique, Item.getItemFromBlock(Blocks.diamond_block), 0, 1, 2, 2);
        addResource(unique, Item.getItemFromBlock(Blocks.emerald_block), 0, 2, 4, 3);
        addResource(unique, Items.experience_bottle, 0, 24, 40, 4);
        return pools;
    }

    private static void addCosmeticTier(List<LootEntry> pool, YuleRarity rarity) {
        pool.add(new OrnamentEntry(YuleHangingCategory.BAUBLE, rarity, 8));
        pool.add(new OrnamentEntry(YuleHangingCategory.GARLAND, rarity, 8));
        pool.add(new OrnamentEntry(YuleHangingCategory.TINSEL, rarity, 8));
        pool.add(new OrnamentEntry(YuleHangingCategory.TOPPER, rarity, 8));
        pool.add(new AuraEntry(rarity, 5));
        pool.add(new PaintEntry(rarity, 6));
        pool.add(new TrunkPaintEntry(rarity, 6));
        pool.add(new StandEntry(rarity, 4));
    }

    private static void addResource(List<LootEntry> pool, Item item, int damage, int minCount, int maxCount,
        int weight) {
        pool.add(new ResourceEntry(item, damage, minCount, maxCount, weight));
    }

    public static int getEffectiveGiftLevel(int moodLevel, boolean fortune) {
        int level = Math.max(1, Math.min(MAX_LEVEL, moodLevel));
        if (fortune) {
            level = Math.min(MAX_LEVEL, level + 1);
        }
        return level;
    }

    public static int[] getChances(Source source, int moodLevel) {
        int level = Math.max(1, Math.min(MAX_LEVEL, moodLevel));
        int[][] table = source == Source.GIFT ? GIFT_CHANCES : MAILBOX_CHANCES;
        int[] row = table[level - 1];
        int[] result = new int[TIERS];
        boolean[] allowed = new boolean[TIERS];
        int sum = 0;
        for (int i = 0; i < TIERS; i++) {
            allowed[i] = YuleMailboxRarity.byIndex(i)
                .isUnlocked(level);
            if (allowed[i]) {
                result[i] = row[i];
                sum += result[i];
            }
        }
        if (sum == 100) {
            return result;
        }
        if (sum <= 0) {
            result[0] = 100;
            return result;
        }
        // A custom config moved unlock thresholds: proportionally scale the active tiers back to 100%.
        int remaining = 100;
        double[] fractions = new double[TIERS];
        for (int i = 0; i < TIERS; i++) {
            if (!allowed[i]) {
                continue;
            }
            double exact = result[i] * 100.0D / (double) sum;
            int floor = (int) Math.floor(exact);
            result[i] = floor;
            remaining -= floor;
            fractions[i] = exact - floor;
        }
        while (remaining > 0) {
            int best = -1;
            double bestFraction = -1.0D;
            for (int i = 0; i < TIERS; i++) {
                if (allowed[i] && fractions[i] > bestFraction) {
                    best = i;
                    bestFraction = fractions[i];
                }
            }
            if (best < 0) {
                break;
            }
            result[best]++;
            fractions[best] = -1.0D;
            remaining--;
        }
        return result;
    }

    public static int getChance(Source source, int moodLevel, YuleMailboxRarity rarity) {
        int[] chances = getChances(source, moodLevel);
        return rarity == null ? 0 : chances[rarity.ordinal()];
    }

    public static YuleMailboxRarity getMaxGiftRarity(int moodLevel, boolean fortune) {
        int level = getEffectiveGiftLevel(moodLevel, fortune);
        YuleMailboxRarity best = YuleMailboxRarity.COMMON;
        for (YuleMailboxRarity rarity : YuleMailboxRarity.values()) {
            if (rarity.isUnlocked(level)) {
                best = rarity;
            }
        }
        return best;
    }

    public static YuleMailboxRarity rollRarity(Random rand, Source source, int moodLevel) {
        int[] chances = getChances(source, moodLevel);
        int roll = rand.nextInt(100);
        int cumulative = 0;
        for (int i = 0; i < TIERS; i++) {
            cumulative += chances[i];
            if (roll < cumulative) {
                return YuleMailboxRarity.byIndex(i);
            }
        }
        return YuleMailboxRarity.COMMON;
    }

    public static YuleMailboxRarity rollMailboxRarity(Random rand, int moodLevel) {
        return rollRarity(rand, Source.MAILBOX, moodLevel);
    }

    public static YuleMailboxRarity rollGiftRarity(Random rand, int moodLevel, boolean fortune) {
        return rollRarity(rand, Source.GIFT, getEffectiveGiftLevel(moodLevel, fortune));
    }

    /** Weighted single reward roll from the tier's pool (ornaments, cosmetics or resources). */
    public static ItemStack roll(Random rand, YuleMailboxRarity rarity) {
        YuleMailboxRarity safe = rarity == null ? YuleMailboxRarity.COMMON : rarity;
        List<LootEntry> pool = POOLS.get(safe.ordinal());
        int total = 0;
        for (LootEntry entry : pool) {
            total += entry.weight;
        }
        int roll = rand.nextInt(Math.max(1, total));
        for (LootEntry entry : pool) {
            if (roll < entry.weight) {
                ItemStack stack = entry.create(rand);
                if (stack != null) {
                    return stack;
                }
            }
            roll -= entry.weight;
        }
        return new ItemStack(Items.snowball, 1);
    }

    /** Localized reward name with an " xN" suffix when the stack contains more than one item. */
    public static String displayNameWithCount(ItemStack stack) {
        if (stack == null) {
            return "";
        }
        String name = stack.getDisplayName();
        return stack.stackSize > 1 ? name + " x" + stack.stackSize : name;
    }

    /** Localized list of cosmetic/content drops for the given rarity tier. */
    public static List<String> describeCosmetics(YuleMailboxRarity rarity) {
        YuleMailboxRarity safe = rarity == null ? YuleMailboxRarity.COMMON : rarity;
        LinkedHashSet<String> descriptions = new LinkedHashSet<String>();
        for (LootEntry entry : POOLS.get(safe.ordinal())) {
            if (entry instanceof ResourceEntry) {
                continue;
            }
            String text = entry.describe();
            if (text != null && !text.isEmpty()) {
                descriptions.add(text);
            }
        }
        return new ArrayList<String>(descriptions);
    }

    /** Localized list of resource drops for the given rarity tier. */
    public static List<String> describeResources(YuleMailboxRarity rarity) {
        YuleMailboxRarity safe = rarity == null ? YuleMailboxRarity.COMMON : rarity;
        LinkedHashSet<String> descriptions = new LinkedHashSet<String>();
        for (LootEntry entry : POOLS.get(safe.ordinal())) {
            if (!(entry instanceof ResourceEntry)) {
                continue;
            }
            String text = entry.describe();
            if (text != null && !text.isEmpty()) {
                descriptions.add(text);
            }
        }
        return new ArrayList<String>(descriptions);
    }

    /** Returns true when at least one loot entry of the given rarity covers the supplied item stack. */
    public static boolean canDrop(YuleRarity rarity, ItemStack stack) {
        YuleMailboxRarity tier = YuleMailboxRarity.fromRarity(rarity);
        for (LootEntry entry : POOLS.get(tier.ordinal())) {
            if (entry.covers(stack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Self-audit used on startup: validates chance tables, non-empty pools, reward typing and coverage of every
     * rarity-tiered item at its concrete rarity. Independent of custom unlock thresholds so user config stays valid.
     */
    public static List<String> auditPools() {
        List<String> errors = new ArrayList<String>();
        for (int level = 1; level <= MAX_LEVEL; level++) {
            int[] mailbox = MAILBOX_CHANCES[level - 1];
            int[] gift = GIFT_CHANCES[level - 1];
            int sumMail = 0;
            int sumGift = 0;
            for (int i = 0; i < TIERS; i++) {
                sumMail += mailbox[i];
                sumGift += gift[i];
                YuleMailboxRarity tier = YuleMailboxRarity.byIndex(i);
                if (mailbox[i] < 0 || gift[i] < 0) {
                    errors.add("negative chance for " + tier + " at level " + level);
                }
                if (i == 0 && (mailbox[i] <= 0 || gift[i] <= 0)) {
                    errors.add("common tier must always have a chance at level " + level);
                }
                if (level == MAX_LEVEL && (mailbox[i] <= 0 || gift[i] <= 0)) {
                    errors.add("tier " + tier + " has no chance at max level");
                }
                if (i > 0 && mailbox[i] < gift[i]) {
                    errors.add("mailbox chance below gift chance for " + tier + " at level " + level);
                }
            }
            if (sumMail != 100) {
                errors.add("mailbox chances sum " + sumMail + " at level " + level);
            }
            if (sumGift != 100) {
                errors.add("gift chances sum " + sumGift + " at level " + level);
            }
            int[] activeMail = getChances(Source.MAILBOX, level);
            int[] activeGift = getChances(Source.GIFT, level);
            int activeMailSum = 0;
            int activeGiftSum = 0;
            for (int i = 0; i < TIERS; i++) {
                activeMailSum += activeMail[i];
                activeGiftSum += activeGift[i];
                if (activeMail[i] < 0 || activeGift[i] < 0) {
                    errors.add("rescaled chances negative at level " + level);
                }
            }
            if (activeMailSum != 100) {
                errors.add("active mailbox chance sum " + activeMailSum + " at level " + level);
            }
            if (activeGiftSum != 100) {
                errors.add("active gift chance sum " + activeGiftSum + " at level " + level);
            }
        }
        Random rand = new Random(12345L);
        for (YuleMailboxRarity tier : YuleMailboxRarity.values()) {
            List<LootEntry> pool = POOLS.get(tier.ordinal());
            if (pool.isEmpty()) {
                errors.add("empty loot pool for " + tier);
                continue;
            }
            boolean ornaments = false;
            boolean auras = false;
            boolean paints = false;
            boolean trunkPaints = false;
            boolean stands = false;
            boolean resources = false;
            for (LootEntry entry : pool) {
                if (entry.weight <= 0) {
                    errors.add("non-positive loot weight in " + tier);
                }
                if (entry.create(rand) == null) {
                    errors.add("loot entry creates null stack in " + tier);
                }
                if (entry instanceof ResourceEntry) {
                    ResourceEntry resource = (ResourceEntry) entry;
                    if (resource.sample.getItem() == ModItems.frozenStar) {
                        errors.add("frozen star must not appear in loot pool " + tier);
                    }
                    if (resource.sample.getItem() == Items.nether_star) {
                        errors.add("nether star must not appear in loot pool " + tier);
                    }
                }
                ornaments |= entry instanceof OrnamentEntry;
                auras |= entry instanceof AuraEntry;
                paints |= entry instanceof PaintEntry;
                trunkPaints |= entry instanceof TrunkPaintEntry;
                stands |= entry instanceof StandEntry;
                resources |= entry instanceof ResourceEntry;
            }
            if (!ornaments) {
                errors.add("ornament drop missing from " + tier);
            }
            if (!auras) {
                errors.add("aura drop missing from " + tier);
            }
            if (!paints) {
                errors.add("foliage paint drop missing from " + tier);
            }
            if (!trunkPaints) {
                errors.add("trunk paint drop missing from " + tier);
            }
            if (!stands) {
                errors.add("stand drop missing from " + tier);
            }
            if (!resources) {
                errors.add("resource drop missing from " + tier);
            }
        }
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            for (YuleHangingVariant variant : YuleHangingRegistry.getVariants(category)) {
                ItemStack sample = new ItemStack(YuleHangingRegistry.getItem(category), 1, variant.getMeta());
                if (!canDrop(variant.getRarity(), sample)) {
                    errors.add("ornament cannot drop in rarity " + variant.getRarity() + ": " + variant.getId());
                }
            }
        }
        for (YulePaintRegistry.Variant variant : YulePaintRegistry.getVariants()) {
            if (!canDrop(variant.getRarity(), new ItemStack(ModItems.yulePaint, 1, variant.getMeta()))) {
                errors.add("foliage paint cannot drop: " + variant.getId());
            }
        }
        for (YuleTrunkPaintRegistry.Variant variant : YuleTrunkPaintRegistry.getVariants()) {
            if (!canDrop(variant.getRarity(), new ItemStack(ModItems.yuleTrunkPaint, 1, variant.getMeta()))) {
                errors.add("trunk paint cannot drop: " + variant.getId());
            }
        }
        for (YuleStandRegistry.Variant variant : YuleStandRegistry.getVariants()) {
            if (!canDrop(variant.getRarity(), new ItemStack(ModItems.yuleStand, 1, variant.getMeta()))) {
                errors.add("stand cannot drop: " + variant.getId());
            }
        }
        for (YuleAuraRegistry.Variant variant : YuleAuraRegistry.getVariants()) {
            if (!canDrop(variant.getRarity(), new ItemStack(ModItems.yuleAura, 1, variant.getMeta()))) {
                errors.add("aura cannot drop: " + variant.getId());
            }
        }
        return errors;
    }
}
