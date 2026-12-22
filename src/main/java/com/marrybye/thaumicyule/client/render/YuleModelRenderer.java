package com.marrybye.thaumicyule.client.render;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.marrybye.thaumicyule.ThaumicYule;

/**
 * Draws the compact baked-quad models produced by tools/models/convert_models.mjs.
 * Geometry is stored in model pixels (16 pixels = one block) and drawn with a baked per-quad brightness.
 */
public final class YuleModelRenderer {

    private static final Map<String, BakedModel> CACHE = new HashMap<String, BakedModel>();

    private YuleModelRenderer() {}

    public static final class Quad {

        final int texture;
        final float[] vertices = new float[12];
        final float[] uvs = new float[8];
        final float shade;

        Quad(int texture, float[] vertices, float[] uvs, float shade) {
            this.texture = texture;
            System.arraycopy(vertices, 0, this.vertices, 0, 12);
            System.arraycopy(uvs, 0, this.uvs, 0, 8);
            this.shade = shade;
        }
    }

    /** Consecutive quads sharing one texture, with their lazily compiled display lists (shaded, emissive). */
    private static final class Run {

        final int texture;
        final int from;
        final int to;
        final int[] lists = new int[2];

        Run(int texture, int from, int to) {
            this.texture = texture;
            this.from = from;
            this.to = to;
        }
    }

    private static List<Run> buildRuns(List<Quad> quads) {
        List<Run> runs = new ArrayList<Run>();
        int from = 0;
        for (int i = 1; i <= quads.size(); i++) {
            if (i == quads.size() || quads.get(i).texture != quads.get(from).texture) {
                runs.add(new Run(quads.get(from).texture, from, i));
                from = i;
            }
        }
        return runs;
    }

    public static final class BakedModel {

        final String name;
        final ResourceLocation[] textures;
        final List<Quad> quads;
        final List<Run> runs;
        public final float minX, minY, minZ, maxX, maxY, maxZ;

        BakedModel(String name, ResourceLocation[] textures, List<Quad> quads, float[] bounds) {
            this.name = name;
            this.textures = textures;
            this.quads = quads;
            this.runs = buildRuns(quads);
            this.minX = bounds[0];
            this.minY = bounds[1];
            this.minZ = bounds[2];
            this.maxX = bounds[3];
            this.maxY = bounds[4];
            this.maxZ = bounds[5];
        }
    }

    public static BakedModel getModel(String name) {
        BakedModel cached = CACHE.get(name);
        if (cached != null) {
            return cached;
        }
        ResourceLocation resource = new ResourceLocation(ThaumicYule.MODID, "models/" + name + ".json");
        try {
            InputStream stream = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(resource)
                .getInputStream();
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            try {
                JsonObject root = new JsonParser().parse(reader)
                    .getAsJsonObject();
                JsonArray texArray = root.getAsJsonArray("textures");
                ResourceLocation[] textures = new ResourceLocation[texArray.size()];
                for (int i = 0; i < texArray.size(); i++) {
                    textures[i] = new ResourceLocation(
                        ThaumicYule.MODID,
                        "textures/models/" + texArray.get(i)
                            .getAsString());
                }
                float[] bounds = new float[6];
                JsonArray boundsArray = root.getAsJsonArray("bounds");
                for (int i = 0; i < 6; i++) {
                    bounds[i] = boundsArray.get(i)
                        .getAsFloat();
                }
                List<Quad> quads = new ArrayList<Quad>();
                JsonArray quadArray = root.getAsJsonArray("quads");
                for (int i = 0; i < quadArray.size(); i++) {
                    JsonObject q = quadArray.get(i)
                        .getAsJsonObject();
                    int texture = q.get("t")
                        .getAsInt();
                    JsonArray vArray = q.getAsJsonArray("v");
                    JsonArray uvArray = q.getAsJsonArray("uv");
                    float[] vertices = new float[12];
                    float[] uvs = new float[8];
                    for (int c = 0; c < 4; c++) {
                        JsonArray v = vArray.get(c)
                            .getAsJsonArray();
                        vertices[c * 3] = v.get(0)
                            .getAsFloat();
                        vertices[c * 3 + 1] = v.get(1)
                            .getAsFloat();
                        vertices[c * 3 + 2] = v.get(2)
                            .getAsFloat();
                        JsonArray uv = uvArray.get(c)
                            .getAsJsonArray();
                        uvs[c * 2] = uv.get(0)
                            .getAsFloat();
                        uvs[c * 2 + 1] = uv.get(1)
                            .getAsFloat();
                    }
                    float shade = q.has("s") ? q.get("s")
                        .getAsFloat() : computeShade(vertices);
                    quads.add(new Quad(texture, vertices, uvs, shade));
                }
                BakedModel model = new BakedModel(name, textures, quads, bounds);
                CACHE.put(name, model);
                return model;
            } finally {
                reader.close();
            }
        } catch (Exception e) {
            ThaumicYule.LOG.error("Failed to load Yule model {}", name, e);
            BakedModel empty = new BakedModel(
                name,
                new ResourceLocation[0],
                new ArrayList<Quad>(),
                new float[] { 0, 0, 0, 16, 16, 16 });
            CACHE.put(name, empty);
            return empty;
        }
    }

