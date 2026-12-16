package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;
import com.marrybye.thaumicyule.common.game.YuleOrnamentAnimation;

/** Metadata item family for ornaments, garlands, tinsel and toppers hung on the Thaum-Yolka. */
public class ItemYuleHanging extends Item {

    private final YuleHangingCategory category;
    private IIcon[] icons;

    public ItemYuleHanging(YuleHangingCategory category) {
        this.category = category;
        setUnlocalizedName(category.getItemName());
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(ModCreativeTabs.TAB);
    }

    public YuleHangingCategory getCategory() {
        return category;
    }

    @Override
    public void registerIcons(IIconRegister register) {
        List<YuleHangingVariant> variants = YuleHangingRegistry.getVariants(category);
        icons = new IIcon[variants.size()];
        for (int i = 0; i < variants.size(); i++) {
            icons[i] = register.registerIcon(
                "thaumicyule:" + variants.get(i)
                    .getIconName());
        }
    }

    @Override
    public IIcon getIconFromDamage(int meta) {
        if (icons == null || icons.length == 0) {
            return null;
        }
        int safe = Math.max(0, Math.min(icons.length - 1, meta));
        return icons[safe];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = Math.max(0, Math.min(YuleHangingRegistry.getVariantCount(category) - 1, stack.getItemDamage()));
        return super.getUnlocalizedName() + "." + meta;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
        if (variant == null) {
            return super.getItemStackDisplayName(stack);
        }
        return StatCollector.translateToLocalFormatted(
            variant.getDisplayNameKey(),
            variant.getRarity()
                .getLocalizedName(),
            variant.getColorName(),
            String.valueOf(variant.getLevel()));
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < YuleHangingRegistry.getVariantCount(category); i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
        if (variant == null) {
            return;
        }
        tooltip.add(
            variant.getRarity()
                .getColor()
                + StatCollector.translateToLocalFormatted(
                    "tooltip.thaumicyule.rarity",
                    variant.getRarity()
                        .getLocalizedName()));
        tooltip.add(
            "\u00A77"
                + StatCollector.translateToLocalFormatted("tooltip.thaumicyule.hanging.level", variant.getLevel()));
        tooltip.add(
            "\u00A7b"
                + StatCollector.translateToLocalFormatted("tooltip.thaumicyule.points", variant.getBaseMoodPoints()));
        tooltip.add(
            "\u00A7b" + StatCollector.translateToLocalFormatted(
                "tooltip.thaumicyule.hanging.native",
                variant.getLevel(),
                variant.getNativeMoodPoints()));
        tooltip.add(
            "\u00A7e" + StatCollector.translateToLocalFormatted(
                "tooltip.thaumicyule.hanging.property",
                StatCollector.translateToLocal(variant.getPropertyKey())));
        YuleOrnamentAnimation animation = variant.getAnimation();
        if (animation != YuleOrnamentAnimation.NONE) {
            tooltip.add(
                "\u00A7d" + StatCollector
                    .translateToLocalFormatted("tooltip.thaumicyule.hanging.animation", animation.getLocalizedName()));
        }
        if (variant.isEmissive()) {
            tooltip.add("\u00A7e" + StatCollector.translateToLocal("tooltip.thaumicyule.hanging.glows"));
        }
    }
}
