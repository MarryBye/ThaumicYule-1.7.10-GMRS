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
copyMc('green_wool.png', 'yule_extra_green.png');
copyMc('blue_wool.png', 'yule_extra_blue.png');

function buildFireplace(name, bodyTex, hearthTex, mantelTex, width = 1, height = 1) {
  const b = makeBuilder();
  const textures = [
    'yule_cozy_' + bodyTex + '.png',
    'yule_cozy_' + hearthTex + '.png',
    'yule_cozy_' + mantelTex + '.png',
    'yule_cozy_soot.png',
    'yule_cozy_spruce_log.png'
  ];
  const W = width * 16;
  const H = height * 16;
  const openingLeft = 4.5;
  const openingRight = W - 4.5;
  const openingBottom = 1.25;
  const mantelY = H - 2.5;
  const openingTop = mantelY - 4.0;
  // Hearth slab.
  addBox(b, 1, 0, 0, 2, W, 1.25, 14, 8);
  // Side pillars, back wall and the lintel above the firebox opening.
  addBox(b, 0, 0, 1.25, 3, 4.5, mantelY, 13, 16);
  addBox(b, 0, W - 4.5, 1.25, 3, W, mantelY, 13, 16);
  addBox(b, 0, openingLeft, 1.25, 11, openingRight, mantelY, 13, 16);
  addBox(b, 0, openingLeft, openingTop, 3, openingRight, mantelY, 11, 16);
  // Sooty back lining of the firebox.
  addBox(b, 3, openingLeft, openingBottom, 10.85, openingRight, openingTop, 11.0, 16);
  // Mantel shelf across the whole fireplace.
  addBox(b, 2, 0, mantelY, 1.5, W, H - 0.5, 14.5, 8);
  // More spruce logs and a second layer for wider / taller fireboxes.
  const logCount = 3 * width + (height > 1 ? 2 : 0);
  const logWidth = 4.8 + (width - 1) * 0.75;
  const span = Math.max(1.0, openingRight - openingLeft - logWidth - 1.2);
  for (let i = 0; i < logCount; i++) {
    const lx = openingLeft + 0.6 + span * ((i * 0.381966 + 0.07) % 1);
    const layer = i % (height > 1 ? 3 : 2);
    const ly = openingBottom + layer * 0.85;
    const lz = 4.8 + (i % 3) * 1.35;
    addBox(b, 4, lx, ly, lz, lx + logWidth, ly + 1.55, lz + 1.35, 8);
  }
  // A couple of diagonal-looking front logs across the firebox mouth for a fuller fire.
  if (width >= 2) {
    addBox(b, 4, openingLeft + 3.0, openingBottom, 3.6, openingRight - 3.0, openingBottom + 1.1, 4.9, 8);
    addBox(b, 4, openingLeft + 5.2, openingBottom + 0.8, 3.4, openingRight - 6.2, openingBottom + 1.7, 4.6, 8);
  }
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
const fireplaceStyles = [
  ['yule_fireplace_brick', 'bricks', 'stone', 'dark_oak'],
  ['yule_fireplace_stone', 'stone_bricks', 'stone', 'dark_oak']
];
for (const [baseName, bodyTex, hearthTex, mantelTex] of fireplaceStyles) {
  for (let width = 1; width <= 3; width++) {
    for (let height = 1; height <= 2; height++) {
      if (width === 1 && height === 1) continue;
      const name = `${baseName}_${width}x${height}`;
      bounds[name] = buildFireplace(name, bodyTex, hearthTex, mantelTex, width, height);
    }
  }
}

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

// ---- Scripted fir bough textures (alpha cutout needle sprays, holly sprigs and pinecone scales) ----
function crc32(buff) {
  let c = 0xffffffff;
  for (let i = 0; i < buff.length; i++) {
    c ^= buff[i];
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
  }
  return (c ^ 0xffffffff) >>> 0;
}
function scriptPngChunk(type, data) {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type, 'ascii'), data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(td));
  return Buffer.concat([len, td, crc]);
}
function writeRgbaPng(name, w, h, rgba) {
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(w, 0);
  ihdr.writeUInt32BE(h, 4);
  ihdr[8] = 8;
  ihdr[9] = 6;
  const raw = Buffer.alloc(h * (1 + w * 4));
  for (let y = 0; y < h; y++) {
    raw[y * (1 + w * 4)] = 0;
    Buffer.from(rgba.buffer, rgba.byteOffset + y * w * 4, w * 4).copy(raw, y * (1 + w * 4) + 1);
  }
  fs.writeFileSync(
    path.join(texDir, name),
    Buffer.concat([
      Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
      scriptPngChunk('IHDR', ihdr),
      scriptPngChunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
      scriptPngChunk('IEND', Buffer.alloc(0))
    ])
  );
}
function rng(seed) {
  let state = seed >>> 0;
  return () => {
    state = (state + 0x6d2b79f5) >>> 0;
    let t = Math.imul(state ^ (state >>> 15), 1 | state);
    t ^= t + Math.imul(t ^ (t >>> 7), 61 | t);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}
function scriptCanvas(w, h) {
  const rgba = new Uint8Array(w * h * 4);
  function set(x, y, c, a = 255) {
    x = Math.round(x);
    y = Math.round(y);
    if (x < 0 || y < 0 || x >= w || y >= h) return;
    const o = (y * w + x) * 4;
    rgba[o] = Math.max(0, Math.min(255, Math.round(c[0])));
    rgba[o + 1] = Math.max(0, Math.min(255, Math.round(c[1])));
    rgba[o + 2] = Math.max(0, Math.min(255, Math.round(c[2])));
    rgba[o + 3] = a;
  }
  function line(x0, y0, x1, y1, c, a = 255) {
    const steps = Math.max(1, Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2));
    for (let i = 0; i <= steps; i++) {
      const t = i / steps;
      set(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, c, a);
    }
  }
  function disc(cx, cy, r, c, a = 255) {
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r) set(x, y, c, a);
      }
    }
  }
  return { w, h, rgba, set, line, disc };
}

