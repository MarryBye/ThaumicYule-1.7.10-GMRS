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
  { id: 'aurora', pattern: 'aurora', rare: true, animated: true },
  { id: 'sunset', pattern: 'sunset', rare: true, animated: true },
  { id: 'dots', pattern: 'dots', rare: true },
  { id: 'candy', pattern: 'candy', rare: true },
  { id: 'royal', pattern: 'royal', rare: true },
  { id: 'rainbow', pattern: 'rainbow', rare: true, animated: true },
  { id: 'midnight', pattern: 'midnight', rare: true, animated: true },
  { id: 'emerald', color: [46, 176, 112], rare: false },
  { id: 'coral', color: [242, 124, 116], rare: false },
  { id: 'amber', color: [242, 162, 64], rare: false },
  { id: 'violet', color: [152, 108, 228], rare: false },
  { id: 'sakura', pattern: 'sakura', rare: true },
  { id: 'snowflake', pattern: 'snowflake', rare: true },
  { id: 'starlight', pattern: 'starlight', rare: true, animated: true },
  { id: 'plasma', pattern: 'plasma', rare: true, animated: true },
  { id: 'galaxy', pattern: 'galaxy', rare: true, animated: true }
];

// Keep meta order in sync with YuleTrunkPaintRegistry.java. Trunk paints use the tall (16 x 16*28) trunk strip.
const TRUNK_PAINTS = [
  { id: 'whitewash', color: [228, 228, 220], rare: false },
  { id: 'gold', color: [226, 178, 62], rare: false },
  { id: 'silver', color: [188, 196, 204], rare: false },
  { id: 'crimson', color: [176, 42, 54], rare: false },
  { id: 'blue', color: [58, 106, 196], rare: false },
  { id: 'frost', color: [206, 238, 246], rare: false },
  { id: 'candy', pattern: 'trunk_candy', rare: true },
  { id: 'royal', pattern: 'trunk_royal', rare: true },
  { id: 'rainbow', pattern: 'trunk_rainbow', rare: true, animated: true },
  { id: 'midnight', pattern: 'trunk_midnight', rare: true, animated: true },
  { id: 'emerald', color: [46, 176, 112], rare: false },
  { id: 'bronze', color: [196, 126, 72], rare: false },
  { id: 'ivory', color: [232, 222, 198], rare: true },
  { id: 'obsidian', color: [56, 48, 84], rare: true },
  { id: 'birch', pattern: 'trunk_birch', rare: true },
  { id: 'sakura', pattern: 'trunk_sakura', rare: true },
  { id: 'checker', pattern: 'trunk_checker', rare: true },
  { id: 'starlight', pattern: 'trunk_starlight', rare: true, animated: true },
  { id: 'plasma', pattern: 'trunk_plasma', rare: true, animated: true },
  { id: 'nebula', pattern: 'trunk_nebula', rare: true, animated: true }
];
const ANIMATED_FRAMES = 8;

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

