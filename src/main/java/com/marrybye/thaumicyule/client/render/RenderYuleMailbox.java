package com.marrybye.thaumicyule.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

/** Animated Frost's Magic Mailbox model with a bobbing present, celebration reactions and sparkle glints. */
public class RenderYuleMailbox extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleMailbox)) {
            return;
        }
        TileEntityYuleMailbox mailbox = (TileEntityYuleMailbox) tile;
        float timeTicks = tile.getWorldObj() == null ? 0.0F
            : tile.getWorldObj()
                .getTotalWorldTime() + partialTicks;
        float phase = tile.xCoord * 0.73F + tile.zCoord * 1.17F;
        float animProgress = mailbox.getAnimProgress(partialTicks);
        int animType = mailbox.getAnimType();

        float rotX = 0.0F;
        float rotY = 0.0F;
        float rotZ = 0.0F;
        float offY = 0.0F;
        float scaleXZ = 1.0F;
        float scaleY = 1.0F;
        float envelope = 0.0F;
        if (animProgress >= 0.0F) {
            float p = animProgress;
            envelope = (float) Math.sin(Math.PI * p);
            if (animType == YuleAnim.MAILBOX_OPEN) {
                rotX += (float) Math.sin(p * Math.PI * 3.0F) * 11.0F * (1.0F - p * 0.55F);
                offY += Math.abs((float) Math.sin(p * Math.PI * 4.0F)) * 2.6F * (1.0F - p * 0.45F);
            } else if (animType == YuleAnim.MAILBOX_CLAIM) {
                rotY += p * 360.0F;
                offY += envelope * 4.5F;
                scaleXZ *= 1.0F + 0.08F * envelope;
                scaleY *= 1.0F + 0.08F * envelope;
            } else {
                offY += Math.abs((float) Math.sin(p * Math.PI * 4.0F)) * 3.5F * (1.0F - p * 0.5F);
                rotY += (float) Math.sin(p * Math.PI * 4.0F) * 12.0F * (1.0F - p * 0.4F);
            }
        }

        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        GL11.glTranslatef(8.0F, 0.0F, 8.0F);
        GL11.glTranslatef(0.0F, offY, 0.0F);
        if (rotZ != 0.0F) {
            GL11.glRotatef(rotZ, 0.0F, 0.0F, 1.0F);
        }
        if (rotX != 0.0F) {
            GL11.glRotatef(rotX, 1.0F, 0.0F, 0.0F);
        }
        if (rotY != 0.0F) {
            GL11.glRotatef(rotY, 0.0F, 1.0F, 0.0F);
        }
        GL11.glScalef(scaleXZ, scaleY, scaleXZ);
        GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
        YuleModelRenderer.drawModel("yule_mailbox", 1.0F, 1.0F, 1.0F);

        List<float[]> glints = new ArrayList<float[]>();
        // Twinkling glints on the brass mailbox.
        for (int i = 0; i < 3; i++) {
            float a = YuleGlintRenderer.twinkle(timeTicks, phase + i * 1.61F, 0.1F + i * 0.015F);
            glints.add(
                new float[] { 4.5F + i * 2.2F, 8.5F + (i % 2) * 3.5F, 8.0F + (i - 1) * 0.8F, 0.9F + a * 1.1F, 1.0F,
                    0.9F, 0.6F, a * a * 0.8F, i * 43.0F });
        }
        if (mailbox.hasPendingGift()) {
            // A small present hovering above the mailbox signals that a gift is waiting; it only moves on claim.
            float bob = 1.7F + envelope * 1.4F;
            float spin = 30.0F + (animProgress >= 0.0F ? animProgress * 540.0F : 0.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef(8.0F, bob * 16.0F, 8.0F);
            GL11.glRotatef(spin, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_present", 1.0F, 0.98F, 0.9F);
            GL11.glPopMatrix();
            for (int i = 0; i < 4; i++) {
                float a = YuleGlintRenderer.twinkle(timeTicks, phase + i * 1.9F + 0.8F, 0.12F);
                float angle = i * 1.5708F + phase;
                glints.add(
                    new float[] { 8.0F + (float) Math.cos(angle) * 4.2F, bob * 16.0F + 2.0F + (i & 1) * 3.2F,
                        8.0F + (float) Math.sin(angle) * 4.2F, 0.9F + a * 1.2F, 1.0F, 0.86F, 0.5F, a * a * 0.9F,
                        i * 47.0F });
            }
        }
        if (envelope > 0.02F) {
            int count = animType == YuleAnim.MAILBOX_CLAIM ? 7 : 4;
            for (int i = 0; i < count; i++) {
                float angle = phase + i * (6.283185F / count) + animProgress * 3.0F;
                float radius = 3.5F + animProgress * 6.5F;
                float alpha = envelope * (0.5F + 0.45F * YuleGlintRenderer.twinkle(timeTicks, phase + i * 1.3F, 0.24F));
                glints.add(
                    new float[] { 8.0F + (float) Math.cos(angle) * radius, 9.0F + (i % 3) * 2.4F + animProgress * 4.0F,
                        8.0F + (float) Math.sin(angle) * radius, 1.2F + envelope * 1.5F,
                        animType == YuleAnim.MAILBOX_CLAIM ? 1.0F : 0.95F, 0.9F, 0.64F, alpha, i * 39.0F });
            }
        }
        if (!glints.isEmpty()) {
            YuleGlintRenderer.beginGlints();
            for (float[] g : glints) {
                YuleGlintRenderer.drawGlint(g[0], g[1], g[2], g[3], g[4], g[5], g[6], g[7], g[8]);
            }
            YuleGlintRenderer.endGlints();
        }
        YuleModelRenderer.endModelPass();
    }
}
