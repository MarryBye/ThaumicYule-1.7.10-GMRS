#!/usr/bin/env node
/*
 * Generates Thaum-Yolka foliage paint textures (from the generated leaf sheet) and crisp 16x16 paint-can item icons.
 * Run after generate_tree.mjs; run from the mod repository root: node tools/models/generate_paint_assets.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const itemIconDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/items');

// Keep meta order in sync with YulePaintRegistry.java.
const PAINTS = [
  { id: 'green', color: [92, 154, 88], rare: false },
  { id: 'blue', color: [58, 106, 196], rare: false },
  { id: 'cyan', color: [54, 186, 204], rare: false },
  { id: 'gold', color: [226, 178, 62], rare: false },
  { id: 'silver', color: [188, 196, 204], rare: false },
  { id: 'crimson', color: [176, 42, 54], rare: false },
  { id: 'purple', color: [134, 86, 198], rare: false },
  { id: 'frost', color: [206, 238, 246], rare: false },
  { id: 'aurora', pattern: 'aurora', rare: true },
  { id: 'sunset', pattern: 'sunset', rare: true },
  { id: 'dots', pattern: 'dots', rare: true },
  { id: 'candy', pattern: 'candy', rare: true },
  { id: 'royal', pattern: 'royal', rare: true },
  { id: 'rainbow', pattern: 'rainbow', rare: true },
  { id: 'midnight', pattern: 'midnight', rare: true }
];

function decodePng(file) {
  const b = fs.readFileSync(file);
  if (b.length < 24 || b.readUInt32BE(0) !== 0x89504e47) throw new Error('Not a PNG: ' + file);
  let pos = 8, w = 0, h = 0, bitDepth = 0, colorType = 0;
  const idat = [];
  let palette = null;
  let transparency = null;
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
  const channels = colorType === 6 ? 4 : colorType === 2 ? 3 : colorType === 0 ? 1 : colorType === 4 ? 2 : 0;
  const indexed = colorType === 3;
  if ((!indexed && (bitDepth !== 8 || !channels)) || (indexed && ![1, 2, 4, 8].includes(bitDepth))) {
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
        const g = cur[x];
        const transparent =
          transparency && transparency.length >= 2 && g === ((transparency[0] << 8) | transparency[1]);
        rgba[o] = rgba[o + 1] = rgba[o + 2] = g;
        rgba[o + 3] = transparent ? 0 : 255;
      } else if (colorType === 2) {
        const s = x * 3;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2];
        const transparent = transparency && transparency.length >= 6 &&
          cur[s] === transparency[1] && cur[s + 1] === transparency[3] && cur[s + 2] === transparency[5];
        rgba[o + 3] = transparent ? 0 : 255;
      } else if (channels === 4) {
        const s = x * 4;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = cur[s + 3];
      } else {
        const s = x * 2;
        rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s];
        rgba[o + 3] = cur[s + 1];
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

const frac = v => v - Math.floor(v);
const clamp255 = v => Math.max(0, Math.min(255, Math.round(v)));
const mix = (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];
function cyclicMix(stops, t) {
  const scaled = frac(t) * stops.length;
  const i = Math.floor(scaled) % stops.length;
  const j = (i + 1) % stops.length;
  return mix(stops[i], stops[j], scaled - Math.floor(scaled));
}
function hsvHue(h, s, v) {
  const f = (n) => {
    const k = (n + h * 6) % 6;
    return v - v * s * Math.max(0, Math.min(k, 4 - k, 1));
  };
  return [f(5) * 255, f(3) * 255, f(1) * 255];
}

const AURORA = [[54, 108, 224], [62, 206, 218], [142, 82, 218], [86, 224, 156]];
const SUNSET = [[204, 48, 64], [250, 156, 64], [242, 208, 104], [142, 66, 176]];
const CANDY = [[204, 48, 58], [246, 238, 224]];
const ROYAL = [[44, 78, 176], [246, 206, 98]];

function patternColor(def, x, y, size) {
  if (def.color) return def.color;
  const u = x / size;
  const v = y / size;
  switch (def.pattern) {
    case 'aurora':
      return cyclicMix(AURORA, frac(u + v));
    case 'sunset':
      return cyclicMix(SUNSET, frac(u + v * 2));
    case 'rainbow':
      return hsvHue(frac(u + v), 0.72, 1.0);
    case 'dots': {
      const cell = size / 4;
      const cx = (x % cell) - cell / 2 + 0.5;
      const cy = (y % cell) - cell / 2 + 0.5;
      const d = Math.hypot(cx, cy);
      if (d < cell * 0.17) return [255, 244, 202];
      if (d < cell * 0.3) return [246, 204, 112];
      return [150, 36, 48];
    }
    case 'midnight': {
      const cell = size / 4;
      const cx = Math.floor(x / cell);
      const cy = Math.floor(y / cell);
      const px = (x % cell) - cell / 2 + 0.5;
      const py = (y % cell) - cell / 2 + 0.5;
      const d = Math.hypot(px, py);
      if (((cx + cy) & 1) === 0 && d < cell * 0.2) return [255, 236, 168];
      if (((cx * 3 + cy) & 3) === 1 && d < cell * 0.12) return [210, 226, 255];
      return [24, 32, 78];
    }
    case 'candy': {
      const period = size / 4;
      const phase = ((x + y) % period) / period;
      return phase < 0.5 ? CANDY[0] : CANDY[1];
    }
    case 'royal': {
      const period = size / 4;
      const phase = ((x * 2 + y) % period) / period;
      return phase < 0.5 ? ROYAL[0] : ROYAL[1];
    }
    default:
      return [100, 160, 100];
  }
}

fs.mkdirSync(texDir, { recursive: true });
fs.mkdirSync(itemIconDir, { recursive: true });

const baseFile = path.join(texDir, 'yule_tree_0.png');
if (!fs.existsSync(baseFile)) {
  throw new Error('Run generate_tree.mjs before generate_paint_assets.mjs');
}
const base = decodePng(baseFile);
let sum = 0, count = 0;
for (let i = 0; i < base.w * base.h; i++) {
  const o = i * 4;
  if (base.rgba[o + 3] === 0) continue;
  sum += 0.299 * base.rgba[o] + 0.587 * base.rgba[o + 1] + 0.114 * base.rgba[o + 2];
  count++;
}
const avgLuma = Math.max(1, sum / Math.max(1, count));

for (const def of PAINTS) {
  const out = new Uint8Array(base.w * base.h * 4);
  for (let y = 0; y < base.h; y++) {
    for (let x = 0; x < base.w; x++) {
      const o = (y * base.w + x) * 4;
      const alpha = base.rgba[o + 3];
      if (alpha === 0) {
        out[o + 3] = 0;
        continue;
      }
      const luma = 0.299 * base.rgba[o] + 0.587 * base.rgba[o + 1] + 0.114 * base.rgba[o + 2];
      const factor = Math.max(0.6, Math.min(1.36, luma / avgLuma));
      const target = patternColor(def, x, y, base.w);
      out[o] = clamp255(target[0] * factor);
      out[o + 1] = clamp255(target[1] * factor);
      out[o + 2] = clamp255(target[2] * factor);
      out[o + 3] = alpha;
    }
  }
  fs.writeFileSync(path.join(texDir, `yule_tree_paint_${def.id}.png`), encodePng(out, base.w, base.h));
}

// 16x16 JAPPA-inspired paint can icons: crisp outline, metal lid and handle, shaded paint body showing the colour or
// rare pattern, with tiny gold glints for rare paints.
function makePaintIcon(def) {
  const size = 16;
  const buf = new Uint8Array(size * size * 4);
  const set = (x, y, c, a = 255) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    buf[o] = clamp255(c[0]); buf[o + 1] = clamp255(c[1]); buf[o + 2] = clamp255(c[2]); buf[o + 3] = a;
  };
  const blend = (c, other, t) => mix(c, other, t);
  const outline = [30, 34, 40];
  const metalDark = [84, 92, 104];
  const metal = [154, 164, 176];
  const metalLight = [206, 214, 224];
  // Handle arc.
  for (const [x, y] of [[6, 1], [7, 1], [8, 1], [9, 1], [5, 2], [10, 2], [4, 3], [11, 3]]) set(x, y, outline);
  for (const [x, y] of [[6, 2], [9, 2]]) set(x, y, metalLight);
  // Lid rim.
  for (let x = 3; x <= 12; x++) {
    set(x, 4, x === 3 || x === 12 ? outline : metalLight);
    set(x, 5, x === 3 || x === 12 ? outline : metalDark);
  }
  if (def.rare) {
    set(4, 4, [255, 224, 124]);
    set(11, 4, [255, 224, 124]);
    set(12, 2, [255, 246, 190]);
    set(13, 3, [255, 224, 124]);
  } else {
    set(5, 4, metal);
    set(10, 4, metal);
  }
  // Paint can body with painted fill and simple directional shading.
  for (let y = 6; y <= 13; y++) {
    for (let x = 3; x <= 12; x++) {
      if (x === 3 || x === 12 || y === 13) {
        set(x, y, outline);
        continue;
      }
      const baseColor = patternColor(def, x, y, size);
      let f = 1.0;
      if (x === 4) f *= 1.2;
      else if (x === 5) f *= 1.07;
      if (y === 6) f *= 1.1;
      if (x === 11) f *= 0.78;
      if (y === 12) f *= 0.66;
      const c = blend([baseColor[0] * f, baseColor[1] * f, baseColor[2] * f], [255, 255, 255], x === 4 && y === 6 ? 0.35 : 0);
      set(x, y, c);
    }
  }
  // Little paint drip over the front rim.
  const drip = patternColor(def, 8, 5, size);
  set(9, 5, blend(drip, [255, 255, 255], 0.18));
  set(9, 6, blend(drip, [255, 255, 255], 0.1));
  set(10, 6, blend(drip, [255, 255, 255], 0.18));
  return encodePng(buf, size, size);
}

for (const def of PAINTS) {
  fs.writeFileSync(path.join(itemIconDir, `yule_paint_${def.id}.png`), makePaintIcon(def));
}
console.log(`Generated ${PAINTS.length} foliage paint textures and ${PAINTS.length} paint-can icons.`);
