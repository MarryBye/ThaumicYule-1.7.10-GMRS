package com.marrybye.thaumicyule.common.block;

/** Festive world decorations: giant baubles, bells, a nutcracker, a holiday elf, festive foods and music boxes. */
public final class BlockYuleDecorFestive extends BlockYuleDecor {

    public static final String[] NAMES = { "giant_red_bauble", "giant_gold_bauble", "giant_blue_bauble",
        "giant_green_bauble", "red_bells", "gold_bells", "silver_bells", "green_bells", "nutcracker", "holiday_elf",
        "milk_and_cookies", "log_cake", "christmas_ham", "christmas_pudding", "gift_station", "music_box" };

    public static final String[] MODELS = { "yule_giant_bauble_red", "yule_giant_bauble_gold", "yule_giant_bauble_blue",
        "yule_giant_bauble_green", "yule_bells_red", "yule_bells_gold", "yule_bells_silver", "yule_bells_green",
        "yule_nutcracker", "yule_holiday_elf", "yule_milk_and_cookies", "yule_log_cake", "yule_christmas_ham",
        "yule_christmas_pudding", "yule_gift_station", "yule_music_box" };

    /** Model bounds in block units (minX, minY, minZ, maxX, maxY, maxZ), generated from the baked model bounds. */
    public static final float[][] BOUNDS = { { 0.25F, 0.0F, 0.25F, 0.75F, 0.625F, 0.75F }, // giant_red_bauble
        { 0.25F, 0.0F, 0.25F, 0.75F, 0.625F, 0.75F }, // giant_gold_bauble
        { 0.25F, 0.0F, 0.25F, 0.75F, 0.625F, 0.75F }, // giant_blue_bauble
        { 0.25F, 0.0F, 0.25F, 0.75F, 0.625F, 0.75F }, // giant_green_bauble
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.4725F, 0.8125F }, // red_bells
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.4725F, 0.8125F }, // gold_bells
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.4725F, 0.8125F }, // silver_bells
        { 0.1875F, 0.0F, 0.1875F, 0.8125F, 0.4725F, 0.8125F }, // green_bells
        { 0.3438F, 0.0F, 0.4F, 0.6563F, 1.0F, 0.5938F }, // nutcracker
        { 0.25F, 0.0F, 0.1719F, 0.75F, 0.625F, 0.8281F }, // holiday_elf
        { 0.2188F, 0.0F, 0.2188F, 0.7813F, 0.4313F, 0.7813F }, // milk_and_cookies
        { 0.0625F, 0.0F, 0.1875F, 0.9375F, 0.4493F, 0.8125F }, // log_cake
        { 0.1019F, 0.0F, 0.0043F, 0.8981F, 0.5687F, 0.9605F }, // christmas_ham
        { 0.1563F, 0.0F, 0.1563F, 0.8438F, 0.5033F, 0.8438F }, // christmas_pudding
        { 0.04F, 0.0F, 0.04F, 0.96F, 0.9787F, 0.96F }, // gift_station
        { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F }, // music_box
    };

    private static final int[] LIGHT = new int[NAMES.length];

    public BlockYuleDecorFestive() {
        super("yule_decor_festive", NAMES, MODELS, BOUNDS, LIGHT, "decor_");
    }
}
