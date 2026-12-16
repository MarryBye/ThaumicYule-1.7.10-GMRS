package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;

/** Festive dish with a guaranteed magical effect when eaten; can also be placed on the holiday table. */
public class ItemYuleFood extends ItemFood {

    private final String effectKey;
    private String extraTooltipKey;

    public ItemYuleFood(String name, int hunger, float saturation, String effectKey, int potionId, int durationSeconds,
        int amplifier) {
        super(hunger, saturation, false);
        this.effectKey = effectKey;
        setUnlocalizedName(name);
        setTextureName("thaumicyule:" + name);
        setCreativeTab(ModCreativeTabs.TAB);
        if (potionId > 0) {
            setPotionEffect(potionId, durationSeconds, amplifier, 1.0F);
        }
    }

    public String getEffectKey() {
        return effectKey;
    }

    public ItemYuleFood withExtraTooltip(String key) {
        this.extraTooltipKey = key;
        return this;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (effectKey != null) {
            tooltip.add("\u00A77" + StatCollector.translateToLocal(effectKey));
        }
        if (extraTooltipKey != null) {
            tooltip.add("\u00A77" + StatCollector.translateToLocal(extraTooltipKey));
        }
    }
}
