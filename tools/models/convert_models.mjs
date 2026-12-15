#!/usr/bin/env node
/*
 * Converts the downloaded cuboid models into Thaumic Yule's compact baked-quad format.
 * Run from the mod repository root: node tools/models/convert_models.mjs
 *
 * Source models and their licenses are described in tools/models/ATTRIBUTION.md.
 * The generated JSON and copied textures are committed; the build never downloads anything.
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const workspaceRoot = path.resolve(modRoot, '..', '..');
const srcRoot = path.join(scriptDir, 'source');
const outModelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const outTexDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const mc264 = path.join(workspaceRoot, 'docs/MinecraftReference/_src264/assets/minecraft/textures');
const neorism = path.join(workspaceRoot, 'mods/Neorism-1.7.10-GMRS/src/main/resources/assets/neorism/textures/blocks');

const vanillaMap = {
  planks_oak: 'block/oak_planks',
  log_big_oak: 'block/dark_oak_log',
  log_big_oak_top: 'block/dark_oak_log_top',
  planks_big_oak: 'block/dark_oak_planks',
  log_spruce: 'block/spruce_log',
  log_spruce_top: 'block/spruce_log_top',
  planks_spruce: 'block/spruce_planks',
  snow: 'block/snow',
  wool_colored_red: 'block/red_wool',
  wool_colored_white: 'block/white_wool',
  wool_colored_black: 'block/black_wool',
  wool_colored_green: 'block/green_wool',
  wool_colored_silver: 'block/light_gray_wool',
  wool_colored_brown: 'block/brown_wool',
  hardened_clay_stained_red: 'block/red_terracotta',
  torch_on: 'block/torch',
  quartz_block_chiseled: 'block/chiseled_quartz_block',
  quartz_block_side: 'block/quartz_block_side',
  quartz_block_bottom: 'block/quartz_block_bottom',
  glass: 'block/glass',
  coal_block: 'block/coal_block',
  cake_bottom: 'block/cake_bottom',
  comparator_on: 'block/comparator_on',
  gold_block: 'block/gold_block',
  iron_block: 'block/iron_block',
  oak_leaves: 'block/oak_leaves',
  azalea_leaves: 'block/azalea_leaves',
  anvil: 'block/anvil',
  anvil_base: 'block/anvil',
  redstone_block: 'block/redstone_block',
  hardened_clay_stained_white: 'block/white_terracotta',
  hay_block_top: 'block/hay_block_top',
  glowstone: 'block/glowstone'
};

const directTextures = {
  'noel:block/wreath_ribbon': 'noel/tex_wreath_ribbon.png',
  'noel:block/present': 'noel/tex_present.png',
  'noel:block/present_string': 'noel/tex_present_string.png',
  'noel:block/candle': 'noel/tex_candle.png',
  'noel:block/red_stained_ornament': 'noel/tex_red_stained_ornament.png',
  'noel:block/gold_ornament': 'noel/tex_gold_ornament.png',
  'noel:block/blue_stained_ornament': 'noel/tex_blue_stained_ornament.png',
  'noel:block/green_stained_ornament': 'noel/tex_green_stained_ornament.png',
  'noel:block/diamond_ornament': 'noel/tex_diamond_ornament.png',
  'noel:block/emerald_ornament': 'noel/tex_emerald_ornament.png',
  'happyholidays:block/red_christmas_lights': 'happy_holidays/red_christmas_lights.png',
  'happyholidays:block/gold_christmas_lights': 'happy_holidays/gold_christmas_lights.png',
  'happyholidays:block/blue_christmas_lights': 'happy_holidays/blue_christmas_lights.png',
  'happyholidays:block/silver_christmas_lights': 'happy_holidays/silver_christmas_lights.png',
  'happyholidays:block/red_tinsel': 'happy_holidays/red_tinsel.png',
  'happyholidays:block/gold_tinsel': 'happy_holidays/gold_tinsel.png',
  'happyholidays:block/green_tinsel': 'happy_holidays/green_tinsel.png',
  'happyholidays:block/silver_tinsel': 'happy_holidays/silver_tinsel.png',
  'mighty_mail:block/spruce_mail_box': 'mighty_mail/spruce_mail_box.png'
};

// The yule_tree model is generated separately by tools/models/generate_tree.mjs.
const models = [
  { out: 'yule_mailbox', file: 'mighty_mail/mail_box.json', extraTextures: { texture: 'mighty_mail:block/spruce_mail_box' }, bakeScale: 0.8, bakePivot: [8, 0, 8] },
  { out: 'yule_planner', file: 'noel/advent_calendar.json' },
  { out: 'yule_wreath', file: 'noel/wreath.json', bakeTranslate: [0, 0, 5.875] },
  { out: 'yule_stocking', file: 'noel/model_stocking.json', bakeTranslate: [0, -2.55, -7.5], bakeScaleXYZ: [1.2, 1.12, 1.0], bakePivot: [8, 0, 8] },
  { out: 'yule_present', file: 'noel/present.json' },
  { out: 'yule_candle', file: 'noel/candle.json', bakeScaleXYZ: [2.0, 1.6, 2.0], bakePivot: [8, 0, 8] },
  { out: 'yule_candy_cane', file: 'blockmodels/133_candy_cane.json', customTexture: 'blockmodels/133_candy_cane.png', bakeTranslate: [0, 0, -1.915], bakeScaleXYZ: [3.5, 1.6, 1.45], bakePivot: [8, 0, 8] },
  { out: 'yule_gingerbread_house', file: 'blockmodels/141_gingerbreadhouse.json', customTexture: 'blockmodels/141_gingerbreadhouse.png', bakeScaleXYZ: [1.0, 1.25, 1.0], bakePivot: [8, 0, 8] },
  { out: 'yule_fir_candle', file: 'blockmodels/134_fir_branch_with_candle.json', customTexture: 'blockmodels/134_fir_branch_with_candle.png', bakeScaleXYZ: [1.45, 1.5, 0.72], bakePivot: [8, 0, 8] },
  { out: 'yule_sled', file: 'blockmodels/150_sled.json', customTexture: 'blockmodels/150_sled.png', bakeTranslate: [0, 0.1, 0], bakeScaleXYZ: [0.85, 0.9, 0.52], bakePivot: [8, 0, 8] },
  { out: 'yule_snowman', file: 'blockmodels/153_snowman.json', bakeTranslate: [-1.125, 0, 1.125], bakeScale: 0.72, bakePivot: [8, 0, 8] },
  { out: 'yule_snowman_body', file: 'blockmodels/153_snowman.json', bakeTranslate: [-1.125, 0, 1.125], bakeScale: 0.72, bakePivot: [8, 0, 8], skipElements: [27, 28, 29, 30, 31, 32, 33, 34] },
  { out: 'yule_snowman_arm', file: 'blockmodels/153_snowman.json', bakeTranslate: [-1.125, 0, 1.125], bakeScale: 0.72, bakePivot: [8, 0, 8], onlyElements: [27, 28, 29, 30, 31, 32, 33, 34] },
  // Extra world decorations for yule_decor metadata 9..15 (Noel CC0).
  { out: 'yule_mistletoe', file: 'noel/mistletoe_floor.json', bakeTranslate: [0, -0.33, 0] },
  { out: 'yule_gumdrop_red', file: 'noel/red_gumdrop_floor.json', bakeScale: 1.25, bakePivot: [8, 0, 8] },
  { out: 'yule_gumdrop_green', file: 'noel/green_gumdrop_floor.json', bakeScale: 1.25, bakePivot: [8, 0, 8] },
  { out: 'yule_gumdrop_blue', file: 'noel/blue_gumdrop_floor.json', bakeScale: 1.25, bakePivot: [8, 0, 8] },
  { out: 'yule_tea_kettle', file: 'noel/tea_kettle.json', bakeTranslate: [0, 0, -1.135], bakeScale: 1.45, bakePivot: [8, 0, 8] },
  { out: 'yule_lantern', file: 'noel/lamp.json', bakeScale: 1.4, bakePivot: [8, 0, 8] },
  { out: 'yule_mini_spruce', file: 'noel/shrub_tree.json', bakeTranslate: [-1.76, 0, 0], bakeScaleXYZ: [1.2, 1.15, 1.3], bakePivot: [8, 0, 8] },
  // Festive world decorations for yule_decor_festive metadata 0..15 (Happy Holidays MIT).
  { out: 'yule_giant_bauble_red', file: 'happy_holidays/big_red_bauble.json', bakeScale: 1.35, bakePivot: [8, 0, 8] },
  { out: 'yule_giant_bauble_gold', file: 'happy_holidays/big_gold_bauble.json', bakeScale: 1.35, bakePivot: [8, 0, 8] },
  { out: 'yule_giant_bauble_blue', file: 'happy_holidays/big_blue_bauble.json', bakeScale: 1.35, bakePivot: [8, 0, 8] },
  { out: 'yule_giant_bauble_green', file: 'happy_holidays/big_green_bauble.json', bakeScale: 1.35, bakePivot: [8, 0, 8] },
  { out: 'yule_bells_red', file: 'happy_holidays/red_christmas_bells.json', bakeScale: 1.3, bakePivot: [8, 0, 8] },
  { out: 'yule_bells_gold', file: 'happy_holidays/gold_christmas_bells.json', bakeScale: 1.3, bakePivot: [8, 0, 8] },
  { out: 'yule_bells_silver', file: 'happy_holidays/silver_christmas_bells.json', bakeScale: 1.3, bakePivot: [8, 0, 8] },
  { out: 'yule_bells_green', file: 'happy_holidays/green_christmas_bells.json', bakeScale: 1.3, bakePivot: [8, 0, 8] },
  { out: 'yule_nutcracker', file: 'happy_holidays/nutcracker_ornament.json', bakeScaleXYZ: [1.7, 1.0, 1.7], bakePivot: [8, 0, 8] },
  { out: 'yule_nutcracker_body', file: 'happy_holidays/nutcracker_ornament.json', bakeScaleXYZ: [1.7, 1.0, 1.7], bakePivot: [8, 0, 8], skipElements: [5] },
  { out: 'yule_nutcracker_arm', file: 'happy_holidays/nutcracker_ornament.json', bakeScaleXYZ: [1.7, 1.0, 1.7], bakePivot: [8, 0, 8], onlyElements: [5] },
  { out: 'yule_holiday_elf', file: 'happy_holidays/santa_elf_ornament.json', bakeTranslate: [0, 0, 1.25], bakeScale: 1.3, bakePivot: [8, 0, 8] },
  { out: 'yule_milk_and_cookies', file: 'happy_holidays/milk_and_cookies.json', bakeScale: 1.45, bakePivot: [8, 0, 8] },
  { out: 'yule_log_cake', file: 'happy_holidays/log_cake.json', bakeScaleXYZ: [1.05, 1.4, 1.2], bakePivot: [8, 0, 8] },
  { out: 'yule_christmas_ham', file: 'happy_holidays/christmas_ham.json', bakeScaleXYZ: [0.98, 1.15, 0.91], bakePivot: [8, 0, 8] },
  { out: 'yule_christmas_pudding', file: 'happy_holidays/christmas_pudding.json', bakeScale: 1.3, bakePivot: [8, 0, 8] },
  { out: 'yule_gift_station', file: 'happy_holidays/gift_wrapping_station.json', bakeScale: 0.92, bakePivot: [8, 0, 8] },
  { out: 'yule_music_box', file: 'happy_holidays/music_box.json', skipNames: ['bb_main'], bakeTranslate: [-0.88, -3, 0], bakeScaleXYZ: [1.07, 1.45, 0.96], bakePivot: [8, 0, 8] },
  { out: 'yule_music_box_body', file: 'happy_holidays/music_box.json', skipNames: ['bb_main', 'bone1', 'bone2', 'bone3', 'bone4', 'bone5'], bakeTranslate: [-0.88, -3, 0], bakeScaleXYZ: [1.07, 1.45, 0.96], bakePivot: [8, 0, 8] },
  { out: 'yule_music_box_keys', file: 'happy_holidays/music_box.json', onlyNames: ['bone1', 'bone2', 'bone3', 'bone4', 'bone5'], bakeTranslate: [-0.88, -3, 0], bakeScaleXYZ: [1.07, 1.45, 0.96], bakePivot: [8, 0, 8] },
  // Hangable ornaments for the tree GUI: Noel CC0 baubles and Happy Holidays MIT garlands/tinsel.
  { out: 'yule_bauble_red', file: 'noel/ornament_red_floor.json' },
  { out: 'yule_bauble_gold', file: 'noel/ornament_gold_floor.json' },
  { out: 'yule_bauble_blue', file: 'noel/ornament_blue_floor.json' },
  { out: 'yule_bauble_green', file: 'noel/ornament_green_floor.json' },
  { out: 'yule_bauble_ice', file: 'noel/ornament_diamond_floor.json' },
  { out: 'yule_bauble_emerald', file: 'noel/ornament_emerald_floor.json' },
  { out: 'yule_lights_red', file: 'happy_holidays/red_christmas_lights.json' },
  { out: 'yule_lights_gold', file: 'happy_holidays/gold_christmas_lights.json' },
  { out: 'yule_lights_blue', file: 'happy_holidays/blue_christmas_lights.json' },
  { out: 'yule_lights_silver', file: 'happy_holidays/silver_christmas_lights.json' },
  { out: 'yule_lights_green', file: 'happy_holidays/green_christmas_lights.json' },
  { out: 'yule_tinsel_red', file: 'happy_holidays/red_tinsel.json' },
  { out: 'yule_tinsel_gold', file: 'happy_holidays/gold_tinsel.json' },
  { out: 'yule_tinsel_green', file: 'happy_holidays/green_tinsel.json' },
  { out: 'yule_tinsel_silver', file: 'happy_holidays/silver_tinsel.json' },
  { out: 'yule_tinsel_blue', file: 'happy_holidays/blue_tinsel.json' }
];

function pngInfo(file) {
  const b = fs.readFileSync(file);
  if (b.length < 24 || b[0] !== 0x89 || b[1] !== 0x50 || b[2] !== 0x4e || b[3] !== 0x47) return null;
  return { w: b.readUInt32BE(16), h: b.readUInt32BE(20) };
}

function findPngBase(p) {
  for (const candidate of [path.join(mc264, p + '.png'), path.join(neorism, path.basename(p) + '.png')]) {
    if (fs.existsSync(candidate) && pngInfo(candidate)) return candidate;
  }
  return null;
}

function normalizeKey(key) {
  if (!key) return key;
  if (key.startsWith('#')) return normalizeKey(key.substring(1));
  return key.replace(/^minecraft:/, '');
}

function resolveTexture(rawValue, ctx) {
  const key = normalizeKey(rawValue);
  if (!key) return null;
  if (ctx.extra && ctx.extra[key]) {
    const mapped = ctx.extra[key];
    if (mapped.startsWith('file:')) return path.join(srcRoot, mapped.substring(5));
    return resolveTexture(mapped, { ...ctx, extra: null });
  }
  if (directTextures[key]) return path.join(srcRoot, directTextures[key]);
  if (key.startsWith('noel:block/')) {
    const candidate = path.join(srcRoot, 'noel', 'tex_' + key.substring('noel:block/'.length) + '.png');
    if (fs.existsSync(candidate) && pngInfo(candidate)) return candidate;
  }
  if (key.startsWith('happyholidays:block/')) {
    const candidate = path.join(srcRoot, 'happy_holidays', key.substring('happyholidays:block/'.length) + '.png');
    if (fs.existsSync(candidate) && pngInfo(candidate)) return candidate;
  }
  if (ctx.customTexture && ctx.customTextureKeys && ctx.customTextureKeys.includes(key)) {
    return path.join(srcRoot, ctx.customTexture);
  }
  const vanillaKey = key.replace(/^blocks?\//, '');
  const mapped = vanillaMap[vanillaKey];
  if (mapped) {
    const found = findPngBase(mapped);
    if (found) return found;
  }
  const direct = findPngBase('block/' + vanillaKey);
  if (direct) return direct;
  return null;
}

function rotateVec(v, origin, axis, angleDeg) {
  if (!angleDeg) return v;
  const a = (angleDeg * Math.PI) / 180;
  const c = Math.cos(a), s = Math.sin(a);
  let x = v[0] - origin[0], y = v[1] - origin[1], z = v[2] - origin[2];
  if (axis === 'x') {
    const ny = y * c - z * s, nz = y * s + z * c;
    y = ny; z = nz;
  } else if (axis === 'y') {
    const nx = x * c + z * s, nz = -x * s + z * c;
    x = nx; z = nz;
  } else if (axis === 'z') {
    const nx = x * c - y * s, ny = x * s + y * c;
    x = nx; y = ny;
  }
  return [x + origin[0], y + origin[1], z + origin[2]];
}

// For each face: four spatial corners in order top-left, top-right, bottom-right, bottom-left
// as seen from outside the cube, plus the face normal.
function faceCorners(from, to) {
  const [x1, y1, z1] = from, [x2, y2, z2] = to;
  return {
    north: { n: [0, 0, -1], c: [[x2, y2, z1], [x1, y2, z1], [x1, y1, z1], [x2, y1, z1]] },
    south: { n: [0, 0, 1], c: [[x1, y2, z2], [x2, y2, z2], [x2, y1, z2], [x1, y1, z2]] },
    east: { n: [1, 0, 0], c: [[x2, y2, z2], [x2, y2, z1], [x2, y1, z1], [x2, y1, z2]] },
    west: { n: [-1, 0, 0], c: [[x1, y2, z1], [x1, y2, z2], [x1, y1, z2], [x1, y1, z1]] },
    up: { n: [0, 1, 0], c: [[x1, y2, z1], [x2, y2, z1], [x2, y2, z2], [x1, y2, z2]] },
    down: { n: [0, -1, 0], c: [[x1, y1, z2], [x2, y1, z2], [x2, y1, z1], [x1, y1, z1]] }
  };
}

function norm3(v) {
  const l = Math.hypot(v[0], v[1], v[2]) || 1;
  return [v[0] / l, v[1] / l, v[2] / l];
}

function rotateUv(uv, rotation) {
  const [u1, v1, u2, v2] = uv;
  // UV corners clockwise from top-left: TL, TR, BR, BL
  let c = [[u1, v1], [u2, v1], [u2, v2], [u1, v2]];
  const r = ((Math.round((rotation || 0) / 90) % 4) + 4) % 4;
  // Rotate texture clockwise r times: the corner that lands at TL is old BL, TR<-TL, BR<-TR, BL<-BR.
  for (let i = 0; i < r; i++) c = [c[3], c[0], c[1], c[2]];
  return c;
}

function loadWithParent(spec) {
  let raw = JSON.parse(fs.readFileSync(path.join(srcRoot, spec.file), 'utf8'));
  let modelTexMap = { ...(raw.textures || {}) };
  let elements = raw.elements;
  let guard = 0;
  while ((!elements || elements.length === 0) && raw.parent && guard++ < 8) {
    const parentPath = raw.parent.replace(/^[^:]+:/, '');
    const dir = path.dirname(spec.file);
    const candidate = path.join(srcRoot, dir, path.basename(parentPath) + '.json');
    raw = JSON.parse(fs.readFileSync(candidate, 'utf8'));
    modelTexMap = { ...(raw.textures || {}), ...modelTexMap };
    elements = raw.elements;
  }
  return { raw, elements: elements || [], modelTexMap };
}

function convert(spec) {
  const { raw, elements, modelTexMap } = loadWithParent(spec);
  const textures = [];
  const texIndex = new Map();
  const quads = [];
  const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];

  function addTexture(file) {
    if (texIndex.has(file)) return texIndex.get(file);
    const info = pngInfo(file);
    if (!info) throw new Error('Not a PNG: ' + file);
    const index = textures.length;
    textures.push({ file, w: info.w, h: info.h });
    texIndex.set(file, index);
    return index;
  }

  const customKeys = spec.customTexture
    ? Object.keys(modelTexMap).filter(k => {
        const v = normalizeKey(modelTexMap[k]);
        return v.startsWith('advent_calendar/');
      })
    : [];

  const lightDir = norm3([0.35, 0.85, 0.35]);
  function shadeForNormal(normal) {
    const n = norm3(normal);
    const diffuse = Math.max(0, n[0] * lightDir[0] + n[1] * lightDir[1] + n[2] * lightDir[2]);
    const topBoost = Math.max(0, n[1]) * 0.04;
    return Math.max(0, Math.min(1, 0.62 + 0.38 * diffuse + topBoost));
  }

  for (let elementIndex = 0; elementIndex < elements.length; elementIndex++) {
    const element = elements[elementIndex];
    if (!element.from || !element.to) continue;
    if (spec.skipElements && spec.skipElements.includes(elementIndex)) continue;
    if (spec.onlyElements && !spec.onlyElements.includes(elementIndex)) continue;
    if (spec.skipNames && element.name && spec.skipNames.includes(element.name)) continue;
    if (spec.onlyNames && !(element.name && spec.onlyNames.includes(element.name))) continue;
    const faces = faceCorners(element.from, element.to);
    const rotation = element.rotation;
    const origin = rotation && rotation.origin ? rotation.origin : [0, 0, 0];
    const zeroAxes = [];
    for (let axis = 0; axis < 3; axis++) {
      if (Math.abs(element.from[axis] - element.to[axis]) < 1e-6) zeroAxes.push(axis);
    }
    if (zeroAxes.length > 1) continue;
    // A zero-thickness plane exports two coincident faces (front and back); culling is disabled in the renderer, so
    // keep one face only. This removes coplanar duplicate geometry and the resulting Z-fighting.
    let zeroKeepDir = null;
    if (zeroAxes.length === 1) {
      const axis = zeroAxes[0];
      const pair = axis === 0 ? ['west', 'east'] : axis === 1 ? ['down', 'up'] : ['north', 'south'];
      for (const d of pair) {
        const f = element.faces && element.faces[d];
        if (!f || f.texture === undefined) continue;
        const rv = normalizeKey(f.texture);
        const tv = modelTexMap[rv] || rv;
        if (tv !== 'missing') {
          zeroKeepDir = d;
          break;
        }
      }
      if (!zeroKeepDir) zeroKeepDir = pair[0];
    }
    for (const [dir, face] of Object.entries(element.faces || {})) {
      if (!face || face.texture === undefined) continue;
      const fc = faces[dir];
      if (!fc) continue;
      if (zeroAxes.length === 1) {
        const axis = zeroAxes[0];
        const faceAxis = dir === 'east' || dir === 'west' ? 0 : dir === 'up' || dir === 'down' ? 1 : 2;
        if (faceAxis === axis && dir !== zeroKeepDir) continue;
      }
      const rawTex = normalizeKey(face.texture);
      let texValue = modelTexMap[rawTex] || rawTex;
      // Direct keys such as "0" map to values; normalizeKey already stripped '#'.
      if (rawTex in modelTexMap) texValue = modelTexMap[rawTex];
      let file = null;
      if (spec.extraTextures && rawTex in spec.extraTextures) {
        file = resolveTexture(spec.extraTextures[rawTex], { ...spec, extraTextures: null, customTextureKeys: customKeys });
      } else if (customKeys.includes(normalizeKey(texValue)) && spec.customTexture) {
        file = path.join(srcRoot, spec.customTexture);
      } else {
        file = resolveTexture(texValue, { ...spec, customTextureKeys: customKeys });
      }
      if (!file || !pngInfo(file)) {
        // Fall back to the model's downloaded custom texture when there is one.
        if (spec.customTexture) file = path.join(srcRoot, spec.customTexture);
        else {
          if (texValue !== 'missing') console.warn(`  [skip] ${spec.out}: unresolved texture ${rawTex} -> ${texValue}`);
          continue;
        }
      }
      const t = addTexture(file);
      const info = textures[t];
      let uv = face.uv || [0, 0, 16, 16];
      // Minecraft Blockbench JSON UVs are always in a 0..16 space, independent of the texture resolution.
      const uvCorners = rotateUv([uv[0], uv[1], uv[2], uv[3]], face.rotation || 0).map(([u, v]) => [
        Math.max(0, Math.min(1, u / 16)),
        Math.max(0, Math.min(1, v / 16))
      ]);
      let verts = fc.c.map(p => (rotation ? rotateVec(p, origin, rotation.axis, rotation.angle || 0) : p.slice()));
      let normal = fc.n.slice();
      if (rotation) normal = rotateVec(normal, [0, 0, 0], rotation.axis, rotation.angle || 0);
      const tr = spec.bakeTranslate || [0, 0, 0];
      const pivot = spec.bakePivot || [8, 0, 8];
      const sc = spec.bakeScale || 1;
      const sx = spec.bakeScaleXYZ ? spec.bakeScaleXYZ[0] : sc;
      const sy = spec.bakeScaleXYZ ? spec.bakeScaleXYZ[1] : sc;
      const sz = spec.bakeScaleXYZ ? spec.bakeScaleXYZ[2] : sc;
      verts = verts.map(p => {
        let x = p[0] + tr[0], y = p[1] + tr[1], z = p[2] + tr[2];
        x = pivot[0] + (x - pivot[0]) * sx;
        y = pivot[1] + (y - pivot[1]) * sy;
        z = pivot[2] + (z - pivot[2]) * sz;
        return [x, y, z];
      });
      // Cull degenerate quads.
      const area = Math.hypot(
        (verts[1][1] - verts[0][1]) * (verts[3][2] - verts[0][2]) - (verts[1][2] - verts[0][2]) * (verts[3][1] - verts[0][1]),
        (verts[1][2] - verts[0][2]) * (verts[3][0] - verts[0][0]) - (verts[1][0] - verts[0][0]) * (verts[3][2] - verts[0][2]),
        (verts[1][0] - verts[0][0]) * (verts[3][1] - verts[0][1]) - (verts[1][1] - verts[0][1]) * (verts[3][0] - verts[0][0])
      );
      if (area < 1e-7) continue;
      for (const p of verts) {
        for (let i = 0; i < 3; i++) {
          bounds[i] = Math.min(bounds[i], p[i]);
          bounds[3 + i] = Math.max(bounds[3 + i], p[i]);
        }
      }
      // Round tiny float noise to keep JSON compact.
      verts = verts.map(p => p.map(v => Math.round(v * 10000) / 10000));
      const uvFlat = uvCorners.map(([u, v]) => [Math.round(u * 100000) / 100000, Math.round(v * 100000) / 100000]);
      quads.push({ t, v: verts, uv: uvFlat, s: Math.round(shadeForNormal(normal) * 10000) / 10000 });
    }
  }

  // Sort quads by texture so the renderer binds each texture once.
  quads.sort((a, b) => a.t - b.t);
  const out = {
    name: spec.out,
    bounds: bounds.map(v => Math.round(v * 10000) / 10000),
    textures: textures.map((tex, i) => spec.out + '_' + i + '.png'),
    quads
  };
  fs.writeFileSync(path.join(outModelDir, spec.out + '.json'), JSON.stringify(out));
  textures.forEach((tex, i) => {
    fs.copyFileSync(tex.file, path.join(outTexDir, spec.out + '_' + i + '.png'));
  });
  console.log(`${spec.out}: ${quads.length} quads, ${textures.length} texture(s), bounds ${out.bounds.map(v => v.toFixed(2)).join(', ')}`);
}

fs.mkdirSync(outModelDir, { recursive: true });
fs.mkdirSync(outTexDir, { recursive: true });
for (const spec of models) convert(spec);
