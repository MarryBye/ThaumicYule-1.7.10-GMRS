package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiOptionRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTextButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/** Holiday Almanac opened by right-clicking a Holiday Almanac book: stages, effects, loot pools and table dishes. */
public class GuiYuleAlmanac extends GuiYuleBase {

    private static final String[] TAB_KEYS = { "gui.thaumicyule.almanac.tab.tree",
        "gui.thaumicyule.almanac.tab.effects", "gui.thaumicyule.almanac.tab.mailbox",
        "gui.thaumicyule.almanac.tab.table" };
    private static final int CONTENT_X = UI_PADDING;
    private static final int CONTENT_Y = 60;
    private static final int CONTENT_WIDTH = 336;
    private static final int MAILBOX_LIST_WIDTH = 116;
    private static final int MAILBOX_ROW_HEIGHT = 20;
    private static final int MAILBOX_ROW_STEP = 23;

    private final UiTextButton[] tabButtons = new UiTextButton[TAB_KEYS.length];
    private final List<UiComponent> treeWidgets = new ArrayList<UiComponent>();
    private final List<UiComponent> effectWidgets = new ArrayList<UiComponent>();
    private final List<UiComponent> mailboxWidgets = new ArrayList<UiComponent>();
    private final List<UiComponent> tableWidgets = new ArrayList<UiComponent>();

    private int tabIndex;
    private int selectedRarity;

    private UiText effectsSummary;
    private final UiOptionRow[] effectRows = new UiOptionRow[YuleEffect.values().length];

    private UiText mailboxSummary;
    private final UiListItem[] rarityRows = new UiListItem[YuleMailboxRarity.values().length];
    private UiText mailboxHint;
    private UiText mailboxTitle;
    private UiText mailboxCosmetics;
    private UiText mailboxDrops;
    private UiText mailboxTreats;

    private UiText tableDesc;
    private UiText tableSummary;

    public GuiYuleAlmanac() {
        super();
        this.xSize = 360;
        this.ySize = 304;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.almanac.title";
    }

    private <T extends UiComponent> T addToTab(List<UiComponent> tab, T widget) {
        add(widget);
        tab.add(widget);
        return widget;
    }

    @Override
    protected void buildUi() {
        int tabWidth = (CONTENT_WIDTH - 4 * 3) / 4;
        for (int i = 0; i < TAB_KEYS.length; i++) {
            final int index = i;
            UiTextButton button = add(new UiTextButton(tr(TAB_KEYS[i])));
            button.x = CONTENT_X + i * (tabWidth + 4);
            button.y = UI_CONTENT_Y;
            button.width = tabWidth;
            button.height = 20;
            button.setOnPress(() -> selectTab(index));
            tabButtons[i] = button;
        }
        tabButtons[tabIndex].setSelected(true);

        buildTreeTab();
        buildEffectsTab();
        buildMailboxTab();
        buildTableTab();
    }

