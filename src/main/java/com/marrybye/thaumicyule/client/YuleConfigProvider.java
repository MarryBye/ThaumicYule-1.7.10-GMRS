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
            "config.thaumicyule.treeBlessingRefreshTicks",
            "config.thaumicyule.treeBlessingRefreshTicks.tooltip",
            () -> Config.treeBlessingRefreshTicks,
            value -> Config.treeBlessingRefreshTicks = value,
            40,
            20,
            200,
            10);

        ConfigCategory festival = builder.category("festival", "config.thaumicyule.category.festival", UiIcons.SAPLING);
        builder.integer(
            festival,
            "config.thaumicyule.festivalBaseRadius",
            "config.thaumicyule.festivalBaseRadius.tooltip",
            () -> Config.festivalBaseRadius,
            value -> Config.festivalBaseRadius = value,
            7,
            1,
            24);
        builder.integer(
            festival,
            "config.thaumicyule.festivalRadiusPerLevel",
            "config.thaumicyule.festivalRadiusPerLevel.tooltip",
            () -> Config.festivalRadiusPerLevel,
            value -> Config.festivalRadiusPerLevel = value,
            3,
            0,
            6);
        builder.integer(
            festival,
            "config.thaumicyule.festivalRefreshTicks",
            "config.thaumicyule.festivalRefreshTicks.tooltip",
            () -> Config.festivalRefreshTicks,
            value -> Config.festivalRefreshTicks = value,
            100,
            20,
            600,
            10);
        builder.integer(
            festival,
            "config.thaumicyule.treeBaseGifts",
            "config.thaumicyule.treeBaseGifts.tooltip",
            () -> Config.treeBaseGifts,
            value -> Config.treeBaseGifts = value,
            0,
            0,
            10);
        builder.integer(
            festival,
            "config.thaumicyule.treeGiftsPerLevel",
            "config.thaumicyule.treeGiftsPerLevel.tooltip",
            () -> Config.treeGiftsPerLevel,
            value -> Config.treeGiftsPerLevel = value,
            3,
            0,
            6);
        builder.integer(
            festival,
            "config.thaumicyule.treeGiftIntervalTicks",
            "config.thaumicyule.treeGiftIntervalTicks.tooltip",
            () -> Config.treeGiftIntervalTicks,
            value -> Config.treeGiftIntervalTicks = value,
            3600,
            40,
            7200,
            20);
        builder.integer(
            festival,
            "config.thaumicyule.treeGiftIntervalPerLevel",
            "config.thaumicyule.treeGiftIntervalPerLevel.tooltip",
            () -> Config.treeGiftIntervalPerLevel,
            value -> Config.treeGiftIntervalPerLevel = value,
            180,
            0,
            600,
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
            "config.thaumicyule.mailboxRareFestivalLevel",
            "config.thaumicyule.mailboxRareFestivalLevel.tooltip",
            () -> Config.mailboxRareFestivalLevel,
            value -> Config.mailboxRareFestivalLevel = value,
            3,
            1,
            8);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxEpicFestivalLevel",
            "config.thaumicyule.mailboxEpicFestivalLevel.tooltip",
            () -> Config.mailboxEpicFestivalLevel,
            value -> Config.mailboxEpicFestivalLevel = value,
            5,
            2,
            9);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxLegendaryFestivalLevel",
            "config.thaumicyule.mailboxLegendaryFestivalLevel.tooltip",
            () -> Config.mailboxLegendaryFestivalLevel,
            value -> Config.mailboxLegendaryFestivalLevel = value,
            7,
            3,
            10);

        ConfigCategory table = builder.category("table", "config.thaumicyule.category.table", UiIcons.PORKCHOP);
        builder.integer(
            table,
            "config.thaumicyule.tableBuffDurationSeconds",
            "config.thaumicyule.tableBuffDurationSeconds.tooltip",
            () -> Config.tableBuffDurationSeconds,
            value -> Config.tableBuffDurationSeconds = value,
            300,
            10,
            7200,
            30);
        builder.integer(
            table,
            "config.thaumicyule.tableEatCooldownSeconds",
            "config.thaumicyule.tableEatCooldownSeconds.tooltip",
            () -> Config.tableEatCooldownSeconds,
            value -> Config.tableEatCooldownSeconds = value,
            1800,
            1,
            86400,
            60);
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
