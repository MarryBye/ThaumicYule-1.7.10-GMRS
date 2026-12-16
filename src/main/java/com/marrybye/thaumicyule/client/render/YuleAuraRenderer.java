package com.marrybye.thaumicyule.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.game.YuleAuraRegistry;

/**
 * Additive cosmetic tree aura renderer. Auras are drawn in the Thaum-Yolka model pixel space (tree centred at 8,8,
 * 0..32 px tall) so they scale with every tree stage. Only the Aura slot selects one of the 15 variants; the tree
 * itself has no ambient sparkles.
 */
public final class YuleAuraRenderer {

    private static final ResourceLocation GLOW = new ResourceLocation(
        ThaumicYule.MODID,
        "textures/models/yule_aura_glow.png");
    private static final ResourceLocation SPARKLE = new ResourceLocation(
        ThaumicYule.MODID,
        "textures/models/yule_sparkle.png");

    private static ResourceLocation boundTexture;
    private static final float[][] CONSTELLATION_POINTS = { { 0.0F, 5.0F, 2.2F }, { 0.7F, 8.5F, 3.4F },
        { 1.4F, 11.0F, 2.6F }, { 2.2F, 14.5F, 3.8F }, { 2.9F, 17.0F, 2.8F }, { 3.6F, 20.5F, 3.5F },
        { 4.4F, 23.0F, 2.5F }, { 5.1F, 26.0F, 3.1F }, { 5.8F, 28.5F, 2.2F }, { 0.4F, 19.0F, 4.6F },
        { 3.2F, 9.5F, 4.4F } };
    private static final int[][] CONSTELLATION_LINES = { { 0, 1 }, { 1, 2 }, { 2, 3 }, { 3, 4 }, { 4, 5 }, { 5, 6 },
        { 6, 7 }, { 7, 8 }, { 1, 10 }, { 10, 4 }, { 3, 9 }, { 9, 5 } };

    private YuleAuraRenderer() {}

    public static void render(YuleAuraRegistry.Variant variant, float timeTicks, float treePhase) {
        if (variant == null) {
            return;
        }
        begin();
        switch (variant.getMeta()) {
            case 0:
                warmEmbers(timeTicks, treePhase);
                break;
            case 1:
                frostKisses(timeTicks, treePhase);
                break;
            case 2:
                candleSparks(timeTicks, treePhase);
                break;
            case 3:
                starDrift(timeTicks, treePhase);
                break;
            case 4:
                snowRing(timeTicks, treePhase);
                break;
            case 5:
                goldenOrbit(timeTicks, treePhase);
                break;
            case 6:
                spiralLights(timeTicks, treePhase);
                break;
            case 7:
                winterRoses(timeTicks, treePhase);
                break;
            case 8:
                rainbowRibbon(timeTicks, treePhase);
                break;
            case 9:
                auroraVeil(timeTicks, treePhase);
                break;
            case 10:
                constellation(timeTicks, treePhase);
                break;
            case 11:
                meteorTrail(timeTicks, treePhase);
                break;
            case 12:
                celestialHalo(timeTicks, treePhase);
                break;
            case 13:
                phoenixFlight(timeTicks, treePhase);
                break;
            case 14:
                galaxyDance(timeTicks, treePhase);
                break;
            default:
                break;
        }
        end();
    }

    private static void begin() {
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        boundTexture = null;
    }

