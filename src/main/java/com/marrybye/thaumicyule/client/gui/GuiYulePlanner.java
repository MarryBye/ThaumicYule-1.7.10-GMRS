package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiCheckbox;
import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;
import com.marrybye.retromcrenewed.common.ui.widget.UiHorizontalLayout;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiMetricRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiOptionRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTextButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.client.render.YuleRegionRenderer;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.game.YuleTreeSlots;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Holiday Planning Table screen: mood level, breakdown and 3D region on the left; tabbed Holiday Effects (selectable
 * vanilla potion effects with point-funded levels), Passive upgrades and region access on the right.
 */
public class GuiYulePlanner extends GuiYuleBase {

    private static final int LEFT_X = UI_PADDING;
    private static final int LEFT_W = 160;
    private static final int RIGHT_X = LEFT_X + LEFT_W + UI_PADDING;
    private static final int RIGHT_W = 244;

    private static final int TAB_HEIGHT = 18;
    private static final int EFFECT_ROW_Y = 80;
    private static final int EFFECT_ROW_STEP = 15;
    private static final int EFFECT_ROW_H = 13;
    private static final int EFFECT_CONTROL_W = 52;
    private static final int PASSIVE_ROW_Y = 74;
    private static final int PASSIVE_ROW_STEP = 20;
    private static final int PASSIVE_ROW_H = 17;
    private static final int ACCESS_MODE_Y = 56;
    private static final int ACCESS_ROW_Y = 104;
    private static final int ACCESS_ROW_H = 17;
    private static final int ACCESS_ROWS = 8;
    private static final int ACCESS_PAGE_Y = 243;

    private int tabIndex;
    private int accessPage;

    private final UiTextButton[] tabButtons = new UiTextButton[3];
    private final UiText[] leftLines = new UiText[9];
    private UiMetricRow moodProgress;
    private UiText giftHelp;
    private final UiListItem[] breakdownRows = new UiListItem[5];
    private UiText totalPointsText;
    private UiButton regionButton;

    private final List<UiComponent> effectsWidgets = new ArrayList<UiComponent>();
    private UiText effectPointsText;
    private UiText effectSelectedText;
    private final UiOptionRow[] effectRows = new UiOptionRow[YuleEffect.values().length];
    private final UiButton[] effectDownButtons = new UiButton[YuleEffect.values().length];
    private final UiButton[] effectUpButtons = new UiButton[YuleEffect.values().length];
    private final UiText[] effectLevelLabels = new UiText[YuleEffect.values().length];

    private final List<UiComponent> passiveWidgets = new ArrayList<UiComponent>();
    private UiText passiveActiveText;
    private final UiCheckbox[] passiveBoxes = new UiCheckbox[YulePassive.values().length];

    private final List<UiComponent> accessWidgets = new ArrayList<UiComponent>();
    private UiCheckbox accessModeBox;
    private UiText accessOwnerText;
    private final UiCheckbox[] accessPlayerBoxes = new UiCheckbox[ACCESS_ROWS];
    private UiButton previousPageButton;
    private UiButton nextPageButton;
    private UiText pageText;
    private UiText accessHintText;

    public GuiYulePlanner(int x, int y, int z) {
        super(x, y, z);
        this.xSize = 440;
        this.ySize = 304;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.planner.title";
    }

