package com.marrybye.thaumicyule.client.gui;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTabs;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/** Holiday Almanac opened by right-clicking a Frozen Star: stages, effects, mailbox rarity and table dishes. */
public class GuiYuleAlmanac extends GuiYuleBase {

    private static final String[] TAB_KEYS = { "gui.thaumicyule.almanac.tab.tree",
        "gui.thaumicyule.almanac.tab.effects", "gui.thaumicyule.almanac.tab.mailbox",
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
                drawEffectsTab();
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
            int rowY = guiTop + 52 + stage * 18;
            YuleUiPanel.drawRow(x, rowY, width, 17, false, false);
            fontRendererObj.drawString(tr("gui.thaumicyule.tree.stage." + stage), x + 6, rowY + 1, YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
                x + 6,
                rowY + 9,
                YuleUiTheme.MUTED);
            if (stage >= TileEntityYuleTree.MAX_STAGE) {
                String done = tr("gui.thaumicyule.almanac.tree.done");
                fontRendererObj
                    .drawString(done, x + width - 6 - fontRendererObj.getStringWidth(done), rowY + 4, YuleUiTheme.WARM);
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
                YuleUiItem.drawAspect(mc, aspect, ax, rowY);
                fontRendererObj.drawString(String.valueOf(need), ax + 19, rowY + 4, YuleUiTheme.GOLD_LIGHT);
            }
        }
    }

    private void drawEffectsTab() {
        int x = guiLeft + 14;
        int width = 272;
        YuleUiDraw.wrapped(
            fontRendererObj,
            trf("gui.thaumicyule.almanac.effects.summary", YuleFestival.MAX_LEVEL),
            x,
            guiTop + 58,
            width,
            YuleUiTheme.TEXT);
        YuleEffect[] effects = YuleEffect.values();
        int colWidth = 132;
        for (int i = 0; i < effects.length; i++) {
            YuleEffect effect = effects[i];
            int col = i / 6;
            int row = i % 6;
            int rowX = x + col * 140;
            int rowY = guiTop + 108 + row * 17;
            YuleUiPanel.drawRow(rowX, rowY, colWidth, 15, false, false);
            int color = 0xFF000000 | (effect.getPotion()
                .getLiquidColor() & 0xFFFFFF);
            YuleUiDraw.rect(rowX + 4, rowY + 4, rowX + 10, rowY + 10, color);
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(tr(effect.getNameKey()), 78),
                rowX + 14,
                rowY + 3,
                YuleUiTheme.TEXT);
            String unlock = trf("gui.thaumicyule.almanac.effects.level", effect.getUnlockLevel());
            fontRendererObj.drawString(
                unlock,
                rowX + colWidth - 4 - fontRendererObj.getStringWidth(unlock),
                rowY + 3,
                YuleUiTheme.MUTED);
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
        int colWidth = 134;
        int rowHeight = 23;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int col = i / 4;
            int row = i % 4;
            int rowX = x + col * (colWidth + 4);
            int rowY = guiTop + 48 + row * (rowHeight + 1);
            YuleUiPanel.drawRow(rowX, rowY, colWidth, rowHeight, false, false);
            ItemStack stack = YuleDishes.getDishStack(i);
            drawItem(stack, rowX + 3, rowY + 3);
            String count = "x" + YuleDishes.getRequirement(i);
            int countWidth = fontRendererObj.getStringWidth(count);
            String name = fontRendererObj
                .trimStringToWidth(tr(YuleDishes.getNameKey(i)), colWidth - 25 - countWidth - 4);
            fontRendererObj.drawString(name, rowX + 21, rowY + 2, YuleUiTheme.TEXT);
            fontRendererObj.drawString(count, rowX + colWidth - 3 - countWidth, rowY + 2, YuleUiTheme.GOLD_LIGHT);
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(tr(YuleDishes.getEffectKey(i)), colWidth - 26),
                rowX + 21,
                rowY + 11,
                YuleUiTheme.MUTED);
        }
        int feastY = guiTop + 148;
        YuleUiDraw.sectionHeader(fontRendererObj, tr("gui.thaumicyule.table.feast"), x, feastY, width);
        drawWrapped(tr("gui.thaumicyule.table.feast.desc"), x, feastY + 12, width, YuleUiTheme.TEXT);
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = duration >= 60 ? trf("gui.thaumicyule.table.duration.min", duration / 60, duration % 60)
            : trf("gui.thaumicyule.table.duration.sec", duration);
        int cooldown = Math.max(1, Config.tableEatCooldownSeconds);
        String cooldownText = cooldown >= 60 ? trf("gui.thaumicyule.table.duration.min", cooldown / 60, cooldown % 60)
            : trf("gui.thaumicyule.table.duration.sec", cooldown);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.almanac.table.summary", cooldownText, durationText),
            x,
            feastY + 46,
            YuleUiTheme.MUTED);
    }
}
