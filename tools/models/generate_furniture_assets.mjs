#!/usr/bin/env node
/*
 * Generates wooden furniture (chairs, stools, connectable tables, crates) and enlarges the small decorations
 * (sled 2x1, snowman 1x2, firewood 2x2, gingerbread house 2x2, miniature spruce 1x2) from existing generated models
 * and Mojang 26.4 textures.
 * Run after convert_models.mjs and generate_cozy_decor.mjs, before generate_icons.mjs.
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const workspaceRoot = path.resolve(modRoot, '..', '..');
const mcBlock = path.join(workspaceRoot, 'docs/MinecraftReference/_src264/assets/minecraft/textures/block');
const modelDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/models');
const texDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/textures/models');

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
function makeBuilder() {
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
function addBox(builder, texture, x0, y0, z0, x1, y1, z1, tile = 16) {
  const { addQuad } = builder;
  const w = Math.abs(x1 - x0) / tile;
  const h = Math.abs(y1 - y0) / tile;
  const d = Math.abs(z1 - z0) / tile;
  const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
  addQuad(texture, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), [0, 0, -1]);
  addQuad(texture, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), [0, 0, 1]);
  addQuad(texture, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), [1, 0, 0]);
  addQuad(texture, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), [-1, 0, 0]);
  addQuad(texture, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), [0, 1, 0]);
  addQuad(texture, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), [0, -1, 0]);
}
function saveModel(name, textures, builder) {
  const model = { name, bounds: builder.bounds.map(round), textures, quads: builder.quads };
  fs.writeFileSync(path.join(modelDir, name + '.json'), JSON.stringify(model) + '\n');
  bounds[name] = model.bounds;
  return model.bounds;
}
function copyMc(src, dest) {
  fs.copyFileSync(path.join(mcBlock, src), path.join(texDir, dest));
}

const bounds = {};
copyMc('oak_planks.png', 'yule_furn_oak.png');
copyMc('spruce_planks.png', 'yule_furn_spruce.png');
copyMc('dark_oak_planks.png', 'yule_furn_dark_oak.png');

const WOODS = [
  { key: 'oak', tex: 'yule_furn_oak.png' },
  { key: 'spruce', tex: 'yule_furn_spruce.png' },
  { key: 'dark_oak', tex: 'yule_furn_dark_oak.png' }
];

function buildChair(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, 'yule_extra_red.png', 'yule_cozy_gold.png'];
  // Four legs.
  addBox(b, 0, 3.0, 0, 3.0, 4.5, 7.0, 4.5, 8);
  addBox(b, 0, 11.5, 0, 3.0, 13.0, 7.0, 4.5, 8);
  addBox(b, 0, 3.0, 0, 11.5, 4.5, 7.0, 13.0, 8);
  addBox(b, 0, 11.5, 0, 11.5, 13.0, 7.0, 13.0, 8);
  // Seat and red cushion.
  addBox(b, 0, 3.0, 7.0, 4.0, 13.0, 8.4, 13.0, 8);
  addBox(b, 1, 4.0, 8.4, 5.0, 12.0, 9.2, 12.5, 8);
  // Backrest posts and slats.
  addBox(b, 0, 3.0, 8.4, 3.5, 4.5, 14.0, 5.0, 8);
  addBox(b, 0, 11.5, 8.4, 3.5, 13.0, 14.0, 5.0, 8);
  addBox(b, 0, 4.5, 10.0, 3.8, 11.5, 11.4, 4.8, 8);
  addBox(b, 0, 4.5, 12.4, 3.8, 11.5, 13.6, 4.8, 8);
  addBox(b, 2, 7.4, 14.0, 4.0, 8.6, 14.4, 4.8, 8);
  saveModel(`yule_chair_${wood.key}`, textures, b);
}

function buildStool(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, 'yule_extra_gold.png'];
  addBox(b, 0, 3.0, 0, 3.0, 4.5, 5.5, 4.5, 8);
  addBox(b, 0, 11.5, 0, 3.0, 13.0, 5.5, 4.5, 8);
  addBox(b, 0, 3.0, 0, 11.5, 4.5, 5.5, 13.0, 8);
  addBox(b, 0, 11.5, 0, 11.5, 13.0, 5.5, 13.0, 8);
  addBox(b, 0, 3.0, 5.5, 3.5, 13.0, 6.8, 12.5, 8);
  addBox(b, 1, 4.0, 6.8, 4.5, 12.0, 7.5, 11.5, 8);
  saveModel(`yule_stool_${wood.key}`, textures, b);
}

function buildTableTop(wood) {
  const b = makeBuilder();
  const textures = [wood.tex];
  // Full edge-to-edge tabletop so adjacent tables meet with no gap or inner trim seam.
  addBox(b, 0, 0.0, 12.0, 0.0, 16.0, 14.0, 16.0, 16);
  addBox(b, 0, 1.2, 11.2, 1.2, 14.8, 12.0, 14.8, 16);
  saveModel(`yule_table_top_${wood.key}`, textures, b);
}

function buildTableLeg(wood) {
  const b = makeBuilder();
  const textures = [wood.tex];
  addBox(b, 0, 0.5, 0, 0.5, 3.0, 12.0, 3.0, 8);
  saveModel(`yule_table_leg_${wood.key}`, textures, b);
}

function buildTableFull(wood) {
  const b = makeBuilder();
  const textures = [wood.tex];
  addBox(b, 0, 0.0, 12.0, 0.0, 16.0, 14.0, 16.0, 16);
  addBox(b, 0, 1.2, 11.2, 1.2, 14.8, 12.0, 14.8, 16);
  addBox(b, 0, 0.5, 0, 0.5, 3.0, 12.0, 3.0, 8);
  addBox(b, 0, 13.0, 0, 0.5, 15.5, 12.0, 3.0, 8);
  addBox(b, 0, 0.5, 0, 13.0, 3.0, 12.0, 15.5, 8);
  addBox(b, 0, 13.0, 0, 13.0, 15.5, 12.0, 15.5, 8);
  saveModel(`yule_furniture_table_${wood.key}`, textures, b);
}

function buildCrate(wood) {
  const b = makeBuilder();
  const textures = [wood.tex, 'yule_cozy_gold.png', 'yule_cozy_spruce_log.png'];
  addBox(b, 0, 1.0, 0, 1.0, 15.0, 9.5, 15.0, 8);
  addBox(b, 2, 1.0, 0, 1.0, 2.2, 9.5, 15.0, 8);
  addBox(b, 2, 13.8, 0, 1.0, 15.0, 9.5, 15.0, 8);
  addBox(b, 2, 1.0, 0, 13.8, 15.0, 9.5, 15.0, 8);
  addBox(b, 0, 0.6, 9.5, 0.6, 15.4, 12.2, 15.4, 8);
  addBox(b, 1, 6.9, 9.2, 14.9, 9.1, 10.7, 15.4, 8);
  saveModel(`yule_crate_${wood.key}`, textures, b);
}

for (const wood of WOODS) {
  buildChair(wood);
  buildStool(wood);
  buildTableTop(wood);
  buildTableLeg(wood);
  buildTableFull(wood);
  buildCrate(wood);
}

// Chair connector rail: from the block centre toward +X; rotated in the renderer.
{
  const b = makeBuilder();
  const textures = ['yule_furn_dark_oak.png', 'yule_cozy_gold.png'];
  addBox(b, 0, 7.5, 7.5, 8.0, 16.0, 9.0, 8.6, 8);
  addBox(b, 1, 15.2, 7.0, 7.2, 16.0, 9.5, 8.8, 8);
  saveModel('yule_chair_rail', textures, b);
}

// Enlarged multi-block decorations: scale existing baked models to block-grid spans.
function transformModel(model, outName, vertexFn) {
  const outModel = { name: outName, bounds: [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity], textures: model.textures, quads: [] };
  for (const q of model.quads) {
    const v = q.v.map(vertexFn).map(p => p.map(round));
    for (const p of v) {
      for (let i = 0; i < 3; i++) {
        outModel.bounds[i] = Math.min(outModel.bounds[i], p[i]);
        outModel.bounds[3 + i] = Math.max(outModel.bounds[3 + i], p[i]);
      }
    }
    outModel.quads.push({ ...q, v });
  }
  outModel.bounds = outModel.bounds.map(round);
  fs.writeFileSync(path.join(modelDir, outName + '.json'), JSON.stringify(outModel) + '\n');
  bounds[outName] = outModel.bounds;
  return outModel;
}

// Non-uniform stretch used by small single-block variants and the existing snowman/spruce silhouettes.
function resizeModel(sourceName, outName, target, referenceBounds) {
  const model = JSON.parse(fs.readFileSync(path.join(modelDir, sourceName + '.json'), 'utf8'));
  const src = referenceBounds || model.bounds;
  const sx = target.width / (src[3] - src[0]);
  const sy = target.height / (src[4] - src[1]);
  const sz = target.depth / (src[5] - src[2]);
  return transformModel(model, outName, p => [
    target.minX + (p[0] - src[0]) * sx,
    target.minY + (p[1] - src[1]) * sy,
    target.minZ + (p[2] - src[2]) * sz
  ]);
}

// Uniform fit inside a target box, optionally rotating the source 90 degrees around Y first. Keeps natural
// proportions so enlarged houses and sleds no longer look stretched or narrow.
function resizeUniform(sourceName, outName, opts) {
  const model = JSON.parse(fs.readFileSync(path.join(modelDir, sourceName + '.json'), 'utf8'));
  const rotate = opts.rotateY90 === true;
  const raw = model.quads.map(q => q.v.map(p => (rotate ? [p[2], p[1], 16.0 - p[0]] : p.slice())));
  const src = [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity];
  for (const quad of raw) {
    for (const p of quad) {
      for (let i = 0; i < 3; i++) {
        src[i] = Math.min(src[i], p[i]);
        src[3 + i] = Math.max(src[3 + i], p[i]);
      }
    }
  }
  const scale = Math.min(opts.width / (src[3] - src[0]), opts.height / (src[4] - src[1]), opts.depth / (src[5] - src[2]));
  const cx = (src[0] + src[3]) * 0.5;
  const cz = (src[2] + src[5]) * 0.5;
  const outCx = opts.centerX;
  const outCz = opts.centerZ;
  const outModel = { name: outName, bounds: [Infinity, Infinity, Infinity, -Infinity, -Infinity, -Infinity], textures: model.textures, quads: [] };
  model.quads.forEach((q, qi) => {
    const v = raw[qi].map(p => [
      round(outCx + (p[0] - cx) * scale),
      round(opts.minY + (p[1] - src[1]) * scale),
      round(outCz + (p[2] - cz) * scale)
    ]);
    for (const p of v) {
      for (let i = 0; i < 3; i++) {
        outModel.bounds[i] = Math.min(outModel.bounds[i], p[i]);
        outModel.bounds[3 + i] = Math.max(outModel.bounds[3 + i], p[i]);
      }
    }
    outModel.quads.push({ ...q, v });
  });
  outModel.bounds = outModel.bounds.map(round);
  fs.writeFileSync(path.join(modelDir, outName + '.json'), JSON.stringify(outModel) + '\n');
  bounds[outName] = outModel.bounds;
  return outModel;
}

// Proper 2x2-footprint firewood pile: three staggered rows of horizontal logs with bark sides and log-end caps.
function buildFirewoodBig() {
  copyMc('spruce_log.png', 'yule_cozy_spruce_log.png');
  copyMc('spruce_log_top.png', 'yule_cozy_spruce_log_top.png');
  const b = makeBuilder();
  const textures = ['yule_cozy_spruce_log.png', 'yule_cozy_spruce_log_top.png'];
  const addLog = (x0, y0, z0, x1, y1, z1) => {
    const tile = 16;
    const w = (x1 - x0) / tile;
    const h = (y1 - y0) / tile;
    const d = (z1 - z0) / tile;
    const full = (u, v) => [[0, 0], [u, 0], [u, v], [0, v]];
    // Long bark sides.
    b.addQuad(0, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], full(w, h), [0, 0, -1]);
    b.addQuad(0, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], full(w, h), [0, 0, 1]);
    b.addQuad(0, [[x1, y1, z1], [x1, y1, z0], [x1, y0, z0], [x1, y0, z1]], full(d, h), [1, 0, 0]);
    b.addQuad(0, [[x0, y1, z0], [x0, y1, z1], [x0, y0, z1], [x0, y0, z0]], full(d, h), [-1, 0, 0]);
    b.addQuad(0, [[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], full(w, d), [0, 1, 0]);
    b.addQuad(0, [[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], full(w, d), [0, -1, 0]);
    // Circular-looking log-end caps.
    b.addQuad(1, [[x1, y1, z0], [x0, y1, z0], [x0, y0, z0], [x1, y0, z0]], [[0, 0], [1, 0], [1, 1], [0, 1]], [0, 0, -1]);
    b.addQuad(1, [[x0, y1, z1], [x1, y1, z1], [x1, y0, z1], [x0, y0, z1]], [[0, 0], [1, 0], [1, 1], [0, 1]], [0, 0, 1]);
  };
  const logSize = 4.95;
  const gap = 0.35;
  const cols = 5;
  const rows = 3;
  const totalW = cols * logSize + (cols - 1) * gap;
  const startX = (32.0 - totalW) * 0.5;
  for (let row = 0; row < rows; row++) {
    for (let col = 0; col < cols; col++) {
      const x0 = startX + col * (logSize + gap);
      const y0 = row * logSize;
      // Middle row is slightly recessed in Z, top row uses shorter logs to break up the silhouette.
      const inset = row === 1 ? 0.8 : row === 2 ? 1.4 : 0.0;
      addLog(x0, y0, 1.0 + inset, x0 + logSize, y0 + logSize, 31.0 - inset);
    }
  }
  // One extra top log for a natural uneven pile (still under 16px tall so the 2x1x2 footprint fits one cell high).
  const topY = rows * logSize;
  addLog(13.5, topY, 5.0, 13.5 + logSize, topY + 0.95, 27.5);
  saveModel('yule_firewood_big', textures, b);
}

// Sled: rotate the source so its long axis runs along X (2 blocks long), natural width/depth, 1 block deep.
resizeUniform('yule_sled', 'yule_sled_big', {
  rotateY90: true,
  width: 29.0,
  height: 15.5,
  depth: 14.5,
  centerX: 16.0,
  centerZ: 8.0,
  minY: 0.0
});
// Snowman stays 1x2 cells; body and arm share the same transform so the renderer can wave the arm.
const snowmanRef = JSON.parse(fs.readFileSync(path.join(modelDir, 'yule_snowman.json'), 'utf8')).bounds;
const snowmanTarget = { width: 13, height: 30, depth: 11, minX: 1.5, minY: 0, minZ: 2.5 };
resizeModel('yule_snowman', 'yule_snowman_big', snowmanTarget, snowmanRef);
resizeModel('yule_snowman_body', 'yule_snowman_big_body', snowmanTarget, snowmanRef);
resizeModel('yule_snowman_arm', 'yule_snowman_big_arm', snowmanTarget, snowmanRef);
buildFirewoodBig();
// Gingerbread house: natural proportions fitted into a 2x2 footprint, 2 blocks tall.
resizeUniform('yule_gingerbread_house', 'yule_gingerbread_house_big', {
  width: 29.0,
  height: 30.0,
  depth: 29.0,
  centerX: 16.0,
  centerZ: 16.0,
  minY: 0.0
});
resizeModel('yule_mini_spruce', 'yule_mini_spruce_big', { width: 14, height: 30, depth: 12, minX: 1, minY: 0, minZ: 2 });

// Clean holiday-table models without the old source model's overlapping glass/quartz layers (Z-fighting).
// Single 1x1 block and merged 2x2 structure use the same oak top + dark-oak legs design.
function buildHolidayTableModel(name, size) {
  const b = makeBuilder();
  const textures = ['yule_furn_oak.png', 'yule_furn_dark_oak.png', 'yule_cozy_gold.png'];
  const leg = size === 16 ? 2.2 : 2.6;
  const inset = size === 16 ? 0.8 : 1.4;
  // Legs at the outer corners.
  addBox(b, 1, inset, 0, inset, inset + leg, 14.0, inset + leg, 8);
  addBox(b, 1, size - inset - leg, 0, inset, size - inset, 14.0, inset + leg, 8);
  addBox(b, 1, inset, 0, size - inset - leg, inset + leg, 14.0, size - inset, 8);
  addBox(b, 1, size - inset - leg, 0, size - inset - leg, size - inset, 14.0, size - inset, 8);
  // Apron rails under the tabletop.
  addBox(b, 1, leg + inset, 12.6, inset * 0.7, size - leg - inset, 14.0, inset * 0.7 + 0.9, 8);
  addBox(b, 1, leg + inset, 12.6, size - inset * 0.7 - 0.9, size - leg - inset, 14.0, size - inset * 0.7, 8);
  // Full edge-to-edge plank top.
  addBox(b, 0, 0.0, 14.0, 0.0, size, 16.0, size, 16);
  // Thin gold trim around the tabletop edge.
  addBox(b, 2, 0.2, 14.6, 0.2, size - 0.2, 15.4, 0.5, 16);
  addBox(b, 2, 0.2, 14.6, size - 0.5, size - 0.2, 15.4, size - 0.2, 16);
  addBox(b, 2, 0.2, 14.6, 0.5, 0.5, 15.4, size - 0.5, 16);
  addBox(b, 2, size - 0.5, 14.6, 0.5, size - 0.2, 15.4, size - 0.5, 16);
  saveModel(name, textures, b);
}
buildHolidayTableModel('yule_table', 16);
buildHolidayTableModel('yule_table_2x2', 32);

console.log('Generated furniture and enlarged decor models. Bounds:');
for (const [name, b] of Object.entries(bounds)) {
  console.log(`${name}: ${b.map((v, i) => (i < 3 ? Math.max(0, v) : Math.min(16 * 2, v)) / 16).map(v => v.toFixed(4) + 'F').join(', ')}`);
}
