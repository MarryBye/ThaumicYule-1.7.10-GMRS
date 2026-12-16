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
            YuleModelRenderer.beginModelPass();
            YuleModelRenderer.applyBlockSpace(x, y, z);
            YuleModelRenderer.drawModel("yule_present", 1.0F, 0.97F, 0.86F);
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
        boolean fireplace = block == ModBlocks.yuleDecorCozy && BlockYuleDecorCozy.isFireplaceMeta(meta);
        int fireplaceWidth = 1;
        int fireplaceHeight = 1;
        if (fireplace) {
            int[] layout = BlockYuleDecorCozy
                .getFireplaceLayout(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
            if (layout != null) {
                fireplaceWidth = layout[3];
                fireplaceHeight = layout[4];
                rotation = layout[5];
                if (tile.xCoord != layout[0] || tile.yCoord != layout[1] || tile.zCoord != layout[2]) {
                    return; // Only the origin cell draws the merged 1..3 x 1..2 fireplace.
                }
                modelName = BlockYuleDecorCozy.getFireplaceModelName(meta, fireplaceWidth, fireplaceHeight);
            }
        }
        // Models with separately animated parts (snowman arm, nutcracker arms, music-box drum and crank).
        String partModelName = null;
        int partKind = 0;
        if (block == ModBlocks.yuleDecor && meta == 7) {
            modelName = "yule_snowman_big_body";
            partModelName = "yule_snowman_big_arm";
            partKind = 1;
        } else if (block == ModBlocks.yuleDecorFestive && meta == 8) {
            modelName = "yule_nutcracker_body";
            partKind = 2;
        } else if (block == ModBlocks.yuleDecorFestive && meta == 15) {
            modelName = "yule_music_box_body";
            partKind = 3;
        }
        boolean candle = (block == ModBlocks.yuleDecor && (meta == 2 || meta == 5))
            || (block == ModBlocks.yuleDecorCozy && meta == 12);
        float time = (tile.getWorldObj()
            .getTotalWorldTime() + partialTicks);
        TileEntityYuleDecor decorTile = tile instanceof TileEntityYuleDecor ? (TileEntityYuleDecor) tile : null;
        float animProgress = decorTile == null ? -1.0F : decorTile.getAnimProgress(partialTicks);
        int animType = decorTile == null ? 0 : decorTile.getAnimType();
        float phase = tile.xCoord * 0.73F + tile.zCoord * 1.17F + tile.yCoord * 0.41F;
        boolean snowGlobe = block == ModBlocks.yuleDecorCozy && meta == 11;
        YuleModelRenderer.beginModelPass();
        YuleModelRenderer.applyBlockSpace(x, y, z);
        if (block == ModBlocks.yuleFurniture && BlockYuleFurniture.isTableMeta(meta)) {
            // Tables are world-axis squares; their outer-corner legs must follow world neighbours.
            applyDecorAnimation(tile, decorTile, block, meta, 0, time, partialTicks, animType, animProgress, phase);
            drawConnectableTable(tile, meta);
            YuleModelRenderer.endModelPass();
            return;
        }
        applyOrientation(decor, meta, mountFace, rotation);
        if (!snowGlobe) {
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
                YuleModelRenderer.drawModel(partModelName, 1.0F, 1.0F, 1.0F);
            }
        }
        if (partKind == 2) {
            boolean active = animProgress >= 0.0F && animType == YuleAnim.CHOMP;
            float p = active ? animProgress : 0.0F;
            float env = active ? (float) Math.sin(Math.PI * p) : 0.0F;
            float wave = env * (22.0F + (float) Math.sin(p * Math.PI * 6.0F) * 26.0F);
            String[] armNames = { "yule_nutcracker_arm_left", "yule_nutcracker_arm" };
            for (int side = 0; side < 2; side++) {
                YuleModelRenderer.BakedModel arm = YuleModelRenderer.getModel(armNames[side]);
                if (arm.quads.isEmpty()) {
                    continue;
                }
                GL11.glPushMatrix();
                if (active) {
                    float pivotX = side == 0 ? arm.maxX : arm.minX;
                    float pivotY = arm.maxY - (arm.maxY - arm.minY) * 0.12F;
                    float pivotZ = (arm.minZ + arm.maxZ) * 0.5F;
                    rotateAround(pivotX, pivotY, pivotZ, 0.0F, 0.0F, side == 0 ? -wave : wave);
                }
                YuleModelRenderer.drawModel(armNames[side], 1.0F, 1.0F, 1.0F);
                GL11.glPopMatrix();
            }
        }
        if (partKind == 3) {
            boolean musicActive = (animProgress >= 0.0F && animType == YuleAnim.MUSIC_BOX)
                || decorTile != null && decorTile.isMusicPlaying();
            drawMusicBoxMechanism(time, musicActive);
        }
        if (snowGlobe && animProgress >= 0.0F && animType == YuleAnim.SHAKE) {
            drawSnowGlobeFlakes(time, animProgress);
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
        if (fireplace) {
            drawFire(tile, partialTicks, fireplaceWidth, fireplaceHeight);
        } else if (candle) {
            drawCandleFlames(decor, block, meta, time);
        } else if (block == ModBlocks.yuleDecorFestive && meta >= 4 && meta <= 7) {
            drawBellConnections(tile, decor, meta, mountFace, rotation);
        }
        YuleModelRenderer.endModelPass();
    }

    /** Spinning pin drum inside the music box and the hand crank on its right side, active only while playing. */
    private static void drawMusicBoxMechanism(float time, boolean active) {
        float drumAngle = active ? time * 2.4F % 360.0F : 0.0F;
        float crankAngle = active ? time * 4.2F % 360.0F : 0.0F;
        GL11.glPushMatrix();
        if (drumAngle != 0.0F) {
            rotateAround(8.0F, 5.0F, 10.0F, drumAngle, 0.0F, 0.0F);
        }
        YuleModelRenderer.drawModel("yule_music_box_drum", 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        if (crankAngle != 0.0F) {
            rotateAround(15.4F, 5.0F, 10.0F, crankAngle, 0.0F, 0.0F);
        }
        YuleModelRenderer.drawModel("yule_music_box_crank", 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    /** Snowflakes swirl inside the glass globe while its right-click reaction is active. */
    private static void drawSnowGlobeFlakes(float time, float progress) {
        float envelope = (float) Math.sin(Math.PI * Math.max(0.0F, Math.min(1.0F, progress)));
        if (envelope <= 0.01F) {
            return;
        }
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        int count = 18;
        for (int i = 0; i < count; i++) {
            float seed = i * 1.37F + 0.7F;
            float speed = 0.9F + (i % 4) * 0.18F;
            float angle = time * 0.11F * speed + seed * 2.4F;
            float radius = 1.1F + (i % 5) * 0.42F;
            float x = 8.0F + (float) Math.cos(angle) * radius;
            float z = 8.0F + (float) Math.sin(angle) * radius * 0.82F;
            float y = 6.7F + (float) Math.sin(time * 0.07F * speed + seed) * (1.55F + (i % 3) * 0.35F);
            float r = 0.55F + (i % 3) * 0.12F;
            float alpha = envelope * (0.65F + (i % 3) * 0.1F);
            GL11.glColor4f(0.95F, 0.98F, 1.0F, alpha);
            // Three small crossed quads make each flake readable from any viewing angle.
            GL11.glBegin(GL11.GL_QUADS);
            quadXY(x, y, z, r);
            quadXZ(x, y, z, r);
            quadYZ(x, y, z, r);
            GL11.glEnd();
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
    }

    private static void quadXY(float x, float y, float z, float r) {
        GL11.glVertex3f(x - r, y - r, z);
        GL11.glVertex3f(x + r, y - r, z);
        GL11.glVertex3f(x + r, y + r, z);
        GL11.glVertex3f(x - r, y + r, z);
    }

    private static void quadXZ(float x, float y, float z, float r) {
        GL11.glVertex3f(x - r, y, z - r);
        GL11.glVertex3f(x + r, y, z - r);
        GL11.glVertex3f(x + r, y, z + r);
        GL11.glVertex3f(x - r, y, z + r);
    }

    private static void quadYZ(float x, float y, float z, float r) {
        GL11.glVertex3f(x, y - r, z - r);
        GL11.glVertex3f(x, y - r, z + r);
        GL11.glVertex3f(x, y + r, z + r);
        GL11.glVertex3f(x, y + r, z - r);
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
                rotZ += (float) Math.sin(p * Math.PI * 5.0F) * 12.0F * (1.0F - p * 0.65F);
                rotX += (float) Math.sin(p * Math.PI * 3.0F) * 3.5F * (1.0F - p * 0.5F);
                break;
            case YuleAnim.BELL:
                rotZ += (float) Math.sin(p * Math.PI * 6.0F) * 17.0F * (1.0F - p * 0.55F);
                break;
            case YuleAnim.CHOMP:
                float bite = (float) Math.sin(p * Math.PI * 5.0F);
                rotX += bite * 6.0F;
                offY += Math.abs(bite) * 1.0F;
                scaleY *= 1.0F - 0.04F * Math.max(0.0F, bite);
                break;
            case YuleAnim.DANCE:
                offY += Math.abs((float) Math.sin(p * Math.PI * 5.0F)) * 3.2F * (1.0F - p * 0.4F);
                rotY += (float) Math.sin(p * Math.PI * 3.0F) * 16.0F * (1.0F - p * 0.4F);
                rotZ += (float) Math.sin(p * Math.PI * 5.0F) * 6.5F * (1.0F - p * 0.4F);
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
            String wood = BlockYuleFurniture.getWoodName(meta);
            YuleModelRenderer.drawModel(
                "yule_chair_rail",
                1.0F,
                1.0F,
                1.0F,
                false,
                new ResourceLocation(ThaumicYule.MODID, "textures/models/yule_furn_" + wood + "_trim.png"));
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
    public static void applyOrientation(BlockYuleDecor decor, int meta, int mountFace, int rotation) {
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

    /** Draws animated vanilla-fire frames filling the 1..3 wide and 1..2 high fireplace opening. */
    private void drawFire(TileEntity tile, float partialTicks, int width, int height) {
        long ticks = tile.getWorldObj() == null ? 0L
            : tile.getWorldObj()
                .getTotalWorldTime();
        float time = ticks + partialTicks;
        float openingLeft = 4.5F;
        float openingRight = width * 16.0F - 4.5F;
        float openingTop = height * 16.0F - 6.5F;
        float baseY = 2.0F;
        float topY = openingTop - 0.6F;
        int columns = Math.max(1, width);
        float slotWidth = (openingRight - openingLeft) / columns;
        // The vanilla fire sheets have an opaque dark background, so draw them additively: dark pixels add nothing
        // and the flame frames glow inside the firebox without needing a cutout alpha channel.
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        for (int col = 0; col < columns; col++) {
            float cx = openingLeft + slotWidth * (col + 0.5F);
            float flameWidth = slotWidth * 0.64F;
            drawFireLayer(FIRE_TEX_0, time, 2.0F, col * 2.3F, cx, baseY, topY, 4.6F, flameWidth, width, height);
            drawFireLayer(
                FIRE_TEX_1,
                time,
                2.5F,
                8.0F + col * 1.7F,
                cx + slotWidth * 0.08F,
                baseY + 0.35F,
                topY - 0.7F,
                5.6F,
                flameWidth * 0.66F,
                width,
                height);
        }
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void drawFireLayer(ResourceLocation texture, float time, float frameSpeed, float frameOffset, float cx,
        float baseY, float topY, float zFront, float flameWidth, int fireplaceWidth, int fireplaceHeight) {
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
        float heightScale = 1.0F + (fireplaceHeight - 1) * 0.10F;
        // Three parallel flame sheets at different depths give each fire cluster volume inside the firebox.
        for (int i = 0; i < 3; i++) {
            float z = zFront + i * 1.55F;
            float phase = i * 1.7F + cx * 0.37F;
            float flicker = 0.92F + 0.08F * (float) Math.sin(time * 0.55F + phase);
            float width = flameWidth * (0.9F + i * 0.06F);
            float height = (topY - baseY) * flicker * heightScale * (1.0F - i * 0.08F);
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
        // Side sheet so the fire also catches the eye from an angle through the opening.
        GL11.glColor4f(1.0F, 0.96F, 0.86F, 1.0F);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, v1);
        GL11.glVertex3f(cx, baseY, 5.2F);
        GL11.glTexCoord2f(1.0F, v1);
        GL11.glVertex3f(cx, baseY, 9.2F);
        GL11.glTexCoord2f(1.0F, v0);
        GL11.glVertex3f(cx, topY - 0.8F, 8.2F);
        GL11.glTexCoord2f(0.0F, v0);
        GL11.glVertex3f(cx, topY - 0.8F, 6.2F);
        GL11.glEnd();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
