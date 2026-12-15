package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.client.render.YuleRegionRenderer;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTabs;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Holiday Planning Table screen: mood level, breakdown and 3D region on the left; tabbed Holiday Effects (selectable
 * vanilla potion effects with point-funded levels) and Passive upgrades on the right.
 */
public class GuiYulePlanner extends GuiYuleBase {

    private static final int REGION_BUTTON = 1;
    private static final int LEFT_X = 14;
    private static final int LEFT_W = 160;
    private static final int RIGHT_X = 186;
    private static final int RIGHT_W = 160;

    private static final int EFFECT_ROW_Y = 78;
    private static final int EFFECT_ROW_STEP = 15;
    private static final int EFFECT_ROW_H = 13;
    private static final int ARROW_W = 11;
    private static final int LEFT_ARROW_OFF = 104;
    private static final int RIGHT_ARROW_OFF = 139;
    private static final int LEVEL_CENTER_OFF = 126;

    private static final int PASSIVE_ROW_Y = 72;
    private static final int PASSIVE_ROW_STEP = 20;
    private static final int PASSIVE_ROW_H = 17;

    private YuleUiTabs tabs;
    private int tabIndex;

    public GuiYulePlanner(int x, int y, int z) {
        super(x, y, z);
        this.xSize = 360;
        this.ySize = 304;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.planner.title";
    }

    @Override
    public void initGui() {
        super.initGui();
        tabs = new YuleUiTabs(
            new String[] { "gui.thaumicyule.planner.tab.effects", "gui.thaumicyule.planner.tab.passives" },
            guiLeft + RIGHT_X,
            guiTop + 34,
            RIGHT_W,
            16,
            4);
        tabs.setSelected(tabIndex);
    }

