package com.marrybye.thaumicyule.client.gui;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.client.render.YuleRegionRenderer;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.game.YuleBlessing;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/** Holiday Planning Table screen: mood level and breakdown, region size, gifts, 3D toggle, blessing and passives. */
public class GuiYulePlanner extends GuiYuleBase {

    private static final int REGION_BUTTON = 1;
    private static final int LEFT_X = 14;
    private static final int LEFT_W = 160;
    private static final int RIGHT_X = 186;
    private static final int RIGHT_W = 160;

    private static final int BLESSING_Y = 48;
    private static final int BLESSING_H = 22;
    private static final int BLESSING_STEP = 24;

    private static final int PASSIVE_HEADER_Y = 127;
    private static final int PASSIVE_Y = 140;
    private static final int PASSIVE_H = 29;
    private static final int PASSIVE_STEP = 29;

    public GuiYulePlanner(int x, int y, int z) {
        super(x, y, z);
        this.xSize = 360;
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
        drawLeftColumn(planner);
        drawRightColumn(planner, mouseX - guiLeft, mouseY - guiTop);
    }

    private void drawLeftColumn(TileEntityYulePlanner planner) {
        int x = guiLeft + LEFT_X;
        int y = guiTop;
        YuleUiDraw.sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.section.festival"), x, y + 35, LEFT_W);
        boolean active = planner.isRegionActive() && planner.getMoodLevel() > 0;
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

        YuleUiDraw.sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.section.breakdown"), x, y + 158, LEFT_W);
        int rowY = y + 171;
        drawBreakdownRow(x, rowY, LEFT_W, tr("gui.thaumicyule.planner.row.tree"), planner.getTreePoints());
        drawBreakdownRow(
            x,
            rowY + 15,
            LEFT_W,
            tr("gui.thaumicyule.planner.row.ornaments"),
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
            planner.getTablePoints());
        drawBreakdownRow(
            x,
            rowY + 45,
            LEFT_W,
            trf("gui.thaumicyule.planner.row.decorations", planner.getDecorationCount(), YuleFestival.DECORATION_CAP),
            planner.getDecorationPoints());
        drawBreakdownRow(
            x,
            rowY + 60,
            LEFT_W,
            trf("gui.thaumicyule.planner.row.snow", planner.getSnowCount(), YuleFestival.SNOW_CAP),
            planner.getSnowPoints());
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.row.total", planner.getMoodPoints()),
            x,
            rowY + 78,
            YuleUiTheme.GOLD_LIGHT);
    }

    private void drawBreakdownRow(int x, int y, int width, String label, int points) {
        YuleUiPanel.drawRow(x, y, width, 14, false, false);
        fontRendererObj.drawString(label, x + 5, y + 3, YuleUiTheme.TEXT);
        String pts = "+" + points;
        fontRendererObj
            .drawString(pts, x + width - 5 - fontRendererObj.getStringWidth(pts), y + 3, YuleUiTheme.GOLD_LIGHT);
    }

    private void drawRightColumn(TileEntityYulePlanner planner, int relX, int relY) {
        int x = guiLeft + RIGHT_X;
        int y = guiTop;
        YuleUiDraw.sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.section.blessing"), x, y + 35, RIGHT_W);
        YuleBlessing[] blessings = YuleBlessing.values();
        int selected = planner.getBlessingIndex() % blessings.length;
        for (int i = 0; i < blessings.length; i++) {
            int rowY = y + BLESSING_Y + i * BLESSING_STEP;
            boolean hovered = relX >= RIGHT_X && relX < RIGHT_X + RIGHT_W
                && relY >= BLESSING_Y + i * BLESSING_STEP
                && relY < BLESSING_Y + i * BLESSING_STEP + BLESSING_H;
            boolean isSelected = i == selected;
            YuleUiPanel.drawRow(x, rowY, RIGHT_W, BLESSING_H, isSelected, hovered);
            YuleBlessing blessing = blessings[i];
            fontRendererObj.drawString(
                tr(blessing.getNameKey()),
                x + 8,
                rowY + 2,
                isSelected ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                tr("gui.thaumicyule.blessing." + blessing.getId() + ".short"),
                x + 8,
                rowY + 11,
                YuleUiTheme.MUTED);
        }

        YuleUiDraw.sectionHeader(
            fontRendererObj,
            tr("gui.thaumicyule.planner.section.passives"),
            x,
            y + PASSIVE_HEADER_Y,
            RIGHT_W);
        YulePassive[] passives = YulePassive.values();
        int moodLevel = planner.getMoodLevel();
        for (int i = 0; i < passives.length; i++) {
            YulePassive passive = passives[i];
            int rowRelY = PASSIVE_Y + i * PASSIVE_STEP;
            int rowY = y + rowRelY;
            boolean unlocked = passive.isUnlocked(moodLevel);
            boolean enabled = unlocked && (planner.getPassiveMask() & passive.getBit()) != 0;
            boolean hovered = relX >= RIGHT_X && relX < RIGHT_X + RIGHT_W
                && relY >= rowRelY
                && relY < rowRelY + PASSIVE_H;
            YuleUiPanel.drawRow(x, rowY, RIGHT_W, PASSIVE_H, enabled, hovered && unlocked);
            // Checkbox well and fill dot.
            int boxX = x + 6;
            int boxY = rowY + 4;
            YuleUiDraw.rect(boxX, boxY, boxX + 7, boxY + 7, unlocked ? YuleUiTheme.GOLD : YuleUiTheme.BORDER);
            YuleUiDraw.rect(boxX + 1, boxY + 1, boxX + 6, boxY + 6, YuleUiTheme.BAR_BG);
            if (enabled) {
                YuleUiDraw.rect(boxX + 2, boxY + 2, boxX + 5, boxY + 5, YuleUiTheme.SUCCESS);
            }
            int textColor = unlocked ? (enabled ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT) : YuleUiTheme.MUTED;
            fontRendererObj.drawString(tr(passive.getNameKey()), x + 18, rowY + 2, textColor);
            String desc = unlocked ? tr(passive.getDescriptionKey())
                : trf("gui.thaumicyule.planner.passive.locked", passive.getUnlockLevel());
            YuleUiDraw.wrapped(fontRendererObj, desc, x + 18, rowY + 11, RIGHT_W - 23, YuleUiTheme.MUTED);
        }
    }

    @Override
    protected boolean onCustomClick(int mouseX, int mouseY) {
        TileEntityYulePlanner planner = getPlanner();
        if (planner == null) {
            return false;
        }
        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;
        if (relX >= RIGHT_X && relX < RIGHT_X + RIGHT_W) {
            YuleBlessing[] blessings = YuleBlessing.values();
            for (int i = 0; i < blessings.length; i++) {
                int rowY = BLESSING_Y + i * BLESSING_STEP;
                if (relY >= rowY && relY < rowY + BLESSING_H) {
                    sendAction(YuleActions.SET_BLESSING, i);
                    return true;
                }
            }
            YulePassive[] passives = YulePassive.values();
            for (int i = 0; i < passives.length; i++) {
                int rowY = PASSIVE_Y + i * PASSIVE_STEP;
                if (relY >= rowY && relY < rowY + PASSIVE_H) {
                    if (passives[i].isUnlocked(planner.getMoodLevel())) {
                        sendAction(YuleActions.TOGGLE_PASSIVE, i);
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
