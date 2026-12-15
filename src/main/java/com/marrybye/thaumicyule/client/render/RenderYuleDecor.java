package com.marrybye.thaumicyule.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleDecorCozy;
import com.marrybye.thaumicyule.common.block.BlockYuleFurniture;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

public class RenderYuleDecor extends TileEntitySpecialRenderer {

    private static final ResourceLocation FIRE_TEX_0 = new ResourceLocation(
        ThaumicYule.MODID,
        "textures/models/yule_fire_0.png");
    private static final ResourceLocation FIRE_TEX_1 = new ResourceLocation(
        ThaumicYule.MODID,
        "textures/models/yule_fire_1.png");

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (tile.getWorldObj() == null) {
            return;
        }
        Block block = tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
        if (block == ModBlocks.yuleGift) {
            float time = tile.getWorldObj()
                .getTotalWorldTime() + partialTicks;
            YuleModelRenderer.beginModelPass();
            YuleModelRenderer.applyBlockSpace(x, y, z);
            YuleModelRenderer.drawModel("yule_present", 1.0F, 0.97F, 0.86F);
            drawGiftGlints(tile, time);
            YuleModelRenderer.endModelPass();
            return;
        }
        if (!(block instanceof BlockYuleDecor)) {
            return;
        }
        int meta = tile.getWorldObj()
            .getBlockMetadata(tile.xCoord, tile.yCoord, tile.zCoord);
        // Only the master cell of an enlarged multi-block decoration draws the shared big model.
        if (tile instanceof TileEntityYuleDecor && ((TileEntityYuleDecor) tile).isMultiStructure()) {
            if (((TileEntityYuleDecor) tile).isMultiPart()) {
                return;
            }
        }
        BlockYuleDecor decor = (BlockYuleDecor) block;
        String modelName = decor.getModelName(meta);
        int mountFace = 0;
        int rotation = 0;
        if (tile instanceof TileEntityYuleDecor) {
            mountFace = ((TileEntityYuleDecor) tile).getMountFace();
            rotation = ((TileEntityYuleDecor) tile).getRotation();
        }
        // Models with a separately animated part (snowman waving arm, nutcracker arm, music-box keys).
        String partModelName = null;
        int partKind = 0;
        if (block == ModBlocks.yuleDecor && meta == 7) {
            modelName = "yule_snowman_big_body";
            partModelName = "yule_snowman_big_arm";
            partKind = 1;
        } else if (block == ModBlocks.yuleDecorFestive && meta == 8) {
            modelName = "yule_nutcracker_body";
            partModelName = "yule_nutcracker_arm";
            partKind = 2;
        } else if (block == ModBlocks.yuleDecorFestive && meta == 15) {
            modelName = "yule_music_box_body";
            partModelName = "yule_music_box_keys";
            partKind = 3;
        }
        boolean fireplace = block == ModBlocks.yuleDecorCozy && BlockYuleDecorCozy.isFireplaceMeta(meta);
        boolean candle = (block == ModBlocks.yuleDecor && (meta == 2 || meta == 5))
            || (block == ModBlocks.yuleDecorCozy && meta == 12);
        float time = (tile.getWorldObj()
            .getTotalWorldTime() + partialTicks);
        TileEntityYuleDecor decorTile = tile instanceof TileEntityYuleDecor ? (TileEntityYuleDecor) tile : null;
        float animProgress = decorTile == null ? -1.0F : decorTile.getAnimProgress(partialTicks);
        int animType = decorTile == null ? 0 : decorTile.getAnimType();
        float phase = tile.xCoord * 0.73F + tile.zCoord * 1.17F + tile.yCoord * 0.41F;
        boolean partReaction = partKind != 0 && animProgress >= 0.0F
            && ((partKind == 1 && animType == YuleAnim.DANCE) || (partKind == 2 && animType == YuleAnim.CHOMP)
                || (partKind == 3 && animType == YuleAnim.MUSIC_BOX));
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        if (block == ModBlocks.yuleFurniture && BlockYuleFurniture.isTableMeta(meta)) {
            // Tables are world-axis squares; their outer-corner legs must follow world neighbours.
            if (!partReaction) {
                applyDecorAnimation(tile, decorTile, block, meta, 0, time, partialTicks, animType, animProgress, phase);
            }
            drawConnectableTable(tile, meta);
            drawDecorGlints(tile, block, meta, decorTile, time, animProgress, animType);
            YuleModelRenderer.endModelPass();
            return;
        }
        applyOrientation(decor, meta, mountFace, rotation);
        if (!partReaction) {
            applyDecorAnimation(
                tile,
                decorTile,
                block,
                meta,
                mountFace,
                time,
                partialTicks,
                animType,
                animProgress,
                phase);
        }
        YuleModelRenderer.drawModel(modelName, 1.0F, 1.0F, 1.0F);
        if (partModelName != null) {
            YuleModelRenderer.BakedModel partModel = YuleModelRenderer.getModel(partModelName);
            if (!partModel.quads.isEmpty()) {
                GL11.glPushMatrix();
                if (partReaction) {
                    float p = animProgress;
                    float env = (float) Math.sin(Math.PI * p);
                    if (partKind == 1) {
                        // Snowman wave: raise the twig arm from the shoulder and wave it up and down.
                        float pivotX = partModel.minX + (partModel.maxX - partModel.minX) * 0.18F;
                        float pivotY = partModel.minY + (partModel.maxY - partModel.minY) * 0.58F;
                        float pivotZ = (partModel.minZ + partModel.maxZ) * 0.5F;
                        float angle = env * (16.0F + (float) Math.sin(p * Math.PI * 6.0F) * 26.0F);
                        rotateAround(pivotX, pivotY, pivotZ, 0.0F, 0.0F, angle);
                    } else if (partKind == 2) {
                        // Nutcracker: lift the right arm and wave it.
                        float pivotX = partModel.minX + (partModel.maxX - partModel.minX) * 0.08F;
                        float pivotY = partModel.maxY - (partModel.maxY - partModel.minY) * 0.12F;
                        float pivotZ = (partModel.minZ + partModel.maxZ) * 0.5F;
                        float angle = env * (28.0F + (float) Math.sin(p * Math.PI * 6.0F) * 22.0F);
                        rotateAround(pivotX, pivotY, pivotZ, 0.0F, 0.0F, angle);
                    } else if (partKind == 3) {
                        // Music box: the keys/comb tines bounce while the tune plays.
                        float bounce = Math.abs((float) Math.sin(time * 0.55F)) * 0.65F;
                        GL11.glTranslatef(0.0F, bounce, 0.0F);
                    }
                }
                YuleModelRenderer.drawModel(partModelName, 1.0F, 1.0F, 1.0F);
                GL11.glPopMatrix();
            }
        }
        if (block == ModBlocks.yuleFurniture && BlockYuleFurniture.isChairMeta(meta)) {
            // Connector rails follow world neighbours, so draw them in unrotated block space.
            YuleModelRenderer.endModelPass();
            YuleModelRenderer.beginModelPass();
            YuleModelRenderer.applyBlockSpace(x, y, z);
            drawChairRails(tile, meta);
            YuleModelRenderer.endModelPass();
            return;
        }
        float fireBoost = 1.0F;
        if (animType == YuleAnim.STOKE && animProgress >= 0.0F) {
            fireBoost = 1.0F + 0.35F * (float) Math.sin(Math.PI * animProgress);
        }
        if (fireplace) {
            drawFire(tile, partialTicks, fireBoost);
        } else if (candle) {
            drawCandleFlames(decor, block, meta, time);
        } else if (block == ModBlocks.yuleDecorFestive && meta >= 4 && meta <= 7) {
            drawBellConnections(tile, decor, meta, mountFace, rotation);
        }
        drawDecorGlints(tile, block, meta, decorTile, time, animProgress, animType);
        YuleModelRenderer.endModelPass();
    }

    private static void rotateAround(float px, float py, float pz, float rotX, float rotY, float rotZ) {
        GL11.glTranslatef(px, py, pz);
        if (rotZ != 0.0F) {
            GL11.glRotatef(rotZ, 0.0F, 0.0F, 1.0F);
        }
        if (rotX != 0.0F) {
            GL11.glRotatef(rotX, 1.0F, 0.0F, 0.0F);
        }
        if (rotY != 0.0F) {
            GL11.glRotatef(rotY, 0.0F, 1.0F, 0.0F);
        }
        GL11.glTranslatef(-px, -py, -pz);
    }

    private static void scaleAround(float px, float py, float pz, float sx, float sy, float sz) {
        GL11.glTranslatef(px, py, pz);
        GL11.glScalef(sx, sy, sz);
        GL11.glTranslatef(-px, -py, -pz);
    }

    /** Right-click reaction motion only; decorations stay completely still between interactions. */
    private static void applyDecorAnimation(TileEntity tile, TileEntityYuleDecor decorTile, Block block, int meta,
        int mountFace, float time, float partialTicks, int animType, float animProgress, float phase) {
        if (animProgress < 0.0F) {
            return;
        }
        float pivotY = mountFace == 1 ? 15.0F : mountFace >= 2 ? 8.0F : 0.0F;
        float rotZ = 0.0F;
        float rotX = 0.0F;
        float rotY = 0.0F;
        float offY = 0.0F;
        float offX = 0.0F;
        float offZ = 0.0F;
        float scaleXZ = 1.0F;
        float scaleY = 1.0F;
        float p = animProgress;
        float pulse = (float) Math.sin(Math.PI * p);
        switch (animType) {
            case YuleAnim.SWAY:
                rotZ += (float) Math.sin(p * Math.PI * 5.0F) * 14.0F * (1.0F - p * 0.65F);
                rotX += (float) Math.sin(p * Math.PI * 3.0F) * 4.5F * (1.0F - p * 0.5F);
                break;
            case YuleAnim.SPIN:
                rotY += p * 360.0F;
                offY += pulse * 2.5F;
                scaleXZ *= 1.0F + 0.08F * pulse;
                break;
            case YuleAnim.BELL:
                rotZ += (float) Math.sin(p * Math.PI * 7.0F) * 28.0F * (1.0F - p * 0.6F);
                break;
            case YuleAnim.CHOMP:
                float bite = (float) Math.sin(p * Math.PI * 5.0F);
                rotX += bite * 6.0F;
                offY += Math.abs(bite) * 1.0F;
                scaleY *= 1.0F - 0.04F * Math.max(0.0F, bite);
                break;
            case YuleAnim.DANCE:
                offY += Math.abs((float) Math.sin(p * Math.PI * 5.0F)) * 3.5F * (1.0F - p * 0.4F);
                rotY += (float) Math.sin(p * Math.PI * 3.0F) * 18.0F * (1.0F - p * 0.4F);
                rotZ += (float) Math.sin(p * Math.PI * 5.0F) * 7.0F * (1.0F - p * 0.4F);
                break;
            case YuleAnim.SHAKE:
                float shake = (1.0F - p) * (1.0F - p);
                rotY += (float) Math.sin(p * Math.PI * 20.0F) * 11.0F * shake;
                offX += (float) Math.sin(p * Math.PI * 24.0F) * 1.5F * shake;
                offZ += (float) Math.cos(p * Math.PI * 20.0F) * 1.2F * shake;
                break;
            case YuleAnim.BOUNCE:
                offY += Math.abs((float) Math.sin(p * Math.PI * 3.0F)) * 3.2F * (1.0F - p * 0.5F);
                scaleXZ *= 1.0F + 0.04F * pulse;
                scaleY *= 1.0F + 0.04F * pulse;
                break;
            case YuleAnim.SQUISH:
                scaleY *= 1.0F - 0.15F * pulse;
                scaleXZ *= 1.0F + 0.1F * pulse;
                break;
            case YuleAnim.KETTLE:
                rotZ += (float) Math.sin(p * Math.PI * 8.0F) * 5.5F * (1.0F - p * 0.5F);
                offY += Math.abs((float) Math.sin(p * Math.PI * 3.0F)) * 1.2F * (1.0F - p * 0.5F);
                break;
            case YuleAnim.MUSIC_BOX:
                // Music-box keys handle the visible motion; body stays still.
                break;
            case YuleAnim.STOKE:
                scaleXZ *= 1.0F + 0.025F * pulse;
                break;
            default:
                break;
        }
        if (rotZ != 0.0F || rotX != 0.0F || rotY != 0.0F) {
            rotateAround(8.0F, mountFace == 0 ? 0.0F : 8.0F, 8.0F, rotX, rotY, rotZ);
        }
        if (offX != 0.0F || offY != 0.0F || offZ != 0.0F) {
            GL11.glTranslatef(offX, offY, offZ);
        }
        if (scaleXZ != 1.0F || scaleY != 1.0F) {
            scaleAround(8.0F, mountFace == 0 ? 0.0F : pivotY, 8.0F, scaleXZ, scaleY, scaleXZ);
        }
    }

    private void drawGiftGlints(TileEntity tile, float time) {
        float phase = tile.xCoord * 0.7F + tile.zCoord * 1.3F;
        YuleGlintRenderer.beginGlints();
        for (int i = 0; i < 3; i++) {
            float a = YuleGlintRenderer.twinkle(time, phase + i * 2.1F, 0.11F);
            float alpha = a * a * 0.85F;
            float glintX = 4.0F + (i * 3.7F) % 8.0F;
            float glintY = 7.0F + (i * 2.9F) % 7.0F;
            YuleGlintRenderer.drawGlint(glintX, glintY, 8.0F, 1.6F + a * 0.8F, 1.0F, 0.92F, 0.62F, alpha, i * 35.0F);
        }
        YuleGlintRenderer.endGlints();
    }

    private void drawDecorGlints(TileEntity tile, Block block, int meta, TileEntityYuleDecor decorTile, float time,
        float animProgress, int animType) {
        float phase = tile.xCoord * 0.83F + tile.zCoord * 1.31F + tile.yCoord * 0.47F;
        boolean hasVariant = hasVariantGlints(block, meta);
        if (!hasVariant && animProgress < 0.0F) {
            return;
        }
        YuleGlintRenderer.beginGlints();
        if (hasVariant) {
            drawVariantGlints(block, meta, time, phase);
        }
        if (animProgress >= 0.0F) {
            drawReactionGlints(time, phase, animProgress, animType, meta);
        }
        YuleGlintRenderer.endGlints();
    }

    private static boolean hasVariantGlints(Block block, int meta) {
        if (block == ModBlocks.yuleDecorFestive) {
            return (meta >= 0 && meta <= 13) || meta == 15;
        }
        if (block == ModBlocks.yuleDecor) {
            return meta == 0 || meta == 1
                || meta == 2
                || meta == 5
                || meta == 8
                || meta == 9
                || meta == 14
                || meta == 15;
        }
        if (block == ModBlocks.yuleDecorCozy) {
            return (meta >= 2 && meta <= 9) || meta == 11 || meta == 12;
        }
        if (block == ModBlocks.yuleDecorExtra) {
            return meta <= 2;
        }
        return block == ModBlocks.yuleFurniture && BlockYuleFurniture.isTableMeta(meta);
    }

    private boolean drawVariantGlints(Block block, int meta, float time, float phase) {
        int count = 0;
        float r = 1.0F;
        float g = 0.92F;
        float b = 0.66F;
        if (block == ModBlocks.yuleDecorFestive) {
            if (meta <= 3) {
                // Giant baubles: orbiting glints around the sphere.
                for (int i = 0; i < 3; i++) {
                    float a = YuleGlintRenderer.twinkle(time, phase + i * 2.3F, 0.085F);
                    float angle = i * 2.094F + phase;
                    float size = 1.4F + a * 1.1F;
                    YuleGlintRenderer.drawGlint(
                        8.0F + (float) Math.cos(angle) * 4.5F,
                        5.0F + i * 2.4F + (float) Math.sin(angle * 1.3F) * 1.5F,
                        8.0F + (float) Math.sin(angle) * 4.5F,
                        size,
                        1.0F,
                        0.94F,
                        0.7F,
                        a * a * 0.9F,
                        i * 40.0F);
                }
                return true;
            }
            if (meta >= 4 && meta <= 7) {
                r = 1.0F;
                g = 0.85F;
                b = 0.45F;
                count = 3;
            } else if (meta == 8 || meta == 9) {
                r = 1.0F;
                g = 0.86F;
                b = 0.55F;
                count = 2;
            } else if (meta == 15) {
                r = 1.0F;
                g = 0.88F;
                b = 0.55F;
                count = 4;
            } else if (meta >= 10 && meta <= 13) {
                r = 1.0F;
                g = 0.9F;
                b = 0.75F;
                count = 2;
            }
        } else if (block == ModBlocks.yuleDecor) {
            if (meta == 2 || meta == 5) {
                r = 1.0F;
                g = 0.78F;
                b = 0.42F;
                count = 2;
            } else if (meta == 8) {
                count = 2;
            } else if (meta == 0 || meta == 1 || meta == 9) {
                r = 1.0F;
                g = 0.88F;
                b = 0.58F;
                count = 2;
            } else if (meta == 14) {
                r = 1.0F;
                g = 0.82F;
                b = 0.45F;
                count = 3;
            } else if (meta == 15) {
                r = 1.0F;
                g = 0.9F;
                b = 0.65F;
                count = 5;
            }
        } else if (block == ModBlocks.yuleDecorCozy) {
            if (meta == 11) {
                r = 0.85F;
                g = 0.95F;
                b = 1.0F;
                count = 4;
            } else if (meta == 12) {
                r = 1.0F;
                g = 0.8F;
                b = 0.45F;
                count = 3;
            } else if (meta >= 7 && meta <= 9) {
                r = 1.0F;
                g = 0.88F;
                b = 0.6F;
                count = 2;
            } else if (meta >= 2 && meta <= 6) {
                r = 1.0F;
                g = 0.9F;
                b = 0.7F;
                count = 1;
            }
        } else if (block == ModBlocks.yuleDecorExtra) {
            if (meta <= 2) {
                r = 1.0F;
                g = 0.86F;
                b = 0.58F;
                count = 2;
            }
        } else if (block == ModBlocks.yuleFurniture) {
            if (BlockYuleFurniture.isTableMeta(meta)) {
                r = 1.0F;
                g = 0.9F;
                b = 0.62F;
                count = 2;
            }
        }
        for (int i = 0; i < count; i++) {
            float a = YuleGlintRenderer.twinkle(time, phase + i * 1.7F, 0.1F + i * 0.017F);
            float size = 1.1F + a * 1.1F;
            float gx;
            float gy;
            float gz;
            if (block == ModBlocks.yuleDecor && meta == 15) {
                gx = 5.0F + (i * 2.3F) % 6.0F;
                gy = 6.0F + (i * 4.1F) % 15.0F;
                gz = 5.0F + (i * 1.9F) % 6.0F;
            } else if (block == ModBlocks.yuleDecorCozy && meta == 11) {
                gx = 8.0F + (float) Math.cos(i * 1.6F + phase) * 2.8F;
                gy = 6.0F + i * 1.2F;
                gz = 8.0F + (float) Math.sin(i * 1.6F + phase) * 2.8F;
            } else if (block == ModBlocks.yuleDecorExtra && meta <= 2) {
                gx = 2.0F + i * 6.0F;
                gy = 7.0F + (i & 1) * 1.5F;
                gz = 8.0F;
            } else if (block == ModBlocks.yuleFurniture) {
                gx = i == 0 ? 3.0F : 13.0F;
                gy = 13.0F + i;
                gz = i == 0 ? 4.0F : 12.0F;
            } else if (block == ModBlocks.yuleDecorFestive && meta <= 3) {
                gx = 8.0F;
                gy = 8.0F;
                gz = 8.0F;
            } else {
                gx = 4.0F + (i * 3.1F) % 8.0F;
                gy = 4.0F + (i * 2.7F) % 8.0F;
                gz = 8.0F + (float) Math.sin(i * 1.7F) * 1.5F;
            }
            YuleGlintRenderer.drawGlint(gx, gy, gz, size, r, g, b, a * a * 0.85F, i * 37.0F);
        }
        return count > 0;
    }

    private void drawReactionGlints(float time, float phase, float progress, int animType, int meta) {
        float envelope = (float) Math.sin(Math.PI * progress);
        if (envelope <= 0.01F) {
            return;
        }
        float r = 1.0F;
        float g = 0.9F;
        float b = 0.62F;
        int count = 4;
        switch (animType) {
            case YuleAnim.BELL:
            case YuleAnim.CHOMP:
            case YuleAnim.DANCE:
                r = 1.0F;
                g = 0.84F;
                b = 0.42F;
                count = 5;
                break;
            case YuleAnim.SHAKE:
                r = 0.82F;
                g = 0.94F;
                b = 1.0F;
                count = 6;
                break;
            case YuleAnim.KETTLE:
                r = 0.95F;
                g = 0.95F;
                b = 0.95F;
                count = 4;
                break;
            case YuleAnim.MUSIC_BOX:
                r = 1.0F;
                g = 0.78F;
                b = 0.92F;
                count = 6;
                break;
            case YuleAnim.STOKE:
                r = 1.0F;
                g = 0.55F;
                b = 0.25F;
                count = 2;
                break;
            default:
                break;
        }
        for (int i = 0; i < count; i++) {
            float angle = phase + i * (6.283185F / count) + progress * 2.4F;
            float radius = 4.0F + progress * 5.5F;
            float alpha = envelope * (0.45F + 0.45F * YuleGlintRenderer.twinkle(time, phase + i * 1.3F, 0.22F));
            YuleGlintRenderer.drawGlint(
                8.0F + (float) Math.cos(angle) * radius,
                6.0F + (i % 3) * 2.2F + progress * 3.0F,
                8.0F + (float) Math.sin(angle) * radius,
                1.3F + envelope * 1.4F,
                r,
                g,
                b,
                alpha,
                i * 41.0F);
        }
    }

    /**
     * Jingle bells placed beside miniature spruces, fir branches or other bells show a short ribbon tying them
     * together so rows of decorations read as connected garlands.
     */
    private void drawBellConnections(TileEntity tile, BlockYuleDecor decor, int meta, int mountFace, int rotation) {
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        float[] top = decor.transformPointPx(meta, 8.0F, 9.2F, 8.0F, mountFace, rotation);
        boolean hasConnection = false;
        for (int[] dir : dirs) {
            if (isConnectableNeighbour(tile, dir[0], dir[1])) {
                hasConnection = true;
                break;
            }
        }
        if (!hasConnection) {
            return;
        }
        float[] color;
        switch (meta) {
            case 4:
                color = new float[] { 0.85F, 0.2F, 0.2F };
                break;
            case 5:
                color = new float[] { 0.95F, 0.78F, 0.3F };
                break;
            case 6:
                color = new float[] { 0.8F, 0.82F, 0.85F };
                break;
            default:
                color = new float[] { 0.25F, 0.65F, 0.3F };
                break;
        }
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(2.4F);
        GL11.glColor4f(color[0], color[1], color[2], 1.0F);
        for (int[] dir : dirs) {
            if (!isConnectableNeighbour(tile, dir[0], dir[1])) {
                continue;
            }
            float endX = 8.0F + dir[0] * 8.0F;
            float endZ = 8.0F + dir[1] * 8.0F;
            float endY = top[1] - 0.6F;
            GL11.glBegin(GL11.GL_LINE_STRIP);
            for (int step = 0; step <= 6; step++) {
                float t = step / 6.0F;
                float sag = (float) Math.sin(Math.PI * t) * 1.4F;
                GL11.glVertex3f(
                    top[0] + (endX - top[0]) * t,
                    top[1] + (endY - top[1]) * t - sag,
                    top[2] + (endZ - top[2]) * t);
            }
            GL11.glEnd();
        }
        GL11.glLineWidth(1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    /** Draws the tabletop plus only the outer-corner legs of the connected 3x3 table group. */
    private void drawConnectableTable(TileEntity tile, int meta) {
        String wood = BlockYuleFurniture.getWoodName(meta);
        YuleModelRenderer.drawModel("yule_table_top_" + wood, 1.0F, 1.0F, 1.0F);
        int[] signs = { -1, 1 };
        for (int cornerX : signs) {
            for (int cornerZ : signs) {
                if (!BlockYuleFurniture
                    .hasTableLegAt(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord, meta, cornerX, cornerZ)) {
                    continue;
                }
                GL11.glPushMatrix();
                if (cornerX > 0) {
                    GL11.glTranslatef(16.0F, 0.0F, 0.0F);
                    GL11.glScalef(-1.0F, 1.0F, 1.0F);
                }
                if (cornerZ > 0) {
                    GL11.glTranslatef(0.0F, 0.0F, 16.0F);
                    GL11.glScalef(1.0F, 1.0F, -1.0F);
                }
                YuleModelRenderer.drawModel("yule_table_leg_" + wood, 1.0F, 1.0F, 1.0F);
                GL11.glPopMatrix();
            }
        }
    }

    private void drawChairRails(TileEntity tile, int meta) {
        int[][] dirs = { { 1, 0, 0 }, { -1, 0, 180 }, { 0, 1, -90 }, { 0, -1, 90 } };
        for (int[] dir : dirs) {
            if (!BlockYuleFurniture
                .isChairConnected(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord, meta, dir[0], dir[1])) {
                continue;
            }
            GL11.glPushMatrix();
            GL11.glTranslatef(8.0F, 0.0F, 8.0F);
            GL11.glRotatef(dir[2], 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
            YuleModelRenderer.drawModel("yule_chair_rail", 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
    }

    private static boolean isConnectableNeighbour(TileEntity tile, int dx, int dz) {
        int nx = tile.xCoord + dx;
        int ny = tile.yCoord;
        int nz = tile.zCoord + dz;
        Block neighbour = tile.getWorldObj()
            .getBlock(nx, ny, nz);
        int neighbourMeta = tile.getWorldObj()
            .getBlockMetadata(nx, ny, nz);
        if (neighbour == ModBlocks.yuleDecor) {
            return neighbourMeta == 15 || neighbourMeta == 0 || neighbourMeta == 1;
        }
        if (neighbour == ModBlocks.yuleDecorExtra) {
            return neighbourMeta == 0 || neighbourMeta == 1 || neighbourMeta == 2;
        }
        return neighbour == ModBlocks.yuleDecorFestive && neighbourMeta >= 4 && neighbourMeta <= 7;
    }

    /** Applies the same transform used by BlockYuleDecor's bounds so visuals match collision and placement. */
    private static void applyOrientation(BlockYuleDecor decor, int meta, int mountFace, int rotation) {
        boolean flat = decor.isFlatOnHorizontal(meta) && (mountFace == 0 || mountFace == 1);
        float[] shift = decor.getTransformShiftPx(meta, mountFace, rotation);
        GL11.glTranslatef(shift[0], shift[1], shift[2]);
        GL11.glTranslatef(8.0F, 0.0F, 8.0F);
        GL11.glRotatef((rotation & 3) * 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
        if (flat) {
            GL11.glTranslatef(0.0F, 8.0F, 8.0F);
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -8.0F, -8.0F);
        }
    }

    private void drawCandleFlames(BlockYuleDecor decor, Block block, int meta, float time) {
        if (block == ModBlocks.yuleDecorCozy) {
            YuleFlameRenderer.drawFlame(6.1F, 5.4F, 6.1F, 1.7F, 2.7F, time, 0.2F);
            YuleFlameRenderer.drawFlame(9.9F, 6.4F, 6.1F, 1.55F, 2.9F, time, 1.4F);
            YuleFlameRenderer.drawFlame(8.0F, 4.6F, 9.6F, 1.8F, 2.6F, time, 2.6F);
        } else if (meta == 5) {
            YuleFlameRenderer.drawFlame(8.0F, 11.55F, 7.6F, 1.75F, 2.65F, time, 1.1F);
        } else {
            YuleFlameRenderer.drawFlame(8.0F, 13.05F, 8.0F, 2.0F, 2.85F, time, 0.4F);
        }
    }

    /** Draws the animated vanilla-fire frames inside the fireplace opening in model-pixel space. */
    private void drawFire(TileEntity tile, float partialTicks, float boost) {
        long ticks = tile.getWorldObj() == null ? 0L
            : tile.getWorldObj()
                .getTotalWorldTime();
        float time = ticks + partialTicks;
        // The vanilla fire sheets have an opaque dark background, so draw them additively: dark pixels add nothing
        // and the flame frames glow inside the firebox without needing a cutout alpha channel.
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        drawFireLayer(FIRE_TEX_0, time, 2.0F, 0.0F, boost);
        drawFireLayer(FIRE_TEX_1, time, 2.5F, 8.0F, 0.82F * boost);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void drawFireLayer(ResourceLocation texture, float time, float frameSpeed, float frameOffset,
        float sizeScale) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        int frames = 32;
        float frame = ((int) (time / frameSpeed + frameOffset)) % frames;
        if (frame < 0) {
            frame += frames;
        }
        float v0 = frame / frames;
        float v1 = (frame + 1.0F) / frames;
        float cx = 8.0F;
        float zFront = 4.6F;
        float baseY = 2.0F;
        float topY = 9.4F;
        // Three parallel flame sheets at different depths give the fire volume inside the firebox.
        for (int i = 0; i < 3; i++) {
            float z = zFront + i * 1.9F;
            float phase = i * 1.7F;
            float flicker = 0.92F + 0.08F * (float) Math.sin(time * 0.55F + phase);
            float width = 3.35F * sizeScale * (0.9F + i * 0.06F);
            float height = (topY - baseY) * flicker * (1.0F - i * 0.08F);
            float tw = width * (0.45F + 0.55F * flicker);
            GL11.glColor4f(1.0F, 0.96F, 0.86F, 1.0F);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(0.0F, v1);
            GL11.glVertex3f(cx - width * 0.5F, baseY, z);
            GL11.glTexCoord2f(1.0F, v1);
            GL11.glVertex3f(cx + width * 0.5F, baseY, z);
            GL11.glTexCoord2f(1.0F, v0);
            GL11.glVertex3f(cx + tw * 0.5F, baseY + height, z);
            GL11.glTexCoord2f(0.0F, v0);
            GL11.glVertex3f(cx - tw * 0.5F, baseY + height, z);
            GL11.glEnd();
        }
        // One side sheet so the fire also catches the eye from an angle through the opening.
        GL11.glColor4f(1.0F, 0.96F, 0.86F, 1.0F);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, v1);
        GL11.glVertex3f(cx, 2.0F, 5.2F);
        GL11.glTexCoord2f(1.0F, v1);
        GL11.glVertex3f(cx, 2.0F, 9.2F);
        GL11.glTexCoord2f(1.0F, v0);
        GL11.glVertex3f(cx, 8.6F, 8.2F);
        GL11.glTexCoord2f(0.0F, v0);
        GL11.glVertex3f(cx, 8.6F, 6.2F);
        GL11.glEnd();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
