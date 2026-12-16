package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.block.BlockYulePlanner;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

/** Draws the wall-mounted Holiday Planning Table with reaction swaying and mood level-up motion. */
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
        float animProgress = planner == null ? -1.0F : planner.getAnimProgress(partialTicks);
        int animType = planner == null ? 0 : planner.getAnimType();
        float rotZ = 0.0F;
        float offY = 0.0F;
        float scale = 1.0F;
        if (animProgress >= 0.0F) {
            float p = animProgress;
            float envelope = (float) Math.sin(Math.PI * p);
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
        // Master is the bottom-centre cell; the 3x2 board is centred horizontally on it and 2 blocks tall.
        GL11.glTranslatef(8.0F, 16.0F, 8.0F);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, offY, 0.0F);
        GL11.glRotatef(rotZ, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(-8.0F, -16.0F, -8.0F);
        YuleModelRenderer.drawModel("yule_planner", 1.0F, 1.0F, 1.0F);
        YuleModelRenderer.endModelPass();
    }
}
