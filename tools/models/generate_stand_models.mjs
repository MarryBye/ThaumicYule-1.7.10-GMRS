#!/usr/bin/env node
/*
 * Generates standalone Thaum-Yolka stand models: yule_stand_<variant>_<stage>.json for 12 stand variants and 9 tree
 * stages, plus custom 32x32 stand textures (yule_stand_tex_<material>.png) generated entirely in this script.
 * Stands are never baked into the tree model; RenderYuleTree draws the model chosen in the tree's stand slot in the
 * same scaled model space as the trunk, so each stage keeps the low step-on height and radius used by collision.
 * Run from the mod repository root: node tools/models/generate_stand_models.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');

// Keep in sync with TileEntityYuleTree.TREE_HEIGHTS (blocks). Stand models live in the tree's 32px model space.
const TREE_HEIGHTS = [2.5, 6.0, 10.5, 15.5, 21.5, 28.0, 34.5, 41.0, 48.0];
// Keep in sync with BlockYuleTree.STAND_HEIGHT_BLOCKS.
const STAND_HEIGHT_BLOCKS = [0.25, 0.35, 0.45, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5];

const TEXTURE_SIZE = 32;
const TEX = (name) => `yule_stand_tex_${name}.png`;
const WOOD = TEX('wood');

// ---------------------------------------------------------------------------------------------------------------
// PNG helpers
// ---------------------------------------------------------------------------------------------------------------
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
const clamp255 = (v) => Math.max(0, Math.min(255, Math.round(v)));
const mix = (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];
const frac = (v) => v - Math.floor(v);
function hsvHue(h, s, v) {
  const f = (n) => {
    const k = (n + h * 6) % 6;
    return v - v * s * Math.max(0, Math.min(k, 4 - k, 1));
  };
  return [f(5) * 255, f(3) * 255, f(1) * 255];
}
// Periodic wave helper: integer frequencies guarantee every stand texture tiles seamlessly in both directions.
function wave(x, y, kx, ky, phase = 0) {
  return Math.sin(((x / TEXTURE_SIZE) * kx + (y / TEXTURE_SIZE) * ky) * Math.PI * 2 + phase);
}

// ---------------------------------------------------------------------------------------------------------------
// Custom scripted stand textures (32x32, seamless). Each material has a distinct fabric/wood/metal/snow pattern.
// ---------------------------------------------------------------------------------------------------------------
function standPixel(kind, x, y) {
  switch (kind) {
    case 'wood': {
      const plank = Math.floor(y / 8) % 4;
      const grain = 0.5 + 0.5 * wave(x + plank * 3, y, 2, 1) + 0.2 * wave(x, y, 1, 4, 1.3);
      const seam = y % 8 === 0 ? 0.64 : (y % 8 === 1 ? 0.88 : 1.0);
      const edge = (x % 16 === 0) ? 0.78 : 1.0;
      const base = mix([124, 80, 46], [178, 124, 74], Math.max(0, Math.min(1, grain)));
      return base.map((c) => clamp255(c * seam * edge));
    }
    case 'cloth': {
      const weave = ((x + y) & 1) ? 1.03 : 0.95;
      const thread = (x % 8 === 0 || y % 8 === 0) ? 0.9 : 1.0;
      if (y % 16 === 4 && x % 4 === 0) return [208, 174, 94];
      return [226, 214, 190].map((c) => clamp255(c * weave * thread));
    }
    case 'red': {
      const dx = Math.abs((x % 16) - 8), dy = Math.abs((y % 16) - 8);
      const seam = dx + dy > 13 ? 0.62 : dx + dy > 11 ? 0.82 : 1.0;
      const velvet = 0.9 + 0.12 * wave(x, y, 5, 5);
      if (x % 16 === 8 && y % 16 === 8) return [236, 194, 96];
      const base = mix([132, 24, 38], [190, 46, 62], 0.5 + 0.5 * wave(x, y, 4, -4));
      return base.map((c) => clamp255(c * seam * velvet));
    }
    case 'green': {
      const dx = Math.abs((x % 16) - 8), dy = Math.abs((y % 16) - 8);
      const seam = dx + dy > 13 ? 0.6 : dx + dy > 11 ? 0.82 : 1.0;
      const velvet = 0.9 + 0.12 * wave(x, y, 5, 5);
      if (x % 16 === 8 && y % 16 === 8) return [232, 196, 104];
      const base = mix([24, 86, 48], [54, 146, 84], 0.5 + 0.5 * wave(x, y, 4, -4));
      return base.map((c) => clamp255(c * seam * velvet));
    }
    case 'snow': {
      const ruffle = 0.88 + 0.10 * wave(x, y, 1, 2, 1.2) + 0.05 * wave(x, y, 2, 4);
      if (((x + y * 3) % 16) === 0 || ((x * 3 + y) % 16) === 5) return [255, 255, 255];
      return mix([208, 230, 246], [246, 252, 255], ruffle);
    }
    case 'gold': {
      const diamond = (Math.abs((x % 16) - 8) + Math.abs((y % 16) - 8)) % 8;
      const highlight = diamond === 0 ? 1.32 : diamond < 3 ? 1.12 : 0.88;
      const scroll = wave(x, y, 4, 4) * 0.08 + wave(x, y, 3, -3, 0.9) * 0.05;
      return [214, 166, 54].map((c, i) => clamp255((c + [20, 18, 8][i]) * (highlight + scroll)));
    }
    case 'silver': {
      const frost = (Math.abs((x % 8) - 4) + Math.abs((y % 8) - 4));
      const shade = frost === 0 ? 1.24 : frost < 3 ? 1.05 : 0.86;
      return [188, 202, 220].map((c) => clamp255(c * shade + (frost === 0 ? 20 : 0)));
    }
    case 'crimson': {
      if (((x % 8 === 4) && (y % 8 < 4)) || ((y % 8 === 4) && (x % 8 < 4))) return [226, 186, 92];
      const base = mix([96, 18, 34], [150, 32, 52], 0.5 + 0.5 * wave(x, y, 4, 2));
      return base.map((c) => clamp255(c * (0.92 + 0.08 * wave(x, y, 3, -3))));
    }
    case 'emerald': {
      if (((x + y) % 8 === 0) || ((x - y + 32) % 8 === 0)) return [220, 186, 100];
      const base = mix([18, 74, 46], [40, 128, 78], 0.5 + 0.5 * wave(x, y, 3, -4));
      return base;
    }
    case 'prismatic': {
      const hue = frac((x + y) / TEXTURE_SIZE);
      const c = hsvHue(hue, 0.42, 1.0);
      const stripe = (y % 8 < 1) ? 1.1 : 1.0;
      return c.map((v0) => clamp255(v0 * stripe));
    }
    case 'starlight': {
      if (((x * 7 + y * 11) % 32 === 0)) return [255, 242, 190];
      if (((x * 5 + y * 3) % 32 === 6)) return [178, 210, 255];
      const swirl = 0.5 + 0.5 * wave(x, y, 2, 3);
      return mix([24, 28, 74], [54, 50, 128], swirl);
    }
    case 'aurora': {
      const w1 = wave(x, y, 1, 0, 0) * 0.5 + 0.5;
      const w2 = wave(x, y, 1, 1, 0);
      const w3 = wave(x, y, 3, 2, 1.4) * 0.5 + 0.5;
      const base = mix([64, 214, 190], [124, 92, 234], Math.max(0, Math.min(1, w1 * 0.8 + w2 * 0.1 + w3 * 0.1)));
      return mix(base, [238, 228, 255], 0.10 + 0.12 * w3);
    }
    case 'trim_gold': {
      const braid = ((x + y) % 4 === 0 || (x - y + 32) % 4 === 0) ? 1.24 : 0.92;
      return [214, 170, 62].map((c) => clamp255(c * braid));
    }
    case 'trim_silver': {
      const braid = ((x + y) % 4 === 0 || (x - y + 32) % 4 === 0) ? 1.2 : 0.92;
      return [190, 204, 220].map((c) => clamp255(c * braid));
    }
    case 'trim_ivory': {
      const fluff = 0.92 + 0.06 * wave(x, y, 2, 0) + 0.04 * wave(x, y, 0, 2, 0.8);
      return [238, 230, 214].map((c) => clamp255(c * fluff));
    }
    default:
      return [180, 180, 180];
  }
}

function writeStandTextures() {
  const kinds = ['wood', 'cloth', 'red', 'green', 'snow', 'gold', 'silver', 'crimson', 'emerald', 'prismatic',
    'starlight', 'aurora', 'trim_gold', 'trim_silver', 'trim_ivory'];
  for (const kind of kinds) {
    const out = new Uint8Array(TEXTURE_SIZE * TEXTURE_SIZE * 4);
    for (let y = 0; y < TEXTURE_SIZE; y++) {
      for (let x = 0; x < TEXTURE_SIZE; x++) {
        const c = standPixel(kind, x, y);
        const o = (y * TEXTURE_SIZE + x) * 4;
        out[o] = clamp255(c[0]);
        out[o + 1] = clamp255(c[1]);
        out[o + 2] = clamp255(c[2]);
        out[o + 3] = 255;
      }
    }
    fs.writeFileSync(path.join(texDir, TEX(kind)), encodePng(out, TEXTURE_SIZE, TEXTURE_SIZE));
  }
}

// Keep the texture files listed above in sync with the model builder below.
const VARIANTS = {
  wood: { kind: 'wood' },
  cloth: { kind: 'cloth' },
  red: { kind: 'skirt', primary: 'red', secondary: 'green', band: 'trim_ivory', accent: 'trim_gold', rim: 'trim_gold', ruffle: true },
  green: { kind: 'skirt', primary: 'green', secondary: 'red', band: 'trim_gold', accent: 'trim_ivory', rim: 'trim_gold', ruffle: true },
  snow: { kind: 'skirt', primary: 'snow', secondary: 'cloth', band: 'red', accent: 'trim_gold', rim: 'trim_gold', ruffle: false },
  gold: { kind: 'skirt', primary: 'gold', secondary: 'crimson', band: 'trim_ivory', accent: 'trim_silver', rim: 'trim_ivory', ruffle: true },
  silver: { kind: 'skirt', primary: 'silver', secondary: 'starlight', band: 'trim_silver', accent: 'trim_ivory', rim: 'trim_silver', ruffle: true },
  crimson: { kind: 'skirt', primary: 'crimson', secondary: 'gold', band: 'trim_gold', accent: 'trim_ivory', rim: 'trim_gold', ruffle: true },
  emerald: { kind: 'skirt', primary: 'emerald', secondary: 'gold', band: 'trim_silver', accent: 'trim_ivory', rim: 'trim_ivory', ruffle: true },
  prismatic: { kind: 'skirt', primary: 'prismatic', secondary: 'cloth', band: 'trim_gold', accent: 'trim_silver', rim: 'trim_gold', ruffle: true },
  starlight: { kind: 'skirt', primary: 'starlight', secondary: 'prismatic', band: 'trim_silver', accent: 'trim_ivory', rim: 'trim_silver', ruffle: true },
  aurora: { kind: 'skirt', primary: 'aurora', secondary: 'starlight', band: 'trim_silver', accent: 'trim_ivory', rim: 'trim_gold', ruffle: true }
};

// ---------------------------------------------------------------------------------------------------------------
// Model builder
// ---------------------------------------------------------------------------------------------------------------
function round(v) {
  return Math.round(v * 10000) / 10000;
}

function makeBuilder() {
  const textures = [];
  const texIndex = new Map();
  const quads = [];
  const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];

  function textureIndex(file) {
    if (!fs.existsSync(path.join(texDir, file))) throw new Error('Missing stand texture: ' + file);
    if (texIndex.has(file)) return texIndex.get(file);
    const index = textures.length;
    textures.push(file);
    texIndex.set(file, index);
    return index;
  }

  function extendBounds(vertices) {
    for (const p of vertices) {
      for (let i = 0; i < 3; i++) {
        bounds[i] = Math.min(bounds[i], p[i]);
        bounds[3 + i] = Math.max(bounds[3 + i], p[i]);
      }
    }
  }

  function addQuad(texture, vertices, uvs, shade) {
    const t = textureIndex(texture);
    const v = vertices.map(p => p.map(round));
    extendBounds(v);
    quads.push({ t, v, uv: uvs.map(uv => [round(uv[0]), round(uv[1])]), s: shade });
  }

  return { textures, quads, bounds, addQuad };
}

function ringPoint(angle, radius, y) {
  return [8.0 + Math.cos(angle) * radius, y, 8.0 + Math.sin(angle) * radius];
}

function getStandHeightPx(stage) {
  return (STAND_HEIGHT_BLOCKS[stage] * 32.0) / TREE_HEIGHTS[stage];
}

function getStandOuterRadius(stage) {
  return 3.0 + stage * 0.125;
}

function addBox(builder, texture, x0, y0, z0, x1, y1, z1, tileSize) {
  const w = Math.abs(x1 - x0) / tileSize;
  const h = Math.abs(y1 - y0) / tileSize;
  const d = Math.abs(z1 - z0) / tileSize;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  builder.addQuad(texture, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), 0.82);
  builder.addQuad(texture, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), 0.82);
  builder.addQuad(texture, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), 0.74);
  builder.addQuad(texture, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), 0.74);
  builder.addQuad(texture, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), 1.0);
  builder.addQuad(texture, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), 0.55);
}

function addWoodLegs(builder, stage, height, outerR, topFactor) {
  const tileSize = 32.0 / TREE_HEIGHTS[stage];
  const legWorld = 0.055;
  const legThick = Math.max(0.2, legWorld * tileSize);
  const legTop = height * topFactor;
  const spread = outerR * 0.62;
  for (const sx of [-1, 1]) {
    for (const sz of [-1, 1]) {
      const cx = 8.0 + sx * spread;
      const cz = 8.0 + sz * spread;
      addBox(
        builder,
        WOOD,
        cx - legThick * 0.5,
        0.0,
        cz - legThick * 0.5,
        cx + legThick * 0.5,
        legTop,
        cz + legThick * 0.5,
        tileSize
      );
    }
  }
}

function addWoodTop(builder, stage, height, outerR, topFactor) {
  const tileSize = 32.0 / TREE_HEIGHTS[stage];
  const half = outerR * 0.78;
  addBox(builder, WOOD, 8.0 - half, height * topFactor, 8.0 - half, 8.0 + half, height, 8.0 + half, tileSize);
}

function allocateLayers(layers, baseY, totalHeight) {
  const totalW = layers.reduce((sum, layer) => sum + layer.w, 0);
  let y = baseY;
  return layers.map(layer => {
    const y1 = y + (totalHeight * layer.w) / totalW;
    const ring = { tex: TEX(layer.tex), y0: y, y1, r0: layer.r0, r1: layer.r1 };
    y = y1;
    return ring;
  });
}

function buildClothRings(stage) {
  const outerR = getStandOuterRadius(stage);
  const height = getStandHeightPx(stage);
  const baseY = height * 0.36;
  const usable = height - baseY;
  const layers = [
    { tex: 'cloth', r0: outerR * 0.95, r1: outerR * 0.55, w: 0.62 },
    { tex: 'trim_gold', r0: outerR * 0.55, r1: 0.72, w: 0.38 }
  ];
  return allocateLayers(layers, baseY, usable);
}

function buildSkirtRings(stage, palette) {
  const outerR = getStandOuterRadius(stage);
  const height = getStandHeightPx(stage);
  const layers = [];
  if (palette.ruffle && stage >= 4) {
    layers.push({ tex: 'snow', r0: outerR + 0.22, r1: outerR, w: 0.22 });
  }
  layers.push({ tex: palette.rim, r0: outerR, r1: outerR - 0.18, w: 0.22 });
  const skirtR = outerR - 0.18;
  const skirtTopR = outerR * 0.54;
  layers.push({ tex: palette.primary, r0: skirtR, r1: skirtTopR, w: 0.32 });
  let nextR = skirtTopR;
  const secondaryR = nextR * 0.82;
  layers.push({ tex: palette.secondary, r0: nextR, r1: secondaryR, w: 0.12 });
  nextR = secondaryR;
  const accentR = nextR * 0.93;
  layers.push({ tex: palette.accent, r0: nextR, r1: accentR, w: 0.05 });
  nextR = accentR;
  const bandR = nextR * 0.86;
  layers.push({ tex: palette.band, r0: nextR, r1: bandR, w: 0.14 });
  layers.push({ tex: palette.rim, r0: bandR, r1: 0.72, w: 0.12 });
  return allocateLayers(layers, 0.0, height);
}

function addStandRings(builder, stage, rings) {
  if (!rings || rings.length === 0) return;
  const sides = 24;
  const step = (Math.PI * 2) / sides;
  const tileSize = 32.0 / TREE_HEIGHTS[stage];
  let slant = 0.0;
  for (const ring of rings) {
    if (ring.r0 <= ring.r1) throw new Error('Stand rings must taper upwards');
    const ringSlant = Math.hypot(ring.y1 - ring.y0, ring.r0 - ring.r1);
    const v0 = slant / tileSize;
    const v1 = (slant + ringSlant) / tileSize;
    slant += ringSlant;
    const repeats = Math.max(1, Math.round((Math.PI * 2 * ((ring.r0 + ring.r1) * 0.5)) / tileSize));
    for (let j = 0; j < sides; j++) {
      const a0 = step * j + Math.PI / sides;
      const a1 = step * (j + 1) + Math.PI / sides;
      const p00 = ringPoint(a0, ring.r0, ring.y0);
      const p10 = ringPoint(a1, ring.r0, ring.y0);
      const p11 = ringPoint(a1, ring.r1, ring.y1);
      const p01 = ringPoint(a0, ring.r1, ring.y1);
      const mid = (a0 + a1) * 0.5;
      const u0 = (j / sides) * repeats;
      const u1 = ((j + 1) / sides) * repeats;
      const sideShade = 0.82 + 0.18 * Math.max(0, Math.cos(mid + 0.6));
      builder.addQuad(
        ring.tex,
        [p00, p10, p11, p01],
        [[u0, v0], [u1, v0], [u1, v1], [u0, v1]],
        round(sideShade)
      );
    }
  }
}

function buildStand(variantId, stage) {
  const def = VARIANTS[variantId];
  const builder = makeBuilder();
  const height = getStandHeightPx(stage);
  const outerR = getStandOuterRadius(stage);
  if (def.kind === 'wood') {
    addWoodLegs(builder, stage, height, outerR, 0.72);
    addWoodTop(builder, stage, height, outerR, 0.72);
  } else if (def.kind === 'cloth') {
    addWoodLegs(builder, stage, height, outerR, 0.58);
    addStandRings(builder, stage, buildClothRings(stage));
  } else {
    addStandRings(builder, stage, buildSkirtRings(stage, def));
  }
  builder.quads.sort((a, b) => a.t - b.t);
  return {
    name: 'yule_stand_' + variantId + '_' + stage,
    bounds: builder.bounds.map(round),
    textures: builder.textures,
    quads: builder.quads
  };
}

writeStandTextures();
fs.mkdirSync(modelDir, { recursive: true });
let generated = 0;
const variantIds = Object.keys(VARIANTS);
for (const variantId of variantIds) {
  for (let stage = 0; stage <= 8; stage++) {
    const model = buildStand(variantId, stage);
    fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
    generated++;
  }
}
console.log(`Generated ${generated} standalone stand models and 15 custom 32x32 stand textures.`);
