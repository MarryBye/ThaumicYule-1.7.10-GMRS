package com.marrybye.thaumicyule.client.gui;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTabs;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.game.YuleBlessing;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/** Holiday Almanac opened by right-clicking a Frozen Star: stages, blessings, mailbox rarity and table dishes. */
public class GuiYuleAlmanac extends GuiYuleBase {

    private static final String[] TAB_KEYS = { "gui.thaumicyule.almanac.tab.tree",
        "gui.thaumicyule.almanac.tab.blessings", "gui.thaumicyule.almanac.tab.mailbox",
        "gui.thaumicyule.almanac.tab.table" };
    private YuleUiTabs tabs;

    public GuiYuleAlmanac() {
        super();
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.almanac.title";
    }

    @Override
    public void initGui() {
        super.initGui();
        tabs = new YuleUiTabs(TAB_KEYS, guiLeft + 14, guiTop + 34, 272, 18, 4);
        tabs.setSelected(tabIndex);
    }

    private int tabIndex;

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        if (tabs == null) {
            return;
        }
        tabs.draw(fontRendererObj, mouseX, mouseY);
        switch (tabs.getSelected()) {
            case 1:
                drawBlessingsTab();
                break;
            case 2:
                drawMailboxTab();
                break;
            case 3:
                drawTableTab();
                break;
            case 0:
            default:
                drawTreeTab();
                break;
        }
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
        return false;
    }

    private void drawTreeTab() {
        int x = guiLeft + 14;
        int width = 272;
        for (int stage = 0; stage <= TileEntityYuleTree.MAX_STAGE; stage++) {
            int rowY = guiTop + 60 + stage * 24;
            YuleUiPanel.drawRow(x, rowY, width, 22, false, false);
            fontRendererObj.drawString(tr("gui.thaumicyule.tree.stage." + stage), x + 6, rowY + 2, YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
                x + 6,
                rowY + 12,
                YuleUiTheme.MUTED);
            if (stage >= TileEntityYuleTree.MAX_STAGE) {
                String done = tr("gui.thaumicyule.almanac.tree.done");
                fontRendererObj
                    .drawString(done, x + width - 6 - fontRendererObj.getStringWidth(done), rowY + 7, YuleUiTheme.WARM);
                continue;
            }
            int count = TileEntityYuleTree.getRequiredAspectCount(stage);
            int slotWidth = 38;
            int aspectsWidth = count * slotWidth;
            int aspectX = x + width - aspectsWidth - 4;
            for (int i = 0; i < count; i++) {
                Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
                int need = TileEntityYuleTree.getRequiredAmount(stage, i);
                int ax = aspectX + i * slotWidth;
                YuleUiItem.drawAspect(mc, aspect, ax, rowY + 3);
                fontRendererObj.drawString(String.valueOf(need), ax + 19, rowY + 7, YuleUiTheme.GOLD_LIGHT);
            }
        }
    }

    private void drawBlessingsTab() {
        int x = guiLeft + 14;
        int width = 272;
        YuleBlessing[] values = YuleBlessing.values();
        for (int i = 0; i < values.length; i++) {
            YuleBlessing blessing = values[i];
            int rowY = guiTop + 62 + i * 49;
            YuleUiPanel.drawRow(x, rowY, width, 45, false, false);
            fontRendererObj.drawString(tr(blessing.getNameKey()), x + 8, rowY + 5, YuleUiTheme.GOLD_LIGHT);
            String maxText = trf(
                "gui.thaumicyule.almanac.blessing.maxradius",
                YuleFestival.getRadius(TileEntityYuleTree.MAX_STAGE));
            fontRendererObj.drawString(
                maxText,
                x + width - 8 - fontRendererObj.getStringWidth(maxText),
                rowY + 5,
                YuleUiTheme.MUTED);
            drawWrapped(tr(blessing.getDescriptionKey()), x + 8, rowY + 17, width - 16, YuleUiTheme.TEXT);
        }
    }

    private void drawMailboxTab() {
        int x = guiLeft + 14;
        int width = 272;
        drawWrapped(
            trf("gui.thaumicyule.almanac.mailbox.summary", Config.mailboxIntervalMinutes),
            x,
            guiTop + 60,
            width,
            YuleUiTheme.TEXT);
        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        int[] thresholds = { 0, Config.mailboxRareFestivalLevel, Config.mailboxEpicFestivalLevel,
            Config.mailboxLegendaryFestivalLevel };
        for (int i = 0; i < rarities.length; i++) {
            int rowY = guiTop + 92 + i * 25;
            YuleUiPanel.drawRow(x, rowY, width, 22, false, false);
            YuleUiDraw.rect(x + 8, rowY + 7, x + 16, rowY + 15, 0xFF000000 | rarities[i].getColor());
            fontRendererObj.drawString(tr(rarities[i].getNameKey()), x + 24, rowY + 7, YuleUiTheme.TEXT);
            String need = i == 0 ? tr("gui.thaumicyule.almanac.mailbox.anylevel")
                : trf("gui.thaumicyule.almanac.mailbox.threshold", thresholds[i]);
            fontRendererObj.drawString(
                need,
                x + width - 8 - fontRendererObj.getStringWidth(need),
                rowY + 7,
                i == 0 ? YuleUiTheme.MUTED : YuleUiTheme.GOLD_LIGHT);
        }
        drawWrapped(tr("gui.thaumicyule.mailbox.rollhint"), x, guiTop + 198, width, YuleUiTheme.MUTED);
    }

    private void drawTableTab() {
        int x = guiLeft + 14;
        int width = 272;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int rowY = guiTop + 60 + i * 24;
            YuleUiPanel.drawRow(x, rowY, width, 22, false, false);
            ItemStack stack = YuleDishes.getDishStack(i);
            drawItem(stack, x + 3, rowY + 3);
            fontRendererObj.drawString(tr(YuleDishes.getNameKey(i)), x + 24, rowY + 2, YuleUiTheme.TEXT);
            fontRendererObj.drawString(tr(YuleDishes.getEffectKey(i)), x + 24, rowY + 12, YuleUiTheme.MUTED);
        }
        int feastY = guiTop + 162;
        YuleUiDraw.sectionHeader(fontRendererObj, tr("gui.thaumicyule.table.feast"), x, feastY, width);
        drawWrapped(tr("gui.thaumicyule.table.feast.desc"), x, feastY + 12, width, YuleUiTheme.TEXT);
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = duration >= 60 ? trf("gui.thaumicyule.table.duration.min", duration / 60, duration % 60)
            : trf("gui.thaumicyule.table.duration.sec", duration);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.almanac.table.summary", Config.tableServings, durationText),
            x,
            feastY + 34,
            YuleUiTheme.MUTED);
    }
}
