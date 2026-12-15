#!/usr/bin/env node
/*
 * Generates the additive sparkle glint texture used by the client glint renderer.
 * Run from the mod repository root: node tools/models/generate_fx_assets.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const outDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
fs.mkdirSync(outDir, { recursive: true });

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

const W = 32;
const H = 32;
const rgba = new Uint8Array(W * H * 4);
for (let y = 0; y < H; y++) {
  for (let x = 0; x < W; x++) {
    const dx = (x + 0.5 - W / 2) / (W / 2);
    const dy = (y + 0.5 - H / 2) / (H / 2);
    const r = Math.hypot(dx, dy);
    const spike = Math.exp(-Math.abs(dx) * 16) * Math.exp(-Math.abs(dy) * 3.5)
      + Math.exp(-Math.abs(dy) * 16) * Math.exp(-Math.abs(dx) * 3.5);
    const core = Math.exp(-r * r * 9);
    const halo = Math.max(0, Math.exp(-r * r * 2.4) * 0.35);
    const a = Math.min(1, core + spike * 0.85 + halo);
    const o = (y * W + x) * 4;
    rgba[o] = 255;
    rgba[o + 1] = 250;
    rgba[o + 2] = 232;
    rgba[o + 3] = Math.round(Math.pow(a, 0.8) * 255);
  }
}
fs.writeFileSync(path.join(outDir, 'yule_sparkle.png'), encodePng(rgba, W, H));
console.log('Generated textures/models/yule_sparkle.png');
