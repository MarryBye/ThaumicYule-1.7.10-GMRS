#!/usr/bin/env node
/*
 * Generates the additive glow texture and 15 crisp 16x16 pixel-art icons for the tree aura catalog.
 * Run from the mod repository root: node tools/models/generate_aura_assets.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';
import { stylizeIcon } from './icon_style.mjs';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelTexDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const itemIconDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/items');
fs.mkdirSync(modelTexDir, { recursive: true });
fs.mkdirSync(itemIconDir, { recursive: true });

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

// Soft white additive glow used by all aura patterns.
const GLOW_SIZE = 32;
const glow = new Uint8Array(GLOW_SIZE * GLOW_SIZE * 4);
for (let y = 0; y < GLOW_SIZE; y++) {
  for (let x = 0; x < GLOW_SIZE; x++) {
    const dx = (x + 0.5 - GLOW_SIZE / 2) / (GLOW_SIZE / 2);
    const dy = (y + 0.5 - GLOW_SIZE / 2) / (GLOW_SIZE / 2);
    const r = Math.hypot(dx, dy);
    const a = Math.max(0, Math.exp(-r * r * 2.8) * 0.85 + Math.exp(-r * r * 14) * 0.35);
    const o = (y * GLOW_SIZE + x) * 4;
    glow[o] = 255;
    glow[o + 1] = 250;
    glow[o + 2] = 238;
    glow[o + 3] = Math.round(Math.min(1, a) * 255);
  }
}
fs.writeFileSync(path.join(modelTexDir, 'yule_aura_glow.png'), encodePng(glow, GLOW_SIZE, GLOW_SIZE));
console.log('Generated textures/models/yule_aura_glow.png');

const VARIANTS = [
  ['warm_embers', [255, 170, 60], [255, 228, 150], [205, 82, 40]],
  ['frost_kisses', [150, 210, 255], [238, 252, 255], [86, 140, 220]],
  ['candle_sparks', [255, 190, 80], [255, 242, 185], [218, 118, 40]],
  ['star_drift', [255, 230, 150], [255, 255, 235], [130, 180, 255]],
  ['snow_ring', [190, 230, 255], [255, 255, 255], [108, 170, 235]],
  ['golden_orbit', [255, 200, 70], [255, 246, 195], [198, 128, 28]],
  ['spiral_lights', [120, 230, 255], [255, 170, 220], [255, 230, 120]],
  ['winter_roses', [240, 90, 120], [255, 192, 208], [92, 172, 112]],
  ['rainbow_ribbon', [255, 90, 90], [255, 245, 170], [110, 150, 255]],
  ['aurora_veil', [90, 255, 170], [178, 120, 255], [100, 230, 255]],
  ['constellation', [205, 222, 255], [255, 255, 255], [255, 220, 130]],
  ['meteor_trail', [255, 150, 60], [255, 232, 165], [120, 190, 255]],
  ['celestial_halo', [255, 220, 120], [255, 250, 225], [150, 220, 255]],
  ['phoenix_flight', [255, 100, 40], [255, 205, 85], [255, 242, 190]],
  ['galaxy_dance', [170, 110, 255], [255, 150, 220], [120, 220, 255]]
];

const clamp = (v) => Math.max(0, Math.min(255, Math.round(v)));
const mixColor = (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];

// Crisp JAPPA-style aura emblems: a solid star, orb or four-petal flower silhouette with radial colour bands and a
// dark coloured outline plus upper-left light rim from stylizeIcon. Styles repeat every rarity (meta % 3).
function makeAuraIcon(meta, primary, light, accent) {
  const size = 16;
  const buf = new Uint8Array(size * size * 4);
  const rarity = Math.floor(meta / 3);
  const style = meta % 3;
  const set = (x, y, c) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    buf[o] = clamp(c[0]); buf[o + 1] = clamp(c[1]); buf[o + 2] = clamp(c[2]); buf[o + 3] = 255;
  };
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const dx = x - 7.5;
      const dy = y - 7.5;
      const ax = Math.abs(dx);
      const ay = Math.abs(dy);
      const r = Math.hypot(dx, dy);
      let inside = false;
      let color = null;
      if (style === 0) {
        // Four-point star with longer rays and a fuller core at higher rarities.
        const arm = 5.0 + rarity * 0.35;
        const core = 3.2 + rarity * 0.4;
        inside = (ax + ay <= core) || (ax <= 0.55 && ay <= arm) || (ay <= 0.55 && ax <= arm);
        if (inside) {
          if (r <= 1.15 + rarity * 0.08) color = light;
          else if (ax + ay <= core * 0.62) color = mixColor(primary, light, 0.38);
          else if (r > arm * 0.76) color = mixColor(primary, accent, 0.45);
          else color = primary;
        }
      } else if (style === 1) {
        // Round aura orb with concentric colour rings.
        const radius = 4.1 + rarity * 0.42;
        inside = r <= radius;
        if (inside) {
          if (r <= radius * 0.34) color = light;
          else if (r <= radius * 0.64) color = mixColor(primary, accent, 0.45);
          else if (r <= radius * 0.82) color = primary;
          else color = mixColor(primary, light, 0.3);
        }
      } else {
        // Four-petal flower/snowflake emblem.
        const offset = 2.6 + rarity * 0.2;
        const petal = 2.2 + rarity * 0.13;
        const dV = Math.hypot(ax, ay - offset);
        const dH = Math.hypot(ax - offset, ay);
        inside = r <= 1.6 || dV <= petal || dH <= petal;
        if (inside) {
          if (r <= 1.35) color = light;
          else if (Math.min(dV, dH) > petal - 0.85) color = mixColor(primary, accent, 0.45);
          else color = primary;
        }
      }
      if (inside && color) set(x, y, color);
    }
  }
  const styled = stylizeIcon(buf, {
    alphaThreshold: 128,
    contrast: 1.06,
    saturation: 1.06,
    highlight: 0.26,
    shade: 0.18,
    darkFactor: 16,
    darkBase: [14, 16, 24]
  });
  return encodePng(styled, size, size);
}

let count = 0;
for (let meta = 0; meta < VARIANTS.length; meta++) {
  const [id, primary, light, accent] = VARIANTS[meta];
  fs.writeFileSync(path.join(itemIconDir, `yule_aura_${id}.png`), makeAuraIcon(meta, primary, light, accent));
  count++;
}
console.log(`Generated ${count} aura item icons and the additive aura glow texture`);
