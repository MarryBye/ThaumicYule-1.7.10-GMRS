package com.marrybye.thaumicyule.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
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
        resetItemState();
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
        resetItemState();
    }

    /** Restores flat GUI state after item rendering so following rectangles/text keep their own colours. */
    private static void resetItemState() {
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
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

    /** Standard 16x16 inventory/ornament slot well used by container screens. */
    public static void drawSlotWell(int x, int y) {
        YuleUiDraw.rect(x - 1, y - 1, x + YuleUiTheme.SLOT_SIZE + 1, y + YuleUiTheme.SLOT_SIZE + 1, YuleUiTheme.BORDER);
        YuleUiDraw.rect(x, y, x + YuleUiTheme.SLOT_SIZE, y + YuleUiTheme.SLOT_SIZE, YuleUiTheme.SLOT_BG);
        YuleUiDraw.rect(x, y, x + YuleUiTheme.SLOT_SIZE - 1, y + 1, YuleUiTheme.SLOT_SHADOW);
        YuleUiDraw.rect(x, y, x + 1, y + YuleUiTheme.SLOT_SIZE - 1, YuleUiTheme.SLOT_SHADOW);
    }

    /** Small coloured icon used for effect/potion and rarity swatches. */
    public static void drawColorSwatch(int x, int y, int size, int color) {
        YuleUiDraw.rect(x, y, x + size, y + size, YuleUiTheme.opaque(color));
    }

    public static void drawAspect(Minecraft mc, Aspect aspect, int x, int y) {
        if (aspect == null) {
            return;
        }
        ResourceLocation image = aspect.getImage();
        if (image == null) {
            drawColorSwatch(x, y, 16, aspect.getColor());
            return;
        }
        GL11.glDisable(GL11.GL_LIGHTING);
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
