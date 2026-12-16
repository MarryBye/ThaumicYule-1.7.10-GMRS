package com.marrybye.thaumicyule.client.nei;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;
import com.marrybye.thaumicyule.common.game.YuleOrnamentCrafting;
import com.marrybye.thaumicyule.common.game.YuleRarity;

import codechicken.nei.recipe.ShapelessRecipeHandler;

/**
 * NEI display for the custom ornament rarity upgrade recipe: any 4 ornaments of the previous rarity plus a
 * category/style resource produce the next rarity while keeping the highest native level among the inputs.
 */
public class YuleOrnamentRecipeHandler extends ShapelessRecipeHandler {

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("nei.thaumicyule.ornamentUpgrade");
    }

    private static List<YuleOrnamentCrafting.UpgradeRecipe> upgradeRecipes() {
        List<YuleOrnamentCrafting.UpgradeRecipe> result = new ArrayList<YuleOrnamentCrafting.UpgradeRecipe>();
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            for (int style = 0; style < YuleOrnamentCrafting.STYLES; style++) {
                result.add(
                    new YuleOrnamentCrafting.UpgradeRecipe(YuleRarity.COMMON, YuleRarity.UNCOMMON, category, style));
                result
                    .add(new YuleOrnamentCrafting.UpgradeRecipe(YuleRarity.UNCOMMON, YuleRarity.RARE, category, style));
            }
        }
        return result;
    }

    private static List<ItemStack> sampleInputs(YuleOrnamentCrafting.UpgradeRecipe recipe, YuleRarity previousRarity,
        int level, ItemStack resource) {
        List<ItemStack> inputs = new ArrayList<ItemStack>();
        ItemStack high = YuleOrnamentCrafting.ornamentStack(YuleHangingCategory.BAUBLE, previousRarity, level, 0);
        ItemStack low = YuleOrnamentCrafting.ornamentStack(YuleHangingCategory.BAUBLE, previousRarity, 1, 0);
        inputs.add(high);
        for (int i = 0; i < 3; i++) {
            inputs.add(low.copy());
        }
        inputs.add(resource.copy());
        return inputs;
    }

    private static ItemStack single(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        ItemStack copy = stack.copy();
        copy.stackSize = 1;
        return copy;
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(result);
        if (variant == null) {
            return;
        }
        if (variant.getRarity() != YuleRarity.UNCOMMON && variant.getRarity() != YuleRarity.RARE) {
            return;
        }
        for (YuleOrnamentCrafting.UpgradeRecipe recipe : upgradeRecipes()) {
            if (recipe.getCategory() != variant.getCategory() || recipe.getTargetRarity() != variant.getRarity()
                || recipe.getStyle() != variant.getStyle()) {
                continue;
            }
            ItemStack output = YuleOrnamentCrafting
                .ornamentStack(variant.getCategory(), variant.getRarity(), variant.getLevel(), variant.getStyle());
            List<ItemStack> inputs = sampleInputs(
                recipe,
                recipe.getPreviousRarity(),
                variant.getLevel(),
                recipe.getResource());
            arecipes.add(new CachedShapelessRecipe(inputs, output));
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (ingredient == null) {
            return;
        }
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(ingredient);
        if (variant != null) {
            YuleRarity previous = variant.getRarity();
            if (previous != YuleRarity.COMMON && previous != YuleRarity.UNCOMMON) {
                return;
            }
            YuleRarity target = previous == YuleRarity.COMMON ? YuleRarity.UNCOMMON : YuleRarity.RARE;
            int level = Math.max(1, variant.getLevel());
            for (YuleOrnamentCrafting.UpgradeRecipe recipe : upgradeRecipes()) {
                if (recipe.getPreviousRarity() != previous || recipe.getTargetRarity() != target) {
                    continue;
                }
                List<ItemStack> inputs = new ArrayList<ItemStack>();
                inputs.add(single(ingredient));
                ItemStack filler = YuleOrnamentCrafting.ornamentStack(YuleHangingCategory.BAUBLE, previous, 1, 0);
                for (int i = 0; i < 3; i++) {
                    inputs.add(filler.copy());
                }
                inputs.add(recipe.getResource());
                ItemStack output = recipe.createResult(level);
                arecipes.add(new CachedShapelessRecipe(inputs, output));
            }
            return;
        }
        for (YuleOrnamentCrafting.UpgradeRecipe recipe : upgradeRecipes()) {
            ItemStack resource = recipe.getResource();
            if (resource == null || ingredient.getItem() != resource.getItem()
                || ingredient.getItemDamage() != resource.getItemDamage()) {
                continue;
            }
            ItemStack singleResource = single(ingredient);
            List<ItemStack> inputs = sampleInputs(recipe, recipe.getPreviousRarity(), 1, singleResource);
            ItemStack output = recipe.createResult(1);
            arecipes.add(new CachedShapelessRecipe(inputs, output));
        }
    }
}
