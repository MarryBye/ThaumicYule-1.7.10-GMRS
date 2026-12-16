package com.marrybye.thaumicyule.common.game;

import net.minecraft.world.World;

/** Sound event names, music-box tracks and small playback helper. Audio files are synthesized by tools/audio. */
public final class YuleSounds {

    public static final String MUSIC_BOX_JINGLE = "thaumicyule:music_box.jingle";
    public static final String MUSIC_BOX_DECK = "thaumicyule:music_box.deck";
    public static final String MUSIC_BOX_SILENT = "thaumicyule:music_box.silent";
    public static final String MUSIC_BOX_WEWISH = "thaumicyule:music_box.wewish";
    public static final String MUSIC_BOX_TANNENBAUM = "thaumicyule:music_box.tannenbaum";
    public static final String MUSIC_BOX_JOY = "thaumicyule:music_box.joy";
    public static final String MUSIC_BOX_AULD = "thaumicyule:music_box.auld";
    public static final String MUSIC_BOX_ELOCHKA = "thaumicyule:music_box.elochka";
    public static final String MUSIC_BOX_CAROL = "thaumicyule:music_box.carol";
    public static final String MUSIC_BOX_JOLLY = "thaumicyule:music_box.jolly";
    public static final String MUSIC_BOX_OCOME = "thaumicyule:music_box.ocome";
    public static final String MUSIC_BOX_HERALD = "thaumicyule:music_box.herald";
    public static final String[] MUSIC_BOX_TRACKS = { MUSIC_BOX_JINGLE, MUSIC_BOX_DECK, MUSIC_BOX_SILENT,
        MUSIC_BOX_WEWISH, MUSIC_BOX_TANNENBAUM, MUSIC_BOX_JOY, MUSIC_BOX_AULD, MUSIC_BOX_ELOCHKA, MUSIC_BOX_CAROL,
        MUSIC_BOX_JOLLY, MUSIC_BOX_OCOME, MUSIC_BOX_HERALD };
    /** Music-box song lengths in ticks (slightly padded for the tail). */
    public static final int[] MUSIC_BOX_DURATION_TICKS = { 580, 670, 1000, 396, 372, 460, 929, 895, 622, 684, 832,
        879 };
    public static final String[] MUSIC_BOX_SONG_KEYS = { "gui.thaumicyule.musicbox.song.jingle",
        "gui.thaumicyule.musicbox.song.deck", "gui.thaumicyule.musicbox.song.silent",
        "gui.thaumicyule.musicbox.song.wewish", "gui.thaumicyule.musicbox.song.tannenbaum",
        "gui.thaumicyule.musicbox.song.joy", "gui.thaumicyule.musicbox.song.auld",
        "gui.thaumicyule.musicbox.song.elochka", "gui.thaumicyule.musicbox.song.carol",
        "gui.thaumicyule.musicbox.song.jolly", "gui.thaumicyule.musicbox.song.ocome",
        "gui.thaumicyule.musicbox.song.herald" };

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
    /** Shared opening sound played by every holiday screen (tree, mailbox, table, almanac, planner). */
    public static final String GUI_OPEN = PLANNER_OPEN;
    public static final String LEAF_RUSTLE = "thaumicyule:fx.leaf_rustle";
    public static final String CLOTH_RUSTLE = "thaumicyule:fx.cloth_rustle";
    public static final String CANDY_TAP = "thaumicyule:fx.candy_tap";
    public static final String COOKIE_CRUNCH = "thaumicyule:fx.cookie_crunch";
    public static final String SLEIGH_BELL = "thaumicyule:fx.sleigh_bell";
    public static final String FROST_PUFF = "thaumicyule:fx.frost_puff";
    public static final String GLASS_CHIME = "thaumicyule:fx.glass_chime";
    public static final String METAL_CLINK = "thaumicyule:fx.metal_clink";
    public static final String CANDLE_WHOOSH = "thaumicyule:fx.candle_whoosh";
    public static final String WOOD_CREAK = "thaumicyule:fx.wood_creak";
    public static final String CABINET_OPEN = "thaumicyule:fx.drawer_slide";
    public static final String DOOR_CREAK = "thaumicyule:fx.door_creak";
    public static final String WATER_POUR = "thaumicyule:fx.water_pour";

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
