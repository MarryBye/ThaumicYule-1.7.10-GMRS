package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/** Low-level drawing primitives shared by all Thaumic Yule screens and components. */
public final class YuleUiDraw {

    private YuleUiDraw() {}

    public static void rect(int x1, int y1, int x2, int y2, int color) {
        if (x1 > x2) {
            int swap = x1;
            x1 = x2;
            x2 = swap;
        }
        if (y1 > y2) {
            int swap = y1;
            y1 = y2;
            y2 = swap;
        }
        float alpha = ((color >> 24) & 255) / 255.0F;
        float red = ((color >> 16) & 255) / 255.0F;
        float green = ((color >> 8) & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        Tessellator tessellator = Tessellator.instance;
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(red, green, blue, alpha);
        tessellator.startDrawingQuads();
        tessellator.addVertex(x1, y2, 0.0D);
        tessellator.addVertex(x2, y2, 0.0D);
        tessellator.addVertex(x2, y1, 0.0D);
        tessellator.addVertex(x1, y1, 0.0D);
        tessellator.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void bar(int x, int y, int width, int height, float progress, int fillColor) {
        rect(x - 1, y - 1, x + width + 1, y + height + 1, YuleUiTheme.GOLD);
        rect(x, y, x + width, y + height, YuleUiTheme.BAR_BG);
        float clamped = Math.max(0.0F, Math.min(1.0F, progress));
        int filled = Math.max(0, Math.min(width, Math.round(width * clamped)));
        if (filled > 0) {
            rect(x, y, x + filled, y + height, fillColor);
            rect(x, y, x + filled, y + 1, 0x55FFFFFF);
        }
    }

    public static void sectionHeader(FontRenderer font, String text, int x, int y, int width) {
        font.drawString(text, x, y, YuleUiTheme.GOLD);
        int lineX = x + font.getStringWidth(text) + 6;
        if (lineX < x + width) {
            rect(lineX, y + 4, x + width, y + 5, 0x66D7B45A);
        }
    }

    public static void wrapped(FontRenderer font, String text, int x, int y, int width, int color) {
        font.drawSplitString(text, x, y, width, color);
    }

    public static void centered(FontRenderer font, String text, int centerX, int y, int color) {
        font.drawString(text, centerX - font.getStringWidth(text) / 2, y, color);
    }

    public static String formatDuration(long millis) {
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
