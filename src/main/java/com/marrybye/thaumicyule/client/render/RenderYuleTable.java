package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;

/**
 * Draws the holiday table. A complete 2x2 structure renders as one merged 2x2 table (origin tile only), with its
 * dishes laid out over the full tabletop; an incomplete block renders as a single 1x1 table.
 */
public class RenderYuleTable extends TileEntitySpecialRenderer {

    private static final float TABLETOP_Y = 16.15F;
    private static final float DISH_SCALE = 0.55F;

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityYuleTable)) {
            return;
        }
        TileEntityYuleTable table = (TileEntityYuleTable) tile;
        TileEntityYuleTable origin = table.resolveOriginTile();
        float timeTicks = tile.getWorldObj() == null ? 0.0F
            : tile.getWorldObj()
                .getTotalWorldTime() + partialTicks;

        if (origin == null) {
            // Standalone single block: static 1x1 table model.
            YuleModelRenderer.beginModelPass();
            YuleModelRenderer.applyBlockSpace(x, y, z);
            YuleModelRenderer.drawModel("yule_table", 1.0F, 1.0F, 1.0F);
            YuleModelRenderer.endModelPass();
            return;
        }
        // Only the lower-x/lower-z origin tile renders the merged 2x2 table.
        if (table.xCoord != origin.xCoord || table.zCoord != origin.zCoord) {
            return;
        }

        float animProgress = origin.getAnimProgress(partialTicks);
        int animType = origin.getAnimType();
        float feastEnvelope = animProgress >= 0.0F && animType == YuleAnim.TABLE_FEAST
            ? (float) Math.sin(Math.PI * animProgress)
            : 0.0F;

        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        // Dedicated 32x32 merged table model: four outer legs, full plank top, no overlapping glass/quartz faces.
        YuleModelRenderer.drawModel("yule_table_2x2", 1.0F, 1.0F, 1.0F);

        int quadrantX = Math.max(0, Math.min(1, tile.xCoord - origin.xCoord));
        int quadrantZ = Math.max(0, Math.min(1, tile.zCoord - origin.zCoord));
        boolean active = origin.isActiveState();
        if (quadrantX == 0 && quadrantZ == 0) {
            for (int i = 0; i < YuleDishes.COUNT; i++) {
                if (origin.getDelivered(i) <= 0) {
                    continue;
                }
                int col = i % 4;
                int row = i / 4;
                // Dishes are laid out on a 4 x 2 grid over the merged 32 x 32 pixel tabletop.
                float localX = 4 + col * 8;
                float localZ = 8 + row * 16;
                float bob = feastEnvelope > 0.0F
                    ? feastEnvelope * (float) Math.sin(animProgress * Math.PI * 4.0F + i * 0.8F) * 0.7F
                    : 0.0F;
                drawDish(YuleDishes.getDishModel(i), localX, localZ, TABLETOP_Y + bob, (i * 37 + 15) % 360);
            }
            if (active) {
                // A small centrepiece candle appears at the shared corner in the middle of the 2x2 table.
                GL11.glPushMatrix();
                GL11.glTranslatef(16.0F, TABLETOP_Y, 16.0F);
                GL11.glScalef(0.55F, 0.55F, 0.55F);
                GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
                YuleModelRenderer.drawModel("yule_candle", 1.0F, 0.95F, 0.80F);
                YuleFlameRenderer.drawFlame(8.0F, 13.05F, 8.0F, 2.0F, 2.85F, timeTicks, 0.4F);
                GL11.glPopMatrix();
            }
        }
        YuleModelRenderer.endModelPass();
    }

    private static void drawDish(String modelName, float localX, float localZ, float tabletopY, float rotation) {
        GL11.glPushMatrix();
        GL11.glTranslatef(localX, tabletopY, localZ);
        GL11.glRotatef(rotation, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(DISH_SCALE, DISH_SCALE, DISH_SCALE);
        GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
        YuleModelRenderer.drawModel(modelName, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
