package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

public class RenderYuleMailbox extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleMailbox)) {
            return;
        }
        TileEntityYuleMailbox mailbox = (TileEntityYuleMailbox) tile;
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        YuleModelRenderer.drawModel("yule_mailbox", 1.0F, 1.0F, 1.0F);
        if (mailbox.hasPendingGift()) {
            // A small bobbing present above the mailbox signals that a gift is waiting.
            float bob = 1.6F
                + (float) Math.sin((System.currentTimeMillis() % 2400L) / 2400.0D * Math.PI * 2.0D) * 0.12F;
            GL11.glPushMatrix();
            GL11.glTranslatef(8.0F, bob * 16.0F, 8.0F);
            GL11.glRotatef((System.currentTimeMillis() % 5000L) / 5000.0F * 360.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_present", 1.0F, 0.98F, 0.9F);
            GL11.glPopMatrix();
        }
        YuleModelRenderer.endModelPass();
    }
}
