package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.ModBlocks;

public class RenderYuleDecor extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (tile.getWorldObj() == null) {
            return;
        }
        Block block = tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
        if (block == ModBlocks.yuleGift) {
            float bob = (float) Math.sin((System.currentTimeMillis() % 1800L) / 1800.0D * Math.PI * 2.0D) * 0.04F;
            YuleModelRenderer.beginModelPass();
            YuleModelRenderer.applyBlockSpace(x, y + bob, z);
            YuleModelRenderer.drawModel("yule_present", 1.0F, 0.97F, 0.86F);
            YuleModelRenderer.endModelPass();
            return;
        }
        if (!(block instanceof BlockYuleDecor)) {
            return;
        }
        int meta = tile.getWorldObj()
            .getBlockMetadata(tile.xCoord, tile.yCoord, tile.zCoord);
        BlockYuleDecor decor = (BlockYuleDecor) block;
        YuleModelRenderer.renderBlockModel(decor.getModelName(meta), x, y, z);
    }
}
