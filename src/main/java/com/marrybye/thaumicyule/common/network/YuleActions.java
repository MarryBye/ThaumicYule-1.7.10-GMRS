package com.marrybye.thaumicyule.common.network;

/** Action ids carried by {@link YuleActionMessage}. */
public final class YuleActions {

    public static final int TOGGLE_EFFECT = 0;
    public static final int EFFECT_LEVEL_UP = 1;
    public static final int EFFECT_LEVEL_DOWN = 2;
    public static final int TOGGLE_PASSIVE = 3;
    public static final int TREE_EVOLVE = 4;
    public static final int CLAIM_MAILBOX = 5;
    public static final int TABLE_EAT = 6;
    /** Delivers one portion of the dish index carried in the action value from the player's inventory. */
    public static final int TABLE_DELIVER = 7;
    public static final int TOGGLE_PRIVATE = 8;
    public static final int TOGGLE_ACCESS = 9;
    public static final int MUSIC_BOX_SELECT = 10;
    public static final int MUSIC_BOX_PLAY = 11;
    public static final int MUSIC_BOX_STOP = 12;
    public static final int GIFT_WRAP = 13;

    private YuleActions() {}
}
