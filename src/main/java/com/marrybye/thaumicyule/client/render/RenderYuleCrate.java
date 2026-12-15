package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.common.block.BlockYuleCrate;

/** Draws the wooden crate model for the crate's block metadata. */
public class RenderYuleCrate extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (tile.getWorldObj() == null) {
            return;
        }
        Block block = tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
        if (!(block instanceof BlockYuleCrate)) {
            return;
        }
        int meta = tile.getWorldObj()
            .getBlockMetadata(tile.xCoord, tile.yCoord, tile.zCoord);
        float timeTicks = tile.getWorldObj()
            .getTotalWorldTime() + partialTicks;
        float phase = tile.xCoord * 0.67F + tile.zCoord * 1.23F;
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        YuleModelRenderer.drawModel(BlockYuleCrate.getModelName(meta), 1.0F, 1.0F, 1.0F);
        YuleGlintRenderer.beginGlints();
        for (int i = 0; i < 2; i++) {
            float a = YuleGlintRenderer.twinkle(timeTicks, phase + i * 1.8F, 0.1F + i * 0.02F);
            YuleGlintRenderer.drawGlint(
                8.0F + (i == 0 ? -2.0F : 2.0F),
                11.0F + i * 1.5F,
                14.8F,
                0.9F + a * 1.0F,
                1.0F,
                0.88F,
                0.56F,
                a * a * 0.8F,
                i * 41.0F);
        }
        YuleGlintRenderer.endGlints();
        YuleModelRenderer.endModelPass();
    }
}
