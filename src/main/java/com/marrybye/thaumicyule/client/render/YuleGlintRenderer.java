package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.ThaumicYule;

/**
 * Additive sparkle glints drawn as three crossed textured quads inside an active model pass (model-pixel space).
 * Used by the mechanical tree ornament animations (unique/animated hanging ornaments, garlands, tinsel and topper);
 * ambient decoration/table/mailbox/planner/crate glints were intentionally removed.
 */
public final class YuleGlintRenderer {

    private static final ResourceLocation SPARKLE = new ResourceLocation(
        ThaumicYule.MODID,
        "textures/models/yule_sparkle.png");

    private YuleGlintRenderer() {}

    public static float twinkle(float time, float phase, float speed) {
        return 0.5F + 0.5F * (float) Math.sin(time * speed + phase);
    }

    public static void beginGlints() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(SPARKLE);
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
    }

    public static void drawGlint(float x, float y, float z, float size, float r, float g, float b, float alpha,
        float yaw) {
        if (alpha <= 0.01F) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        GL11.glColor4f(r, g, b, Math.min(1.0F, alpha));
        GL11.glBegin(GL11.GL_QUADS);
        // XY plane.
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(-size, -size, 0.0F);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(size, -size, 0.0F);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(size, size, 0.0F);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(-size, size, 0.0F);
        // ZY plane.
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(0.0F, -size, -size);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(0.0F, -size, size);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(0.0F, size, size);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(0.0F, size, -size);
        // XZ plane.
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(-size, 0.0F, -size);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(size, 0.0F, -size);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(size, 0.0F, size);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(-size, 0.0F, size);
        GL11.glEnd();
        GL11.glPopMatrix();
    }

    public static void endGlints() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
    }
}
