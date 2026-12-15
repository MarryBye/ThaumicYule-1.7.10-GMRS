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
    public static final float[][] BOUNDS = { { 0.1625F, 0.0F, 0.1625F, 0.8375F, 0.8438F, 0.8375F }, // giant_red_bauble
        { 0.1625F, 0.0F, 0.1625F, 0.8375F, 0.8438F, 0.8375F }, // giant_gold_bauble
        { 0.1625F, 0.0F, 0.1625F, 0.8375F, 0.8438F, 0.8375F }, // giant_blue_bauble
        { 0.1625F, 0.0F, 0.1625F, 0.8375F, 0.8438F, 0.8375F }, // giant_green_bauble
        { 0.0938F, 0.0F, 0.0938F, 0.9063F, 0.6143F, 0.9063F }, // red_bells
        { 0.0938F, 0.0F, 0.0938F, 0.9063F, 0.6143F, 0.9063F }, // gold_bells
        { 0.0938F, 0.0F, 0.0938F, 0.9063F, 0.6143F, 0.9063F }, // silver_bells
        { 0.0938F, 0.0F, 0.0938F, 0.9063F, 0.6143F, 0.9063F }, // green_bells
        { 0.2344F, 0.0F, 0.33F, 0.7656F, 1.0F, 0.6594F }, // nutcracker
        { 0.175F, 0.0F, 0.0734F, 0.825F, 0.8125F, 0.9266F }, // holiday_elf
        { 0.0922F, 0.0F, 0.0922F, 0.9078F, 0.6253F, 0.9078F }, // milk_and_cookies
        { 0.0406F, 0.0F, 0.125F, 0.9594F, 0.629F, 0.875F }, // log_cake
        { 0.0712F, 0.0F, 0.0043F, 0.9287F, 0.7188F, 0.9605F }, // christmas_ham
        { 0.0531F, 0.0F, 0.0531F, 0.9469F, 0.6543F, 0.9469F }, // christmas_pudding
        { 0.04F, 0.0F, 0.04F, 0.96F, 0.9787F, 0.96F }, // gift_station
        { 0.0399F, 0.0F, 0.0206F, 0.9601F, 0.9063F, 0.9794F }, // music_box
    };

    private static final int[] LIGHT = new int[NAMES.length];

    public BlockYuleDecorFestive() {
        super("yule_decor_festive", NAMES, MODELS, BOUNDS, LIGHT, "decor_");
    }
}
