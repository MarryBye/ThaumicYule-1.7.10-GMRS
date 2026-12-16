#!/usr/bin/env node
/*
 * Generates the 3-wide x 2-high wall-mounted Holiday Planning Table investigation board:
 * scripted textures (frame wood, cork, pinned paper notes, brass pins, red string, title ribbon) and yule_planner.json.
 * Run from the mod repository root after convert_models.mjs and before generate_icons.mjs:
 *   node tools/models/generate_planner_assets.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');
fs.mkdirSync(modelDir, { recursive: true });
fs.mkdirSync(texDir, { recursive: true });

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
const hash = (x, y, seed) => {
  const v = Math.sin(x * 127.1 + y * 311.7 + seed * 74.7) * 43758.5453;
  return v - Math.floor(v);
};

function makeCanvas(w, h) {
  const buf = new Uint8Array(w * h * 4);
  return {
    w, h, buf,
    set(x, y, c, a = 255) {
      if (x < 0 || y < 0 || x >= w || y >= h) return;
      const o = (y * w + x) * 4;
      buf[o] = clamp(c[0]); buf[o + 1] = clamp(c[1]); buf[o + 2] = clamp(c[2]); buf[o + 3] = a;
    },
    clear(x, y) {
      if (x < 0 || y < 0 || x >= w || y >= h) return;
      const o = (y * w + x) * 4;
      buf[o] = 0; buf[o + 1] = 0; buf[o + 2] = 0; buf[o + 3] = 0;
    },
    save(file) {
      fs.writeFileSync(path.join(texDir, file), encodePng(buf, w, h));
    }
  };
}

// ---- Scripted textures ------------------------------------------------------------------------------------------
function makeWoodTexture() {
  const c = makeCanvas(16, 16);
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const wave = Math.sin((y + x * 0.18) * 1.25) * 0.45 + Math.sin((y * 0.7 - x * 0.2) * 2.2) * 0.22;
      let col = mix([190, 174, 140], [226, 212, 180], 0.5 + wave * 0.36);
      const n = (hash(x, y, 11) - 0.5) * 12;
      col = [col[0] + n, col[1] + n, col[2] + n];
      if (y === 4 || y === 12) col = mix(col, [158, 140, 108], 0.42);
      if ((y === 0 || y === 15) && (x % 5 === 2)) col = mix(col, [146, 128, 98], 0.45);
      c.set(x, y, col);
    }
  }
  c.save('yule_planner_wood.png');
}

function makeCorkTexture() {
  const c = makeCanvas(16, 16);
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const n = hash(x, y, 3);
      const n2 = hash(Math.floor(x / 2), Math.floor(y / 2), 9);
      let col = [186, 124, 66];
      if (n < 0.24) col = [144, 86, 42];
      else if (n < 0.48) col = [210, 150, 86];
      else if (n2 > 0.78) col = [166, 104, 54];
      const grain = (hash(x, y, 17) - 0.5) * 10;
      c.set(x, y, [col[0] + grain, col[1] + grain, col[2] + grain]);
    }
  }
  c.save('yule_planner_cork.png');
}

function makePaperTexture(variant) {
  const c = makeCanvas(16, 16);
  const paper = [242, 232, 204];
  const paperLight = [252, 246, 224];
  const paperShade = [212, 198, 168];
  const ink = [116, 102, 86];
  const inkSoft = [166, 150, 126];
  const redInk = [176, 56, 56];
  const greenInk = [66, 126, 76];
  const goldInk = [196, 150, 56];
  for (let y = 1; y <= 14; y++) {
    for (let x = 1; x <= 14; x++) {
      let col = paper;
      const n = (hash(x, y, 41 + variant * 7) - 0.5) * 8;
      col = [col[0] + n, col[1] + n, col[2] + n];
      if (x === 1 || y === 1) col = paperLight;
      if (x === 14 || y === 14) col = paperShade;
      if (y === 14 || x === 14) col = mix(col, paperShade, 0.35);
      c.set(x, y, col);
    }
  }
  // Slightly torn corners, transparent so the cork board shows through.
  if (variant % 2 === 0) {
    c.clear(14, 1); c.clear(14, 2); c.clear(13, 1);
  } else {
    c.clear(1, 1); c.clear(1, 2); c.clear(2, 1);
  }
  c.set(13, 13, paperShade); c.set(12, 14, paperShade);

  const line = (x0, x1, y, col, step = 1) => {
    for (let x = x0; x <= x1; x += step) c.set(x, y, col);
  };
  if (variant === 1) {
    // Checklist.
    line(4, 11, 3, ink);
    for (const y of [5, 7, 9, 11]) {
      c.set(3, y, ink);
      line(5, 11, y, inkSoft);
      if (y === 5 || y === 9) { c.set(4, y, greenInk); c.set(4, y + 1, greenInk); }
      else c.set(4, y, redInk);
    }
    c.set(10, 12, redInk); c.set(11, 11, redInk);
  } else if (variant === 2) {
    // Hand-written detective notes.
    line(4, 12, 4, ink);
    line(3, 10, 6, inkSoft);
    line(5, 13, 8, inkSoft);
    line(4, 11, 10, inkSoft);
    line(3, 9, 12, inkSoft);
    c.set(8, 6, redInk); c.set(9, 8, redInk); c.set(5, 10, redInk);
    c.set(11, 4, greenInk); c.set(12, 4, greenInk);
  } else if (variant === 3) {
    // Christmas tree sketch.
    for (let y = 0; y < 4; y++) {
      for (let x = 0; x <= y; x++) {
        c.set(7 - x, 6 + y, greenInk);
        c.set(8 + x, 6 + y, greenInk);
      }
    }
    c.set(7, 5, goldInk); c.set(8, 5, goldInk); c.set(7, 4, goldInk);
    c.set(7, 10, [112, 76, 42]); c.set(8, 10, [112, 76, 42]);
    c.set(7, 11, [96, 64, 36]); c.set(8, 11, [96, 64, 36]);
    c.set(6, 7, redInk); c.set(9, 8, goldInk); c.set(5, 9, redInk);
    c.set(12, 4, inkSoft); c.set(12, 6, inkSoft); c.set(12, 8, inkSoft);
  } else if (variant === 4) {
    // Wish list with little gifts and stars.
    line(4, 12, 3, ink);
    for (const y of [6, 9, 12]) {
      line(5, 12, y, inkSoft);
      c.set(3, y, redInk);
    }
    c.set(10, 5, goldInk); c.set(11, 6, goldInk); c.set(10, 7, goldInk); c.set(9, 6, goldInk);
    c.set(12, 11, greenInk); c.set(12, 10, redInk);
  } else {
    // Schedule / graph with red pins and a timeline.
    line(3, 12, 4, ink);
    line(3, 12, 12, inkSoft);
    for (let x = 4; x <= 11; x += 2) {
      c.set(x, 9, inkSoft);
      c.set(x, 8, inkSoft);
    }
    c.set(5, 7, redInk); c.set(9, 6, redInk); c.set(11, 5, greenInk);
    c.set(7, 10, [62, 106, 156]); c.set(8, 10, [62, 106, 156]);
  }
  c.save(`yule_planner_paper_${variant}.png`);
}

function makePinTexture() {
  const c = makeCanvas(8, 8);
  for (let y = 0; y < 8; y++) {
    for (let x = 0; x < 8; x++) {
      const dx = x - 3.5, dy = y - 3.5;
      const r = Math.hypot(dx, dy);
      if (r > 3.45) continue;
      let col;
      if (r > 2.75) col = [112, 74, 28];
      else if (dx + dy < -1.8) col = [255, 246, 196];
      else if (dx + dy < 0.4) col = [242, 202, 96];
      else if (dx + dy < 2.8) col = [204, 152, 54];
      else col = [148, 98, 34];
      c.set(x, y, col);
    }
  }
  c.set(2, 0, [255, 252, 226]);
  c.save('yule_planner_pin.png');
}

function makeStringTexture() {
  const c = makeCanvas(8, 8);
  for (let y = 0; y < 8; y++) {
    for (let x = 0; x < 8; x++) {
      const band = ((x + y) % 4 + 4) % 4;
      const n = (hash(x, y, 23) - 0.5) * 12;
      let col = band === 0 ? [224, 88, 94] : band === 1 ? [182, 46, 58] : band === 2 ? [118, 22, 34] : [158, 36, 48];
      col = [col[0] + n, col[1] + n, col[2] + n];
      c.set(x, y, col);
    }
  }
  c.save('yule_planner_string.png');
}

function makeRibbonTexture() {
  const w = 512, h = 96;
  const c = makeCanvas(w, h);
  const red = [142, 28, 40];
  const redDark = [106, 18, 30];
  const gold = [238, 202, 116];
  const goldDark = [170, 122, 46];
  const cream = [255, 244, 216];
  const shadow = [78, 14, 24];
  const left = 8, right = 503, top = 8, bottom = 87, centerY = 47.5;
  const notchDepth = 22, notchHalf = 19;
  for (let y = top; y <= bottom; y++) {
    for (let x = left; x <= right; x++) {
      if (x < left + notchDepth && Math.abs(y - centerY) < ((left + notchDepth - x) / notchDepth) * notchHalf) continue;
      if (x > right - notchDepth && Math.abs(y - centerY) < ((x - (right - notchDepth)) / notchDepth) * notchHalf) continue;
      const weave = (((x + y) & 3) === 0 ? 1.05 : 1) * (((x - y + 1024) & 7) === 0 ? 0.94 : 1);
      let col = [red[0] * weave, red[1] * weave, red[2] * weave];
      if (y < top + 5 || y > bottom - 5) col = gold;
      else if (y === top + 5 || y === bottom - 5) col = goldDark;
      if (x < left + 4 || x > right - 4) col = gold;
      if ((y === top || y === bottom) && x % 9 === 0) col = cream;
      c.set(x, y, col);
    }
  }
  // Subtle dark folds near the swallowtail ends.
  for (let y = top + 6; y <= bottom - 6; y++) {
    for (const x of [left + 11, left + 12, right - 11, right - 12]) {
      if (x > left + 4 && x < right - 4) c.set(x, y, redDark, 210);
    }
  }

  const glyphs = {
    A: ['.###.', '#...#', '#...#', '#####', '#...#', '#...#', '#...#'],
    B: ['####.', '#...#', '#...#', '####.', '#...#', '#...#', '####.'],
    D: ['####.', '#...#', '#...#', '#...#', '#...#', '#...#', '####.'],
    E: ['#####', '#....', '#....', '####.', '#....', '#....', '#####'],
    G: ['.###.', '#...#', '#....', '#.###', '#...#', '#...#', '.###.'],
    H: ['#...#', '#...#', '#...#', '#####', '#...#', '#...#', '#...#'],
    I: ['###', '.#.', '.#.', '.#.', '.#.', '.#.', '###'],
    L: ['#....', '#....', '#....', '#....', '#....', '#....', '#####'],
    N: ['#...#', '##..#', '##..#', '#.#.#', '#..##', '#..##', '#...#'],
    O: ['.###.', '#...#', '#...#', '#...#', '#...#', '#...#', '.###.'],
    P: ['####.', '#...#', '#...#', '####.', '#....', '#....', '#....'],
    T: ['#####', '..#..', '..#..', '..#..', '..#..', '..#..', '..#..'],
    Y: ['#...#', '#...#', '.#.#.', '..#..', '..#..', '..#..', '..#..'],
    ' ': ['..', '..', '..', '..', '..', '..', '..']
  };
  function glyphWidth(ch) {
    const rows = glyphs[ch];
    let width = 0;
    for (const row of rows) width = Math.max(width, row.length);
    return width;
  }
  const text = 'HOLIDAY PLANNING TABLE';
  const scale = 4;
  const gap = 4;
  let textWidth = 0;
  for (let i = 0; i < text.length; i++) {
    textWidth += glyphWidth(text[i]) * scale;
    if (i + 1 < text.length) textWidth += gap;
  }
  const startX = Math.floor((w - textWidth) / 2);
  const startY = Math.floor((h - 7 * scale) / 2);
  function drawText(dx, dy, color) {
    let curX = startX + dx;
    for (let i = 0; i < text.length; i++) {
      const ch = text[i];
      const rows = glyphs[ch];
      const gw = glyphWidth(ch);
      for (let row = 0; row < 7; row++) {
        const line = rows[row];
        for (let col = 0; col < gw; col++) {
          if (line[col] !== '#') continue;
          for (let sy = 0; sy < scale; sy++) {
            for (let sx = 0; sx < scale; sx++) {
              c.set(curX + col * scale + sx, startY + dy + row * scale + sy, color);
            }
          }
        }
      }
      curX += gw * scale + gap;
    }
  }
  drawText(2, 2, shadow);
  drawText(0, 0, cream);
  c.save('yule_planner_ribbon.png');
}

makeWoodTexture();
makeCorkTexture();
for (let i = 1; i <= 5; i++) makePaperTexture(i);
makePinTexture();
makeStringTexture();
makeRibbonTexture();

// ---- 3x2 board model -------------------------------------------------------------------------------------------
const textures = [];
const texIndex = new Map();
const quads = [];
const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
const round = (v) => Math.round(v * 10000) / 10000;

function texture(name) {
  if (texIndex.has(name)) return texIndex.get(name);
  const idx = textures.length;
  textures.push(name);
  texIndex.set(name, idx);
  return idx;
}
function addQuad(texName, vertices, uvs, shade) {
  const t = texture(texName);
  const v = vertices.map(p => p.map(round));
  for (const p of v) {
    for (let i = 0; i < 3; i++) {
      bounds[i] = Math.min(bounds[i], p[i]);
      bounds[3 + i] = Math.max(bounds[3 + i], p[i]);
    }
  }
  quads.push({ t, v, uv: uvs.map(uv => [round(uv[0]), round(uv[1])]), s: round(shade) });
}
function addBox(texName, x0, y0, z0, x1, y1, z1, tile = 16) {
  const w = Math.abs(x1 - x0) / tile;
  const h = Math.abs(y1 - y0) / tile;
  const d = Math.abs(z1 - z0) / tile;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  addQuad(texName, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), 0.93);
  addQuad(texName, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), 0.78);
  addQuad(texName, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), 0.78);
  addQuad(texName, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), 0.78);
  addQuad(texName, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), 0.98);
  addQuad(texName, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), 0.62);
}
function rotatePoint(px, py, cx, cy, angleRad) {
  const dx = px - cx, dy = py - cy;
  const cos = Math.cos(angleRad), sin = Math.sin(angleRad);
  return [cx + dx * cos - dy * sin, cy + dx * sin + dy * cos];
}
function addFrontQuad(texName, xMin, yMin, xMax, yMax, z, shade = 0.98, angleDeg = 0, uv = [0, 0, 1, 1]) {
  const cx = (xMin + xMax) / 2;
  const cy = (yMin + yMax) / 2;
  const angle = angleDeg * Math.PI / 180;
  const tl = rotatePoint(xMax, yMax, cx, cy, angle);
  const tr = rotatePoint(xMin, yMax, cx, cy, angle);
  const br = rotatePoint(xMin, yMin, cx, cy, angle);
  const bl = rotatePoint(xMax, yMin, cx, cy, angle);
  const [u0, v0, u1, v1] = uv;
  addQuad(texName, [[tl[0], tl[1], z], [tr[0], tr[1], z], [br[0], br[1], z], [bl[0], bl[1], z]],
    [[u0, v0], [u1, v0], [u1, v1], [u0, v1]], shade);
}
function addString(p0, p1, z, halfWidth = 0.42) {
  const dx = p1[0] - p0[0], dy = p1[1] - p0[1];
  const len = Math.max(0.001, Math.hypot(dx, dy));
  const nx = -dy / len * halfWidth, ny = dx / len * halfWidth;
  const verts = [
    [p0[0] + nx, p0[1] + ny, z], [p1[0] + nx, p1[1] + ny, z],
    [p1[0] - nx, p1[1] - ny, z], [p0[0] - nx, p0[1] - ny, z]
  ];
  addQuad('yule_planner_string.png', verts, [[0, 0], [len / 4, 0], [len / 4, 1], [0, 1]], 0.98);
}

// Frame, cork backing and ribbon title (all coordinates in model pixels, facing -Z).
addBox('yule_planner_wood.png', -16, 0, 13.5, -14, 32, 16, 12);
addBox('yule_planner_wood.png', 30, 0, 13.5, 32, 32, 16, 12);
addBox('yule_planner_wood.png', -14, 0, 13.5, 30, 2, 16, 12);
addBox('yule_planner_wood.png', -14, 30, 13.5, 30, 32, 16, 12);
addBox('yule_planner_cork.png', -14, 2, 14.8, 30, 30, 16, 14);
// Gold corner brackets on the frame.
for (const [x0, y0, x1, y1] of [[-16, 29, -13.6, 31.4], [29.6, 29, 32, 31.4], [-16, 0.6, -13.6, 3], [29.6, 0.6, 32, 3]]) {
  addBox('yule_planner_pin.png', x0, y0, 13.25, x1, y1, 13.55, 8);
}

const papers = [
  { id: 1, cx: -7.5, cy: 15.6, w: 9.6, h: 9.2, rot: -2.6, z: 14.35 },
  { id: 2, cx: 4.6, cy: 16.4, w: 8.6, h: 7.8, rot: 2.8, z: 14.25 },
  { id: 3, cx: 18.6, cy: 15.8, w: 10.0, h: 9.0, rot: 2.2, z: 14.3 },
  { id: 4, cx: 24.3, cy: 8.5, w: 9.0, h: 9.0, rot: -1.8, z: 14.2 },
  { id: 5, cx: -1.5, cy: 8.2, w: 10.0, h: 9.0, rot: 1.6, z: 14.15 },
  { id: 1, cx: 8.6, cy: 7.1, w: 11.0, h: 9.5, rot: -1.2, z: 14.05 }
];
for (const p of papers) {
  addFrontQuad(`yule_planner_paper_${p.id}.png`, p.cx - p.w / 2, p.cy - p.h / 2, p.cx + p.w / 2,
    p.cy + p.h / 2, p.z, 0.99, p.rot);
  const angle = p.rot * Math.PI / 180;
  p.pin = rotatePoint(p.cx, p.cy + p.h / 2 - 1.0, p.cx, p.cy, angle);
}

// Red detective strings between pinned notes, behind the brass pins but in front of the papers.
const stringPairs = [[0, 5], [1, 5], [4, 5], [5, 2], [5, 3], [2, 3], [0, 4]];
for (const [a, b] of stringPairs) {
  addString(papers[a].pin, papers[b].pin, 13.8);
}
for (const p of papers) {
  addFrontQuad('yule_planner_pin.png', p.pin[0] - 1.15, p.pin[1] - 1.15, p.pin[0] + 1.15, p.pin[1] + 1.15,
    13.2, 1.0, 0);
}

// Title ribbon across the top of the board.
addFrontQuad('yule_planner_ribbon.png', -12.5, 22.2, 28.5, 31.8, 13.0, 1.0, 0);

const model = {
  name: 'yule_planner',
  bounds: bounds.map(round),
  textures,
  quads
};
fs.writeFileSync(path.join(modelDir, 'yule_planner.json'), JSON.stringify(model) + '\n');
console.log(`Generated yule_planner 3x2 board model (${quads.length} quads, ${textures.length} textures) and scripted textures.`);