function patternColor(def, x, y, size, frame = 0, frames = 1) {
  if (def.color) return def.color;
  const u = x / size;
  const v = y / size;
  const phase = frames > 1 ? (frame / frames) * Math.PI * 2 : 0;
  const wave = 0.5 + 0.5 * Math.sin(phase);
  switch (def.pattern) {
    case 'aurora':
      return cyclicMix(AURORA, frac(u + v + phase / (Math.PI * 2)));
    case 'sunset':
      return cyclicMix(SUNSET, frac(u + v * 2 - phase / (Math.PI * 2) * 0.75));
    case 'rainbow':
      return hsvHue(frac(u + v + phase / (Math.PI * 2)), 0.72, 1.0);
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
      const twinkle = 0.75 + 0.25 * Math.sin(phase + cx * 1.7 + cy * 2.3);
      if (((cx + cy) & 1) === 0 && d < cell * 0.2) {
        return [Math.round(255 * twinkle), Math.round(236 * twinkle), Math.round(168 * twinkle)];
      }
      if (((cx * 3 + cy) & 3) === 1 && d < cell * 0.12) {
        return [Math.round(210 * twinkle), Math.round(226 * twinkle), 255];
      }
      return [24, 32, 78];
    }
    case 'candy': {
      const period = size / 4;
      const stripe = ((x + y) % period) / period;
      return stripe < 0.5 ? CANDY[0] : CANDY[1];
    }
    case 'royal': {
      const period = size / 4;
      const stripe = ((x * 2 + y) % period) / period;
      return stripe < 0.5 ? ROYAL[0] : ROYAL[1];
    }
    case 'sakura': {
      const cell = size / 4;
      const cx = Math.floor(x / cell);
      const cy = Math.floor(y / cell);
      const px = (x % cell) - cell / 2 + 0.5;
      const py = (y % cell) - cell / 2 + 0.5;
      const d = Math.hypot(px, py);
      if (((cx + cy) & 1) === 0 && d < cell * 0.26) return [255, 214, 232];
      if (((cx * 2 + cy) & 1) === 1 && d < cell * 0.14) return [255, 244, 248];
      return ((cx + cy) & 1) === 0 ? [236, 150, 184] : [214, 116, 160];
    }
    case 'snowflake': {
      const cell = size / 4;
      const px = (x % cell) - cell / 2 + 0.5;
      const py = (y % cell) - cell / 2 + 0.5;
      const d = Math.hypot(px, py);
      if (d < cell * 0.12) return [255, 255, 255];
      if (d < cell * 0.2 && (Math.abs(px) < 1 || Math.abs(py) < 1)) return [236, 250, 255];
      return [176, 224, 242];
    }
    case 'starlight': {
      const cell = size / 4;
      const cx = Math.floor(x / cell);
      const cy = Math.floor(y / cell);
      const px = (x % cell) - cell / 2 + 0.5;
      const py = (y % cell) - cell / 2 + 0.5;
      const d = Math.hypot(px, py);
      const star = 0.65 + 0.35 * Math.sin(phase + cx * 2.1 + cy * 1.3);
      if (d < cell * 0.17) return [Math.round(255 * star), Math.round(246 * star), Math.round(196 * star)];
      if (((cx + cy) & 1) === 0 && (x % 3 === 0)) return [190, 222, 255];
      return [42, 78, 136];
    }
    case 'plasma': {
      const p = Math.sin(u * 10 + v * 6 + phase) * 0.5 + 0.5;
      const q = Math.sin(u * 7 - v * 9 + phase * 1.4) * 0.5 + 0.5;
      return [150 + p * 100, 60 + q * 120, 190 + (1 - p) * 60];
    }
    case 'galaxy': {
      const swirl = Math.sin((u * 8 + v * 8) + phase * 0.8) * 0.5 + 0.5;
      const band = Math.sin((u * 14 - v * 5) - phase) * 0.5 + 0.5;
      if ((x * 7 + y * 11) % 37 === 0) return [255, 246, 214];
      if ((x * 5 + y * 3) % 29 === 0) return [190, 224, 255];
      return [48 + swirl * 50, 28 + band * 44, 96 + swirl * 80];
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
  const frames = def.animated ? ANIMATED_FRAMES : 1;
  for (let frame = 0; frame < frames; frame++) {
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
        const target = patternColor(def, x, y, base.w, frame, frames);
        out[o] = clamp255(target[0] * factor);
        out[o + 1] = clamp255(target[1] * factor);
        out[o + 2] = clamp255(target[2] * factor);
        out[o + 3] = alpha;
      }
    }
    const suffix = frame === 0 ? '' : `_${frame}`;
    fs.writeFileSync(path.join(texDir, `yule_tree_paint_${def.id}${suffix}.png`), encodePng(out, base.w, base.h));
  }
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

// Trunk paints recolor the tall spruce-log strip (slot 1 of the tree model). The Soviet-style whitewash keeps natural
// bark above and paints only the lowest rows white so the bottom of the trunk is white and the rest stays bark.
const trunkBaseFile = path.join(texDir, 'yule_tree_1.png');
if (!fs.existsSync(trunkBaseFile)) {
  throw new Error('Run generate_tree.mjs before generate_paint_assets.mjs');
}
const trunkBase = decodePng(trunkBaseFile);
let trunkSum = 0, trunkCount = 0;
for (let i = 0; i < trunkBase.w * trunkBase.h; i++) {
  const o = i * 4;
  if (trunkBase.rgba[o + 3] === 0) continue;
  trunkSum += 0.299 * trunkBase.rgba[o] + 0.587 * trunkBase.rgba[o + 1] + 0.114 * trunkBase.rgba[o + 2];
  trunkCount++;
}
const trunkAvg = Math.max(1, trunkSum / Math.max(1, trunkCount));
const whitewashStart = Math.floor(trunkBase.h * 0.9);

