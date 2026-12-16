#!/usr/bin/env node
/*
 * Generates wooden furniture (chairs, stools, connectable tables, crates) and enlarges the small decorations
 * (sled 2x1, snowman 1x2, firewood 2x2, gingerbread house 2x2, miniature spruce 1x2) from existing generated models
 * and Mojang 26.4 textures.
 * Run after convert_models.mjs and generate_cozy_decor.mjs, before generate_icons.mjs.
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
function saveModel(name, textures, builder) {
  const model = { name, bounds: builder.bounds.map(round), textures, quads: builder.quads };
  fs.writeFileSync(path.join(modelDir, name + '.json'), JSON.stringify(model) + '\n');
  bounds[name] = model.bounds;
  return model.bounds;
}
function copyMc(src, dest) {
  fs.copyFileSync(path.join(mcBlock, src), path.join(texDir, dest));
}

const CRC_TABLE = (() => {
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
  for (let i = 0; i < buf.length; i++) c = CRC_TABLE[(c ^ buf[i]) & 255] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}
function pngChunk(type, data) {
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
  ihdr[8] = 8;
  ihdr[9] = 6;
  const raw = Buffer.alloc(h * (1 + w * 4));
  for (let y = 0; y < h; y++) {
    raw[y * (1 + w * 4)] = 0;
    Buffer.from(rgba.buffer, rgba.byteOffset + y * w * 4, w * 4).copy(raw, y * (1 + w * 4) + 1);
  }
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    pngChunk('IHDR', ihdr),
    pngChunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
    pngChunk('IEND', Buffer.alloc(0))
  ]);
}
function decodePng(file) {
  const b = fs.readFileSync(file);
  if (b.length < 24 || b.readUInt32BE(0) !== 0x89504e47) throw new Error('Not a PNG: ' + file);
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
      } else if (colorType === 2) {
        const s = x * 3;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = 255;
      } else if (channels === 4) {
        const s = x * 4;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = cur[s + 3];
      } else if (channels === 2) {
        const s = x * 2;
        rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s]; rgba[o + 3] = cur[s + 1];
      } else if (channels === 1) {
        const g = cur[x];
        rgba[o] = rgba[o + 1] = rgba[o + 2] = g; rgba[o + 3] = 255;
      }
    }
    prev = cur;
  }
  return { w, h, rgba };
}
function makeTrimTexture(srcName, destName) {
  const src = decodePng(path.join(texDir, srcName));
  const out = new Uint8Array(src.w * src.h * 4);
  for (let y = 0; y < src.h; y++) {
    for (let x = 0; x < src.w; x++) {
      const o = (y * src.w + x) * 4;
      const edge = x === 0 || y === 0 || x === src.w - 1 || y === src.h - 1;
      const scale = edge ? 0.66 : 0.80;
      const warm = edge ? 0.94 : 0.98;
      out[o] = Math.max(0, Math.min(255, Math.round(src.rgba[o] * scale)));
      out[o + 1] = Math.max(0, Math.min(255, Math.round(src.rgba[o + 1] * scale * warm)));
      out[o + 2] = Math.max(0, Math.min(255, Math.round(src.rgba[o + 2] * scale * warm * 0.94)));
      out[o + 3] = src.rgba[o + 3];
    }
  }
  fs.writeFileSync(path.join(texDir, destName), encodePng(out, src.w, src.h));
}
function makeKitchenWaterTexture() {
  const size = 16;
  const rgba = new Uint8Array(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const o = (y * size + x) * 4;
      const wave = Math.sin((x + y * 0.55) * 0.9) * 0.5 + Math.sin((x * 0.35 - y) * 1.1) * 0.5;
      const h = 0.5 + 0.5 * wave;
      rgba[o] = Math.round(34 + 34 * h);
      rgba[o + 1] = Math.round(98 + 62 * h);
      rgba[o + 2] = Math.round(152 + 74 * h);
      rgba[o + 3] = 255;
      if ((x + y * 3) % 11 === 0) {
        rgba[o] = Math.min(255, rgba[o] + 32);
        rgba[o + 1] = Math.min(255, rgba[o + 1] + 36);
        rgba[o + 2] = Math.min(255, rgba[o + 2] + 30);
      }
    }
  }
  fs.writeFileSync(path.join(texDir, 'yule_kitchen_water.png'), encodePng(rgba, size, size));
}

const bounds = {};
copyMc('oak_planks.png', 'yule_furn_oak.png');
copyMc('spruce_planks.png', 'yule_furn_spruce.png');
copyMc('dark_oak_planks.png', 'yule_furn_dark_oak.png');
makeTrimTexture('yule_furn_oak.png', 'yule_furn_oak_trim.png');
makeTrimTexture('yule_furn_spruce.png', 'yule_furn_spruce_trim.png');
makeTrimTexture('yule_furn_dark_oak.png', 'yule_furn_dark_oak_trim.png');
copyMc('iron_block.png', 'yule_kitchen_metal.png');
makeKitchenWaterTexture();

const WOODS = [
  { key: 'oak', tex: 'yule_furn_oak.png', trim: 'yule_furn_oak_trim.png' },
  { key: 'spruce', tex: 'yule_furn_spruce.png', trim: 'yule_furn_spruce_trim.png' },
  { key: 'dark_oak', tex: 'yule_furn_dark_oak.png', trim: 'yule_furn_dark_oak_trim.png' }
];

function buildChair(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, 'yule_extra_red.png', 'yule_cozy_gold.png'];
  // Four chunky legs with side stretchers.
  addBox(b, 0, 3.0, 0, 3.0, 4.5, 7.2, 4.5, 8);
  addBox(b, 0, 11.5, 0, 3.0, 13.0, 7.2, 4.5, 8);
  addBox(b, 0, 3.0, 0, 11.5, 4.5, 7.2, 13.0, 8);
  addBox(b, 0, 11.5, 0, 11.5, 13.0, 7.2, 13.0, 8);
  addBox(b, 0, 3.0, 2.6, 4.5, 4.5, 3.7, 11.5, 8);
  addBox(b, 0, 11.5, 2.6, 4.5, 13.0, 3.7, 11.5, 8);
  // Seat frame, plush red cushion and gold piping.
  addBox(b, 0, 2.5, 7.0, 3.5, 13.5, 8.6, 13.2, 8);
  addBox(b, 1, 3.2, 8.6, 4.2, 12.8, 9.8, 12.8, 8);
  addBox(b, 2, 3.0, 9.1, 4.0, 13.0, 9.55, 4.55, 8);
  addBox(b, 2, 3.0, 9.1, 12.45, 13.0, 9.55, 13.0, 8);
  // Backrest posts, crest rail and three vertical slats.
  addBox(b, 0, 3.0, 8.6, 3.2, 4.5, 14.4, 4.8, 8);
  addBox(b, 0, 11.5, 8.6, 3.2, 13.0, 14.4, 4.8, 8);
  addBox(b, 0, 3.0, 12.8, 3.4, 13.0, 14.4, 4.8, 8);
  addBox(b, 0, 4.5, 9.4, 3.5, 5.9, 12.8, 4.5, 8);
  addBox(b, 0, 7.3, 9.4, 3.5, 8.7, 12.8, 4.5, 8);
  addBox(b, 0, 10.1, 9.4, 3.5, 11.5, 12.8, 4.5, 8);
  addBox(b, 2, 7.1, 13.1, 3.85, 8.9, 14.1, 4.35, 8);
  saveModel(`yule_chair_${wood.key}`, textures, b);
}

function buildPlainChair(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, wood.trim, 'yule_cozy_gold.png'];
  addBox(b, 0, 3.0, 0, 3.0, 4.5, 7.2, 4.5, 8);
  addBox(b, 0, 11.5, 0, 3.0, 13.0, 7.2, 4.5, 8);
  addBox(b, 0, 3.0, 0, 11.5, 4.5, 7.2, 13.0, 8);
  addBox(b, 0, 11.5, 0, 11.5, 13.0, 7.2, 13.0, 8);
  addBox(b, 1, 3.0, 2.6, 4.5, 4.5, 3.7, 11.5, 8);
  addBox(b, 1, 11.5, 2.6, 4.5, 13.0, 3.7, 11.5, 8);
  addBox(b, 0, 2.5, 7.0, 3.0, 13.5, 8.6, 13.2, 8);
  addBox(b, 1, 2.5, 7.7, 12.9, 13.5, 8.4, 13.4, 8);
  addBox(b, 0, 3.0, 8.6, 3.2, 4.5, 14.4, 4.8, 8);
  addBox(b, 0, 11.5, 8.6, 3.2, 13.0, 14.4, 4.8, 8);
  addBox(b, 0, 3.0, 12.8, 3.4, 13.0, 14.4, 4.8, 8);
  addBox(b, 0, 4.5, 9.0, 3.5, 5.9, 12.8, 4.5, 8);
  addBox(b, 0, 7.3, 9.0, 3.5, 8.7, 12.8, 4.5, 8);
  addBox(b, 0, 10.1, 9.0, 3.5, 11.5, 12.8, 4.5, 8);
  addBox(b, 2, 7.1, 13.1, 3.85, 8.9, 14.1, 4.35, 8);
  saveModel(`yule_chair_plain_${wood.key}`, textures, b);
}

function buildStool(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, 'yule_extra_gold.png', 'yule_cozy_gold.png'];
  addBox(b, 0, 3.0, 0, 3.0, 4.5, 6.0, 4.5, 8);
  addBox(b, 0, 11.5, 0, 3.0, 13.0, 6.0, 4.5, 8);
  addBox(b, 0, 3.0, 0, 11.5, 4.5, 6.0, 13.0, 8);
  addBox(b, 0, 11.5, 0, 11.5, 13.0, 6.0, 13.0, 8);
  addBox(b, 0, 3.0, 2.0, 4.5, 4.5, 3.0, 11.5, 8);
  addBox(b, 0, 11.5, 2.0, 4.5, 13.0, 3.0, 11.5, 8);
  addBox(b, 0, 2.5, 6.0, 3.0, 13.5, 7.4, 13.2, 8);
  addBox(b, 1, 3.2, 7.4, 3.8, 12.8, 8.8, 12.4, 8);
  addBox(b, 2, 3.0, 8.1, 3.6, 13.0, 8.55, 4.2, 8);
  saveModel(`yule_stool_${wood.key}`, textures, b);
}

function buildPlainStool(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, wood.trim, 'yule_cozy_gold.png'];
  addBox(b, 0, 3.0, 0, 3.0, 4.5, 6.0, 4.5, 8);
  addBox(b, 0, 11.5, 0, 3.0, 13.0, 6.0, 4.5, 8);
  addBox(b, 0, 3.0, 0, 11.5, 4.5, 6.0, 13.0, 8);
  addBox(b, 0, 11.5, 0, 11.5, 13.0, 6.0, 13.0, 8);
  addBox(b, 1, 3.0, 2.0, 4.5, 4.5, 3.0, 11.5, 8);
  addBox(b, 1, 11.5, 2.0, 4.5, 13.0, 3.0, 11.5, 8);
  addBox(b, 0, 2.5, 6.0, 2.5, 13.5, 7.4, 13.5, 8);
  addBox(b, 1, 2.5, 6.7, 12.8, 13.5, 7.3, 13.5, 8);
  addBox(b, 2, 7.1, 6.2, 7.0, 8.9, 7.1, 9.0, 8);
  saveModel(`yule_stool_plain_${wood.key}`, textures, b);
}

function buildTableTop(wood) {
  const b = makeBuilder();
  const textures = [wood.tex];
  // Full edge-to-edge tabletop at full block height (top at y=16) so it lines up with crates and kitchen counters.
  addBox(b, 0, 0.0, 14.0, 0.0, 16.0, 16.0, 16.0, 16);
  addBox(b, 0, 1.2, 13.2, 1.2, 14.8, 14.0, 14.8, 16);
  saveModel(`yule_table_top_${wood.key}`, textures, b);
}

function buildTableLeg(wood) {
  const b = makeBuilder();
  const textures = [wood.tex];
  addBox(b, 0, 0.5, 0, 0.5, 3.0, 14.0, 3.0, 8);
  saveModel(`yule_table_leg_${wood.key}`, textures, b);
}

function buildTableFull(wood) {
  const b = makeBuilder();
  const textures = [wood.tex];
  addBox(b, 0, 0.0, 14.0, 0.0, 16.0, 16.0, 16.0, 16);
  addBox(b, 0, 1.2, 13.2, 1.2, 14.8, 14.0, 14.8, 16);
  addBox(b, 0, 0.5, 0, 0.5, 3.0, 14.0, 3.0, 8);
  addBox(b, 0, 13.0, 0, 0.5, 15.5, 14.0, 3.0, 8);
  addBox(b, 0, 0.5, 0, 13.0, 3.0, 14.0, 15.5, 8);
  addBox(b, 0, 13.0, 0, 13.0, 15.5, 14.0, 15.5, 8);
  saveModel(`yule_furniture_table_${wood.key}`, textures, b);
}

function savePart(name, textures, builder) {
  const model = { name, bounds: builder.bounds.map(round), textures, quads: builder.quads };
  fs.writeFileSync(path.join(modelDir, name + '.json'), JSON.stringify(model) + '\n');
  return model.bounds;
}

// ---- improved commode/dresser crates: split into body + sliding drawers ----
function addCrateBody(b, width) {
  // Full-height wooden carcass and edge-to-edge top counter (top at y=16 like a furnace), no side stiles/gaps.
  addBox(b, 1, 0.0, 0.0, 0.0, width, 1.2, 15.2, 8);
  addBox(b, 0, 0.0, 1.2, 0.0, width, 15.0, 15.2, 16);
  addBox(b, 0, 0.0, 15.0, 0.0, width, 16.0, 16.0, 16);
}

function addCrateDrawer(b, x0, x1, y0, y1) {
  // Dark recessed surround makes each drawer read clearly against the plank carcass.
  addBox(b, 1, x0 - 0.5, y0 - 0.5, 15.22, x1 + 0.5, y1 + 0.5, 15.42, 16);
  addBox(b, 0, x0, y0, 15.42, x1, y1, 15.92, 16);
  addBox(b, 2, x0 + 0.6, y0 + 0.55, 15.92, x1 - 0.6, y0 + 0.85, 16.0, 16);
  addBox(b, 2, x0 + 0.6, y1 - 0.85, 15.92, x1 - 0.6, y1 - 0.55, 16.0, 16);
  const cx = (x0 + x1) * 0.5;
  addBox(b, 2, cx - 2.1, y0 + 1.7, 15.92, cx + 2.1, y0 + 2.35, 16.0, 16);
}

function buildCrate(wood) {
  const textures = [wood.tex, wood.trim, 'yule_cozy_gold.png'];
  const full = makeBuilder();
  addCrateBody(full, 16);
  addCrateDrawer(full, 1.2, 14.8, 2.2, 7.4);
  addCrateDrawer(full, 1.2, 14.8, 8.2, 13.6);
  saveModel(`yule_crate_${wood.key}`, textures, full);

  const body = makeBuilder();
  addCrateBody(body, 16);
  savePart(`yule_crate_body_${wood.key}`, textures, body);

  const drawers = makeBuilder();
  addCrateDrawer(drawers, 1.2, 14.8, 2.2, 7.4);
  addCrateDrawer(drawers, 1.2, 14.8, 8.2, 13.6);
  savePart(`yule_crate_drawers_${wood.key}`, textures, drawers);

  const fullDouble = makeBuilder();
  addCrateBody(fullDouble, 32);
  addCrateDrawer(fullDouble, 1.2, 15.2, 2.2, 7.4);
  addCrateDrawer(fullDouble, 16.8, 30.8, 2.2, 7.4);
  addCrateDrawer(fullDouble, 1.2, 15.2, 8.2, 13.6);
  addCrateDrawer(fullDouble, 16.8, 30.8, 8.2, 13.6);
  savePart(`yule_crate_double_${wood.key}`, textures, fullDouble);

  const bodyDouble = makeBuilder();
  addCrateBody(bodyDouble, 32);
  savePart(`yule_crate_double_body_${wood.key}`, textures, bodyDouble);

  const drawersDouble = makeBuilder();
  addCrateDrawer(drawersDouble, 1.2, 15.2, 2.2, 7.4);
  addCrateDrawer(drawersDouble, 16.8, 30.8, 2.2, 7.4);
  addCrateDrawer(drawersDouble, 1.2, 15.2, 8.2, 13.6);
  addCrateDrawer(drawersDouble, 16.8, 30.8, 8.2, 13.6);
  savePart(`yule_crate_double_drawers_${wood.key}`, textures, drawersDouble);
}

function kitchenTextures(wood) {
  return [
    wood.tex,
    wood.trim,
    'yule_cozy_gold.png',
    'yule_cozy_soot.png',
    'yule_kitchen_metal.png',
    'yule_kitchen_water.png',
    'yule_extra_white.png'
  ];
}

function addKitchenCarcass(b) {
  // Clean full-width body and edge-to-edge top; no dark side stiles so adjacent kitchen blocks meet seamlessly.
  addBox(b, 1, 0.0, 0.0, 0.0, 16.0, 1.2, 15.2, 8);
  addBox(b, 0, 0.0, 1.2, 0.0, 16.0, 15.0, 15.2, 16);
  addBox(b, 0, 0.0, 15.0, 0.0, 16.0, 16.0, 16.0, 16);
}

function addDarkCavity(b, y0, y1, shelves = []) {
  addBox(b, 3, 1.0, y0, 15.2, 15.0, y1, 15.28, 8);
  for (const sy of shelves) {
    addBox(b, 0, 1.1, sy, 15.28, 14.9, sy + 0.55, 15.65, 8);
  }
}

function addDrawerFront(b, x0, x1, y0, y1, zFront = 15.2) {
  addBox(b, 1, x0 - 0.5, y0 - 0.5, zFront + 0.02, x1 + 0.5, y1 + 0.5, zFront + 0.22, 16);
  addBox(b, 0, x0, y0, zFront + 0.22, x1, y1, zFront + 0.74, 16);
  const cx = (x0 + x1) * 0.5;
  addBox(b, 2, cx - 2.1, (y0 + y1) * 0.5 - 0.35, zFront + 0.74, cx + 2.1, (y0 + y1) * 0.5 + 0.35, zFront + 0.80, 16);
}

function addKitchenDoorPanel(b, x0, y0, x1, y1, knobX0, knobX1, knobY0, knobY1) {
  addBox(b, 1, x0 - 0.3, y0 - 0.3, 15.35, x1 + 0.3, y1 + 0.3, 15.53, 16);
  addBox(b, 0, x0, y0, 15.53, x1, y1, 15.95, 16);
  addBox(b, 2, knobX0, knobY0, 15.95, knobX1, knobY1, 16.0, 16);
}

function buildKitchenVariant(wood, style) {
  const textures = kitchenTextures(wood);
  const key = `${style}_${wood.key}`;
  const full = makeBuilder();
  const body = makeBuilder();
  const drawer = makeBuilder();
  const doorL = makeBuilder();
  const doorR = makeBuilder();
  let hasDrawer = false;
  let hasDoors = false;

  function addBodyBase(b) {
    addKitchenCarcass(b);
  }

  if (style === 'counter') {
    // Plain kitchen table/counter module: full-height clean plank block with no drawers or cabinet front.
    addBodyBase(full);
    addBodyBase(body);
  } else if (style === 'drawers') {
    addBodyBase(full);
    addBodyBase(body);
    for (const [y0, y1] of [[1.8, 5.3], [5.7, 9.2], [9.6, 14.2]]) {
      addDrawerFront(full, 1.0, 15.0, y0, y1);
      addDrawerFront(drawer, 1.0, 15.0, y0, y1);
    }
    hasDrawer = true;
  } else if (style === 'doors') {
    addBodyBase(full);
    addBodyBase(body);
    addDarkCavity(full, 1.8, 13.8, [4.6, 9.2]);
    addDarkCavity(body, 1.8, 13.8, [4.6, 9.2]);
    addKitchenDoorPanel(full, 1.0, 1.8, 7.55, 13.8, 6.75, 7.25, 6.4, 7.8);
    addKitchenDoorPanel(full, 8.45, 1.8, 15.0, 13.8, 8.75, 9.25, 6.4, 7.8);
    addKitchenDoorPanel(doorL, 1.0, 1.8, 7.55, 13.8, 6.75, 7.25, 6.4, 7.8);
    addKitchenDoorPanel(doorR, 8.45, 1.8, 15.0, 13.8, 8.75, 9.25, 6.4, 7.8);
    hasDoors = true;
  } else if (style === 'hybrid') {
    addBodyBase(full);
    addBodyBase(body);
    addDarkCavity(full, 1.8, 8.8, [4.9]);
    addDarkCavity(body, 1.8, 8.8, [4.9]);
    addDrawerFront(full, 1.0, 15.0, 9.4, 14.2);
    addDrawerFront(drawer, 1.0, 15.0, 9.4, 14.2);
    addKitchenDoorPanel(full, 1.0, 1.8, 7.55, 8.8, 6.75, 7.25, 4.6, 5.8);
    addKitchenDoorPanel(full, 8.45, 1.8, 15.0, 8.8, 8.75, 9.25, 4.6, 5.8);
    addKitchenDoorPanel(doorL, 1.0, 1.8, 7.55, 8.8, 6.75, 7.25, 4.6, 5.8);
    addKitchenDoorPanel(doorR, 8.45, 1.8, 15.0, 8.8, 8.75, 9.25, 4.6, 5.8);
    hasDrawer = true;
    hasDoors = true;
  } else if (style === 'sink') {
    // Sink cabinet: cabinet base with doors and a split countertop around a steel basin with water and a tap.
    for (const b of [full, body]) {
      addBox(b, 1, 0.0, 0.0, 0.0, 16.0, 1.2, 15.2, 8);
      addBox(b, 0, 0.0, 1.2, 0.0, 16.0, 14.6, 15.2, 16);
      addBox(b, 0, 0.0, 14.6, 12.2, 16.0, 16.0, 16.0, 16);
      addBox(b, 0, 0.0, 14.6, 0.0, 16.0, 16.0, 4.4, 16);
      addBox(b, 0, 0.0, 14.6, 4.4, 4.2, 16.0, 12.2, 16);
      addBox(b, 0, 11.8, 14.6, 4.4, 16.0, 16.0, 12.2, 16);
      addBox(b, 4, 4.2, 13.8, 4.4, 11.8, 14.85, 12.2, 8);
      addBox(b, 5, 4.6, 14.85, 4.8, 11.4, 15.25, 11.8, 8);
      addBox(b, 4, 7.25, 14.6, 4.3, 8.75, 16.0, 5.1, 8);
      addBox(b, 4, 7.25, 15.35, 5.1, 8.75, 16.0, 6.4, 8);
    }
    addDarkCavity(full, 1.8, 13.4, [4.6, 9.2]);
    addDarkCavity(body, 1.8, 13.4, [4.6, 9.2]);
    addKitchenDoorPanel(full, 1.0, 1.8, 7.55, 13.4, 6.75, 7.25, 6.2, 7.6);
    addKitchenDoorPanel(full, 8.45, 1.8, 15.0, 13.4, 8.75, 9.25, 6.2, 7.6);
    addKitchenDoorPanel(doorL, 1.0, 1.8, 7.55, 13.4, 6.75, 7.25, 6.2, 7.6);
    addKitchenDoorPanel(doorR, 8.45, 1.8, 15.0, 13.4, 8.75, 9.25, 6.2, 7.6);
    hasDoors = true;
  }

  const boundsFull = saveModel(`yule_kitchen_${key}`, textures, full);
  savePart(`yule_kitchen_body_${key}`, textures, body);
  if (hasDrawer) savePart(`yule_kitchen_drawer_${key}`, textures, drawer);
  if (hasDoors) {
    savePart(`yule_kitchen_door_left_${key}`, textures, doorL);
    savePart(`yule_kitchen_door_right_${key}`, textures, doorR);
  }
  return boundsFull;
}

// ---- wall-mounted kitchen cabinets (drawers, doors, hybrid) ----
function addWallBody(b, cavityY0, cavityY1, shelves) {
  // Clean full-width cabinet back/body without vertical stiles that would show as gaps between cabinets.
  addBox(b, 0, 0.0, 0.6, 0.0, 16.0, 15.4, 7.4, 16);
  addBox(b, 1, 0.0, 0.0, 0.0, 16.0, 0.8, 7.9, 8);
  addBox(b, 1, 0.0, 15.2, 0.0, 16.0, 16.0, 8.2, 8);
  if (cavityY0 != null) {
    addBox(b, 3, 1.0, cavityY0, 7.4, 15.0, cavityY1, 7.48, 8);
    for (const sy of shelves || []) {
      addBox(b, 0, 1.1, sy, 7.48, 14.9, sy + 0.45, 7.82, 8);
    }
  }
}

function addWallDrawer(b, y0, y1) {
  addBox(b, 1, 0.5, y0 - 0.5, 7.42, 15.5, y1 + 0.5, 7.62, 16);
  addBox(b, 0, 1.0, y0, 7.62, 15.0, y1, 8.02, 16);
  addBox(b, 2, 5.9, (y0 + y1) * 0.5 - 0.3, 8.02, 10.1, (y0 + y1) * 0.5 + 0.3, 8.17, 16);
}

function addWallDoorPanel(b, x0, y0, x1, y1, knobX0, knobX1, knobY0, knobY1) {
  addBox(b, 1, x0 - 0.3, y0 - 0.3, 7.65, x1 + 0.3, y1 + 0.3, 7.83, 16);
  addBox(b, 0, x0, y0, 7.83, x1, y1, 8.18, 16);
  addBox(b, 2, knobX0, knobY0, 8.18, knobX1, knobY1, 8.28, 16);
}

function buildWallCabinet(wood, style) {
  const textures = kitchenTextures(wood);
  const key = `${style}_${wood.key}`;
  const full = makeBuilder();
  const body = makeBuilder();
  const drawer = makeBuilder();
  const doorL = makeBuilder();
  const doorR = makeBuilder();
  let hasDrawer = false;
  let hasDoors = false;

  if (style === 'drawers') {
    addWallBody(full, null, null, []);
    addWallBody(body, null, null, []);
    for (const [y0, y1] of [[1.6, 7.4], [8.2, 14.4]]) {
      addWallDrawer(full, y0, y1);
      addWallDrawer(drawer, y0, y1);
    }
    hasDrawer = true;
  } else if (style === 'doors') {
    addWallBody(full, 1.4, 14.4, [6.2]);
    addWallBody(body, 1.4, 14.4, [6.2]);
    addWallDoorPanel(full, 1.0, 1.4, 7.55, 14.4, 6.75, 7.25, 5.2, 6.4);
    addWallDoorPanel(full, 8.45, 1.4, 15.0, 14.4, 8.75, 9.25, 5.2, 6.4);
    addWallDoorPanel(doorL, 1.0, 1.4, 7.55, 14.4, 6.75, 7.25, 5.2, 6.4);
    addWallDoorPanel(doorR, 8.45, 1.4, 15.0, 14.4, 8.75, 9.25, 5.2, 6.4);
    hasDoors = true;
  } else if (style === 'hybrid') {
    addWallBody(full, 1.4, 8.8, [4.6]);
    addWallBody(body, 1.4, 8.8, [4.6]);
    addWallDrawer(full, 9.2, 14.4);
    addWallDrawer(drawer, 9.2, 14.4);
    addWallDoorPanel(full, 1.0, 1.4, 7.55, 8.8, 6.75, 7.25, 4.2, 5.2);
    addWallDoorPanel(full, 8.45, 1.4, 15.0, 8.8, 8.75, 9.25, 4.2, 5.2);
    addWallDoorPanel(doorL, 1.0, 1.4, 7.55, 8.8, 6.75, 7.25, 4.2, 5.2);
    addWallDoorPanel(doorR, 8.45, 1.4, 15.0, 8.8, 8.75, 9.25, 4.2, 5.2);
    hasDrawer = true;
    hasDoors = true;
  }

  const boundsFull = saveModel(`yule_wall_cabinet_${key}`, textures, full);
  savePart(`yule_wall_cabinet_body_${key}`, textures, body);
  if (hasDrawer) savePart(`yule_wall_cabinet_drawer_${key}`, textures, drawer);
  if (hasDoors) {
    savePart(`yule_wall_cabinet_door_left_${key}`, textures, doorL);
    savePart(`yule_wall_cabinet_door_right_${key}`, textures, doorR);
  }
  return boundsFull;
}

for (const wood of WOODS) {
  buildChair(wood);
  buildPlainChair(wood);
  buildStool(wood);
  buildPlainStool(wood);
  buildTableTop(wood);
  buildTableLeg(wood);
  buildTableFull(wood);
  buildCrate(wood);
  for (const style of ['counter', 'drawers', 'doors', 'hybrid', 'sink']) {
    buildKitchenVariant(wood, style);
  }
  for (const style of ['drawers', 'doors', 'hybrid']) {
    buildWallCabinet(wood, style);
  }
}

// Chair connector rail: from the block centre toward +X; rotated in the renderer.
{
  const b = makeBuilder();
  const textures = ['yule_furn_dark_oak.png', 'yule_cozy_gold.png'];
  addBox(b, 0, 7.5, 7.5, 8.0, 16.0, 9.0, 8.6, 8);
  addBox(b, 1, 15.2, 7.0, 7.2, 16.0, 9.5, 8.8, 8);
  saveModel('yule_chair_rail', textures, b);
}

// Enlarged multi-block decorations: scale existing baked models to block-grid spans.
function transformModel(model, outName, vertexFn) {
  const outModel = { name: outName, bounds: [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity], textures: model.textures, quads: [] };
  for (const q of model.quads) {
    const v = q.v.map(vertexFn).map(p => p.map(round));
    for (const p of v) {
      for (let i = 0; i < 3; i++) {
        outModel.bounds[i] = Math.min(outModel.bounds[i], p[i]);
        outModel.bounds[3 + i] = Math.max(outModel.bounds[3 + i], p[i]);
      }
    }
    outModel.quads.push({ ...q, v });
  }
  outModel.bounds = outModel.bounds.map(round);
  fs.writeFileSync(path.join(modelDir, outName + '.json'), JSON.stringify(outModel) + '\n');
  bounds[outName] = outModel.bounds;
  return outModel;
}

// Non-uniform stretch used by small single-block variants and the existing snowman/spruce silhouettes.
function resizeModel(sourceName, outName, target, referenceBounds) {
  const model = JSON.parse(fs.readFileSync(path.join(modelDir, sourceName + '.json'), 'utf8'));
  const src = referenceBounds || model.bounds;
  const sx = target.width / (src[3] - src[0]);
  const sy = target.height / (src[4] - src[1]);
  const sz = target.depth / (src[5] - src[2]);
  return transformModel(model, outName, p => [
    target.minX + (p[0] - src[0]) * sx,
    target.minY + (p[1] - src[1]) * sy,
    target.minZ + (p[2] - src[2]) * sz
  ]);
}

// Uniform fit inside a target box, optionally rotating the source 90 degrees around Y first. Keeps natural
// proportions so enlarged houses and sleds no longer look stretched or narrow.
function resizeUniform(sourceName, outName, opts) {
  const model = JSON.parse(fs.readFileSync(path.join(modelDir, sourceName + '.json'), 'utf8'));
  const rotate = opts.rotateY90 === true;
  const raw = model.quads.map(q => q.v.map(p => (rotate ? [p[2], p[1], 16.0 - p[0]] : p.slice())));
  const src = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
  for (const quad of raw) {
    for (const p of quad) {
      for (let i = 0; i < 3; i++) {
        src[i] = Math.min(src[i], p[i]);
        src[3 + i] = Math.max(src[3 + i], p[i]);
      }
    }
  }
  const scale = Math.min(opts.width / (src[3] - src[0]), opts.height / (src[4] - src[1]), opts.depth / (src[5] - src[2]));
  const cx = (src[0] + src[3]) * 0.5;
  const cz = (src[2] + src[5]) * 0.5;
  const outCx = opts.centerX;
  const outCz = opts.centerZ;
  const outModel = { name: outName, bounds: [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity], textures: model.textures, quads: [] };
  model.quads.forEach((q, qi) => {
    const v = raw[qi].map(p => [
      round(outCx + (p[0] - cx) * scale),
      round(opts.minY + (p[1] - src[1]) * scale),
      round(outCz + (p[2] - cz) * scale)
    ]);
    for (const p of v) {
      for (let i = 0; i < 3; i++) {
        outModel.bounds[i] = Math.min(outModel.bounds[i], p[i]);
        outModel.bounds[3 + i] = Math.max(outModel.bounds[3 + i], p[i]);
      }
    }
    outModel.quads.push({ ...q, v });
  });
  outModel.bounds = outModel.bounds.map(round);
  fs.writeFileSync(path.join(modelDir, outName + '.json'), JSON.stringify(outModel) + '\n');
  bounds[outName] = outModel.bounds;
  return outModel;
}

// Proper 2x2-footprint firewood pile: three staggered rows of horizontal logs with bark sides and log-end caps.
function buildFirewoodBig() {
  copyMc('spruce_log.png', 'yule_cozy_spruce_log.png');
  copyMc('spruce_log_top.png', 'yule_cozy_spruce_log_top.png');
  const b = makeBuilder();
  const textures = ['yule_cozy_spruce_log.png', 'yule_cozy_spruce_log_top.png'];
  const addLog = (x0, y0, z0, x1, y1, z1) => {
    const tile = 16;
    const w = (x1 - x0) / tile;
    const h = (y1 - y0) / tile;
    const d = (z1 - z0) / tile;
    const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
    // Long bark sides.
    b.addQuad(0, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), [0, 0, -1]);
    b.addQuad(0, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), [0, 0, 1]);
    b.addQuad(0, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), [1, 0, 0]);
    b.addQuad(0, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), [-1, 0, 0]);
    b.addQuad(0, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), [0, 1, 0]);
    b.addQuad(0, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), [0, -1, 0]);
    // Circular-looking log-end caps.
    b.addQuad(1, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], [[0, 0], [1, 0], [1, 1], [0, 1]], [0, 0, -1]);
    b.addQuad(1, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], [[0, 0], [1, 0], [1, 1], [0, 1]], [0, 0, 1]);
  };
  const logSize = 4.95;
  const gap = 0.35;
  const cols = 5;
  const rows = 3;
  const totalW = cols * logSize + (cols - 1) * gap;
  const startX = (32.0 - totalW) * 0.5;
  for (let row = 0; row < rows; row++) {
    for (let col = 0; col < cols; col++) {
      const x0 = startX + col * (logSize + gap);
      const y0 = row * logSize;
      // Middle row is slightly recessed in Z, top row uses shorter logs to break up the silhouette.
      const inset = row === 1 ? 0.8 : row === 2 ? 1.4 : 0.0;
      addLog(x0, y0, 1.0 + inset, x0 + logSize, y0 + logSize, 31.0 - inset);
    }
  }
  // One extra top log for a natural uneven pile (still under 16px tall so the 2x1x2 footprint fits one cell high).
  const topY = rows * logSize;
  addLog(13.5, topY, 5.0, 13.5 + logSize, topY + 0.95, 27.5);
  saveModel('yule_firewood_big', textures, b);
}

// Sled: rotate the source so its long axis runs along X (2 blocks long), natural width/depth, 1 block deep.
resizeUniform('yule_sled', 'yule_sled_big', {
  rotateY90: true,
  width: 29.0,
  height: 15.5,
  depth: 14.5,
  centerX: 16.0,
  centerZ: 8.0,
  minY: 0.0
});
// Snowman stays 1x2 cells; body and arm share the same transform so the renderer can wave the arm.
const snowmanRef = JSON.parse(fs.readFileSync(path.join(modelDir, 'yule_snowman.json'), 'utf8')).bounds;
const snowmanTarget = { width: 13, height: 30, depth: 11, minX: 1.5, minY: 0, minZ: 2.5 };
resizeModel('yule_snowman', 'yule_snowman_big', snowmanTarget, snowmanRef);
resizeModel('yule_snowman_body', 'yule_snowman_big_body', snowmanTarget, snowmanRef);
resizeModel('yule_snowman_arm', 'yule_snowman_big_arm', snowmanTarget, snowmanRef);
buildFirewoodBig();
// Gingerbread house: natural proportions fitted into a 2x2 footprint, 2 blocks tall.
resizeUniform('yule_gingerbread_house', 'yule_gingerbread_house_big', {
  width: 29.0,
  height: 30.0,
  depth: 29.0,
  centerX: 16.0,
  centerZ: 16.0,
  minY: 0.0
});
resizeModel('yule_mini_spruce', 'yule_mini_spruce_big', { width: 14, height: 30, depth: 12, minX: 1, minY: 0, minZ: 2 });

// Clean holiday-table models without the old source model's overlapping glass/quartz layers (Z-fighting).
// Single 1x1 block and merged 2x2 structure use the same oak top + dark-oak legs design.
function buildHolidayTableModel(name, size) {
  const b = makeBuilder();
  const textures = ['yule_furn_oak.png', 'yule_furn_dark_oak.png', 'yule_cozy_gold.png'];
  const leg = size === 16 ? 2.2 : 2.6;
  const inset = size === 16 ? 0.8 : 1.4;
  // Legs at the outer corners.
  addBox(b, 1, inset, 0, inset, inset + leg, 14.0, inset + leg, 8);
  addBox(b, 1, size - inset - leg, 0, inset, size - inset, 14.0, inset + leg, 8);
  addBox(b, 1, inset, 0, size - inset - leg, inset + leg, 14.0, size - inset, 8);
  addBox(b, 1, size - inset - leg, 0, size - inset - leg, size - inset, 14.0, size - inset, 8);
  // Apron rails under the tabletop.
  addBox(b, 1, leg + inset, 12.6, inset * 0.7, size - leg - inset, 14.0, inset * 0.7 + 0.9, 8);
  addBox(b, 1, leg + inset, 12.6, size - inset * 0.7 - 0.9, size - leg - inset, 14.0, size - inset * 0.7, 8);
  // Full edge-to-edge plank top.
  addBox(b, 0, 0.0, 14.0, 0.0, size, 16.0, size, 16);
  // Thin gold trim around the tabletop edge.
  addBox(b, 2, 0.2, 14.6, 0.2, size - 0.2, 15.4, 0.5, 16);
  addBox(b, 2, 0.2, 14.6, size - 0.5, size - 0.2, 15.4, size - 0.2, 16);
  addBox(b, 2, 0.2, 14.6, 0.5, 0.5, 15.4, size - 0.5, 16);
  addBox(b, 2, size - 0.5, 14.6, 0.5, size - 0.2, 15.4, size - 0.5, 16);
  saveModel(name, textures, b);
}
buildHolidayTableModel('yule_table', 16);
buildHolidayTableModel('yule_table_2x2', 32);

console.log('Generated furniture and enlarged decor models. Bounds:');
for (const [name, b] of Object.entries(bounds)) {
  console.log(`${name}: ${b.map((v, i) => (i < 3 ? Math.max(0, v) : Math.min(16 * 2, v)) / 16).map(v => v.toFixed(4) + 'F').join(', ')}`);
}
