package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiIconButton;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiSection;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;

import thaumcraft.api.aspects.Aspect;

/**
 * Shared festive screen for Thaumic Yule: dark evergreen body, crimson header, gold trim and a small snow pass.
 * Every screen is built from the reusable components in {@code client.ui}.
 */
public abstract class GuiYuleBase extends GuiScreen {

    protected static final int COLOR_GOLD = YuleUiTheme.GOLD;
    protected static final int COLOR_GOLD_LIGHT = YuleUiTheme.GOLD_LIGHT;
    protected static final int COLOR_TEXT = YuleUiTheme.TEXT;
    protected static final int COLOR_MUTED = YuleUiTheme.MUTED;
    protected static final int COLOR_RED = YuleUiTheme.RED;
    protected static final int COLOR_RED_DARK = YuleUiTheme.RED_DARK;
    protected static final int COLOR_GREEN = YuleUiTheme.GREEN;
    protected static final int COLOR_PANEL = YuleUiTheme.PANEL;
    protected static final int COLOR_PANEL_INNER = YuleUiTheme.PANEL_INNER;
    protected static final int COLOR_BAR_BG = YuleUiTheme.BAR_BG;

    protected final int tileX;
    protected final int tileY;
    protected final int tileZ;
    protected int xSize = YuleUiTheme.PANEL_WIDTH;
    protected int ySize = YuleUiTheme.PANEL_HEIGHT;
    protected int guiLeft;
    protected int guiTop;
    private final List<YuleUiButton> buttons = new ArrayList<YuleUiButton>();
    protected List<String> pendingTooltip;

    /** For screens that are not bound to a tile entity (item guide screens). */
    protected GuiYuleBase() {
        this(0, 0, 0);
    }

    protected GuiYuleBase(int x, int y, int z) {
        this.tileX = x;
        this.tileY = y;
        this.tileZ = z;
    }

    protected abstract String getTitleKey();

    protected void buildButtons() {}

    protected void drawContent(int mouseX, int mouseY, float partialTicks) {}

    protected void onButton(int id) {}

    protected boolean onCustomClick(int mouseX, int mouseY) {
        return false;
    }

    protected void addButton(int id, int relX, int relY, int width, int height, String labelKey) {
        buttons.add(new YuleUiButton(id, guiLeft + relX, guiTop + relY, width, height, labelKey));
    }

    protected YuleUiButton getButton(int id) {
        for (YuleUiButton button : buttons) {
            if (button.getId() == id) {
                return button;
            }
        }
        return null;
    }