function trunkPatternColor(def, x, y, w, h, frame = 0, frames = 1) {
  if (def.color) return def.color;
  const phase = frames > 1 ? (frame / frames) * Math.PI * 2 : 0;
  if (def.pattern === 'trunk_candy') {
    const stripe = ((x + y) % 8) / 8;
    return stripe < 0.5 ? [204, 48, 58] : [246, 238, 224];
  }
  if (def.pattern === 'trunk_royal') {
    const stripe = (((x * 2 + y) % 8) + 8) % 8 / 8;
    return stripe < 0.5 ? [44, 78, 176] : [246, 206, 98];
  }
  if (def.pattern === 'trunk_rainbow') {
    return hsvHue(frac(x / w + y / 64 + phase / (Math.PI * 2)), 0.72, 1.0);
  }
  if (def.pattern === 'trunk_birch') {
    const notch = ((y * 7 + Math.floor(x / 4) * 13) % 31) < 3 && ((x + y * 3) % 7) < 4;
    return notch ? [48, 46, 44] : [226, 222, 208];
  }
  if (def.pattern === 'trunk_sakura') {
    const petal = ((x * 5 + y * 7) % 29) === 0 || ((x * 3 + y * 11) % 37) === 0;
    if (petal) return [255, 232, 240];
    return ((x + Math.floor(y / 4)) % 6 === 0) ? [214, 132, 164] : [244, 198, 214];
  }
  if (def.pattern === 'trunk_checker') {
    return (((Math.floor(x / 4) + Math.floor(y / 4)) & 1) === 0) ? [204, 48, 58] : [246, 238, 224];
  }
  if (def.pattern === 'trunk_starlight') {
    const star = 0.6 + 0.4 * Math.sin(phase + x * 1.1 + y * 2.3);
    if (((x * 7 + y * 11) % 43) === 0) return [Math.round(255 * star), Math.round(240 * star), Math.round(190 * star)];
    if (((x * 3 + y * 5) % 37) === 0) return [176, 214, 255];
    return [34, 56, 122];
  }
  if (def.pattern === 'trunk_plasma') {
    const a = Math.sin(y * 0.35 + x * 0.5 + phase) * 0.5 + 0.5;
    const b = Math.sin(x * 0.7 - y * 0.2 + phase * 1.3) * 0.5 + 0.5;
    return [80 + a * 160, 40 + b * 110, 150 + b * 100];
  }
  if (def.pattern === 'trunk_nebula') {
    const swirl = Math.sin(y * 0.22 + Math.sin(x * 0.5 + phase) * 2) * 0.5 + 0.5;
    if (((x * 7 + y * 13) % 41) === 0) return [255, 248, 220];
    if (((x * 5 + y * 3) % 31) === 0) return [196, 224, 255];
    return [40 + swirl * 50, 26 + swirl * 30, 90 + swirl * 80];
  }
  // Midnight: dark indigo bark with scattered twinkling gold and pale-blue stars.
  const sx = (x * 13 + y * 7) % 23;
  const sy = (x * 5 + y * 11) % 19;
  const twinkle = 0.72 + 0.28 * Math.sin(phase + x * 1.3 + y * 0.7);
  if (sx === 0 && sy < 3) return [Math.round(255 * twinkle), Math.round(236 * twinkle), Math.round(168 * twinkle)];
  if (sx === 11 && sy === 7) return [Math.round(210 * twinkle), Math.round(226 * twinkle), 255];
  return [24, 32, 78];
}

