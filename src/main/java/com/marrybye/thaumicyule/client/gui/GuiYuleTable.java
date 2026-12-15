package com.marrybye.thaumicyule.client.gui;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;

public class GuiYuleTable extends GuiYuleBase {

    private static final int EAT_BUTTON = 2;
    private static final int CLEAR_BUTTON = 3;
    private boolean clearRequested;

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
        addButton(EAT_BUTTON, 160, 164, 124, 24, "gui.thaumicyule.table.eat");
        addButton(CLEAR_BUTTON, 160, 192, 124, 22, "gui.thaumicyule.table.clear");
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        TileEntityYuleTable table = getTable();
        if (table == null) {
            return;
        }
        boolean complete = table.isStructureComplete();
        boolean active = complete && table.isActiveState();
        int deliveredTotal = 0;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            deliveredTotal += table.getDelivered(i);
        }
        YuleUiButton eat = getButton(EAT_BUTTON);
        if (eat != null) {
            eat.setEnabled(active);
        }
        if (deliveredTotal == 0) {
            clearRequested = false;
        }
        YuleUiButton clear = getButton(CLEAR_BUTTON);
        if (clear != null) {
            clear.setEnabled(complete && !active && deliveredTotal > 0 && !clearRequested);
        }

        drawDishList(table);
        drawInfoColumn(table, active, complete, mouseX, mouseY);
    }

    private void drawDishList(TileEntityYuleTable table) {
        int x = guiLeft + 14;
        int width = 150;
        int rowHeight = 18;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int rowY = guiTop + 44 + i * rowHeight;
            int delivered = table.getDelivered(i);
            int required = YuleDishes.getRequirement(i);
            boolean met = delivered >= required;
            if (met) {
                YuleUiPanel.drawRow(x, rowY, width, rowHeight - 1, true, false);
            } else {
                // Not yet delivered in full: muted grey row.
                drawRect(x, rowY, x + width, rowY + rowHeight - 1, 0xFF555555);
                drawRect(x + 1, rowY + 1, x + width - 1, rowY + rowHeight - 2, 0xFF2D2D2D);
            }
            ItemStack stack = YuleDishes.getDishStack(i);
            drawItem(stack, x + 3, rowY + 1);
            if (!met) {
                drawRect(x + 3, rowY + 1, x + 19, rowY + 17, 0x99505050);
            }
            String count = delivered + "/" + required;
            int countWidth = fontRendererObj.getStringWidth(count);
            String name = fontRendererObj.trimStringToWidth(tr(YuleDishes.getNameKey(i)), width - 26 - countWidth - 6);
            fontRendererObj.drawString(name, x + 21, rowY + 5, met ? COLOR_GOLD_LIGHT : 0xFF777777);
            fontRendererObj.drawString(count, x + width - 5 - countWidth, rowY + 5, met ? COLOR_GREEN : 0xFF777777);
        }
        int statusY = guiTop + 44 + YuleDishes.COUNT * rowHeight + 3;
        if (!table.isStructureComplete()) {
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
        int x = guiLeft + 172;
        int width = 114;
        drawSectionHeader(tr("gui.thaumicyule.table.info"), x, guiTop + 35, width - 14);
        java.util.List<String> helpLines = new java.util.ArrayList<String>();
        addTooltipWrapped(helpLines, tr("gui.thaumicyule.table.feast.desc"));
        addTooltipWrapped(helpLines, tr("gui.thaumicyule.table.structure.help"));
        addHelpIcon(mouseX, mouseY, 172 + width - 11, 33, helpLines);

        int effectY = guiTop + 52;
        drawEffectLine(x, effectY, "potion.regeneration");
        drawEffectLine(x, effectY + 11, "potion.resistance");
        drawEffectLine(x, effectY + 22, "potion.saturation");
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = formatSeconds(duration);
        fontRendererObj.drawString(trf("gui.thaumicyule.table.duration", durationText), x, effectY + 38, COLOR_MUTED);
        String cooldownText = formatSeconds(Math.max(1, Config.tableEatCooldownSeconds));
        fontRendererObj.drawString(trf("gui.thaumicyule.table.cooldown", cooldownText), x, effectY + 50, COLOR_MUTED);
        String statusKey = !complete ? "gui.thaumicyule.table.status.incomplete"
            : active ? "gui.thaumicyule.table.status.active" : "gui.thaumicyule.table.status.building";
        fontRendererObj.drawString(tr(statusKey), x, effectY + 66, active ? COLOR_GOLD_LIGHT : COLOR_TEXT);
        if (active) {
            fontRendererObj.drawString(
                trf("gui.thaumicyule.table.servings", table.getServingsLeft(), TileEntityYuleTable.MAX_SERVINGS),
                x,
                effectY + 78,
                COLOR_MUTED);
        }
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
        drawRect(x, y + 2, x + 6, y + 8, 0xFF000000 | 0xD7B45A);
        fontRendererObj.drawString(tr(effectKey), x + 11, y + 1, COLOR_TEXT);
    }

    @Override
    protected void onButton(int id) {
        if (id == EAT_BUTTON) {
            sendAction(YuleActions.TABLE_EAT, 0);
        } else if (id == CLEAR_BUTTON) {
            clearRequested = true;
            YuleUiButton button = getButton(CLEAR_BUTTON);
            if (button != null) {
                button.setEnabled(false);
            }
            sendAction(YuleActions.TABLE_CLEAR, 0);
        }
    }
}
