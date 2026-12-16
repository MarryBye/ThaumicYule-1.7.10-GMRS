package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.block.BlockYulePlanner;

/** Draws the static wall-mounted Holiday Planning Table board. */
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
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        // Master is the bottom-centre cell; the 3x2 board is centred horizontally on it and 2 blocks tall.
        GL11.glTranslatef(8.0F, 16.0F, 8.0F);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-8.0F, -16.0F, -8.0F);
        YuleModelRenderer.drawModel("yule_planner", 1.0F, 1.0F, 1.0F);
        YuleModelRenderer.endModelPass();
    }
}