function drawNeedleSpray(name, seed, droopSide) {
  const w = 32, h = 32;
  const c = scriptCanvas(w, h);
  const rand = rng(seed);
  const bark = [82, 54, 34];
  const barkLight = [112, 78, 48];
  const greens = [[24, 66, 38], [34, 92, 50], [46, 120, 60], [66, 150, 74], [86, 174, 88]];
  // Curved main twig from the bottom centre toward the top, bending slightly to one side.
  const stem = [];
  for (let i = 0; i <= 20; i++) {
    const t = i / 20;
    const x = 16 + Math.sin(t * 2.6 + seed * 0.1) * 1.5 + droopSide * t * 2.2;
    const y = 31 - t * 28;
    stem.push([x, y]);
    c.set(x, y, bark);
    c.set(x + 1, y, bark);
    if (i % 3 === 0) c.set(x, y, barkLight);
  }
  // Side twigs that fork from the stem and angle upward/outward, creating an asymmetric feathery spray.
  const branches = [];
  const forkCount = 7;
  for (let f = 0; f < forkCount; f++) {
    const t = 0.08 + (f / forkCount) * 0.82;
    const base = stem[Math.floor(t * stem.length * 0.999)];
    const side = f % 2 === 0 ? 1 : -1;
    const len = 8 + rand() * 6.5 - t * 2.0;
    const ang = (side * (0.55 + rand() * 0.45)) + (rand() - 0.5) * 0.18;
    const ex = Math.max(2, Math.min(w - 3, base[0] + Math.sin(ang) * len));
    const ey = Math.max(2, base[1] - Math.cos(ang) * len * (0.72 + rand() * 0.2));
    const points = [];
    for (let s = 0; s <= 8; s++) {
      const u = s / 8;
      const px = base[0] + (ex - base[0]) * u;
      const py = base[1] + (ey - base[1]) * u + Math.sin(u * Math.PI) * 0.6;
      points.push([px, py]);
      c.set(px, py, bark);
    }
    branches.push(points);
  }
  // Layer 1: dark under-needles filling the silhouette.
  function needles(points, palette, density, length, angleSpread) {
    for (let i = 1; i < points.length; i++) {
      const p0 = points[i - 1], p1 = points[i];
      const dx = p1[0] - p0[0], dy = p1[1] - p0[1];
      const len = Math.hypot(dx, dy) || 1;
      const nx = dx / len, ny = dy / len;
      const count = Math.max(1, Math.round((len + 0.4) * density));
      for (let k = 0; k < count; k++) {
        if (rand() > density) continue;
        const t = rand();
        const px = p0[0] + (p1[0] - p0[0]) * t;
        const py = p0[1] + (p1[1] - p0[1]) * t;
        const side = rand() < 0.5 ? -1 : 1;
        const angle = side * (0.55 + rand() * angleSpread);
        const vx = nx * Math.cos(angle) - ny * Math.sin(angle);
        const vy = nx * Math.sin(angle) + ny * Math.cos(angle);
        const nl = length * (0.65 + rand() * 0.55);
        const col = palette[Math.floor(rand() * palette.length)];
        c.line(px, py, px + vx * nl, py + vy * nl, col);
      }
    }
  }
  for (const pts of branches) needles(pts, greens.slice(0, 3), 0.55, 3.4, 1.1);
  needles(stem, greens.slice(0, 3), 0.45, 3.2, 1.2);
  // Layer 2: mid and highlight needles on top, shorter and denser near the tips.
  for (const pts of branches) needles(pts, greens.slice(1, 4), 0.42, 2.6, 0.95);
  needles(stem, greens.slice(2), 0.32, 2.5, 1.0);
  for (const pts of branches) needles(pts.slice(3), greens.slice(3), 0.22, 2.0, 0.8);
  // Light tips scattered over the spray.
  for (let i = 0; i < 70; i++) {
    const px = 4 + rand() * (w - 8);
    const py = 3 + rand() * (h - 8);
    if (c.rgba[(Math.floor(py) * w + Math.floor(px)) * 4 + 3] > 0) {
      c.set(px, py, greens[4]);
    }
  }
  writeRgbaPng(name, w, h, c.rgba);
}

