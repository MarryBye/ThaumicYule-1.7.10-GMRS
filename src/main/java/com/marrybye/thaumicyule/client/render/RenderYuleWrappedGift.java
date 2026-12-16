package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleWrappedGift;

/** Draws player-wrapped gifts; right-click playing a short wiggle followed by the lid popping off. */
public class RenderYuleWrappedGift extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleWrappedGift)) {
            return;
        }
        TileEntityYuleWrappedGift gift = (TileEntityYuleWrappedGift) tile;
        float progress = gift.getUnwrapProgress(partialTicks);
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        if (progress < 0.0F) {
            YuleModelRenderer.drawModel("yule_wrapped_gift", 1.0F, 1.0F, 1.0F);
        } else {
            renderUnwrap(progress);
        }
        YuleModelRenderer.endModelPass();
    }

    private static void renderUnwrap(float progress) {
        float p = Math.max(0.0F, Math.min(1.0F, progress));

        // Box shakes for a moment, bulges slightly, then collapses as the contents pop out.
        float shake = p < 0.35F ? (float) Math.sin(Math.PI * p / 0.35F) : 0.0F;
        float wiggle = shake * (float) Math.sin(p * Math.PI * 14.0F) * 6.0F;
        float bodyScale;
        if (p < 0.45F) {
            bodyScale = 1.0F + 0.10F * (float) Math.sin(Math.PI * p / 0.45F);
        } else {
            float q = (p - 0.45F) / 0.55F;
            bodyScale = Math.max(0.0F, 1.0F - q * q);
        }
        if (bodyScale > 0.01F) {
            GL11.glPushMatrix();
            GL11.glTranslatef(8.0F, 0.0F, 8.0F);
            GL11.glRotatef(wiggle, 0.0F, 0.0F, 1.0F);
            GL11.glScalef(bodyScale, bodyScale, bodyScale);
            GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_wrapped_gift_body", 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }

        // Lid waits briefly, then pops up, spins away and shrinks out.
        float lift = p < 0.25F ? 0.0F : (p - 0.25F) / 0.75F;
        lift = Math.max(0.0F, Math.min(1.0F, lift));
        float eased = 1.0F - (1.0F - lift) * (1.0F - lift);
        float lidScale = Math.max(0.0F, 1.0F - eased * 1.05F);
        if (lidScale > 0.01F) {
            GL11.glPushMatrix();
            GL11.glTranslatef(eased * 4.0F, eased * 11.0F, -eased * 2.0F);
            GL11.glTranslatef(8.0F, 9.0F, 8.0F);
            GL11.glRotatef(eased * 95.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(eased * 40.0F, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(lidScale, lidScale, lidScale);
            GL11.glTranslatef(-8.0F, -9.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_wrapped_gift_lid", 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
    }
}
