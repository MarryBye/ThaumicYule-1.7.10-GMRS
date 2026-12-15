package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;

public class RenderYuleTable extends TileEntitySpecialRenderer {

    private static final double[][] DISH_POSITIONS = { { 0.30D, 0.32D }, { 0.70D, 0.32D }, { 0.30D, 0.70D },
        { 0.70D, 0.70D } };

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleTable)) {
            return;
        }
        TileEntityYuleTable table = (TileEntityYuleTable) tile;
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        YuleModelRenderer.drawModel("yule_table", 1.0F, 1.0F, 1.0F);
        if (table.isSetTable()) {
            // A small centerpiece candle appears only while the buffet is set.
            GL11.glPushMatrix();
            GL11.glTranslatef(8.0F, 16.2F, 8.0F);
            GL11.glScalef(0.65F, 0.65F, 0.65F);
            GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_candle", 1.0F, 0.95F, 0.80F);
            GL11.glPopMatrix();
        }
        if (table.getDishMask() != 0) {
            for (int i = 0; i < YuleDishes.COUNT; i++) {
                if (!table.hasDish(i)) {
                    continue;
                }
                ItemStack stack = YuleDishes.getDishStack(i);
                YuleItemQuadRenderer.drawFlatItem(
                    stack,
                    x + DISH_POSITIONS[i][0],
                    y + 1.025D,
                    z + DISH_POSITIONS[i][1],
                    0.23F,
                    i * 17.0F);
            }
        }
        YuleModelRenderer.endModelPass();
    }
}
