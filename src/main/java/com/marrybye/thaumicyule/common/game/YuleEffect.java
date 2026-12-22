package com.marrybye.thaumicyule.common.game;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/**
 * Vanilla beneficial potion effects selectable on the Holiday Planning Table. Effects unlock as the mood level rises,
 * the number of active effects and total effect points grow with the mood level, and each point spent raises an
 * effect's amplifier by one (display level 1..4).
 */
public enum YuleEffect {

    MOVE_SPEED(0, 3, "speed", Potion.moveSpeed),
    HASTE(1, 3, "haste", Potion.digSpeed),
    NIGHT_VISION(2, 3, "night_vision", Potion.nightVision),
    REGENERATION(3, 4, "regeneration", Potion.regeneration),
    FIRE_RESISTANCE(4, 4, "fire_resistance", Potion.fireResistance),
    RESISTANCE(5, 5, "resistance", Potion.resistance),
    JUMP_BOOST(6, 5, "jump_boost", Potion.jump),
    WATER_BREATHING(7, 5, "water_breathing", Potion.waterBreathing),
    ABSORPTION(8, 6, "absorption", Potion.field_76444_x),
    HEALTH_BOOST(9, 6, "health_boost", Potion.field_76434_w),
    STRENGTH(10, 7, "strength", Potion.damageBoost),
    INVISIBILITY(11, 8, "invisibility", Potion.invisibility);

    public static final int MAX_LEVEL = 4;

    private final int index;
    private final int unlockLevel;
    private final String id;
    private final Potion potion;

    YuleEffect(int index, int unlockLevel, String id, Potion potion) {
        this.index = index;
        this.unlockLevel = unlockLevel;
        this.id = id;
        this.potion = potion;
    }

    public int getIndex() {
        return index;
    }

    public int getBit() {
        return 1 << index;
    }

    public int getUnlockLevel() {
        return unlockLevel;
    }

    public String getId() {
        return id;
    }

    public boolean isUnlocked(int moodLevel) {
        return moodLevel >= unlockLevel;
    }

    public String getNameKey() {
        return "gui.thaumicyule.effect." + id + ".name";
    }

    public String getDescriptionKey() {
        return "gui.thaumicyule.effect." + id + ".desc";
    }

    /** Effect points available for investment at a mood level (0-2: none, 3: 1, 5: 3, 10: 8). */
    public static int getTotalPoints(int moodLevel) {
        return Math.max(0, moodLevel - 2);
    }

    /** Base number of active effects allowed at a mood level, before planner passives such as Focus. */
    public static int getBaseMaxSelected(int moodLevel) {
        if (moodLevel >= 9) {
            return 5;
        }
        if (moodLevel >= 7) {
            return 4;
        }
        if (moodLevel >= 5) {
            return 3;
        }
        if (moodLevel >= 3) {
            return 1;
        }
        return 0;
    }

    public static YuleEffect byIndex(int index) {
        YuleEffect[] values = values();
        if (index < 0 || index >= values.length) {
            return null;
        }
        return values[index];
    }

    /** Night vision fades in and out below ten seconds, so it needs a longer reserve than the other effects. */
    private static final int NIGHT_VISION_MIN_TICKS = 260;
    /** Absorption hearts come back once per this period instead of on every refresh. */
    private static final int ABSORPTION_TICKS = 1200;

    /** Keeps the effect running on a player inside the region; called every refresh interval. */
    public void apply(EntityPlayer player, int amplifier, int durationTicks) {
        int safeAmplifier = Math.max(0, Math.min(MAX_LEVEL - 1, amplifier));
        int duration = durationTicks;
        if (this == NIGHT_VISION) {
            duration = Math.max(duration, NIGHT_VISION_MIN_TICKS);
        } else if (this == ABSORPTION) {
            duration = ABSORPTION_TICKS;
        }
        PotionEffect existing = player.getActivePotionEffect(potion);
        if (existing == null || existing.getAmplifier() < safeAmplifier) {
            player.addPotionEffect(new PotionEffect(potion.id, duration, safeAmplifier, true));
            return;
        }
        if (this == ABSORPTION || existing.getAmplifier() > safeAmplifier || existing.getDuration() >= duration) {
            return;
        }
        // Extending in place keeps attribute-based effects: addPotionEffect would remove and re-apply them, which
        // drops the extra Health Boost hearts.
        existing.combine(new PotionEffect(potion.id, duration, safeAmplifier, existing.getIsAmbient()));
        if (player instanceof EntityPlayerMP && ((EntityPlayerMP) player).playerNetServerHandler != null) {
            ((EntityPlayerMP) player).playerNetServerHandler
                .sendPacket(new S1DPacketEntityEffect(player.getEntityId(), existing));
        }
    }
}