for (const def of TRUNK_PAINTS) {
  const frames = def.animated ? ANIMATED_FRAMES : 1;
  for (let frame = 0; frame < frames; frame++) {
    const out = new Uint8Array(trunkBase.w * trunkBase.h * 4);
    for (let y = 0; y < trunkBase.h; y++) {
      for (let x = 0; x < trunkBase.w; x++) {
        const o = (y * trunkBase.w + x) * 4;
        const alpha = trunkBase.rgba[o + 3];
        if (alpha === 0) {
          out[o + 3] = 0;
          continue;
        }
        const luma = 0.299 * trunkBase.rgba[o] + 0.587 * trunkBase.rgba[o + 1] + 0.114 * trunkBase.rgba[o + 2];
        const factor = Math.max(0.55, Math.min(1.45, luma / trunkAvg));
        if (def.id === 'whitewash') {
          if (y >= whitewashStart) {
            // Lime-washed lower trunk keeps a little bark grain so it still reads as painted wood.
            const grain = 0.88 + 0.12 * Math.min(1.2, luma / trunkAvg);
            out[o] = clamp255(232 * grain);
            out[o + 1] = clamp255(232 * grain);
            out[o + 2] = clamp255(222 * grain);
          } else {
            // Above the white band the natural bark stays untouched.
            out[o] = trunkBase.rgba[o];
            out[o + 1] = trunkBase.rgba[o + 1];
            out[o + 2] = trunkBase.rgba[o + 2];
          }
          out[o + 3] = alpha;
          continue;
        }
        const target = trunkPatternColor(def, x, y, trunkBase.w, trunkBase.h, frame, frames);
        out[o] = clamp255(target[0] * factor);
        out[o + 1] = clamp255(target[1] * factor);
        out[o + 2] = clamp255(target[2] * factor);
        out[o + 3] = alpha;
      }
    }
    const suffix = frame === 0 ? '' : `_${frame}`;
    fs.writeFileSync(
      path.join(texDir, `yule_tree_trunk_paint_${def.id}${suffix}.png`),
      encodePng(out, trunkBase.w, trunkBase.h)
    );
  }
}

// 16x16 JAPPA-inspired trunk paint icons: a little log with painted bark and a metal band (whitewash shows bark above
// a white lower trunk, pattern paints show their stripes/stars).
function makeTrunkPaintIcon(def) {
  const size = 16;
  const buf = new Uint8Array(size * size * 4);
  const set = (x, y, c, a = 255) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    buf[o] = clamp255(c[0]); buf[o + 1] = clamp255(c[1]); buf[o + 2] = clamp255(c[2]); buf[o + 3] = a;
  };
  const outline = [30, 34, 40];
  const barkDark = [78, 48, 28];
  const bark = [112, 74, 42];
  const barkLight = [142, 98, 58];
  // Log silhouette (rounded top cap, straight bark body).
  for (let x = 5; x <= 10; x++) set(x, 2, outline);
  for (let x = 4; x <= 11; x++) set(x, 3, outline);
  for (let y = 4; y <= 13; y++) {
    set(4, y, outline);
    set(11, y, outline);
  }
  for (let x = 4; x <= 11; x++) set(x, 14, outline);
  // Top cap rings.
  for (let x = 6; x <= 9; x++) set(x, 3, barkLight);
  set(7, 3, [188, 146, 96]);
  set(8, 3, [164, 122, 78]);
  for (let y = 4; y <= 13; y++) {
    for (let x = 5; x <= 10; x++) {
      let c;
      if (def.id === 'whitewash') {
        if (y <= 8) {
          c = (x === 5 || x === 10) ? barkDark : (x === 6 || x === 9) ? bark : barkLight;
        } else {
          const shade = (x === 5 || x === 10) ? 196 : (x === 7 || x === 9) ? 224 : 238;
          c = [shade, shade, shade - 8];
        }
      } else {
        const pattern = def.color ? def.color : trunkPatternColor(def, x, y, size, size, 0, 1);
        let f = 1.0;
        if (x === 5) f = 0.74;
        else if (x === 6) f = 1.12;
        else if (x === 9) f = 0.86;
        else if (x === 10) f = 0.66;
        if (y === 4) f *= 1.1;
        if (y === 13) f *= 0.74;
        c = [pattern[0] * f, pattern[1] * f, pattern[2] * f];
      }
      set(x, y, c);
    }
  }
  // Horizontal metal band around the log.
  for (let x = 5; x <= 10; x++) set(x, 11, x === 5 || x === 10 ? [84, 92, 104] : [182, 192, 204]);
  if (def.rare) {
    set(5, 2, [255, 224, 124]);
    set(11, 2, [255, 246, 190]);
    set(12, 3, [255, 224, 124]);
  }
  return encodePng(buf, size, size);
}

for (const def of TRUNK_PAINTS) {
  fs.writeFileSync(path.join(itemIconDir, `yule_trunk_paint_${def.id}.png`), makeTrunkPaintIcon(def));
}
console.log(
  `Generated ${PAINTS.length} foliage paint textures/icons and ${TRUNK_PAINTS.length} trunk paint textures/icons.`
);
