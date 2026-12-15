package com.marrybye.thaumicyule.common.game;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** The three region blessings selectable on the Holiday Planning Table and applied to players in its region. */
public enum YuleBlessing {

    WARMTH("warmth", "gui.thaumicyule.blessing.warmth", "gui.thaumicyule.blessing.warmth.desc"),
    CHEER("cheer", "gui.thaumicyule.blessing.cheer", "gui.thaumicyule.blessing.cheer.desc"),
    HARVEST("harvest", "gui.thaumicyule.blessing.harvest", "gui.thaumicyule.blessing.harvest.desc");

    private final String id;
    private final String nameKey;
    private final String descriptionKey;

    YuleBlessing(String id, String nameKey, String descriptionKey) {
        this.id = id;
        this.nameKey = nameKey;
        this.descriptionKey = descriptionKey;
    }

    public String getId() {
        return id;
    }

    public String getNameKey() {
        return nameKey;
    }

    public String getDescriptionKey() {
        return descriptionKey;
    }

    public static YuleBlessing byIndex(int index) {
        YuleBlessing[] values = values();
        if (index < 0 || index >= values.length) {
            return WARMTH;
        }
        return values[index];
    }

    public void apply(EntityPlayer player, int moodLevel, int durationTicks) {
        int amplifier = moodLevel >= 8 ? 1 : 0;
        switch (this) {
            case WARMTH:
                applyPotion(player, Potion.resistance, durationTicks, amplifier);
                applyPotion(player, Potion.fireResistance, durationTicks, 0);
                break;
            case CHEER:
                applyPotion(player, Potion.moveSpeed, durationTicks, amplifier);
                applyPotion(player, Potion.digSpeed, durationTicks, amplifier);
                break;
            case HARVEST:
                applyPotion(player, Potion.regeneration, durationTicks, 0);
                applyPotion(player, Potion.field_76443_y, Math.min(durationTicks, 200), 0);
                break;
            default:
                break;
        }
    }

    private static void applyPotion(EntityPlayer player, Potion potion, int durationTicks, int amplifier) {
        PotionEffect existing = player.getActivePotionEffect(potion);
        if (existing != null && existing.getDuration() >= durationTicks && existing.getAmplifier() >= amplifier) {
            return;
        }
        player.addPotionEffect(new PotionEffect(potion.id, durationTicks, amplifier, true));
    }
}
