#!/usr/bin/env node
/*
 * Generates the tiered ornament models/textures and glowing cube topper models/textures.
 * Existing converted garland/tinsel geometry is reused; baubles get glossy cube models and scripted face textures
 * for all 15 colours, garlands get a neutral-bulb texture for the in-world colour cycling, and three blocky candle
 * ornaments are generated for tree level 3. Run from the mod repository root:
 * node tools/models/generate_ornament_assets.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const sourceDir = path.join(scriptDir, 'source');

// Shared 24-colour palette. Keep order in sync with YuleHangingRegistry.COLOR_IDS and the catalog icon generator below.
const PALETTE_IDS = ['red', 'gold', 'blue', 'green', 'purple', 'orange', 'aqua', 'rose', 'amber', 'silver', 'crimson',
  'jade', 'radiant', 'prismatic', 'midnight', 'emerald', 'ice', 'coral', 'violet', 'lime', 'teal', 'bronze', 'ivory',
  'obsidian'];
const PALETTE_RGBS = {
  red: [200, 48, 54], gold: [245, 190, 68], blue: [68, 122, 232], green: [62, 168, 94], purple: [162, 98, 218],
  orange: [245, 128, 100], aqua: [78, 202, 218], rose: [240, 128, 174], amber: [250, 168, 58], silver: [200, 210, 220],
  crimson: [180, 34, 68], jade: [68, 180, 148], radiant: [255, 225, 140], prismatic: [224, 116, 255],
  midnight: [78, 68, 178], emerald: [38, 192, 128], ice: [170, 232, 255], coral: [255, 128, 112],
  violet: [136, 92, 224], lime: [168, 224, 84], teal: [48, 176, 172], bronze: [192, 128, 68], ivory: [238, 228, 204],
  obsidian: [62, 54, 88]
};

const BAUBLE_COLORS = {
  ...PALETTE_RGBS
};

const NEW_LINE_COLORS = {
  purple: [165, 100, 220],
  orange: [245, 130, 105],
  aqua: [80, 205, 220],
  rose: [240, 130, 175],
  amber: [250, 170, 60],
  crimson: [180, 35, 70],
  jade: [70, 180, 150],
  radiant: [255, 225, 140],
  prismatic: [225, 120, 255],
  midnight: [80, 70, 180],
  emerald: [48, 204, 138],
  ice: [176, 234, 255],
  coral: [255, 136, 120],
  violet: [142, 98, 230],
  lime: [176, 230, 92],
  teal: [56, 184, 180],
  bronze: [200, 136, 78],
  ivory: [244, 234, 210],
  obsidian: [68, 60, 94]
};

const CANDLE_ORNAMENTS = {
  red: [196, 42, 46],
  gold: [244, 196, 72],
  green: [58, 150, 82]
};

const TOPPERS = {
  ...PALETTE_RGBS
};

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
        const transparent =
          transparency && transparency.length >= 2 && g === ((transparency[0] << 8) | transparency[1]);
        rgba[o] = rgba[o + 1] = rgba[o + 2] = g;
        rgba[o + 3] = transparent ? 0 : 255;
      } else if (colorType === 2) {
        const s = x * 3;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2];
        const transparent =
          transparency &&
          transparency.length >= 6 &&
          cur[s] === transparency[1] &&
          cur[s + 1] === transparency[3] &&
          cur[s + 2] === transparency[5];
        rgba[o + 3] = transparent ? 0 : 255;
      } else if (channels === 4) {
        const s = x * 4;
        rgba[o] = cur[s]; rgba[o + 1] = cur[s + 1]; rgba[o + 2] = cur[s + 2]; rgba[o + 3] = cur[s + 3];
      } else if (channels === 2) {
        const s = x * 2;
        rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[s];
        rgba[o + 3] = cur[s + 1];
      } else {
        rgba[o] = rgba[o + 1] = rgba[o + 2] = cur[x];
        rgba[o + 3] = 255;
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

function colorize(src, rgb, gamma = 0.85) {
  const out = new Uint8Array(src.w * src.h * 4);
  const target = rgb.map(v => v / 255);
  for (let i = 0; i < src.w * src.h; i++) {
    const o = i * 4;
    const a = src.rgba[o + 3];
    if (a === 0) { out[o + 3] = 0; continue; }
    const lum = (0.299 * src.rgba[o] + 0.587 * src.rgba[o + 1] + 0.114 * src.rgba[o + 2]) / 255;
    const shade = 0.35 + 0.85 * Math.pow(lum, gamma);
    out[o] = Math.max(0, Math.min(255, Math.round(target[0] * shade * 255)));
    out[o + 1] = Math.max(0, Math.min(255, Math.round(target[1] * shade * 255)));
    out[o + 2] = Math.max(0, Math.min(255, Math.round(target[2] * shade * 255)));
    out[o + 3] = a;
  }
  return out;
}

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

function makeQuadAdder() {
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

function addBox(addQuad, texture, x0, y0, z0, x1, y1, z1, uv = [0, 0, 0.25, 0.25]) {
  const [u0, v0, u1, v1] = uv;
  const full = [[u0, v0], [u1, v0], [u1, v1], [u0, v1]];
  addQuad(texture, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full, [0, 0, -1]);
  addQuad(texture, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full, [0, 0, 1]);
  addQuad(texture, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full, [1, 0, 0]);
  addQuad(texture, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full, [-1, 0, 0]);
  addQuad(texture, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full, [0, 1, 0]);
  addQuad(texture, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full, [0, -1, 0]);
}

function makeOrbTexture(rgb) {
  const size = 16;
  const out = new Uint8Array(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const u = (x + 0.5) / size;
      const v = (y + 0.5) / size;
      // Glossy painted cube face: brighter top-left, darker bottom-right, soft bevel around the edge and a crisp glint.
      const edge = Math.min(u, 1 - u, v, 1 - v) * 2;
      const bevel = 0.72 + 0.28 * Math.min(1, edge * 3.5);
      let shade = (0.38 + 0.72 * Math.pow(1 - v, 0.7)) * bevel;
      shade += 0.08 * Math.cos((u - 0.3) * Math.PI * 2);
      const dv1 = v - 0.24;
      let du1 = Math.abs(u - 0.27);
      du1 = Math.min(du1, 1 - du1);
      const spec = Math.exp(-(du1 * du1 / 0.012 + dv1 * dv1 / 0.02)) * 0.95;
      const dv2 = v - 0.76;
      const spec2 = Math.exp(-(du1 * du1 / 0.05 + dv2 * dv2 / 0.035)) * 0.16;
      const noise = ((Math.sin(x * 12.9898 + y * 78.233) * 43758.5453) % 1 + 1) % 1;
      shade += (noise - 0.5) * 0.04;
      const o = (y * size + x) * 4;
      out[o] = Math.max(0, Math.min(255, Math.round(rgb[0] * (shade + spec2) + 255 * spec * 0.85)));
      out[o + 1] = Math.max(0, Math.min(255, Math.round(rgb[1] * (shade + spec2) + 255 * spec * 0.85)));
      out[o + 2] = Math.max(0, Math.min(255, Math.round(rgb[2] * (shade + spec2) + 255 * spec * 0.85)));
      out[o + 3] = 255;
    }
  }
  return encodePng(out, size, size);
}

function makeBauble(color, rgb) {
  const textures = [`yule_bauble_${color}_0.png`, 'yule_bauble_cap.png'];
  fs.writeFileSync(path.join(texDir, textures[0]), makeOrbTexture(rgb));
  const model = { name: `yule_bauble_${color}`, bounds: [], textures, quads: [] };
  const { quads, bounds, addQuad } = makeQuadAdder();
  // Chunkier glossy cube ornament (5.8px cube) instead of a sphere, fitted with the same metal cap and hanging loop.
  const half = 2.9;
  const centerY = 5.15;
  const y0 = centerY - half;
  const y1 = centerY + half;
  addBox(addQuad, 0, 8 - half, y0, 8 - half, 8 + half, y1, 8 + half, [0, 0, 1, 1]);
  addBox(addQuad, 1, 7.15, y1 - 0.35, 7.15, 8.85, y1 + 0.8, 8.85, [0, 0, 0.25, 0.25]);
  addBox(addQuad, 1, 7.65, y1 + 0.8, 7.85, 8.35, y1 + 1.65, 8.15, [0, 0, 0.12, 0.2]);
  model.bounds = bounds.map(round);
  model.quads = quads;
  fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
}

// Shared metal cap texture: reuse the converted anvil/hook sheet from the original red bauble.
fs.copyFileSync(path.join(texDir, 'yule_bauble_red_1.png'), path.join(texDir, 'yule_bauble_cap.png'));
for (const [color, rgb] of Object.entries(BAUBLE_COLORS)) {
  makeBauble(color, rgb);
}

// Existing garland/tinsel colour variants are recolours of the converted Happy Holidays red base.
for (const [category, def] of Object.entries({
  garland: { template: 'yule_lights_red', textures: ['yule_lights_red_0.png'] },
  tinsel: { template: 'yule_tinsel_red', textures: ['yule_tinsel_red_0.png'] }
})) {
  const template = JSON.parse(fs.readFileSync(path.join(modelDir, def.template + '.json'), 'utf8'));
  const baseTex = def.textures.map(t => decodePng(path.join(texDir, t)));
  for (const [color, rgb] of Object.entries(NEW_LINE_COLORS)) {
    const modelName = `${def.template.replace(/_red$/, '')}_${color}`;
    const newTextures = def.textures.map(t => t.replace(/_red_/g, `_${color}_`));
    for (let idx = 0; idx < baseTex.length; idx++) {
      fs.writeFileSync(
        path.join(texDir, newTextures[idx]),
        encodePng(colorize(baseTex[idx], rgb), baseTex[idx].w, baseTex[idx].h)
      );
    }
    const model = JSON.parse(JSON.stringify(template));
    model.name = modelName;
    model.textures = newTextures;
    fs.writeFileSync(path.join(modelDir, modelName + '.json'), JSON.stringify(model) + '\n');
  }
}

// Neutral tinsel model: lets the renderer tint animated tinsel ribbons in world space.
{
  const template = JSON.parse(fs.readFileSync(path.join(modelDir, 'yule_tinsel_red.json'), 'utf8'));
  const base = decodePng(path.join(texDir, 'yule_tinsel_red_0.png'));
  const out = new Uint8Array(base.w * base.h * 4);
  for (let i = 0; i < base.w * base.h; i++) {
    const o = i * 4;
    const a = base.rgba[o + 3];
    if (a === 0) continue;
    const lum = (0.299 * base.rgba[o] + 0.587 * base.rgba[o + 1] + 0.114 * base.rgba[o + 2]) / 255;
    const v = Math.round(180 + lum * 75);
    out[o] = out[o + 1] = out[o + 2] = v;
    out[o + 3] = a;
  }
  fs.writeFileSync(path.join(texDir, 'yule_tinsel_cycle_0.png'), encodePng(out, base.w, base.h));
  template.name = 'yule_tinsel_cycle';
  template.textures = ['yule_tinsel_cycle_0.png'];
  fs.writeFileSync(path.join(modelDir, 'yule_tinsel_cycle.json'), JSON.stringify(template) + '\n');
}

// Neutral-bulb garland model: the renderer tints this in world space so every bulb cycles through rainbow colours.
{
  const luminance = decodePng(path.join(sourceDir, 'happy_holidays', 'red_christmas_lights.png'));
  const out = new Uint8Array(luminance.w * luminance.h * 4);
  const wireOut = new Uint8Array(luminance.w * luminance.h * 4);
  const bulbOut = new Uint8Array(luminance.w * luminance.h * 4);
  for (let i = 0; i < luminance.w * luminance.h; i++) {
    const o = i * 4;
    const r = luminance.rgba[o], g = luminance.rgba[o + 1], b = luminance.rgba[o + 2], a = luminance.rgba[o + 3];
    if (a === 0) continue;
    const isBulb = r > g + 15;
    const v = isBulb ? 255 : 64;
    out[o] = out[o + 1] = out[o + 2] = v;
    out[o + 3] = a;
    if (isBulb) {
      // Bulb-only mask: tinted per segment by the renderer for colour/on-off animations.
      bulbOut[o] = bulbOut[o + 1] = bulbOut[o + 2] = 255;
      bulbOut[o + 3] = a;
    } else {
      // Wire-only mask: drawn untinted so the chain keeps its own dark cord colour when bulbs blink or change hue.
      wireOut[o] = 52;
      wireOut[o + 1] = 56;
      wireOut[o + 2] = 64;
      wireOut[o + 3] = a;
    }
  }
  fs.writeFileSync(path.join(texDir, 'yule_lights_cycle_0.png'), encodePng(out, luminance.w, luminance.h));
  fs.writeFileSync(path.join(texDir, 'yule_lights_wire_0.png'), encodePng(wireOut, luminance.w, luminance.h));
  fs.writeFileSync(path.join(texDir, 'yule_lights_bulb_0.png'), encodePng(bulbOut, luminance.w, luminance.h));
  const template = JSON.parse(fs.readFileSync(path.join(modelDir, 'yule_lights_red.json'), 'utf8'));
  template.name = 'yule_lights_cycle';
  template.textures = ['yule_lights_cycle_0.png'];
  fs.writeFileSync(path.join(modelDir, 'yule_lights_cycle.json'), JSON.stringify(template) + '\n');
}

function makeWaxTexture(rgb) {
  const size = 16;
  const out = new Uint8Array(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const o = (y * size + x) * 4;
      const luma = (x * 7 + y * 13) % 5;
      const drip = (y < 4 && x % 3 === 0) ? 0.82 : 1.0;
      const shade = (0.82 + (1 - y / size) * 0.28) * drip + (luma - 2) * 0.015;
      out[o] = Math.max(0, Math.min(255, Math.round(rgb[0] * shade)));
      out[o + 1] = Math.max(0, Math.min(255, Math.round(rgb[1] * shade)));
      out[o + 2] = Math.max(0, Math.min(255, Math.round(rgb[2] * shade)));
      out[o + 3] = 255;
    }
  }
  return encodePng(out, size, size);
}

function makeFlameStrip() {
  const size = 16;
  const frames = 8;
  const out = new Uint8Array(size * size * frames * 4);
  for (let frame = 0; frame < frames; frame++) {
    const phase = (frame / frames) * Math.PI * 2;
    const sway = 0.12 * Math.sin(phase);
    const stretch = 0.9 + 0.1 * Math.sin(phase + 0.8);
    for (let y = 0; y < size; y++) {
      for (let x = 0; x < size; x++) {
        const nx = ((x + 0.5) / size) * 2 - 1;
        const ny = 1 - ((y + 0.5) / size) * 2; // -1 bottom .. 1 top
        const o = ((frame * size + y) * size + x) * 4;
        const localX = nx - sway * Math.max(0, ny);
        const width = 0.55 * (0.42 + 0.65 * (ny + 1) * 0.5) * Math.max(0.05, 1 - Math.max(0, ny) * 0.5);
        const yy = ny / Math.max(0.5, 0.92 * stretch);
        const d = Math.sqrt((localX * localX) / Math.max(0.02, width * width) + (yy * yy) / 0.95);
        if (d >= 1 || ny < -0.9) {
          out[o + 3] = 0;
          continue;
        }
        const core = Math.max(0, 1 - d * 1.8);
        const edge = Math.max(0, 1 - d);
        out[o] = Math.min(255, Math.round(255 * (0.92 * edge + 0.28 * core)));
        out[o + 1] = Math.min(255, Math.round(255 * (0.42 * edge + 0.48 * core)));
        out[o + 2] = Math.min(255, Math.round(255 * (0.04 * edge + 0.55 * core * core)));
        out[o + 3] = Math.min(255, Math.round(255 * Math.min(1, edge * 2.2)));
      }
    }
  }
  return encodePng(out, size, size * frames);
}

function makeCandleOrnament(color, rgb) {
  const textures = [`yule_candle_ornament_${color}.png`, 'yule_bauble_cap.png'];
  fs.writeFileSync(path.join(texDir, textures[0]), makeWaxTexture(rgb));
  const { quads, bounds, addQuad } = makeQuadAdder();
  const half = 1.45;
  const y0 = 1.1;
  const y1 = 6.1;
  // Blocky square candle body with wax top cap, wick and a metal cup/base. Flame is drawn by the renderer.
  addBox(addQuad, 0, 8 - half, y0, 8 - half, 8 + half, y1, 8 + half, [0, 0, 1, 1]);
  addBox(addQuad, 1, 7.85, 6.05, 7.85, 8.15, 6.75, 8.15, [0, 0, 0.1, 0.12]);
  addBox(addQuad, 1, 6.3, 0.25, 6.3, 9.7, 1.25, 9.7, [0, 0, 0.3, 0.1]);
  // Hanging loop at the top of the ornament, above where the animated flame is drawn.
  const f1 = 9.7;
  addBox(addQuad, 1, 7.65, f1, 7.85, 8.35, f1 + 1.0, 8.15, [0, 0, 0.12, 0.2]);
  const model = {
    name: `yule_candle_ornament_${color}`,
    bounds: bounds.map(round),
    textures,
    quads
  };
  fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
}

fs.writeFileSync(path.join(texDir, 'yule_candle_flame_strip.png'), makeFlameStrip());
for (const [color, rgb] of Object.entries(CANDLE_ORNAMENTS)) {
  makeCandleOrnament(color, rgb);
}

function makeTopperTexture(rgb) {
  const size = 16;
  const out = new Uint8Array(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const u = (x + 0.5) / size;
      const v = (y + 0.5) / size;
      const edge = Math.min(u, 1 - u, v, 1 - v);
      let factor = 1.02 + 0.24 * (1 - v);
      if (edge < 0.14) factor *= 0.62;
      else if (edge < 0.26) factor *= 0.86;
      const dx = u - 0.5;
      const dy = v - 0.5;
      const glow = Math.max(0, 1 - Math.sqrt(dx * dx + dy * dy) * 1.7);
      const noise = ((Math.sin(x * 12.9898 + y * 78.233) * 43758.5453) % 1 + 1) % 1;
      factor += (noise - 0.5) * 0.045;
      const o = (y * size + x) * 4;
      const white = 255 * glow * 0.16;
      out[o] = Math.max(0, Math.min(255, Math.round(rgb[0] * factor + white)));
      out[o + 1] = Math.max(0, Math.min(255, Math.round(rgb[1] * factor + white)));
      out[o + 2] = Math.max(0, Math.min(255, Math.round(rgb[2] * factor + white)));
      out[o + 3] = 255;
    }
  }
  // Crisp pixel glints so the cube reads as a glowing lantern even at icon size.
  for (const [gx, gy] of [[3, 3], [11, 4], [5, 11], [12, 11], [4, 7]]) {
    const o = (gy * size + gx) * 4;
    out[o] = 255; out[o + 1] = 252; out[o + 2] = 226;
  }
  return encodePng(out, size, size);
}

for (const [id, rgb] of Object.entries(TOPPERS)) {
  const texName = `yule_topper_${id}_0.png`;
  fs.writeFileSync(path.join(texDir, texName), makeTopperTexture(rgb));
  const { quads, bounds, addQuad } = makeQuadAdder();
  // Luminous cube topper with a tiny crown of extra corner and spire cubes.
  addBox(addQuad, 0, 4.8, 4.8, 4.8, 11.2, 11.2, 11.2, [0, 0, 1, 1]);
  const corner = 1.4;
  for (const cx of [3.4, 11.2]) {
    for (const cz of [3.4, 11.2]) {
      addBox(addQuad, 0, cx, 11.0, cz, cx + corner, 12.4, cz + corner, [0, 0, 1, 1]);
    }
  }
  addBox(addQuad, 0, 7.2, 11.2, 7.2, 8.8, 12.8, 8.8, [0, 0, 1, 1]);
  const model = {
    name: `yule_topper_${id}`,
    bounds: bounds.map(round),
    textures: [texName],
    quads
  };
  fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
}
// ---------------------------------------------------------------------------------------------------------------
// Unique animated bauble models (24 = 8 native tree levels x 3 unique styles) and catalog item icons for all 120
// variants per category. Unique baubles use patterned glossy textures; RenderYuleTree spins, pulses or bobs them.
// ---------------------------------------------------------------------------------------------------------------
function makeUniqueBaubleTexture(rgb, style, levelIndex) {
  const size = 16;
  const out = new Uint8Array(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      const u = (x + 0.5) / size;
      const v = (y + 0.5) / size;
      const edge = Math.min(u, 1 - u, v, 1 - v) * 2;
      const bevel = 0.72 + 0.28 * Math.min(1, edge * 3.5);
      let shade = (0.42 + 0.68 * Math.pow(1 - v, 0.7)) * bevel;
      if (style === 0) {
        // Snowflake star pattern (spinning unique bauble).
        const cx = Math.abs(x - 7.5), cy = Math.abs(y - 7.5);
        if (cx < 0.8 && cy < 5.5 || cy < 0.8 && cx < 5.5 || Math.abs(cx - cy) < 0.7 && cx < 4.2) shade = 1.35;
      } else if (style === 1) {
        // Concentric diamond rings (pulsing unique bauble).
        const d = Math.abs(x - 7.5) + Math.abs(y - 7.5);
        if (Math.abs(d - 4.0) < 0.7 || Math.abs(d - 7.5) < 0.6) shade = 1.3;
      } else {
        // Diagonal ribbon spiral (bobbing unique bauble).
        const band = (x + y + levelIndex) % 6;
        if (band === 0 || band === 1) shade = 1.28;
      }
      const o = (y * size + x) * 4;
      out[o] = Math.max(0, Math.min(255, Math.round(rgb[0] * shade + (shade > 1.2 ? 60 : 0))));
      out[o + 1] = Math.max(0, Math.min(255, Math.round(rgb[1] * shade + (shade > 1.2 ? 60 : 0))));
      out[o + 2] = Math.max(0, Math.min(255, Math.round(rgb[2] * shade + (shade > 1.2 ? 60 : 0))));
      out[o + 3] = 255;
    }
  }
  // Crisp glints.
  for (const [gx, gy] of [[3, 3], [4, 2], [11, 4], [5, 11], [12, 11]]) {
    const o = (gy * size + gx) * 4;
    out[o] = 255; out[o + 1] = 250; out[o + 2] = 224;
  }
  return encodePng(out, size, size);
}

for (let levelIndex = 0; levelIndex < 8; levelIndex++) {
  for (let style = 0; style < 3; style++) {
    const idx = levelIndex * 3 + style;
    const colorId = PALETTE_IDS[idx];
    const rgb = PALETTE_RGBS[colorId];
    const texName = `yule_bauble_unique_${idx}_0.png`;
    fs.writeFileSync(path.join(texDir, texName), makeUniqueBaubleTexture(rgb, style, levelIndex));
    const textures = [texName, 'yule_bauble_cap.png'];
    const { quads, bounds, addQuad } = makeQuadAdder();
    const half = 2.9;
    const centerY = 5.15;
    const y0 = centerY - half;
    const y1 = centerY + half;
    addBox(addQuad, 0, 8 - half, y0, 8 - half, 8 + half, y1, 8 + half, [0, 0, 1, 1]);
    if (style === 0) {
      // Four tiny corner studs for the snowflake spinner.
      for (const cx of [2.35, 11.35]) {
        for (const cz of [2.35, 11.35]) {
          addBox(addQuad, 0, cx, 4.85, cz, cx + 2.3, 5.45, cz + 2.3, [0, 0, 1, 1]);
        }
      }
    } else if (style === 1) {
      // Halo cube ring for the pulsing lantern.
      addBox(addQuad, 0, 4.4, 8.35, 4.4, 11.6, 9.35, 11.6, [0, 0, 1, 1]);
    } else {
      // Top and bottom bobbing caps.
      addBox(addQuad, 0, 5.4, y1, 5.4, 10.6, y1 + 1.1, 10.6, [0, 0, 1, 1]);
      addBox(addQuad, 0, 5.8, y0 - 1.0, 5.8, 10.2, y0, 10.2, [0, 0, 1, 1]);
    }
    addBox(addQuad, 1, 7.15, y1 - 0.35, 7.15, 8.85, y1 + 0.8, 8.85, [0, 0, 0.25, 0.25]);
    addBox(addQuad, 1, 7.65, y1 + 0.8, 7.85, 8.35, y1 + 1.65, 8.15, [0, 0, 0.12, 0.2]);
    const model = { name: `yule_bauble_unique_${idx}`, bounds: bounds.map(round), textures, quads };
    fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
  }
}

function makeCatalogIcon(category, rgb, rarityIndex, levelIndex, style) {
  const size = 16;
  const buf = new Uint8Array(size * size * 4);
  const set = (x, y, c, a = 255) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    buf[o] = Math.max(0, Math.min(255, Math.round(c[0])));
    buf[o + 1] = Math.max(0, Math.min(255, Math.round(c[1])));
    buf[o + 2] = Math.max(0, Math.min(255, Math.round(c[2])));
    buf[o + 3] = a;
  };
  const outline = [26, 30, 36];
  const dark = [rgb[0] * 0.45, rgb[1] * 0.45, rgb[2] * 0.45];
  const light = [Math.min(255, rgb[0] * 1.25 + 30), Math.min(255, rgb[1] * 1.25 + 30), Math.min(255, rgb[2] * 1.25 + 30)];
  const rarityAccent = [[236, 240, 246], [112, 224, 140], [96, 196, 255], [190, 118, 255], [255, 214, 96]][rarityIndex];
  const sparkle = (x, y, c = [255, 250, 220]) => {
    set(x, y, c);
    set(x - 1, y, c, 130); set(x + 1, y, c, 130); set(x, y - 1, c, 130); set(x, y + 1, c, 130);
  };
  if (category === 'bauble') {
    for (let y = 3; y <= 12; y++) {
      for (let x = 3; x <= 12; x++) {
        const dx = Math.abs(x - 7.5), dy = Math.abs(y - 7.5);
        if (dx + dy > 8.2) continue;
        let c = rgb;
        if (dx + dy > 6.8) c = outline;
        else if (x <= 5 && y <= 6) c = light;
        else if (x >= 10 || y >= 11) c = dark;
        else if (rarityIndex >= 2 && ((x + y + style) % 5 === 0)) c = rarityAccent;
        set(x, y, c);
      }
    }
    // Metal cap and loop.
    set(7, 1, outline); set(8, 1, outline); set(6, 2, outline); set(9, 2, outline);
    set(7, 2, [206, 214, 224]); set(8, 2, [154, 164, 176]);
    set(7, 3, [154, 164, 176]); set(8, 3, [184, 194, 206]);
    if (rarityIndex === 4) {
      sparkle(4, 4, [255, 250, 220]);
      sparkle(11, 9, rarityAccent);
      if (style === 0) { set(7, 0, rarityAccent); set(8, 0, rarityAccent); }
    } else if (rarityIndex >= 2) {
      set(4 + style * 2, 5, rarityAccent);
    }
  } else if (category === 'garland') {
    // Wavy wire with 4 bulbs.
    for (let x = 1; x <= 14; x++) {
      const y = 7 + Math.round(Math.sin((x + style * 2) * 0.9) * 2.2);
      set(x, y, [58, 62, 70]);
      set(x, y + 1, [36, 40, 46]);
    }
    const bulbs = [[3, 0], [7, 1], [11, 0], [13, 2]];
    for (const [bx, phase] of bulbs) {
      const by = 7 + Math.round(Math.sin((bx + style * 2) * 0.9) * 2.2) - 2 + (phase % 2);
      const c = (rarityIndex >= 2 && (bx + style) % 3 === 0) ? rarityAccent : rgb;
      set(bx, by, c); set(bx + 1, by, c); set(bx, by + 1, dark); set(bx + 1, by + 1, c);
      set(bx, by - 1, light); set(bx + 1, by - 1, c);
    }
    if (rarityIndex === 4) { sparkle(3, 12, [255, 250, 220]); sparkle(12, 3, rarityAccent); }
    else if (rarityIndex >= 2) { set(2 + style * 3, 12, rarityAccent); }
  } else if (category === 'tinsel') {
    for (let x = 1; x <= 14; x++) {
      const y = 8 + Math.round(Math.sin((x + style * 2) * 1.1) * 3);
      set(x, y, light);
      set(x, y + 1, rgb);
      set(x, y + 2, dark);
      if (rarityIndex >= 2 && (x + style) % 4 === 0) set(x, y - 1, rarityAccent);
    }
    if (rarityIndex === 4) { sparkle(2, 4, [255, 250, 220]); sparkle(13, 12, rarityAccent); }
    else if (rarityIndex >= 2) { set(4 + style * 2, 3, rarityAccent); }
  } else {
    // Topper star cube with corner crown cubes.
    const drawBox = (x0, y0, w, h, c) => {
      for (let y = y0; y < y0 + h; y++) for (let x = x0; x < x0 + w; x++) {
        set(x, y, (x === x0 || x === x0 + w - 1 || y === y0 || y === y0 + h - 1) ? outline : c);
      }
    };
    drawBox(5, 5, 6, 6, rgb);
    drawBox(4, 3, 2, 2, light); drawBox(10, 3, 2, 2, light);
    drawBox(7, 2, 2, 2, light); drawBox(6, 11, 4, 2, dark);
    set(6, 6, light); set(7, 6, light);
    if (rarityIndex >= 2) set(9, 9, rarityAccent);
    if (rarityIndex === 4) { sparkle(2, 4, [255, 250, 220]); sparkle(13, 10, rarityAccent); set(7, 0, rarityAccent); set(8, 0, rarityAccent); }
  }
  return encodePng(buf, size, size);
}

const CATEGORIES = ['bauble', 'garland', 'tinsel', 'topper'];
for (const category of CATEGORIES) {
  for (let levelIndex = 0; levelIndex < 8; levelIndex++) {
    for (let rarityIndex = 0; rarityIndex < 5; rarityIndex++) {
      for (let style = 0; style < 3; style++) {
        const meta = (levelIndex * 5 + rarityIndex) * 3 + style;
        const colorId = PALETTE_IDS[levelIndex * 3 + style];
        const icon = makeCatalogIcon(category, PALETTE_RGBS[colorId], rarityIndex, levelIndex, style);
        fs.writeFileSync(path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/items',
          `yule_${category}_icon_${meta}.png`), icon);
      }
    }
  }
}

console.log(
  'Generated baubles, garland/tinsel variants, cycle garland/tinsel, candles, toppers, 24 unique baubles and 480 ornament icons.'
);
