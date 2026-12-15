package com.marrybye.thaumicyule.client;

import com.marrybye.configui.api.ConfigCategory;
import com.marrybye.configui.api.ConfigScreenBuilder;
import com.marrybye.configui.api.ConfigScreenProvider;
import com.marrybye.configui.ui.UiIcons;
import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.ThaumicYule;

public class YuleConfigProvider implements ConfigScreenProvider {

    @Override
    public String getModId() {
        return ThaumicYule.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.thaumicyule.title";
    }

    @Override
    public void build(ConfigScreenBuilder builder) {
        ConfigCategory general = builder.category("general", "config.thaumicyule.category.general", UiIcons.COMPASS);
        builder.bool(
            general,
            "config.thaumicyule.enabled",
            "config.thaumicyule.enabled.tooltip",
            () -> Config.enabled,
            value -> Config.enabled = value,
            true);
        builder.bool(
            general,
            "config.thaumicyule.debugLogging",
            "config.thaumicyule.debugLogging.tooltip",
            () -> Config.debugLogging,
            value -> Config.debugLogging = value,
            false);

        ConfigCategory tree = builder.category("tree", "config.thaumicyule.category.tree", UiIcons.SAPLING);
        builder.integer(
            tree,
            "config.thaumicyule.treeJarRadius",
            "config.thaumicyule.treeJarRadius.tooltip",
            () -> Config.treeJarRadius,
            value -> Config.treeJarRadius = value,
            6,
            2,
            12);
        builder.integer(
            tree,
            "config.thaumicyule.treeFeedIntervalTicks",
            "config.thaumicyule.treeFeedIntervalTicks.tooltip",
            () -> Config.treeFeedIntervalTicks,
            value -> Config.treeFeedIntervalTicks = value,
            20,
            5,
            200,
            5);
        builder.integer(
            tree,
            "config.thaumicyule.treeBlessingRadius",
            "config.thaumicyule.treeBlessingRadius.tooltip",
            () -> Config.treeBlessingRadius,
            value -> Config.treeBlessingRadius = value,
            12,
            4,
            24);
        builder.integer(
            tree,
            "config.thaumicyule.treeBlessingRefreshTicks",
            "config.thaumicyule.treeBlessingRefreshTicks.tooltip",
            () -> Config.treeBlessingRefreshTicks,
            value -> Config.treeBlessingRefreshTicks = value,
            40,
            20,
            200,
            10);

        ConfigCategory mailbox = builder.category("mailbox", "config.thaumicyule.category.mailbox", UiIcons.PAPER);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxIntervalMinutes",
            "config.thaumicyule.mailboxIntervalMinutes.tooltip",
            () -> Config.mailboxIntervalMinutes,
            value -> Config.mailboxIntervalMinutes = value,
            60,
            1,
            1440,
            5);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxDecorationRadius",
            "config.thaumicyule.mailboxDecorationRadius.tooltip",
            () -> Config.mailboxDecorationRadius,
            value -> Config.mailboxDecorationRadius = value,
            15,
            3,
            32);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxRareDecorations",
            "config.thaumicyule.mailboxRareDecorations.tooltip",
            () -> Config.mailboxRareDecorations,
            value -> Config.mailboxRareDecorations = value,
            4,
            1,
            32);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxEpicDecorations",
            "config.thaumicyule.mailboxEpicDecorations.tooltip",
            () -> Config.mailboxEpicDecorations,
            value -> Config.mailboxEpicDecorations = value,
            8,
            2,
            48);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxLegendaryDecorations",
            "config.thaumicyule.mailboxLegendaryDecorations.tooltip",
            () -> Config.mailboxLegendaryDecorations,
            value -> Config.mailboxLegendaryDecorations = value,
            12,
            3,
            64);

        ConfigCategory table = builder.category("table", "config.thaumicyule.category.table", UiIcons.PORKCHOP);
        builder.integer(
            table,
            "config.thaumicyule.tableBuffDurationSeconds",
            "config.thaumicyule.tableBuffDurationSeconds.tooltip",
            () -> Config.tableBuffDurationSeconds,
            value -> Config.tableBuffDurationSeconds = value,
            3600,
            10,
            7200,
            30);
        builder.integer(
            table,
            "config.thaumicyule.tableServings",
            "config.thaumicyule.tableServings.tooltip",
            () -> Config.tableServings,
            value -> Config.tableServings = value,
            5,
            1,
            12);
        builder.integer(
            table,
            "config.thaumicyule.tableFeastFood",
            "config.thaumicyule.tableFeastFood.tooltip",
            () -> Config.tableFeastFood,
            value -> Config.tableFeastFood = value,
            8,
            1,
            20);
        builder.decimal(
            table,
            "config.thaumicyule.tableFeastSaturation",
            "config.thaumicyule.tableFeastSaturation.tooltip",
            () -> Config.tableFeastSaturation,
            value -> Config.tableFeastSaturation = value,
            1.0F,
            0.0F,
            20.0F,
            0.25F);

        builder.onSave(Config::save);
    }
}
