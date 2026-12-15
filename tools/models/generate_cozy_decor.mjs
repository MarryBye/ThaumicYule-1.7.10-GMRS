#!/usr/bin/env node
/*
 * Generates the Cozy Holiday decorations (fireplaces, colored stockings and presents, firewood, snow globe and
 * candle cluster) from Mojang 26.4 textures and the existing converted Noel models.
 * Run from the mod repository root: node tools/models/generate_cozy_decor.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const workspaceRoot = path.resolve(modRoot, '..', '..');
const mcBlock = path.join(workspaceRoot, 'docs/MinecraftReference/_src264/assets/minecraft/textures/block');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');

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
  function addQuad(texture, vertices, uvs, preferNormal) {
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
      s: round(shadeForQuad(vertices, preferNormal))
    });
  }
  return { quads, bounds, addQuad };
}

// Box with properly tiled UVs (texture pixel = model pixel, clamped to at least one tile).
function addBox(builder, texture, x0, y0, z0, x1, y1, z1, tile = 16) {
  const { addQuad } = builder;
  const w = Math.abs(x1 - x0) / tile;
  const h = Math.abs(y1 - y0) / tile;
  const d = Math.abs(z1 - z0) / tile;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  addQuad(texture, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), [0, 0, -1]);
  addQuad(texture, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), [0, 0, 1]);
  addQuad(texture, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), [1, 0, 0]);
  addQuad(texture, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), [-1, 0, 0]);
  addQuad(texture, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), [0, 1, 0]);
  addQuad(texture, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), [0, -1, 0]);
}

function addCylinder(builder, texture, cx, cz, radius, y0, y1, sides, uScale = 1, v0 = 0, v1 = 1) {
  for (let j = 0; j < sides; j++) {
    const a0 = (Math.PI * 2 * j) / sides;
    const a1 = (Math.PI * 2 * (j + 1)) / sides;
    const p0 = [cx + Math.cos(a0) * radius, y0, cz + Math.sin(a0) * radius];
    const p1 = [cx + Math.cos(a1) * radius, y0, cz + Math.sin(a1) * radius];
    const p2 = [cx + Math.cos(a1) * radius, y1, cz + Math.sin(a1) * radius];
    const p3 = [cx + Math.cos(a0) * radius, y1, cz + Math.sin(a0) * radius];
    const u0 = (j / sides) * uScale;
    const u1 = ((j + 1) / sides) * uScale;
    const midA = (a0 + a1) * 0.5;
    builder.addQuad(
      texture,
      [p0, p1, p2, p3],
      [[u0, v1], [u1, v1], [u1, v0], [u0, v0]],
      [Math.cos(midA), 0, Math.sin(midA)]
    );
  }
}

// Closed box as a fan of sides for spheres/domes.
function addDome(builder, texture, cx, cy, cz, radius, yFrom, yTo, sides, rings, tile = 16) {
  for (let r = 0; r < rings.length - 1; r++) {
    const lo = rings[r];
    const hi = rings[r + 1];
    for (let j = 0; j < sides; j++) {
      const a0 = (Math.PI * 2 * j) / sides;
      const a1 = (Math.PI * 2 * (j + 1)) / sides;
      const p00 = [cx + Math.cos(a0) * lo.r, cy + lo.y, cz + Math.sin(a0) * lo.r];
      const p10 = [cx + Math.cos(a1) * lo.r, cy + lo.y, cz + Math.sin(a1) * lo.r];
      const p11 = [cx + Math.cos(a1) * hi.r, cy + hi.y, cz + Math.sin(a1) * hi.r];
      const p01 = [cx + Math.cos(a0) * hi.r, cy + hi.y, cz + Math.sin(a0) * hi.r];
      const midA = (a0 + a1) * 0.5;
      const u0 = (j / sides) * ((Math.PI * 2 * radius) / tile);
      const u1 = ((j + 1) / sides) * ((Math.PI * 2 * radius) / tile);
      const vLo = ((cy + lo.y) - yFrom) / tile;
      const vHi = ((cy + hi.y) - yFrom) / tile;
      builder.addQuad(
        texture,
        [p00, p10, p11, p01],
        [[u0, vLo], [u1, vLo], [u1, vHi], [u0, vHi]],
        [Math.cos(midA), 0, Math.sin(midA)]
      );
    }
  }
}

function saveModel(name, textures, builder) {
  const model = {
    name,
    bounds: builder.bounds.map(round),
    textures,
    quads: builder.quads
  };
  fs.writeFileSync(path.join(modelDir, name + '.json'), JSON.stringify(model) + '\n');
  return model.bounds.map(v => Math.round(v * 10000) / 10000);
}

function copyMc(src, dest) {
  fs.copyFileSync(path.join(mcBlock, src), path.join(texDir, dest));
}

// Shared Mojang 26.4 textures for the cozy set.
copyMc('bricks.png', 'yule_cozy_bricks.png');
copyMc('stone_bricks.png', 'yule_cozy_stone_bricks.png');
copyMc('dark_oak_planks.png', 'yule_cozy_dark_oak.png');
copyMc('stone.png', 'yule_cozy_stone.png');
copyMc('coal_block.png', 'yule_cozy_soot.png');
copyMc('spruce_log.png', 'yule_cozy_spruce_log.png');
copyMc('snow.png', 'yule_cozy_snow.png');
copyMc('glass.png', 'yule_cozy_glass.png');
copyMc('gold_block.png', 'yule_cozy_gold.png');
copyMc('fire_0.png', 'yule_fire_0.png');
copyMc('fire_1.png', 'yule_fire_1.png');
copyMc('red_wool.png', 'yule_extra_red.png');
copyMc('yellow_wool.png', 'yule_extra_gold.png');
copyMc('white_wool.png', 'yule_extra_white.png');

function buildFireplace(name, bodyTex, hearthTex, mantelTex) {
  const b = makeBuilder();
  const textures = [
    'yule_cozy_' + bodyTex + '.png',
    'yule_cozy_' + hearthTex + '.png',
    'yule_cozy_' + mantelTex + '.png',
    'yule_cozy_soot.png',
    'yule_cozy_spruce_log.png'
  ];
  // Hearth slab.
  addBox(b, 1, 0, 0, 2, 16, 1.25, 14, 8);
  // Side pillars, back wall and the lintel above the firebox opening.
  addBox(b, 0, 0, 1.25, 3, 4.5, 13.5, 13, 16);
  addBox(b, 0, 11.5, 1.25, 3, 16, 13.5, 13, 16);
  addBox(b, 0, 4.5, 1.25, 11, 11.5, 13.5, 13, 16);
  addBox(b, 0, 4.5, 9.5, 3, 11.5, 13.5, 11, 16);
  // Sooty back lining of the firebox.
  addBox(b, 3, 4.5, 1.25, 10.85, 11.5, 9.5, 11.0, 16);
  // Mantel shelf.
  addBox(b, 2, 0, 13.5, 1.5, 16, 15.5, 14.5, 8);
  // Spruce logs in the firebox.
  addBox(b, 4, 5.2, 1.25, 5.0, 10.8, 2.55, 7.0, 8);
  addBox(b, 4, 5.4, 1.25, 7.6, 10.6, 2.55, 9.6, 8);
  addBox(b, 4, 5.8, 2.55, 6.2, 10.2, 3.7, 8.4, 8);
  return saveModel(name, textures, b);
}

const bounds = {};
bounds.yule_fireplace_brick = buildFireplace(
  'yule_fireplace_brick',
  'bricks',
  'stone',
  'dark_oak'
);
bounds.yule_fireplace_stone = buildFireplace(
  'yule_fireplace_stone',
  'stone_bricks',
  'stone',
  'dark_oak'
);

// Firewood stack.
{
  const b = makeBuilder();
  const textures = ['yule_cozy_spruce_log.png'];
  addBox(b, 0, 2, 0.5, 3.5, 14, 4.2, 7.5, 8);
  addBox(b, 0, 2, 0.5, 8.0, 14, 4.2, 12.0, 8);
  addBox(b, 0, 4, 4.2, 5.5, 12, 8.4, 10.0, 8);
  addBox(b, 0, 5, 8.4, 6.5, 11, 9.2, 9.2, 12);
  bounds.yule_firewood = saveModel('yule_firewood', textures, b);
}

// Snow globe.
{
  const b = makeBuilder();
  const textures = [
    'yule_cozy_dark_oak.png',
    'yule_cozy_gold.png',
    'yule_cozy_glass.png',
    'yule_cozy_snow.png',
    'yule_tree_0.png'
  ];
  addBox(b, 0, 4, 0, 4, 12, 2, 12, 8);
  addBox(b, 1, 4.5, 2, 4.5, 11.5, 3, 11.5, 8);
  // Glass globe.
  const rings = [
    { y: 0.0, r: 1.6 },
    { y: 2.0, r: 3.7 },
    { y: 4.8, r: 4.2 },
    { y: 7.2, r: 3.2 },
    { y: 8.6, r: 1.4 }
  ];
  addDome(b, 2, 8, 3.2, 8, 4.2, 3, 10.5, 8, rings, 8);
  // Snow mound and miniature spruce inside.
  addBox(b, 3, 6.4, 3.2, 6.4, 9.6, 4.4, 9.6, 8);
  addBox(b, 4, 7.3, 4.4, 7.3, 8.7, 6.0, 8.7, 8);
  addBox(b, 4, 6.8, 5.6, 6.8, 9.2, 7.8, 9.2, 8);
  addBox(b, 4, 7.4, 6.8, 6.8, 8.6, 8.4, 8.4, 8);
  addBox(b, 4, 7.6, 7.4, 7.4, 8.4, 8.4, 8.4, 8);
  bounds.yule_snow_globe = saveModel('yule_snow_globe', textures, b);
}

// Candle cluster (uses wax textures generated by generate_ornament_assets.mjs).
{
  const b = makeBuilder();
  const textures = [
    'yule_candle_ornament_red.png',
    'yule_candle_ornament_gold.png',
    'yule_candle_ornament_green.png',
    'yule_cozy_gold.png'
  ];
  addBox(b, 3, 4, 0, 4, 12, 1.2, 12, 8);
  const candles = [
    { x: 6.1, z: 6.1, r: 1.25, y1: 5.2, tex: 0 },
    { x: 9.9, z: 6.1, r: 1.05, y1: 6.2, tex: 2 },
    { x: 8.0, z: 9.6, r: 1.35, y1: 4.4, tex: 1 }
  ];
  for (const c of candles) {
    addCylinder(b, c.tex, c.x, c.z, c.r, 1.2, c.y1, 6, 1.0, 0, 1);
    b.addQuad(
      c.tex,
      [[c.x - c.r, c.y1, c.z - c.r], [c.x + c.r, c.y1, c.z - c.r], [c.x + c.r, c.y1, c.z + c.r], [c.x - c.r, c.y1, c.z + c.r]],
      [[0, 0], [1, 0], [1, 1], [0, 1]],
      [0, 1, 0]
    );
  }
  bounds.yule_candle_cluster = saveModel('yule_candle_cluster', textures, b);
}

// Colored stockings: reuse the converted Noel stocking geometry with Mojang wool textures.
{
  const stockings = {
    red: 'red_wool.png',
    green: 'green_wool.png',
    blue: 'blue_wool.png',
    gold: 'yellow_wool.png',
    white: 'white_wool.png'
  };
  copyMc('white_wool.png', 'yule_stocking_cuff.png');
  const base = JSON.parse(fs.readFileSync(path.join(modelDir, 'yule_stocking.json'), 'utf8'));
  for (const [color, wool] of Object.entries(stockings)) {
    copyMc(wool, `yule_stocking_${color}_0.png`);
    const model = JSON.parse(JSON.stringify(base));
    model.name = `yule_stocking_${color}`;
    model.textures = [`yule_stocking_${color}_0.png`, 'yule_stocking_cuff.png'];
    fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
    bounds[model.name] = model.bounds;
  }
}

// Recolored gift boxes for green and blue variants (red reuses the original present).
{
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
        w = data.readUInt32BE(0); h = data.readUInt32BE(4); bitDepth = data[8]; colorType = data[9];
      } else if (type === 'PLTE') palette = data;
      else if (type === 'tRNS') transparency = data;
      else if (type === 'IDAT') idat.push(data);
      else if (type === 'IEND') break;
      pos += 12 + len;
    }
    const channels = colorType === 6 ? 4 : colorType === 2 ? 3 : colorType === 0 ? 1 : colorType === 4 ? 2 : 0;
    const indexed = colorType === 3;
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
            const shift = 8 - bitDepth * ((x % perByte) + 1);
            idx = (byte >> shift) & ((1 << bitDepth) - 1);
          }
          const p = idx * 3;
          if (palette && p + 2 < palette.length) {
            rgba[o] = palette[p]; rgba[o + 1] = palette[p + 1]; rgba[o + 2] = palette[p + 2];
          }
          rgba[o + 3] = transparency && idx < transparency.length ? transparency[idx] : 255;
        } else if (colorType === 0) {
          const g = cur[x];
          const transparent = transparency && transparency.length >= 2 && g === ((transparency[0] << 8) | transparency[1]);
          rgba[o] = rgba[o + 1] = rgba[o + 2] = g;
          rgba[o + 3] = transparent ? 0 : 255;
        } else if (colorType === 2) {
          const s = x * 3;
          rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2];
          rgba[o + 3] = 255;
        } else if (channels === 4) {
          const s = x * 4;
          rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = cur[s + 3];
        } else if (channels === 2) {
          const s = x * 2;
          rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s];
          rgba[o + 3] = cur[s + 1];
        } else {
          rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[x]; rgba[o + 3] = 255;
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
    ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4);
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
  function recolor(src, rgb) {
    const out = new Uint8Array(src.w * src.h * 4);
    for (let i = 0; i < src.w * src.h; i++) {
      const o = i * 4;
      const lum = (0.299 * src.rgba[o] + 0.587 * src.rgba[o + 1] + 0.114 * src.rgba[o + 2]) / 255;
      const shade = 0.35 + 0.9 * Math.pow(Math.max(0, lum), 0.8);
      out[o] = Math.max(0, Math.min(255, Math.round(rgb[0] * shade)));
      out[o + 1] = Math.max(0, Math.min(255, Math.round(rgb[1] * shade)));
      out[o + 2] = Math.max(0, Math.min(255, Math.round(rgb[2] * shade)));
      out[o + 3] = 255;
    }
    return out;
  }
  const base = JSON.parse(fs.readFileSync(path.join(modelDir, 'yule_present.json'), 'utf8'));
  const presentColors = {
    red: null,
    green: [45, 150, 78],
    blue: [50, 105, 210]
  };
  const basePresent = decodePng(path.join(texDir, 'yule_present_0.png'));
  for (const [color, rgb] of Object.entries(presentColors)) {
    if (rgb) {
      fs.writeFileSync(path.join(texDir, `yule_present_${color}_0.png`), encodePng(recolor(basePresent, rgb), basePresent.w, basePresent.h));
    } else {
      fs.copyFileSync(path.join(texDir, 'yule_present_0.png'), path.join(texDir, 'yule_present_red_0.png'));
    }
    const model = JSON.parse(JSON.stringify(base));
    model.name = `yule_present_${color}`;
    model.textures = [`yule_present_${color}_0.png`, 'yule_present_1.png'];
    fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
    bounds[model.name] = model.bounds;
  }
}

// ---- Extra connectable / cozy decorations (yule_decor_extra) ----
// A full-width leafy fir branch: adjacent pieces meet seamlessly along local X on floors and walls.
{
  const b = makeBuilder();
  const textures = ['yule_tree_0.png', 'yule_tree_1.png', 'yule_extra_red.png', 'yule_cozy_gold.png'];
  const xs = [0, 4, 8, 12, 16];
  const archY = x => 8.2 + 0.85 * Math.sin((Math.PI * x) / 16);
  const sideDrop = z => -0.28 * Math.abs(z - 8) / 5.5;
  // Two layered horizontal leafy planes with tiled alpha-cutout spruce needles.
  for (const layer of [0, -0.85]) {
    for (let i = 0; i < xs.length - 1; i++) {
      const x0 = xs[i], x1 = xs[i + 1];
      const zRows = [2.5, 8.0, 13.5];
      for (let r = 0; r < zRows.length - 1; r++) {
        const z0 = zRows[r], z1 = zRows[r + 1];
        const vOff = layer === 0 ? 0 : 0.37;
        b.addQuad(
          0,
          [
            [x0, archY(x0) + sideDrop(z0) + layer, z0],
            [x1, archY(x1) + sideDrop(z0) + layer, z0],
            [x1, archY(x1) + sideDrop(z1) + layer, z1],
            [x0, archY(x0) + sideDrop(z1) + layer, z1]
          ],
          [
            [x0 / 4, z0 / 4 + vOff],
            [x1 / 4, z0 / 4 + vOff],
            [x1 / 4, z1 / 4 + vOff],
            [x0 / 4, z1 / 4 + vOff]
          ],
          [0, 1, 0]
        );
      }
    }
  }
  // Drooping leaf skirts on the two long sides.
  for (const side of [2.5, 13.5]) {
    for (let i = 0; i < xs.length - 1; i++) {
      const x0 = xs[i], x1 = xs[i + 1];
      const top0 = archY(x0) + sideDrop(side), top1 = archY(x1) + sideDrop(side);
      const bot0 = 6.25 + 0.45 * Math.sin((Math.PI * x0) / 16);
      const bot1 = 6.25 + 0.45 * Math.sin((Math.PI * x1) / 16);
      b.addQuad(
        0,
        [[x0, bot0, side], [x1, bot1, side], [x1, top1, side], [x0, top0, side]],
        [[x0 / 4, bot0 / 4 + 0.2], [x1 / 4, bot1 / 4 + 0.2], [x1 / 4, top1 / 4 + 0.2], [x0 / 4, top0 / 4 + 0.2]],
        [0, 0, side < 8 ? -1 : 1]
      );
    }
  }
  // Central woody branch and a few berries / a gold ornament so it reads as a decorated fir bough.
  addBox(b, 1, 0, 7.55, 7.35, 16, 8.75, 8.65, 4);
  addBox(b, 2, 2.6, 8.35, 5.0, 3.8, 9.35, 6.2, 8);
  addBox(b, 2, 9.2, 8.25, 10.2, 10.2, 9.15, 11.2, 8);
  addBox(b, 3, 6.9, 8.45, 9.3, 8.1, 9.85, 10.5, 8);
  addBox(b, 3, 12.4, 8.35, 4.8, 13.4, 9.5, 5.8, 8);
  bounds.yule_fir_branch = saveModel('yule_fir_branch', textures, b);
}

function buildRibbon(name, tex) {
  const b = makeBuilder();
  const textures = [tex];
  const steps = 10;
  const half = 1.15;
  const cy = x => 8.0 + 1.9 * Math.sin((Math.PI * 2 * x) / 16);
  const cz = x => 8.0 + 0.95 * Math.sin((Math.PI * 2 * x) / 16 + 0.9);
  for (let i = 0; i < steps; i++) {
    const x0 = (16 * i) / steps;
    const x1 = (16 * (i + 1)) / steps;
    b.addQuad(
      0,
      [
        [x0, cy(x0) - half, cz(x0)],
        [x1, cy(x1) - half, cz(x1)],
        [x1, cy(x1) + half, cz(x1)],
        [x0, cy(x0) + half, cz(x0)]
      ],
      [[x0 / 4, 0.85], [x1 / 4, 0.85], [x1 / 4, 0], [x0 / 4, 0]],
      [0, 0, 1]
    );
  }
  bounds[name] = saveModel(name, textures, b);
}
buildRibbon('yule_ribbon_red', 'yule_extra_red.png');
buildRibbon('yule_ribbon_gold', 'yule_extra_gold.png');

// Full-width holiday bench: seats butt together seamlessly along local X.
{
  const b = makeBuilder();
  const textures = ['yule_cozy_dark_oak.png', 'yule_extra_red.png', 'yule_cozy_gold.png'];
  addBox(b, 0, 0.7, 0, 2.2, 2.4, 5.5, 4.0, 8);
  addBox(b, 0, 0.7, 0, 12.0, 2.4, 5.5, 13.5, 8);
  addBox(b, 0, 13.6, 0, 2.2, 15.3, 5.5, 4.0, 8);
  addBox(b, 0, 13.6, 0, 12.0, 15.3, 5.5, 13.5, 8);
  addBox(b, 0, 0, 5.5, 1.5, 16, 7.0, 14.5, 8);
  addBox(b, 1, 0, 7.0, 2.0, 16, 8.0, 14.0, 8);
  addBox(b, 2, 0, 6.75, 2.0, 16, 7.25, 2.5, 8);
  addBox(b, 2, 0, 6.75, 13.5, 16, 7.25, 14.0, 8);
  bounds.yule_bench = saveModel('yule_bench', textures, b);
}

// Full-width festive table: table tops line up into a long table when placed side by side.
{
  const b = makeBuilder();
  const textures = ['yule_cozy_dark_oak.png', 'yule_cozy_gold.png'];
  addBox(b, 0, 0, 12.0, 0.5, 16, 14.0, 15.5, 8);
  addBox(b, 1, 0, 11.55, 0.8, 16, 12.0, 15.2, 8);
  addBox(b, 0, 0.8, 0, 1.8, 2.6, 12.0, 3.4, 8);
  addBox(b, 0, 0.8, 0, 12.6, 2.6, 12.0, 14.2, 8);
  addBox(b, 0, 13.4, 0, 1.8, 15.2, 12.0, 3.4, 8);
  addBox(b, 0, 13.4, 0, 12.6, 15.2, 12.0, 14.2, 8);
  addBox(b, 0, 2.6, 10.6, 2.4, 13.4, 12.0, 13.6, 8);
  bounds.yule_table_cozy = saveModel('yule_table_cozy', textures, b);
}

// Single-block cozy holiday bed with a red blanket, white pillow and gold trim.
{
  const b = makeBuilder();
  const textures = ['yule_cozy_dark_oak.png', 'yule_extra_red.png', 'yule_extra_white.png', 'yule_cozy_gold.png'];
  addBox(b, 0, 0, 1.0, 1.5, 16, 4.8, 14.5, 8);
  addBox(b, 0, 0, 0, 3.0, 1.2, 4.8, 6.0, 8);
  addBox(b, 0, 14.8, 0, 3.0, 16, 4.8, 13.0, 8);
  addBox(b, 2, 0.5, 4.8, 2.1, 15.5, 7.0, 13.9, 8);
  addBox(b, 1, 5.0, 6.7, 2.1, 16, 8.2, 13.9, 8);
  addBox(b, 1, 5.0, 4.6, 1.8, 16, 8.0, 2.5, 8);
  addBox(b, 1, 5.0, 4.6, 13.5, 16, 8.0, 14.2, 8);
  addBox(b, 2, 1.1, 6.9, 3.2, 4.6, 8.9, 12.8, 8);
  addBox(b, 3, 5.0, 8.0, 2.1, 16, 8.35, 2.6, 8);
  bounds.yule_holiday_bed = saveModel('yule_holiday_bed', textures, b);
}

function buildCushion(name, tex) {
  const b = makeBuilder();
  const textures = [tex, 'yule_cozy_gold.png'];
  addBox(b, 0, 2.0, 0.5, 2.0, 14.0, 3.5, 14.0, 8);
  addBox(b, 0, 1.2, 3.5, 1.2, 14.8, 5.2, 14.8, 8);
  addBox(b, 1, 7.2, 5.2, 7.2, 8.8, 5.7, 8.8, 8);
  bounds[name] = saveModel(name, textures, b);
}
buildCushion('yule_cushion_red', 'yule_extra_red.png');
buildCushion('yule_cushion_gold', 'yule_extra_gold.png');

console.log('Generated cozy decor models. Bounds:');
for (const [name, b] of Object.entries(bounds)) {
  console.log(`${name}: ${b.map((v, i) => (i < 3 ? Math.max(0, v) : Math.min(16, v)) / 16).map(v => v.toFixed(4) + 'F').join(', ')}`);
}
