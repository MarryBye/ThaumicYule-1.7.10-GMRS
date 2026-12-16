#!/usr/bin/env node
/*
 * Renders 16x16 inventory icons from the compact baked-quad models with a small software rasterizer.
 * Run from the mod repository root: node tools/models/generate_icons.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';
import { stylizeIcon } from './icon_style.mjs';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
const blockIconDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/blocks');
const itemIconDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/items');
const SIZE = 64;
const OUT = 16;

const jobs = [
  ['yule_tree', 'yule_tree.png', 'blocks'],
  ['yule_mailbox', 'yule_mailbox.png', 'blocks'],
  ['yule_planner', 'yule_planner.png', 'blocks'],
  ['yule_table', 'yule_table.png', 'blocks'],
  ['yule_wreath', 'decor_wreath.png', 'blocks'],
  ['yule_stocking', 'decor_stocking.png', 'blocks'],
  ['yule_candle', 'decor_candle.png', 'blocks'],
  ['yule_candy_cane', 'decor_candy_cane.png', 'blocks'],
  ['yule_gingerbread_house', 'decor_gingerbread_house.png', 'blocks'],
  ['yule_fir_candle', 'decor_fir_candle.png', 'blocks'],
  ['yule_sled', 'decor_sled.png', 'blocks'],
  ['yule_snowman', 'decor_snowman.png', 'blocks'],
  ['yule_present', 'decor_present.png', 'blocks'],
  ['yule_present', 'yule_present.png', 'blocks'],
  ['yule_wrapped_gift', 'yule_wrapped_gift.png', 'blocks'],
  ['yule_mistletoe', 'decor_mistletoe.png', 'blocks'],
  ['yule_gumdrop_red', 'decor_red_gumdrop.png', 'blocks'],
  ['yule_gumdrop_green', 'decor_green_gumdrop.png', 'blocks'],
  ['yule_gumdrop_blue', 'decor_blue_gumdrop.png', 'blocks'],
  ['yule_tea_kettle', 'decor_tea_kettle.png', 'blocks'],
  ['yule_lantern', 'decor_lantern.png', 'blocks'],
  ['yule_mini_spruce', 'decor_mini_spruce.png', 'blocks'],
  ['yule_giant_bauble_red', 'decor_giant_red_bauble.png', 'blocks'],
  ['yule_giant_bauble_gold', 'decor_giant_gold_bauble.png', 'blocks'],
  ['yule_giant_bauble_blue', 'decor_giant_blue_bauble.png', 'blocks'],
  ['yule_giant_bauble_green', 'decor_giant_green_bauble.png', 'blocks'],
  ['yule_bells_red', 'decor_red_bells.png', 'blocks'],
  ['yule_bells_gold', 'decor_gold_bells.png', 'blocks'],
  ['yule_bells_silver', 'decor_silver_bells.png', 'blocks'],
  ['yule_bells_green', 'decor_green_bells.png', 'blocks'],
  ['yule_nutcracker', 'decor_nutcracker.png', 'blocks'],
  ['yule_holiday_elf', 'decor_holiday_elf.png', 'blocks'],
  ['yule_milk_and_cookies', 'decor_milk_and_cookies.png', 'blocks'],
  ['yule_log_cake', 'decor_log_cake.png', 'blocks'],
  ['yule_christmas_ham', 'decor_christmas_ham.png', 'blocks'],
  ['yule_christmas_pudding', 'decor_christmas_pudding.png', 'blocks'],
  ['yule_gift_station', 'decor_gift_station.png', 'blocks'],
  ['yule_music_box', 'decor_music_box.png', 'blocks'],
  ['yule_fireplace_brick', 'decor_fireplace_brick.png', 'blocks'],
  ['yule_fireplace_stone', 'decor_fireplace_stone.png', 'blocks'],
  ['yule_stocking_red', 'decor_stocking_red.png', 'blocks'],
  ['yule_stocking_green', 'decor_stocking_green.png', 'blocks'],
  ['yule_stocking_blue', 'decor_stocking_blue.png', 'blocks'],
  ['yule_stocking_gold', 'decor_stocking_gold.png', 'blocks'],
  ['yule_stocking_white', 'decor_stocking_white.png', 'blocks'],
  ['yule_present_red', 'decor_present_red.png', 'blocks'],
  ['yule_present_green', 'decor_present_green.png', 'blocks'],
  ['yule_present_blue', 'decor_present_blue.png', 'blocks'],
  ['yule_firewood', 'decor_firewood.png', 'blocks'],
  ['yule_snow_globe', 'decor_snow_globe.png', 'blocks'],
  ['yule_candle_cluster', 'decor_candle_cluster.png', 'blocks'],
  ['yule_fir_branch', 'decor_fir_branch.png', 'blocks'],
  ['yule_ribbon_red', 'decor_ribbon_red.png', 'blocks'],
  ['yule_ribbon_gold', 'decor_ribbon_gold.png', 'blocks'],
  ['yule_bench', 'decor_bench.png', 'blocks'],
  ['yule_table_cozy', 'decor_table_cozy.png', 'blocks'],
  ['yule_holiday_bed', 'decor_holiday_bed.png', 'blocks'],
  ['yule_cushion_red', 'decor_cushion_red.png', 'blocks'],
  ['yule_cushion_gold', 'decor_cushion_gold.png', 'blocks'],
  ['yule_bauble_red', 'yule_bauble_red.png', 'items'],
  ['yule_bauble_gold', 'yule_bauble_gold.png', 'items'],
  ['yule_bauble_blue', 'yule_bauble_blue.png', 'items'],
  ['yule_bauble_green', 'yule_bauble_green.png', 'items'],
  ['yule_bauble_ice', 'yule_bauble_ice.png', 'items'],
  ['yule_bauble_emerald', 'yule_bauble_emerald.png', 'items'],
  ['yule_lights_red', 'yule_lights_red.png', 'items'],
  ['yule_lights_gold', 'yule_lights_gold.png', 'items'],
  ['yule_lights_blue', 'yule_lights_blue.png', 'items'],
  ['yule_lights_silver', 'yule_lights_silver.png', 'items'],
  ['yule_lights_green', 'yule_lights_green.png', 'items'],
  ['yule_tinsel_red', 'yule_tinsel_red.png', 'items'],
  ['yule_tinsel_gold', 'yule_tinsel_gold.png', 'items'],
  ['yule_tinsel_green', 'yule_tinsel_green.png', 'items'],
  ['yule_tinsel_silver', 'yule_tinsel_silver.png', 'items'],
  ['yule_tinsel_blue', 'yule_tinsel_blue.png', 'items'],
  ['yule_bauble_purple', 'yule_bauble_purple.png', 'items'],
  ['yule_bauble_orange', 'yule_bauble_orange.png', 'items'],
  ['yule_bauble_aqua', 'yule_bauble_aqua.png', 'items'],
  ['yule_bauble_rose', 'yule_bauble_rose.png', 'items'],
  ['yule_bauble_amber', 'yule_bauble_amber.png', 'items'],
  ['yule_bauble_crimson', 'yule_bauble_crimson.png', 'items'],
  ['yule_bauble_jade', 'yule_bauble_jade.png', 'items'],
  ['yule_bauble_prismatic', 'yule_bauble_prismatic.png', 'items'],
  ['yule_bauble_midnight', 'yule_bauble_midnight.png', 'items'],
  ['yule_candle_ornament_red', 'yule_candle_ornament_red.png', 'items'],
  ['yule_candle_ornament_gold', 'yule_candle_ornament_gold.png', 'items'],
  ['yule_candle_ornament_green', 'yule_candle_ornament_green.png', 'items'],
  ['yule_lights_purple', 'yule_lights_purple.png', 'items'],
  ['yule_lights_orange', 'yule_lights_orange.png', 'items'],
  ['yule_lights_aqua', 'yule_lights_aqua.png', 'items'],
  ['yule_lights_rose', 'yule_lights_rose.png', 'items'],
  ['yule_lights_amber', 'yule_lights_amber.png', 'items'],
  ['yule_lights_crimson', 'yule_lights_crimson.png', 'items'],
  ['yule_lights_jade', 'yule_lights_jade.png', 'items'],
  ['yule_lights_radiant', 'yule_lights_radiant.png', 'items'],
  ['yule_lights_prismatic', 'yule_lights_prismatic.png', 'items'],
  ['yule_lights_midnight', 'yule_lights_midnight.png', 'items'],
  ['yule_tinsel_purple', 'yule_tinsel_purple.png', 'items'],
  ['yule_tinsel_orange', 'yule_tinsel_orange.png', 'items'],
  ['yule_tinsel_aqua', 'yule_tinsel_aqua.png', 'items'],
  ['yule_tinsel_rose', 'yule_tinsel_rose.png', 'items'],
  ['yule_tinsel_amber', 'yule_tinsel_amber.png', 'items'],
  ['yule_tinsel_crimson', 'yule_tinsel_crimson.png', 'items'],
  ['yule_tinsel_jade', 'yule_tinsel_jade.png', 'items'],
  ['yule_tinsel_radiant', 'yule_tinsel_radiant.png', 'items'],
  ['yule_tinsel_prismatic', 'yule_tinsel_prismatic.png', 'items'],
  ['yule_tinsel_midnight', 'yule_tinsel_midnight.png', 'items'],
  ['yule_topper_crimson', 'yule_topper_crimson.png', 'items'],
  ['yule_topper_gold', 'yule_topper_gold.png', 'items'],
  ['yule_topper_azure', 'yule_topper_azure.png', 'items'],
  ['yule_topper_emerald', 'yule_topper_emerald.png', 'items'],
  ['yule_topper_frost', 'yule_topper_frost.png', 'items'],
  ['dish_mulled_wine', 'mulled_wine.png', 'items'],
  ['dish_mage_olivier', 'mage_olivier.png', 'items'],
  ['dish_ice_gingerbread', 'ice_gingerbread.png', 'items'],
  ['dish_yule_cake', 'yule_cake.png', 'items'],
  ['dish_yule_goose', 'yule_goose.png', 'items'],
  ['dish_glazed_ham', 'glazed_ham.png', 'items'],
  ['dish_star_cookies', 'star_cookies.png', 'items'],
  ['dish_snowberry_punch', 'snowberry_punch.png', 'items'],
  ['yule_chair_oak', 'furniture_chair_oak.png', 'blocks'],
  ['yule_chair_spruce', 'furniture_chair_spruce.png', 'blocks'],
  ['yule_chair_dark_oak', 'furniture_chair_dark_oak.png', 'blocks'],
  ['yule_stool_oak', 'furniture_stool_oak.png', 'blocks'],
  ['yule_stool_spruce', 'furniture_stool_spruce.png', 'blocks'],
  ['yule_stool_dark_oak', 'furniture_stool_dark_oak.png', 'blocks'],
  ['yule_furniture_table_oak', 'furniture_table_oak.png', 'blocks'],
  ['yule_furniture_table_spruce', 'furniture_table_spruce.png', 'blocks'],
  ['yule_furniture_table_dark_oak', 'furniture_table_dark_oak.png', 'blocks'],
  ['yule_crate_oak', 'furniture_crate_oak.png', 'blocks'],
  ['yule_crate_spruce', 'furniture_crate_spruce.png', 'blocks'],
  ['yule_crate_dark_oak', 'furniture_crate_dark_oak.png', 'blocks'],
  ['yule_chair_plain_oak', 'furniture_chair_plain_oak.png', 'blocks'],
  ['yule_chair_plain_spruce', 'furniture_chair_plain_spruce.png', 'blocks'],
  ['yule_chair_plain_dark_oak', 'furniture_chair_plain_dark_oak.png', 'blocks'],
  ['yule_stool_plain_oak', 'furniture_stool_plain_oak.png', 'blocks'],
  ['yule_stool_plain_spruce', 'furniture_stool_plain_spruce.png', 'blocks'],
  ['yule_stool_plain_dark_oak', 'furniture_stool_plain_dark_oak.png', 'blocks'],
  ['yule_kitchen_counter_oak', 'furniture_kitchen_counter_oak.png', 'blocks'],
  ['yule_kitchen_counter_spruce', 'furniture_kitchen_counter_spruce.png', 'blocks'],
  ['yule_kitchen_counter_dark_oak', 'furniture_kitchen_counter_dark_oak.png', 'blocks'],
  ['yule_kitchen_drawers_oak', 'furniture_kitchen_drawers_oak.png', 'blocks'],
  ['yule_kitchen_drawers_spruce', 'furniture_kitchen_drawers_spruce.png', 'blocks'],
  ['yule_kitchen_drawers_dark_oak', 'furniture_kitchen_drawers_dark_oak.png', 'blocks'],
  ['yule_kitchen_doors_oak', 'furniture_kitchen_doors_oak.png', 'blocks'],
  ['yule_kitchen_doors_spruce', 'furniture_kitchen_doors_spruce.png', 'blocks'],
  ['yule_kitchen_doors_dark_oak', 'furniture_kitchen_doors_dark_oak.png', 'blocks'],
  ['yule_kitchen_hybrid_oak', 'furniture_kitchen_hybrid_oak.png', 'blocks'],
  ['yule_kitchen_hybrid_spruce', 'furniture_kitchen_hybrid_spruce.png', 'blocks'],
  ['yule_kitchen_hybrid_dark_oak', 'furniture_kitchen_hybrid_dark_oak.png', 'blocks'],
  ['yule_kitchen_sink_oak', 'furniture_kitchen_sink_oak.png', 'blocks'],
  ['yule_kitchen_sink_spruce', 'furniture_kitchen_sink_spruce.png', 'blocks'],
  ['yule_kitchen_sink_dark_oak', 'furniture_kitchen_sink_dark_oak.png', 'blocks'],
  ['yule_wall_cabinet_drawers_oak', 'furniture_wall_drawers_oak.png', 'blocks'],
  ['yule_wall_cabinet_drawers_spruce', 'furniture_wall_drawers_spruce.png', 'blocks'],
  ['yule_wall_cabinet_drawers_dark_oak', 'furniture_wall_drawers_dark_oak.png', 'blocks'],
  ['yule_wall_cabinet_doors_oak', 'furniture_wall_doors_oak.png', 'blocks'],
  ['yule_wall_cabinet_doors_spruce', 'furniture_wall_doors_spruce.png', 'blocks'],
  ['yule_wall_cabinet_doors_dark_oak', 'furniture_wall_doors_dark_oak.png', 'blocks'],
  ['yule_wall_cabinet_hybrid_oak', 'furniture_wall_hybrid_oak.png', 'blocks'],
  ['yule_wall_cabinet_hybrid_spruce', 'furniture_wall_hybrid_spruce.png', 'blocks'],
  ['yule_wall_cabinet_hybrid_dark_oak', 'furniture_wall_hybrid_dark_oak.png', 'blocks'],
  ['yule_holiday_bed_green', 'decor_holiday_bed_green.png', 'blocks'],
  ['yule_holiday_bed_blue', 'decor_holiday_bed_blue.png', 'blocks'],
  ['yule_sled_big', 'decor_sled.png', 'blocks'],
  ['yule_snowman_big', 'decor_snowman.png', 'blocks'],
  ['yule_firewood_big', 'decor_firewood.png', 'blocks'],
  ['yule_gingerbread_house_big', 'decor_gingerbread_house.png', 'blocks'],
  ['yule_mini_spruce_big', 'decor_mini_spruce.png', 'blocks'],
  ['yule_stand_wood_0', 'yule_stand_wood.png', 'items'],
  ['yule_stand_cloth_0', 'yule_stand_cloth.png', 'items'],
  ['yule_stand_red_0', 'yule_stand_red.png', 'items'],
  ['yule_stand_green_0', 'yule_stand_green.png', 'items'],
  ['yule_stand_snow_0', 'yule_stand_snow.png', 'items'],
  ['yule_stand_gold_0', 'yule_stand_gold.png', 'items'],
  ['yule_stand_silver_0', 'yule_stand_silver.png', 'items'],
  ['yule_stand_crimson_0', 'yule_stand_crimson.png', 'items'],
  ['yule_stand_emerald_0', 'yule_stand_emerald.png', 'items'],
  ['yule_stand_prismatic_0', 'yule_stand_prismatic.png', 'items'],
  ['yule_stand_starlight_0', 'yule_stand_starlight.png', 'items'],
  ['yule_stand_aurora_0', 'yule_stand_aurora.png', 'items']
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
        if (bitDepth === 8) {
          idx = cur[x];
        } else {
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

function norm(v) { const l = Math.hypot(...v); return v.map(x => x / l); }
function dot(a, b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
function cross(a, b) { return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]; }

function renderIcon(modelName, itemStyle = false) {
  const model = JSON.parse(fs.readFileSync(path.join(modelDir, modelName + '.json'), 'utf8'));
  const b = model.bounds;
  const center = [(b[0] + b[3]) / 2, (b[1] + b[4]) / 2, (b[2] + b[5]) / 2];
  const dirToCam = norm([1.0, 0.82, 1.0]);
  const forward = dirToCam.map(v => -v);
  const right = norm(cross(forward, [0, 1, 0]));
  const up = norm(cross(right, forward));
  const light = norm([0.35, 0.9, 0.25]);
  const maxExtent = Math.max(b[3] - b[0], b[4] - b[1], b[5] - b[2]);
  // Item icons leave one clean pixel of margin around the silhouette so the JAPPA outline expands into it.
  const scale = (SIZE * (itemStyle ? 0.71 : 0.84)) / maxExtent;

  const textures = model.textures.map(t => decodePng(path.join(texDir, t)));
  const color = new Uint8Array(SIZE * SIZE * 4);
  const depth = new Float32Array(SIZE * SIZE).fill(-Infinity);

  function project(p) {
    const d = [p[0] - center[0], p[1] - center[1], p[2] - center[2]];
    return [
      SIZE / 2 + dot(d, right) * scale,
      SIZE / 2 - dot(d, up) * scale,
      dot(d, dirToCam)
    ];
  }
  function sample(tex, u, v) {
    // The in-game renderer relies on GL_REPEAT for tiled textures; mirror that here.
    const uu = u - Math.floor(u);
    const vv = v - Math.floor(v);
    const x = Math.min(tex.w - 1, Math.max(0, Math.floor(uu * tex.w)));
    const y = Math.min(tex.h - 1, Math.max(0, Math.floor(vv * tex.h)));
    const o = (y * tex.w + x) * 4;
    return [tex.rgba[o], tex.rgba[o + 1], tex.rgba[o + 2], tex.rgba[o + 3]];
  }
  function rasterTri(a, bT, c, tA, tB, tC, shade, tex) {
    const minX = Math.max(0, Math.floor(Math.min(a[0], bT[0], c[0])));
    const maxX = Math.min(SIZE - 1, Math.ceil(Math.max(a[0], bT[0], c[0])));
    const minY = Math.max(0, Math.floor(Math.min(a[1], bT[1], c[1])));
    const maxY = Math.min(SIZE - 1, Math.ceil(Math.max(a[1], bT[1], c[1])));
    const area = (bT[0] - a[0]) * (c[1] - a[1]) - (bT[1] - a[1]) * (c[0] - a[0]);
    if (Math.abs(area) < 1e-6) return;
    for (let y = minY; y <= maxY; y++) {
      for (let x = minX; x <= maxX; x++) {
        const px = x + 0.5, py = y + 0.5;
        const w0 = ((bT[0] - px) * (c[1] - py) - (bT[1] - py) * (c[0] - px)) / area;
        const w1 = ((c[0] - px) * (a[1] - py) - (c[1] - py) * (a[0] - px)) / area;
        const w2 = 1 - w0 - w1;
        if (w0 < -0.001 || w1 < -0.001 || w2 < -0.001) continue;
        const z = a[2] * w0 + bT[2] * w1 + c[2] * w2;
        const idx = y * SIZE + x;
        if (z <= depth[idx]) continue;
        const u = tA[0] * w0 + tB[0] * w1 + tC[0] * w2;
        const v = tA[1] * w0 + tB[1] * w1 + tC[1] * w2;
        const s = sample(tex, u, v);
        if (s[3] < 32) continue;
        depth[idx] = z;
        const o = idx * 4;
        const alpha = s[3] / 255;
        const dstA = color[o + 3] / 255;
        const outA = alpha + dstA * (1 - alpha);
        if (outA <= 0) continue;
        for (let k = 0; k < 3; k++) {
          const src = s[k] * shade;
          color[o + k] = Math.round((src * alpha + color[o + k] * dstA * (1 - alpha)) / outA);
        }
        color[o + 3] = Math.round(outA * 255);
      }
    }
  }

  for (const q of model.quads) {
    const tex = textures[q.t];
    if (!tex) continue;
    const v = q.v;
    const p = v.map(project);
    const uv = q.uv;
    const n = norm(cross([v[1][0] - v[0][0], v[1][1] - v[0][1], v[1][2] - v[0][2]],
      [v[3][0] - v[0][0], v[3][1] - v[0][1], v[3][2] - v[0][2]]));
    // A little extra light from above keeps dark green foliage readable in a 16px icon.
    const shade = Math.min(1.08, 0.72 + 0.34 * Math.abs(dot(n, light)) + 0.08 * Math.abs(n[1]));
    rasterTri(p[0], p[1], p[2], uv[0], uv[1], uv[2], shade, tex);
    rasterTri(p[0], p[2], p[3], uv[0], uv[2], uv[3], shade, tex);
  }

  // Crisp 16x16 pixel-art downsample: hard alpha silhouette and clean colour clusters instead of a soft box blur.
  const out = new Uint8Array(OUT * OUT * 4);
  const cell = SIZE / OUT;
  for (let y = 0; y < OUT; y++) {
    for (let x = 0; x < OUT; x++) {
      let r = 0, g = 0, b = 0, opaque = 0;
      for (let sy = 0; sy < cell; sy++) {
        for (let sx = 0; sx < cell; sx++) {
          const si = ((y * cell + sy) * SIZE + (x * cell + sx)) * 4;
          if (color[si + 3] < 128) continue;
          r += Math.sqrt(color[si] / 255) ** 2;
          g += Math.sqrt(color[si + 1] / 255) ** 2;
          b += Math.sqrt(color[si + 2] / 255) ** 2;
          opaque++;
        }
      }
      const di = (y * OUT + x) * 4;
      if (opaque >= 4) {
        out[di] = Math.round(Math.min(1, Math.sqrt(r / opaque)) * 255);
        out[di + 1] = Math.round(Math.min(1, Math.sqrt(g / opaque)) * 255);
        out[di + 2] = Math.round(Math.min(1, Math.sqrt(b / opaque)) * 255);
        out[di + 3] = 255;
      }
    }
  }
  return out;
}

// Crisp 16x16 JAPPA-style Thaum-Yolka inventory icon with layered fir rows, a glowing cube topper and baubles.
function makeTreeIcon() {
  const size = 16;
  const buf = new Uint8Array(size * size * 4);
  const set = (x, y, c, a = 255) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    buf[o] = c[0]; buf[o + 1] = c[1]; buf[o + 2] = c[2]; buf[o + 3] = a;
  };
  const rows = [
    [2, 7, 8], [3, 6, 9], [4, 6, 9], [5, 5, 10], [6, 4, 11], [7, 4, 11],
    [8, 3, 12], [9, 2, 13], [10, 2, 13], [11, 1, 14], [12, 1, 14]
  ];
  for (const [y, x0, x1] of rows) {
    for (let x = x0; x <= x1; x++) {
      const rel = (x - x0) / Math.max(1, x1 - x0);
      let c;
      if (x === x0 || x === x1) c = [44, 86, 58];
      else if (rel < 0.35) c = [140, 196, 104];
      else if (rel < 0.68) c = [94, 158, 90];
      else c = [64, 120, 78];
      if ((x * 7 + y * 13) % 11 === 0) c = [Math.min(255, c[0] + 18), Math.min(255, c[1] + 20), Math.min(255, c[2] + 12)];
      set(x, y, c);
    }
  }
  // Trunk.
  for (let y = 13; y <= 14; y++) {
    set(7, y, [112, 74, 42]);
    set(8, y, [78, 48, 28]);
  }
  set(7, 14, [88, 56, 32]);
  set(8, 14, [60, 38, 22]);
  // Glowing cube topper.
  for (let y = 0; y <= 1; y++) {
    for (let x = 7; x <= 8; x++) {
      set(x, y, x === 7 && y === 0 ? [255, 248, 198] : y === 0 ? [255, 228, 126] : x === 7 ? [244, 194, 76] : [196, 140, 48]);
    }
  }
  // Bauble pixels and glints.
  set(5, 6, [214, 58, 64]); set(6, 6, [246, 128, 120]);
  set(10, 8, [246, 200, 82]); set(11, 8, [196, 146, 52]);
  set(4, 10, [74, 126, 228]); set(5, 10, [132, 180, 246]);
  set(11, 11, [210, 56, 62]); set(12, 11, [246, 128, 120]);
  set(8, 4, [246, 214, 128]);
  return encodePng(buf, size, size);
}

fs.mkdirSync(blockIconDir, { recursive: true });
fs.mkdirSync(itemIconDir, { recursive: true });
let count = 0;
for (const [model, icon, destination] of jobs) {
  try {
    const styleJob = destination === 'items' && (model.startsWith('dish_') || model.startsWith('yule_stand_'));
    let rgba = renderIcon(model, styleJob);
    if (styleJob) {
      rgba = stylizeIcon(rgba, { contrast: 1.06, saturation: 1.08, highlight: 0.24, shade: 0.15 });
    }
    const dir = destination === 'items' ? itemIconDir : blockIconDir;
    fs.writeFileSync(path.join(dir, icon), encodePng(rgba, OUT, OUT));
    count++;
  } catch (e) {
    console.error(`Icon ${icon} from ${model} failed: ${e.message}`);
  }
}
fs.writeFileSync(path.join(blockIconDir, 'yule_tree.png'), makeTreeIcon());
console.log(`Generated ${count}/${jobs.length} model icons and the pixel-art tree icon`);
