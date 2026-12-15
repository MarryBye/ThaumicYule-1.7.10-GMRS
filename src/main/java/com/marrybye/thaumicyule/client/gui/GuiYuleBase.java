package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;

import thaumcraft.api.aspects.Aspect;

/**
 * Shared festive panel for Thaumic Yule screens: dark evergreen body, crimson header, gold trim and a small snow pass.
 * Every screen is drawn from the same palette so the three objects feel like one set.
 */
public abstract class GuiYuleBase extends GuiScreen {

    protected static final int COLOR_GOLD = 0xFFD7B45A;
    protected static final int COLOR_GOLD_LIGHT = 0xFFFFE7B0;
    protected static final int COLOR_TEXT = 0xFFF3EAD3;
    protected static final int COLOR_MUTED = 0xFFAEBFB5;
    protected static final int COLOR_RED = 0xFF8E2626;
    protected static final int COLOR_RED_DARK = 0xFF682020;
    protected static final int COLOR_GREEN = 0xFF2D6A4F;
    protected static final int COLOR_PANEL = 0xFF163228;
    protected static final int COLOR_PANEL_INNER = 0xFF1E3F33;
    protected static final int COLOR_BAR_BG = 0xFF0E221B;

    protected final int tileX;
    protected final int tileY;
    protected final int tileZ;
    protected final int xSize = 300;
    protected final int ySize = 236;
    protected int guiLeft;
    protected int guiTop;
    private final List<YuleButton> buttons = new ArrayList<YuleButton>();

    protected GuiYuleBase(int x, int y, int z) {
        this.tileX = x;
        this.tileY = y;
        this.tileZ = z;
    }

    protected static final class YuleButton {

        final int id;
        final int x;
        final int y;
        final int width;
        final int height;
        final String labelKey;
        boolean enabled = true;