    @Override
    public void initGui() {
        guiLeft = (width - xSize) / 2;
        guiTop = (height - ySize) / 2;
        buttons.clear();
        buildButtons();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    protected String tr(String key) {
        return StatCollector.translateToLocal(key);
    }

    protected String trf(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    protected void sendAction(int action, int value) {
        ThaumicYuleNetwork.INSTANCE.sendToServer(new YuleActionMessage(tileX, tileY, tileZ, action, value));
    }

    protected void sendAction(int action, int value, String text) {
        ThaumicYuleNetwork.INSTANCE.sendToServer(new YuleActionMessage(tileX, tileY, tileZ, action, value, text));
    }

    protected void playClick() {
        if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.playSound("gui.button.press", 1.0F, 1.0F);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        pendingTooltip = null;
        drawDefaultBackground();
        YuleUiPanel.drawChrome(guiLeft, guiTop, xSize, ySize);
        YuleUiPanel.drawSnow(guiLeft, guiTop, xSize, ySize);
        fontRendererObj.drawStringWithShadow(tr(getTitleKey()), guiLeft + 16, guiTop + 9, COLOR_GOLD_LIGHT);
        drawContent(mouseX, mouseY, partialTicks);
        for (YuleUiButton button : buttons) {
            button.draw(fontRendererObj, mouseX, mouseY);
        }
        for (YuleUiButton button : buttons) {
            List<String> lines = button.getTooltipLines();
            if (lines != null && !lines.isEmpty() && button.contains(mouseX, mouseY)) {
                pendingTooltip = lines;
            }
        }
        fontRendererObj.drawString(
            tr("gui.thaumicyule.common.closehint"),
            guiLeft + 16,
            guiTop + ySize - 15,
            YuleUiTheme.CLOSE_HINT);
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (pendingTooltip != null && !pendingTooltip.isEmpty()) {
            drawHoveringText(pendingTooltip, mouseX, mouseY, fontRendererObj);
        }
    }

    /** Draws a small question-mark help badge and shows the tooltip lines while hovered. */
    protected void addHelpIcon(int mouseX, int mouseY, int relX, int relY, List<String> lines) {
        YuleUiIconButton button = YuleUiIconButton.help(guiLeft + relX, guiTop + relY);
        button.draw(fontRendererObj, mouseX, mouseY);
        if (button.isHovered(mouseX, mouseY)) {
            pendingTooltip = lines;
        }
    }

    /** Draws a unified section heading with optional help badge; returns it so the screen can test help hover. */
    protected YuleUiSection drawSection(String title, int relX, int relY, int width, boolean withHelp, int mouseX,
        int mouseY) {
        YuleUiSection section = new YuleUiSection(title, guiLeft + relX, guiTop + relY, width, withHelp);
        section.draw(fontRendererObj, mouseX, mouseY);
        return section;
    }

    /** Sets the pending hover tooltip when the mouse is over a relative screen rectangle. */
    protected void hoverTooltip(int mouseX, int mouseY, int relX, int relY, int width, int height, List<String> lines) {
        if (YuleUiTooltip.isOver(mouseX, mouseY, guiLeft + relX, guiTop + relY, width, height)) {
            pendingTooltip = lines;
        }
    }

    protected void addTooltipWrapped(List<String> lines, String text) {
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, text, 220);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            for (YuleUiButton button : buttons) {
                if (button.mouseClicked(mouseX, mouseY)) {
                    playClick();
                    onButton(button.getId());
                    return;
                }
            }
            if (onCustomClick(mouseX, mouseY)) {
                return;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        // Like GuiContainer: closeScreen sends the close-window packet so the server restores the inventory container,
        // then displayGuiScreen(null) calls onGuiClosed once to drop this screen.
        if (keyCode == 1 || keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.thePlayer.closeScreen();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        // Plain FML GuiScreens reuse inventoryContainer as openContainer, and OpenGuiHandler overwrites its windowId
        // with the server dummy container id. Restore windowId 0 on close so the server's inventory slot updates
        // (sent with window 0) are accepted again.
        if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.inventoryContainer.windowId = 0;
            if (mc.thePlayer.openContainer == mc.thePlayer.inventoryContainer) {
                mc.thePlayer.openContainer.windowId = 0;
            }
        }
    }

    // ---- drawing helpers backed by the shared UI components ----

    protected void drawBar(int x, int y, int width, int height, float progress, int fillColor) {
        YuleUiDraw.bar(x, y, width, height, progress, fillColor);
    }

    protected void drawItem(ItemStack stack, int x, int y) {
        YuleUiItem.drawItem(fontRendererObj, mc, stack, x, y);
    }

    protected void drawItemScaled(ItemStack stack, int x, int y, float scale) {
        YuleUiItem.drawItemScaled(fontRendererObj, mc, stack, x, y, scale);
    }

    protected void drawAspect(Aspect aspect, int x, int y) {
        YuleUiItem.drawAspect(mc, aspect, x, y);
    }

    protected void drawWrapped(String text, int x, int y, int width, int color) {
        YuleUiDraw.wrapped(fontRendererObj, text, x, y, width, color);
    }

    protected void drawInset(int x, int y, int width, int height) {
        YuleUiPanel.drawInset(x, y, width, height);
    }

    protected static String formatDuration(long millis) {
        return YuleUiDraw.formatDuration(millis);
    }
}
