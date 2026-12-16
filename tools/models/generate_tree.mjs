#!/usr/bin/env node
/*
 * Builds the layered Thaum-Yolka model from Mojang spruce log and spruce leaves textures.
 * The previous downloaded BlockModels Christmas tree was a sparse branch sculpture and read as a broken pole in game.
 * Run from the mod repository root: node tools/models/generate_tree.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const workspaceRoot = path.resolve(modRoot, '..', '..');
const outModelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const outTexDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const mcTextures = path.join(workspaceRoot, 'docs/MinecraftReference/_src264/assets/minecraft/textures/block');

const HEIGHT = 32;
const CENTER = 8;
// Slightly faceted 12-sided tiers give the Thaum-Yolka a blockier, more Minecraft-like square silhouette than the old
// smooth 24-sided cone while still reading as a full fir tree.
const SIDES = 12;
// Rounded-square superellipse cross-section (2 = circle, higher = blockier). Blended just enough to make the tree
// read as Minecraft-shaped without turning it into a hard square.
const SQUARE_POWER = 3.2;
const SHAPE_EXP = 2 / SQUARE_POWER;
// The generated leaf sheet is a 4x4 grid of 16px Mojang spruce sprites (64x64 pixels). Each sprite is meant to
// cover one block at a mature stage 5 tree: 4 blocks tall is 4 * 32 / 28 model pixels across the whole sheet.
// This keeps the leaf texels at vanilla block density instead of stretching a 32px image over several blocks.
const LEAF_GRID = 4;
// Larger leaf clusters on the huge canopy so the 16px spruce sprite pattern reads as clean foliage instead of
// high-frequency noise on a 48-block tree.
const TEX_TILE = (LEAF_GRID * 32) / 20;
// One 16px spruce log sprite should cover one block height at a mature stage 5 tree (32 model px = 28 blocks).
const TRUNK_TILE = 32 / 28;
// The trunk texture is a tall vertical strip (16 x 16*TRUNK_TEX_TILES) mapped once over the whole trunk (V 0..1)
// instead of relying on GL_REPEAT. This keeps the same bark density while allowing trunk paints to repaint only the
// lower part of the trunk (for example the Soviet-style whitewashed lower band) without repeating that band.
const TRUNK_TEX_TILES = 28;
const TRUNK_TOP = 30.4;

// Keep in sync with RenderYuleTree.TIERS and BlockYuleTree.COLLISION_TIERS: y0, y1, bottom radius, top radius
// (model pixels). Five widely spaced overlapping tiers give the broad, clean stepped-fir silhouette; tree
// collision/glow uses the same values (canopy bottom = tier0.y0 - 0.35px = 2.15px).
const TIERS = [
  { y0: 2.5, y1: 10.5, r0: 8.8, r1: 5.2 },
  { y0: 8.0, y1: 16.0, r0: 7.4, r1: 4.1 },
  { y0: 13.5, y1: 21.5, r0: 6.0, r1: 3.1 },
  { y0: 19.0, y1: 26.5, r0: 4.7, r1: 2.2 },
  { y0: 24.0, y1: 32.0, r0: 3.3, r1: 0.12 }
];

const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
const quads = [];

function round(v) {
  return Math.round(v * 10000) / 10000;
}

function hash(a, b, c) {
  let x = Math.imul(a * 374761393 + b * 668265263 + c * 2147483647, 1274126177);
  x = (x ^ (x >>> 13)) >>> 0;
  x = Math.imul(x, 1103515245) >>> 0;
  return ((x ^ (x >>> 16)) >>> 0) / 4294967295;
}

const LIGHT_DIR = (() => {
  const l = Math.hypot(0.55, 0.62, 0.56);
  return [0.55 / l, 0.62 / l, 0.56 / l];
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
  const topBoost = Math.max(0, n[1]) * 0.06;
  // Stronger sun/sky contrast so sides facing away from the light and recessed inner shells read as shadowed.
  return Math.max(0, Math.min(1, 0.56 + 0.44 * diffuse + topBoost));
}

function addQuad(texture, vertices, uvs, preferNormal, shadeScale = 1) {
  for (const p of vertices) {
    for (let i = 0; i < 3; i++) {
      bounds[i] = Math.min(bounds[i], p[i]);
      bounds[3 + i] = Math.max(bounds[3 + i], p[i]);
    }
  }
  quads.push({
    t: texture,
    v: vertices.map(p => p.map(round)),
    uv: uvs.map(uv => uv.map(v => Math.round(v * 100000) / 100000)),
    s: round(Math.max(0, Math.min(1, shadeForQuad(vertices, preferNormal) * shadeScale)))
  });
}

function shapeCoord(value) {
  return Math.sign(value) * Math.pow(Math.abs(value), SHAPE_EXP);
}

// Cumulative arc length of the unit rounded-square contour. Leaf U coordinates use this instead of angle * radius so
// the rounded-square faces keep uniform texel density instead of stretching the texture into horizontal streaks.
const ARC_SAMPLES = 2048;
const SHAPE_ARC = (() => {
  const table = new Array(ARC_SAMPLES + 1).fill(0);
  let px = shapeCoord(1);
  let pz = shapeCoord(0);
  let total = 0;
  for (let i = 1; i <= ARC_SAMPLES; i++) {
    const a = (Math.PI * 2 * i) / ARC_SAMPLES;
    const x = shapeCoord(Math.cos(a));
    const z = shapeCoord(Math.sin(a));
    total += Math.hypot(x - px, z - pz);
    table[i] = total;
    px = x;
    pz = z;
  }
  return { table, total };
})();

function shapeArcAt(angle) {
  const twoPi = Math.PI * 2;
  let turns = Math.floor(angle / twoPi);
  let a = angle - turns * twoPi;
  if (a < 0) {
    a += twoPi;
    turns -= 1;
  }
  const scaled = (a / twoPi) * ARC_SAMPLES;
  const idx = Math.min(ARC_SAMPLES - 1, Math.floor(scaled));
  const frac = scaled - idx;
  const arc = SHAPE_ARC.table[idx] + (SHAPE_ARC.table[idx + 1] - SHAPE_ARC.table[idx]) * frac;
  return turns * SHAPE_ARC.total + arc;
}

function ringPoint(angle, radius, y) {
  return [CENTER + shapeCoord(Math.cos(angle)) * radius, y, CENTER + shapeCoord(Math.sin(angle)) * radius];
}

// Trunk: a slim spruce log prism that runs from the ground all the way through the whole canopy to the star topper.
const trunkBottom = 0;
const trunkTop = TRUNK_TOP;
const trunkHalfBottom = 0.78;
const trunkHalfTop = 0.36;
function trunkCorner(sx, sz, y) {
  const half = y === trunkTop ? trunkHalfTop : trunkHalfBottom;
  return [CENTER + sx * half, y, CENTER + sz * half];
}
function trunkV(y) {
  return (trunkTop - y) / (TRUNK_TILE * TRUNK_TEX_TILES);
}
// texture 1 = tall tiled spruce log strip; one 16px log sprite covers one block height at a mature tree.
for (const [sx, sz, n] of [[0, -1, [0, 0, -1]], [0, 1, [0, 0, 1]], [1, 0, [1, 0, 0]], [-1, 0, [-1, 0, 0]]]) {
  let b0, b1, t0, t1;
  if (sz === -1) {
    b0 = trunkCorner(1, -1, trunkBottom); b1 = trunkCorner(-1, -1, trunkBottom);
    t0 = trunkCorner(1, -1, trunkTop); t1 = trunkCorner(-1, -1, trunkTop);
  } else if (sz === 1) {
    b0 = trunkCorner(-1, 1, trunkBottom); b1 = trunkCorner(1, 1, trunkBottom);
    t0 = trunkCorner(-1, 1, trunkTop); t1 = trunkCorner(1, 1, trunkTop);
  } else if (sx === 1) {
    b0 = trunkCorner(1, 1, trunkBottom); b1 = trunkCorner(1, -1, trunkBottom);
    t0 = trunkCorner(1, 1, trunkTop); t1 = trunkCorner(1, -1, trunkTop);
  } else {
    b0 = trunkCorner(-1, -1, trunkBottom); b1 = trunkCorner(-1, 1, trunkBottom);
    t0 = trunkCorner(-1, -1, trunkTop); t1 = trunkCorner(-1, 1, trunkTop);
  }
  addQuad(
    1,
    [t0, t1, b1, b0],
    [[0, trunkV(trunkTop)], [1, trunkV(trunkTop)], [1, trunkV(trunkBottom)], [0, trunkV(trunkBottom)]],
    n
  );
}
// Small top cap so the trunk spire closes below the star.
addQuad(
  1,
  [
    [CENTER - trunkHalfTop, trunkTop, CENTER - trunkHalfTop],
    [CENTER + trunkHalfTop, trunkTop, CENTER - trunkHalfTop],
    [CENTER + trunkHalfTop, trunkTop, CENTER + trunkHalfTop],
    [CENTER - trunkHalfTop, trunkTop, CENTER + trunkHalfTop]
  ],
  [[0, 0], [0.5, 0], [0.5, 0.5 / TRUNK_TEX_TILES], [0, 0.5 / TRUNK_TEX_TILES]],
  [0, 1, 0]
);

// U runs by angle/arc around the shell with a whole-number repeat count, so vertical edges keep a constant U and the
// paint/leaf pattern does not shear into diagonal streaks as the tier radius tapers. Repeat count is chosen from the
// shell's mid radius to keep texel density close to one TEX_TILE sheet per tile.
function shellLeafU(angle, repeats) {
  return (shapeArcAt(angle) / SHAPE_ARC.total) * repeats;
}

function leafV(y) {
  return y / TEX_TILE;
}

// Builds one leafy cone shell for a tier. Each shell is two stacked frustums with uniform rings so every quad is
// planar and the leaf texture stays crisp without shearing; slightly jittered angles add organic variation while
// keeping the chord directions parallel. The outer shell gets a sawtooth fringe hanging from its bottom ring and
// an underside ring textured with a planar x/z mapping (no stretched radial UVs when looking up into the canopy).
function buildTierShell(tierIndex, tier, radiusScale, angleOffset, yShift, shadeScale, addUnderside, addFringe, saltBase) {
  const offset = Math.PI / SIDES + angleOffset;
  const angles = [];
  const botRing = [];
  const midRing = [];
  const topRing = [];
  const botY = tier.y0 + yShift;
  const topY = tier.y1 + yShift * 0.45;
  const midY = (botY + topY) * 0.5;
  const botR = tier.r0 * radiusScale;
  const topR = tier.r1 * (radiusScale < 0.99 ? radiusScale * 0.9 : 1.0);
  const bulge = radiusScale < 0.99 ? 0.0 : 0.28;
  const midR = (botR + topR) * 0.5 + bulge;
  const uRepeats = Math.max(1, Math.round((SHAPE_ARC.total * midR) / TEX_TILE));
  // Higher tiers catch more sky light; the lower half of each tier is shaded like it sits under the branches above.
  const tierLight = 0.92 + 0.08 * (tierIndex / Math.max(1, TIERS.length - 1));
  for (let j = 0; j <= SIDES; j++) {
    const idx = j % SIDES;
    const jitter = (hash(saltBase + 1, idx, 17) - 0.5) * 0.085;
    const angle = offset + (Math.PI * 2 * j) / SIDES + jitter;
    angles.push(angle);
    const u = shellLeafU(angle, uRepeats);
    const bp = ringPoint(angle, botR, botY);
    const mp = ringPoint(angle, midR, midY);
    const tp = ringPoint(angle, topR, topY);
    botRing.push({ p: bp, u, v: leafV(botY) });
    midRing.push({ p: mp, u, v: leafV(midY) });
    topRing.push({ p: tp, u, v: leafV(topY) });
  }
  for (let j = 0; j < SIDES; j++) {
    const b0 = botRing[j], b1 = botRing[j + 1];
    const m0 = midRing[j], m1 = midRing[j + 1];
    const t0 = topRing[j], t1 = topRing[j + 1];
    const midAngle = (angles[j] + angles[j + 1]) * 0.5;
    const n = [Math.cos(midAngle), 0.14, Math.sin(midAngle)];
    const sideLight = 0.94 + hash(tierIndex, j, 131) * 0.14;
    const lowerShade = shadeScale * tierLight * sideLight * 0.90;
    const upperShade = shadeScale * tierLight * sideLight * 1.0;
    addQuad(
      0,
      [b0.p, m0.p, m1.p, b1.p],
      [[b0.u, b0.v], [m0.u, m0.v], [m1.u, m1.v], [b1.u, b1.v]],
      n,
      lowerShade
    );
    addQuad(
      0,
      [m0.p, t0.p, t1.p, m1.p],
      [[m0.u, m0.v], [t0.u, t0.v], [t1.u, t1.v], [m1.u, m1.v]],
      n,
      upperShade
    );
  }
  if (addUnderside) {
    const innerR = Math.max(0.5, tier.r0 * 0.2);
    const innerY = botY + 0.9;
    const planarUv = p => [(p[0] - CENTER) / TEX_TILE, (p[2] - CENTER) / TEX_TILE];
    for (let j = 0; j < SIDES; j++) {
      const b0 = botRing[j], b1 = botRing[j + 1];
      const i0 = ringPoint(angles[j], innerR, innerY);
      const i1 = ringPoint(angles[j + 1], innerR, innerY);
      addQuad(
        0,
        [b0.p, i0, i1, b1.p],
        [planarUv(b0.p), planarUv(i0), planarUv(i1), planarUv(b1.p)],
        [0, -1, 0],
        0.65 * tierLight
      );
    }
  }
  if (addFringe) {
    const step = (Math.PI * 2) / SIDES;
    for (let j = 0; j < SIDES; j++) {
      const b0 = botRing[j], b1 = botRing[j + 1];
      const midAngle = (angles[j] + angles[j + 1]) * 0.5;
      const tipLen = 0.45 + hash(tierIndex, j, 71) * 0.55;
      const tipR = botR * (1.02 + hash(tierIndex, j, 93) * 0.03);
      const tipAngleL = midAngle - step * 0.34;
      const tipAngleR = midAngle + step * 0.34;
      const tipY = botY - tipLen;
      const a0 = ringPoint(tipAngleL, tipR, tipY);
      const a1 = ringPoint(tipAngleR, tipR, tipY);
      addQuad(
        0,
        [b0.p, b1.p, a1, a0],
        [
          [shellLeafU(angles[j], uRepeats), leafV(botY)],
          [shellLeafU(angles[j + 1], uRepeats), leafV(botY)],
          [shellLeafU(tipAngleR, uRepeats), leafV(tipY)],
          [shellLeafU(tipAngleL, uRepeats), leafV(tipY)]
        ],
        [Math.cos(midAngle), -0.25, Math.sin(midAngle)],
        shadeScale * tierLight * (0.86 + hash(tierIndex, j, 151) * 0.22)
      );
    }
  }
}

// Each tier is made of an outer jagged shell plus two offset inner shells so the silhouette and cutout holes show
// layered foliage instead of one flat, stretched surface.
TIERS.forEach((tier, tierIndex) => {
  buildTierShell(tierIndex, tier, 1.0, 0.0, 0.0, 1.0, true, true, tierIndex * 10);
  buildTierShell(tierIndex, tier, 0.82, Math.PI / SIDES, -0.28, 0.88, false, false, tierIndex * 10 + 5);
  buildTierShell(tierIndex, tier, 0.64, 0.0, -0.52, 0.76, false, false, tierIndex * 10 + 9);
});

// Minimal PNG codec for tinting the grayscale 26.4 leaf texture. The 1.7.10 renderer has no biome colour pass.
function decodePng(file) {
  const b = fs.readFileSync(file);
  let pos = 8, w = 0, h = 0, bitDepth = 0, colorType = 0;
  const idat = [];
  let palette = null, transparency = null;
  while (pos < b.length) {
    const len = b.readUInt32BE(pos);
    const type = b.toString('ascii', pos + 4, pos + 8);
    const data = b.subarray(pos + 8, pos + 8 + len);
    if (type === 'IHDR') {
      w = data.readUInt32BE(0);
      h = data.readUInt32BE(4);
      bitDepth = data[8];
      colorType = data[9];
    } else if (type === 'PLTE') palette = data;
    else if (type === 'tRNS') transparency = data;
    else if (type === 'IDAT') idat.push(data);
    else if (type === 'IEND') break;
    pos += 12 + len;
  }
  const channels = colorType === 6 ? 4 : colorType === 2 ? 3 : colorType === 1 ? 2 : 1;
  const indexed = colorType === 3;
  if ((!indexed && bitDepth !== 8) || (indexed && ![1, 2, 4, 8].includes(bitDepth))) {
    throw new Error(`Unsupported PNG ${file}: depth ${bitDepth}, type ${colorType}`);
  }
  const raw = zlib.inflateSync(Buffer.concat(idat));
  const bitsPerPixel = indexed ? bitDepth : channels * 8;
  const stride = Math.ceil((w * bitsPerPixel) / 8);
  const bpp = Math.max(1, Math.ceil(bitsPerPixel / 8));
  const rgba = new Uint8Array(w * h * 4);
  let prev = new Uint8Array(stride);
  for (let y = 0; y < h; y++) {
    const filter = raw[y * (stride + 1)];
    const line = raw.subarray(y * (stride + 1) + 1, (y + 1) * (stride + 1));
    const cur = new Uint8Array(stride);
    for (let i = 0; i < stride; i++) {
      const a = i >= bpp ? cur[i - bpp] : 0;
      const bb = prev[i];
      const c = i >= bpp ? prev[i - bpp] : 0;
      let val = line[i];
      if (filter === 1) val += a;
      else if (filter === 2) val += bb;
      else if (filter === 3) val += (a + bb) >> 1;
      else if (filter === 4) {
        const p = a + bb - c;
        const pa = Math.abs(p - a), pb = Math.abs(p - bb), pc = Math.abs(p - c);
        val += pa <= pb && pa <= pc ? a : pb <= pc ? bb : c;
      }
      cur[i] = val & 255;
    }
    for (let x = 0; x < w; x++) {
      const o = (y * w + x) * 4;
      if (indexed) {
        let idx;
        if (bitDepth === 8) idx = cur[x];
        else {
          const perByte = 8 / bitDepth;
          const byte = cur[Math.floor(x / perByte)];
          idx = (byte >> (8 - bitDepth * ((x % perByte) + 1))) & ((1 << bitDepth) - 1);
        }
        const p = idx * 3;
        if (palette && p + 2 < palette.length) {
          rgba[o] = palette[p]; rgba[o + 1] = palette[p + 1]; rgba[o + 2] = palette[p + 2];
        }
        rgba[o + 3] = transparency && idx < transparency.length ? transparency[idx] : 255;
      } else if (colorType === 0) {
        const s = x;
        const g = cur[s];
        const transparent =
          transparency && transparency.length >= 2 && g === ((transparency[0] << 8) | transparency[1]);
        rgba[o] = rgba[o + 1] = rgba[o + 2] = g;
        rgba[o + 3] = transparent ? 0 : 255;
      } else if (colorType === 2) {
        const s = x * 3;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2];
        const transparent =
          transparency &&
          transparency.length >= 6 &&
          cur[s] === transparency[1] &&
          cur[s + 1] === transparency[3] &&
          cur[s + 2] === transparency[5];
        rgba[o + 3] = transparent ? 0 : 255;
      } else {
        const s = x * channels;
        if (channels === 4) {
          rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = cur[s + 3];
        } else {
          rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s];
          rgba[o + 3] = channels === 2 ? cur[s + 1] : 255;
        }
      }
    }
    prev = cur;
  }
  return { w, h, rgba };
}

const crcTable = (() => {
  const table = new Int32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    table[n] = c;
  }
  return table;
})();
function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) c = crcTable[(c ^ buf[i]) & 255] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}
function chunk(type, data) {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type, 'ascii'), data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(td));
  return Buffer.concat([len, td, crc]);
}
function encodePng(rgba, w, h) {
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(w, 0);
  ihdr.writeUInt32BE(h, 4);
  ihdr[8] = 8; ihdr[9] = 6; ihdr[10] = 0; ihdr[11] = 0; ihdr[12] = 0;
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

function makeTintedLeaves() {
  const src = decodePng(path.join(mcTextures, 'spruce_leaves.png'));
  // Compose a 4x4 sheet of flipped copies with a varied evergreen palette and brightness so the tiled foliage on the
  // big tree does not read as one flat neon green. Transparency stays a crisp cutout like vanilla spruce leaves.
  const grid = LEAF_GRID;
  const size = src.w * grid;
  const out = new Uint8Array(size * size * 4);
  const palette = [
    [86, 142, 88], // deep shadowed fir
    [94, 152, 94], // dark evergreen
    [104, 162, 100], // base spruce green
    [112, 170, 106], // sunlit green
    [120, 178, 110], // bright tip highlight
    [96, 154, 102], // cool blue-green
    [110, 168, 98] // warm yellow-green
  ];
  const copies = [];
  for (let q = 0; q < grid * grid; q++) {
    const fx = hash(q, 3, 11) > 0.5;
    const fy = hash(q, 7, 23) > 0.5;
    const tint = palette[Math.floor(hash(q, 29, 61) * palette.length) % palette.length];
    // Alternate the source texture orientation so mirrored seams do not line up in straight rows.
    const gain = 0.92 + hash(q, 13, 37) * 0.12;
    const warm = (hash(q, 17, 41) - 0.5) * 8;
    copies.push({
      fx,
      fy,
      gain,
      tint: [tint[0] + warm, tint[1], tint[2] - warm * 0.5]
    });
  }
  for (let q = 0; q < grid * grid; q++) {
    const copy = copies[q];
    const ox = (q % grid) * src.w;
    const oy = Math.floor(q / grid) * src.h;
    for (let y = 0; y < src.h; y++) {
      for (let x = 0; x < src.w; x++) {
        const sx = copy.fx ? src.w - 1 - x : x;
        const sy = copy.fy ? src.h - 1 - y : y;
        const so = (sy * src.w + sx) * 4;
        const doff = ((oy + y) * size + ox + x) * 4;
        const alpha = src.rgba[so + 3];
        if (alpha === 0) {
          out[doff + 3] = 0;
          continue;
        }
        const lum = src.rgba[so];
        // Calm, low-contrast texel shading: the 16px source sprite becomes foliage texture, not static noise.
        const shade = copy.gain * (0.80 + 0.20 * (lum / 154));
        out[doff] = Math.min(255, Math.round(copy.tint[0] * shade));
        out[doff + 1] = Math.min(255, Math.round(copy.tint[1] * shade));
        out[doff + 2] = Math.min(255, Math.round(copy.tint[2] * shade));
        out[doff + 3] = alpha;
      }
    }
  }
  return encodePng(out, size, size);
}

quads.sort((a, b) => a.t - b.t);
// The base tree is only foliage and trunk. Stands and trunk garlands are separate slot-rendered models generated by
// generate_stand_models.mjs and rendered by RenderYuleTree; nothing is baked around the tree base.
const model = {
  name: 'yule_tree',
  bounds: bounds.map(round),
  textures: ['yule_tree_0.png', 'yule_tree_1.png'],
  quads
};

fs.mkdirSync(outModelDir, { recursive: true });
fs.mkdirSync(outTexDir, { recursive: true });
fs.writeFileSync(path.join(outModelDir, 'yule_tree.json'), JSON.stringify(model));
fs.writeFileSync(path.join(outTexDir, 'yule_tree_0.png'), makeTintedLeaves());

// Build the tall tiled spruce log strip (16 x 16*TRUNK_TEX_TILES) mapped once over the whole trunk.
const logSprite = decodePng(path.join(mcTextures, 'spruce_log.png'));
const trunkH = logSprite.h * TRUNK_TEX_TILES;
const trunkStrip = new Uint8Array(logSprite.w * trunkH * 4);
for (let tile = 0; tile < TRUNK_TEX_TILES; tile++) {
  // Alternate mirrored rows/columns between tiles so the repeated bark does not line up in a visible grid.
  const flipX = tile % 2 === 1;
  const flipY = tile % 3 === 1;
  for (let y = 0; y < logSprite.h; y++) {
    for (let x = 0; x < logSprite.w; x++) {
      const sx = flipX ? logSprite.w - 1 - x : x;
      const sy = flipY ? logSprite.h - 1 - y : y;
      const so = (sy * logSprite.w + sx) * 4;
      const doff = ((tile * logSprite.h + y) * logSprite.w + x) * 4;
      trunkStrip[doff] = logSprite.rgba[so];
      trunkStrip[doff + 1] = logSprite.rgba[so + 1];
      trunkStrip[doff + 2] = logSprite.rgba[so + 2];
      trunkStrip[doff + 3] = logSprite.rgba[so + 3];
    }
  }
}
fs.writeFileSync(path.join(outTexDir, 'yule_tree_1.png'), encodePng(trunkStrip, logSprite.w, trunkH));
// Stand texture slots reused by generate_stand_models.mjs: red wool, gold block, snow and green wool.
fs.copyFileSync(path.join(mcTextures, 'red_wool.png'), path.join(outTexDir, 'yule_tree_2.png'));
fs.copyFileSync(path.join(mcTextures, 'gold_block.png'), path.join(outTexDir, 'yule_tree_3.png'));
fs.copyFileSync(path.join(mcTextures, 'snow.png'), path.join(outTexDir, 'yule_tree_4.png'));
fs.copyFileSync(path.join(mcTextures, 'green_wool.png'), path.join(outTexDir, 'yule_tree_5.png'));
// Stand leg/top wood slot for the simple low-level stands.
fs.copyFileSync(path.join(mcTextures, 'oak_planks.png'), path.join(outTexDir, 'yule_tree_6.png'));
console.log(`yule_tree base: ${quads.length} quads, bounds ${model.bounds.map(v => v.toFixed(2)).join(', ')}`);
