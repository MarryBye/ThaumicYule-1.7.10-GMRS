package com.marrybye.thaumicyule.common.game;

import net.minecraft.world.World;

/** Sound event names, music-box tracks and small playback helper. Audio files are synthesized by tools/audio. */
public final class YuleSounds {

    public static final String MUSIC_BOX_JINGLE = "thaumicyule:music_box.jingle";
    public static final String MUSIC_BOX_DECK = "thaumicyule:music_box.deck";
    public static final String MUSIC_BOX_SILENT = "thaumicyule:music_box.silent";
    public static final String[] MUSIC_BOX_TRACKS = { MUSIC_BOX_JINGLE, MUSIC_BOX_DECK, MUSIC_BOX_SILENT };
    /** Music-box song lengths in ticks (slightly padded for the tail). */
    public static final int[] MUSIC_BOX_DURATION_TICKS = { 580, 670, 1000 };

    public static final String JINGLE_BELLS = "thaumicyule:fx.jingle_bells";
    public static final String SPARKLE = "thaumicyule:fx.sparkle";
    public static final String BELL_RING = "thaumicyule:fx.bell_ring";
    public static final String NUTCRACKER_CLACK = "thaumicyule:fx.nutcracker_clack";
    public static final String SNOW_GLOBE_SHAKE = "thaumicyule:fx.snow_globe_shake";
    public static final String KETTLE_WHISTLE = "thaumicyule:fx.kettle_whistle";
    public static final String MUSIC_BOX_CLICK = "thaumicyule:fx.music_box_click";
    public static final String ORNAMENT_CHIME = "thaumicyule:fx.ornament_chime";
    public static final String TREE_LEVELUP = "thaumicyule:fx.tree_levelup";
    public static final String FESTIVAL_LEVELUP = "thaumicyule:fx.festival_levelup";
    public static final String MAILBOX_OPEN = "thaumicyule:fx.mailbox_open";
    public static final String GIFT_OPEN = "thaumicyule:fx.gift_open";
    public static final String TABLE_READY = "thaumicyule:fx.table_ready";
    public static final String FEAST_BLESSING = "thaumicyule:fx.feast_blessing";
    public static final String WRAP_RUSTLE = "thaumicyule:fx.wrap_rustle";
    public static final String FIRE_STOKE = "thaumicyule:fx.fire_stoke";
    public static final String PLANNER_OPEN = "thaumicyule:fx.planner_open";

    private YuleSounds() {}

    public static int musicBoxSongCount() {
        return MUSIC_BOX_TRACKS.length;
    }

    public static String musicBoxTrack(int index) {
        int safe = Math.max(0, Math.min(MUSIC_BOX_TRACKS.length - 1, index));
        return MUSIC_BOX_TRACKS[safe];
    }

    public static int musicBoxDurationTicks(int index) {
        int safe = Math.max(0, Math.min(MUSIC_BOX_DURATION_TICKS.length - 1, index));
        return MUSIC_BOX_DURATION_TICKS[safe];
    }

    public static void playAt(World world, double x, double y, double z, String name, float volume, float pitch) {
        if (world != null && name != null && !name.isEmpty()) {
            world.playSoundEffect(x, y, z, name, volume, pitch);
        }
    }
}