function drawHollyTexture(name) {
  const w = 32, h = 32;
  const c = scriptCanvas(w, h);
  // Three overlapping spiky holly leaves radiating from the berry cluster.
  const leaves = [
    { cx: 12.5, cy: 14.0, ang: -0.95, len: 15.5, halfW: 3.4 },
    { cx: 19.0, cy: 14.5, ang: 0.75, len: 15.0, halfW: 3.3 },
    { cx: 15.5, cy: 17.5, ang: 0.12, len: 12.5, halfW: 3.0 }
  ];
  for (const leaf of leaves) {
    const dx = Math.cos(leaf.ang), dy = Math.sin(leaf.ang);
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        const rx = x + 0.5 - leaf.cx, ry = y + 0.5 - leaf.cy;
        const along = rx * dx + ry * dy;
        const across = -rx * dy + ry * dx;
        if (along < 0 || along > leaf.len) continue;
        const t = along / leaf.len;
        // Pointed leaf outline with shallow paired spines along the margin.
        const baseProfile = Math.sin(Math.PI * Math.pow(t, 0.82));
        const spikes = 1 + 0.22 * Math.max(0, Math.sin(t * Math.PI * 5.0)) * (t > 0.15 && t < 0.9 ? 1 : 0);
        const widthAt = leaf.halfW * baseProfile * spikes;
        if (Math.abs(across) > widthAt) continue;
        const edge = Math.abs(across) / Math.max(0.001, widthAt);
        let col = [26, 84, 42];
        if (edge > 0.72) col = [18, 60, 34];
        else if (across < -widthAt * 0.25) col = [48, 126, 60];
        else if (across > widthAt * 0.35) col = [34, 100, 48];
        // Glossy highlight along one side and lighter midrib.
        if (Math.abs(across) < 0.55) col = [76, 150, 76];
        if (across < -widthAt * 0.55 && t > 0.2 && t < 0.72) col = [86, 162, 84];
        c.set(x, y, col);
      }
    }
  }
  // Berry cluster: five shiny red berries over the leaf bases.
  const berries = [[14.5, 18.5, 2.3], [18.2, 19.6, 2.1], [15.9, 21.6, 2.2], [12.5, 21.0, 1.9], [19.4, 16.6, 1.8]];
  for (const [bx, by, r] of berries) {
    c.disc(bx, by, r, [168, 26, 34]);
    c.disc(bx - 0.5, by - 0.5, r * 0.62, [206, 48, 48]);
    c.set(bx - r * 0.35, by - r * 0.45, [248, 148, 136]);
  }
  writeRgbaPng(name, w, h, c.rgba);
}