    private static void end() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
        boundTexture = null;
    }

    private static void bind(ResourceLocation texture) {
        if (texture != boundTexture) {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(texture);
            boundTexture = texture;
        }
    }

    private static void sprite(ResourceLocation texture, float x, float y, float z, float size, float r, float g,
        float b, float alpha, float yaw) {
        float safeAlpha = Math.min(1.0F, Math.max(0.0F, alpha));
        if (safeAlpha <= 0.01F) {
            return;
        }
        bind(texture);
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        GL11.glColor4f(r, g, b, safeAlpha);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(-size, -size, 0.0F);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(size, -size, 0.0F);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(size, size, 0.0F);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(-size, size, 0.0F);

        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(0.0F, -size, -size);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(0.0F, -size, size);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(0.0F, size, size);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(0.0F, size, -size);

        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(-size, -size, -size);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(size, -size, -size);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(size, size, size);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(-size, size, size);
        GL11.glEnd();
        GL11.glPopMatrix();
    }

    private static float[] point(float arc, float y, float extraRadius) {
        float radius = RenderYuleTree.surfaceRadius(y) + extraRadius;
        float[] p = RenderYuleTree.shapePointByArc(arc, radius);
        return new float[] { 8.0F + p[0], y, 8.0F + p[1] };
    }

    private static float[] hsb(float hue, float saturation, float brightness) {
        int rgb = java.awt.Color.HSBtoRGB(((hue % 1.0F) + 1.0F) % 1.0F, saturation, brightness);
        return new float[] { ((rgb >> 16) & 255) / 255.0F, ((rgb >> 8) & 255) / 255.0F, (rgb & 255) / 255.0F };
    }

    private static float pulse(float time, float phase, float speed) {
        return 0.5F + 0.5F * (float) Math.sin(time * speed + phase);
    }

    private static void warmEmbers(float t, float ph) {
        for (int i = 0; i < 38; i++) {
            float y = 1.5F + ((i * 1.73F + t * (0.03F + (i % 5) * 0.007F)) % 29.5F);
            float arc = ph * 0.05F + i * 0.381966F + t * 0.0022F * ((i % 3) - 1);
            float[] p = point(arc, y, 2.2F + (i % 4) * 1.15F);
            float fade = (float) Math.sin(Math.PI * Math.min(1.0F, Math.max(0.0F, y / 32.0F)));
            float tw = pulse(t, ph + i * 1.31F, 0.11F);
            float alpha = fade * (0.35F + 0.55F * tw);
            float size = 0.5F + 0.35F * tw;
            if (i % 3 == 0) {
                sprite(SPARKLE, p[0], p[1], p[2], size * 0.8F, 1.0F, 0.82F, 0.42F, alpha, i * 37.0F);
            } else {
                sprite(GLOW, p[0], p[1], p[2], size, 1.0F, 0.66F + 0.18F * tw, 0.24F, alpha * 0.85F, i * 23.0F);
            }
        }
    }

    private static void frostKisses(float t, float ph) {
        for (int i = 0; i < 34; i++) {
            float y = 2.0F + ((i * 2.31F + t * (0.016F + (i % 3) * 0.006F)) % 28.5F);
            float arc = ph * 0.04F + i * 0.618F + 0.12F * (float) Math.sin(t * 0.012F + i * 1.7F);
            float[] p = point(arc, y, 2.5F + (i % 4) * 1.4F);
            float fade = (float) Math.sin(Math.PI * Math.min(1.0F, Math.max(0.0F, y / 32.0F)));
            float tw = pulse(t, ph + i * 1.77F, 0.095F);
            float alpha = fade * (0.25F + 0.65F * tw * tw);
            float size = 0.45F + 0.5F * tw;
            if (i % 2 == 0) {
                sprite(SPARKLE, p[0], p[1], p[2], size, 0.72F, 0.92F, 1.0F, alpha, i * 41.0F);
            } else {
                sprite(GLOW, p[0], p[1], p[2], size * 1.15F, 0.48F, 0.74F, 1.0F, alpha * 0.8F, i * 19.0F);
            }
        }
    }

    private static void candleSparks(float t, float ph) {
        for (int i = 0; i < 26; i++) {
            float y = 1.2F + ((i * 1.47F + t * (0.045F + (i % 4) * 0.009F)) % 22.0F);
            float arc = ph * 0.03F + i * 0.5236F + 0.08F * (float) Math.sin(t * 0.02F + i);
            float[] p = point(arc, y, 1.5F + (i % 3) * 0.95F);
            float fade = (float) Math.sin(Math.PI * Math.min(1.0F, Math.max(0.0F, y / 24.0F)));
            float tw = pulse(t, ph + i * 2.1F, 0.16F);
            float alpha = fade * (0.45F + 0.5F * tw);
            if (i % 3 == 0) {
                sprite(GLOW, p[0], p[1], p[2], 0.75F + 0.25F * tw, 1.0F, 0.55F, 0.16F, alpha * 0.75F, i * 27.0F);
            } else {
                sprite(SPARKLE, p[0], p[1], p[2], 0.38F + 0.22F * tw, 1.0F, 0.76F, 0.34F, alpha, i * 33.0F);
            }
        }
    }

    private static void starDrift(float t, float ph) {
        for (int i = 0; i < 16; i++) {
            float progress = (t * 0.0045F + i * 0.173F) % 1.0F;
            if (progress < 0.0F) {
                progress += 1.0F;
            }
            float baseArc = ph * 0.04F + i * 0.3927F + progress * 0.65F;
            float r = (i % 2 == 0) ? 1.0F : 0.76F;
            float g = (i % 2 == 0) ? 0.9F : 0.96F;
            float b = (i % 2 == 0) ? 0.62F : 1.0F;
            for (int trail = 0; trail < 6; trail++) {
                float u = progress - trail * 0.022F;
                if (u < 0.0F) {
                    break;
                }
                float y = 29.0F - u * 25.0F;
                float[] p = point(baseArc - trail * 0.012F, y, 3.0F + (i % 3) * 1.0F);
                float fade = (float) Math.sin(Math.PI * Math.min(1.0F, Math.max(0.0F, u)));
                if (trail == 0) {
                    sprite(SPARKLE, p[0], p[1], p[2], 0.9F, r, g, b, 0.45F + 0.5F * fade, i * 31.0F);
                } else {
                    float k = 1.0F - trail / 6.0F;
                    sprite(GLOW, p[0], p[1], p[2], 0.75F * k, r, g, b, fade * k * 0.45F, i * 17.0F);
                }
            }
        }
    }

    private static void snowRing(float t, float ph) {
        float[][] rings = { { 6.0F, 3.0F, 28.0F, 0.004F, 1.0F }, { 17.0F, 2.4F, 24.0F, -0.003F, 0.78F },
            { 25.0F, 2.0F, 18.0F, 0.005F, 0.62F } };
        for (int ring = 0; ring < rings.length; ring++) {
            float y = rings[ring][0];
            float extra = rings[ring][1];
            int count = (int) rings[ring][2];
            float speed = rings[ring][3];
            float scale = rings[ring][4];
            for (int i = 0; i < count; i++) {
                float arc = ph * 0.04F + i / (float) count + t * speed;
                float[] p = point(arc, y + 0.25F * (float) Math.sin(i * 2.1F + t * 0.05F), extra);
                float tw = pulse(t, ph + i * 1.9F + ring, 0.13F);
                float alpha = scale * (0.28F + 0.55F * tw * tw);
                if (i % 3 == 0) {
                    sprite(SPARKLE, p[0], p[1], p[2], 0.55F + 0.35F * tw * scale, 0.72F, 0.9F, 1.0F, alpha, i * 43.0F);
                } else {
                    sprite(
                        GLOW,
                        p[0],
                        p[1],
                        p[2],
                        0.9F * scale + 0.2F * tw,
                        0.55F,
                        0.78F,
                        1.0F,
                        alpha * 0.55F,
                        i * 29.0F);
                }
            }
        }
    }

    private static void goldenOrbit(float t, float ph) {
        float[] heights = { 7.0F, 15.0F, 23.0F };
        int[] counts = { 4, 5, 3 };
        for (int ring = 0; ring < heights.length; ring++) {
            float y = heights[ring];
            float extra = 3.0F + ring * 0.5F;
            int orbitCount = counts[ring];
            for (int i = 0; i < 18; i++) {
                float arc = ph * 0.04F + i / 18.0F + t * (ring == 1 ? -0.003F : 0.0025F) * (ring + 1);
                float[] p = point(arc, y, extra);
                sprite(GLOW, p[0], p[1], p[2], 0.65F, 1.0F, 0.76F, 0.3F, 0.16F, i * 13.0F);
            }
            for (int i = 0; i < orbitCount; i++) {
                float arc = ph * 0.04F + i / (float) orbitCount + t * (ring == 1 ? -0.006F : 0.005F) * (ring + 1);
                float[] p = point(arc, y + 0.35F * (float) Math.sin(t * 0.045F + i + ring), extra);
                float tw = pulse(t, ph + i * 2.2F + ring, 0.14F);
                sprite(SPARKLE, p[0], p[1], p[2], 0.95F + 0.25F * tw, 1.0F, 0.88F, 0.45F, 0.55F + 0.4F * tw, i * 47.0F);
            }
        }
    }

    private static void spiralLights(float t, float ph) {
        for (int strand = 0; strand < 2; strand++) {
            for (int i = 0; i < 56; i++) {
                float u = i / 55.0F;
                float y = 2.2F + u * 28.2F;
                float arc = ph * 0.05F + strand * 0.5F + u * 2.35F * (strand == 0 ? 1.0F : -1.0F) + t * 0.012F;
                float[] p = point(arc, y, 2.4F + 1.3F * (float) Math.sin(u * Math.PI));
                float[] col = hsb(u * 1.1F + strand * 0.4F + t * 0.008F, 0.72F, 1.0F);
                float tw = pulse(t, ph + i * 0.77F + strand * 2.0F, 0.12F);
                float alpha = 0.35F + 0.5F * tw;
                if (i % 4 == 0) {
                    sprite(SPARKLE, p[0], p[1], p[2], 0.62F, col[0], col[1], col[2], alpha, i * 37.0F);
                } else {
                    sprite(GLOW, p[0], p[1], p[2], 0.72F, col[0], col[1], col[2], alpha * 0.62F, i * 21.0F);
                }
            }
        }
    }

    private static void winterRoses(float t, float ph) {
        for (int i = 0; i < 8; i++) {
            float y = 5.0F + (i % 3) * 3.0F + 0.6F * (float) Math.sin(t * 0.025F + i * 1.3F);
            float arc = ph * 0.03F + i / 8.0F + t * 0.0009F * ((i % 2 == 0) ? 1.0F : -1.0F);
            float[] center = point(arc, y, 3.2F + (i % 2) * 1.1F);
            int petals = 5;
            float[] baseColor = i % 3 == 0 ? new float[] { 1.0F, 0.32F, 0.42F }
                : i % 3 == 1 ? new float[] { 1.0F, 0.65F, 0.78F } : new float[] { 1.0F, 0.9F, 0.88F };
            float spin = t * 0.018F + i;
            for (int p = 0; p < petals; p++) {
                float a = spin + p * (float) (Math.PI * 2.0D / petals);
                sprite(
                    GLOW,
                    center[0] + (float) Math.cos(a) * 0.75F,
                    center[1] + 0.25F * (float) Math.sin(a * 2.0F),
                    center[2] + (float) Math.sin(a) * 0.75F,
                    0.62F,
                    baseColor[0],
                    baseColor[1],
                    baseColor[2],
                    0.7F,
                    p * 37.0F);
            }
            sprite(GLOW, center[0], center[1] + 0.1F, center[2], 0.42F, 1.0F, 0.82F, 0.35F, 0.85F, 0.0F);
            sprite(SPARKLE, center[0], center[1] + 0.15F, center[2], 0.34F, 1.0F, 0.92F, 0.62F, 0.75F, i * 23.0F);
        }
        for (int i = 0; i < 14; i++) {
            float arc = ph * 0.04F + i * 0.45F + t * 0.0015F;
            float y = 4.0F + (i % 3) * 1.5F;
            float[] p = point(arc, y, 2.6F);
            sprite(
                SPARKLE,
                p[0],
                p[1],
                p[2],
                0.3F,
                0.75F,
                1.0F,
                0.72F,
                0.25F + 0.35F * pulse(t, ph + i, 0.1F),
                i * 31.0F);
        }
    }

    private static void rainbowRibbon(float t, float ph) {
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 0; i < 96; i++) {
                float u = i / 95.0F;
                float y = 6.0F
                    + 20.0F * (0.5F + 0.5F * (float) Math.sin(u * Math.PI * 4.0F + t * 0.03F + layer * 1.6F));
                y = Math.max(3.0F, Math.min(30.0F, y));
                float arc = ph * 0.05F + u * 1.45F + layer * 0.5F + t * 0.016F;
                float[] p = point(arc, y, 3.2F + layer * 0.9F);
                float[] col = hsb(u * 2.0F + layer * 0.3F + t * 0.012F, 0.8F, 1.0F);
                float alpha = 0.32F + 0.28F * pulse(t, u * 12.0F + layer, 0.09F);
                if (i % 7 == 0) {
                    sprite(SPARKLE, p[0], p[1], p[2], 0.55F, col[0], col[1], col[2], alpha + 0.15F, i * 29.0F);
                } else {
                    sprite(GLOW, p[0], p[1], p[2], 0.9F, col[0], col[1], col[2], alpha * 0.72F, i * 17.0F);
                }
            }
        }
    }

    private static void auroraVeil(float t, float ph) {
        for (int curtain = 0; curtain < 3; curtain++) {
            for (int i = 0; i < 44; i++) {
                float u = i / 43.0F;
                float y = 3.0F + u * 28.0F;
                float wave = (float) Math.sin(u * 8.0F + t * 0.04F + curtain * 2.1F);
                float arc = ph * 0.04F + curtain / 3.0F + 0.06F * wave + t * 0.004F * (curtain - 1);
                float[] p = point(arc, y, 3.0F + curtain * 0.8F + 1.2F * (float) Math.sin(u * 5.0F + t * 0.05F));
                float hue = 0.44F + 0.24F * (float) Math.sin(u * 4.0F + t * 0.05F + curtain) + 0.06F * wave;
                float[] col = hsb(hue, 0.76F, 1.0F);
                float curtainAlpha = (float) Math.sin(Math.PI * u)
                    * (0.35F + 0.3F * pulse(t, curtain * 2.0F + u * 9.0F, 0.06F));
                sprite(GLOW, p[0], p[1], p[2], 1.55F, col[0], col[1], col[2], 0.22F + curtainAlpha * 0.65F, i * 19.0F);
                if (i % 9 == 0) {
                    sprite(
                        SPARKLE,
                        p[0],
                        p[1],
                        p[2],
                        0.42F,
                        col[0],
                        col[1],
                        col[2],
                        0.3F + 0.4F * parentPulse(t, i, curtain),
                        i * 33.0F);
                }
            }
        }
    }

    private static float parentPulse(float t, int i, int curtain) {
        return pulse(t, i * 0.7F + curtain * 1.9F, 0.11F);
    }

    private static void constellation(float t, float ph) {
        int n = CONSTELLATION_POINTS.length;
        float[][] pos = new float[n][3];
        float rot = ph * 0.03F + t * 0.0035F;
        for (int i = 0; i < n; i++) {
            float arc = CONSTELLATION_POINTS[i][0] / 6.283185F + rot;
            float y = CONSTELLATION_POINTS[i][1];
            float[] p = point(arc, y, CONSTELLATION_POINTS[i][2]);
            pos[i] = p;
            float tw = pulse(t, ph + i * 1.7F, 0.12F);
            float size = i % 3 == 0 ? 0.95F : 0.72F;
            sprite(SPARKLE, p[0], p[1], p[2], size + 0.2F * tw, 0.95F, 0.94F, 1.0F, 0.5F + 0.45F * tw, i * 43.0F);
            if (i % 3 == 0) {
                sprite(GLOW, p[0], p[1], p[2], 1.25F, 0.58F, 0.72F, 1.0F, 0.25F + 0.25F * tw, 0.0F);
            }
        }
        for (int[] line : CONSTELLATION_LINES) {
            float[] a = pos[line[0]];
            float[] b = pos[line[1]];
            for (int s = 1; s < 8; s++) {
                float f = s / 8.0F;
                sprite(
                    GLOW,
                    a[0] + (b[0] - a[0]) * f,
                    a[1] + (b[1] - a[1]) * f,
                    a[2] + (b[2] - a[2]) * f,
                    0.28F,
                    0.62F,
                    0.75F,
                    1.0F,
                    0.22F,
                    0.0F);
            }
        }
    }

    private static void meteorTrail(float t, float ph) {
        for (int i = 0; i < 5; i++) {
            float u = (t * 0.0075F + i * 0.2F) % 1.0F;
            if (u < 0.0F) {
                u += 1.0F;
            }
            float dir = (i % 2 == 0) ? 1.0F : -1.0F;
            float baseArc = ph * 0.05F + i * 1.2566F + t * 0.01F * dir;
            float[] col = i % 3 == 0 ? new float[] { 1.0F, 0.72F, 0.36F }
                : i % 3 == 1 ? new float[] { 0.7F, 0.9F, 1.0F } : new float[] { 1.0F, 0.88F, 0.58F };
            for (int trail = 0; trail < 8; trail++) {
                float uu = u - trail * 0.018F;
                if (uu < 0.0F) {
                    break;
                }
                float y = 29.0F - uu * 24.0F;
                float[] p = point(baseArc + uu * 0.7F, y, 4.0F + (i % 2) * 1.8F);
                float fade = (float) Math.sin(Math.PI * Math.min(1.0F, Math.max(0.0F, uu)));
                float k = 1.0F - trail / 8.0F;
                if (trail == 0) {
                    sprite(SPARKLE, p[0], p[1], p[2], 0.95F, col[0], col[1], col[2], 0.55F + 0.4F * fade, i * 41.0F);
                    sprite(GLOW, p[0], p[1], p[2], 1.25F, col[0], col[1], col[2], 0.35F, 0.0F);
                } else {
                    sprite(
                        GLOW,
                        p[0],
                        p[1],
                        p[2],
                        0.75F * k,
                        col[0] * 0.8F,
                        col[1] * 0.8F,
                        col[2] * 0.8F,
                        fade * k * 0.5F,
                        0.0F);
                }
            }
        }
    }

    private static void celestialHalo(float t, float ph) {
        // Crown halo.
        for (int i = 0; i < 28; i++) {
            float arc = ph * 0.04F + i / 28.0F + t * 0.004F;
            float[] p = point(arc, 31.0F + 0.25F * (float) Math.sin(i * 1.7F + t * 0.06F), 2.4F);
            float tw = pulse(t, ph + i * 1.6F, 0.13F);
            if (i % 3 == 0) {
                sprite(SPARKLE, p[0], p[1], p[2], 0.8F + 0.25F * tw, 1.0F, 0.92F, 0.62F, 0.5F + 0.45F * tw, i * 31.0F);
            } else {
                sprite(GLOW, p[0], p[1], p[2], 0.85F, 1.0F, 0.82F, 0.42F, 0.22F + 0.25F * tw, 0.0F);
            }
        }
        // Lower counter-rotating ring.
        for (int i = 0; i < 32; i++) {
            float arc = ph * 0.04F + i / 32.0F - t * 0.0032F;
            float[] p = point(arc, 5.5F + 0.3F * (float) Math.sin(i * 1.5F - t * 0.05F), 3.6F);
            float tw = pulse(t, ph + i * 1.4F + 4.0F, 0.115F);
            if (i % 4 == 0) {
                sprite(SPARKLE, p[0], p[1], p[2], 0.7F + 0.25F * tw, 0.72F, 0.92F, 1.0F, 0.45F + 0.45F * tw, i * 37.0F);
            } else {
                sprite(GLOW, p[0], p[1], p[2], 0.8F, 0.55F, 0.78F, 1.0F, 0.2F + 0.25F * tw, 0.0F);
            }
        }
        // Six bright orbiting stars around the middle.
        for (int i = 0; i < 6; i++) {
            float arc = ph * 0.05F + i / 6.0F + t * 0.006F;
            float y = 16.0F + 4.5F * (float) Math.sin(i * 1.05F + t * 0.04F);
            float[] p = point(arc, y, 4.8F);
            float tw = pulse(t, ph + i * 2.3F, 0.16F);
            sprite(SPARKLE, p[0], p[1], p[2], 1.15F + 0.25F * tw, 1.0F, 0.92F, 0.68F, 0.65F + 0.35F * tw, i * 49.0F);
            sprite(GLOW, p[0], p[1], p[2], 1.5F, 0.8F, 0.86F, 1.0F, 0.22F + 0.2F * tw, 0.0F);
        }
    }

    private static void phoenixFlight(float t, float ph) {
        for (int bird = 0; bird < 3; bird++) {
            float base = ph * 0.05F + bird * 2.094F + t * 0.018F;
            for (int trail = 0; trail < 14; trail++) {
                float a = base - trail * 0.11F;
                float radius = RenderYuleTree.surfaceRadius(15.0F) + 4.8F;
                float x = 8.0F + (float) Math.sin(a) * radius * 1.12F;
                float z = 8.0F + (float) Math.sin(a * 2.0F + ph) * radius * 0.72F;
                float y = 15.0F + (float) Math.sin(a * 2.0F) * 8.2F + bird * 1.5F;
                y = Math.max(3.0F, Math.min(31.0F, y));
                float k = 1.0F - trail / 14.0F;
                if (trail == 0) {
                    sprite(SPARKLE, x, y, z, 1.15F, 1.0F, 0.92F, 0.55F, 0.95F, bird * 43.0F);
                    sprite(GLOW, x, y, z, 1.65F, 1.0F, 0.55F, 0.18F, 0.55F, 0.0F);
                } else {
                    sprite(GLOW, x, y, z, 0.85F * k, 1.0F, 0.28F + 0.5F * k, 0.1F + 0.22F * k, k * k * 0.5F, 0.0F);
                    if (trail % 4 == 0) {
                        sprite(SPARKLE, x, y, z, 0.38F * k, 1.0F, 0.78F, 0.38F, k * 0.55F, trail * 37.0F);
                    }
                }
            }
        }
    }

    private static void galaxyDance(float t, float ph) {
        int stars = 140;
        for (int i = 0; i < stars; i++) {
            float u = i / (float) stars;
            int arm = i % 2;
            float y = 8.0F + 2.4F * (float) Math.sin(u * 12.566F + arm * 1.4F + t * 0.02F) + (arm == 0 ? 0.7F : -0.7F);
            float radiusExtra = 1.4F + u * 7.2F;
            float arc = ph * 0.05F + arm * 0.5F + u * 2.3F + t * 0.006F * (1.0F - u * 0.35F);
            float[] p = point(arc, y, radiusExtra);
            float[] col = u < 0.33F ? hsb(0.75F + u * 0.4F + t * 0.008F, 0.72F, 1.0F)
                : u < 0.66F ? hsb(0.55F + u * 0.2F, 0.68F, 1.0F) : new float[] { 1.0F, 0.82F, 0.58F };
            float tw = pulse(t, ph + i * 1.17F, 0.1F);
            float size = 0.34F + 0.55F * (1.0F - u);
            if (i % 5 == 0) {
                sprite(SPARKLE, p[0], p[1], p[2], size * 0.9F, col[0], col[1], col[2], 0.4F + 0.5F * tw, i * 37.0F);
            } else {
                sprite(GLOW, p[0], p[1], p[2], size, col[0], col[1], col[2], 0.22F + 0.35F * tw, i * 19.0F);
            }
        }
        for (int i = 0; i < 14; i++) {
            float arc = ph * 0.05F + i / 14.0F + t * 0.008F;
            float[] p = point(arc, 8.0F, 1.2F);
            float tw = pulse(t, ph + i * 2.0F, 0.14F);
            sprite(GLOW, p[0], p[1], p[2], 0.9F, 1.0F, 0.88F, 0.62F, 0.32F + 0.3F * tw, 0.0F);
        }
    }
}
