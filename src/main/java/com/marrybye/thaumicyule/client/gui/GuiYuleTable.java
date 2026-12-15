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
        return tile instanceof TileEntityYuleTable ? (TileEntityYuleTable) tile : null;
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
        YuleUiButton eat = getButton(EAT_BUTTON);
        if (eat != null) {
            eat.setEnabled(table.getServings() > 0);
        }
        if (table.getDishMask() == 0) {
            clearRequested = false;
        }
        YuleUiButton clear = getButton(CLEAR_BUTTON);
        if (clear != null) {
            clear.setEnabled(table.getDishMask() != 0 && table.getServings() <= 0 && !clearRequested);
        }

        drawDishList(table);
        drawInfoColumn(table, mouseX, mouseY);
    }

    private void drawDishList(TileEntityYuleTable table) {
        int x = guiLeft + 14;
        int width = 146;
        int placed = 0;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int rowY = guiTop + 38 + i * 24;
            boolean present = table.hasDish(i);
            if (present) {
                placed++;
            }
            YuleUiPanel.drawRow(x, rowY, width, 22, present, false);
            ItemStack stack = YuleDishes.getDishStack(i);
            drawItem(stack, x + 4, rowY + 3);
            fontRendererObj.drawString(tr(YuleDishes.getNameKey(i)), x + 25, rowY + 2, COLOR_TEXT);
            fontRendererObj.drawString(
                tr(present ? "gui.thaumicyule.table.ondish" : "gui.thaumicyule.table.needdish"),
                x + 25,
                rowY + 12,
                present ? 0xFFFFD86B : COLOR_MUTED);
        }
        int statusY = guiTop + 38 + YuleDishes.COUNT * 24 + 2;
        if (table.getServings() > 0) {
            drawWrapped(trf("gui.thaumicyule.table.set", table.getServings()), x, statusY, width, 0xFFFFD86B);
        } else {
            drawWrapped(trf("gui.thaumicyule.table.placed", placed, YuleDishes.COUNT), x, statusY, width, COLOR_TEXT);
        }
    }

    private void drawInfoColumn(TileEntityYuleTable table, int mouseX, int mouseY) {
        int x = guiLeft + 172;
        int width = 114;
        drawSectionHeader(tr("gui.thaumicyule.table.feast"), x, guiTop + 35, width - 14);
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = duration >= 60 ? trf("gui.thaumicyule.table.duration.min", duration / 60, duration % 60)
            : trf("gui.thaumicyule.table.duration.sec", duration);
        java.util.List<String> helpLines = new java.util.ArrayList<String>();
        addTooltipWrapped(helpLines, tr("gui.thaumicyule.table.feast.desc"));
        helpLines.add("\u00A77" + trf("gui.thaumicyule.table.duration", durationText));
        addHelpIcon(mouseX, mouseY, 172 + width - 11, 33, helpLines);

        int effectY = guiTop + 52;
        drawEffectLine(x, effectY, "potion.regeneration");
        drawEffectLine(x, effectY + 11, "potion.resistance");
        drawEffectLine(x, effectY + 22, "potion.saturation");
        fontRendererObj.drawString(trf("gui.thaumicyule.table.duration", durationText), x, effectY + 36, COLOR_MUTED);
        if (table.getServings() > 0) {
            fontRendererObj.drawString(
                trf("gui.thaumicyule.table.servings", table.getServings()),
                x,
                effectY + 48,
                COLOR_GOLD_LIGHT);
        }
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