        YuleButton(int id, int x, int y, int width, int height, String labelKey) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.labelKey = labelKey;
        }
    }

    protected abstract String getTitleKey();

    protected void buildButtons() {}

    protected void drawContent(int mouseX, int mouseY, float partialTicks) {}

    protected void onButton(int id) {}

    protected boolean onCustomClick(int mouseX, int mouseY) {
        return false;
    }

    protected void addButton(int id, int relX, int relY, int width, int height, String labelKey) {
        buttons.add(new YuleButton(id, guiLeft + relX, guiTop + relY, width, height, labelKey));
    }

    protected YuleButton getButton(int id) {
        for (YuleButton button : buttons) {
            if (button.id == id) {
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

    protected void playClick() {
        if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.playSound("gui.button.press", 1.0F, 1.0F);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawPanel();
        drawSnow();
        fontRendererObj.drawStringWithShadow(tr(getTitleKey()), guiLeft + 16, guiTop + 9, COLOR_GOLD_LIGHT);
        drawContent(mouseX, mouseY, partialTicks);
        drawButtons(mouseX, mouseY);
        fontRendererObj
            .drawString(tr("gui.thaumicyule.common.closehint"), guiLeft + 16, guiTop + ySize - 15, 0xFF8FA79B);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawPanel() {
        // Soft shadow, gold outer trim, deep green body, crimson header.
        drawRect(guiLeft + 4, guiTop + 5, guiLeft + xSize + 4, guiTop + ySize + 5, 0x66000000);
        drawRect(guiLeft - 2, guiTop - 2, guiLeft + xSize + 2, guiTop + ySize + 2, COLOR_GOLD);
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, COLOR_PANEL);
        drawRect(guiLeft + 2, guiTop + 2, guiLeft + xSize - 2, guiTop + 27, COLOR_RED);
        drawRect(guiLeft + 2, guiTop + 27, guiLeft + xSize - 2, guiTop + 29, COLOR_GOLD);
        drawRect(guiLeft + 2, guiTop + 29, guiLeft + xSize - 2, guiTop + ySize - 2, COLOR_PANEL);
        drawRect(guiLeft + 4, guiTop + 31, guiLeft + xSize - 4, guiTop + 32, 0x55304E40);
        // Little corner studs, no external textures.
        int stud = 0xFFE6C36A;
        drawRect(guiLeft + 4, guiTop + 4, guiLeft + 8, guiTop + 8, stud);
        drawRect(guiLeft + xSize - 8, guiTop + 4, guiLeft + xSize - 4, guiTop + 8, stud);
        drawRect(guiLeft + 4, guiTop + ySize - 8, guiLeft + 8, guiTop + ySize - 4, stud);
        drawRect(guiLeft + xSize - 8, guiTop + ySize - 8, guiLeft + xSize - 4, guiTop + ySize - 4, stud);
    }

    private void drawSnow() {
        long now = System.currentTimeMillis();
        int left = guiLeft + 5;
        int right = guiLeft + xSize - 5;
        int top = guiTop + 32;
        int bottom = guiTop + ySize - 20;
        int height = bottom - top;
        for (int i = 0; i < 26; i++) {
            int seed = i * 7919 + 31;
            int baseX = left + Math.abs(seed * 37) % (right - left);
            int speed = 9 + Math.abs(seed) % 11;
            int drift = (int) ((now / 120L + i * 17L) % 13L) - 6;
            int y = top + (int) ((now / 60L * speed + i * 43L) % height);
            int color = (i % 3 == 0) ? 0x77CFE8FF : 0x66FFFFFF;
            drawRect(baseX + drift, y, baseX + drift + ((i & 1) == 0 ? 2 : 1), y + 2, color);
        }
    }

    private void drawButtons(int mouseX, int mouseY) {
        for (YuleButton button : buttons) {
            boolean hovered = mouseX >= button.x && mouseX < button.x + button.width
                && mouseY >= button.y
                && mouseY < button.y + button.height;
            int fill;
            int border;
            if (!button.enabled) {
                fill = 0xFF3A403C;
                border = 0xFF68736C;
            } else if (hovered) {
                fill = 0xFF9A3030;
                border = 0xFFFFE7B0;
            } else {
                fill = COLOR_RED;
                border = COLOR_GOLD;
            }
            drawRect(button.x, button.y, button.x + button.width, button.y + button.height, border);
            drawRect(button.x + 1, button.y + 1, button.x + button.width - 1, button.y + button.height - 1, fill);
            drawRect(
                button.x + 2,
                button.y + 2,
                button.x + button.width - 2,
                button.y + 3,
                button.enabled ? 0x55FFE7B0 : 0x22888888);
            String label = tr(button.labelKey);
            int textColor = button.enabled ? (hovered ? 0xFFFFF3D0 : COLOR_TEXT) : 0xFF9AA39D;
            drawCenteredString(
                fontRendererObj,
                label,
                button.x + button.width / 2,
                button.y + (button.height - 8) / 2,
                textColor);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            for (YuleButton button : buttons) {
                if (button.enabled && mouseX >= button.x
                    && mouseX < button.x + button.width
                    && mouseY >= button.y
                    && mouseY < button.y + button.height) {
                    playClick();
                    onButton(button.id);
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
        if (keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    // ---- drawing helpers ----

    protected void drawBar(int x, int y, int width, int height, float progress, int fillColor) {
        drawRect(x - 1, y - 1, x + width + 1, y + height + 1, COLOR_GOLD);
        drawRect(x, y, x + width, y + height, COLOR_BAR_BG);
        int filled = Math.max(0, Math.min(width, Math.round(width * Math.max(0.0F, Math.min(1.0F, progress)))));
        if (filled > 0) {
            drawRect(x, y, x + filled, y + height, fillColor);
            drawRect(x, y, x + filled, y + 1, 0x55FFFFFF);
        }
    }

    protected void drawItem(ItemStack stack, int x, int y) {
        if (stack == null) {
            return;
        }
        RenderItem.getInstance()
            .renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, x, y);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected void drawItemScaled(ItemStack stack, int x, int y, float scale) {
        if (stack == null) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        RenderItem.getInstance()
            .renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, 0, 0);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected void drawAspect(Aspect aspect, int x, int y) {
        if (aspect == null) {
            return;
        }
        ResourceLocation image = aspect.getImage();
        if (image == null) {
            drawRect(x, y, x + 16, y + 16, aspect.getColor() | 0xFF000000);
            return;
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(image);
        drawTexturedModalRect(x, y, 0, 0, 16, 16);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected void drawSectionHeader(String text, int x, int y, int width) {
        fontRendererObj.drawString(text, x, y, COLOR_GOLD);
        int lineX = x + fontRendererObj.getStringWidth(text) + 6;
        if (lineX < x + width) {
            drawRect(lineX, y + 4, x + width, y + 5, 0x66D7B45A);
        }
    }

    protected void drawWrapped(String text, int x, int y, int width, int color) {
        fontRendererObj.drawSplitString(text, x, y, width, color);
    }

    protected static String formatDuration(long millis) {
        long totalSeconds = Math.max(0L, millis / 1000L);
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }
}
