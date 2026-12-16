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
import com.marrybye.thaumicyule.common.game.YuleTreatType;
import com.marrybye.thaumicyule.common.game.YuleTreats;

/** Metadata item family for tree treats: three types x three tiers (9 variants). */
public class ItemYuleTreat extends Item {

    private static final String[] TEXTURES = { "treat_ginger_bell", "treat_star_bun", "treat_log_roll",
        "treat_peppermint", "treat_frost_truffle", "treat_aurora_caramel", "treat_spinning_top",
        "treat_clockwork_snowman", "treat_toy_drum" };

    private IIcon[] icons;

    public ItemYuleTreat() {
        setUnlocalizedName("yule_treat");
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(ModCreativeTabs.TAB);
    }

    public static int getVariantCount() {
        return YuleTreatType.values().length * YuleTreats.TIER_COUNT;
    }

    public static int getMeta(YuleTreatType type, int tierZeroBased) {
        return YuleTreats.getMeta(type, tierZeroBased);
    }

    @Override
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[TEXTURES.length];
        for (int i = 0; i < TEXTURES.length; i++) {
            icons[i] = register.registerIcon("thaumicyule:" + TEXTURES[i]);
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
        int meta = Math.max(0, Math.min(getVariantCount() - 1, stack.getItemDamage()));
        return super.getUnlocalizedName() + "." + meta;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < getVariantCount(); i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        int meta = Math.max(0, Math.min(getVariantCount() - 1, stack.getItemDamage()));
        YuleTreatType type = YuleTreats.getType(meta);
        int tier = YuleTreats.getTier(meta);
        String typeName = StatCollector.translateToLocal(type.getNameKey());
        tooltip.add(
            "\u00A77" + StatCollector
                .translateToLocalFormatted("tooltip.thaumicyule.treat.type", typeName, String.valueOf(tier + 1)));
        tooltip.add(
            "\u00A7b" + StatCollector.translateToLocalFormatted(
                "tooltip.thaumicyule.treat.progress",
                YuleTreats.getTierValue(tier),
                typeName));
    }
}
