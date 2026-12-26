package com.marrybye.thaumicyule.client;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.ThaumicYule;

public class YuleConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return ThaumicYule.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.thaumicyule.title";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.BOOK;
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder.category("general", "config.thaumicyule.category.general", UiIcons.COMPASS);
        builder.bool(
            general,
            "config.thaumicyule.enabled",
            "config.thaumicyule.enabled.tooltip",
            () -> Config.enabled,
            value -> Config.enabled = value,
            true);
        builder.bool(
            general,
            "config.thaumicyule.enableDebugLogging",
            "config.thaumicyule.enableDebugLogging.tooltip",
            () -> Config.enableDebugLogging,
            value -> Config.enableDebugLogging = value,
            false);

        MbConfigCategory tree = builder.category("tree", "config.thaumicyule.category.tree", UiIcons.SAPLING);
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

        MbConfigCategory festival = builder
            .category("festival", "config.thaumicyule.category.festival", UiIcons.SAPLING);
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
            "config.thaumicyule.treeGiftSpawnRadius",
            "config.thaumicyule.treeGiftSpawnRadius.tooltip",
            () -> Config.treeGiftSpawnRadius,
            value -> Config.treeGiftSpawnRadius = value,
            256,
            16,
            512,
            16);
        builder.integer(
            festival,
            "config.thaumicyule.treeGiftIntervalTicks",
            "config.thaumicyule.treeGiftIntervalTicks.tooltip",
            () -> Config.treeGiftIntervalTicks,
            value -> Config.treeGiftIntervalTicks = value,
            6000,
            40,
            12000,
            20);
        builder.integer(
            festival,
            "config.thaumicyule.treeGiftIntervalPerLevel",
            "config.thaumicyule.treeGiftIntervalPerLevel.tooltip",
            () -> Config.treeGiftIntervalPerLevel,
            value -> Config.treeGiftIntervalPerLevel = value,
            300,
            0,
            1200,
            10);

        MbConfigCategory mailbox = builder.category("mailbox", "config.thaumicyule.category.mailbox", UiIcons.PAPER);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxIntervalMinutes",
            "config.thaumicyule.mailboxIntervalMinutes.tooltip",
            () -> Config.mailboxIntervalMinutes,
            value -> Config.mailboxIntervalMinutes = value,
            10,
            1,
            1440,
            5);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxUncommonFestivalLevel",
            "config.thaumicyule.mailboxUncommonFestivalLevel.tooltip",
            () -> Config.mailboxUncommonFestivalLevel,
            value -> Config.mailboxUncommonFestivalLevel = value,
            2,
            2,
            8);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxRareFestivalLevel",
            "config.thaumicyule.mailboxRareFestivalLevel.tooltip",
            () -> Config.mailboxRareFestivalLevel,
            value -> Config.mailboxRareFestivalLevel = value,
            3,
            3,
            9);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxSuperRareFestivalLevel",
            "config.thaumicyule.mailboxSuperRareFestivalLevel.tooltip",
            () -> Config.mailboxSuperRareFestivalLevel,
            value -> Config.mailboxSuperRareFestivalLevel = value,
            5,
            4,
            10);
        builder.integer(
            mailbox,
            "config.thaumicyule.mailboxUniqueFestivalLevel",
            "config.thaumicyule.mailboxUniqueFestivalLevel.tooltip",
            () -> Config.mailboxUniqueFestivalLevel,
            value -> Config.mailboxUniqueFestivalLevel = value,
            7,
            5,
            10);

        MbConfigCategory table = builder.category("table", "config.thaumicyule.category.table", UiIcons.PORKCHOP);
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
