#!/usr/bin/env node
/*
 * Generates the custom JAPPA-style 16x16 item icons that are not rendered from 3D models:
 * - Frozen Star / Holiday Almanac book icon
 * - Winter Star treat icon
 * - nine custom festive treat icons (three per Baking / Sweets / Toys type)
 * Run from the mod repository root: node tools/models/generate_item_icons.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';
import { stylizeIcon } from './icon_style.mjs';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const itemDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/items');
fs.mkdirSync(itemDir, { recursive: true });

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

const clamp = (v) => Math.max(0, Math.min(255, Math.round(v)));
const mix = (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];

function canvas() {
  const size = 16;
  const buf = new Uint8Array(size * size * 4);
  const set = (x, y, c) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    buf[o] = clamp(c[0]); buf[o + 1] = clamp(c[1]); buf[o + 2] = clamp(c[2]); buf[o + 3] = 255;
  };
  const rect = (x0, y0, x1, y1, c) => {
    for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) set(x, y, c);
  };
  const span = (y, x0, x1, fn) => {
    for (let x = x0; x <= x1; x++) {
      const c = typeof fn === 'function' ? fn(x, y, x - x0, x1 - x0) : fn;
      if (c) set(x, y, c);
    }
  };
  const ellipse = (cx, cy, rx, ry, fn) => {
    for (let y = 0; y < size; y++) {
      for (let x = 0; x < size; x++) {
        const dx = x - cx;
        const dy = y - cy;
        if ((dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) <= 1) {
          const c = typeof fn === 'function' ? fn(x, y, dx, dy) : fn;
          if (c) set(x, y, c);
        }
      }
    }
  };
  return { buf, set, rect, span, ellipse };
}

function save(name, c, opts = {}) {
  const styled = stylizeIcon(c.buf, {
    contrast: opts.contrast ?? 1.05,
    saturation: opts.saturation ?? 1.07,
    highlight: opts.highlight ?? 0.24,
    shade: opts.shade ?? 0.16,
    darkFactor: opts.darkFactor ?? 17,
    darkBase: opts.darkBase ?? [16, 18, 26]
  });
  fs.writeFileSync(path.join(itemDir, name), encodePng(styled, 16, 16));
}

// ---- Frozen Star: Holiday Almanac book -------------------------------------------------------------------------
function makeAlmanacBook() {
  const c = canvas();
  const coverLight = [106, 164, 228];
  const cover = [56, 108, 178];
  const coverDark = [30, 64, 120];
  const coverDeep = [20, 42, 84];
  const gold = [248, 208, 110];
  const goldDark = [186, 136, 54];
  const page = [250, 242, 218];
  const pageShade = [210, 196, 166];
  const pageLine = [228, 214, 188];
  const snow = [226, 248, 255];

  // Page block visible along the right and bottom edges.
  c.rect(11, 3, 13, 13, page);
  for (let y = 3; y <= 13; y++) c.set(13, y, pageShade);
  for (const y of [6, 9, 12]) c.rect(11, y, 12, y, pageLine);
  c.rect(3, 13, 10, 13, page);
  c.set(3, 13, pageShade);
  c.set(10, 13, pageShade);

  // Blue cloth cover with rounded top/bottom-left corners.
  c.rect(2, 2, 10, 12, cover);
  c.set(2, 2, coverDark);
  c.set(2, 12, coverDark);
  c.set(10, 2, coverDark);
  c.set(10, 12, coverDeep);
  // Spine and lit top/left edges.
  for (let y = 3; y <= 11; y++) c.set(2, y, coverDark);
  for (let x = 3; x <= 9; x++) c.set(x, 2, x <= 8 ? coverLight : cover);
  for (let y = 3; y <= 8; y++) c.set(3, y, coverLight);
  // Dark right/bottom cover edges.
  for (let y = 3; y <= 11; y++) c.set(10, y, coverDark);
  for (let x = 3; x <= 9; x++) c.set(x, 12, x >= 8 ? coverDeep : coverDark);
  c.set(10, 11, coverDeep);
  // Gold spine bands.
  c.set(2, 4, goldDark); c.set(3, 4, gold);
  c.set(2, 10, goldDark); c.set(3, 10, goldDark);

  // Snowflake emblem on the cover.
  c.set(6, 4, gold); c.set(6, 5, snow); c.set(6, 6, gold);
  c.set(4, 7, gold); c.set(5, 7, snow); c.set(6, 7, snow); c.set(7, 7, snow); c.set(8, 7, gold);
  c.set(5, 6, gold); c.set(7, 6, gold);
  c.set(6, 8, gold); c.set(5, 9, goldDark); c.set(7, 8, gold); c.set(6, 9, goldDark);
  // Small icy glint on the cover.
  c.set(8, 4, snow); c.set(9, 5, coverLight);
  save('frozen_star.png', c, { highlight: 0.22, shade: 0.14 });
}

// ---- Winter Star treat: five-point golden star with an icy core ------------------------------------------------
function makeWinterStar() {
  const c = canvas();
  const gold = [255, 204, 78];
  const goldLight = [255, 238, 152];
  const goldDark = [214, 140, 40];
  const white = [255, 252, 226];
  const icy = [154, 222, 255];
  const iceDeep = [96, 176, 236];

  const spans = [
    [2, 7, 8], [3, 7, 8], [4, 6, 9], [5, 2, 13], [6, 3, 12], [7, 5, 10], [8, 5, 10],
    [9, 4, 11], [10, 3, 6], [10, 9, 12], [11, 2, 5], [11, 10, 13], [12, 2, 4], [12, 11, 13]
  ];
  for (const [y, x0, x1] of spans) {
    c.span(y, x0, x1, (x) => {
      if (y <= 3) return x === 7 ? white : goldLight;
      if (y === 4) return x <= 7 ? goldLight : gold;
      if (x <= 5 && y <= 8) return goldLight;
      if (x >= 10 || (y >= 9 && x >= 8)) return goldDark;
      if (y === 5 && x >= 12) return goldDark;
      if (y === 5 && x <= 3) return goldLight;
      return gold;
    });
  }
  // Icy core gem.
  c.set(7, 6, white); c.set(8, 6, icy);
  c.set(7, 7, icy); c.set(8, 7, white);
  c.set(6, 7, icy); c.set(9, 7, iceDeep);
  // Small glints on the upper arms.
  c.set(3, 5, white); c.set(11, 5, goldLight);
  save('treat_star.png', c, { highlight: 0.2, shade: 0.14, darkFactor: 18 });
}

// ---- Baking treats ----------------------------------------------------------------------------------------------
function makeGingerbreadBell() {
  const c = canvas();
  const cookie = [190, 120, 62];
  const cookieLight = [234, 172, 98];
  const cookieDark = [136, 76, 36];
  const cookieDeep = [98, 52, 26];
  const icing = [252, 244, 226];
  const icingShade = [224, 212, 190];
  const gold = [246, 194, 86];
  const goldDark = [180, 124, 44];

  const spans = [
    [2, 7, 8], [3, 7, 8], [4, 6, 9], [5, 5, 10], [6, 5, 10], [7, 4, 11], [8, 4, 11],
    [9, 4, 11], [10, 3, 12], [11, 3, 12], [12, 3, 12], [13, 7, 8]
  ];
  for (const [y, x0, x1] of spans) {
    c.span(y, x0, x1, (x) => {
      if (y <= 3 || y === 13) return y <= 2 || x === 7 ? (y === 13 ? gold : gold) : goldDark;
      if (x <= 4 || (x <= 5 && y <= 7)) return cookieLight;
      if (x >= 11 || y >= 12) return cookieDark;
      if (x >= 10 && y >= 10) return cookieDeep;
      return cookie;
    });
  }
  // Icing zigzag across the bell body.
  for (let x = 4; x <= 11; x++) {
    const y = (x & 1) === 0 ? 8 : 9;
    c.set(x, y, y === 9 && x >= 10 ? icingShade : icing);
  }
  c.set(5, 8, icing); c.set(6, 9, icingShade); c.set(7, 8, icing);
  // Highlight and rim.
  c.set(5, 5, cookieLight); c.set(6, 4, cookieLight);
  c.set(11, 11, cookieDeep); c.set(12, 11, cookieDark);
  c.set(7, 2, gold); c.set(8, 2, goldDark);
  c.set(7, 13, gold); c.set(8, 13, goldDark);
  save('treat_ginger_bell.png', c, { saturation: 1.08 });
}

function makeStarBun() {
  const c = canvas();
  const bun = [222, 158, 80];
  const bunLight = [252, 212, 138];
  const bunDark = [164, 98, 44];
  const bunDeep = [116, 64, 30];
  const icing = [253, 249, 238];
  const icingShade = [226, 216, 198];
  const sugar = [170, 224, 255];
  const sugarDark = [104, 176, 232];

  const cx = 7.5, cy = 7.5;
  const rx = 5.5, ry = 4.9;
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const dx = x - cx, dy = y - cy;
      if ((dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) > 1) continue;
      let color = bun;
      if (dx + dy < -2.2) color = bunLight;
      else if (dx + dy > 2.8) color = bunDark;
      if (dx + dy > 4.2) color = bunDeep;
      c.set(x, y, color);
    }
  }
  // Icing star on top.
  const star = [
    [5, 7, 7, 'w'],
    [6, 6, 8, 'w'],
    [7, 5, 9, 'w'],
    [8, 6, 8, 's'],
    [9, 7, 7, 's']
  ];
  for (const [y, x0, x1, kind] of star) {
    for (let x = x0; x <= x1; x++) {
      // Make the 5x5 star diamond shape narrow at the tips.
      if (y === 5 || y === 9) { if (x !== 7) continue; }
      if (y === 6 || y === 8) { if (x < 6 || x > 8) continue; }
      c.set(x, y, kind === 'w' ? icing : icingShade);
    }
  }
  c.set(7, 7, icing); c.set(7, 8, icing);
  // Sugar crystals and glossy spots.
  c.set(4, 5, sugar); c.set(11, 5, sugarDark);
  c.set(4, 10, sugar); c.set(11, 10, sugarDark);
  c.set(5, 4, sugarDark); c.set(10, 11, sugar);
  c.set(3, 8, bunLight); c.set(12, 8, bunDeep);
  save('treat_star_bun.png', c, { saturation: 1.08 });
}

function makeLogRoll() {
  const c = canvas();
  const cake = [172, 108, 58];
  const cakeLight = [220, 160, 96];
  const cakeDark = [126, 74, 38];
  const cream = [252, 240, 212];
  const creamLight = [255, 250, 232];
  const creamDark = [222, 200, 164];
  const swirl = [136, 76, 42];
  const berry = [210, 56, 68];
  const berryLight = [248, 118, 124];
  const berryDark = [144, 32, 46];
  const leaf = [58, 148, 84];
  const leafLight = [108, 196, 112];
  const leafDark = [32, 98, 58];

  const cx = 7.5, cy = 7.5;
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const dx = x - cx, dy = y - cy;
      const r = Math.hypot(dx, dy);
      if (r > 5.1) continue;
      let color;
      if (r > 4.15) {
        color = dx + dy < -1 ? cakeLight : dx + dy > 2 ? cakeDark : cake;
      } else {
        color = dx + dy < -1.5 ? creamLight : dx + dy > 2.5 ? creamDark : cream;
      }
      c.set(x, y, color);
    }
  }
  // Cinnamon spiral in the cream.
  for (let i = 0; i <= 140; i++) {
    const t = i / 140;
    const angle = 0.4 + t * Math.PI * 2.0 * 1.55;
    const radius = 0.4 + t * 3.45;
    const x = Math.round(cx + Math.cos(angle) * radius);
    const y = Math.round(cy + Math.sin(angle) * radius);
    c.set(x, y, swirl);
  }
  // Berry and holly leaf at the upper-right corner.
  c.set(10, 3, berryLight); c.set(11, 3, berry); c.set(10, 4, berry); c.set(11, 4, berryDark);
  c.set(12, 2, leafLight); c.set(13, 2, leaf); c.set(12, 3, leaf); c.set(13, 3, leafDark);
  save('treat_log_roll.png', c, { saturation: 1.08 });
}

// ---- Sweets treats ----------------------------------------------------------------------------------------------
function makePeppermintSwirl() {
  const c = canvas();
  const red = [210, 54, 66];
  const redLight = [248, 130, 138];
  const redDark = [146, 32, 48];
  const white = [253, 250, 246];
  const whiteShade = [226, 214, 214];

  const wingRows = [
    [5, 2, 3], [6, 1, 3], [7, 1, 2], [8, 1, 2], [9, 1, 3], [10, 2, 3]
  ];
  for (const [y, x0, x1] of wingRows) {
    for (let x = x0; x <= x1; x++) {
      c.set(x, y, ((x + y) % 3 === 0) ? redLight : ((x === x0 && x1 - x0 > 1) ? redDark : red));
      const mx = 15 - x;
      c.set(mx, y, ((x + y) % 3 === 0) ? redLight : ((x === x0 && x1 - x0 > 1) ? redDark : red));
    }
  }
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const dx = x - 7.5, dy = y - 7.5;
      if ((dx * dx) / (4.7 * 4.7) + (dy * dy) / (4.15 * 4.15) > 1) continue;
      const r = Math.hypot(dx, dy);
      const angle = Math.atan2(dy, dx);
      const stripe = Math.sin(angle * 2 + r * 1.15);
      let color = white;
      if (stripe > 0) color = stripe > 0.55 ? redLight : red;
      if (dx + dy > 2.6) color = mix(color, dx + dy > 4 ? redDark : whiteShade, 0.25);
      c.set(x, y, color);
    }
  }
  // Crisp white highlight on the upper-left.
  c.set(4, 5, white); c.set(5, 4, white);
  save('treat_peppermint.png', c, { saturation: 1.08, highlight: 0.2 });
}

function makeFrostTruffle() {
  const c = canvas();
  const choc = [106, 62, 50];
  const chocLight = [158, 104, 80];
  const chocDark = [64, 34, 34];
  const chocDeep = [42, 24, 28];
  const icing = [170, 232, 255];
  const icingLight = [238, 252, 255];
  const icingDark = [108, 182, 232];
  const snow = [255, 255, 255];

  const cx = 7.5, cy = 7.5;
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const dx = x - cx, dy = y - cy;
      if ((dx * dx) / (5.15 * 5.15) + (dy * dy) / (4.75 * 4.75) > 1) continue;
      let color = choc;
      if (dx + dy < -1.6) color = chocLight;
      else if (dx + dy > 2.2) color = chocDark;
      if (dx + dy > 4.2) color = chocDeep;
      // Pale blue frost icing cap with wavy lower edge and two sugar drips.
      const edge = 5 - ((x % 3) === 0 ? 1 : 0);
      if (y <= edge || (y === 6 && (x === 5 || x === 9))) {
        color = (x + y <= 9) ? icingLight : icing;
        if (y === edge && x >= 9) color = icingDark;
      }
      c.set(x, y, color);
    }
  }
  // Snowflake sparkles on the icing.
  c.set(6, 4, snow); c.set(9, 4, snow); c.set(7, 3, snow);
  c.set(5, 6, icingLight); c.set(10, 6, icingLight);
  c.set(6, 11, chocLight); c.set(9, 11, chocDeep);
  save('treat_frost_truffle.png', c, { saturation: 1.08 });
}

function makeAuroraCaramel() {
  const c = canvas();
  const pink = [238, 114, 184];
  const pinkLight = [255, 166, 214];
  const violet = [154, 104, 232];
  const cyan = [98, 224, 238];
  const gold = [255, 214, 112];
  const white = [255, 250, 240];
  const deep = [92, 52, 152];

  const colors = [pink, violet, cyan, gold];
  const cx = 7.5, cy = 7.5;
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const dx = x - cx, dy = y - cy;
      if ((dx * dx) / (5.2 * 5.2) + (dy * dy) / (4.8 * 4.8) > 1) continue;
      const r = Math.hypot(dx, dy);
      const angle = Math.atan2(dy, dx);
      const swirl = (angle / (Math.PI * 2) + 0.5) * 2 + r * 0.17;
      const idx = ((Math.floor(swirl * 2) % 4) + 4) % 4;
      let color = colors[idx];
      if (dx + dy < -2.2) color = mix(color, pinkLight, 0.28);
      if (dx + dy > 2.8) color = mix(color, deep, 0.32);
      c.set(x, y, color);
    }
  }
  // Glossy upper-left highlight.
  c.set(5, 5, white); c.set(4, 6, white); c.set(5, 4, white);
  c.set(6, 4, pinkLight); c.set(4, 7, pinkLight);
  // Tiny star sparkle at the upper-right.
  c.set(10, 4, gold); c.set(11, 3, white); c.set(10, 3, gold); c.set(10, 5, gold);
  c.set(8, 5, pinkLight);
  save('treat_aurora_caramel.png', c, { saturation: 1.1, highlight: 0.2 });
}

// ---- Toys treats ------------------------------------------------------------------------------------------------
function makeSpinningTop() {
  const c = canvas();
  const gold = [248, 204, 108];
  const goldLight = [255, 238, 176];
  const goldDark = [190, 138, 52];
  const teal = [64, 186, 196];
  const tealLight = [138, 238, 240];
  const tealDark = [34, 126, 146];
  const red = [210, 56, 66];
  const redLight = [246, 118, 120];
  const redDark = [146, 34, 48];
  const cream = [252, 242, 218];
  const creamShade = [218, 204, 176];

  const spans = [
    [2, 7, 8], [3, 7, 8], [4, 5, 10], [5, 3, 12], [6, 2, 13], [7, 4, 11], [8, 5, 10], [9, 6, 9], [10, 7, 8], [11, 7, 8]
  ];
  for (const [y, x0, x1] of spans) {
    c.span(y, x0, x1, (x) => {
      if (y <= 3) return x === 7 ? goldLight : goldDark;
      if (y === 4) return x <= 7 ? tealLight : teal;
      if (y === 5) return x <= 6 ? tealLight : x >= 10 ? tealDark : teal;
      if (y === 6) return x <= 3 ? goldLight : x >= 11 ? goldDark : gold;
      if (y === 7) return x <= 5 ? redLight : x >= 10 ? redDark : red;
      if (y === 8) return (x <= 6) ? cream : creamShade;
      if (y === 9) return x <= 7 ? teal : tealDark;
      if (y === 10) return goldDark;
      return x === 7 ? gold : goldDark;
    });
  }
  // Painted stripe accents on the red band.
  c.set(8, 7, redDark); c.set(9, 7, redDark); c.set(6, 8, creamShade); c.set(7, 8, cream);
  c.set(6, 4, tealLight); c.set(9, 4, teal);
  save('treat_spinning_top.png', c, { saturation: 1.08 });
}

function makeClockworkSnowman() {
  const c = canvas();
  const snow = [246, 252, 255];
  const snowLight = [255, 255, 255];
  const snowShade = [196, 224, 242];
  const snowDeep = [148, 190, 218];
  const hat = [48, 60, 96];
  const hatLight = [90, 112, 158];
  const hatDark = [28, 36, 62];
  const coal = [38, 44, 58];
  const carrot = [246, 140, 48];
  const carrotLight = [255, 186, 92];
  const scarf = [206, 54, 66];
  const scarfLight = [248, 118, 124];
  const scarfDark = [144, 32, 48];
  const gold = [248, 204, 108];
  const goldLight = [255, 238, 176];
  const goldDark = [190, 138, 52];

  const headCx = 7.5, headCy = 5.3, headR = 2.7;
  const bodyCx = 7.5, bodyCy = 10.0, bodyR = 3.5;
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const dx = x - 7.5, dy = y - 7.5;
      const inHead = Math.hypot(x - headCx, y - headCy) <= headR;
      const inBody = Math.hypot(x - bodyCx, y - bodyCy) <= bodyR;
      if (!inHead && !inBody) continue;
      let color = snow;
      if (dx + dy < -1.8) color = snowLight;
      else if (dx + dy > 2.0) color = snowShade;
      if (dx + dy > 4.6) color = snowDeep;
      c.set(x, y, color);
    }
  }
  // Top hat.
  c.rect(6, 2, 9, 2, hat);
  c.set(6, 2, hatLight); c.set(7, 2, hatLight); c.set(9, 2, hatDark);
  c.rect(5, 3, 10, 3, hat);
  c.set(5, 3, hatLight); c.set(10, 3, hatDark); c.set(9, 3, hatDark);
  // Scarf around the neck.
  for (let x = 5; x <= 10; x++) {
    c.set(x, 7, x <= 6 ? scarfLight : x >= 9 ? scarfDark : scarf);
  }
  c.set(10, 8, scarfDark); c.set(11, 8, scarf); c.set(11, 9, scarfDark);
  // Face.
  c.set(6, 5, coal); c.set(8, 5, coal);
  c.set(7, 6, carrotLight); c.set(8, 6, carrot);
  // Coal buttons.
  c.set(7, 9, coal); c.set(8, 11, coal); c.set(7, 12, coal);
  // Wind-up key at the right side.
  c.set(12, 9, gold); c.set(13, 8, goldLight); c.set(13, 9, gold); c.set(13, 10, goldDark); c.set(12, 10, goldDark);
  // Glints.
  c.set(6, 4, snowLight); c.set(5, 9, snowLight);
  save('treat_clockwork_snowman.png', c, { highlight: 0.2, shade: 0.14 });
}

function makeToyDrum() {
  const c = canvas();
  const red = [206, 54, 64];
  const redLight = [246, 110, 114];
  const redDark = [146, 34, 48];
  const redDeep = [104, 24, 38];
  const gold = [248, 204, 108];
  const goldLight = [255, 242, 186];
  const goldDark = [188, 136, 52];
  const cream = [252, 244, 224];
  const creamShade = [218, 204, 176];
  const blue = [84, 168, 220];

  const spans = [
    [2, 5, 10], [3, 4, 11], [4, 3, 12], [5, 3, 12], [6, 3, 12], [7, 3, 12],
    [8, 3, 12], [9, 3, 12], [10, 3, 12], [11, 3, 12], [12, 4, 11]
  ];
  for (const [y, x0, x1] of spans) {
    c.span(y, x0, x1, (x) => {
      if (y <= 4) {
        if (x === x0 || x === x1) return goldDark;
        if (y === 2 || x <= 7) return goldLight;
        return y === 4 && x >= 11 ? goldDark : gold;
      }
      if (y >= 11) {
        if (x === x0 || x === x1) return goldDark;
        if (y === 12) return goldDark;
        return x <= 7 ? gold : goldDark;
      }
      if (x === 3) return redLight;
      if (x === 4 && y <= 7) return redLight;
      if (x === 12) return redDark;
      if (x === 11 && y >= 8) return redDark;
      if (y === 10) return redDark;
      if (y === 5 && x >= 10) return redDark;
      if (y === 5 && x <= 5) return redLight;
      return red;
    });
  }
  // Cream zigzag lacing around the drum body.
  for (let x = 4; x <= 11; x++) {
    const y = (x & 1) === 0 ? 7 : 8;
    c.set(x, y, x >= 10 ? creamShade : cream);
  }
  // Small blue rivets / painted diamonds near the rim.
  c.set(5, 5, blue); c.set(10, 5, blue); c.set(5, 9, blue); c.set(10, 9, blue);
  c.set(6, 4, goldLight); c.set(9, 4, gold);
  save('treat_toy_drum.png', c, { saturation: 1.08 });
}

// ---- Naughty Coal: original charred lump with glowing ember cracks ---------------------------------------------
function makeNaughtyCoal() {
  const c = canvas();
  const coal = [48, 50, 64];
  const coalLight = [96, 102, 122];
  const coalShade = [34, 36, 48];
  const coalDeep = [22, 24, 34];
  const ember = [232, 78, 48];
  const emberLight = [255, 170, 84];
  const emberDark = [154, 38, 42];
  const glint = [186, 204, 226];

  const spans = [
    [3, 7, 9], [4, 5, 11], [5, 4, 12], [6, 3, 12], [7, 2, 13], [8, 2, 13],
    [9, 3, 12], [10, 3, 12], [11, 4, 11], [12, 5, 10], [13, 6, 9]
  ];
  for (const [y, x0, x1] of spans) {
    c.span(y, x0, x1, (x) => {
      const dx = x - 7.5;
      const dy = y - 8.0;
      if (dx + dy < -2.4) return coalLight;
      if (dx + dy > 2.6) return coalShade;
      if (dx + dy > 4.4) return coalDeep;
      return coal;
    });
  }
  // Glossy cool highlights on the upper-left facets.
  c.set(5, 5, coalLight); c.set(6, 4, glint); c.set(4, 7, coalLight);
  c.set(3, 9, coalShade); c.set(12, 10, coalDeep); c.set(11, 11, coalDeep);
  // Glowing ember cracks.
  c.set(6, 6, ember); c.set(7, 6, emberLight); c.set(8, 7, ember);
  c.set(7, 8, emberDark); c.set(8, 9, ember); c.set(9, 8, ember);
  c.set(9, 10, emberDark); c.set(10, 9, emberLight); c.set(10, 10, ember);
  c.set(7, 10, emberDark); c.set(8, 11, ember);
  save('naughty_coal.png', c, { contrast: 1.08, saturation: 1.08, highlight: 0.2, shade: 0.18 });
}

// ---- Frost's Gift Finder: 32 rotated compass-needle frames + no-target frame -----------------------------------
function makeGiftFinderIcons() {
  const makeFrame = (angleRad, active) => {
    const size = 16;
    const buf = new Uint8Array(size * size * 4);
    const set = (x, y, col, a = 255) => {
      if (x < 0 || y < 0 || x >= size || y >= size) return;
      const o = (y * size + x) * 4;
      buf[o] = clamp(col[0]); buf[o + 1] = clamp(col[1]); buf[o + 2] = clamp(col[2]); buf[o + 3] = a;
    };
    const rim = [182, 138, 56];
    const rimLight = [252, 222, 134];
    const rimDark = [110, 78, 36];
    const rimDeep = [68, 46, 28];
    const dial = [204, 230, 240];
    const dialLight = [244, 252, 255];
    const dialShade = [150, 194, 214];
    const tick = [48, 86, 112];
    for (let y = 0; y < size; y++) {
      for (let x = 0; x < size; x++) {
        const dx = x - 7.5, dy = y - 7.5;
        const r = Math.hypot(dx, dy);
        if (r > 6.0) continue;
        let col;
        if (r > 5.0) {
          col = dx + dy < -1.8 ? rimLight : dx + dy > 2.4 ? rimDark : rim;
          if (dx + dy > 4.2) col = rimDeep;
        } else if (r > 4.45) {
          col = [66, 98, 124];
        } else {
          col = dial;
          if (dx + dy < -1.6) col = dialLight;
          else if (dx + dy > 2.4) col = dialShade;
          // Four cardinal ticks on the dial.
          if (r > 3.25 && r < 4.45 && (Math.abs(dx) < 0.6 || Math.abs(dy) < 0.6)) col = tick;
        }
        set(x, y, col);
      }
    }
    const ux = Math.sin(angleRad);
    const uy = -Math.cos(angleRad);
    const outline = active ? [56, 22, 34] : [42, 56, 72];
    const tip = active ? [214, 52, 64] : [128, 150, 168];
    const tipLight = active ? [255, 132, 122] : [178, 198, 212];
    const tail = active ? [226, 178, 72] : [98, 120, 140];
    const tailDark = active ? [138, 94, 32] : [66, 84, 104];
    for (let y = 0; y < size; y++) {
      for (let x = 0; x < size; x++) {
        const dx = x - 7.5, dy = y - 7.5;
        const t = dx * ux + dy * uy;
        const perp = Math.abs(dx * uy - dy * ux);
        const maxT = active ? 5.55 : 4.1;
        if (t > -1.65 && t < maxT + 0.35 && perp < 1.55) {
          set(x, y, outline);
        }
      }
    }
    for (let y = 0; y < size; y++) {
      for (let x = 0; x < size; x++) {
        const dx = x - 7.5, dy = y - 7.5;
        const t = dx * ux + dy * uy;
        const perp = Math.abs(dx * uy - dy * ux);
        const maxT = active ? 5.25 : 3.9;
        if (t > -1.35 && t < maxT && perp < 0.95) {
          let col;
          if (t >= 0) col = (perp < 0.35 && t > 0.5) ? tipLight : tip;
          else col = (perp < 0.4) ? tailDark : tail;
          set(x, y, col);
        }
      }
    }
    // Gold center pin.
    set(7, 7, [255, 244, 186]); set(8, 7, [236, 190, 82]);
    set(7, 8, [206, 156, 58]); set(8, 8, [138, 94, 32]);
    const styled = stylizeIcon(buf, {
      alphaThreshold: 128,
      contrast: 1.04,
      saturation: 1.06,
      highlight: 0.18,
      shade: 0.12,
      darkFactor: 18,
      darkBase: [15, 18, 26]
    });
    return encodePng(styled, size, size);
  };
  for (let i = 0; i < 32; i++) {
    fs.writeFileSync(path.join(itemDir, `gift_finder_${i}.png`), makeFrame((i / 32) * Math.PI * 2, true));
  }
  fs.writeFileSync(path.join(itemDir, 'gift_finder.png'), makeFrame(0, false));
}

makeAlmanacBook();
makeWinterStar();
makeGingerbreadBell();
makeStarBun();
makeLogRoll();
makePeppermintSwirl();
makeFrostTruffle();
makeAuroraCaramel();
makeSpinningTop();
makeClockworkSnowman();
makeToyDrum();
makeNaughtyCoal();
makeGiftFinderIcons();
console.log('Generated Holiday Almanac book, Winter Star, 9 treats, Naughty Coal and 33 Gift Finder frames.');
