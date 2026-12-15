package com.marrybye.thaumicyule;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Single Forge configuration facade for Thaumic Yule. Values are read in preInit and written back by the in-game
 * configuration screen through {@link #save()}.
 */
public final class Config {

    private static final String GENERAL = "general";
    private static final String TREE = "tree";
    private static final String FESTIVAL = "festival";
    private static final String MAILBOX = "mailbox";
    private static final String TABLE = "table";

    public static Configuration configuration;

    // General
    public static boolean enabled = true;
    public static boolean debugLogging = false;

    // Tree
    /** Horizontal and vertical radius around the tree base searched for essentia jars. */
    public static int treeJarRadius = 6;
    /** Ticks between two essentia feeding passes. 20 ticks = one second. */
    public static int treeFeedIntervalTicks = 20;
    /** Ticks between blessing refreshes. */
    public static int treeBlessingRefreshTicks = 40;

    // Holiday mood regions anchored by planning tables
    /** Half-extent of the starting planning-table region (7 = 15x15 blocks). */
    public static int festivalBaseRadius = 7;
    /** Additional region half-extent per holiday mood level (3 => +6 blocks of region diameter per level). */
    public static int festivalRadiusPerLevel = 3;
    /** Ticks between region scans of tables, trees, ornaments, decorations, snow and gifts. */
    public static int festivalRefreshTicks = 100;
    /** Gifts that can exist in a mood region before the mood level bonus. */
    public static int treeBaseGifts = 0;
    /** Extra gift capacity per holiday mood level (3 => three gifts per mood level). */
    public static int treeGiftsPerLevel = 3;
    /** Ticks between attempts to place one more random surface gift at mood level 1. */
    public static int treeGiftIntervalTicks = 3600;
    /** Ticks removed from the gift interval per holiday mood level (faster spawns at high levels). */
    public static int treeGiftIntervalPerLevel = 180;

    // Mailbox
    /** Real-time interval between gifts, in minutes. */
    public static int mailboxIntervalMinutes = 60;
    /** Festival level needed for a rare mailbox gift. */
    public static int mailboxRareFestivalLevel = 3;
    /** Festival level needed for an epic mailbox gift. */
    public static int mailboxEpicFestivalLevel = 5;
    /** Festival level needed for a legendary mailbox gift. */
    public static int mailboxLegendaryFestivalLevel = 7;

    // Table
    /** Duration of the feast blessing in seconds (default 5 minutes). */
    public static int tableBuffDurationSeconds = 300;
    /** Seconds a player has to wait between meals from the same active table (default 30 minutes). */
    public static int tableEatCooldownSeconds = 1800;
    /** Hunger points restored by one serving. */
    public static int tableFeastFood = 8;
    /** Saturation restored by one serving. */
    public static float tableFeastSaturation = 1.0F;

    private Config() {}

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);
        configuration.load();

        enabled = configuration.getBoolean("enabled", GENERAL, enabled, "Master switch for Thaumic Yule.");
        debugLogging = configuration.getBoolean(
            "debugLogging",
            GENERAL,
            debugLogging,
            "Write diagnostic messages to the log (off by default).");

        treeJarRadius = configuration.getInt(
            "jarRadius",
            TREE,
            treeJarRadius,
            2,
            12,
            "Horizontal and vertical radius around the tree base searched for Thaumcraft essentia jars.");
        treeFeedIntervalTicks = configuration
            .getInt("feedIntervalTicks", TREE, treeFeedIntervalTicks, 5, 200, "Ticks between essentia feeding passes.");
        treeBlessingRefreshTicks = configuration.getInt(
            "blessingRefreshTicks",
            TREE,
            treeBlessingRefreshTicks,
            20,
            200,
            "Ticks between blessing refreshes.");

        festivalBaseRadius = configuration.getInt(
            "regionBaseHalfExtent",
            FESTIVAL,
            festivalBaseRadius,
            1,
            24,
            "Half-extent of the starting planning-table region (7 = 15x15 blocks).");
        festivalRadiusPerLevel = configuration.getInt(
            "regionHalfExtentPerLevel",
            FESTIVAL,
            festivalRadiusPerLevel,
            0,
            6,
            "Additional region half-extent per holiday mood level (3 adds 6 blocks of diameter per level).");
        festivalRefreshTicks = configuration
            .getInt("refreshTicks", FESTIVAL, festivalRefreshTicks, 20, 600, "Ticks between mood region scans.");
        treeBaseGifts = configuration
            .getInt("giftCapacityBase", FESTIVAL, treeBaseGifts, 0, 10, "Base gift capacity in a mood region.");
        treeGiftsPerLevel = configuration
            .getInt("giftCapacityPerLevel", FESTIVAL, treeGiftsPerLevel, 0, 6, "Gift capacity per holiday mood level.");
        treeGiftIntervalTicks = configuration.getInt(
            "giftSpawnIntervalTicks",
            FESTIVAL,
            treeGiftIntervalTicks,
            40,
            7200,
            "Ticks between attempts to place a random surface gift at mood level 1.");
        treeGiftIntervalPerLevel = configuration.getInt(
            "giftSpawnReductionPerLevel",
            FESTIVAL,
            treeGiftIntervalPerLevel,
            0,
            600,
            "Ticks removed from the gift interval per holiday mood level.");

        mailboxIntervalMinutes = configuration
            .getInt("intervalMinutes", MAILBOX, mailboxIntervalMinutes, 1, 1440, "Minutes between mailbox gifts.");
        mailboxRareFestivalLevel = configuration.getInt(
            "rareFestivalLevel",
            MAILBOX,
            mailboxRareFestivalLevel,
            1,
            8,
            "Festival level required for a rare mailbox gift.");
        mailboxEpicFestivalLevel = configuration.getInt(
            "epicFestivalLevel",
            MAILBOX,
            mailboxEpicFestivalLevel,
            2,
            9,
            "Festival level required for an epic mailbox gift.");
        mailboxLegendaryFestivalLevel = configuration.getInt(
            "legendaryFestivalLevel",
            MAILBOX,
            mailboxLegendaryFestivalLevel,
            3,
            10,
            "Festival level required for a legendary mailbox gift.");
        sanitizeMailboxThresholds();

        tableBuffDurationSeconds = configuration.getInt(
            "buffDurationSeconds",
            TABLE,
            tableBuffDurationSeconds,
            10,
            7200,
            "Duration of the feast blessing in seconds.");
        tableEatCooldownSeconds = configuration.getInt(
            "eatCooldownSeconds",
            TABLE,
            tableEatCooldownSeconds,
            1,
            86400,
            "Seconds between meals from one active table.");
        tableFeastFood = configuration
            .getInt("feastFood", TABLE, tableFeastFood, 1, 20, "Hunger points restored by one serving.");
        tableFeastSaturation = configuration.getFloat(
            "feastSaturation",
            TABLE,
            tableFeastSaturation,
            0.0F,
            20.0F,
            "Saturation restored by one serving.");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    public static void save() {
        if (configuration == null) {
            return;
        }
        sanitizeMailboxThresholds();
        configuration.save();
    }

    private static void sanitizeMailboxThresholds() {
        mailboxRareFestivalLevel = Math.max(1, Math.min(8, mailboxRareFestivalLevel));
        if (mailboxEpicFestivalLevel <= mailboxRareFestivalLevel) {
            mailboxEpicFestivalLevel = mailboxRareFestivalLevel + 1;
        }
        if (mailboxEpicFestivalLevel > 9) {
            mailboxEpicFestivalLevel = 9;
            mailboxRareFestivalLevel = Math.min(mailboxRareFestivalLevel, 8);
        }
        if (mailboxLegendaryFestivalLevel <= mailboxEpicFestivalLevel) {
            mailboxLegendaryFestivalLevel = mailboxEpicFestivalLevel + 1;
        }
        if (mailboxLegendaryFestivalLevel > 10) {
            mailboxLegendaryFestivalLevel = 10;
            mailboxEpicFestivalLevel = Math.min(mailboxEpicFestivalLevel, 9);
            mailboxRareFestivalLevel = Math.min(mailboxRareFestivalLevel, 8);
        }
    }
}
