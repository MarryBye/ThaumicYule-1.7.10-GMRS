#!/usr/bin/env node
/*
 * Generates the scripted red Holiday Music Box model: an open red jewellery box with a decorated lid, brass crank,
 * rotating pin drum and soft interior lining. Textures are scripted 16x16 / 32x32 pixel art; no external assets are
 * used. Run from the mod repository root before generate_icons.mjs:
 *   node tools/models/generate_music_box_assets.mjs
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
function pngChunk(type, data) {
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
  ihdr[8] = 8;
  ihdr[9] = 6;
  const raw = Buffer.alloc(h * (1 + w * 4));
  for (let y = 0; y < h; y++) {
    raw[y * (1 + w * 4)] = 0;
    Buffer.from(rgba.buffer, rgba.byteOffset + y * w * 4, w * 4).copy(raw, y * (1 + w * 4) + 1);
  }
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    pngChunk('IHDR', ihdr),
    pngChunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
    pngChunk('IEND', Buffer.alloc(0))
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
      x = Math.round(x); y = Math.round(y);
      if (x < 0 || y < 0 || x >= w || y >= h) return;
      const o = (y * w + x) * 4;
      buf[o] = clamp(c[0]); buf[o + 1] = clamp(c[1]); buf[o + 2] = clamp(c[2]); buf[o + 3] = a;
    },
    rect(x0, y0, x1, y1, c, a = 255) {
      for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) this.set(x, y, c, a);
    },
    disc(cx, cy, r, c, a = 255) {
      for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        if (Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r) this.set(x, y, c, a);
      }
    },
    save(file) {
      fs.writeFileSync(path.join(texDir, file), encodePng(buf, w, h));
    }
  };
}

// ---- Scripted 16x16 / 32x32 textures ----
function makeRedTexture() {
  const c = makeCanvas(16, 16);
  const base = [166, 40, 48];
  const light = [198, 62, 58];
  const dark = [118, 26, 38];
  const gold = [238, 198, 108];
  const cream = [255, 238, 198];
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const plank = ((y >> 2) % 2) * 0.08;
      const grain = (hash(x, y, 5) - 0.5) * 0.14;
      const edge = x === 0 || x === 15 || y === 0 || y === 15 ? 0.18 : 0;
      let col = base;
      const t = 0.5 + plank + grain - edge;
      col = t > 0.5 ? mix(base, light, (t - 0.5) * 1.6) : mix(base, dark, (0.5 - t) * 1.6);
      // Hanging ornament motifs down the front face.
      if ((x === 3 || x === 7 || x === 11) && y >= 2 && y <= 10) col = mix(col, gold, y % 3 === 0 ? 0.7 : 0.25);
      if ((x === 3 || x === 7 || x === 11) && (y === 3 || y === 6 || y === 9)) col = gold;
      if ((x === 2 || x === 4 || x === 6 || x === 8 || x === 10 || x === 12) && y === 12) col = cream;
      if (x === 15 || y === 15) col = mix(col, dark, 0.35);
      c.set(x, y, col);
    }
  }
  c.save('yule_music_box_red.png');
}

function makeTrimTexture() {
  const c = makeCanvas(16, 16);
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const grain = Math.sin((y + x * 0.25) * 1.4) * 0.1 + (hash(x, y, 9) - 0.5) * 0.1;
      let col = mix([82, 38, 30], [122, 62, 42], 0.45 + grain);
      if (x === 0 || y === 0 || x === 15 || y === 15) col = mix(col, [48, 24, 22], 0.35);
      if ((x + y * 3) % 13 === 0) col = mix(col, [154, 96, 58], 0.4);
      c.set(x, y, col);
    }
  }
  c.save('yule_music_box_trim.png');
}

function makeGoldTexture() {
  const c = makeCanvas(16, 16);
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      const t = 0.5 + 0.35 * Math.sin((x + y) * 0.75) + (hash(x, y, 12) - 0.5) * 0.12;
      let col = t > 0.5 ? mix([176, 126, 42], [255, 236, 158], (t - 0.5) * 1.7)
        : mix([104, 70, 26], [176, 126, 42], t * 1.2);
      if (y === 0 || x === 0) col = mix(col, [255, 246, 192], 0.45);
      if (y === 15 || x === 15) col = mix(col, [78, 50, 22], 0.4);
      c.set(x, y, col);
    }
  }
  c.save('yule_music_box_gold.png');
}

function makeInteriorTexture() {
  const c = makeCanvas(16, 16);
  for (let y = 0; y < 16; y++) {
    for (let x = 0; x < 16; x++) {
      let col = mix([226, 198, 156], [252, 238, 210], 0.5 + (hash(x, y, 21) - 0.5) * 0.15);
      if (x === 0 || y === 0) col = mix(col, [176, 54, 58], 0.35);
      if ((x + y * 2) % 11 === 0) col = mix(col, [238, 190, 102], 0.45);
      c.set(x, y, col);
    }
  }
  c.save('yule_music_box_interior.png');
}

function makeLidTexture() {
  const w = 32, h = 32;
  const c = makeCanvas(w, h);
  const red = [148, 34, 44];
  const redDark = [106, 22, 34];
  const gold = [238, 198, 108];
  const goldDark = [160, 112, 42];
  const snow = [248, 250, 255];
  const cream = [255, 242, 214];
  const green = [46, 118, 60];
  const greenDark = [28, 76, 40];
  const brown = [136, 82, 44];
  const brownDark = [92, 54, 30];
  for (let y = 0; y < h; y++) {
    for (let x = 0; x < w; x++) {
      let col = mix(red, redDark, y / h * 0.5 + (hash(x, y, 33) - 0.5) * 0.12);
      c.set(x, y, col);
    }
  }
  // Gold frame border.
  for (let i = 0; i < w; i++) {
    c.set(i, 0, gold); c.set(i, 1, goldDark); c.set(i, h - 1, goldDark); c.set(i, h - 2, gold);
  }
  for (let j = 0; j < h; j++) {
    c.set(0, j, gold); c.set(1, j, goldDark); c.set(w - 1, j, goldDark); c.set(w - 2, j, gold);
  }
  // Snowy ground and falling snow.
  for (let x = 2; x < w - 2; x++) {
    const top = 25 + Math.round(Math.sin(x * 0.4) * 1.2);
    for (let y = top; y < h - 2; y++) c.set(x, y, mix(snow, [196, 214, 236], (y - top) / 8));
  }
  for (let i = 0; i < 30; i++) {
    const sx = 3 + Math.floor(hash(i, 1, 41) * (w - 6));
    const sy = 3 + Math.floor(hash(i, 2, 42) * 20);
    c.set(sx, sy, snow);
    if (i % 4 === 0) { c.set(sx + 1, sy, cream); c.set(sx, sy + 1, cream); }
  }
  // Snowman on the left.
  c.disc(9, 23, 3.5, snow);
  c.disc(9, 18.5, 2.6, snow);
  c.disc(9, 15, 2.0, snow);
  c.rect(7, 10, 11, 11, [38, 34, 40]); // hat brim
  c.rect(8, 7, 10, 10, [38, 34, 40]); // hat top
  c.set(9, 15, [220, 124, 42]); // carrot
  c.set(10, 15, [220, 124, 42]);
  c.set(8, 14, [32, 32, 36]); c.set(10, 14, [32, 32, 36]); // eyes
  c.rect(7, 17, 11, 17, [184, 42, 46]); // scarf
  // Green Christmas tree in the middle.
  for (let y = 10; y <= 22; y++) {
    const half = Math.max(1, Math.floor((y - 8) * 0.42));
    for (let x = 18 - half; x <= 18 + half; x++) c.set(x, y, (x + y) % 3 === 0 ? green : greenDark);
  }
  c.rect(17, 23, 19, 25, brownDark);
  c.set(18, 9, gold); c.set(17, 10, gold); c.set(19, 10, gold);
  c.set(16, 14, [232, 74, 70]); c.set(20, 18, cream); c.set(15, 20, [232, 200, 96]);
  // Reindeer on the right.
  c.rect(23, 18, 28, 22, brown);
  c.rect(24, 15, 27, 18, brown);
  c.rect(27, 16, 29, 18, brown);
  c.set(29, 17, [64, 40, 28]); // nose
  c.set(25, 16, [32, 32, 36]); // eye
  c.set(23, 13, brownDark); c.set(22, 12, brownDark); c.set(22, 11, brownDark);
  c.set(26, 13, brownDark); c.set(27, 12, brownDark); c.set(27, 11, brownDark);
  c.rect(24, 22, 25, 25, brownDark);
  c.rect(27, 22, 28, 25, brownDark);
  c.set(24, 26, [64, 40, 28]); c.set(27, 26, [64, 40, 28]);
  c.rect(23, 17, 28, 17, [184, 42, 46]); // little collar
  // Tiny stars in the corners.
  for (const [sx, sy] of [[4, 4], [28, 4], [4, 27], [28, 27]]) {
    c.set(sx, sy, cream); c.set(sx - 1, sy, gold); c.set(sx + 1, sy, gold); c.set(sx, sy - 1, gold); c.set(sx, sy + 1, gold);
  }
  c.save('yule_music_box_lid.png');
}

makeRedTexture();
makeTrimTexture();
makeGoldTexture();
makeInteriorTexture();
makeLidTexture();

// ---- Model builder ---------------------------------------------------------------------------------------------
const textures = [];
const texIndex = new Map();
const quads = [];
const bounds = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
const round = (v) => Math.round(v * 10000) / 10000;
function texIndexFor(name) {
  if (texIndex.has(name)) return texIndex.get(name);
  const idx = textures.length;
  textures.push(name);
  texIndex.set(name, idx);
  return idx;
}
function addQuad(texName, vertices, uvs, shade) {
  const t = texIndexFor(texName);
  const v = vertices.map(p => p.map(round));
  for (const p of v) {
    for (let i = 0; i < 3; i++) {
      bounds[i] = Math.min(bounds[i], p[i]);
      bounds[3 + i] = Math.max(bounds[3 + i], p[i]);
    }
  }
  quads.push({ t, v, uv: uvs.map(uv => [round(uv[0]), round(uv[1])]), s: round(shade) });
}
const TEX = {
  red: 'yule_music_box_red.png',
  trim: 'yule_music_box_trim.png',
  gold: 'yule_music_box_gold.png',
  interior: 'yule_music_box_interior.png',
  lid: 'yule_music_box_lid.png'
};
function addBoxTo(out, texName, x0, y0, z0, x1, y1, z1, tile = 16) {
  const w = Math.abs(x1 - x0) / tile;
  const h = Math.abs(y1 - y0) / tile;
  const d = Math.abs(z1 - z0) / tile;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  const push = (verts, uvs, shade) => out.addQuad(texName, verts, uvs, shade);
  push([[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), 0.93);
  push([[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), 0.78);
  push([[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), 0.78);
  push([[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), 0.78);
  push([[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), 0.98);
  push([[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), 0.62);
}
function makePart() {
  const quadsPart = [];
  const boundsPart = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
  return {
    quads: quadsPart,
    bounds: boundsPart,
    addQuad(texName, vertices, uvs, shade = 0.9) {
      const v = vertices.map(p => p.map(round));
      for (const p of v) {
        for (let i = 0; i < 3; i++) {
          boundsPart[i] = Math.min(boundsPart[i], p[i]);
          boundsPart[3 + i] = Math.max(boundsPart[3 + i], p[i]);
        }
      }
      quadsPart.push({ t: texIndexFor(texName), v, uv: uvs.map(uv => [round(uv[0]), round(uv[1])]), s: round(shade) });
    }
  };
}
function addBox(part, texName, x0, y0, z0, x1, y1, z1, tile = 16) {
  addBoxTo(part, texName, x0, y0, z0, x1, y1, z1, tile);
}
function rotateX(p, pivotY, pivotZ, angleRad) {
  const dy = p[1] - pivotY, dz = p[2] - pivotZ;
  const cos = Math.cos(angleRad), sin = Math.sin(angleRad);
  return [p[0], pivotY + dy * cos - dz * sin, pivotZ + dy * sin + dz * cos];
}
function addRotatedBox(part, texName, x0, y0, z0, x1, y1, z1, pivotY, pivotZ, angleDeg, tile = 32) {
  const w = Math.abs(x1 - x0) / tile, h = Math.abs(y1 - y0) / tile, d = Math.abs(z1 - z0) / tile;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  const ang = angleDeg * Math.PI / 180;
  const rot = p => rotateX(p, pivotY, pivotZ, ang);
  // Big faces (width x depth): map the 32x32 winter scene upright. z0 is the hinge/bottom of the open lid and
  // z1 is its top edge; on the inner face (y0, facing the player) U runs along +X and V=0 is at the top edge.
  push(
    [[x1, y1, z0], [x0, y1, z0], [x0, y1, z1], [x1, y1, z1]],
    [[0, 1], [1, 1], [1, 0], [0, 0]],
    0.93
  );
  push(
    [[x0, y0, z0], [x1, y0, z0], [x1, y0, z1], [x0, y0, z1]],
    [[0, 1], [1, 1], [1, 0], [0, 0]],
    0.86
  );
  // Thin edges.
  push([[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], [[0, 0], [1, 0], [1, 1], [0, 1]], 0.93);
  push([[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], [[0, 0], [1, 0], [1, 1], [0, 1]], 0.78);
  push([[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), 0.78);
  push([[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), 0.78);
  function push(verts, uvs, shade) {
    part.addQuad(texName, verts.map(rot), uvs, shade);
  }
}
function addCylinderX(out, texName, cx, cy, cz, radius, x0, x1, sides = 8) {
  for (let j = 0; j < sides; j++) {
    const a0 = (Math.PI * 2 * j) / sides;
    const a1 = (Math.PI * 2 * (j + 1)) / sides;
    const y0 = cy + Math.cos(a0) * radius, z0 = cz + Math.sin(a0) * radius;
    const y1 = cy + Math.cos(a1) * radius, z1 = cz + Math.sin(a1) * radius;
    out.addQuad(
      texName,
      [[x0, y0, z0], [x0, y1, z1], [x1, y1, z1], [x1, y0, z0]],
      [[0, 0], [0, 1], [1, 1], [1, 0]],
      j % 2 === 0 ? 0.98 : 0.82
    );
  }
  // End caps (fan).
  for (const x of [x0, x1]) {
    for (let j = 0; j < sides; j++) {
      const a0 = (Math.PI * 2 * j) / sides;
      const a1 = (Math.PI * 2 * (j + 1)) / sides;
      const p0 = [x, cy + Math.cos(a0) * radius, cz + Math.sin(a0) * radius];
      const p1 = [x, cy + Math.cos(a1) * radius, cz + Math.sin(a1) * radius];
      out.addQuad(texName, [p0, p1, [x, cy, cz], [x, cy, cz]], [[0, 0], [1, 0], [0.5, 0.5], [0.5, 0.5]], 0.86);
    }
  }
}
function saveModel(name, part) {
  const model = { name, bounds: part.bounds.map(round), textures, quads: part.quads };
  fs.writeFileSync(path.join(modelDir, name + '.json'), JSON.stringify(model) + '\n');
  return model.bounds;
}

// Static body: red box, open decorated lid, hinges, interior and comb. Overlapping decorative parts use distinct
// coordinates so no two visible faces are coplanar (prevents Z-fighting on the clasp, rims and crank bracket).
const body = makePart();
addBox(body, TEX.trim, 0.8, 0, 4.8, 15.2, 1.2, 15.2, 16); // base plinth
addBox(body, TEX.red, 1.0, 1.2, 5.0, 2.4, 7.5, 15.0, 16); // left wall
addBox(body, TEX.red, 13.6, 1.2, 5.0, 15.0, 7.5, 15.0, 16); // right wall
addBox(body, TEX.red, 2.4, 1.2, 14.0, 13.6, 7.5, 15.0, 16); // front wall
addBox(body, TEX.red, 2.4, 1.2, 5.0, 13.6, 7.5, 5.9, 16); // back wall
// Corner trim posts.
for (const [x0, z0] of [[0.9, 4.9], [14.0, 4.9], [0.9, 14.0], [14.0, 14.0]]) {
  addBox(body, TEX.trim, x0, 1.0, z0, x0 + 1.1, 7.6, z0 + 1.1, 8);
}
// Top rim frame (four edge-to-edge strips).
addBox(body, TEX.trim, 0.85, 7.3, 14.85, 15.15, 7.9, 15.15, 8);
addBox(body, TEX.trim, 0.85, 7.3, 4.85, 15.15, 7.9, 5.15, 8);
addBox(body, TEX.trim, 0.85, 7.3, 5.15, 1.15, 7.9, 14.85, 8);
addBox(body, TEX.trim, 14.85, 7.3, 5.15, 15.15, 7.9, 14.85, 8);
// Interior floor and lining panels (slightly sunk into the shell with distinct coordinates to avoid coplanar faces).
addBox(body, TEX.interior, 2.3, 1.1, 5.8, 13.7, 1.91, 14.1, 16);
addBox(body, TEX.interior, 2.35, 1.85, 5.85, 2.55, 7.28, 14.05, 16);
addBox(body, TEX.interior, 13.45, 1.85, 5.85, 13.65, 7.28, 14.05, 16);
addBox(body, TEX.interior, 2.5, 1.88, 5.85, 13.5, 7.3, 6.05, 16);
// Hinges at the back and a small gold clasp on the front.
addBox(body, TEX.gold, 3.0, 7.55, 4.72, 5.2, 8.35, 5.08, 8);
addBox(body, TEX.gold, 10.8, 7.55, 4.72, 13.0, 8.35, 5.08, 8);
addBox(body, TEX.gold, 7.2, 5.0, 14.9, 8.8, 6.4, 15.35, 8);
addBox(body, TEX.gold, 7.8, 5.5, 15.3, 8.2, 5.9, 15.6, 8);
// Comb bracket at the back of the mechanism.
addBox(body, TEX.gold, 4.8, 4.7, 6.4, 11.2, 5.4, 7.1, 8);
addBox(body, TEX.trim, 5.2, 5.35, 6.5, 10.8, 5.8, 6.95, 8);
// Inner bearing blocks on the left and right walls that support the drum axle.
addBox(body, TEX.gold, 2.5, 4.55, 9.55, 2.8, 5.45, 10.45, 8);
addBox(body, TEX.gold, 13.2, 4.55, 9.55, 13.5, 5.45, 10.45, 8);
// Open decorated lid hinged at the back, tilted back ~100 degrees.
addRotatedBox(body, TEX.lid, 1.2, 8.2, 5.2, 14.8, 9.4, 12.8, 8.2, 5.2, -100, 32);
// Outer crank mounting plate on the right wall.
addBox(body, TEX.gold, 14.9, 4.3, 9.3, 15.18, 5.7, 10.7, 8);

// Rotating inside drum with pins/stripes, axle, cog collars and the hand crank linked through the right wall.
const drum = makePart();
addCylinderX(drum, TEX.gold, 8.0, 5.0, 10.0, 1.7, 5.0, 11.0, 8);
addBox(drum, TEX.trim, 5.2, 6.45, 9.4, 10.8, 6.95, 10.6, 8);
addBox(drum, TEX.gold, 6.0, 3.15, 9.4, 10.0, 3.5, 10.6, 8);
addBox(drum, TEX.trim, 5.2, 4.4, 11.55, 10.8, 5.6, 11.85, 8);
for (const x of [6.2, 8.0, 9.8]) {
  addBox(drum, TEX.trim, x - 0.3, 6.9, 9.0, x + 0.3, 7.25, 9.5, 8);
  addBox(drum, TEX.trim, x - 0.3, 2.6, 10.5, x + 0.3, 2.95, 11.0, 8);
}
// Connecting element: brass axle from the left bearing through the drum and right wall to the crank hub.
addCylinderX(drum, TEX.gold, 8.0, 5.0, 10.0, 0.42, 2.55, 15.36, 8);
// Small cog collars flanking the drum so the mechanism visibly drives the cylinder.
addCylinderX(drum, TEX.gold, 8.0, 5.0, 10.0, 0.82, 4.68, 4.95, 8);
addCylinderX(drum, TEX.gold, 8.0, 5.0, 10.0, 0.82, 11.05, 11.32, 8);

// Rotating crank handle on the right side with clean non-overlapping boxes.
const crank = makePart();
addBox(crank, TEX.gold, 15.08, 4.33, 9.33, 15.56, 5.67, 10.67, 8); // hub
addBox(crank, TEX.trim, 15.44, 5.0, 9.8, 15.76, 8.1, 10.2, 8); // arm
addBox(crank, TEX.gold, 15.69, 5.2, 9.86, 15.95, 7.9, 10.14, 8); // gold arm inlay
addBox(crank, TEX.trim, 15.71, 7.3, 9.55, 16.0, 8.55, 10.45, 8); // knob

// Full static model for the inventory icon: body + drum + crank (unrotated).
const full = makePart();
for (const q of body.quads) full.quads.push(q);
for (const q of drum.quads) full.quads.push(q);
for (const q of crank.quads) full.quads.push(q);
for (const b of [body.bounds, drum.bounds, crank.bounds]) {
  for (let i = 0; i < 3; i++) {
    full.bounds[i] = Math.min(full.bounds[i], b[i]);
    full.bounds[3 + i] = Math.max(full.bounds[3 + i], b[3 + i]);
  }
}
saveModel('yule_music_box', full);
saveModel('yule_music_box_body', body);
saveModel('yule_music_box_drum', drum);
saveModel('yule_music_box_crank', crank);
console.log(`Generated scripted Holiday Music Box models. Bounds (px): ${full.bounds.map(round).join(', ')}`);
