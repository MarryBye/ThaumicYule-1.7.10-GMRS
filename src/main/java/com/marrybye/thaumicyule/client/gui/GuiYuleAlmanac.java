package com.marrybye.thaumicyule.client.gui;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiSection;
import com.marrybye.thaumicyule.client.ui.YuleUiTabs;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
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
    private static final int CONTENT_X = 16;
    private static final int CONTENT_Y = 64;
    private static final int CONTENT_WIDTH = 328;
    private static final int LINE_HEIGHT = 11;
    private static final int MAILBOX_LIST_WIDTH = 112;
    private static final int MAILBOX_ROW_HEIGHT = 20;
    private static final int MAILBOX_ROW_STEP = 23;
    private YuleUiTabs tabs;
    private int tabIndex;
    private int selectedRarity;

    public GuiYuleAlmanac() {
        super();
        this.xSize = 360;
        this.ySize = 304;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.almanac.title";
    }

    @Override
    public void initGui() {
        super.initGui();
        tabs = new YuleUiTabs(TAB_KEYS, guiLeft + CONTENT_X, guiTop + 36, CONTENT_WIDTH, 20, 4);
        tabs.setSelected(tabIndex);
    }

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
                drawMailboxTab(mouseX, mouseY);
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
                tabs.setSelected(clicked);
                playClick();
                return true;
            }
            if (tabs.getSelected() == 2) {
                int x = guiLeft + CONTENT_X;
                int listY = mailboxListY();
                YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
                for (int i = 0; i < rarities.length; i++) {
                    int rowY = listY + i * MAILBOX_ROW_STEP;
                    if (YuleUiTooltip.isOver(mouseX, mouseY, x, rowY, MAILBOX_LIST_WIDTH, MAILBOX_ROW_HEIGHT)) {
                        if (selectedRarity != i) {
                            selectedRarity = i;
                            playClick();
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void drawTreeTab() {
        int x = guiLeft + CONTENT_X;
        int width = CONTENT_WIDTH;
        int rowHeight = 23;
        int rowStep = 24;
        for (int stage = 0; stage <= TileEntityYuleTree.MAX_STAGE; stage++) {
            int rowY = guiTop + CONTENT_Y + stage * rowStep;
            YuleUiPanel.drawRow(x, rowY, width, rowHeight, false, false);
            fontRendererObj.drawString(tr("gui.thaumicyule.tree.stage." + stage), x + 8, rowY + 3, YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
                x + 8,
                rowY + 13,
                YuleUiTheme.MUTED);
            if (stage >= TileEntityYuleTree.MAX_STAGE) {
                String done = tr("gui.thaumicyule.almanac.tree.done");
                fontRendererObj
                    .drawString(done, x + width - 8 - fontRendererObj.getStringWidth(done), rowY + 8, YuleUiTheme.WARM);
                continue;
            }
            int count = TileEntityYuleTree.getRequiredAspectCount(stage);
            int slotWidth = 42;
            int aspectsWidth = count * slotWidth;
            int aspectX = x + width - aspectsWidth - 6;
            for (int i = 0; i < count; i++) {
                Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
                int need = TileEntityYuleTree.getRequiredAmount(stage, i);
                int ax = aspectX + i * slotWidth;
                YuleUiItem.drawAspect(mc, aspect, ax, rowY + 3);
                fontRendererObj.drawString(String.valueOf(need), ax + 20, rowY + 7, YuleUiTheme.GOLD_LIGHT);
            }
        }
    }

    private void drawEffectsTab() {
        int x = guiLeft + CONTENT_X;
        int width = CONTENT_WIDTH;
        int y = drawWrappedLines(
            trf("gui.thaumicyule.almanac.effects.summary", YuleFestival.MAX_LEVEL),
            x,
            guiTop + CONTENT_Y,
            width,
            YuleUiTheme.TEXT) + 6;
        YuleEffect[] effects = YuleEffect.values();
        int colWidth = (width - 8) / 2;
        int rowHeight = 18;
        int rowStep = 22;
        for (int i = 0; i < effects.length; i++) {
            YuleEffect effect = effects[i];
            int col = i / 6;
            int row = i % 6;
            int rowX = x + col * (colWidth + 8);
            int rowY = y + row * rowStep;
            YuleUiPanel.drawRow(rowX, rowY, colWidth, rowHeight, false, false);
            YuleUiItem.drawColorSwatch(
                rowX + 5,
                rowY + 6,
                6,
                effect.getPotion()
                    .getLiquidColor());
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(tr(effect.getNameKey()), colWidth - 58),
                rowX + 15,
                rowY + 5,
                YuleUiTheme.TEXT);
            String unlock = trf("gui.thaumicyule.almanac.effects.level", effect.getUnlockLevel());
            fontRendererObj.drawString(
                unlock,
                rowX + colWidth - 6 - fontRendererObj.getStringWidth(unlock),
                rowY + 5,
                YuleUiTheme.MUTED);
        }
    }

    private int mailboxListY() {
        String summary = trf("gui.thaumicyule.almanac.mailbox.summary", Config.mailboxIntervalMinutes);
        int lines = fontRendererObj.listFormattedStringToWidth(summary, CONTENT_WIDTH)
            .size();
        return guiTop + CONTENT_Y + lines * LINE_HEIGHT + 8;
    }

    private void drawMailboxTab(int mouseX, int mouseY) {
        int x = guiLeft + CONTENT_X;
        int width = CONTENT_WIDTH;
        drawWrappedLines(
            trf("gui.thaumicyule.almanac.mailbox.summary", Config.mailboxIntervalMinutes),
            x,
            guiTop + CONTENT_Y,
            width,
            YuleUiTheme.TEXT);
        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        selectedRarity = Math.max(0, Math.min(rarities.length - 1, selectedRarity));
        int listY = mailboxListY();
        for (int i = 0; i < rarities.length; i++) {
            YuleMailboxRarity rarity = rarities[i];
            int rowY = listY + i * MAILBOX_ROW_STEP;
            boolean selected = i == selectedRarity;
            boolean hovered = YuleUiTooltip.isOver(mouseX, mouseY, x, rowY, MAILBOX_LIST_WIDTH, MAILBOX_ROW_HEIGHT);
            YuleUiPanel.drawRow(x, rowY, MAILBOX_LIST_WIDTH, MAILBOX_ROW_HEIGHT, selected, hovered);
            YuleUiItem.drawColorSwatch(x + 5, rowY + 6, 7, rarity.getColor());
            int nameColor = selected ? YuleUiTheme.GOLD_LIGHT : (hovered ? YuleUiTheme.TEXT_HOVER : YuleUiTheme.TEXT);
            fontRendererObj.drawString(tr(rarity.getNameKey()), x + 16, rowY + 6, nameColor);
        }
        drawWrappedLines(
            tr("gui.thaumicyule.almanac.mailbox.hint"),
            x,
            listY + rarities.length * MAILBOX_ROW_STEP + 2,
            MAILBOX_LIST_WIDTH,
            YuleUiTheme.MUTED);

        YuleMailboxRarity selected = rarities[selectedRarity];
        int infoX = x + MAILBOX_LIST_WIDTH + 10;
        int infoWidth = width - MAILBOX_LIST_WIDTH - 10;
        int y = listY;
        String selectedName = tr(selected.getNameKey());
        fontRendererObj.drawString(selectedName, infoX, y, YuleUiTheme.opaque(selected.getColor()));
        String selectedLevel = trf("gui.thaumicyule.almanac.effects.level", selected.getUnlockLevel());
        fontRendererObj
            .drawString(selectedLevel, infoX + fontRendererObj.getStringWidth(selectedName) + 4, y, YuleUiTheme.MUTED);
        y += 13;
        y = drawWrappedLines(
            trf("gui.thaumicyule.loot.cosmetics", join(YuleLoot.describeCosmetics(selected))),
            infoX,
            y,
            infoWidth,
            YuleUiTheme.TEXT) + 4;
        y = drawWrappedLines(
            trf("gui.thaumicyule.loot.drops", join(YuleLoot.describeResources(selected))),
            infoX,
            y,
            infoWidth,
            YuleUiTheme.TEXT) + 4;
        drawWrappedLines(tr("gui.thaumicyule.loot.treats"), infoX, y, infoWidth, YuleUiTheme.MUTED);
    }

    /**
     * Draws wrapped text with a more breathing line height than the compact vanilla splitter and returns the next Y.
     */
    private int drawWrappedLines(String text, int x, int y, int width, int color) {
        if (text == null || text.isEmpty()) {
            return y;
        }
        List<String> lines = fontRendererObj.listFormattedStringToWidth(text, width);
        int lineY = y;
        for (String line : lines) {
            fontRendererObj.drawString(line, x, lineY, color);
            lineY += LINE_HEIGHT;
        }
        return lineY;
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

    private void drawTableTab() {
        int x = guiLeft + CONTENT_X;
        int width = CONTENT_WIDTH;
        int colWidth = (width - 10) / 2;
        int rowHeight = 28;
        int rowStep = 33;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int col = i / 4;
            int row = i % 4;
            int rowX = x + col * (colWidth + 10);
            int rowY = guiTop + CONTENT_Y + row * rowStep;
            YuleUiPanel.drawRow(rowX, rowY, colWidth, rowHeight, false, false);
            ItemStack stack = YuleDishes.getDishStack(i);
            drawItem(stack, rowX + 5, rowY + 6);
            String count = "x" + YuleDishes.getRequirement(i);
            int countWidth = fontRendererObj.getStringWidth(count);
            String name = fontRendererObj
                .trimStringToWidth(tr(YuleDishes.getNameKey(i)), colWidth - 28 - countWidth - 4);
            fontRendererObj.drawString(name, rowX + 24, rowY + 4, YuleUiTheme.TEXT);
            fontRendererObj.drawString(count, rowX + colWidth - 5 - countWidth, rowY + 4, YuleUiTheme.GOLD_LIGHT);
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(tr(YuleDishes.getEffectKey(i)), colWidth - 30),
                rowX + 24,
                rowY + 15,
                YuleUiTheme.MUTED);
        }
        int feastY = guiTop + CONTENT_Y + 4 * rowStep + 4;
        new YuleUiSection(tr("gui.thaumicyule.table.feast"), x, feastY, width, false).draw(fontRendererObj, 0, 0);
        int y = drawWrappedLines(tr("gui.thaumicyule.table.feast.desc"), x, feastY + 14, width, YuleUiTheme.TEXT) + 4;
        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        String durationText = duration >= 60 ? trf("gui.thaumicyule.table.duration.min", duration / 60, duration % 60)
            : trf("gui.thaumicyule.table.duration.sec", duration);
        int cooldown = Math.max(1, Config.tableEatCooldownSeconds);
        String cooldownText = cooldown >= 60 ? trf("gui.thaumicyule.table.duration.min", cooldown / 60, cooldown % 60)
            : trf("gui.thaumicyule.table.duration.sec", cooldown);
        drawWrappedLines(
            trf("gui.thaumicyule.almanac.table.summary", cooldownText, durationText),
            x,
            y,
            width,
            YuleUiTheme.MUTED);
    }
}
