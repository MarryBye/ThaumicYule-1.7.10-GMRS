package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.block.BlockYuleCrate;
import com.marrybye.thaumicyule.common.block.BlockYuleKitchen;
import com.marrybye.thaumicyule.common.block.BlockYuleWallCabinet;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/**
 * Draws wooden crates (single and merged double-wide), standing kitchen cabinets and hanging wall cabinets with their
 * sliding drawers and swinging doors animated while their storage screen is open.
 */
public class RenderYuleCrate extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (tile.getWorldObj() == null || !(tile instanceof TileEntityYuleCrate)) {
            return;
        }
        TileEntityYuleCrate crate = (TileEntityYuleCrate) tile;
        Block block = tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
        int meta = tile.getWorldObj()
            .getBlockMetadata(tile.xCoord, tile.yCoord, tile.zCoord);
        float open = crate.getOpenAmount(partialTicks);
        if (block == ModBlocks.yuleCrate) {
            renderCrate(crate, meta, x, y, z, open);
        } else if (block == ModBlocks.yuleKitchen) {
            renderKitchen(crate, block, meta, x, y, z, open);
        } else if (block == ModBlocks.yuleWallCabinet) {
            renderWallCabinet(crate, block, meta, x, y, z, open);
        }
    }

    private void renderCrate(TileEntityYuleCrate crate, int meta, double x, double y, double z, float open) {
        boolean doubleCrate = false;
        if (BlockYuleCrate.getPartner(crate.getWorldObj(), crate.xCoord, crate.yCoord, crate.zCoord, crate) != null) {
            if (!BlockYuleCrate.isDoubleMaster(crate.getWorldObj(), crate.xCoord, crate.yCoord, crate.zCoord, crate)) {
                return; // The double model is drawn once from its master cell.
            }
            doubleCrate = true;
        }
        int rotation = crate.getRotation();
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        applyFloorRotation(rotation);
        String body = doubleCrate ? BlockYuleCrate.getDoubleBodyModel(meta) : BlockYuleCrate.getBodyModel(meta);
        String drawers = doubleCrate ? BlockYuleCrate.getDoubleDrawersModel(meta)
            : BlockYuleCrate.getDrawersModel(meta);
        YuleModelRenderer.drawModel(body, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, open * 4.2F);
        YuleModelRenderer.drawModel(drawers, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
        YuleModelRenderer.endModelPass();
    }

    private void renderKitchen(TileEntityYuleCrate tile, Block block, int meta, double x, double y, double z,
        float open) {
        int safeMeta = BlockYuleKitchen.safeMeta(meta);
        int rotation = tile.getRotation();
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        applyFloorRotation(rotation);
        YuleModelRenderer.drawModel(BlockYuleKitchen.getBodyModel(safeMeta), 1.0F, 1.0F, 1.0F);
        if (BlockYuleKitchen.hasDrawer(safeMeta) && open > 0.001F) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, open * 4.5F);
            YuleModelRenderer.drawModel(BlockYuleKitchen.getDrawerModel(safeMeta), 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        } else if (BlockYuleKitchen.hasDrawer(safeMeta)) {
            YuleModelRenderer.drawModel(BlockYuleKitchen.getDrawerModel(safeMeta), 1.0F, 1.0F, 1.0F);
        }
        if (BlockYuleKitchen.hasDoors(safeMeta)) {
            drawDoor(BlockYuleKitchen.getDoorLeftModel(safeMeta), 1.0F, 15.35F, -open * 78.0F);
            drawDoor(BlockYuleKitchen.getDoorRightModel(safeMeta), 15.0F, 15.35F, open * 78.0F);
        }
        YuleModelRenderer.endModelPass();
    }

    private void renderWallCabinet(TileEntityYuleCrate tile, Block block, int meta, double x, double y, double z,
        float open) {
        int safeMeta = BlockYuleWallCabinet.safeMeta(meta);
        int mountFace = tile.getMountFace();
        int rotation = tile.getRotation();
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        RenderYuleDecor.applyOrientation((BlockYuleWallCabinet) block, safeMeta, mountFace, rotation);
        YuleModelRenderer.drawModel(BlockYuleWallCabinet.getBodyModel(safeMeta), 1.0F, 1.0F, 1.0F);
        if (BlockYuleWallCabinet.hasDrawer(safeMeta)) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, open * 3.0F);
            YuleModelRenderer.drawModel(BlockYuleWallCabinet.getDrawerModel(safeMeta), 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
        if (BlockYuleWallCabinet.hasDoors(safeMeta)) {
            drawDoor(BlockYuleWallCabinet.getDoorLeftModel(safeMeta), 1.0F, 7.65F, -open * 72.0F);
            drawDoor(BlockYuleWallCabinet.getDoorRightModel(safeMeta), 15.0F, 7.65F, open * 72.0F);
        }
        YuleModelRenderer.endModelPass();
    }

    private static void drawDoor(String modelName, float hingeX, float hingeZ, float angle) {
        GL11.glPushMatrix();
        if (angle != 0.0F) {
            GL11.glTranslatef(hingeX, 8.0F, hingeZ);
            GL11.glRotatef(angle, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-hingeX, -8.0F, -hingeZ);
        }
        YuleModelRenderer.drawModel(modelName, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    /** Applies the same block-centre yaw rotation used by floor decorations and furniture. */
    private static void applyFloorRotation(int rotation) {
        GL11.glTranslatef(8.0F, 0.0F, 8.0F);
        GL11.glRotatef((rotation & 3) * 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
    }
}
