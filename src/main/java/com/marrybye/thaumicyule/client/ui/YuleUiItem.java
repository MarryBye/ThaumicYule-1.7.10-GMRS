package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import thaumcraft.api.aspects.Aspect;

/** Item stack, aspect icon and slot drawing helpers reused across every Yule screen. */
public final class YuleUiItem {

    private YuleUiItem() {}

    public static void drawItem(FontRenderer font, Minecraft mc, ItemStack stack, int x, int y) {
        if (stack == null) {
            return;
        }
        RenderItem.getInstance()
            .renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x, y);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawItemScaled(FontRenderer font, Minecraft mc, ItemStack stack, int x, int y, float scale) {
        if (stack == null) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        RenderItem.getInstance()
            .renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, 0, 0);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawSlot(FontRenderer font, Minecraft mc, ItemStack stack, int x, int y, int width, int height) {
        YuleUiPanel.drawInset(x, y, width, height);
        if (stack != null) {
            int itemX = x + (width - 16) / 2;
            int itemY = y + (height - 16) / 2;
            drawItem(font, mc, stack, itemX, itemY);
        }
    }

    public static void drawAspect(Minecraft mc, Aspect aspect, int x, int y) {
        if (aspect == null) {
            return;
        }
        ResourceLocation image = aspect.getImage();
        if (image == null) {
            YuleUiDraw.rect(x, y, x + 16, y + 16, aspect.getColor() | 0xFF000000);
            return;
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(image);
        // drawTexturedModalRect lives on Gui; use a tiny textured quad directly.
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + 16, 0.0D, 0.0D, 1.0D);
        tessellator.addVertexWithUV(x + 16, y + 16, 0.0D, 1.0D, 1.0D);
        tessellator.addVertexWithUV(x + 16, y, 0.0D, 1.0D, 0.0D);
        tessellator.addVertexWithUV(x, y, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
