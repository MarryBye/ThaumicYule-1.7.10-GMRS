#!/usr/bin/env node
/*
 * Generates the eight 3D festive table dishes and their scripted food/ceramic textures.
 * Run from the mod repository root: node tools/models/generate_food_assets.mjs
 * Run before generate_icons.mjs, which renders the 16x16 item icons from these models.
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');

const SIDES = 8;
const ROT = Math.PI / SIDES;

function round(v) {
  return Math.round(v * 10000) / 10000;
}

const LIGHT_DIR = (() => {
  const l = Math.hypot(0.35, 0.85, 0.35);
  return [0.35 / l, 0.85 / l, 0.35 / l];
})();
function shadeForQuad(vertices, preferNormal) {
  const a = [vertices[1][0] - vertices[0][0], vertices[1][1] - vertices[0][1], vertices[1][2] - vertices[0][2]];
  const b = [vertices[3][0] - vertices[0][0], vertices[3][1] - vertices[0][1], vertices[3][2] - vertices[0][2]];
  let n = [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
  const len = Math.hypot(n[0], n[1], n[2]);
  if (len < 1e-6) return 1;
  n = n.map(v => v / len);
  if (preferNormal && n[0] * preferNormal[0] + n[1] * preferNormal[1] + n[2] * preferNormal[2] < 0) {
    n = n.map(v => -v);
  }
  const diffuse = Math.max(0, n[0] * LIGHT_DIR[0] + n[1] * LIGHT_DIR[1] + n[2] * LIGHT_DIR[2]);
  return Math.max(0, Math.min(1, 0.62 + 0.38 * diffuse + Math.max(0, n[1]) * 0.04));
}

function makeBuilder() {
  const quads = [];
  const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
  function addQuad(texture, vertices, uvs, preferNormal, shadeOverride) {
    for (const p of vertices) {
      for (let i = 0; i < 3; i++) {
        bounds[i] = Math.min(bounds[i], p[i]);
        bounds[3 + i] = Math.max(bounds[3 + i], p[i]);
      }
    }
    quads.push({
      t: texture,
      v: vertices.map(p => p.map(round)),
      uv: uvs.map(uv => [round(uv[0]), round(uv[1])]),
      s: round(shadeOverride != null ? shadeOverride : shadeForQuad(vertices, preferNormal))
    });
  }
  return { quads, bounds, addQuad };
}

function saveModel(name, textures, builder) {
  const model = { name, bounds: builder.bounds.map(round), textures, quads: builder.quads };
  fs.writeFileSync(path.join(modelDir, name + '.json'), JSON.stringify(model) + '\n');
}

// ---- tiny PNG writer ----
function encodePng(rgba, w, h) {
  const crcTable = [];
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    crcTable[n] = c >>> 0;
  }
  const crc32 = buf => {
    let c = 0xffffffff;
    for (let i = 0; i < buf.length; i++) c = crcTable[(c ^ buf[i]) & 255] ^ (c >>> 8);
    return (c ^ 0xffffffff) >>> 0;
  };
  const chunk = (type, data) => {
    const len = Buffer.alloc(4);
    len.writeUInt32BE(data.length);
    const td = Buffer.concat([Buffer.from(type, 'ascii'), data]);
    const crc = Buffer.alloc(4);
    crc.writeUInt32BE(crc32(td));
    return Buffer.concat([len, td, crc]);
  };
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(w, 0);
  ihdr.writeUInt32BE(h, 4);
  ihdr[8] = 8; ihdr[9] = 6;
  const raw = Buffer.alloc(h * (1 + w * 4));
  for (let y = 0; y < h; y++) {
    raw[y * (1 + w * 4)] = 0;
    Buffer.from(rgba.buffer, rgba.byteOffset + y * w * 4, w * 4).copy(raw, y * (1 + w * 4) + 1);
  }
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    chunk('IHDR', ihdr),
    chunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0))
  ]);
}

const clamp = v => Math.max(0, Math.min(255, Math.round(v)));
function hash2(x, y, seed) {
  const v = Math.sin(x * 127.1 + y * 311.7 + seed * 74.7) * 43758.5453;
  return v - Math.floor(v);
}
function makeTexture(file, fn) {
  const size = 16;
  const rgba = new Uint8Array(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const c = fn(x, y);
      const o = (y * size + x) * 4;
      rgba[o] = clamp(c[0]); rgba[o + 1] = clamp(c[1]); rgba[o + 2] = clamp(c[2]);
      rgba[o + 3] = c[3] == null ? 255 : clamp(c[3]);
    }
  }
  fs.writeFileSync(path.join(texDir, file), encodePng(rgba, size, size));
}

function mottled(base, dark, light, seed, grain = 0.22) {
  return (x, y) => {
    const n = hash2(x, y, seed);
    const n2 = hash2(Math.floor(x / 2), Math.floor(y / 2), seed + 9);
    const t = (n - 0.5) * grain + (n2 - 0.5) * grain * 0.8;
    const c = t < 0 ? [base[0] + (dark[0] - base[0]) * -t * 2, base[1] + (dark[1] - base[1]) * -t * 2, base[2] + (dark[2] - base[2]) * -t * 2]
      : [base[0] + (light[0] - base[0]) * t * 2, base[1] + (light[1] - base[1]) * t * 2, base[2] + (light[2] - base[2]) * t * 2];
    return c;
  };
}

// ---- generated food / tableware textures ----
makeTexture('yule_food_plate.png', (x, y) => {
  const edge = Math.min(x, y, 15 - x, 15 - y);
  const v = edge < 2 ? 196 : 236;
  const n = (hash2(x, y, 3) - 0.5) * 8;
  return [v + n, v - 3 + n, v - 13 + n];
});
makeTexture('yule_food_plate_inner.png', (x, y) => {
  const n = (hash2(x, y, 5) - 0.5) * 8;
  const ring = hash2(Math.floor(x / 3), Math.floor(y / 3), 11) > 0.9 ? -18 : 0;
  return [226 + n + ring, 220 + n + ring, 204 + n + ring];
});
makeTexture('yule_food_glass.png', (x, y) => {
  const glint = (x + y) % 11 < 2 ? 26 : 0;
  const n = (hash2(x, y, 7) - 0.5) * 8;
  return [176 + glint + n, 222 + glint + n, 234 + glint + n];
});
makeTexture('yule_food_metal.png', (x, y) => {
  const band = (y % 5 === 0) ? 18 : 0;
  const n = (hash2(x, y, 13) - 0.5) * 10;
  return [172 + band + n, 178 + band + n, 186 + band + n];
});
makeTexture('yule_food_wine.png', (x, y) => {
  const hi = ((x + y * 2) % 13 === 0) ? 46 : 0;
  const n = (hash2(x, y, 17) - 0.5) * 12;
  return [116 + hi + n, 10 + hi * 0.25 + n, 26 + hi * 0.3 + n];
});
makeTexture('yule_food_punch.png', (x, y) => {
  const hi = (hash2(x, y, 21) - 0.2) * 42;
  const froth = hash2(Math.floor(x / 2), Math.floor(y / 2), 23) > 0.82 ? 110 : 0;
  return [198 + hi + froth, 52 + hi * 0.4 + froth, 72 + hi * 0.4 + froth];
});
makeTexture('yule_food_roast.png', mottled([166, 92, 44], [98, 48, 22], [220, 148, 74], 29, 0.4));
makeTexture('yule_food_ham.png', (x, y) => {
  const score = ((x + y) % 8 === 0) || ((x - y + 32) % 8 === 0);
  const n = (hash2(x, y, 31) - 0.5) * 18;
  const glaze = ((x * 3 + y) % 11 === 0) ? 26 : 0;
  if (score) return [104 + n * 0.4, 34 + n * 0.3, 24];
  return [166 + n + glaze, 66 + n * 0.5 + glaze * 0.6, 44];
});
makeTexture('yule_food_baked.png', mottled([192, 136, 72], [132, 84, 38], [226, 176, 104], 37, 0.3));
makeTexture('yule_food_sponge.png', mottled([204, 162, 92], [162, 118, 58], [232, 194, 122], 41, 0.34));
makeTexture('yule_food_cookie.png', (x, y) => {
  const chip = hash2(Math.floor(x / 3), Math.floor(y / 3), 43) > 0.72 && (x % 3 === 1) && (y % 3 === 1);
  const n = (hash2(x, y, 47) - 0.5) * 16;
  if (chip) return [76, 44, 24];
  return [196 + n, 142 + n, 82 + n];
});
makeTexture('yule_food_icing.png', (x, y) => {
  const n = (hash2(x, y, 53) - 0.5) * 8;
  const drip = y < 3 && x % 4 === 0 ? -14 : 0;
  return [242 + n + drip, 240 + n + drip, 230 + n + drip];
});
makeTexture('yule_food_cream.png', (x, y) => {
  const n = (hash2(x, y, 59) - 0.5) * 10;
  return [232 + n, 222 + n, 196 + n];
});
makeTexture('yule_food_green.png', (x, y) => {
  const pea = hash2(Math.floor(x / 2), Math.floor(y / 2), 61) > 0.55;
  const n = (hash2(x, y, 67) - 0.5) * 16;
  return pea ? [62 + n, 136 + n, 62 + n] : [44 + n, 98 + n, 46 + n];
});
makeTexture('yule_food_orange.png', mottled([214, 112, 34], [164, 72, 20], [240, 156, 66], 71, 0.26));
makeTexture('yule_food_yellow.png', mottled([226, 190, 76], [178, 140, 48], [248, 222, 126], 73, 0.22));
makeTexture('yule_food_berry.png', (x, y) => {
  const n = (hash2(x, y, 79) - 0.5) * 14;
  const glint = y < 4 && x > 4 && x < 10 ? 42 : 0;
  return [166 + glint + n, 26 + glint * 0.4 + n * 0.4, 40 + glint * 0.4 + n * 0.4];
});
makeTexture('yule_food_bone.png', mottled([230, 220, 196], [188, 176, 150], [250, 244, 230], 83, 0.16));
makeTexture('yule_food_froth.png', mottled([246, 242, 238], [212, 206, 200], [255, 255, 255], 89, 0.18));
makeTexture('yule_food_cinnamon.png', mottled([112, 66, 36], [72, 38, 20], [150, 96, 54], 97, 0.3));

const PLATE = 'yule_food_plate.png';
const PLATE_INNER = 'yule_food_plate_inner.png';
const GLASS = 'yule_food_glass.png';
const METAL = 'yule_food_metal.png';
const GOLD = 'yule_cozy_gold.png';
const WOOD = 'yule_cozy_dark_oak.png';
const SNOW = 'yule_cozy_snow.png';
const WINE = 'yule_food_wine.png';
const PUNCH = 'yule_food_punch.png';
const ROAST = 'yule_food_roast.png';
const HAM = 'yule_food_ham.png';
const BAKED = 'yule_food_baked.png';
const SPONGE = 'yule_food_sponge.png';
const COOKIE = 'yule_food_cookie.png';
const ICING = 'yule_food_icing.png';
const CREAM = 'yule_food_cream.png';
const GREEN = 'yule_food_green.png';
const ORANGE = 'yule_food_orange.png';
const YELLOW = 'yule_food_yellow.png';
const BERRY = 'yule_food_berry.png';
const BONE = 'yule_food_bone.png';
const FROTH = 'yule_food_froth.png';
const CINNAMON = 'yule_food_cinnamon.png';

// ---- geometry helpers ----
function octPoint(j, cx, cz, r, rot = ROT) {
  const a = rot + (Math.PI * 2 * j) / SIDES;
  return [cx + Math.cos(a) * r, cz + Math.sin(a) * r];
}

function planarUv(x, z, cx, cz, scale = 1) {
  return [0.5 + ((x - cx) * scale) / 16, 0.5 + ((z - cz) * scale) / 16];
}

function addBox(b, texture, x0, y0, z0, x1, y1, z1, tile = 8) {
  const w = Math.abs(x1 - x0) / tile;
  const h = Math.abs(y1 - y0) / tile;
  const d = Math.abs(z1 - z0) / tile;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  b.addQuad(texture, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), [0, 0, -1]);
  b.addQuad(texture, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), [0, 0, 1]);
  b.addQuad(texture, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), [1, 0, 0]);
  b.addQuad(texture, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), [-1, 0, 0]);
  b.addQuad(texture, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), [0, 1, 0]);
  b.addQuad(texture, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), [0, -1, 0]);
}

function addCap(b, texture, cx, cz, radius, y, up, shade, rot = ROT) {
  const center = [cx, y, cz];
  const uvCenter = planarUv(cx, cz, cx, cz, 0.7);
  for (let j = 0; j < SIDES; j++) {
    const p0 = octPoint(j, cx, cz, radius, rot);
    const p1 = octPoint((j + 1) % SIDES, cx, cz, radius, rot);
    const a = [p0[0], y, p0[1]];
    const c = [p1[0], y, p1[1]];
    const verts = up ? [center, c, a, center] : [center, a, c, center];
    const uvs = up
      ? [uvCenter, planarUv(c[0], c[2], cx, cz, 0.7), planarUv(a[0], a[2], cx, cz, 0.7), uvCenter]
      : [uvCenter, planarUv(a[0], a[2], cx, cz, 0.7), planarUv(c[0], c[2], cx, cz, 0.7), uvCenter];
    b.addQuad(texture, verts, uvs, [0, up ? 1 : -1, 0], shade);
  }
}

function addOctPrism(b, texSide, texTop, texBottom, cx, cz, rBottom, rTop, y0, y1, opts = {}) {
  const rot = opts.rot == null ? ROT : opts.rot;
  const repeats = opts.repeats || 1;
  for (let j = 0; j < SIDES; j++) {
    const a0 = rot + (Math.PI * 2 * j) / SIDES;
    const a1 = rot + (Math.PI * 2 * (j + 1)) / SIDES;
    const p00 = [cx + Math.cos(a0) * rBottom, y0, cz + Math.sin(a0) * rBottom];
    const p10 = [cx + Math.cos(a1) * rBottom, y0, cz + Math.sin(a1) * rBottom];
    const p11 = [cx + Math.cos(a1) * rTop, y1, cz + Math.sin(a1) * rTop];
    const p01 = [cx + Math.cos(a0) * rTop, y1, cz + Math.sin(a0) * rTop];
    const u0 = (j / SIDES) * repeats;
    const u1 = ((j + 1) / SIDES) * repeats;
    b.addQuad(texSide, [p00, p10, p11, p01], [[u0, 1], [u1, 1], [u1, 0], [u0, 0]], [Math.cos((a0 + a1) * 0.5), 0.2, Math.sin((a0 + a1) * 0.5)]);
  }
  if (texTop) addCap(b, texTop, cx, cz, rTop, y1, true, opts.topShade == null ? 1.0 : opts.topShade, rot);
  if (texBottom) addCap(b, texBottom, cx, cz, rBottom, y0, false, 0.56, rot);
}

// Open cup/bowl: outer wall -> top rim annulus -> inner wall -> liquid/well surface.
function addOpenCup(b, texOuter, texRim, texInner, texSurface, cx, cz, rBottom, rTop, yBottom, yRim, ySurface) {
  for (let j = 0; j < SIDES; j++) {
    const a0 = ROT + (Math.PI * 2 * j) / SIDES;
    const a1 = ROT + (Math.PI * 2 * (j + 1)) / SIDES;
    const p00 = [cx + Math.cos(a0) * rBottom, yBottom, cz + Math.sin(a0) * rBottom];
    const p10 = [cx + Math.cos(a1) * rBottom, yBottom, cz + Math.sin(a1) * rBottom];
    const p11 = [cx + Math.cos(a1) * rTop, yRim, cz + Math.sin(a1) * rTop];
    const p01 = [cx + Math.cos(a0) * rTop, yRim, cz + Math.sin(a0) * rTop];
    const u0 = j / SIDES;
    const u1 = (j + 1) / SIDES;
    b.addQuad(texOuter, [p00, p10, p11, p01], [[u0, 1], [u1, 1], [u1, 0], [u0, 0]], [Math.cos((a0 + a1) * 0.5), 0.25, Math.sin((a0 + a1) * 0.5)]);
  }
  addCap(b, texOuter, cx, cz, rBottom, yBottom, false, 0.56);
  const innerTop = rTop * 0.82;
  const innerBottom = rTop * 0.68;
  for (let j = 0; j < SIDES; j++) {
    const a0 = ROT + (Math.PI * 2 * j) / SIDES;
    const a1 = ROT + (Math.PI * 2 * (j + 1)) / SIDES;
    const o0 = [cx + Math.cos(a0) * rTop, yRim, cz + Math.sin(a0) * rTop];
    const o1 = [cx + Math.cos(a1) * rTop, yRim, cz + Math.sin(a1) * rTop];
    const i0 = [cx + Math.cos(a0) * innerTop, yRim, cz + Math.sin(a0) * innerTop];
    const i1 = [cx + Math.cos(a1) * innerTop, yRim, cz + Math.sin(a1) * innerTop];
    const w0 = [cx + Math.cos(a0) * innerBottom, ySurface, cz + Math.sin(a0) * innerBottom];
    const w1 = [cx + Math.cos(a1) * innerBottom, ySurface, cz + Math.sin(a1) * innerBottom];
    const uvO0 = planarUv(o0[0], o0[2], cx, cz, 0.6);
    const uvO1 = planarUv(o1[0], o1[2], cx, cz, 0.6);
    const uvI0 = planarUv(i0[0], i0[2], cx, cz, 0.6);
    const uvI1 = planarUv(i1[0], i1[2], cx, cz, 0.6);
    b.addQuad(texRim, [i0, i1, o1, o0], [uvI0, uvI1, uvO1, uvO0], [0, 1, 0], 1.0);
    const u0 = j / SIDES;
    const u1 = (j + 1) / SIDES;
    b.addQuad(texInner, [w0, w1, i1, i0], [[u0, 1], [u1, 1], [u1, 0], [u0, 0]], [0, 1, 0], 0.8);
  }
  addCap(b, texSurface, cx, cz, innerBottom, ySurface, true, 0.96);
}

function buildPlate(b, cx = 8, cz = 8, rOuter = 6.1) {
  const rInner = rOuter * 0.74;
  const yRim = 0.85;
  const yWell = 0.38;
  for (let j = 0; j < SIDES; j++) {
    const a0 = ROT + (Math.PI * 2 * j) / SIDES;
    const a1 = ROT + (Math.PI * 2 * (j + 1)) / SIDES;
    const p00 = [cx + Math.cos(a0) * rOuter, 0, cz + Math.sin(a0) * rOuter];
    const p10 = [cx + Math.cos(a1) * rOuter, 0, cz + Math.sin(a1) * rOuter];
    const p11 = [cx + Math.cos(a1) * rOuter, yRim, cz + Math.sin(a1) * rOuter];
    const p01 = [cx + Math.cos(a0) * rOuter, yRim, cz + Math.sin(a0) * rOuter];
    const u0 = j / SIDES;
    const u1 = (j + 1) / SIDES;
    b.addQuad(0, [p00, p10, p11, p01], [[u0, 1], [u1, 1], [u1, 0], [u0, 0]], [Math.cos((a0 + a1) * 0.5), 0.25, Math.sin((a0 + a1) * 0.5)]);
    const i0 = [cx + Math.cos(a0) * rInner, yRim, cz + Math.sin(a0) * rInner];
    const i1 = [cx + Math.cos(a1) * rInner, yRim, cz + Math.sin(a1) * rInner];
    const uvO0 = planarUv(p01[0], p01[2], cx, cz, 0.6);
    const uvO1 = planarUv(p11[0], p11[2], cx, cz, 0.6);
    const uvI0 = planarUv(i0[0], i0[2], cx, cz, 0.6);
    const uvI1 = planarUv(i1[0], i1[2], cx, cz, 0.6);
    b.addQuad(1, [i0, i1, p11, p01], [uvI0, uvI1, uvO1, uvO0], [0, 1, 0], 1.0);
    const w0 = [cx + Math.cos(a0) * rInner * 0.94, yWell, cz + Math.sin(a0) * rInner * 0.94];
    const w1 = [cx + Math.cos(a1) * rInner * 0.94, yWell, cz + Math.sin(a1) * rInner * 0.94];
    b.addQuad(1, [w0, w1, i1, i0], [[u0, 1], [u1, 1], [u1, 0], [u0, 0]], [0, 1, 0], 0.82);
  }
  addCap(b, 0, cx, cz, rOuter, 0, false, 0.56);
  addCap(b, 1, cx, cz, rInner * 0.94, yWell, true, 0.94);
}

function addEllipsoidX(b, texture, cx, cy, cz, halfX, halfY, halfZ, slices = 5, sides = 8) {
  const rings = [];
  for (let k = 0; k <= slices; k++) {
    const t = k / slices;
    const x = cx - halfX + halfX * 2 * t;
    const nx = (x - cx) / halfX;
    const f = Math.sqrt(Math.max(0.0, 1 - nx * nx));
    const ry = Math.max(0.05, halfY * f);
    const rz = Math.max(0.05, halfZ * f);
    const ring = [];
    for (let j = 0; j < sides; j++) {
      const a = (Math.PI * 2 * j) / sides + Math.PI / sides;
      ring.push([x, cy + Math.cos(a) * ry, cz + Math.sin(a) * rz]);
    }
    rings.push(ring);
  }
  for (let k = 0; k < slices; k++) {
    const r0 = rings[k];
    const r1 = rings[k + 1];
    for (let j = 0; j < sides; j++) {
      const j1 = (j + 1) % sides;
      const u0 = k / slices;
      const u1 = (k + 1) / slices;
      const v0 = j / sides;
      const v1 = (j + 1) / sides;
      b.addQuad(texture, [r0[j], r1[j], r1[j1], r0[j1]], [[u0, v0], [u1, v0], [u1, v1], [u0, v1]], [0, 0.4, 1]);
    }
  }
  const end0 = rings[0];
  const end1 = rings[rings.length - 1];
  for (let j = 0; j < sides; j++) {
    const j1 = (j + 1) % sides;
    const c0 = [cx - halfX, cy, cz];
    const c1 = [cx + halfX, cy, cz];
    b.addQuad(texture, [c0, end0[j1], end0[j], c0], [[0.5, 0.5], [0.6, 0.6], [0.4, 0.6], [0.5, 0.5]], [-1, 0, 0], 0.7);
    b.addQuad(texture, [c1, end1[j], end1[j1], c1], [[0.5, 0.5], [0.4, 0.6], [0.6, 0.6], [0.5, 0.5]], [1, 0, 0], 0.8);
  }
}

function addBerry(b, cx, cy, cz, r, texIndex) {
  addOctPrism(b, texIndex, texIndex, texIndex, cx, cz, r, r * 0.72, cy, cy + r * 1.3, { repeats: 1 });
}

// ---- dishes ----

// 0. Nether Mulled Wine: crystal goblet with visible red wine and a cinnamon stick.
{
  const b = makeBuilder();
  const textures = [GLASS, WINE, METAL, CINNAMON, GOLD];
  addOctPrism(b, 2, 2, 2, 8, 8, 2.15, 1.7, 0, 0.55);
  addOctPrism(b, 2, 2, 2, 8, 8, 0.48, 0.68, 0.55, 3.05);
  addOctPrism(b, 4, 4, 4, 8, 8, 0.8, 1.0, 3.0, 3.25);
  addOpenCup(b, 0, 0, 0, 1, 8, 8, 1.0, 2.85, 3.2, 6.4, 5.1);
  // Cinnamon stick resting across the rim.
  addBox(b, 3, 5.2, 6.25, 6.5, 11.0, 6.85, 7.1, 8);
  saveModel('dish_mulled_wine', textures, b);
}

// 1. Archmage's Olivier: white bowl with colourful fresh vegetables.
{
  const b = makeBuilder();
  const textures = [PLATE, PLATE_INNER, WOOD, GREEN, ORANGE, YELLOW, CREAM, BERRY];
  buildPlate(b, 8, 8, 6.2);
  addOpenCup(b, 0, 0, 1, 6, 8, 8, 3.9, 4.9, 0.9, 2.9, 1.5);
  // Salad mound: peas/greens, carrot, potato/egg and dressing cubes.
  const cubes = [
    [5.8, 2.7, 6.4, 1.4, 3, 1.2], [7.3, 2.9, 5.6, 1.5, 4, 1.3], [9.1, 2.7, 6.0, 1.3, 5, 1.2],
    [6.4, 2.8, 8.0, 1.5, 3, 1.4], [8.2, 3.0, 7.6, 1.6, 4, 1.5], [9.8, 2.7, 8.0, 1.3, 5, 1.2],
    [6.0, 2.6, 9.4, 1.4, 6, 1.3], [7.6, 2.8, 9.5, 1.5, 3, 1.3], [9.2, 2.7, 9.4, 1.4, 4, 1.2],
    [8.2, 3.8, 7.2, 1.3, 3, 1.2], [7.0, 3.8, 8.3, 1.2, 6, 1.1]
  ];
  for (const [cx, y, cz, w, ti, d] of cubes) {
    addBox(b, ti, cx - w / 2, y, cz - d / 2, cx + w / 2, y + w, cz + d / 2, 8);
  }
  addBerry(b, 8.2, 4.5, 8.2, 0.75, 7);
  saveModel('dish_mage_olivier', textures, b);
}

// 2. Icy Gingerbread: stacked gingerbread cookies with white icing on a porcelain plate.
{
  const b = makeBuilder();
  const textures = [PLATE, PLATE_INNER, COOKIE, ICING, SNOW, BERRY];
  buildPlate(b, 8, 8, 6.2);
  addOctPrism(b, 2, 2, 2, 8, 8, 3.7, 3.5, 1.0, 1.9);
  addOctPrism(b, 3, 3, 3, 8, 8, 3.1, 2.8, 1.9, 2.2);
  addOctPrism(b, 2, 2, 2, 7.7, 8.3, 3.0, 2.8, 2.2, 3.1);
  addOctPrism(b, 3, 3, 3, 7.7, 8.3, 2.5, 2.2, 3.1, 3.4);
  addOctPrism(b, 2, 2, 2, 8.3, 7.7, 2.3, 2.1, 3.4, 4.2);
  addOctPrism(b, 3, 3, 3, 8.3, 7.7, 1.8, 1.5, 4.2, 4.55);
  // Icing dots and a berry on top.
  addBerry(b, 8.3, 4.55, 7.7, 0.55, 5);
  for (const [x, y, z] of [[6.2, 1.9, 7.2], [9.8, 1.9, 8.8], [7.0, 3.1, 9.7], [9.4, 3.1, 6.7]]) {
    addBox(b, 4, x - 0.45, y, z - 0.45, x + 0.45, y + 0.3, z + 0.45, 8);
  }
  saveModel('dish_ice_gingerbread', textures, b);
}

// 3. Yuletide Cake: two-tier frosted cake with berries.
{
  const b = makeBuilder();
  const textures = [PLATE, PLATE_INNER, SPONGE, ICING, BERRY, GREEN];
  buildPlate(b, 8, 8, 6.2);
  addOctPrism(b, 2, 2, 2, 8, 8, 4.0, 3.9, 0.9, 3.3);
  addOctPrism(b, 3, 3, 3, 8, 8, 4.05, 4.0, 3.3, 3.95);
  addOctPrism(b, 2, 2, 2, 8, 8, 3.0, 2.9, 3.95, 5.6);
  addOctPrism(b, 3, 3, 3, 8, 8, 3.05, 3.0, 5.6, 6.25);
  // Icing drips around the lower tier and berries on top.
  for (let i = 0; i < SIDES; i += 2) {
    const a = ROT + (Math.PI * 2 * i) / SIDES;
    const x = 8 + Math.cos(a) * 3.55;
    const z = 8 + Math.sin(a) * 3.55;
    addBox(b, 3, x - 0.45, 3.1, z - 0.45, x + 0.45, 3.85, z + 0.45, 8);
  }
  addBerry(b, 8, 6.25, 8, 0.85, 4);
  addBerry(b, 6.6, 6.25, 8.4, 0.7, 4);
  addBerry(b, 9.3, 6.25, 7.5, 0.7, 4);
  addBerry(b, 7.5, 6.25, 9.6, 0.6, 4);
  addBox(b, 5, 9.0, 6.2, 6.0, 10.2, 6.7, 7.0, 8);
  saveModel('dish_yule_cake', textures, b);
}

// 4. Roast Yule Goose: whole roasted bird with drumsticks on a porcelain platter.
{
  const b = makeBuilder();
  const textures = [PLATE, PLATE_INNER, ROAST, BONE, GREEN, BERRY, ORANGE];
  buildPlate(b, 8, 8, 6.4);
  // Herb bed under the bird.
  for (const [x, z] of [[4.6, 7.0], [4.8, 9.2], [11.0, 7.2], [10.8, 9.4], [7.8, 11.0], [8.2, 4.8]]) {
    addBox(b, 4, x - 1.2, 0.9, z - 0.9, x + 1.2, 1.15, z + 0.9, 8);
  }
  addEllipsoidX(b, 2, 8, 3.3, 8, 4.6, 2.35, 3.05, 6);
  // Wings folded at the sides.
  addEllipsoidX(b, 2, 8.0, 2.9, 5.4, 2.6, 1.25, 1.05, 4);
  addEllipsoidX(b, 2, 8.0, 2.9, 10.6, 2.6, 1.25, 1.05, 4);
  // Drumsticks angled toward the front with white bone ends.
  addEllipsoidX(b, 2, 4.8, 2.5, 6.4, 1.8, 1.15, 1.15, 3);
  addEllipsoidX(b, 2, 4.8, 2.5, 9.6, 1.8, 1.15, 1.15, 3);
  addBox(b, 3, 2.0, 2.1, 5.9, 3.3, 2.9, 6.9, 8);
  addBox(b, 3, 2.0, 2.1, 9.1, 3.3, 2.9, 10.1, 8);
  // Glazed orange slices and berries as garnish.
  addBerry(b, 5.2, 1.1, 8.0, 0.7, 5);
  addBerry(b, 10.8, 1.1, 8.0, 0.7, 5);
  addBerry(b, 8.0, 5.45, 8.0, 0.4, 5);
  addBox(b, 6, 9.8, 1.05, 5.6, 11.4, 1.35, 6.8, 8);
  saveModel('dish_yule_goose', textures, b);
}

// 5. Glazed Holiday Ham: glazed ham with bone, cherries and herbs on a platter.
{
  const b = makeBuilder();
  const textures = [PLATE, PLATE_INNER, HAM, BONE, BERRY, GREEN];
  buildPlate(b, 8, 8, 6.4);
  for (const [x, z] of [[5.0, 6.6], [11.0, 6.8], [5.2, 9.4], [11.0, 9.2]]) {
    addBox(b, 5, x - 1.0, 0.9, z - 0.8, x + 1.0, 1.15, z + 0.8, 8);
  }
  addEllipsoidX(b, 2, 7.9, 3.25, 8, 4.2, 2.75, 3.2, 6);
  // Cut face on the right end with lighter glaze ring.
  addOctPrism(b, 4, 4, 4, 11.3, 8, 1.3, 1.0, 2.2, 4.2);
  // Bone sticking out of the ham.
  addBox(b, 3, 11.1, 4.1, 7.35, 14.0, 4.95, 8.65, 8);
  addBerry(b, 4.8, 0.95, 5.5, 0.65, 4);
  addBerry(b, 4.6, 0.95, 10.4, 0.65, 4);
  addBerry(b, 7.4, 6.0, 8.0, 0.55, 4);
  saveModel('dish_glazed_ham', textures, b);
}

// 6. Star Cookies: a pile of iced golden cookies on a porcelain plate.
{
  const b = makeBuilder();
  const textures = [PLATE, PLATE_INNER, COOKIE, ICING, GOLD];
  buildPlate(b, 8, 8, 6.2);
  const cookies = [
    [5.4, 1.0, 6.2, 1.9], [10.4, 1.0, 6.4, 1.9], [5.6, 1.0, 9.8, 1.9],
    [10.6, 1.0, 9.8, 1.9], [8.0, 1.0, 8.0, 2.2]
  ];
  for (const [cx, y, cz, r] of cookies) {
    addOctPrism(b, 2, 2, 2, cx, cz, r, r * 0.94, y, y + 0.75);
    addOctPrism(b, 3, 3, 3, cx, cz, r * 0.62, r * 0.55, y + 0.75, y + 0.98);
  }
  addOctPrism(b, 2, 2, 2, 8, 8, 1.7, 1.55, 1.95, 2.65);
  addOctPrism(b, 3, 3, 3, 8, 8, 1.05, 0.9, 2.65, 2.86);
  addOctPrism(b, 4, 4, 4, 8, 8, 0.5, 0.35, 2.86, 3.05);
  saveModel('dish_star_cookies', textures, b);
}

// 7. Snowberry Punch: glass punch bowl with red punch, frost and floating berries.
{
  const b = makeBuilder();
  const textures = [GLASS, PUNCH, METAL, BERRY, FROTH, SNOW];
  addOctPrism(b, 2, 2, 2, 8, 8, 3.1, 2.6, 0, 0.55);
  addOctPrism(b, 2, 2, 2, 8, 8, 0.8, 1.2, 0.55, 1.2);
  addOpenCup(b, 0, 0, 0, 1, 8, 8, 2.3, 4.35, 1.1, 4.8, 3.6);
  // Frost/snow drift and berries floating on the punch.
  for (const [x, z, r] of [[6.4, 6.7, 0.55], [9.7, 8.8, 0.6], [7.2, 9.4, 0.45]]) {
    addOctPrism(b, 4, 4, 4, x, z, r, r * 0.8, 3.65, 3.95);
  }
  addBerry(b, 9.4, 3.62, 6.8, 0.55, 3);
  addBerry(b, 6.2, 3.62, 8.7, 0.5, 3);
  addBerry(b, 8.3, 3.62, 9.8, 0.5, 3);
  addBox(b, 5, 5.4, 3.7, 5.9, 10.6, 3.92, 6.45, 8);
  saveModel('dish_snowberry_punch', textures, b);
}

console.log('Generated 8 dish models and scripted food textures.');
