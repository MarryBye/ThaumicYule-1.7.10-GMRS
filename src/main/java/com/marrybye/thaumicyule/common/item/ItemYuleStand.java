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
import com.marrybye.thaumicyule.common.game.YuleStandRegistry;

/** Metadata item family for stands placed in the Thaum-Yolka stand slot. */
public class ItemYuleStand extends Item {

    private IIcon[] icons;

    public ItemYuleStand() {
        setUnlocalizedName("yule_stand");
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[YuleStandRegistry.getCount()];
        for (int i = 0; i < icons.length; i++) {
            icons[i] = register.registerIcon(
                "thaumicyule:" + YuleStandRegistry.byMeta(i)
                    .getIconName());
        }
    }

    @Override
    public IIcon getIconFromDamage(int meta) {
        if (icons == null || icons.length == 0) {
            return null;
        }
        return icons[Math.max(0, Math.min(icons.length - 1, meta))];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = Math.max(0, Math.min(YuleStandRegistry.getCount() - 1, stack.getItemDamage()));
        return super.getUnlocalizedName() + "." + meta;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < YuleStandRegistry.getCount(); i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        YuleStandRegistry.Variant variant = YuleStandRegistry.byItemStack(stack);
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
            "\u00A7e" + StatCollector.translateToLocalFormatted(
                "tooltip.thaumicyule.stand.property",
                StatCollector.translateToLocal(variant.getPropertyKey())));
        if (variant.isUnique()) {
            tooltip.add("\u00A7d" + StatCollector.translateToLocal("tooltip.thaumicyule.stand.animated"));
        }
        tooltip.add("\u00A77" + StatCollector.translateToLocal("tooltip.thaumicyule.stand"));
    }
}