    private void buildTreeTab() {
        for (int stage = 0; stage <= TileEntityYuleTree.MAX_STAGE; stage++) {
            final int stageIndex = stage;
            UiOptionRow row = addToTab(treeWidgets, new UiOptionRow(""));
            row.x = CONTENT_X;
            row.y = CONTENT_Y + stage * 24;
            row.width = CONTENT_WIDTH;
            row.height = 22;
            row.setControlWidth(156);
            UiText aspects = new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED)
                .setTrimWidth(150);
            aspects.width = 156;
            aspects.height = 10;
            row.setControl(aspects);
            bindTooltip(row, () -> buildTreeStageTooltip(stageIndex));
        }
    }

    private void buildEffectsTab() {
        effectsSummary = addToTab(
            effectWidgets,
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT));
        effectsSummary.x = CONTENT_X;
        effectsSummary.y = CONTENT_Y;
        effectsSummary.width = CONTENT_WIDTH;
        effectsSummary.setWrapWidth(CONTENT_WIDTH);
        effectsSummary.height = effectsSummary.wrappedHeight();

        YuleEffect[] effects = YuleEffect.values();
        int colWidth = (CONTENT_WIDTH - 8) / 2;
        for (int i = 0; i < effects.length; i++) {
            final YuleEffect effect = effects[i];
            int col = i / 6;
            int row = i % 6;
            UiOptionRow option = addToTab(effectWidgets, new UiOptionRow(tr(effect.getNameKey())));
            option.x = CONTENT_X + col * (colWidth + 8);
            option.width = colWidth;
            option.height = 18;
            option.setControlWidth(36);
            UiText level = new UiText(trf("gui.thaumicyule.almanac.effects.level", effect.getUnlockLevel()))
                .setShadow(true)
                .setColor(UiTheme.TEXT_MUTED);
            level.width = 36;
            level.height = 10;
            option.setControl(level);
            option.y = CONTENT_Y + 22 + row * 22;
            effectRows[i] = option;
            bindTooltip(
                option,
                () -> Arrays.asList("\u00A7e" + tr(effect.getNameKey()), "\u00A77" + tr(effect.getDescriptionKey())));
        }
    }

    private void buildMailboxTab() {
        mailboxSummary = addToTab(
            mailboxWidgets,
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT));
        mailboxSummary.x = CONTENT_X;
        mailboxSummary.y = CONTENT_Y;
        mailboxSummary.width = CONTENT_WIDTH;
        mailboxSummary.setWrapWidth(CONTENT_WIDTH);

        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        for (int i = 0; i < rarities.length; i++) {
            final int index = i;
            UiListItem row = addToTab(mailboxWidgets, new UiListItem(tr(rarities[i].getNameKey())));
            row.x = CONTENT_X;
            row.width = MAILBOX_LIST_WIDTH;
            row.height = MAILBOX_ROW_HEIGHT;
            row.setOnPress(() -> {
                if (selectedRarity != index) {
                    selectedRarity = index;
                }
            });
            rarityRows[i] = row;
        }

        mailboxHint = addToTab(mailboxWidgets, new UiText(tr("gui.thaumicyule.almanac.mailbox.hint")));
        mailboxHint.setShadow(true)
            .setColor(UiTheme.TEXT_MUTED);
        mailboxHint.x = CONTENT_X;
        mailboxHint.width = MAILBOX_LIST_WIDTH;
        mailboxHint.setWrapWidth(MAILBOX_LIST_WIDTH);

        int infoX = CONTENT_X + MAILBOX_LIST_WIDTH + 12;
        int infoWidth = CONTENT_WIDTH - MAILBOX_LIST_WIDTH - 12;
        mailboxTitle = addToTab(mailboxWidgets, new UiText(""));
        mailboxTitle.setShadow(true);
        mailboxTitle.x = infoX;
        mailboxTitle.width = infoWidth;
        mailboxTitle.height = 10;
        mailboxTitle.setTrimWidth(infoWidth);
        mailboxCosmetics = addWrappedText(mailboxWidgets, infoX, infoWidth, UiTheme.TEXT);
        mailboxDrops = addWrappedText(mailboxWidgets, infoX, infoWidth, UiTheme.TEXT);
        mailboxTreats = addToTab(mailboxWidgets, new UiText(tr("gui.thaumicyule.loot.treats")));
        mailboxTreats.setShadow(true)
            .setColor(UiTheme.TEXT_MUTED);
        mailboxTreats.x = infoX;
        mailboxTreats.width = infoWidth;
        mailboxTreats.setWrapWidth(infoWidth);
        mailboxTreats.height = mailboxTreats.wrappedHeight();
    }

    private UiText addWrappedText(List<UiComponent> group, int relX, int width, int color) {
        UiText widget = addToTab(group, new UiText(""));
        widget.setShadow(true)
            .setColor(color);
        widget.x = relX;
        widget.width = width;
        widget.setWrapWidth(width);
        return widget;
    }

    private void buildTableTab() {
        int colWidth = (CONTENT_WIDTH - 10) / 2;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            final int index = i;
            int col = i / 4;
            int row = i % 4;
            UiOptionRow option = addToTab(tableWidgets, new UiOptionRow(tr(YuleDishes.getNameKey(i))));
            option.x = CONTENT_X + col * (colWidth + 10);
            option.y = CONTENT_Y + row * 33;
            option.width = colWidth;
            option.height = 26;
            option.setControlWidth(30);
            UiText count = new UiText("x" + YuleDishes.getRequirement(i)).setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED);
            count.width = 30;
            count.height = 10;
            option.setControl(count);
            bindTooltip(
                option,
                () -> Arrays.asList(
                    "\u00A7e" + tr(YuleDishes.getNameKey(index)),
                    "\u00A77" + tr(YuleDishes.getEffectKey(index))));
        }

        UiText feast = addToTab(tableWidgets, new UiText(tr("gui.thaumicyule.table.feast")));
        feast.setShadow(true)
            .setColor(UiTheme.TEXT_SELECTED);
        feast.x = CONTENT_X;
        feast.y = CONTENT_Y + 4 * 33 + 4;
        feast.width = CONTENT_WIDTH;
        feast.height = 10;

        tableDesc = addWrappedText(tableWidgets, CONTENT_X, CONTENT_WIDTH, UiTheme.TEXT);
        tableDesc.setText(tr("gui.thaumicyule.table.feast.desc"));
        tableDesc.y = CONTENT_Y + 4 * 33 + 18;
        tableDesc.height = tableDesc.wrappedHeight();

        tableSummary = addWrappedText(tableWidgets, CONTENT_X, CONTENT_WIDTH, UiTheme.TEXT_MUTED);
        tableSummary.y = CONTENT_Y + 4 * 33 + 56;
        tableSummary.height = tableSummary.wrappedHeight();
    }

    private void selectTab(int index) {
        if (index < 0 || index >= TAB_KEYS.length) {
            return;
        }
        tabIndex = index;
        for (int i = 0; i < tabButtons.length; i++) {
            tabButtons[i].setSelected(i == index);
        }
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        show(treeWidgets, tabIndex == 0);
        show(effectWidgets, tabIndex == 1);
        show(mailboxWidgets, tabIndex == 2);
        show(tableWidgets, tabIndex == 3);

        if (tabIndex == 0) {
            updateTreeTab();
        } else if (tabIndex == 1) {
            updateEffectsTab();
        } else if (tabIndex == 2) {
            updateMailboxTab();
        } else {
            updateTableTab();
        }
    }

    private static void show(List<UiComponent> group, boolean visible) {
        for (UiComponent widget : group) {
            widget.visible = visible;
        }
    }

    private void updateTreeTab() {
        for (int stage = 0; stage <= TileEntityYuleTree.MAX_STAGE; stage++) {
            UiOptionRow row = (UiOptionRow) treeWidgets.get(stage);
            row.setLabel(
                tr("gui.thaumicyule.tree.stage." + stage) + " - "
                    + trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])));
            UiText control = (UiText) row.getControl();
            if (stage >= TileEntityYuleTree.MAX_STAGE) {
                control.setText(tr("gui.thaumicyule.almanac.tree.done"));
                control.setColor(UiTheme.TEXT_SELECTED);
            } else {
                control.setText(describeAspects(stage));
                control.setColor(UiTheme.TEXT);
            }
        }
    }

    private String describeAspects(int stage) {
        StringBuilder builder = new StringBuilder();
        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
            builder.append(YuleGuiUtil.aspectName(aspect))
                .append(' ')
                .append(TileEntityYuleTree.getRequiredAmount(stage, i));
        }
        return builder.toString();
    }

    private List<String> buildTreeStageTooltip(int stage) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.stage." + stage));
        lines.add(
            "\u00A77" + trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])));
        if (stage < TileEntityYuleTree.MAX_STAGE) {
            int count = TileEntityYuleTree.getRequiredAspectCount(stage);
            for (int i = 0; i < count; i++) {
                lines.add(
                    "\u00A7b" + YuleGuiUtil.aspectName(TileEntityYuleTree.getRequiredAspect(stage, i))
                        + " "
                        + TileEntityYuleTree.getRequiredAmount(stage, i));
            }
        }
        return lines;
    }

    private void updateEffectsTab() {
        effectsSummary.setText(trf("gui.thaumicyule.almanac.effects.summary", YuleFestival.MAX_LEVEL));
        effectsSummary.height = effectsSummary.wrappedHeight();
        int rowStart = CONTENT_Y + effectsSummary.height + 6;
        for (int i = 0; i < effectRows.length; i++) {
            effectRows[i].y = rowStart + (i % 6) * 22;
        }
    }

    private void updateMailboxTab() {
        mailboxSummary.setText(trf("gui.thaumicyule.almanac.mailbox.summary", Config.mailboxIntervalMinutes));
        mailboxSummary.height = mailboxSummary.wrappedHeight();
        int listY = CONTENT_Y + mailboxSummary.height + 8;
        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        selectedRarity = Math.max(0, Math.min(rarities.length - 1, selectedRarity));
        for (int i = 0; i < rarities.length; i++) {
            UiListItem row = rarityRows[i];
            row.y = listY + i * MAILBOX_ROW_STEP;
            row.setLabel(
                rarities[i].getRarity()
                    .getColor() + tr(rarities[i].getNameKey()));
            row.setSelected(i == selectedRarity);
        }
        mailboxHint.y = listY + rarities.length * MAILBOX_ROW_STEP + 2;
        mailboxHint.height = mailboxHint.wrappedHeight();

        YuleMailboxRarity selected = rarities[selectedRarity];
        mailboxTitle.y = listY;
        mailboxTitle.setText(tr(selected.getNameKey()));
        mailboxTitle.setColor(YuleGuiUtil.color(selected.getColor()));
        int y = listY + 13;
        mailboxCosmetics.y = y;
        mailboxCosmetics.setText(trf("gui.thaumicyule.loot.cosmetics", join(YuleLoot.describeCosmetics(selected))));
        mailboxCosmetics.height = mailboxCosmetics.wrappedHeight();
        y += mailboxCosmetics.height + 4;
        mailboxDrops.y = y;
        mailboxDrops.setText(trf("gui.thaumicyule.loot.drops", join(YuleLoot.describeResources(selected))));
        mailboxDrops.height = mailboxDrops.wrappedHeight();
        y += mailboxDrops.height + 4;
        mailboxTreats.y = y;
        mailboxTreats.height = mailboxTreats.wrappedHeight();
    }

    private static String join(List<String> parts) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                joined.append(", ");
            }
            joined.append(parts.get(i));
        }
        return joined.toString();
    }

    private void updateTableTab() {
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = duration >= 60 ? trf("gui.thaumicyule.table.duration.min", duration / 60, duration % 60)
            : trf("gui.thaumicyule.table.duration.sec", duration);
        int cooldown = Math.max(1, Config.tableEatCooldownSeconds);
        String cooldownText = cooldown >= 60 ? trf("gui.thaumicyule.table.duration.min", cooldown / 60, cooldown % 60)
            : trf("gui.thaumicyule.table.duration.sec", cooldown);
        tableSummary.setText(trf("gui.thaumicyule.almanac.table.summary", cooldownText, durationText));
        tableSummary.height = tableSummary.wrappedHeight();
    }
}
