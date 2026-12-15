package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Draws the translucent 3D bounds of a planning-table region while the "Show region" toggle is active. */
public class YuleRegionRenderer {

    private static boolean active;
    private static int tileX;
    private static int tileY;
    private static int tileZ;
    private static int dimension;

    public static void toggle(int x, int y, int z) {
        Minecraft mc = Minecraft.getMinecraft();
        int dim = mc != null && mc.theWorld != null ? mc.theWorld.provider.dimensionId : 0;
        if (active && tileX == x && tileY == y && tileZ == z && dimension == dim) {
            active = false;
            return;
        }
        active = true;
        tileX = x;
        tileY = y;
        tileZ = z;
        dimension = dim;
    }

    public static boolean isActiveAt(int x, int y, int z) {
        Minecraft mc = Minecraft.getMinecraft();
        int dim = mc != null && mc.theWorld != null ? mc.theWorld.provider.dimensionId : 0;
        return active && tileX == x && tileY == y && tileZ == z && dimension == dim;
    }

    public static void clear() {
        active = false;
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!active) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        if (mc.theWorld.provider.dimensionId != dimension) {
            return;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        if (!(tile instanceof TileEntityYulePlanner)) {
            active = false;
            return;
        }
        TileEntityYulePlanner planner = (TileEntityYulePlanner) tile;
        int half = planner.getRegionHalfExtent();
        if (half <= 0) {
            half = YuleFestival.getHalfExtent(1);
        }
        double minX = tileX + 0.5D - (half + 0.5D);
        double maxX = tileX + 0.5D + (half + 0.5D);
        double minZ = tileZ + 0.5D - (half + 0.5D);
        double maxZ = tileZ + 0.5D + (half + 0.5D);
        double minY = planner.getRegionMinY();
        double maxY = planner.getRegionMaxY() + 1;
        float partial = event.partialTicks;
        double camX = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * partial;
        double camY = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * partial;
        double camZ = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * partial;

        GL11.glPushMatrix();
        GL11.glTranslated(-camX, -camY, -camZ);
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_LINE_BIT
                | GL11.GL_CURRENT_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        // Translucent faces of the mood region box.
        GL11.glColor4f(0.84F, 0.71F, 0.35F, 0.10F);
        GL11.glBegin(GL11.GL_QUADS);
        // bottom and top
        quad(minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
        quad(minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
        // north (-Z) and south (+Z)
        quad(minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ);
        quad(minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ);
        // west (-X) and east (+X)
        quad(minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ);
        quad(maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ);
        GL11.glEnd();

        // Gold wireframe edges.
        GL11.glColor4f(1.0F, 0.88F, 0.48F, 0.9F);
        GL11.glLineWidth(2.0F);
        GL11.glBegin(GL11.GL_LINES);
        line(minX, minY, minZ, maxX, minY, minZ);
        line(maxX, minY, minZ, maxX, minY, maxZ);
        line(maxX, minY, maxZ, minX, minY, maxZ);
        line(minX, minY, maxZ, minX, minY, minZ);
        line(minX, maxY, minZ, maxX, maxY, minZ);
        line(maxX, maxY, minZ, maxX, maxY, maxZ);
        line(maxX, maxY, maxZ, minX, maxY, maxZ);
        line(minX, maxY, maxZ, minX, maxY, minZ);
        line(minX, minY, minZ, minX, maxY, minZ);
        line(maxX, minY, minZ, maxX, maxY, minZ);
        line(maxX, minY, maxZ, maxX, maxY, maxZ);
        line(minX, minY, maxZ, minX, maxY, maxZ);
        GL11.glEnd();

        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    private static void quad(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3,
        double z3, double x4, double y4, double z4) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
        GL11.glVertex3d(x3, y3, z3);
        GL11.glVertex3d(x4, y4, z4);
    }

    private static void line(double x1, double y1, double z1, double x2, double y2, double z2) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
    }
}
