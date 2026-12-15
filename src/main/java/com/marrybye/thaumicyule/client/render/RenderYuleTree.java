package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Stage-driven Thaum-Yolka renderer. One downloaded tree model is scaled from a 2.5-block sapling to a 28-block
 * giant; ornaments, lantern candles and the star topper are added as the tree awakens.
 */
public class RenderYuleTree extends TileEntitySpecialRenderer {

    private static final float[] WIDTH_FACTORS = { 0.42F, 0.48F, 0.55F, 0.59F, 0.62F, 0.64F };
    private static final float[] ORNAMENT_RINGS = { 0.34F, 0.47F, 0.60F, 0.72F, 0.83F };
    private static final int[] ORNAMENTS_PER_RING = { 4, 4, 4, 3, 3 };

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleTree)) {
            return;
        }
        TileEntityYuleTree tree = (TileEntityYuleTree) tile;
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        float height = TileEntityYuleTree.TREE_HEIGHTS[stage];
        // The downloaded model is 32 pixels tall. At scale 1 a pixel is 1/16 block, so height = 32 * sY / 16.
        float scaleY = height / 2.0F;
        float scaleXZ = scaleY * WIDTH_FACTORS[stage];

        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        GL11.glScalef(scaleXZ, scaleY, scaleXZ);

        float tintR = 1.0F;
        float tintG = 1.0F;
        float tintB = 1.0F;
        if (stage == 0) {
            tintR = 0.72F;
            tintG = 0.90F;
            tintB = 1.0F;
        } else if (stage == 1) {
            tintR = 0.80F;
            tintG = 0.86F;
            tintB = 0.82F;
        }
        YuleModelRenderer.drawModel("yule_tree", tintR, tintG, tintB);

        if (stage >= 2) {
            drawOrnaments(stage);
        }
        if (stage >= 3) {
            drawBranchCandles(stage);
        }
        if (stage >= 4) {
            drawStar(stage);
        }
        YuleModelRenderer.endModelPass();
    }

    private void drawOrnaments(int stage) {
        int rings = stage == 2 ? 2 : stage == 3 ? 3 : stage == 4 ? 4 : 5;
        for (int ring = 0; ring < rings; ring++) {
            float hfrac = ORNAMENT_RINGS[ring];
            float centerY = 32.0F * hfrac - 0.3F;
            float radius = 7.2F * (1.0F - hfrac) * 0.95F;
            int count = ORNAMENTS_PER_RING[ring];
            for (int i = 0; i < count; i++) {
                double angle = Math.toRadians(i * (360.0D / count) + ring * 47.0D + 18.0D);
                float px = 8.0F + (float) Math.cos(angle) * radius;
                float pz = 8.0F + (float) Math.sin(angle) * radius;
                float size = 0.085F + stage * 0.018F + (ring & 1) * 0.008F;
                float r = 1.0F, g = 1.0F, b = 1.0F;
                if (ring == 1) {
                    r = 1.0F;
                    g = 0.78F;
                    b = 0.78F;
                } else if (ring == 2) {
                    r = 0.80F;
                    g = 0.92F;
                    b = 1.0F;
                } else if (ring == 3) {
                    r = 1.0F;
                    g = 0.90F;
                    b = 0.55F;
                }
                GL11.glPushMatrix();
                GL11.glTranslatef(px, centerY, pz);
                GL11.glRotatef(ring * 31.0F + i * 67.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(size, size, size);
                GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
                YuleModelRenderer.drawModel("yule_ornament", r, g, b);
                GL11.glPopMatrix();
            }
        }
    }

    private void drawBranchCandles(int stage) {
        float[] heights = { 0.50F, 0.64F, 0.76F };
        int count = stage == 3 ? 2 : 3;
        for (int i = 0; i < count; i++) {
            float hfrac = heights[i];
            double angle = Math.toRadians(60.0D + i * 130.0D);
            float radius = 7.2F * (1.0F - hfrac) * 0.95F;
            float px = 8.0F + (float) Math.cos(angle) * radius;
            float pz = 8.0F + (float) Math.sin(angle) * radius;
            float size = 0.082F + stage * 0.006F;
            GL11.glPushMatrix();
            GL11.glTranslatef(px, 32.0F * hfrac - 0.5F, pz);
            GL11.glRotatef(i * 70.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(size, size, size);
            GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_candle", 1.0F, 0.96F, 0.80F);
            GL11.glPopMatrix();
        }
    }

    private void drawStar(int stage) {
        float size = 0.085F + stage * 0.028F;
        GL11.glPushMatrix();
        GL11.glTranslatef(8.0F, 31.0F, 8.0F);
        GL11.glScalef(size, size, size);
        GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
        YuleModelRenderer.drawModel("yule_star", 1.0F, 0.95F, 0.74F);
        GL11.glPopMatrix();
    }
}
