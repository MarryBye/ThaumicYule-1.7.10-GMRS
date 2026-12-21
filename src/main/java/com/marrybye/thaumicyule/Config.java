package com.marrybye.thaumicyule;

import java.io.File;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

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
    public static boolean enableDebugLogging = false;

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
    /** Extra gift capacity per holiday mood level (3 => three gifts per mood level, 3 at level 1). */
    public static int treeGiftsPerLevel = 3;
    /** Horizontal radius around the planning table in which surface gifts spawn (independent of mood level). */
    public static int treeGiftSpawnRadius = 256;
    /** Ticks between gift spawn attempts at mood level 1 (default 6000 = 300 seconds). */
    public static int treeGiftIntervalTicks = 6000;
    /** Ticks removed from the gift interval per holiday mood level (default 300 = 15 seconds per level). */
    public static int treeGiftIntervalPerLevel = 300;

    // Mailbox
    /** Real-time interval between gifts, in minutes. */
    public static int mailboxIntervalMinutes = 10;
    /** Festival level needed to unlock uncommon rewards in the mailbox and gifts. */
    public static int mailboxUncommonFestivalLevel = 2;
    /** Festival level needed to unlock rare rewards in the mailbox and gifts. */
    public static int mailboxRareFestivalLevel = 3;
    /** Festival level needed to unlock super rare rewards in the mailbox and gifts. */
    public static int mailboxSuperRareFestivalLevel = 5;
    /** Festival level needed to unlock unique rewards in the mailbox and gifts. */
    public static int mailboxUniqueFestivalLevel = 7;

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
        enableDebugLogging = configuration.getBoolean(
            "enableDebugLogging",
            GENERAL,
            enableDebugLogging,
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
        treeGiftSpawnRadius = configuration.getInt(
            "giftSpawnRadius",
            FESTIVAL,
            treeGiftSpawnRadius,
            16,
            512,
            "Horizontal radius around the planning table in which surface gifts spawn.");
        treeGiftIntervalTicks = configuration.getInt(
            "giftSpawnIntervalTicksLevel1",
            FESTIVAL,
            treeGiftIntervalTicks,
            40,
            12000,
            "Ticks between attempts to place a random surface gift at mood level 1 (6000 = 300 seconds).");
        treeGiftIntervalPerLevel = configuration.getInt(
            "giftSpawnReductionTicksPerLevel",
            FESTIVAL,
            treeGiftIntervalPerLevel,
            0,
            1200,
            "Ticks removed from the gift interval per holiday mood level (300 = 15 seconds).");

        mailboxIntervalMinutes = configuration.getInt(
            "deliveryIntervalMinutes",
            MAILBOX,
            mailboxIntervalMinutes,
            1,
            1440,
            "Minutes between mailbox gifts.");
        mailboxUncommonFestivalLevel = configuration.getInt(
            "uncommonFestivalLevel",
            MAILBOX,
            mailboxUncommonFestivalLevel,
            2,
            8,
            "Festival level required to unlock uncommon rewards.");
        mailboxRareFestivalLevel = configuration.getInt(
            "rareFestivalLevel",
            MAILBOX,
            mailboxRareFestivalLevel,
            3,
            9,
            "Festival level required to unlock rare rewards.");
        mailboxSuperRareFestivalLevel = configuration.getInt(
            "superRareFestivalLevel",
            MAILBOX,
            mailboxSuperRareFestivalLevel,
            4,
            10,
            "Festival level required to unlock super rare rewards.");
        mailboxUniqueFestivalLevel = configuration.getInt(
            "uniqueFestivalLevel",
            MAILBOX,
            mailboxUniqueFestivalLevel,
            5,
            10,
            "Festival level required to unlock unique rewards.");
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
        writeBack();
        configuration.save();
    }

    /** Copies the current static values into the Forge property objects before writing the file. */
    private static void writeBack() {
        setProperty(GENERAL, "enabled", enabled);
        setProperty(GENERAL, "enableDebugLogging", enableDebugLogging);
        setProperty(TREE, "jarRadius", treeJarRadius);
        setProperty(TREE, "feedIntervalTicks", treeFeedIntervalTicks);
        setProperty(TREE, "blessingRefreshTicks", treeBlessingRefreshTicks);
        setProperty(FESTIVAL, "regionBaseHalfExtent", festivalBaseRadius);
        setProperty(FESTIVAL, "regionHalfExtentPerLevel", festivalRadiusPerLevel);
        setProperty(FESTIVAL, "refreshTicks", festivalRefreshTicks);
        setProperty(FESTIVAL, "giftCapacityBase", treeBaseGifts);
        setProperty(FESTIVAL, "giftCapacityPerLevel", treeGiftsPerLevel);
        setProperty(FESTIVAL, "giftSpawnRadius", treeGiftSpawnRadius);
        setProperty(FESTIVAL, "giftSpawnIntervalTicksLevel1", treeGiftIntervalTicks);
        setProperty(FESTIVAL, "giftSpawnReductionTicksPerLevel", treeGiftIntervalPerLevel);
        setProperty(MAILBOX, "deliveryIntervalMinutes", mailboxIntervalMinutes);
        setProperty(MAILBOX, "uncommonFestivalLevel", mailboxUncommonFestivalLevel);
        setProperty(MAILBOX, "rareFestivalLevel", mailboxRareFestivalLevel);
        setProperty(MAILBOX, "superRareFestivalLevel", mailboxSuperRareFestivalLevel);
        setProperty(MAILBOX, "uniqueFestivalLevel", mailboxUniqueFestivalLevel);
        setProperty(TABLE, "buffDurationSeconds", tableBuffDurationSeconds);
        setProperty(TABLE, "eatCooldownSeconds", tableEatCooldownSeconds);
        setProperty(TABLE, "feastFood", tableFeastFood);
        setProperty(TABLE, "feastSaturation", (double) tableFeastSaturation);
    }

    private static void setProperty(String category, String key, Object value) {
        Property property = configuration.getCategory(category)
            .get(key);
        if (property == null) {
            return;
        }
        if (value instanceof Boolean) {
            property.setValue((Boolean) value);
        } else if (value instanceof Integer) {
            property.setValue((Integer) value);
        } else if (value instanceof Double) {
            property.setValue((Double) value);
        } else {
            property.setValue(String.valueOf(value));
        }
    }

    private static void sanitizeMailboxThresholds() {
        int[] thresholds = { mailboxUncommonFestivalLevel, mailboxRareFestivalLevel, mailboxSuperRareFestivalLevel,
            mailboxUniqueFestivalLevel };
        thresholds[0] = Math.max(2, Math.min(7, thresholds[0]));
        for (int i = 1; i < thresholds.length; i++) {
            int maxAllowed = 10 - (thresholds.length - 1 - i);
            thresholds[i] = Math.max(thresholds[i - 1] + 1, Math.min(maxAllowed, thresholds[i]));
        }
        mailboxUncommonFestivalLevel = thresholds[0];
        mailboxRareFestivalLevel = thresholds[1];
        mailboxSuperRareFestivalLevel = thresholds[2];
        mailboxUniqueFestivalLevel = thresholds[3];
    }
}
