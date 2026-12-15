package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleGift;
import com.marrybye.thaumicyule.common.block.BlockYuleMailbox;
import com.marrybye.thaumicyule.common.block.BlockYulePlanner;
import com.marrybye.thaumicyule.common.block.BlockYuleTable;
import com.marrybye.thaumicyule.common.block.BlockYuleTree;

/**
 * Renders every placeable Thaumic Yule block as its real 3D model in inventory slots and GUI item slots.
 * Ordinary items keep their 2D textures.
 */
public class YuleBlockItemRenderer implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (type != ItemRenderType.INVENTORY || item == null || item.getItem() == null) {
            return;
        }
        String modelName = resolveModel(item);
        if (modelName == null) {
            return;
        }
        YuleModelRenderer.BakedModel model = YuleModelRenderer.getModel(modelName);
        if (model.quads.isEmpty()) {
            return;
        }
        float width = model.maxX - model.minX;
        float height = model.maxY - model.minY;
        float depth = model.maxZ - model.minZ;
        float maxDimension = Math.max(width, Math.max(height, depth));
        if (maxDimension <= 0.0001F) {
            return;
        }
        float scale = 13.0F / maxDimension;
        float centerX = (model.minX + model.maxX) * 0.5F;
        float centerY = (model.minY + model.maxY) * 0.5F;
        float centerZ = (model.minZ + model.maxZ) * 0.5F;

        // Modern Minecraft GUI block display: isometric view, centred in the 16x16 slot.
        GL11.glPushMatrix();
        GL11.glTranslatef(8.0F, 8.0F, 0.0F);
        GL11.glScalef(scale, -scale, scale);
        GL11.glRotatef(30.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(225.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-centerX, -centerY, -centerZ);
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.drawModel(modelName, 1.0F, 1.0F, 1.0F);
        YuleModelRenderer.endModelPass();
        GL11.glPopMatrix();
    }

    private static String resolveModel(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block instanceof BlockYuleTree) {
            return "yule_tree";
        }
        if (block instanceof BlockYuleMailbox) {
            return "yule_mailbox";
        }
        if (block instanceof BlockYulePlanner) {
            return "yule_planner";
        }
        if (block instanceof BlockYuleTable) {
            return "yule_table";
        }
        if (block instanceof BlockYuleGift) {
            return "yule_present";
        }
        if (block instanceof BlockYuleDecor) {
            return ((BlockYuleDecor) block).getModelName(stack.getItemDamage());
        }
        return null;
    }
}
