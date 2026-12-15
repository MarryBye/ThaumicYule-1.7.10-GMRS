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
    /** Radius of the highest tree's blessing. Lower stages scale linearly. */
    public static int treeBlessingRadius = 12;
    /** Ticks between blessing refreshes. */
    public static int treeBlessingRefreshTicks = 40;

    // Mailbox
    /** Real-time interval between gifts, in minutes. */
    public static int mailboxIntervalMinutes = 60;
    /** Radius around the mailbox searched for holiday decorations. */
    public static int mailboxDecorationRadius = 15;
    /** Decorations needed for a rare gift. */
    public static int mailboxRareDecorations = 4;
    /** Decorations needed for an epic gift. */
    public static int mailboxEpicDecorations = 8;
    /** Decorations needed for a legendary gift. */
    public static int mailboxLegendaryDecorations = 12;

    // Table
    /** Duration of the feast blessing in seconds. */
    public static int tableBuffDurationSeconds = 3600;
    /** Number of servings in one set table. */
    public static int tableServings = 5;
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
        treeBlessingRadius = configuration
            .getInt("blessingRadius", TREE, treeBlessingRadius, 4, 24, "Blessing radius of a fully awakened tree.");
        treeBlessingRefreshTicks = configuration.getInt(
            "blessingRefreshTicks",
            TREE,
            treeBlessingRefreshTicks,
            20,
            200,
            "Ticks between blessing refreshes.");

        mailboxIntervalMinutes = configuration
            .getInt("intervalMinutes", MAILBOX, mailboxIntervalMinutes, 1, 1440, "Minutes between mailbox gifts.");
        mailboxDecorationRadius = configuration
            .getInt("decorationRadius", MAILBOX, mailboxDecorationRadius, 3, 32, "Decoration search radius.");
        mailboxRareDecorations = configuration
            .getInt("rareDecorations", MAILBOX, mailboxRareDecorations, 1, 64, "Decorations required for a rare gift.");
        mailboxEpicDecorations = configuration.getInt(
            "epicDecorations",
            MAILBOX,
            mailboxEpicDecorations,
            1,
            64,
            "Decorations required for an epic gift.");
        mailboxLegendaryDecorations = configuration.getInt(
            "legendaryDecorations",
            MAILBOX,
            mailboxLegendaryDecorations,
            1,
            64,
            "Decorations required for a legendary gift.");
        sanitizeMailboxThresholds();

        tableBuffDurationSeconds = configuration.getInt(
            "buffDurationSeconds",
            TABLE,
            tableBuffDurationSeconds,
            10,
            7200,
            "Duration of the feast blessing in seconds.");
        tableServings = configuration.getInt("servings", TABLE, tableServings, 1, 12, "Servings in one set table.");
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
        if (mailboxRareDecorations < 1) {
            mailboxRareDecorations = 1;
        }
        if (mailboxEpicDecorations <= mailboxRareDecorations) {
            mailboxEpicDecorations = mailboxRareDecorations + 1;
        }
        if (mailboxLegendaryDecorations <= mailboxEpicDecorations) {
            mailboxLegendaryDecorations = mailboxEpicDecorations + 1;
        }
    }
}
