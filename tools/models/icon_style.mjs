/*
 * Shared 16x16 item-icon styling: JAPPA-inspired dark coloured silhouette outline plus a soft upper-left light rim and
 * lower-right shade. Used by the model icon renderer, the aura icon generator and the custom treat/almanac icons.
 */
const clamp = (v) => Math.max(0, Math.min(255, Math.round(v)));
const mix = (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];
const luma = (c) => 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2];

function adjustColor(c, saturation, contrast) {
  let out = c;
  if (saturation !== 1) {
    const l = luma(out);
    out = [l + (out[0] - l) * saturation, l + (out[1] - l) * saturation, l + (out[2] - l) * saturation];
  }
  if (contrast !== 1) {
    out = [128 + (out[0] - 128) * contrast, 128 + (out[1] - 128) * contrast, 128 + (out[2] - 128) * contrast];
  }
  return [clamp(out[0]), clamp(out[1]), clamp(out[2])];
}

/**
 * Returns a styled copy of a 16x16 RGBA buffer. Opaque pixels get optional saturation/contrast, an upper-left rim
 * highlight and a lower-right shade; transparent cells touching the silhouette receive a dark coloured outline derived
 * from the neighbouring pixel colour (never flat black).
 */
export function stylizeIcon(rgba, opts = {}) {
  const size = opts.size ?? 16;
  const threshold = opts.alphaThreshold ?? 64;
  const source = rgba;
  const out = new Uint8Array(size * size * 4);
  const opaque = (x, y) => x >= 0 && y >= 0 && x < size && y < size && source[(y * size + x) * 4 + 3] >= threshold;
  const getColor = (x, y) => {
    const o = (y * size + x) * 4;
    return [source[o], source[o + 1], source[o + 2]];
  };
  const put = (x, y, c, a = 255) => {
    if (x < 0 || y < 0 || x >= size || y >= size) return;
    const o = (y * size + x) * 4;
    out[o] = clamp(c[0]); out[o + 1] = clamp(c[1]); out[o + 2] = clamp(c[2]); out[o + 3] = a;
  };

  const saturation = opts.saturation ?? 1;
  const contrast = opts.contrast ?? 1;
  const highlight = opts.highlight ?? 0.24;
  const shade = opts.shade ?? 0.16;
  const highlightColor = opts.highlightColor ?? [255, 250, 234];
  const shadeColor = opts.shadeColor ?? [22, 18, 28];

  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      if (!opaque(x, y)) continue;
      let c = adjustColor(getColor(x, y), saturation, contrast);
      const topEdge = !opaque(x, y - 1);
      const leftEdge = !opaque(x - 1, y);
      const bottomEdge = !opaque(x, y + 1);
      const rightEdge = !opaque(x + 1, y);
      const l = luma(c);
      if ((topEdge || leftEdge) && highlight > 0) {
        const corner = topEdge && leftEdge ? 1.25 : 0.75;
        // Keep highlights from blowing out already-bright pixels.
        const amount = highlight * corner * (1 - l / 255 * 0.45);
        c = mix(c, highlightColor, Math.max(0, Math.min(1, amount)));
      }
      if ((bottomEdge || rightEdge) && shade > 0) {
        const corner = bottomEdge && rightEdge ? 1.25 : 0.75;
        const amount = shade * corner * (0.45 + l / 255 * 0.55);
        c = mix(c, shadeColor, Math.max(0, Math.min(1, amount)));
      }
      put(x, y, c, 255);
    }
  }

  if (opts.outline !== false) {
    const darkFactor = opts.darkFactor ?? 17;
    const darkBase = opts.darkBase ?? [16, 18, 26];
    const diagonal = opts.diagonalOutline ?? false;
    for (let y = 0; y < size; y++) {
      for (let x = 0; x < size; x++) {
        if (opaque(x, y)) continue;
        const samples = [];
        if (opaque(x - 1, y)) samples.push([x - 1, y]);
        if (opaque(x + 1, y)) samples.push([x + 1, y]);
        if (opaque(x, y - 1)) samples.push([x, y - 1]);
        if (opaque(x, y + 1)) samples.push([x, y + 1]);
        if (diagonal && samples.length === 0) {
          if (opaque(x - 1, y - 1)) samples.push([x - 1, y - 1]);
          if (opaque(x + 1, y - 1)) samples.push([x + 1, y - 1]);
          if (opaque(x - 1, y + 1)) samples.push([x - 1, y + 1]);
          if (opaque(x + 1, y + 1)) samples.push([x + 1, y + 1]);
        }
        if (samples.length === 0) continue;
        let r = 0, g = 0, b = 0;
        for (const [sx, sy] of samples) {
          const c = getColor(sx, sy);
          r += c[0]; g += c[1]; b += c[2];
        }
        r /= samples.length; g /= samples.length; b /= samples.length;
        // Coloured dark outline: preserves the local hue while staying clearly darker than the icon body.
        const f = darkFactor / 100;
        put(x, y, [r * f + darkBase[0], g * f + darkBase[1], b * f + darkBase[2]], 255);
      }
    }
  }
  return out;
}