    private TileEntityYulePlanner getPlanner() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        return tile instanceof TileEntityYulePlanner ? (TileEntityYulePlanner) tile : null;
    }

    @Override
    protected void buildButtons() {
        addButton(REGION_BUTTON, LEFT_X, 260, LEFT_W, 20, "gui.thaumicyule.planner.showregion");
        updateRegionButton();
    }

    private void updateRegionButton() {
        YuleUiButton button = getButton(REGION_BUTTON);
        if (button == null) {
            return;
        }
        button.setLiteralText(
            tr(
                YuleRegionRenderer.isActiveAt(tileX, tileY, tileZ) ? "gui.thaumicyule.planner.hideregion"
                    : "gui.thaumicyule.planner.showregion"));
    }

    @Override
    protected void onButton(int id) {
        if (id == REGION_BUTTON) {
            YuleRegionRenderer.toggle(tileX, tileY, tileZ);
            updateRegionButton();
        }
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return;
        }
        drawLeftColumn(planner, mouseX, mouseY);
        drawRightColumn(planner, mouseX, mouseY);
    }

    private void drawLeftColumn(TileEntityYulePlanner planner, int mouseX, int mouseY) {
        int x = guiLeft + LEFT_X;
        int y = guiTop;
        YuleUiDraw
            .sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.section.festival"), x, y + 35, LEFT_W - 14);
        addHelpIcon(mouseX, mouseY, LEFT_X + LEFT_W - 11, 34, buildMoodHelpTooltip());
        boolean active = planner.isRegionActive();
        if (active) {
            fontRendererObj.drawString(
                trf("gui.thaumicyule.planner.level", planner.getMoodLevel(), YuleFestival.MAX_LEVEL),
                x,
                y + 48,
                YuleUiTheme.GOLD_LIGHT);
            YuleUiDraw.bar(x, y + 61, LEFT_W, 6, YuleFestival.progress(planner.getMoodPoints()), YuleUiTheme.BAR_FILL);
            int next = planner.getPointsForNext();
            fontRendererObj.drawString(
                trf(
                    "gui.thaumicyule.planner.points",
                    planner.getMoodPoints(),
                    next < 0 ? planner.getMoodPoints() : next),
                x,
                y + 71,
                YuleUiTheme.MUTED);
            String nextText = planner.getMoodLevel() >= YuleFestival.MAX_LEVEL ? tr("gui.thaumicyule.planner.maxlevel")
                : trf("gui.thaumicyule.planner.tonext", planner.getPointsToNext());
            fontRendererObj.drawString(nextText, x, y + 83, YuleUiTheme.WARM);
            int size = planner.getRegionHalfExtent() * 2 + 1;
            fontRendererObj.drawString(trf("gui.thaumicyule.planner.region", size, size), x, y + 96, YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                trf("gui.thaumicyule.planner.buffrange", planner.getRegionHalfExtent()),
                x,
                y + 108,
                YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                trf("gui.thaumicyule.planner.gifts", planner.getGiftsCount(), planner.getGiftsMax()),
                x,
                y + 120,
                YuleUiTheme.TEXT);
            int seconds = Math.max(1, planner.getGiftIntervalTicks() / 20);
            fontRendererObj.drawString(trf("gui.thaumicyule.planner.spawn", seconds), x, y + 132, YuleUiTheme.MUTED);
        } else {
            fontRendererObj.drawString(tr("gui.thaumicyule.planner.inactive"), x, y + 48, YuleUiTheme.WARM);
            int size = planner.getRegionHalfExtent() * 2 + 1;
            fontRendererObj.drawString(trf("gui.thaumicyule.planner.region", size, size), x, y + 62, YuleUiTheme.TEXT);
            YuleUiDraw.wrapped(
                fontRendererObj,
                tr("gui.thaumicyule.planner.status.notree"),
                x,
                y + 78,
                LEFT_W,
                YuleUiTheme.MUTED);
            fontRendererObj.drawString(
                trf("gui.thaumicyule.planner.treelevel", 0, TileEntityYuleTree.MAX_STAGE),
                x,
                y + 116,
                YuleUiTheme.TEXT);
            fontRendererObj.drawString(trf("gui.thaumicyule.planner.gifts", 0, 0), x, y + 128, YuleUiTheme.MUTED);
        }
        if (active) {
            fontRendererObj.drawString(
                trf("gui.thaumicyule.planner.treelevel", planner.getTreeStage(), TileEntityYuleTree.MAX_STAGE),
                x,
                y + 144,
                YuleUiTheme.TEXT);
        }

        YuleUiDraw
            .sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.section.breakdown"), x, y + 158, LEFT_W - 14);
        addHelpIcon(mouseX, mouseY, LEFT_X + LEFT_W - 11, 157, buildBreakdownHelpTooltip());
        int rowY = y + 171;
        drawBreakdownRow(
            x,
            rowY,
            LEFT_W,
            tr("gui.thaumicyule.planner.row.tree"),
            planner.getTreePoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.tree.help",
            planner.getTreePoints());
        drawBreakdownRow(
            x,
            rowY + 15,
            LEFT_W,
            tr("gui.thaumicyule.planner.row.ornaments"),
            planner.getOrnamentPoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.ornaments.help",
            planner.getOrnamentPoints());
        drawBreakdownRow(
            x,
            rowY + 30,
            LEFT_W,
            trf(
                "gui.thaumicyule.planner.row.tables",
                planner.getTableCount(),
                YuleFestival.TABLE_CAP,
                planner.getSetTableCount()),
            planner.getTablePoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.tables.help",
            planner.getTableCount());
        drawBreakdownRow(
            x,
            rowY + 45,
            LEFT_W,
            trf(
                "gui.thaumicyule.planner.row.decorations",
                planner.getDecorationCount(),
                YuleFestival.getDecorationCap(planner.getMoodLevel())),
            planner.getDecorationPoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.decorations.help",
            planner.getDecorationCount());
        drawBreakdownRow(
            x,
            rowY + 60,
            LEFT_W,
            trf(
                "gui.thaumicyule.planner.row.snow",
                planner.getSnowCount(),
                YuleFestival.getSnowCap(planner.getMoodLevel())),
            planner.getSnowPoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.snow.help",
            planner.getSnowCount());
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.row.total", planner.getMoodPoints()),
            x,
            rowY + 78,
            YuleUiTheme.GOLD_LIGHT);
    }

    private void drawBreakdownRow(int x, int y, int width, String label, int points, int mouseX, int mouseY,
        String helpKey, int count) {
        boolean hovered = YuleUiTooltip.isOver(mouseX, mouseY, x, y, width, 14);
        YuleUiPanel.drawRow(x, y, width, 14, false, hovered);
        fontRendererObj.drawString(label, x + 5, y + 3, YuleUiTheme.TEXT);
        String pts = "+" + points;
        fontRendererObj
            .drawString(pts, x + width - 5 - fontRendererObj.getStringWidth(pts), y + 3, YuleUiTheme.GOLD_LIGHT);
        if (hovered) {
            List<String> lines = new ArrayList<String>();
            addTooltipWrapped(lines, trf(helpKey, count));
            pendingTooltip = lines;
        }
    }

    private void drawRightColumn(TileEntityYulePlanner planner, int mouseX, int mouseY) {
        if (tabs != null) {
            tabs.draw(fontRendererObj, mouseX, mouseY);
        }
        if (tabs == null || tabs.getSelected() == 0) {
            drawEffectsTab(planner, mouseX, mouseY);
        } else {
            drawPassivesTab(planner, mouseX, mouseY);
        }
    }

    private void drawEffectsTab(TileEntityYulePlanner planner, int mouseX, int mouseY) {
        int x = guiLeft + RIGHT_X;
        int y = guiTop;
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        fontRendererObj.drawString(
            trf(
                "gui.thaumicyule.planner.effects.points",
                planner.getAvailableEffectPoints(),
                planner.getTotalEffectPoints()),
            x,
            y + 55,
            planner.getAvailableEffectPoints() > 0 ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.MUTED);
        fontRendererObj.drawString(
            trf(
                "gui.thaumicyule.planner.effects.selected",
                planner.getSelectedEffectCount(),
                planner.getMaxSelectedEffects()),
            x,
            y + 65,
            YuleUiTheme.TEXT);
        addHelpIcon(mouseX, mouseY, RIGHT_X + RIGHT_W - 11, 54, buildEffectsHelpTooltip());

        YuleEffect[] effects = YuleEffect.values();
        for (int i = 0; i < effects.length; i++) {
            YuleEffect effect = effects[i];
            int rowY = EFFECT_ROW_Y + i * EFFECT_ROW_STEP;
            boolean unlocked = effect.isUnlocked(planner.getMoodLevel());
            boolean selected = unlocked && planner.isEffectSelected(effect);
            boolean hovered = YuleUiTooltip.isOver(relMouseX, relMouseY, RIGHT_X, rowY, RIGHT_W, EFFECT_ROW_H);
            int sy = y + rowY;
            YuleUiPanel.drawRow(x, sy, RIGHT_W, EFFECT_ROW_H, selected, hovered && unlocked);
            int color = unlocked ? (0xFF000000 | (effect.getPotion()
                .getLiquidColor() & 0xFFFFFF)) : 0xFF555555;
            YuleUiDraw.rect(x + 4, sy + 3, x + 11, sy + 10, color);
            int nameColor = unlocked ? (selected ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT) : YuleUiTheme.MUTED;
            String name = fontRendererObj.trimStringToWidth(tr(effect.getNameKey()), unlocked ? 88 : 110);
            fontRendererObj.drawString(name, x + 14, sy + 2, nameColor);
            if (!unlocked) {
                String locked = trf("gui.thaumicyule.planner.effects.unlockshort", effect.getUnlockLevel());
                fontRendererObj.drawString(
                    locked,
                    x + RIGHT_W - 4 - fontRendererObj.getStringWidth(locked),
                    sy + 2,
                    YuleUiTheme.MUTED);
            } else {
                int displayLevel = planner.getEffectDisplayLevel(effect);
                boolean canDown = displayLevel > 1;
                boolean canUp = displayLevel < YuleEffect.MAX_LEVEL && planner.getAvailableEffectPoints() > 0;
                boolean leftHover = YuleUiTooltip
                    .isOver(relMouseX, relMouseY, RIGHT_X + LEFT_ARROW_OFF, rowY, ARROW_W, EFFECT_ROW_H);
                boolean rightHover = YuleUiTooltip
                    .isOver(relMouseX, relMouseY, RIGHT_X + RIGHT_ARROW_OFF, rowY, ARROW_W, EFFECT_ROW_H);
                drawArrowButton(x + LEFT_ARROW_OFF, sy + 1, "<", canDown, leftHover && canDown);
                drawArrowButton(x + RIGHT_ARROW_OFF, sy + 1, ">", canUp, rightHover && canUp);
                String level = String.valueOf(displayLevel);
                YuleUiDraw.centered(
                    fontRendererObj,
                    level,
                    x + LEVEL_CENTER_OFF + 5,
                    sy + 2,
                    selected ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT);
            }
            if (hovered) {
                pendingTooltip = buildEffectTooltip(planner, effect, unlocked, selected);
            }
        }
    }

    private void drawArrowButton(int x, int y, String symbol, boolean enabled, boolean hovered) {
        int border = enabled ? (hovered ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.BORDER) : YuleUiTheme.BORDER;
        YuleUiDraw.rect(x, y, x + 11, y + 11, border);
        YuleUiDraw
            .rect(x + 1, y + 1, x + 10, y + 10, hovered && enabled ? YuleUiTheme.HOVER_FILL : YuleUiTheme.PANEL_INNER);
        YuleUiDraw.centered(
            fontRendererObj,
            symbol,
            x + 5,
            y + 2,
            enabled ? (hovered ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT) : YuleUiTheme.MUTED);
    }

    private void drawPassivesTab(TileEntityYulePlanner planner, int mouseX, int mouseY) {
        int x = guiLeft + RIGHT_X;
        int y = guiTop;
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        int active = 0;
        for (YulePassive passive : YulePassive.values()) {
            if (planner.isPassiveEnabled(passive)) {
                active++;
            }
        }
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.passives.active", active, YulePassive.values().length),
            x,
            y + 55,
            YuleUiTheme.GOLD_LIGHT);
        addHelpIcon(mouseX, mouseY, RIGHT_X + RIGHT_W - 11, 54, buildPassivesHelpTooltip());

        YulePassive[] passives = YulePassive.values();
        int moodLevel = planner.getMoodLevel();
        for (int i = 0; i < passives.length; i++) {
            YulePassive passive = passives[i];
            int rowY = PASSIVE_ROW_Y + i * PASSIVE_ROW_STEP;
            int sy = y + rowY;
            boolean unlocked = passive.isUnlocked(moodLevel);
            boolean enabled = unlocked && planner.isPassiveEnabled(passive);
            boolean hovered = YuleUiTooltip.isOver(relMouseX, relMouseY, RIGHT_X, rowY, RIGHT_W, PASSIVE_ROW_H);
            YuleUiPanel.drawRow(x, sy, RIGHT_W, PASSIVE_ROW_H, enabled, hovered && unlocked);
            int boxX = x + 5;
            int boxY = sy + 5;
            YuleUiDraw.rect(boxX, boxY, boxX + 7, boxY + 7, unlocked ? YuleUiTheme.GOLD : YuleUiTheme.BORDER);
            YuleUiDraw.rect(boxX + 1, boxY + 1, boxX + 6, boxY + 6, YuleUiTheme.BAR_BG);
            if (enabled) {
                YuleUiDraw.rect(boxX + 2, boxY + 2, boxX + 5, boxY + 5, YuleUiTheme.SUCCESS);
            }
            int textColor = unlocked ? (enabled ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT) : YuleUiTheme.MUTED;
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(tr(passive.getNameKey()), 104),
                x + 17,
                sy + 4,
                textColor);
            if (!unlocked) {
                String locked = trf("gui.thaumicyule.planner.passive.lockshort", passive.getUnlockLevel());
                fontRendererObj.drawString(
                    locked,
                    x + RIGHT_W - 4 - fontRendererObj.getStringWidth(locked),
                    sy + 4,
                    YuleUiTheme.MUTED);
            } else {
                String status = tr(
                    enabled ? "gui.thaumicyule.planner.passive.on" : "gui.thaumicyule.planner.passive.off");
                fontRendererObj.drawString(
                    status,
                    x + RIGHT_W - 4 - fontRendererObj.getStringWidth(status),
                    sy + 4,
                    enabled ? YuleUiTheme.SUCCESS : YuleUiTheme.MUTED);
            }
            if (hovered) {
                pendingTooltip = buildPassiveTooltip(passive, unlocked, enabled);
            }
        }
    }

    private List<String> buildMoodHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.section.festival"));
        addTooltipWrapped(lines, tr("gui.thaumicyule.planner.mood.help"));
        return lines;
    }

    private List<String> buildBreakdownHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.section.breakdown"));
        addTooltipWrapped(lines, tr("gui.thaumicyule.planner.breakdown.help"));
        return lines;
    }

    private List<String> buildEffectsHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.tab.effects"));
        addTooltipWrapped(lines, tr("gui.thaumicyule.planner.effects.help"));
        return lines;
    }

    private List<String> buildPassivesHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.tab.passives"));
        addTooltipWrapped(lines, tr("gui.thaumicyule.planner.passives.help"));
        return lines;
    }

    private List<String> buildEffectTooltip(TileEntityYulePlanner planner, YuleEffect effect, boolean unlocked,
        boolean selected) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr(effect.getNameKey()));
        addTooltipWrapped(lines, "\u00A77" + tr(effect.getDescriptionKey()));
        if (!unlocked) {
            lines.add("\u00A7c" + trf("gui.thaumicyule.planner.effects.locked", effect.getUnlockLevel()));
            return lines;
        }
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

    private List<String> buildPassiveTooltip(YulePassive passive, boolean unlocked, boolean enabled) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr(passive.getNameKey()));
        addTooltipWrapped(lines, "\u00A77" + tr(passive.getDescriptionKey()));
        if (!unlocked) {
            lines.add("\u00A7c" + trf("gui.thaumicyule.planner.passive.locked", passive.getUnlockLevel()));
        } else {
            lines.add(
                "\u00A77" + tr(enabled ? "gui.thaumicyule.planner.passive.on" : "gui.thaumicyule.planner.passive.off")
                    + " - "
                    + tr("gui.thaumicyule.planner.effects.clicktoggle"));
        }
        return lines;
    }

    @Override
    protected boolean onCustomClick(int mouseX, int mouseY) {
        if (tabs != null) {
            int clicked = tabs.mouseClicked(mouseX, mouseY);
            if (clicked >= 0) {
                tabIndex = clicked;
                playClick();
                return true;
            }
        }
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return false;
        }
        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;
        if (tabs == null || tabs.getSelected() == 0) {
            YuleEffect[] effects = YuleEffect.values();
            for (int i = 0; i < effects.length; i++) {
                int rowY = EFFECT_ROW_Y + i * EFFECT_ROW_STEP;
                if (!YuleUiTooltip.isOver(relX, relY, RIGHT_X, rowY, RIGHT_W, EFFECT_ROW_H)) {
                    continue;
                }
                YuleEffect effect = effects[i];
                if (!effect.isUnlocked(planner.getMoodLevel())) {
                    return true;
                }
                int localX = relX - RIGHT_X;
                int action;
                if (localX >= LEFT_ARROW_OFF && localX < LEFT_ARROW_OFF + ARROW_W) {
                    action = YuleActions.EFFECT_LEVEL_DOWN;
                } else if (localX >= RIGHT_ARROW_OFF && localX < RIGHT_ARROW_OFF + ARROW_W) {
                    action = YuleActions.EFFECT_LEVEL_UP;
                } else {
                    action = YuleActions.TOGGLE_EFFECT;
                }
                playClick();
                sendAction(action, i);
                return true;
            }
        } else {
            YulePassive[] passives = YulePassive.values();
            for (int i = 0; i < passives.length; i++) {
                int rowY = PASSIVE_ROW_Y + i * PASSIVE_ROW_STEP;
                if (YuleUiTooltip.isOver(relX, relY, RIGHT_X, rowY, RIGHT_W, PASSIVE_ROW_H)) {
                    if (passives[i].isUnlocked(planner.getMoodLevel())) {
                        playClick();
                        sendAction(YuleActions.TOGGLE_PASSIVE, i);
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
