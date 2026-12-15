#!/usr/bin/env node
/*
 * Generates the extra tiered ornament models/textures and star topper models/textures.
 * Existing converted models (red/gold/blue/green/ice/emerald baubles, red/gold/blue/green/silver garlands/tinsel)
 * are reused as-is; this script only adds new colour variants by recolouring the red base textures from the
 * already converted Happy Holidays / Noel assets, plus crossed-plane star toppers from the Mojang 26.4 nether star
 * texture. Run from the mod repository root: node tools/models/generate_ornament_assets.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const itemTexDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/items');

// New colour variants per category. Existing colour ids are not regenerated here.
const NEW_COLORS = {
  bauble: {
    template: 'yule_bauble_red',
    textures: ['yule_bauble_red_0.png', 'yule_bauble_red_1.png'],
    colors: {
      purple: [165, 100, 220],
      orange: [245, 130, 105],
      aqua: [80, 205, 220],
      rose: [240, 130, 175],
      amber: [250, 170, 60],
      crimson: [180, 35, 70],
      jade: [70, 180, 150],
      prismatic: [225, 120, 255],
      midnight: [80, 70, 180]
    }
  },
  garland: {
    template: 'yule_lights_red',
    textures: ['yule_lights_red_0.png'],
    colors: {
      purple: [165, 100, 220],
      orange: [245, 130, 105],
      aqua: [80, 205, 220],
      rose: [240, 130, 175],
      amber: [250, 170, 60],
      crimson: [180, 35, 70],
      jade: [70, 180, 150],
      radiant: [255, 225, 140],
      prismatic: [225, 120, 255],
      midnight: [80, 70, 180]
    }
  },
  tinsel: {
    template: 'yule_tinsel_red',
    textures: ['yule_tinsel_red_0.png'],
    colors: {
      purple: [165, 100, 220],
      orange: [245, 130, 105],
      aqua: [80, 205, 220],
      rose: [240, 130, 175],
      amber: [250, 170, 60],
      crimson: [180, 35, 70],
      jade: [70, 180, 150],
      radiant: [255, 225, 140],
      prismatic: [225, 120, 255],
      midnight: [80, 70, 180]
    }
  }
};

const TOPPERS = {
  crimson: [220, 60, 70],
  gold: [245, 195, 70],
  azure: [90, 165, 245],
  emerald: [75, 200, 120],
  frost: [175, 235, 255]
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

for (const [category, def] of Object.entries(NEW_COLORS)) {
  const template = JSON.parse(fs.readFileSync(path.join(modelDir, def.template + '.json'), 'utf8'));
  const baseTex = def.textures.map(t => decodePng(path.join(texDir, t)));
  for (const [color, rgb] of Object.entries(def.colors)) {
    const modelName = `${def.template.replace(/_red$/, '')}_${color}`;
    const newTextures = def.textures.map((t, idx) => t.replace(/_red_/g, `_${color}_`));
    for (let idx = 0; idx < baseTex.length; idx++) {
      fs.writeFileSync(path.join(texDir, newTextures[idx]), encodePng(colorize(baseTex[idx], rgb), baseTex[idx].w, baseTex[idx].h));
    }
    const model = JSON.parse(JSON.stringify(template));
    model.name = modelName;
    model.textures = newTextures;
    fs.writeFileSync(path.join(modelDir, modelName + '.json'), JSON.stringify(model) + '\n');
  }
}

const starSource = decodePng(path.join(itemTexDir, 'treat_star.png'));
const topperBase = {
  name: 'yule_topper',
  bounds: [1, 1, 1, 15, 15, 15],
  textures: ['yule_topper_0.png'],
  quads: [
    { t: 0, v: [[1, 1, 8], [15, 1, 8], [15, 15, 8], [1, 15, 8]], uv: [[0, 1], [1, 1], [1, 0], [0, 0]], s: 0.9 },
    { t: 0, v: [[8, 1, 1], [8, 1, 15], [8, 15, 15], [8, 15, 1]], uv: [[0, 1], [1, 1], [1, 0], [0, 0]], s: 0.82 }
  ]
};
for (const [id, rgb] of Object.entries(TOPPERS)) {
  const texName = `yule_topper_${id}_0.png`;
  fs.writeFileSync(path.join(texDir, texName), encodePng(colorize(starSource, rgb, 0.55), starSource.w, starSource.h));
  const model = JSON.parse(JSON.stringify(topperBase));
  model.name = `yule_topper_${id}`;
  model.textures = [texName];
  fs.writeFileSync(path.join(modelDir, model.name + '.json'), JSON.stringify(model) + '\n');
}
console.log('Generated ornament colour variants and topper models/textures.');
