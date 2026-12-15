package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

/**
 * Draws a 2D item icon as a flat quad without an EntityItem or RenderItem. Used for dishes on the holiday table;
 * avoids RenderItem.getInstance() because that static instance has no RenderManager in 1.7.10.
 */
public final class YuleItemQuadRenderer {

    private YuleItemQuadRenderer() {}

    public static void drawFlatItem(ItemStack stack, double x, double y, double z, float halfSize,
        float rotationDegrees) {
        if (stack == null || stack.getItem() == null) {
            return;
        }
        IIcon icon = stack.getIconIndex();
        if (icon == null) {
            return;
        }
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationItemsTexture);
        int color = stack.getItem()
            .getColorFromItemStack(stack, 0);
        float r = ((color >> 16) & 255) / 255.0F;
        float g = ((color >> 8) & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(rotationDegrees, 0.0F, 1.0F, 0.0F);
        GL11.glColor4f(r, g, b, 1.0F);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(icon.getMinU(), icon.getMinV());
        GL11.glVertex3f(-halfSize, 0.0F, -halfSize);
        GL11.glTexCoord2f(icon.getMinU(), icon.getMaxV());
        GL11.glVertex3f(-halfSize, 0.0F, halfSize);
        GL11.glTexCoord2f(icon.getMaxU(), icon.getMaxV());
        GL11.glVertex3f(halfSize, 0.0F, halfSize);
        GL11.glTexCoord2f(icon.getMaxU(), icon.getMinV());
        GL11.glVertex3f(halfSize, 0.0F, -halfSize);
        GL11.glEnd();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
