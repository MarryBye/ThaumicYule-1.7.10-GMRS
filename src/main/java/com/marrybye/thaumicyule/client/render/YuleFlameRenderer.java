package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.ThaumicYule;

/** Draws the animated 8-frame candle flame strip in whatever model-space transform is currently active. */
public final class YuleFlameRenderer {

    private static final ResourceLocation FLAME_STRIP = new ResourceLocation(
        ThaumicYule.MODID,
        "textures/models/yule_candle_flame_strip.png");
    private static final int FRAMES = 8;

    private YuleFlameRenderer() {}

    /**
     * Draws two crossed flame quads. Coordinates are in model pixels, matching {@link YuleModelRenderer}; the caller
     * owns the model pass.
     */
    public static void drawFlame(float x, float baseY, float z, float width, float height, float time, float phase) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(FLAME_STRIP);
        int frame = ((int) Math.floor(time * 0.42F + phase * 2.3F)) % FRAMES;
        if (frame < 0) {
            frame += FRAMES;
        }
        float v0 = frame / (float) FRAMES;
        float v1 = (frame + 1.0F) / FRAMES;
        float flicker = 0.86F + 0.14F * (float) Math.sin(time * 0.9F + phase * 2.1F);
        float sway = width * 0.13F * (float) Math.sin(time * 0.55F + phase * 1.7F);
        float h = height * flicker;
        float w = width * (0.93F + 0.07F * (float) Math.sin(time * 1.25F + phase));
        float tipW = w * 0.34F;
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glColor4f(1.0F, 0.94F, 0.82F, 1.0F);
        // Plane facing Z.
        quadXY(x - w * 0.5F, x + w * 0.5F, x + sway, baseY, baseY + h, z, v0, v1, tipW, w);
        // Plane facing X.
        quadZY(x, z - w * 0.5F, z + w * 0.5F, z + sway, baseY, baseY + h, v0, v1, tipW, w);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    private static void quadXY(float x0, float x1, float tipX, float y0, float y1, float z, float vTop, float vBottom,
        float tipHalf, float baseHalf) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, vBottom);
        GL11.glVertex3f(x0, y0, z);
        GL11.glTexCoord2f(1.0F, vBottom);
        GL11.glVertex3f(x1, y0, z);
        GL11.glTexCoord2f(1.0F, vTop);
        GL11.glVertex3f(tipX + tipHalf * 0.5F, y1, z);
        GL11.glTexCoord2f(0.0F, vTop);
        GL11.glVertex3f(tipX - tipHalf * 0.5F, y1, z);
        GL11.glEnd();
    }

    private static void quadZY(float x, float z0, float z1, float tipZ, float y0, float y1, float vTop, float vBottom,
        float tipHalf, float baseHalf) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, vBottom);
        GL11.glVertex3f(x, y0, z0);
        GL11.glTexCoord2f(1.0F, vBottom);
        GL11.glVertex3f(x, y0, z1);
        GL11.glTexCoord2f(1.0F, vTop);
        GL11.glVertex3f(x, y1, tipZ + tipHalf * 0.5F);
        GL11.glTexCoord2f(0.0F, vTop);
        GL11.glVertex3f(x, y1, tipZ - tipHalf * 0.5F);
        GL11.glEnd();
    }
}
