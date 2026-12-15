#!/usr/bin/env node
/*
 * Generates the stage-specific baked Thaum-Yolka models: yule_tree_stage_0.json .. yule_tree_stage_8.json.
 * Each stage combines the base foliage/trunk model with its own stand (from a simple wooden 4-leg stand at level 0
 * to the rich layered red/green/gold/snow stand at level 8), a small ring of festive trinkets on the stand and, from
 * stage 4, spiral tinsel wrapped around the exposed trunk. No ornaments are baked onto the branches. The fallback
 * yule_tree.json model used for the inventory item is the fully decorated stage 8 variant.
 * Run after generate_tree.mjs, generate_ornament_assets.mjs and generate_cozy_decor.mjs.
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');

const RED = 'yule_tree_2.png';
const GOLD = 'yule_tree_3.png';
const SNOW = 'yule_tree_4.png';
const GREEN = 'yule_tree_5.png';
const WOOD = 'yule_tree_6.png';

// Keep in sync with TileEntityYuleTree.TREE_HEIGHTS (blocks). Stage models are scaled to this height.
const TREE_HEIGHTS = [2.5, 6.0, 10.5, 15.5, 21.5, 28.0, 34.5, 41.0, 48.0];
// Stand world height per tree stage: low enough to step onto, growing from a simple low stool to a half-block stand.
// Keep in sync with BlockYuleTree.STAND_HEIGHT_BLOCKS.
const STAND_HEIGHT_BLOCKS = [0.25, 0.35, 0.45, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5];

const TINSEL_COLORS = ['gold', 'silver', 'red', 'green', 'blue'];

// Small existing models placed on the stand around the trunk base. They are baked into the stage model.
const BASE_MODELS = [
  'yule_present',
  'yule_present_red',
  'yule_present_green',
  'yule_present_blue',
  'yule_bauble_red',
  'yule_bauble_gold',
  'yule_bauble_blue',
  'yule_bauble_green',
  'yule_gumdrop_red',
  'yule_gumdrop_green',
  'yule_gumdrop_blue',
  'yule_candy_cane'
];

function round(v) {
  return Math.round(v * 10000) / 10000;
}

function hash(a, b, c = 0) {
  let x = Math.imul(a * 374761393 + b * 668265263 + c * 2147483647, 1274126177);
  x = (x ^ (x >>> 13)) >>> 0;
  x = Math.imul(x, 1103515245) >>> 0;
  return ((x ^ (x >>> 16)) >>> 0) / 4294967295;
}

const modelCache = new Map();
function loadModel(name) {
  if (!modelCache.has(name)) {
    modelCache.set(name, JSON.parse(fs.readFileSync(path.join(modelDir, name + '.json'), 'utf8')));
  }
  return modelCache.get(name);
}

function makeBuilder() {
  const textures = [];
  const texIndex = new Map();
  const quads = [];
  const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];

  function textureIndex(file) {
    if (!fs.existsSync(path.join(texDir, file))) throw new Error('Missing tree texture: ' + file);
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

  function addTransformedModel(model, transform) {
    const localTex = model.textures.map(textureIndex);
    for (const q of model.quads) {
      const v = q.v.map(p => transform(p).map(round));
      extendBounds(v);
      quads.push({ t: localTex[q.t], v, uv: q.uv, s: q.s });
    }
  }

  function appendBaseModel(model) {
    const localTex = model.textures.map(textureIndex);
    for (const q of model.quads) {
      const v = q.v.map(p => p.map(round));
      extendBounds(v);
      quads.push({ t: localTex[q.t], v, uv: q.uv, s: q.s });
    }
  }

  return { textures, quads, bounds, addQuad, addTransformedModel, appendBaseModel };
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

// Simple wooden four-leg stand for stages 0-1 (stage 1 also gets a cloth-covered top skirt above the legs).
function addWoodLegs(builder, stage, height, outerR) {
  const tileSize = 32.0 / TREE_HEIGHTS[stage];
  const legWorld = 0.055;
  const legThick = Math.max(0.2, legWorld * tileSize);
  const legTop = stage === 0 ? height * 0.74 : height * 0.62;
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
  if (stage === 0) {
    const half = outerR * 0.68;
    addBox(
      builder,
      WOOD,
      8.0 - half,
      height * 0.74,
      8.0 - half,
      8.0 + half,
      height,
      8.0 + half,
      tileSize
    );
  }
}

// Stage-dependent low stand. Stage 0: simple wooden top with four legs. Stage 1: wooden legs with a cloth top and
// gold rim. Stages 2+: widening ring skirt gaining a middle band (stage 3), outer snow ruffle (stage 4), a
// contrasting second skirt layer (stage 6) and a thin accent trim (stage 7+).
function buildStandRings(stage) {
  const outerR = getStandOuterRadius(stage);
  const height = getStandHeightPx(stage);
  const primary = stage % 2 === 0 ? RED : GREEN;
  const secondary = primary === RED ? GREEN : RED;
  const bandTex = stage % 2 === 0 ? SNOW : GOLD;
  const layers = [];
  let baseY = 0.0;
  if (stage === 0) {
    return [];
  }
  if (stage === 1) {
    baseY = height * 0.34;
    const usable = height - baseY;
    layers.push({ tex: primary, r0: outerR, r1: outerR * 0.56, w: 0.62 });
    layers.push({ tex: GOLD, r0: outerR * 0.56, r1: 0.72, w: 0.38 });
    return allocateLayers(layers, baseY, usable);
  }
  if (stage >= 4) {
    layers.push({ tex: SNOW, r0: outerR + 0.22, r1: outerR, w: 0.22 });
  }
  layers.push({ tex: GOLD, r0: outerR, r1: outerR - 0.18, w: 0.22 });
  const skirtR = outerR - 0.18;
  const skirtTopR = outerR * 0.54;
  layers.push({ tex: primary, r0: skirtR, r1: skirtTopR, w: stage >= 2 ? 0.32 : 0.52 });
  if (stage >= 3) {
    let nextR = skirtTopR;
    if (stage >= 6) {
      const secondaryR = nextR * 0.82;
      layers.push({ tex: secondary, r0: nextR, r1: secondaryR, w: 0.12 });
      nextR = secondaryR;
    }
    if (stage >= 7) {
      const accentR = nextR * 0.93;
      layers.push({ tex: stage % 2 === 0 ? GOLD : SNOW, r0: nextR, r1: accentR, w: 0.05 });
      nextR = accentR;
    }
    const bandR = nextR * 0.86;
    layers.push({ tex: bandTex, r0: nextR, r1: bandR, w: 0.14 });
    layers.push({ tex: GOLD, r0: bandR, r1: 0.72, w: 0.12 });
  } else {
    layers.push({ tex: GOLD, r0: skirtTopR, r1: 0.72, w: 0.16 });
  }
  return allocateLayers(layers, 0.0, height);
}

function allocateLayers(layers, baseY, totalHeight) {
  const totalW = layers.reduce((sum, layer) => sum + layer.w, 0);
  let y = baseY;
  return layers.map(layer => {
    const y1 = y + (totalHeight * layer.w) / totalW;
    const ring = { tex: layer.tex, y0: y, y1, r0: layer.r0, r1: layer.r1 };
    y = y1;
    return ring;
  });
}

function standSurfaceY(rings, radius, stage) {
  if (stage === 0) {
    return getStandHeightPx(0);
  }
  let y = 0.0;
  for (const ring of rings) {
    const lo = Math.min(ring.r0, ring.r1);
    const hi = Math.max(ring.r0, ring.r1);
    if (radius < lo || radius > hi) continue;
    const t = (ring.r0 - radius) / (ring.r0 - ring.r1);
    y = Math.max(y, ring.y0 + (ring.y1 - ring.y0) * t);
  }
  return y;
}

function addStand(builder, stage, rings) {
  if (stage === 0) {
    return;
  }
  const sides = 12;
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

// Thin crossed-ribbon tinsel strand segments using the existing generated tinsel textures.
function addTinselSegment(builder, color, ax, ay, az, bx, by, bz, halfWidth) {
  const tx = bx - ax;
  const ty = by - ay;
  const tz = bz - az;
  const length = Math.hypot(tx, ty, tz);
  if (length < 1e-4) return;
  const dx = tx / length;
  const dy = ty / length;
  const dz = tz / length;
  let ux = dz;
  const uy = 0;
  let uz = -dx;
  let ul = Math.hypot(ux, uz);
  if (ul < 1e-4) {
    ux = 1;
    uz = 0;
    ul = 1;
  }
  ux /= ul;
  uz /= ul;
  const vx = dy * uz - dz * uy;
  const vy = dz * ux - dx * uz;
  const vz = dx * uy - dy * ux;
  const vl = Math.hypot(vx, vy, vz) || 1;
  const nx = vx / vl;
  const ny = vy / vl;
  const nz = vz / vl;
  const ext = 0.16;
  const ax2 = ax - dx * length * ext;
  const ay2 = ay - dy * length * ext;
  const az2 = az - dz * length * ext;
  const bx2 = bx + dx * length * ext;
  const by2 = by + dy * length * ext;
  const bz2 = bz + dz * length * ext;
  const vTiles = Math.max(1, Math.round(length / 2.5));
  const tex = 'yule_tinsel_' + color + '_0.png';
  for (const side of [0, 1]) {
    const ox = (side === 0 ? ux : nx) * halfWidth;
    const oy = (side === 0 ? uy : ny) * halfWidth;
    const oz = (side === 0 ? uz : nz) * halfWidth;
    builder.addQuad(
      tex,
      [
        [ax2 - ox, ay2 - oy, az2 - oz],
        [ax2 + ox, ay2 + oy, az2 + oz],
        [bx2 + ox, by2 + oy, bz2 + oz],
        [bx2 - ox, by2 - oy, bz2 - oz]
      ],
      [[0, 0], [1, 0], [1, vTiles], [0, vTiles]],
      side === 0 ? 0.95 : 0.88
    );
  }
}

// Baked tinsel wrapped around the trunk: appears from stage 4, second strand at stage 6, third at stage 8.
function addTrunkTinsel(builder, stage, strand, standHeightPx) {
  const color = TINSEL_COLORS[(strand + stage) % TINSEL_COLORS.length];
  const halfWidth = 0.24 + stage * 0.01;
  const topY = 5.15;
  const bottomY = Math.min(topY - 0.6, standHeightPx * 0.85 + 0.22 + (strand % 2) * 0.3);
  const turns = 2.1 + strand * 0.55 + stage * 0.08;
  const direction = strand % 2 === 0 ? 1 : -1;
  const phase = strand * 2.1 + stage * 0.4;
  const steps = 20 + stage * 2;
  let prev = null;
  for (let i = 0; i <= steps; i++) {
    const t = i / steps;
    const envelope = Math.sin(Math.PI * t);
    const y = bottomY + (topY - bottomY) * t + Math.sin(t * Math.PI * 4 + phase) * 0.14 * envelope;
    const angle = phase + direction * t * Math.PI * 2 * turns;
    const radius = 1.05 + 0.12 * Math.sin(Math.PI * t) + strand * 0.12;
    const point = [8.0 + Math.cos(angle) * radius, y, 8.0 + Math.sin(angle) * radius];
    if (prev != null) {
      addTinselSegment(builder, color, prev[0], prev[1], prev[2], point[0], point[1], point[2], halfWidth);
    }
    prev = point;
  }
}

function addBaseTrinkets(builder, stage, rings) {
  const count = stage === 0 ? 0 : stage === 1 ? 1 : Math.min(16, 1 + (stage - 1) * 2);
  const outerR = getStandOuterRadius(stage);
  const minR = 1.35;
  const maxR = stage === 0 ? outerR * 0.4 : outerR - 0.4;
  // Smaller trinkets so they decorate the low stand without looking huge.
  const targetHeight = (1.0 + stage * 0.045) * 0.58;
  for (let i = 0; i < count; i++) {
    const modelName = BASE_MODELS[(i * 5 + stage * 3) % BASE_MODELS.length];
    const model = loadModel(modelName);
    const src = model.bounds;
    const cx = (src[0] + src[3]) * 0.5;
    const cy = (src[1] + src[4]) * 0.5;
    const cz = (src[2] + src[5]) * 0.5;
    const srcH = Math.max(0.001, src[4] - src[1]);
    const sizeJitter = 0.86 + hash(stage, i, 43) * 0.34;
    const scale = (targetHeight * sizeJitter) / srcH;
    const angle = i * 2.39996323 + stage * 0.83 + hash(stage, i, 17) * 0.4;
    const spread = Math.sqrt((i + 0.45) / count);
    const r = minR + (maxR - minR) * spread;
    const px = 8.0 + Math.cos(angle) * r;
    const pz = 8.0 + Math.sin(angle) * r;
    const py = standSurfaceY(rings, r, stage) + (hash(stage, i, 53) - 0.5) * 0.04;
    const yaw = hash(stage, i, 67) * Math.PI * 2.0;
    const cosY = Math.cos(yaw);
    const sinY = Math.sin(yaw);
    builder.addTransformedModel(model, p => {
      const lx = (p[0] - cx) * scale;
      const ly = (p[1] - src[1]) * scale;
      const lz = (p[2] - cz) * scale;
      return [px + lx * cosY + lz * sinY, py + ly, pz - lx * sinY + lz * cosY];
    });
  }
}

const baseModel = loadModel('yule_tree');

for (let stage = 0; stage <= 8; stage++) {
  const builder = makeBuilder();
  builder.appendBaseModel(baseModel);
  const heightPx = getStandHeightPx(stage);
  const outerR = getStandOuterRadius(stage);
  if (stage <= 1) addWoodLegs(builder, stage, heightPx, outerR);
  const rings = buildStandRings(stage);
  addStand(builder, stage, rings);
  addBaseTrinkets(builder, stage, rings);
  if (stage >= 4) {
    const trunkStrands = 1 + (stage >= 6 ? 1 : 0) + (stage >= 8 ? 1 : 0);
    for (let s = 0; s < trunkStrands; s++) addTrunkTinsel(builder, stage, s, heightPx);
  }

  // Keep the foliage/trunk texture slots 0/1 so paint overrides still target slot 0.
  builder.quads.sort((a, b) => a.t - b.t);
  const out = {
    name: 'yule_tree_stage_' + stage,
    bounds: builder.bounds.map(round),
    textures: builder.textures,
    quads: builder.quads
  };
  fs.writeFileSync(path.join(modelDir, out.name + '.json'), JSON.stringify(out) + '\n');
  console.log(
    `${out.name}: ${out.quads.length} quads, ${out.textures.length} texture(s), bounds ${out.bounds
      .map(v => v.toFixed(2))
      .join(', ')}`
  );
}

// Inventory/hand item model: use the richest stage so the tree item keeps a decorated stand.
fs.copyFileSync(path.join(modelDir, 'yule_tree_stage_8.json'), path.join(modelDir, 'yule_tree.json'));
console.log('yule_tree.json updated from yule_tree_stage_8.json');
