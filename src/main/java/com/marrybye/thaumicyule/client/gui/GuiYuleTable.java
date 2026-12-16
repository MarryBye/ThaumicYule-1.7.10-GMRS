package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiLayout;
import com.marrybye.thaumicyule.client.ui.YuleUiListButton;
import com.marrybye.thaumicyule.client.ui.YuleUiSection;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;

public class GuiYuleTable extends GuiYuleBase {

    private static final int EAT_BUTTON = 2;
    private static final YuleUiLayout.Columns COLUMNS = YuleUiLayout.columns(
        0,
        YuleUiTheme.PANEL_WIDTH,
        YuleUiTheme.PANEL_PADDING,
        YuleUiTheme.PANEL_PADDING,
        YuleUiTheme.COLUMN_GAP,
        142);
    private static final int DISH_LIST_Y = 42;
    private static final int DISH_ROW_STEP = 18;
    private static final int DISH_ROW_HEIGHT = 17;
    private static final int EAT_Y = 164;
    private static final int EAT_HEIGHT = 24;

    private final YuleUiListButton[] dishButtons = new YuleUiListButton[YuleDishes.COUNT];

    public GuiYuleTable(int x, int y, int z) {
        super(x, y, z);
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.table.title";
    }

    private TileEntityYuleTable getTable() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        if (!(tile instanceof TileEntityYuleTable)) {
            return null;
        }
        TileEntityYuleTable clicked = (TileEntityYuleTable) tile;
        TileEntityYuleTable origin = clicked.resolveOriginTile();
        return origin != null ? origin : clicked;
    }

    @Override
    protected void buildButtons() {
        addButton(EAT_BUTTON, COLUMNS.rightX, EAT_Y, COLUMNS.rightWidth, EAT_HEIGHT, "gui.thaumicyule.table.eat");
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            dishButtons[i] = new YuleUiListButton(
                guiLeft + COLUMNS.leftX,
                guiTop + DISH_LIST_Y + i * DISH_ROW_STEP,
                COLUMNS.leftWidth,
                DISH_ROW_HEIGHT,
                YuleDishes.getDishStack(i),
                tr(YuleDishes.getNameKey(i)));
        }
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        TileEntityYuleTable table = getTable();
        if (table == null) {
            return;
        }
        boolean complete = table.isStructureComplete();
        boolean active = complete && table.isActiveState();
        YuleUiButton eat = getButton(EAT_BUTTON);
        if (eat != null) {
            eat.setEnabled(active);
            List<String> lines = new ArrayList<String>();
            lines.add("\u00A7e" + tr("gui.thaumicyule.table.eat"));
            if (active) {
                addTooltipWrapped(lines, tr("gui.thaumicyule.table.eat.ready"));
            } else if (!complete) {
                addTooltipWrapped(lines, tr("gui.thaumicyule.table.eat.incomplete"));
            } else {
                addTooltipWrapped(lines, tr("gui.thaumicyule.table.eat.building"));
            }
            eat.setTooltipLines(lines);
        }
        drawDishList(table, complete, mouseX, mouseY);
        drawInfoColumn(table, active, complete, mouseX, mouseY);
    }

    private void drawDishList(TileEntityYuleTable table, boolean complete, int mouseX, int mouseY) {
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            YuleUiListButton row = dishButtons[i];
            if (row == null) {
                continue;
            }
            int delivered = table.getDelivered(i);
            int required = YuleDishes.getRequirement(i);
            row.setComplete(delivered >= required);
            row.setEnabled(complete);
            row.setValue(delivered + "/" + required);
            row.draw(fontRendererObj, mc, mouseX, mouseY);
        }
        int x = guiLeft + COLUMNS.leftX;
        int width = COLUMNS.leftWidth;
        int statusY = guiTop + DISH_LIST_Y + YuleDishes.COUNT * DISH_ROW_STEP + 2;
        if (!complete) {
            drawWrapped(tr("gui.thaumicyule.table.needstructure"), x, statusY, width, COLOR_RED);
        } else if (table.isActiveState()) {
            drawWrapped(tr("gui.thaumicyule.table.active"), x, statusY, width, COLOR_GOLD_LIGHT);
        } else {
            int portions = 0;
            int needed = 0;
            for (int i = 0; i < YuleDishes.COUNT; i++) {
                portions += Math.min(table.getDelivered(i), YuleDishes.getRequirement(i));
                needed += YuleDishes.getRequirement(i);
            }
            drawWrapped(trf("gui.thaumicyule.table.placed", portions, needed), x, statusY, width, COLOR_TEXT);
        }
    }

    private void drawInfoColumn(TileEntityYuleTable table, boolean active, boolean complete, int mouseX, int mouseY) {
        int x = guiLeft + COLUMNS.rightX;
        int width = COLUMNS.rightWidth;
        YuleUiSection header = drawSection(
            tr("gui.thaumicyule.table.info"),
            COLUMNS.rightX,
            35,
            width,
            true,
            mouseX,
            mouseY);
        if (header.isHelpHovered(mouseX, mouseY)) {
            List<String> helpLines = new ArrayList<String>();
            addTooltipWrapped(helpLines, tr("gui.thaumicyule.table.feast.desc"));
            addTooltipWrapped(helpLines, tr("gui.thaumicyule.table.structure.help"));
            pendingTooltip = helpLines;
        }

        int effectY = guiTop + 52;
        drawEffectLine(x, effectY, "potion.regeneration");
        drawEffectLine(x, effectY + 11, "potion.resistance");
        drawEffectLine(x, effectY + 22, "potion.saturation");
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = formatSeconds(duration);
        drawFitted(trf("gui.thaumicyule.table.duration", durationText), x, effectY + 38, width, COLOR_MUTED);
        String cooldownText = formatSeconds(Math.max(1, Config.tableEatCooldownSeconds));
        drawFitted(trf("gui.thaumicyule.table.cooldown", cooldownText), x, effectY + 50, width, COLOR_MUTED);
        String statusKey = !complete ? "gui.thaumicyule.table.status.incomplete"
            : active ? "gui.thaumicyule.table.status.active" : "gui.thaumicyule.table.status.building";
        drawFitted(tr(statusKey), x, effectY + 66, width, active ? COLOR_GOLD_LIGHT : COLOR_TEXT);
        if (active) {
            drawFitted(
                trf("gui.thaumicyule.table.servings", table.getServingsLeft(), TileEntityYuleTable.MAX_SERVINGS),
                x,
                effectY + 78,
                width,
                COLOR_MUTED);
        }
    }

    private void drawFitted(String text, int x, int y, int width, int color) {
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(text, width), x, y, color);
    }

    private String formatSeconds(int seconds) {
        if (seconds >= 60) {
            int minutes = seconds / 60;
            int rest = seconds % 60;
            return rest == 0 ? trf("gui.thaumicyule.table.duration.minshort", minutes)
                : trf("gui.thaumicyule.table.duration.min", minutes, rest);
        }
        return trf("gui.thaumicyule.table.duration.sec", seconds);
    }

    private void drawEffectLine(int x, int y, String effectKey) {
        YuleUiItem.drawColorSwatch(x, y + 2, 6, YuleUiTheme.GOLD);
        fontRendererObj.drawString(tr(effectKey), x + 11, y + 1, COLOR_TEXT);
    }

    @Override
    protected boolean onCustomClick(int mouseX, int mouseY) {
        for (int i = 0; i < dishButtons.length; i++) {
            YuleUiListButton row = dishButtons[i];
            if (row != null && row.mouseClicked(mouseX, mouseY)) {
                playClick();
                sendAction(YuleActions.TABLE_DELIVER, i);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onButton(int id) {
        if (id == EAT_BUTTON) {
            sendAction(YuleActions.TABLE_EAT, 0);
        }
    }
}
