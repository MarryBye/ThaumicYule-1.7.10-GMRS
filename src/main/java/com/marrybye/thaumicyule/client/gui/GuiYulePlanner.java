package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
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

    private static final int ACCESS_MODE_Y = 55;
    private static final int ACCESS_ROW_Y = 104;
    private static final int ACCESS_ROW_H = 17;
    private static final int ACCESS_ROWS = 8;
    private static final int ACCESS_PAGE_Y = 243;

    private YuleUiTabs tabs;
    private int tabIndex;
    private int accessPage;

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
            new String[] { "gui.thaumicyule.planner.tab.effects", "gui.thaumicyule.planner.tab.passives",
                "gui.thaumicyule.planner.tab.access" },
            guiLeft + RIGHT_X,
            guiTop + 34,
            RIGHT_W,
            16,
            3);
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
            trf("gui.thaumicyule.planner.row.tree", planner.getTreeStage(), TileEntityYuleTree.MAX_STAGE),
            planner.getTreePoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.tree.help",
            planner.getTreePoints());
        drawBreakdownRow(
            x,
            rowY + 15,
            LEFT_W,
            trf(
                "gui.thaumicyule.planner.row.ornaments",
                planner.getOrnamentCount(),
                com.marrybye.thaumicyule.common.game.YuleTreeSlots.TOPPER_SLOT + 1),
            planner.getOrnamentPoints(),
            mouseX,
            mouseY,
            "gui.thaumicyule.planner.row.ornaments.help",
            planner.getOrnamentPoints());
        drawBreakdownRow(
            x,
            rowY + 30,
            LEFT_W,
            trf("gui.thaumicyule.planner.row.tables", planner.getTableCount(), planner.getTableCap()),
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
        } else if (tabs.getSelected() == 1) {
            drawPassivesTab(planner, mouseX, mouseY);
        } else {
            drawAccessTab(planner, mouseX, mouseY);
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

    private void drawAccessTab(TileEntityYulePlanner planner, int mouseX, int mouseY) {
        int x = guiLeft + RIGHT_X;
        int y = guiTop;
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        EntityPlayer player = mc != null ? mc.thePlayer : null;
        boolean canManage = planner.canManageAccess(player);
        boolean privateMode = planner.isPrivateAccess();

        boolean modeHovered = YuleUiTooltip.isOver(relMouseX, relMouseY, RIGHT_X, ACCESS_MODE_Y, RIGHT_W, 16);
        int modeY = y + ACCESS_MODE_Y;
        YuleUiPanel.drawRow(x, modeY, RIGHT_W, 16, privateMode, modeHovered && canManage);
        int boxX = x + 5;
        int boxY = modeY + 4;
        YuleUiDraw.rect(boxX, boxY, boxX + 8, boxY + 8, canManage ? YuleUiTheme.GOLD : YuleUiTheme.BORDER);
        YuleUiDraw.rect(boxX + 1, boxY + 1, boxX + 7, boxY + 7, YuleUiTheme.BAR_BG);
        if (privateMode) {
            YuleUiDraw.rect(boxX + 2, boxY + 2, boxX + 6, boxY + 6, YuleUiTheme.SUCCESS);
        }
        String modeText = trf(
            "gui.thaumicyule.planner.access.mode",
            tr(privateMode ? "gui.thaumicyule.planner.access.private" : "gui.thaumicyule.planner.access.public"));
        fontRendererObj.drawString(
            fontRendererObj.trimStringToWidth(modeText, RIGHT_W - 21),
            x + 17,
            modeY + 4,
            privateMode ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT);

        String owner = planner.getOwner();
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.access.owner", owner.isEmpty() ? "-" : owner),
            x,
            y + 75,
            YuleUiTheme.MUTED);

        YuleUiDraw
            .sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.access.players"), x, y + 89, RIGHT_W - 14);
        addHelpIcon(mouseX, mouseY, RIGHT_X + RIGHT_W - 11, 88, buildAccessHelpTooltip());

        List<String> candidates = planner.getCandidatePlayers();
        int pageCount = Math.max(1, (candidates.size() + ACCESS_ROWS - 1) / ACCESS_ROWS);
        if (accessPage >= pageCount) {
            accessPage = pageCount - 1;
        }
        if (accessPage < 0) {
            accessPage = 0;
        }
        if (candidates.isEmpty()) {
            YuleUiDraw.wrapped(
                fontRendererObj,
                tr("gui.thaumicyule.planner.access.noplayers"),
                x,
                y + ACCESS_ROW_Y,
                RIGHT_W,
                YuleUiTheme.MUTED);
        }
        for (int row = 0; row < ACCESS_ROWS; row++) {
            int index = accessPage * ACCESS_ROWS + row;
            if (index >= candidates.size()) {
                break;
            }
            String name = candidates.get(index);
            boolean ownerRow = planner.isOwnerName(name);
            boolean allowed = ownerRow || planner.isAllowedPlayerName(name);
            int rowY = ACCESS_ROW_Y + row * ACCESS_ROW_H;
            int sy = y + rowY;
            boolean hovered = YuleUiTooltip.isOver(relMouseX, relMouseY, RIGHT_X, rowY, RIGHT_W, ACCESS_ROW_H - 1);
            YuleUiPanel.drawRow(x, sy, RIGHT_W, ACCESS_ROW_H - 1, allowed, hovered && canManage && !ownerRow);
            int cbX = x + 5;
            int cbY = sy + 4;
            YuleUiDraw.rect(cbX, cbY, cbX + 7, cbY + 7, allowed ? YuleUiTheme.GOLD : YuleUiTheme.BORDER);
            YuleUiDraw.rect(cbX + 1, cbY + 1, cbX + 6, cbY + 6, YuleUiTheme.BAR_BG);
            if (allowed) {
                YuleUiDraw.rect(cbX + 2, cbY + 2, cbX + 5, cbY + 5, YuleUiTheme.SUCCESS);
            }
            String ownerTag = ownerRow ? tr("gui.thaumicyule.planner.access.owner_tag") : "";
            int tagWidth = ownerRow ? fontRendererObj.getStringWidth(ownerTag) + 4 : 0;
            String trimmed = fontRendererObj.trimStringToWidth(name, RIGHT_W - 28 - tagWidth);
            fontRendererObj.drawString(
                trimmed,
                x + 17,
                sy + 4,
                ownerRow ? YuleUiTheme.GOLD_LIGHT : (allowed ? YuleUiTheme.TEXT : YuleUiTheme.MUTED));
            if (ownerRow) {
                fontRendererObj.drawString(
                    ownerTag,
                    x + RIGHT_W - 4 - fontRendererObj.getStringWidth(ownerTag),
                    sy + 4,
                    YuleUiTheme.GOLD);
            }
            if (hovered && !canManage) {
                pendingTooltip = buildAccessHelpTooltip();
            }
        }
        if (modeHovered) {
            pendingTooltip = buildAccessHelpTooltip();
        }
        if (pageCount > 1) {
            boolean prevHover = YuleUiTooltip.isOver(relMouseX, relMouseY, RIGHT_X, ACCESS_PAGE_Y, ARROW_W, 11);
            boolean nextHover = YuleUiTooltip
                .isOver(relMouseX, relMouseY, RIGHT_X + RIGHT_W - ARROW_W, ACCESS_PAGE_Y, ARROW_W, 11);
            drawArrowButton(x, y + ACCESS_PAGE_Y, "<", accessPage > 0, prevHover && accessPage > 0);
            drawArrowButton(
                x + RIGHT_W - ARROW_W,
                y + ACCESS_PAGE_Y,
                ">",
                accessPage < pageCount - 1,
                nextHover && accessPage < pageCount - 1);
            YuleUiDraw.centered(
                fontRendererObj,
                (accessPage + 1) + "/" + pageCount,
                x + RIGHT_W / 2,
                y + ACCESS_PAGE_Y + 2,
                YuleUiTheme.TEXT);
        }
        int hintY = pageCount > 1 ? ACCESS_PAGE_Y + 14 : ACCESS_PAGE_Y;
        String hintKey = !canManage ? "gui.thaumicyule.planner.access.notowner"
            : (privateMode ? "gui.thaumicyule.planner.access.private_hint"
                : "gui.thaumicyule.planner.access.public_hint");
        YuleUiDraw.wrapped(fontRendererObj, tr(hintKey), x, y + hintY, RIGHT_W, YuleUiTheme.MUTED);
    }

    private List<String> buildAccessHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.planner.tab.access"));
        addTooltipWrapped(lines, tr("gui.thaumicyule.planner.access.help"));
        return lines;
    }

    private boolean handleAccessClick(TileEntityYulePlanner planner, int relX, int relY) {
        EntityPlayer player = mc != null ? mc.thePlayer : null;
        boolean canManage = planner.canManageAccess(player);
        List<String> candidates = planner.getCandidatePlayers();
        int pageCount = Math.max(1, (candidates.size() + ACCESS_ROWS - 1) / ACCESS_ROWS);
        if (YuleUiTooltip.isOver(relX, relY, RIGHT_X, ACCESS_MODE_Y, RIGHT_W, 16)) {
            if (canManage) {
                playClick();
                sendAction(YuleActions.TOGGLE_PRIVATE, 0);
            }
            return true;
        }
        if (pageCount > 1) {
            if (YuleUiTooltip.isOver(relX, relY, RIGHT_X, ACCESS_PAGE_Y, ARROW_W, 11)) {
                if (accessPage > 0) {
                    accessPage--;
                    playClick();
                }
                return true;
            }
            if (YuleUiTooltip.isOver(relX, relY, RIGHT_X + RIGHT_W - ARROW_W, ACCESS_PAGE_Y, ARROW_W, 11)) {
                if (accessPage < pageCount - 1) {
                    accessPage++;
                    playClick();
                }
                return true;
            }
        }
        for (int row = 0; row < ACCESS_ROWS; row++) {
            int rowY = ACCESS_ROW_Y + row * ACCESS_ROW_H;
            if (!YuleUiTooltip.isOver(relX, relY, RIGHT_X, rowY, RIGHT_W, ACCESS_ROW_H - 1)) {
                continue;
            }
            int index = accessPage * ACCESS_ROWS + row;
            if (index < candidates.size() && canManage) {
                String name = candidates.get(index);
                if (!planner.isOwnerName(name)) {
                    playClick();
                    sendAction(YuleActions.TOGGLE_ACCESS, 0, name);
                }
            }
            return true;
        }
        return false;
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
        } else if (tabs != null && tabs.getSelected() == 1) {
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
        } else {
            return handleAccessClick(planner, relX, relY);
        }
        return false;
    }
}
