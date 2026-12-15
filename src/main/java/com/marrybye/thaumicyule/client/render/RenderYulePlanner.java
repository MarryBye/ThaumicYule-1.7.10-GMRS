package com.marrybye.thaumicyule.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.block.BlockYulePlanner;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

/** Draws the wall-mounted Holiday Planning Table with a gentle sway, glints and mood level-up reactions. */
public class RenderYulePlanner extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (tile.getWorldObj() == null) {
            return;
        }
        Block block = tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
        if (!(block instanceof BlockYulePlanner)) {
            return;
        }
        int meta = tile.getWorldObj()
            .getBlockMetadata(tile.xCoord, tile.yCoord, tile.zCoord);
        float yaw;
        switch (BlockYulePlanner.getWallDir(meta)) {
            case BlockYulePlanner.WALL_NORTH:
                yaw = 180.0F;
                break;
            case BlockYulePlanner.WALL_WEST:
                yaw = -90.0F;
                break;
            case BlockYulePlanner.WALL_EAST:
                yaw = 90.0F;
                break;
            case BlockYulePlanner.WALL_SOUTH:
            default:
                yaw = 0.0F;
                break;
        }
        TileEntityYulePlanner planner = tile instanceof TileEntityYulePlanner ? (TileEntityYulePlanner) tile : null;
        float timeTicks = tile.getWorldObj()
            .getTotalWorldTime() + partialTicks;
        float phase = tile.xCoord * 0.61F + tile.zCoord * 1.31F + tile.yCoord * 0.43F;
        float animProgress = planner == null ? -1.0F : planner.getAnimProgress(partialTicks);
        int animType = planner == null ? 0 : planner.getAnimType();
        float rotZ = 0.0F;
        float offY = 0.0F;
        float scale = 1.0F;
        float envelope = 0.0F;
        if (animProgress >= 0.0F) {
            float p = animProgress;
            envelope = (float) Math.sin(Math.PI * p);
            if (animType == YuleAnim.PLANNER_LEVEL) {
                scale *= 1.0F + 0.13F * envelope;
                offY += envelope * 1.8F;
                rotZ += (float) Math.sin(p * Math.PI * 6.0F) * 9.0F * (1.0F - p * 0.55F);
            } else {
                offY += Math.abs((float) Math.sin(p * Math.PI * 4.0F)) * 2.4F * (1.0F - p * 0.5F);
                rotZ += (float) Math.sin(p * Math.PI * 4.0F) * 4.0F * (1.0F - p * 0.5F);
            }
        }
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        GL11.glTranslatef(8.0F, 0.0F, 8.0F);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-8.0F, offY, -8.0F);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        GL11.glRotatef(rotZ, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
        YuleModelRenderer.drawModel("yule_planner", 1.0F, 1.0F, 1.0F);
        List<float[]> glints = new ArrayList<float[]>();
        for (int i = 0; i < 4; i++) {
            float a = YuleGlintRenderer.twinkle(timeTicks, phase + i * 1.71F, 0.105F + i * 0.012F);
            glints.add(
                new float[] { 3.5F + (i * 3.6F) % 9.0F, 4.0F + (i * 2.9F) % 8.0F, 16.35F, 0.85F + a * 1.1F, 1.0F, 0.9F,
                    0.55F, a * a * 0.85F, i * 41.0F });
        }
        if (envelope > 0.02F) {
            int count = animType == YuleAnim.PLANNER_LEVEL ? 8 : 4;
            for (int i = 0; i < count; i++) {
                float angle = phase + i * (6.283185F / count) + animProgress * 3.2F;
                float radius = 3.5F + animProgress * 6.0F;
                float r = i % 3 == 0 ? 1.0F : i % 3 == 1 ? 0.72F : 1.0F;
                float g = i % 3 == 0 ? 0.86F : 0.95F;
                float b = i % 3 == 0 ? 0.48F : i % 3 == 1 ? 0.7F : 0.55F;
                glints.add(
                    new float[] { 8.0F + (float) Math.cos(angle) * radius, 8.0F + (float) Math.sin(angle) * radius,
                        16.6F, 1.2F + envelope * 1.5F, r, g, b,
                        envelope * (0.55F + 0.4F * YuleGlintRenderer.twinkle(timeTicks, phase + i * 1.4F, 0.25F)),
                        i * 37.0F });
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