    private static float computeShade(float[] v) {
        float ax = v[3] - v[0], ay = v[4] - v[1], az = v[5] - v[2];
        float bx = v[9] - v[0], by = v[10] - v[1], bz = v[11] - v[2];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-5F) {
            return 1.0F;
        }
        nx /= len;
        ny /= len;
        nz /= len;
        float light = Math.abs(nx) * 0.25F + Math.abs(ny) * 0.55F + Math.abs(nz) * 0.3F;
        return Math.min(1.0F, 0.7F + 0.3F * light);
    }

    /** Pushes GL state for a model pass: no lighting/culling, alpha test on, white color. */
    public static void beginModelPass() {
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.05F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void endModelPass() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    /** Sets up block-local model space: model pixels, centred at the block's horizontal centre and standing on y. */
    public static void applyBlockSpace(double x, double y, double z) {
        GL11.glTranslatef((float) (x + 0.5D), (float) y, (float) (z + 0.5D));
        GL11.glScalef(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        GL11.glTranslatef(-8.0F, 0.0F, -8.0F);
    }

    /** Draws a model with the current model-view matrix. Caller owns the model pass. */
    public static void drawModel(String name, float tintR, float tintG, float tintB) {
        drawModel(name, tintR, tintG, tintB, false);
    }

    /** Draws a model, optionally ignoring the baked directional shade for light-emitting garlands. */
    public static void drawModel(String name, float tintR, float tintG, float tintB, boolean emissive) {
        drawModel(name, tintR, tintG, tintB, emissive, null);
    }

    /**
     * Draws a model with an optional override for texture slot 0 (used by tree foliage paints while the trunk keeps its
     * normal log texture).
     */
    public static void drawModel(String name, float tintR, float tintG, float tintB, boolean emissive,
        ResourceLocation textureZeroOverride) {
        drawModel(name, tintR, tintG, tintB, emissive, textureZeroOverride, null);
    }

    /**
     * Draws a model with optional overrides for texture slots 0 and 1 (tree foliage and trunk paints). Stand and
     * customisation features are separate models, never baked into the tree model.
     *
     * Geometry comes from display lists compiled on first use. Emissive lists carry no colour, so any tint works;
     * shaded lists have the baked shade in them and are only used untinted. Shaded models with a changing tint are
     * drawn directly.
     */
    public static void drawModel(String name, float tintR, float tintG, float tintB, boolean emissive,
        ResourceLocation textureZeroOverride, ResourceLocation textureOneOverride) {
        BakedModel model = getModel(name);
        if (model.quads.isEmpty()) {
            return;
        }
        boolean useLists = emissive || tintR == 1.0F && tintG == 1.0F && tintB == 1.0F;
        for (Run run : model.runs) {
            bindRunTexture(model, run.texture, textureZeroOverride, textureOneOverride);
            if (!useLists) {
                drawRun(model, run, tintR, tintG, tintB, false);
                continue;
            }
            int slot = emissive ? 1 : 0;
            if (run.lists[slot] == 0) {
                run.lists[slot] = GLAllocation.generateDisplayLists(1);
                GL11.glNewList(run.lists[slot], GL11.GL_COMPILE);
                drawRun(model, run, 1.0F, 1.0F, 1.0F, emissive);
                GL11.glEndList();
            }
            GL11.glColor4f(Math.min(1.0F, tintR), Math.min(1.0F, tintG), Math.min(1.0F, tintB), 1.0F);
            GL11.glCallList(run.lists[slot]);
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void bindRunTexture(BakedModel model, int index, ResourceLocation textureZeroOverride,
        ResourceLocation textureOneOverride) {
        if (index < 0 || index >= model.textures.length) {
            return;
        }
        ResourceLocation texture = model.textures[index];
        if (index == 0 && textureZeroOverride != null) {
            texture = textureZeroOverride;
        } else if (index == 1 && textureOneOverride != null) {
            texture = textureOneOverride;
        }
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
    }

    /** Emits the quads of one texture run; emissive quads leave the colour to the caller. */
    private static void drawRun(BakedModel model, Run run, float tintR, float tintG, float tintB, boolean emissive) {
        float height = Math.max(0.001F, model.maxY - model.minY);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (int q = run.from; q < run.to; q++) {
            Quad quad = model.quads.get(q);
            for (int i = 0; i < 4; i++) {
                float vy = quad.vertices[i * 3 + 1];
                if (!emissive) {
                    float gradient = 0.88F + 0.12F * Math.max(0.0F, Math.min(1.0F, (vy - model.minY) / height));
                    float shade = quad.shade * gradient;
                    tessellator.setColorOpaque_F(
                        Math.min(1.0F, shade * tintR),
                        Math.min(1.0F, shade * tintG),
                        Math.min(1.0F, shade * tintB));
                }
                tessellator.addVertexWithUV(
                    quad.vertices[i * 3],
                    vy,
                    quad.vertices[i * 3 + 2],
                    quad.uvs[i * 2],
                    quad.uvs[i * 2 + 1]);
            }
        }
        tessellator.draw();
    }
}
