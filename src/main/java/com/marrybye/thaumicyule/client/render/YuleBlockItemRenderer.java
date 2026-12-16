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
import com.marrybye.thaumicyule.common.block.BlockYuleWrappedGift;

/**
 * Renders every placeable Thaumic Yule block as its real 3D model in GUI inventory slots, in the hand and as a dropped
 * item. Ordinary items keep their 2D textures.
 */
public class YuleBlockItemRenderer implements IItemRenderer {

    /** Maximum projected size in the 16x16 GUI slot, leaving room so no model touches or overflows the slot border. */
    private static final float INVENTORY_TARGET_PX = 13.0F;
    /** Normalised model fit in one world block unit for held/dropped items. */
    private static final float HAND_FIT = 0.92F;

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY || type == ItemRenderType.EQUIPPED
            || type == ItemRenderType.EQUIPPED_FIRST_PERSON
            || type == ItemRenderType.ENTITY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        if (type == ItemRenderType.ENTITY) {
            return helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING
                || helper == ItemRendererHelper.BLOCK_3D;
        }
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            return helper == ItemRendererHelper.EQUIPPED_BLOCK;
        }
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (item == null || item.getItem() == null) {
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
        if (type == ItemRenderType.INVENTORY) {
            renderInventoryModel(modelName, model);
        } else if (type == ItemRenderType.ENTITY) {
            renderEntityModel(modelName, model);
        } else {
            renderUnitModel(modelName, model);
        }
    }

    private static void renderInventoryModel(String modelName, YuleModelRenderer.BakedModel model) {
        float width = model.maxX - model.minX;
        float height = model.maxY - model.minY;
        float depth = model.maxZ - model.minZ;
        if (width + height + depth <= 0.0001F) {
            return;
        }
        float centerX = (model.minX + model.maxX) * 0.5F;
        float centerY = (model.minY + model.maxY) * 0.5F;
        float centerZ = (model.minZ + model.maxZ) * 0.5F;
        // Compute the true projected extents after the isometric GUI rotations so tall, wide and flat models all fit.
        double rotY = Math.toRadians(225.0D);
        double rotX = Math.toRadians(30.0D);
        double cosY = Math.cos(rotY);
        double sinY = Math.sin(rotY);
        double cosX = Math.cos(rotX);
        double sinX = Math.sin(rotX);
        float maxProjX = 0.0F;
        float maxProjY = 0.0F;
        for (int corner = 0; corner < 8; corner++) {
            float dx = (corner & 1) == 0 ? model.minX - centerX : model.maxX - centerX;
            float dy = (corner & 2) == 0 ? model.minY - centerY : model.maxY - centerY;
            float dz = (corner & 4) == 0 ? model.minZ - centerZ : model.maxZ - centerZ;
            double rx = dx * cosY + dz * sinY;
            double rz = -dx * sinY + dz * cosY;
            double ry = dy * cosX - rz * sinX;
            maxProjX = Math.max(maxProjX, (float) Math.abs(rx));
            maxProjY = Math.max(maxProjY, (float) Math.abs(ry));
        }
        float extent = Math.max(maxProjX, maxProjY) * 2.0F;
        if (extent <= 0.0001F) {
            return;
        }
        float scale = INVENTORY_TARGET_PX / extent;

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

    /**
     * Normalises the model into a unit block cube (0..1 in X/Z, grounded at y=0) for the standard Forge held-item and
     * dropped-item transforms.
     */
    private static void renderUnitModel(String modelName, YuleModelRenderer.BakedModel model) {
        float width = model.maxX - model.minX;
        float height = model.maxY - model.minY;
        float depth = model.maxZ - model.minZ;
        float maxDimension = Math.max(width, Math.max(height, depth));
        if (maxDimension <= 0.0001F) {
            return;
        }
        float scale = HAND_FIT / maxDimension;
        float centerX = (model.minX + model.maxX) * 0.5F;
        float centerZ = (model.minZ + model.maxZ) * 0.5F;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.5F, 0.02F, 0.5F);
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(-centerX, -model.minY, -centerZ);
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.drawModel(modelName, 1.0F, 1.0F, 1.0F);
        YuleModelRenderer.endModelPass();
        GL11.glPopMatrix();
    }

    /** Dropped items are rendered centred on the entity item origin, which Forge has already scaled by 0.5. */
    private static void renderEntityModel(String modelName, YuleModelRenderer.BakedModel model) {
        float width = model.maxX - model.minX;
        float height = model.maxY - model.minY;
        float depth = model.maxZ - model.minZ;
        float maxDimension = Math.max(width, Math.max(height, depth));
        if (maxDimension <= 0.0001F) {
            return;
        }
        float scale = HAND_FIT / maxDimension;
        float centerX = (model.minX + model.maxX) * 0.5F;
        float centerY = (model.minY + model.maxY) * 0.5F;
        float centerZ = (model.minZ + model.maxZ) * 0.5F;
        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, scale);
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
        if (block == com.marrybye.thaumicyule.common.block.ModBlocks.yuleCrate) {
            return com.marrybye.thaumicyule.common.block.BlockYuleCrate.getModelName(stack.getItemDamage());
        }
        if (block instanceof BlockYuleGift) {
            return "yule_present";
        }
        if (block instanceof BlockYuleWrappedGift) {
            return "yule_wrapped_gift";
        }
        if (block instanceof BlockYuleDecor) {
            return ((BlockYuleDecor) block).getModelName(stack.getItemDamage());
        }
        // Crate handled above; furniture extends BlockYuleDecor and resolves its model there.
        return null;
    }
}