    private TileEntityYulePlanner getPlanner() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        return tile instanceof TileEntityYulePlanner ? (TileEntityYulePlanner) tile : null;
    }

    private <T extends UiComponent> T addToGroup(List<UiComponent> group, T widget) {
        add(widget);
        group.add(widget);
        return widget;
    }

    @Override
    protected void buildUi() {
        int tabWidth = (RIGHT_W - 8) / 3;
        for (int i = 0; i < tabButtons.length; i++) {
            final int index = i;
            UiTextButton button = add(
                new UiTextButton(
                    tr(
                        index == 0 ? "gui.thaumicyule.planner.tab.effects"
                            : index == 1 ? "gui.thaumicyule.planner.tab.passives"
                                : "gui.thaumicyule.planner.tab.access")));
            button.x = RIGHT_X + i * (tabWidth + 4);
            button.y = UI_CONTENT_Y;
            button.width = tabWidth;
            button.height = TAB_HEIGHT;
            button.setOnPress(() -> selectTab(index));
            tabButtons[i] = button;
        }
        tabButtons[0].setSelected(true);

        buildLeftColumn();
        buildEffectsTab();
        buildPassivesTab();
        buildAccessTab();
    }

    private void buildLeftColumn() {
        addSectionHeader(
            tr("gui.thaumicyule.planner.section.festival"),
            LEFT_X,
            UI_CONTENT_Y,
            LEFT_W,
            this::buildMoodHelpTooltip);

        for (int i = 0; i < leftLines.length; i++) {
            UiText line = add(new UiText("").setShadow(true));
            line.x = LEFT_X;
            line.y = 45 + i * 11;
            line.width = LEFT_W;
            line.height = 10;
            line.setTrimWidth(LEFT_W);
            leftLines[i] = line;
        }

        moodProgress = add(
            new UiMetricRow("").setShowBar(true)
                .setHighIsBad(false));
        moodProgress.x = LEFT_X;
        moodProgress.y = 56;
        moodProgress.width = LEFT_W;
        moodProgress.height = 12;

        giftHelp = add(
            new UiText("?").setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        giftHelp.x = LEFT_X + LEFT_W - 7;
        giftHelp.y = 114;
        giftHelp.width = 8;
        giftHelp.height = 8;
        bindTooltip(giftHelp, this::buildGiftHelpTooltip);

        addSectionHeader(
            tr("gui.thaumicyule.planner.section.breakdown"),
            LEFT_X,
            163,
            LEFT_W,
            this::buildBreakdownHelpTooltip);

        for (int i = 0; i < breakdownRows.length; i++) {
            final int index = i;
            UiListItem row = add(new UiListItem(""));
            row.x = LEFT_X;
            row.y = 174 + i * 12;
            row.width = LEFT_W;
            row.height = 11;
            breakdownRows[i] = row;
            bindTooltip(row, () -> buildBreakdownRowTooltip(index));
        }

        totalPointsText = addText("", LEFT_X, 236, LEFT_W, UiTheme.TEXT_SELECTED);
        totalPointsText.setTrimWidth(LEFT_W);

        regionButton = add(new UiButton(tr("gui.thaumicyule.planner.showregion")));
        regionButton.x = LEFT_X;
        regionButton.y = 254;
        regionButton.width = LEFT_W;
        regionButton.height = 20;
        regionButton.setOnPress(() -> YuleRegionRenderer.toggle(tileX, tileY, tileZ));
        bindTooltip(regionButton, this::buildRegionTooltip);
    }

    private void buildEffectsTab() {
        effectPointsText = addToGroup(effectsWidgets, new UiText("").setShadow(true));
        effectPointsText.x = RIGHT_X;
        effectPointsText.y = 56;
        effectPointsText.width = RIGHT_W - 10;
        effectPointsText.height = 10;
        effectPointsText.setTrimWidth(RIGHT_W - 10);

        effectSelectedText = addToGroup(
            effectsWidgets,
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT));
        effectSelectedText.x = RIGHT_X;
        effectSelectedText.y = 67;
        effectSelectedText.width = RIGHT_W - 10;
        effectSelectedText.height = 10;
        effectSelectedText.setTrimWidth(RIGHT_W - 10);

        UiText help = addToGroup(
            effectsWidgets,
            new UiText("?").setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        help.x = RIGHT_X + RIGHT_W - 7;
        help.y = 55;
        help.width = 8;
        help.height = 8;
        bindTooltip(help, this::buildEffectsHelpTooltip);

        YuleEffect[] effects = YuleEffect.values();
        for (int i = 0; i < effects.length; i++) {
            final int index = i;
            UiOptionRow row = addToGroup(effectsWidgets, new UiOptionRow(""));
            row.x = RIGHT_X;
            row.y = EFFECT_ROW_Y + i * EFFECT_ROW_STEP;
            row.width = RIGHT_W;
            row.height = EFFECT_ROW_H;
            row.setControlWidth(EFFECT_CONTROL_W);

            UiHorizontalLayout control = new UiHorizontalLayout().setClip(false)
                .setGap(1)
                .setPadding(0)
                .setStretchHeight(false);
            control.width = EFFECT_CONTROL_W;
            control.height = EFFECT_ROW_H;

            UiButton down = new UiButton("<");
            down.width = 16;
            down.height = EFFECT_ROW_H;
            down.setOnPress(() -> sendAction(YuleActions.EFFECT_LEVEL_DOWN, index));
            UiText level = new UiText("1").setCentered(true)
                .setShadow(true);
            level.width = 18;
            level.height = 10;
            UiButton up = new UiButton(">");
            up.width = 16;
            up.height = EFFECT_ROW_H;
            up.setOnPress(() -> sendAction(YuleActions.EFFECT_LEVEL_UP, index));
            control.add(down)
                .add(level)
                .add(up);
            row.setControl(control);
            effectRows[i] = row;
            effectDownButtons[i] = down;
            effectUpButtons[i] = up;
            effectLevelLabels[i] = level;
            bindTooltip(row, () -> buildEffectTooltip(effectAt(index)));
        }
    }

    private YuleEffect effectAt(int index) {
        YuleEffect[] effects = YuleEffect.values();
        return effects[Math.max(0, Math.min(effects.length - 1, index))];
    }

    private void buildPassivesTab() {
        passiveActiveText = addToGroup(passiveWidgets, new UiText("").setShadow(true));
        passiveActiveText.x = RIGHT_X;
        passiveActiveText.y = 56;
        passiveActiveText.width = RIGHT_W - 10;
        passiveActiveText.height = 10;
        passiveActiveText.setTrimWidth(RIGHT_W - 10);

        UiText help = addToGroup(
            passiveWidgets,
            new UiText("?").setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        help.x = RIGHT_X + RIGHT_W - 7;
        help.y = 55;
        help.width = 8;
        help.height = 8;
        bindTooltip(help, this::buildPassivesHelpTooltip);

        YulePassive[] passives = YulePassive.values();
        for (int i = 0; i < passives.length; i++) {
            final int index = i;
            UiCheckbox box = addToGroup(passiveWidgets, new UiCheckbox(""));
            box.x = RIGHT_X;
            box.y = PASSIVE_ROW_Y + i * PASSIVE_ROW_STEP;
            box.width = RIGHT_W;
            box.height = PASSIVE_ROW_H;
            box.setOnChange(value -> sendAction(YuleActions.TOGGLE_PASSIVE, index));
            passiveBoxes[i] = box;
            bindTooltip(box, () -> buildPassiveTooltip(passiveAt(index)));
        }
    }

    private YulePassive passiveAt(int index) {
        YulePassive[] passives = YulePassive.values();
        return passives[Math.max(0, Math.min(passives.length - 1, index))];
    }

    private void buildAccessTab() {
        accessModeBox = addToGroup(accessWidgets, new UiCheckbox(""));
        accessModeBox.x = RIGHT_X;
        accessModeBox.y = ACCESS_MODE_Y;
        accessModeBox.width = RIGHT_W;
        accessModeBox.height = 16;
        accessModeBox.setOnChange(value -> sendAction(YuleActions.TOGGLE_PRIVATE, 0));

        accessOwnerText = addToGroup(
            accessWidgets,
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        accessOwnerText.x = RIGHT_X;
        accessOwnerText.y = 75;
        accessOwnerText.width = RIGHT_W;
        accessOwnerText.height = 10;
        accessOwnerText.setTrimWidth(RIGHT_W);

        UiText playersHeading = addToGroup(
            accessWidgets,
            new UiText(tr("gui.thaumicyule.planner.access.players")).setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        playersHeading.x = RIGHT_X;
        playersHeading.y = 89;
        playersHeading.width = RIGHT_W - 10;
        playersHeading.height = 10;
        UiText playersHelp = addToGroup(
            accessWidgets,
            new UiText("?").setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        playersHelp.x = RIGHT_X + RIGHT_W - 7;
        playersHelp.y = 89;
        playersHelp.width = 8;
        playersHelp.height = 8;
        bindTooltip(playersHelp, this::buildAccessHelpTooltip);

        for (int row = 0; row < ACCESS_ROWS; row++) {
            final int rowIndex = row;
            UiCheckbox box = addToGroup(accessWidgets, new UiCheckbox(""));
            box.x = RIGHT_X;
            box.y = ACCESS_ROW_Y + row * ACCESS_ROW_H;
            box.width = RIGHT_W;
            box.height = ACCESS_ROW_H - 1;
            box.setOnChange(value -> toggleAccessCandidate(rowIndex));
            accessPlayerBoxes[row] = box;
            bindTooltip(box, this::buildAccessHelpTooltip);
        }

        previousPageButton = addToGroup(accessWidgets, new UiButton("<"));
        previousPageButton.x = RIGHT_X;
        previousPageButton.y = ACCESS_PAGE_Y;
        previousPageButton.width = 20;
        previousPageButton.height = 15;
        previousPageButton.setOnPress(() -> {
            if (accessPage > 0) {
                accessPage--;
            }
        });

        nextPageButton = addToGroup(accessWidgets, new UiButton(">"));
        nextPageButton.x = RIGHT_X + RIGHT_W - 20;
        nextPageButton.y = ACCESS_PAGE_Y;
        nextPageButton.width = 20;
        nextPageButton.height = 15;
        nextPageButton.setOnPress(() -> {
            TileEntityYulePlanner planner = getPlanner();
            if (planner != null) {
                int pageCount = pageCount(
                    planner.getCandidatePlayers()
                        .size());
                if (accessPage < pageCount - 1) {
                    accessPage++;
                }
            }
        });

        pageText = addToGroup(
            accessWidgets,
            new UiText("").setCentered(true)
                .setShadow(true)
                .setColor(UiTheme.TEXT));
        pageText.x = RIGHT_X;
        pageText.y = ACCESS_PAGE_Y + 3;
        pageText.width = RIGHT_W;
        pageText.height = 10;

        accessHintText = addToGroup(
            accessWidgets,
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        accessHintText.x = RIGHT_X;
        accessHintText.y = ACCESS_PAGE_Y;
        accessHintText.width = RIGHT_W;
        accessHintText.setWrapWidth(RIGHT_W);
    }

    private static int pageCount(int candidates) {
        return Math.max(1, (candidates + ACCESS_ROWS - 1) / ACCESS_ROWS);
    }

    private void selectTab(int index) {
        if (index < 0 || index >= tabButtons.length) {
            return;
        }
        tabIndex = index;
        for (int i = 0; i < tabButtons.length; i++) {
            tabButtons[i].setSelected(i == index);
        }
    }

    private void showGroup(List<UiComponent> group, boolean visible) {
        for (UiComponent widget : group) {
            widget.visible = visible;
        }
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        showGroup(effectsWidgets, tabIndex == 0);
        showGroup(passiveWidgets, tabIndex == 1);
        showGroup(accessWidgets, tabIndex == 2);
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return;
        }
        updateLeftColumn(planner);
        if (tabIndex == 0) {
            updateEffectsTab(planner);
        } else if (tabIndex == 1) {
            updatePassivesTab(planner);
        } else {
            updateAccessTab(planner);
        }
    }

    private void updateLeftColumn(TileEntityYulePlanner planner) {
        boolean active = planner.isRegionActive();
        boolean fortune = planner.isPassiveEnabled(YulePassive.FORTUNE);
        YuleMailboxRarity maxGift = YuleLoot.getMaxGiftRarity(planner.getMoodLevel(), fortune);
        if (active) {
            leftLines[0].setText(trf("gui.thaumicyule.planner.level", planner.getMoodLevel(), YuleFestival.MAX_LEVEL));
            leftLines[0].setColor(UiTheme.TEXT_SELECTED);
            leftLines[0].y = 45;
            leftLines[0].visible = true;
            moodProgress.visible = true;
            moodProgress.setFraction(YuleFestival.progress(planner.getMoodPoints()));
            moodProgress.setLabel("");
            moodProgress.setValue("");

            int next = planner.getPointsForNext();
            leftLines[1].setText(
                trf(
                    "gui.thaumicyule.planner.points",
                    planner.getMoodPoints(),
                    next < 0 ? planner.getMoodPoints() : next));
            leftLines[1].setColor(UiTheme.TEXT_MUTED);
            leftLines[1].y = 71;
            leftLines[1].setTrimWidth(LEFT_W);

            leftLines[2].setText(
                planner.getMoodLevel() >= YuleFestival.MAX_LEVEL ? tr("gui.thaumicyule.planner.maxlevel")
                    : trf("gui.thaumicyule.planner.tonext", planner.getPointsToNext()));
            leftLines[2].setColor(UiTheme.METRIC_WARN);
            leftLines[2].y = 82;
            leftLines[2].setWrapWidth(0);
            leftLines[2].setTrimWidth(LEFT_W);

            int size = planner.getRegionHalfExtent() * 2 + 1;
            leftLines[3].setText(trf("gui.thaumicyule.planner.region", size, size));
            leftLines[3].setColor(UiTheme.TEXT);
            leftLines[3].y = 93;
            leftLines[3].setTrimWidth(LEFT_W);

            leftLines[4].setText(trf("gui.thaumicyule.planner.buffrange", planner.getRegionHalfExtent()));
            leftLines[4].setColor(UiTheme.TEXT);
            leftLines[4].y = 104;
            leftLines[4].setTrimWidth(LEFT_W);

            leftLines[5].setText(trf("gui.thaumicyule.planner.gifts", planner.getGiftsCount(), planner.getGiftsMax()));
            leftLines[5].setColor(UiTheme.TEXT);
            leftLines[5].y = 115;
            leftLines[5].setTrimWidth(LEFT_W - 10);

            int seconds = Math.max(1, planner.getGiftIntervalTicks() / 20);
            leftLines[6].setText(trf("gui.thaumicyule.planner.spawn", seconds));
            leftLines[6].setColor(UiTheme.TEXT_MUTED);
            leftLines[6].y = 126;
            leftLines[6].setTrimWidth(LEFT_W);

            leftLines[7].setText(giftMaxText(maxGift));
            leftLines[7].setColor(UiTheme.TEXT);
            leftLines[7].y = 137;
            leftLines[7].setTrimWidth(LEFT_W);

            leftLines[8].setText(
                trf("gui.thaumicyule.planner.treelevel", planner.getTreeStage(), TileEntityYuleTree.MAX_STAGE));
            leftLines[8].setColor(UiTheme.TEXT);
            leftLines[8].y = 148;
            leftLines[8].setTrimWidth(LEFT_W);
            giftHelp.y = 114;
            for (int i = 0; i < leftLines.length; i++) {
                leftLines[i].visible = true;
            }
        } else {
            leftLines[0].setText(tr("gui.thaumicyule.planner.inactive"));
            leftLines[0].setColor(UiTheme.METRIC_WARN);
            leftLines[0].y = 45;
            leftLines[0].setTrimWidth(LEFT_W);
            leftLines[0].visible = true;
            moodProgress.visible = false;

            int size = planner.getRegionHalfExtent() * 2 + 1;
            leftLines[1].setText(trf("gui.thaumicyule.planner.region", size, size));
            leftLines[1].setColor(UiTheme.TEXT);
            leftLines[1].y = 57;
            leftLines[1].setTrimWidth(LEFT_W);

            leftLines[2].setText(tr("gui.thaumicyule.planner.status.notree"));
            leftLines[2].setColor(UiTheme.TEXT_MUTED);
            leftLines[2].y = 69;
            leftLines[2].setTrimWidth(0);
            leftLines[2].setWrapWidth(LEFT_W);
            leftLines[2].width = LEFT_W;
            leftLines[2].height = leftLines[2].wrappedHeight();

            leftLines[3].setText(trf("gui.thaumicyule.planner.treelevel", 0, TileEntityYuleTree.MAX_STAGE));
            leftLines[3].setColor(UiTheme.TEXT);
            leftLines[3].y = 95;
            leftLines[3].setTrimWidth(LEFT_W);

            leftLines[4].setText(trf("gui.thaumicyule.planner.gifts", 0, 0));
            leftLines[4].setColor(UiTheme.TEXT_MUTED);
            leftLines[4].y = 107;
            leftLines[4].setTrimWidth(LEFT_W);

            leftLines[5].setText(giftMaxText(maxGift));
            leftLines[5].setColor(UiTheme.TEXT);
            leftLines[5].y = 119;
            leftLines[5].setTrimWidth(LEFT_W);
            giftHelp.y = 118;
            for (int i = 1; i <= 5; i++) {
                leftLines[i].visible = true;
            }
            for (int i = 6; i < leftLines.length; i++) {
                leftLines[i].visible = false;
            }
        }

        breakdownRows[0]
            .setLabel(trf("gui.thaumicyule.planner.row.tree", planner.getTreeStage(), TileEntityYuleTree.MAX_STAGE));
        breakdownRows[0].setDescription("+" + planner.getTreePoints());
        breakdownRows[1].setLabel(
            trf("gui.thaumicyule.planner.row.ornaments", planner.getOrnamentCount(), YuleTreeSlots.TOPPER_SLOT + 1));
        breakdownRows[1].setDescription("+" + planner.getOrnamentPoints());
        breakdownRows[2]
            .setLabel(trf("gui.thaumicyule.planner.row.tables", planner.getTableCount(), planner.getTableCap()));
        breakdownRows[2].setDescription("+" + planner.getTablePoints());
        breakdownRows[3].setLabel(
            trf(
                "gui.thaumicyule.planner.row.decorations",
                planner.getDecorationCount(),
                YuleFestival.getDecorationCap(planner.getMoodLevel())));
        breakdownRows[3].setDescription("+" + planner.getDecorationPoints());
        breakdownRows[4].setLabel(
            trf(
                "gui.thaumicyule.planner.row.snow",
                planner.getSnowCount(),
                YuleFestival.getSnowCap(planner.getMoodLevel())));
        breakdownRows[4].setDescription("+" + planner.getSnowPoints());
        totalPointsText.setText(trf("gui.thaumicyule.planner.row.total", planner.getMoodPoints()));
        regionButton.setLabel(
            tr(
                YuleRegionRenderer.isActiveAt(tileX, tileY, tileZ) ? "gui.thaumicyule.planner.hideregion"
                    : "gui.thaumicyule.planner.showregion"));
    }

    private String giftMaxText(YuleMailboxRarity rarity) {
        String name = rarity.getRarity()
            .getColor() + tr(rarity.getNameKey());
        return trf("gui.thaumicyule.planner.giftmax", name);
    }

    private void updateEffectsTab(TileEntityYulePlanner planner) {
        effectPointsText.setText(
            trf(
                "gui.thaumicyule.planner.effects.points",
                planner.getAvailableEffectPoints(),
                planner.getTotalEffectPoints()));
        effectPointsText.setColor(planner.getAvailableEffectPoints() > 0 ? UiTheme.TEXT_SELECTED : UiTheme.TEXT_MUTED);
        effectSelectedText.setText(
            trf(
                "gui.thaumicyule.planner.effects.selected",
                planner.getSelectedEffectCount(),
                planner.getMaxSelectedEffects()));
        YuleEffect[] effects = YuleEffect.values();
        for (int i = 0; i < effects.length; i++) {
            YuleEffect effect = effects[i];
            boolean unlocked = effect.isUnlocked(planner.getMoodLevel());
            boolean selected = unlocked && planner.isEffectSelected(effect);
            UiOptionRow row = effectRows[i];
            UiHorizontalLayout control = (UiHorizontalLayout) row.getControl();
            control.visible = unlocked;
            String prefix = unlocked ? (selected ? "\u00A7e" : "") : "\u00A77";
            String suffix = unlocked ? ""
                : " " + trf("gui.thaumicyule.planner.effects.unlockshort", effect.getUnlockLevel());
            row.setLabel(prefix + tr(effect.getNameKey()) + suffix);
            if (unlocked) {
                int displayLevel = planner.getEffectDisplayLevel(effect);
                boolean canDown = displayLevel > 1;
                boolean canUp = displayLevel < YuleEffect.MAX_LEVEL && planner.getAvailableEffectPoints() > 0;
                effectDownButtons[i].enabled = canDown;
                effectUpButtons[i].enabled = canUp;
                effectLevelLabels[i].setText(String.valueOf(displayLevel));
                effectLevelLabels[i].setColor(selected ? UiTheme.TEXT_SELECTED : UiTheme.TEXT);
            }
        }
    }

    private void updatePassivesTab(TileEntityYulePlanner planner) {
        int active = 0;
        for (YulePassive passive : YulePassive.values()) {
            if (planner.isPassiveEnabled(passive)) {
                active++;
            }
        }
        passiveActiveText.setText(trf("gui.thaumicyule.planner.passives.active", active, YulePassive.values().length));
        passiveActiveText.setColor(UiTheme.TEXT_SELECTED);
        YulePassive[] passives = YulePassive.values();
        int moodLevel = planner.getMoodLevel();
        for (int i = 0; i < passives.length; i++) {
            YulePassive passive = passives[i];
            boolean unlocked = passive.isUnlocked(moodLevel);
            boolean enabled = unlocked && planner.isPassiveEnabled(passive);
            UiCheckbox box = passiveBoxes[i];
            box.setChecked(enabled);
            box.enabled = unlocked;
            if (!unlocked) {
                box.setLabel(
                    "\u00A77" + tr(passive.getNameKey())
                        + " "
                        + trf("gui.thaumicyule.planner.passive.lockshort", passive.getUnlockLevel()));
            } else {
                String status = tr(
                    enabled ? "gui.thaumicyule.planner.passive.on" : "gui.thaumicyule.planner.passive.off");
                box.setLabel(
                    (enabled ? "\u00A7e" : "") + tr(passive.getNameKey())
                        + " - "
                        + (enabled ? "\u00A7a" : "\u00A77")
                        + status);
            }
        }
    }

    private void updateAccessTab(TileEntityYulePlanner planner) {
        EntityPlayer player = mc != null ? mc.thePlayer : null;
        boolean canManage = planner.canManageAccess(player);
        boolean privateMode = planner.isPrivateAccess();
        accessModeBox.enabled = canManage;
        accessModeBox.setChecked(privateMode);
        accessModeBox.setLabel(
            trf(
                "gui.thaumicyule.planner.access.mode",
                tr(privateMode ? "gui.thaumicyule.planner.access.private" : "gui.thaumicyule.planner.access.public")));
        accessOwnerText.setText(
            trf(
                "gui.thaumicyule.planner.access.owner",
                planner.getOwner()
                    .isEmpty() ? "-" : planner.getOwner()));

        List<String> candidates = planner.getCandidatePlayers();
        int pages = pageCount(candidates.size());
        accessPage = Math.max(0, Math.min(accessPage, pages - 1));
        for (int row = 0; row < ACCESS_ROWS; row++) {
            UiCheckbox box = accessPlayerBoxes[row];
            int index = accessPage * ACCESS_ROWS + row;
            if (index >= candidates.size()) {
                box.visible = false;
                continue;
            }
            String name = candidates.get(index);
            boolean ownerRow = planner.isOwnerName(name);
            boolean allowed = ownerRow || planner.isAllowedPlayerName(name);
            box.visible = true;
            box.setChecked(allowed);
            box.enabled = canManage && !ownerRow;
            box.setLabel(name + (ownerRow ? " (" + tr("gui.thaumicyule.planner.access.owner_tag") + ")" : ""));
        }
        boolean multiPage = pages > 1;
        previousPageButton.visible = multiPage;
        nextPageButton.visible = multiPage;
        pageText.visible = multiPage;
        if (multiPage) {
            previousPageButton.enabled = accessPage > 0;
            nextPageButton.enabled = accessPage < pages - 1;
            pageText.setText((accessPage + 1) + "/" + pages);
        }
        String hintKey = !canManage ? "gui.thaumicyule.planner.access.notowner"
            : (privateMode ? "gui.thaumicyule.planner.access.private_hint"
                : "gui.thaumicyule.planner.access.public_hint");
        accessHintText.setText(tr(hintKey));
        accessHintText.y = multiPage ? ACCESS_PAGE_Y + 14 : ACCESS_PAGE_Y;
        accessHintText.height = accessHintText.wrappedHeight();
    }

    private void toggleAccessCandidate(int rowIndex) {
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null || mc == null || mc.thePlayer == null) {
            return;
        }
        if (!planner.canManageAccess(mc.thePlayer)) {
            return;
        }
        List<String> candidates = planner.getCandidatePlayers();
        int index = accessPage * ACCESS_ROWS + rowIndex;
        if (index < 0 || index >= candidates.size()) {
            return;
        }
        String name = candidates.get(index);
        if (!planner.isOwnerName(name)) {
            sendAction(YuleActions.TOGGLE_ACCESS, 0, name);
        }
    }

    @Override
    protected boolean onUnhandledClick(int mouseX, int mouseY, int button) {
        if (button != 0 || tabIndex != 0) {
            return false;
        }
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return false;
        }
        if (mouseX < RIGHT_X || mouseX >= RIGHT_X + RIGHT_W) {
            return false;
        }
        YuleEffect[] effects = YuleEffect.values();
        for (int i = 0; i < effects.length; i++) {
            int rowY = EFFECT_ROW_Y + i * EFFECT_ROW_STEP;
            if (mouseY >= rowY && mouseY < rowY + EFFECT_ROW_H) {
                if (effects[i].isUnlocked(planner.getMoodLevel())) {
                    sendAction(YuleActions.TOGGLE_EFFECT, i);
                }
                return true;
            }
        }
        return false;
    }

    private List<String> buildRegionTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add(
            "\u00A7e" + tr(
                YuleRegionRenderer.isActiveAt(tileX, tileY, tileZ) ? "gui.thaumicyule.planner.hideregion"
                    : "gui.thaumicyule.planner.showregion"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.planner.showregion.help"), 220);
        return lines;
    }

    private List<String> buildBreakdownRowTooltip(int index) {
        List<String> lines = new ArrayList<String>();
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return lines;
        }
        String key;
        int count;
        switch (index) {
            case 0:
                key = "gui.thaumicyule.planner.row.tree.help";
                count = planner.getTreePoints();
                break;
            case 1:
                key = "gui.thaumicyule.planner.row.ornaments.help";
                count = planner.getOrnamentPoints();
                break;
            case 2:
                key = "gui.thaumicyule.planner.row.tables.help";
                count = planner.getTableCount();
                break;
            case 3:
                key = "gui.thaumicyule.planner.row.decorations.help";
                count = planner.getDecorationCount();
                break;
            default:
                key = "gui.thaumicyule.planner.row.snow.help";
                count = planner.getSnowCount();
                break;
        }
        YuleGuiUtil.addWrapped(lines, fontRendererObj, trf(key, count), 220);
        return lines;
    }

    private List<String> buildGiftHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.gift.help.title"));
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return lines;
        }
        boolean fortune = planner.isPassiveEnabled(YulePassive.FORTUNE);
        int moodLevel = Math.max(1, planner.getMoodLevel());
        int effectiveLevel = YuleLoot.getEffectiveGiftLevel(moodLevel, fortune);
        lines.add("\u00A7f" + trf("gui.thaumicyule.planner.gift.help.chances", effectiveLevel));
        int[] chances = YuleLoot.getChances(YuleLoot.Source.GIFT, effectiveLevel);
        for (YuleMailboxRarity rarity : YuleMailboxRarity.values()) {
            String chance = rarity.isUnlocked(effectiveLevel) ? chances[rarity.ordinal()] + "%"
                : trf("gui.thaumicyule.mailbox.lockedlevel", rarity.getUnlockLevel());
            lines.add(
                rarity.getRarity()
                    .getColor() + tr(rarity.getNameKey())
                    + " \u00A7f"
                    + chance);
        }
        YuleGuiUtil.addWrapped(lines, fontRendererObj, "\u00A77" + tr("gui.thaumicyule.loot.details"), 220);
        return lines;
    }

    private List<String> buildMoodHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.section.festival"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.planner.mood.help"), 220);
        return lines;
    }

    private List<String> buildBreakdownHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.section.breakdown"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.planner.breakdown.help"), 220);
        return lines;
    }

    private List<String> buildEffectsHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.tab.effects"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.planner.effects.help"), 220);
        return lines;
    }

    private List<String> buildPassivesHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.tab.passives"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.planner.passives.help"), 220);
        return lines;
    }

    private List<String> buildAccessHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.tab.access"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.planner.access.help"), 220);
        return lines;
    }

    private List<String> buildEffectTooltip(YuleEffect effect) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr(effect.getNameKey()));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, "\u00A77" + tr(effect.getDescriptionKey()), 220);
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return lines;
        }
        boolean unlocked = effect.isUnlocked(planner.getMoodLevel());
        if (!unlocked) {
            lines.add("\u00A7c" + trf("gui.thaumicyule.planner.effects.locked", effect.getUnlockLevel()));
            return lines;
        }
        boolean selected = planner.isEffectSelected(effect);
        lines.add(
            "\u00A77"
                + tr(
                    selected ? "gui.thaumicyule.planner.effects.selectedstate"
                        : "gui.thaumicyule.planner.effects.notselected")
                + " - "
                + tr("gui.thaumicyule.planner.effects.clicktoggle"));
        lines.add(
            "\u00A77" + trf(
                "gui.thaumicyule.planner.effects.levelinfo",
                planner.getEffectDisplayLevel(effect),
                YuleEffect.MAX_LEVEL));
        if (!selected && planner.getSelectedEffectCount() >= planner.getMaxSelectedEffects()) {
            lines.add("\u00A7c" + tr("gui.thaumicyule.planner.effects.full"));
        }
        return lines;
    }

    private List<String> buildPassiveTooltip(YulePassive passive) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr(passive.getNameKey()));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, "\u00A77" + tr(passive.getDescriptionKey()), 220);
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return lines;
        }
        boolean unlocked = passive.isUnlocked(planner.getMoodLevel());
        if (!unlocked) {
            lines.add("\u00A7c" + trf("gui.thaumicyule.planner.passive.locked", passive.getUnlockLevel()));
        } else {
            boolean enabled = planner.isPassiveEnabled(passive);
            lines.add(
                "\u00A77" + tr(enabled ? "gui.thaumicyule.planner.passive.on" : "gui.thaumicyule.planner.passive.off")
                    + " - "
                    + tr("gui.thaumicyule.planner.effects.clicktoggle"));
        }
        return lines;
    }
}
