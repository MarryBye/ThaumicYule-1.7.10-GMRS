package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

/** Frost's Magic Mailbox model with a small slowly turning, gently bobbing waiting present. */
public class RenderYuleMailbox extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleMailbox)) {
            return;
        }
        TileEntityYuleMailbox mailbox = (TileEntityYuleMailbox) tile;
        float time = tile.getWorldObj()
            .getTotalWorldTime() + partialTicks;

        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        YuleModelRenderer.drawModel("yule_mailbox", 1.0F, 1.0F, 1.0F);

        if (mailbox.hasPendingGift()) {
            // Small waiting present: slowly rotates and gently bobs in place; the mailbox body stays still.
            float bobPx = (float) Math.sin(time * 0.025F) * 0.30F;
            float spin = (time * 0.65F) % 360.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(8.0F, 22.8F + bobPx, 8.0F);
            GL11.glRotatef(spin, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(0.38F, 0.38F, 0.38F);
            GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_present", 1.0F, 0.98F, 0.9F);
            GL11.glPopMatrix();
        }
        YuleModelRenderer.endModelPass();
    }
}
