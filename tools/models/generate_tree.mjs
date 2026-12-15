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
const SIDES = 8;

// Keep in sync with RenderYuleTree.TIERS: y0, y1, bottom radius, top radius (model pixels).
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
  const topBoost = Math.max(0, n[1]) * 0.04;
  return Math.max(0, Math.min(1, 0.62 + 0.38 * diffuse + topBoost));
}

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
    uv: uvs.map(uv => uv.map(v => Math.round(v * 100000) / 100000)),
    s: round(shadeForQuad(vertices, preferNormal))
  });
}

function ringPoint(angle, radius, y) {
  return [CENTER + Math.cos(angle) * radius, y, CENTER + Math.sin(angle) * radius];
}

const fullUv = [[0, 0], [1, 0], [1, 1], [0, 1]];

// Trunk: a narrow spruce log column visible beneath the lowest tier.
const trunkHalf = 1.15;
const tx0 = CENTER - trunkHalf, tx1 = CENTER + trunkHalf;
const tz0 = CENTER - trunkHalf, tz1 = CENTER + trunkHalf;
const trunkY0 = 0, trunkY1 = 5;
// texture 1 = spruce log
addQuad(1, [[tx1, trunkY1, tz0], [tx0, trunkY1, tz0], [tx0, trunkY0, tz0], [tx1, trunkY0, tz0]], fullUv, [0, 0, -1]);
addQuad(1, [[tx0, trunkY1, tz1], [tx1, trunkY1, tz1], [tx1, trunkY0, tz1], [tx0, trunkY0, tz1]], fullUv, [0, 0, 1]);
addQuad(1, [[tx1, trunkY1, tz1], [tx1, trunkY1, tz0], [tx1, trunkY0, tz0], [tx1, trunkY0, tz1]], fullUv, [1, 0, 0]);
addQuad(1, [[tx0, trunkY1, tz0], [tx0, trunkY1, tz1], [tx0, trunkY0, tz1], [tx0, trunkY0, tz0]], fullUv, [-1, 0, 0]);

// Layered octagonal fir tiers. Each tier overlaps the next one, giving a stepped branch silhouette.
const offset = Math.PI / SIDES;
for (const tier of TIERS) {
  for (let i = 0; i < SIDES; i++) {
    const a0 = offset + (Math.PI * 2 * i) / SIDES;
    const a1 = offset + (Math.PI * 2 * (i + 1)) / SIDES;
    const p00 = ringPoint(a0, tier.r0, tier.y0);
    const p10 = ringPoint(a1, tier.r0, tier.y0);
    const p11 = ringPoint(a1, tier.r1, tier.y1);
    const p01 = ringPoint(a0, tier.r1, tier.y1);
    const midAngle = (a0 + a1) * 0.5;
    addQuad(0, [p00, p01, p11, p10], fullUv, [Math.cos(midAngle), 0, Math.sin(midAngle)]);
  }
  // Underside ring so the tier reads as a solid branch layer when seen from below.
  const innerR = Math.max(0.45, tier.r0 * 0.22);
  const innerY = tier.y0 + 0.9;
  for (let i = 0; i < SIDES; i++) {
    const a0 = offset + (Math.PI * 2 * i) / SIDES;
    const a1 = offset + (Math.PI * 2 * (i + 1)) / SIDES;
    const outer0 = ringPoint(a0, tier.r0, tier.y0);
    const outer1 = ringPoint(a1, tier.r0, tier.y0);
    const inner1 = ringPoint(a1, innerR, innerY);
    const inner0 = ringPoint(a0, innerR, innerY);
    addQuad(0, [outer0, inner0, inner1, outer1], fullUv, [0, -1, 0]);
  }
}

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
      } else {
        const s = x * channels;
        if (channels === 4) {
          rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = cur[s + 3];
        } else if (channels === 3) {
          rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = 255;
        } else if (channels === 2) {
          rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s]; rgba[o + 3] = cur[s + 1];
        } else {
          rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s]; rgba[o + 3] = 255;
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
  const tint = [122, 178, 104]; // evergreen foliage colour for 1.7.10, which does not tint textures at runtime.
  const out = new Uint8Array(src.rgba);
  for (let i = 0; i < out.length; i += 4) {
    out[i] = Math.round((out[i] * tint[0]) / 255);
    out[i + 1] = Math.round((out[i + 1] * tint[1]) / 255);
    out[i + 2] = Math.round((out[i + 2] * tint[2]) / 255);
  }
  return encodePng(out, src.w, src.h);
}

quads.sort((a, b) => a.t - b.t);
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
fs.copyFileSync(path.join(mcTextures, 'spruce_log.png'), path.join(outTexDir, 'yule_tree_1.png'));
console.log(`yule_tree: ${quads.length} quads, 2 texture(s), bounds ${model.bounds.map(v => v.toFixed(2)).join(', ')}`);
