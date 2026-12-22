package com.marrybye.thaumicyule.common.game;

/** Block-event animation ids and durations shared by interaction handlers, tile entities and renderers. */
public final class YuleAnim {

    public static final int SWAY = 1;
    public static final int BELL = 3;
    public static final int CHOMP = 4;
    public static final int DANCE = 5;
    public static final int SHAKE = 6;
    public static final int MUSIC_BOX = 10;

    public static final int TABLE_FEAST = 16;
    /** Param 1 opens a crate/cabinet, 0 closes it. */
    public static final int CABINET_OPEN = 17;
    /** Sent when a music box stops or reaches the end of its selected tune. */
    public static final int MUSIC_BOX_STOP = 18;
    /** Sent when a player-wrapped gift is opened; the client plays the lid-popping unwrap animation. */
    public static final int GIFT_UNWRAP = 19;

    private YuleAnim() {}

    public static int durationTicks(int type, int param) {
        switch (type) {
            case SWAY:
                return 50;
            case BELL:
                return 56;
            case CHOMP:
                return 28;
            case DANCE:
                return 72;
            case SHAKE:
                return 46;
            case MUSIC_BOX:
                return YuleSounds.musicBoxDurationTicks(param);
            case TABLE_FEAST:
                return 58;
            case CABINET_OPEN:
                return 20;
            case MUSIC_BOX_STOP:
                return 1;
            case GIFT_UNWRAP:
                return 24;
            default:
                return 32;
        }
    }
}