function drawPineconeTexture(name) {
  const w = 16, h = 16;
  const c = scriptCanvas(w, h);
  const rand = rng(99);
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      // Overlapping shield-like scales in staggered rows.
      const row = Math.floor(y / 4);
      const offset = (row % 2) * 2;
      const sx = (x + offset) % 4;
      const sy = y % 4;
      let col = [112, 74, 42];
      if (sy === 3 || sx === 0) col = [66, 40, 22];
      else if (sy === 0 || sx === 3) col = [148, 102, 60];
      else if (sy === 1 && sx === 1) col = [178, 132, 78];
      else col = [122, 82, 48];
      const n = (rand() - 0.5) * 14;
      c.set(x, y, [col[0] + n, col[1] + n, col[2] + n]);
    }
  }
  writeRgbaPng(name, w, h, c.rgba);
}

drawNeedleSpray('yule_fir_spray.png', 17, 1);
drawNeedleSpray('yule_fir_spray_b.png', 43, -1);
drawHollyTexture('yule_fir_holly.png');
drawPineconeTexture('yule_fir_pinecone.png');

// ---- Extra connectable / cozy decorations (yule_decor_extra) ----
// A natural asymmetric fir bough with dense needle sprays, holly sprigs with red berries and hanging pinecones.
// It spans local X 0..16 so adjacent copies meet seamlessly on floors, tables, walls and ceilings.
{
  const b = makeBuilder();
  const textures = [
    'yule_cozy_spruce_log.png',
    'yule_fir_spray.png',
    'yule_fir_spray_b.png',
    'yule_fir_holly.png',
    'yule_fir_pinecone.png'
  ];
  const norm = v => {
    const len = Math.hypot(v[0], v[1], v[2]) || 1;
    return [v[0] / len, v[1] / len, v[2] / len];
  };
  const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
  // Adds a bent, tapered leaf card from base toward tip. `hint` defines the width direction.
  function addFrond(tex, base, tip, hint, halfW, bend, mirror, preferNormal) {
    const dir = norm([tip[0] - base[0], tip[1] - base[1], tip[2] - base[2]]);
    const perp = norm(cross(dir, hint));
    const mid = [
      (base[0] + tip[0]) * 0.5 + bend[0],
      (base[1] + tip[1]) * 0.5 + bend[1],
      (base[2] + tip[2]) * 0.5 + bend[2]
    ];
    const wB = halfW * 0.42, wM = halfW, wT = halfW * 0.36;
    const u0 = mirror ? 1 : 0, u1 = mirror ? 0 : 1;
    function seg(p0, w0, p1, w1, v0, v1) {
      b.addQuad(
        tex,
        [
          [p0[0] - perp[0] * w0, p0[1] - perp[1] * w0, p0[2] - perp[2] * w0],
          [p0[0] + perp[0] * w0, p0[1] + perp[1] * w0, p0[2] + perp[2] * w0],
          [p1[0] + perp[0] * w1, p1[1] + perp[1] * w1, p1[2] + perp[2] * w1],
          [p1[0] - perp[0] * w1, p1[1] - perp[1] * w1, p1[2] - perp[2] * w1]
        ],
        [[u0, v0], [u1, v0], [u1, v1], [u0, v1]],
        preferNormal
      );
    }
    seg(base, wB, mid, wM, 1, 0.5);
    seg(mid, wM, tip, wT, 0.5, 0);
  }
  function addHollySprig(cx, cy, cz, size, tilt) {
    const h = size * 0.5;
    // Two crossed cards so the holly and berries read from every angle.
    const cornersA = [
      [cx - h, cy - h * 0.75, cz - h * 0.35],
      [cx + h, cy - h * 0.75, cz + h * 0.35],
      [cx + h, cy + h * 0.75, cz + h * 0.35],
      [cx - h, cy + h * 0.75, cz - h * 0.35]
    ];
    b.addQuad(3, cornersA, [[0, 1], [1, 1], [1, 0], [0, 0]], [0.2, 0.4, 0.9]);
    const cornersB = [
      [cx - h, cy - h * 0.2, cz - h],
      [cx + h, cy - h * 0.2 + tilt, cz - h],
      [cx + h, cy + h * 0.8 + tilt, cz + h],
      [cx - h, cy + h * 0.8, cz + h]
    ];
    b.addQuad(3, cornersB, [[0, 1], [1, 1], [1, 0], [0, 0]], [0.3, 0.8, 0.2]);
  }
  function addPinecone(cx, baseY, cz, height, radius) {
    const rings = [
      { y: 0.0, r: radius * 0.28 },
      { y: height * 0.2, r: radius * 0.78 },
      { y: height * 0.5, r: radius },
      { y: height * 0.82, r: radius * 0.78 },
      { y: height, r: radius * 0.24 }
    ];
    addDome(b, 4, cx, baseY, cz, radius, baseY - 0.1, baseY + height + 0.1, 6, rings, 8);
  }

  // Woody spine along local X with a gentle organic curve, plus short side twigs.
  addBox(b, 0, 0.0, 7.6, 7.7, 4.2, 8.5, 8.45, 8);
  addBox(b, 0, 4.0, 7.75, 7.85, 8.6, 8.65, 8.65, 8);
  addBox(b, 0, 8.4, 7.7, 7.7, 12.6, 8.6, 8.5, 8);
  addBox(b, 0, 12.4, 7.5, 7.85, 16.0, 8.4, 8.65, 8);
  addBox(b, 0, 3.6, 7.8, 4.9, 4.35, 8.5, 7.8, 8);
  addBox(b, 0, 10.8, 7.8, 8.2, 11.55, 8.5, 11.2, 8);
  addBox(b, 0, 7.1, 7.8, 8.0, 7.85, 8.5, 11.6, 8);

  // Horizontal fans sweeping forward/backward across the bough (XZ planes).
  addFrond(1, [1.3, 8.35, 8.0], [0.2, 7.75, 14.7], [0, 1, 0], 4.3, [0, 0.45, 0], false, [0, 1, 0]);
  addFrond(2, [2.4, 8.55, 8.0], [3.9, 7.95, 1.3], [0, 1, 0], 4.1, [0, 0.35, 0], true, [0, 1, 0]);
  addFrond(2, [5.3, 8.6, 8.0], [4.0, 7.9, 15.4], [0, 1, 0], 4.9, [0, 0.5, 0], true, [0, 1, 0]);
  addFrond(1, [6.4, 8.75, 8.0], [7.7, 8.1, 1.0], [0, 1, 0], 4.4, [0, 0.4, 0], false, [0, 1, 0]);
  addFrond(1, [9.0, 8.55, 8.0], [10.7, 7.95, 15.3], [0, 1, 0], 4.7, [0, 0.45, 0], false, [0, 1, 0]);
  addFrond(2, [10.1, 8.65, 8.0], [8.8, 8.0, 1.4], [0, 1, 0], 4.9, [0, 0.4, 0], true, [0, 1, 0]);
  addFrond(2, [13.0, 8.45, 8.0], [14.9, 7.85, 14.3], [0, 1, 0], 4.2, [0, 0.4, 0], false, [0, 1, 0]);
  addFrond(1, [13.8, 8.35, 8.0], [15.3, 7.8, 2.1], [0, 1, 0], 3.9, [0, 0.3, 0], true, [0, 1, 0]);

  // Upright fans arching above the branch at varied depth offsets (XY planes).
  addFrond(1, [2.2, 8.45, 6.4], [1.4, 14.2, 5.7], [0, 0, 1], 4.1, [0.3, 0.4, 0], false, [0, 0.6, -0.8]);
  addFrond(2, [5.0, 8.55, 9.7], [4.1, 15.1, 10.4], [0, 0, 1], 4.5, [-0.3, 0.2, 0], true, [0, 0.6, 0.8]);
  addFrond(1, [7.8, 8.55, 6.5], [8.8, 15.3, 6.0], [0, 0, 1], 4.9, [0.4, -0.1, 0], false, [0, 0.6, -0.8]);
  addFrond(2, [11.0, 8.55, 9.5], [12.1, 14.6, 10.0], [0, 0, 1], 4.3, [-0.2, 0.1, 0], false, [0, 0.6, 0.8]);
  addFrond(1, [13.9, 8.4, 6.7], [14.8, 13.5, 6.1], [0, 0, 1], 3.7, [0.2, 0.3, 0], true, [0, 0.6, -0.8]);

  // Drooping lower sprays hanging below the bough.
  addFrond(2, [3.6, 8.25, 9.3], [2.9, 3.1, 10.1], [0, 0, 1], 3.9, [0.2, -0.4, 0], false, [0, -0.5, 0.86]);
  addFrond(1, [7.3, 8.3, 6.4], [8.1, 2.7, 5.8], [0, 0, 1], 4.1, [-0.2, -0.3, 0], true, [0, -0.5, -0.86]);
  addFrond(2, [12.1, 8.25, 9.5], [12.8, 3.6, 10.2], [0, 0, 1], 3.7, [0.15, -0.35, 0], true, [0, -0.5, 0.86]);

  // Diagonal sprays angled toward the viewer to give the bough real 3D volume from the sides.
  addFrond(1, [4.4, 8.6, 8.0], [6.8, 11.9, 12.9], [0.15, 0.85, 0.5], 4.0, [0, 0.4, 0], false, [0.2, 0.8, 0.55]);
  addFrond(2, [9.6, 8.6, 8.0], [11.8, 11.6, 3.4], [0.15, 0.85, -0.5], 4.1, [0, 0.4, 0], true, [-0.2, 0.8, -0.55]);

  // Holly sprigs with red berries tucked into the foliage.
  addHollySprig(3.4, 9.6, 11.0, 5.4, 0.35);
  addHollySprig(10.4, 9.9, 5.2, 5.0, -0.3);
  addHollySprig(14.1, 9.2, 11.2, 4.6, 0.25);

  // Hanging pinecones beneath the branches.
  addPinecone(4.7, 5.0, 11.7, 2.5, 0.95);
  addPinecone(9.3, 4.9, 4.7, 2.4, 0.92);
  addPinecone(13.5, 5.7, 10.9, 2.3, 0.88);
  addPinecone(7.4, 7.0, 11.2, 2.1, 0.82);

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
  addBox(b, 1, 0, 7.0, 2.0, 16, 7.85, 14.0, 8);
  // Gold piping sits on the cushion front/back edges with distinct coordinates (no coplanar outer faces).
  addBox(b, 2, 0.15, 7.8, 1.95, 15.85, 8.0, 2.35, 8);
  addBox(b, 2, 0.15, 7.8, 13.65, 15.85, 8.0, 14.05, 8);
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

// Full-block cozy holiday beds: larger frame, thick mattress, plush blanket, puffed pillow and headboard.
function buildHolidayBed(name, blanketTex) {
  const b = makeBuilder();
  const textures = ['yule_cozy_dark_oak.png', blanketTex, 'yule_extra_white.png', 'yule_cozy_gold.png'];
  // Legs and base frame (full 16x16 footprint so beds read as a proper single-block bed beside furniture).
  addBox(b, 0, 0.3, 0.0, 0.3, 2.0, 3.6, 2.0, 8);
  addBox(b, 0, 13.7, 0.0, 0.3, 15.7, 3.6, 2.0, 8);
  addBox(b, 0, 0.3, 0.0, 13.7, 2.0, 3.6, 15.7, 8);
  addBox(b, 0, 13.7, 0.0, 13.7, 15.7, 3.6, 15.7, 8);
  addBox(b, 0, 0.0, 0.3, 0.8, 16.0, 4.6, 15.5, 8);
  // Mattress and white sheet.
  addBox(b, 2, 0.4, 4.2, 0.2, 15.6, 6.8, 15.4, 8);
  // Plush blanket: a single overhanging box (no separate side drapes with coplanar outer faces) and a gold folded
  // trim band sunk slightly into the top edge (head at -Z, foot toward +Z).
  addBox(b, 1, 0.0, 4.8, 4.2, 16.0, 8.5, 15.5, 8);
  addBox(b, 3, 0.35, 8.45, 4.15, 15.65, 8.85, 4.95, 8);
  // Puffed double pillow near the headboard (slightly overlapped to avoid coplanar seams).
  addBox(b, 2, 2.2, 6.8, 0.9, 13.8, 8.7, 4.25, 8);
  addBox(b, 2, 2.8, 8.65, 1.4, 13.2, 9.6, 3.5, 8);
  // Headboard posts, panel and gold medallion at the -Z (back) side.
  addBox(b, 0, 0.2, 0.0, 0.0, 2.0, 12.8, 2.0, 8);
  addBox(b, 0, 14.0, 0.0, 0.0, 15.8, 12.8, 2.0, 8);
  addBox(b, 0, 2.0, 6.6, 0.3, 14.0, 12.2, 1.4, 8);
  addBox(b, 3, 6.9, 9.8, 1.35, 9.1, 11.6, 1.65, 8);
  // Footboard rail and corner posts at the +Z (front) side.
  addBox(b, 0, 0.2, 0.0, 14.6, 2.0, 8.2, 16.0, 8);
  addBox(b, 0, 14.0, 0.0, 14.6, 15.8, 8.2, 16.0, 8);
  addBox(b, 0, 2.0, 3.6, 14.65, 14.0, 7.2, 15.85, 8);
  bounds[name] = saveModel(name, textures, b);
}
buildHolidayBed('yule_holiday_bed', 'yule_extra_red.png');
buildHolidayBed('yule_holiday_bed_green', 'yule_extra_green.png');
buildHolidayBed('yule_holiday_bed_blue', 'yule_extra_blue.png');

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

// ---- Gift Wrapping Table output: player-wrapped gift ----
// Distinct blue wrapping paper with a gold ribbon cross, a cream gift tag and a 3D gold bow. The body and lid are
// separate models so the lid can pop off in the unwrap animation. Coordinates are deliberately non-overlapping on
// visible faces to avoid any Z-fighting.
function drawWrappedGiftTextures() {
  // Wrapping paper: blue snowflake pattern with a centered gold ribbon cross.
  {
    const c = scriptCanvas(16, 16);
    const rand = rng(812);
    for (let y = 0; y < 16; y++) {
      for (let x = 0; x < 16; x++) {
        const t = (x + y) / 30;
        const n = (rand() - 0.5) * 10;
        let col = [
          22 + (14 - 22) * t + n,
          92 + (66 - 92) * t + n,
          124 + (94 - 124) * t + n
        ];
        if ((x + y * 2) % 7 === 0) col = [col[0] + 10, col[1] + 14, col[2] + 12];
        // Snowflakes tucked into the four corners around the ribbon.
        for (const [sx, sy] of [[3, 3], [12, 3], [3, 12], [12, 12]]) {
          if (x === sx && y === sy) col = [238, 248, 255];
          else if (Math.abs(x - sx) === 1 && y === sy) col = [196, 226, 244];
          else if (x === sx && Math.abs(y - sy) === 1) col = [196, 226, 244];
        }
        if ((x === 5 && y === 5) || (x === 10 && y === 10) || (x === 5 && y === 10) || (x === 10 && y === 5)) {
          col = [236, 204, 116];
        }
        c.set(x, y, col);
      }
    }
    // Vertical and horizontal ribbon bands.
    for (let y = 0; y < 16; y++) {
      for (let x = 0; x < 16; x++) {
        const vertical = x >= 6 && x <= 9;
        const horizontal = y >= 6 && y <= 9;
        if (vertical || horizontal) {
          const edge = vertical ? (x === 6 || x === 9) : (y === 6 || y === 9);
          let gold = edge ? [142, 102, 38] : (vertical ? (x === 7 ? [244, 208, 122] : [218, 176, 86])
            : (y === 7 ? [244, 208, 122] : [218, 176, 86]));
          if (vertical && horizontal) gold = [252, 230, 160];
          else if ((x + y) % 4 === 0) gold = [255, 236, 172];
          c.set(x, y, gold);
        }
      }
    }
    writeRgbaPng('yule_wrapped_gift_wrap.png', 16, 16, c.rgba);
  }
  // Satin gold ribbon for the bow.
  {
    const c = scriptCanvas(16, 16);
    for (let y = 0; y < 16; y++) {
      for (let x = 0; x < 16; x++) {
        const stripe = Math.sin((x + y * 0.6) * 0.95) * 0.5 + 0.5;
        const col = [
          186 + stripe * 58,
          144 + stripe * 60,
          68 + stripe * 52
        ];
        c.set(x, y, col);
      }
    }
    writeRgbaPng('yule_wrapped_gift_ribbon.png', 16, 16, c.rgba);
  }
  // Cream gift tag with a gold border and red greeting lines.
  {
    const c = scriptCanvas(16, 16);
    for (let y = 0; y < 16; y++) {
      for (let x = 0; x < 16; x++) {
        let col = [244, 232, 202];
        if (x < 2 || y < 2 || x > 13 || y > 13) col = [194, 154, 82];
        else if (x === 2 || y === 2 || x === 13 || y === 13) col = [224, 198, 142];
        if (y === 5 && x >= 4 && x <= 11) col = [158, 42, 42];
        if (y === 8 && x >= 4 && x <= 9) col = [158, 42, 42];
        if (y === 11 && x >= 4 && x <= 11) col = [158, 42, 42];
        if ((x === 5 || x === 10) && y === 12) col = [52, 110, 62];
        if (x === 5 && y === 12) col = [176, 36, 40];
        c.set(x, y, col);
      }
    }
    writeRgbaPng('yule_wrapped_gift_tag.png', 16, 16, c.rgba);
  }
}
drawWrappedGiftTextures();
{
  const textures = ['yule_wrapped_gift_wrap.png', 'yule_wrapped_gift_ribbon.png', 'yule_wrapped_gift_tag.png'];
  function addFullFaceBox(b, tex, x0, y0, z0, x1, y1, z1) {
    const uv = [[0, 0], [1, 0], [1, 1], [0, 1]];
    b.addQuad(tex, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], uv, [0, 0, -1]);
    b.addQuad(tex, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], uv, [0, 0, 1]);
    b.addQuad(tex, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], uv, [1, 0, 0]);
    b.addQuad(tex, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], uv, [-1, 0, 0]);
    b.addQuad(tex, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], uv, [0, 1, 0]);
    b.addQuad(tex, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], uv, [0, -1, 0]);
  }
  function buildGiftBody(b) {
    addFullFaceBox(b, 0, 2, 0, 2, 14, 9, 14);
    addFullFaceBox(b, 2, 9.6, 2.2, 1.8, 11.8, 4.0, 2.08);
  }
  function buildGiftLid(b) {
    addFullFaceBox(b, 0, 1.8, 8.6, 1.8, 14.2, 12.2, 14.2);
    addBox(b, 1, 4.3, 12.3, 6.2, 7.2, 13.4, 9.8, 8);
    addBox(b, 1, 8.8, 12.3, 6.2, 11.7, 13.4, 9.8, 8);
    addBox(b, 1, 7.1, 12.15, 7.1, 8.9, 13.3, 8.9, 8);
  }
  const body = makeBuilder();
  buildGiftBody(body);
  bounds.yule_wrapped_gift_body = saveModel('yule_wrapped_gift_body', textures, body);
  const lid = makeBuilder();
  buildGiftLid(lid);
  bounds.yule_wrapped_gift_lid = saveModel('yule_wrapped_gift_lid', textures, lid);
  const full = makeBuilder();
  buildGiftBody(full);
  buildGiftLid(full);
  bounds.yule_wrapped_gift = saveModel('yule_wrapped_gift', textures, full);
}

console.log('Generated cozy decor models. Bounds:');
for (const [name, b] of Object.entries(bounds)) {
  console.log(`${name}: ${b.map((v, i) => (i < 3 ? Math.max(0, v) : Math.min(16, v)) / 16).map(v => v.toFixed(4) + 'F').join(', ')}`);
}
