#!/usr/bin/env node
/*
 * Generates Thaumic Yule's original holiday music-box tunes and sound effects as OGG Vorbis files.
 * All audio is synthesized from scratch here: no third-party recordings are used. The music-box melodies are
 * traditional public-domain tunes (Jingle Bells 1857, Deck the Halls traditional 16th c. Welsh, Silent Night 1818).
 *
 * Usage: node tools/audio/generate_audio.mjs
 * ffmpeg must be on PATH (or set FFMPEG to the executable path).
 */
import fs from 'node:fs';
import path from 'node:path';
import os from 'node:os';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const modRoot = path.resolve(scriptDir, '..', '..');
const outDir = path.join(modRoot, 'src/main/resources/assets/thaumicyule/sounds');
const tmpDir = path.join(os.tmpdir(), 'thaumicyule-audio');
fs.mkdirSync(outDir, { recursive: true });
fs.mkdirSync(tmpDir, { recursive: true });
const FFMPEG = process.env.FFMPEG || 'ffmpeg';
const SR = 44100;
const TAU = Math.PI * 2;

function rng(seed) {
  let s = seed >>> 0;
  return () => {
    s = (s * 1664525 + 1013904223) >>> 0;
    return s / 4294967296;
  };
}

class Track {
  constructor(seconds) {
    this.length = Math.ceil(seconds * SR);
    this.data = new Float32Array(this.length);
  }
  add(index, value) {
    if (index >= 0 && index < this.length) this.data[index] += value;
  }
  addAt(timeSec, value) {
    this.add(Math.round(timeSec * SR), value);
  }
  normalize(peak = 0.9) {
    let max = 0;
    for (let i = 0; i < this.length; i++) max = Math.max(max, Math.abs(this.data[i]));
    if (max > 1e-6) {
      const gain = peak / max;
      for (let i = 0; i < this.length; i++) this.data[i] *= gain;
    }
  }
  softClip() {
    for (let i = 0; i < this.length; i++) this.data[i] = Math.tanh(this.data[i] * 1.1) * 0.92;
  }
  addDelay(delaySec, gain) {
    const delay = Math.round(delaySec * SR);
    const src = Float32Array.from(this.data);
    for (let i = delay; i < this.length; i++) this.data[i] += src[i - delay] * gain;
  }
}

function midiHz(midi) {
  return 440 * Math.pow(2, (midi - 69) / 12);
}

function addMusicBox(track, start, midi, dur, amp = 0.3, pan = 0) {
  const f = midiHz(midi);
  const startIdx = Math.round(start * SR);
  const total = Math.min(track.length - startIdx, Math.ceil((dur + 2.3) * SR));
  if (total <= 0) return;
  const partials = [
    [1.0, 1.0, 3.0],
    [2.003, 0.42, 5.4],
    [3.012, 0.2, 7.8],
    [4.16, 0.1, 10.5],
    [5.43, 0.055, 14.0],
    [6.8, 0.03, 18.0]
  ];
  const detune = 1.0 + pan * 0.0007;
  for (let i = 0; i < total; i++) {
    const t = i / SR;
    const attack = t < 0.006 ? t / 0.006 : 1;
    let sample = 0;
    for (const [ratio, gain, tau] of partials) {
      const p = TAU * f * ratio * detune * t;
      sample += gain * Math.exp(-t * tau) * (Math.sin(p) + Math.sin(p * 1.0017)) * 0.5;
    }
    // Tiny mechanical pluck transient.
    if (t < 0.012) sample += (Math.random() * 2 - 1) * 0.12 * (1 - t / 0.012);
    const release = t > dur ? Math.exp(-(t - dur) * 3.2) : 1;
    track.add(startIdx + i, sample * amp * attack * release);
  }
}

function addBell(track, start, baseFreq, dur, amp, metal = 1) {
  const partials = [
    [0.5, 0.35, 1.4],
    [1.0, 0.7, 2.2],
    [1.19, 0.32, 3.1],
    [1.51, 0.28, 4.0],
    [2.02, 0.24, 5.0],
    [2.74, 0.14, 7.0],
    [3.6, 0.1, 9.0],
    [4.9, 0.07 * metal, 12.0]
  ];
  const startIdx = Math.round(start * SR);
  const total = Math.min(track.length - startIdx, Math.ceil(dur * SR));
  for (let i = 0; i < total; i++) {
    const t = i / SR;
    const attack = t < 0.004 ? t / 0.004 : 1;
    let s = 0;
    for (const [ratio, gain, tau] of partials) {
      s += gain * Math.exp(-t * tau) * Math.sin(TAU * baseFreq * ratio * t);
    }
    track.add(startIdx + i, s * amp * attack);
  }
}

function addNoise(track, start, dur, amp, mode = 'white', seed = 123) {
  const rand = rng(seed);
  const startIdx = Math.round(start * SR);
  const total = Math.min(track.length - startIdx, Math.ceil(dur * SR));
  let lp = 0;
  let hpPrev = 0;
  for (let i = 0; i < total; i++) {
    const t = i / SR;
    const env = Math.min(1, t / 0.01) * Math.max(0, 1 - t / dur);
    let n = rand() * 2 - 1;
    if (mode === 'low') {
      lp += (n - lp) * 0.08;
      n = lp;
    } else if (mode === 'high') {
      const hp = n - hpPrev;
      hpPrev = n;
      n = hp * 0.8;
    } else if (mode === 'band') {
      lp += (n - lp) * 0.22;
      const hp = lp - hpPrev;
      hpPrev = lp;
      n = hp;
    }
    track.add(startIdx + i, n * env * amp);
  }
}

function addTone(track, start, midi, dur, amp, wave = 'sine', vibrato = 0, vibratoRate = 5.5) {
  const f = midiHz(midi);
  const startIdx = Math.round(start * SR);
  const total = Math.min(track.length - startIdx, Math.ceil(dur * SR));
  for (let i = 0; i < total; i++) {
    const t = i / SR;
    const env = Math.min(1, t / 0.02) * Math.min(1, (dur - t) / 0.08);
    const vib = vibrato ? Math.sin(TAU * vibratoRate * t) * vibrato : 0;
    const phase = TAU * f * t + vib;
    let s;
    if (wave === 'triangle') {
      const p = (f * t) % 1;
      s = 4 * Math.abs(p - 0.5) - 1;
    } else if (wave === 'square') {
      s = Math.sin(phase) > 0 ? 1 : -1;
      s *= 0.6;
    } else {
      s = Math.sin(phase);
    }
    track.add(startIdx + i, s * env * amp);
  }
}

function addPad(track, start, midis, dur, amp) {
  for (let n = 0; n < midis.length; n++) {
    const f = midiHz(midis[n]);
    const startIdx = Math.round(start * SR);
    const total = Math.min(track.length - startIdx, Math.ceil(dur * SR));
    for (let i = 0; i < total; i++) {
      const t = i / SR;
      const env = Math.min(1, t / 0.25) * Math.min(1, (dur - t) / 0.4);
      const s = (Math.sin(TAU * f * t) + 0.35 * Math.sin(TAU * f * 2 * t)) * 0.5;
      track.add(startIdx + i, s * env * amp);
    }
  }
}

function writeWav(file, track) {
  const numSamples = track.length;
  const buffer = Buffer.alloc(44 + numSamples * 2);
  buffer.write('RIFF', 0);
  buffer.writeUInt32LE(36 + numSamples * 2, 4);
  buffer.write('WAVE', 8);
  buffer.write('fmt ', 12);
  buffer.writeUInt32LE(16, 16);
  buffer.writeUInt16LE(1, 20);
  buffer.writeUInt16LE(1, 22);
  buffer.writeUInt32LE(SR, 24);
  buffer.writeUInt32LE(SR * 2, 28);
  buffer.writeUInt16LE(2, 32);
  buffer.writeUInt16LE(16, 34);
  buffer.write('data', 36);
  buffer.writeUInt32LE(numSamples * 2, 40);
  for (let i = 0; i < numSamples; i++) {
    const s = Math.max(-1, Math.min(1, track.data[i]));
    buffer.writeInt16LE(Math.round(s * 32767), 44 + i * 2);
  }
  fs.writeFileSync(file, buffer);
}

function encodeOgg(relativePath, track) {
  const wavPath = path.join(tmpDir, relativePath.replace(/[\\/]/g, '_') + '.wav');
  const outPath = path.join(outDir, relativePath + '.ogg');
  fs.mkdirSync(path.dirname(outPath), { recursive: true });
  writeWav(wavPath, track);
  const result = spawnSync(FFMPEG, ['-y', '-loglevel', 'error', '-i', wavPath, '-c:a', 'libvorbis', '-q:a', '4', outPath], { encoding: 'utf8' });
  if (result.status !== 0) {
    console.error(result.stderr || result.error);
    throw new Error('ffmpeg failed for ' + relativePath);
  }
  fs.unlinkSync(wavPath);
  const kb = (fs.statSync(outPath).size / 1024).toFixed(1);
  console.log(`${relativePath}.ogg (${kb} KB)`);
}

// ---- music box tunes ----

function buildMusicBoxSong(events, tempoBpm, seconds, bassMidi = [], tail = 2.5) {
  const track = new Track(seconds + tail);
  const beat = 60 / tempoBpm;
  let maxEnd = 0;
  for (const [startBeat, midi, beats, amp] of events) {
    const start = startBeat * beat;
    addMusicBox(track, start, midi, beats * beat, amp ?? 0.32, Math.sin(start * 2.1) * 0.5);
    maxEnd = Math.max(maxEnd, start + beats * beat + 2.2);
  }
  for (const [startBeat, midi, beats] of bassMidi) {
    const start = startBeat * beat;
    addMusicBox(track, start, midi, beats * beat, 0.15, -0.4);
  }
  // Soft sleigh-bell ticks every two beats.
  const totalBeats = Math.max(1, Math.floor((maxEnd / beat)));
  for (let b = 0; b < totalBeats; b += 2) {
    addNoise(track, b * beat, 0.09, 0.018, 'high', 700 + b);
    addBell(track, b * beat, 2750 + ((b * 37) % 400), 0.22, 0.03, 1.2);
  }
  track.addDelay(0.11, 0.16);
  track.addDelay(0.19, 0.09);
  track.normalize(0.86);
  return track;
}

// Jingle Bells (chorus, public domain 1857). E5-centred music box.
const jingleBells = [
  [0, 76, 1], [1, 76, 1], [2, 76, 2], [4, 76, 1], [5, 76, 1], [6, 76, 2],
  [8, 76, 1], [9, 79, 1], [10, 72, 1], [11, 74, 1], [12, 76, 4],
  [16, 77, 1], [17, 77, 1], [18, 77, 1], [19, 77, 1],
  [20, 77, 1], [21, 76, 1], [22, 76, 1], [23, 76, 1],
  [24, 76, 1], [25, 74, 1], [26, 74, 1], [27, 76, 1],
  [28, 74, 2], [30, 79, 2],
  [32, 76, 1], [33, 76, 1], [34, 76, 2], [36, 76, 1], [37, 76, 1], [38, 76, 2],
  [40, 76, 1], [41, 79, 1], [42, 72, 1], [43, 74, 1], [44, 76, 4],
  [48, 77, 1], [49, 77, 1], [50, 77, 1], [51, 77, 1],
  [52, 77, 1], [53, 76, 1], [54, 76, 1], [55, 76, 1],
  [56, 79, 1], [57, 79, 1], [58, 77, 1], [59, 74, 1],
  [60, 72, 4]
];
const jingleBass = [];
for (let bar = 0; bar < 16; bar++) {
  const chord = [[48, 55], [48, 55], [48, 55], [48, 52], [53, 57], [53, 57], [55, 50], [48, 55]][bar % 8];
  jingleBass.push([bar * 4, chord[0], 2], [bar * 4 + 2, chord[1], 2]);
}
encodeOgg('music_box/jingle', buildMusicBoxSong(jingleBells, 152, 64 * (60 / 152) + 2.8, jingleBass));

// Deck the Halls (traditional Welsh melody, public domain).
const deckHalls = [
  [0, 77, 1], [1, 79, 1], [2, 81, 1], [3, 77, 1],
  [4, 81, 1], [5, 79, 1], [6, 77, 1], [7, 76, 1],
  [8, 74, 1], [9, 74, 1], [10, 76, 1], [11, 77, 1],
  [12, 77, 1], [13, 76, 1], [14, 76, 1.5],
  [16, 77, 1], [17, 77, 1], [18, 79, 1], [19, 81, 1],
  [20, 81, 1], [21, 79, 1], [22, 77, 1], [23, 76, 1],
  [24, 74, 1], [25, 74, 1], [26, 76, 1], [27, 77, 1],
  [28, 76, 1], [29, 74, 1], [30, 72, 2],
  [32, 81, 1], [33, 81, 1], [34, 81, 1], [35, 81, 1],
  [36, 79, 1], [37, 77, 1], [38, 76, 1], [39, 77, 1],
  [40, 79, 1], [41, 79, 1], [42, 77, 1], [43, 76, 1],
  [44, 74, 1], [45, 76, 1], [46, 74, 2],
  [48, 77, 1], [49, 79, 1], [50, 81, 1], [51, 77, 1],
  [52, 81, 1], [53, 79, 1], [54, 77, 1], [55, 76, 1],
  [56, 74, 1], [57, 74, 1], [58, 76, 1], [59, 77, 1],
  [60, 77, 1], [61, 76, 1], [62, 74, 2],
  [64, 77, 1], [65, 81, 1], [66, 84, 1], [67, 81, 1],
  [68, 79, 1], [69, 77, 1], [70, 74, 1], [71, 77, 1],
  [72, 79, 1], [73, 81, 1], [74, 77, 1], [75, 76, 1],
  [76, 74, 1], [77, 76, 1], [78, 77, 2]
];
const deckBass = [];
for (let bar = 0; bar < 20; bar++) {
  const chord = [[53, 57], [53, 57], [50, 53], [53, 57], [53, 57], [53, 57], [50, 53], [48, 55], [53, 57], [48, 55]][bar % 10];
  deckBass.push([bar * 4, chord[0], 2], [bar * 4 + 2, chord[1], 2]);
}
encodeOgg('music_box/deck', buildMusicBoxSong(deckHalls, 164, 80 * (60 / 164) + 3.2, deckBass));

// Silent Night (Gruber/Mohr 1818, public domain), gentle 3/4 music box.
const silentNight = [
  [0, 79, 1.5], [1.5, 81, 0.5], [2, 79, 1], [3, 76, 3],
  [6, 79, 1.5], [7.5, 81, 0.5], [8, 79, 1], [9, 76, 3],
  [12, 86, 1.5], [13.5, 86, 0.5], [14, 83, 1], [15, 84, 3],
  [18, 84, 1.5], [19.5, 79, 0.5], [20, 81, 1], [21, 83, 3],
  [24, 81, 1], [25, 81, 1], [26, 84, 1], [27, 83, 1.5], [28.5, 81, 0.5], [29, 79, 2],
  [32, 79, 1.5], [33.5, 81, 0.5], [34, 79, 1], [35, 76, 3],
  [38, 83, 1.5], [39.5, 86, 0.5], [40, 88, 1], [41, 86, 3],
  [44, 84, 1.5], [45.5, 86, 0.5], [46, 84, 1], [47, 83, 3],
  [50, 81, 1.5], [51.5, 83, 0.5], [52, 81, 1], [53, 79, 3]
];
const silentBass = [];
for (let bar = 0; bar < 18; bar++) {
  const chord = [[48, 55, 60], [48, 55, 60], [50, 55, 62], [48, 55, 64], [53, 57, 65], [48, 55, 60]][bar % 6];
  silentBass.push([bar * 3, chord[0], 1], [bar * 3 + 1, chord[1], 1], [bar * 3 + 2, chord[2], 1]);
}
encodeOgg('music_box/silent', buildMusicBoxSong(silentNight, 74, 56 * (60 / 74) + 3.2, silentBass));

// ---- sound effects ----

// Jingle bells cluster.
{
  const t = new Track(1.5);
  for (let i = 0; i < 3; i++) {
    const start = i * 0.16;
    for (let k = 0; k < 4; k++) {
      addBell(t, start + k * 0.004, 2500 + i * 230 + k * 170, 0.7, 0.15, 1.4);
    }
    addNoise(t, start, 0.12, 0.08, 'high', 31 + i);
  }
  t.addDelay(0.09, 0.12);
  t.normalize(0.85);
  encodeOgg('fx/jingle_bells', t);
}

// Magical sparkle.
{
  const t = new Track(1.1);
  const rand = rng(77);
  for (let i = 0; i < 9; i++) {
    const midi = 88 + Math.floor(rand() * 20);
    addMusicBox(t, i * 0.055, midi, 0.25, 0.2, (rand() - 0.5));
  }
  addNoise(t, 0.0, 0.5, 0.04, 'high', 91);
  t.addDelay(0.07, 0.2);
  t.normalize(0.8);
  encodeOgg('fx/sparkle', t);
}

// Single bell ring.
{
  const t = new Track(1.9);
  addBell(t, 0, 660, 1.8, 0.35, 1.0);
  addBell(t, 0.01, 990, 1.1, 0.16, 1.0);
  addNoise(t, 0, 0.04, 0.12, 'high', 11);
  t.addDelay(0.13, 0.12);
  t.normalize(0.85);
  encodeOgg('fx/bell_ring', t);
}

// Nutcracker wooden clack.
{
  const t = new Track(0.55);
  for (const offset of [0, 0.16, 0.30]) {
    const startIdx = Math.round(offset * SR);
    const len = Math.round(0.09 * SR);
    for (let i = 0; i < len && startIdx + i < t.length; i++) {
      const x = i / SR;
      const env = Math.exp(-x * 70);
      const s = Math.sin(TAU * 390 * x) * 0.5 + Math.sin(TAU * 820 * x) * 0.35 + Math.sin(TAU * 1370 * x) * 0.15;
      t.add(startIdx + i, s * env * 0.5);
    }
    addNoise(t, offset, 0.025, 0.35, 'low', 40 + Math.round(offset * 100));
  }
  t.normalize(0.8);
  encodeOgg('fx/nutcracker_clack', t);
}

// Snow globe shake.
{
  const t = new Track(1.4);
  addNoise(t, 0, 0.55, 0.25, 'band', 5);
  addNoise(t, 0.18, 0.45, 0.18, 'band', 6);
  const rand = rng(15);
  for (let i = 0; i < 14; i++) {
    const start = 0.05 + i * 0.06;
    addMusicBox(t, start, 93 + Math.floor(rand() * 16), 0.18, 0.13, rand() - 0.5);
  }
  t.addDelay(0.08, 0.14);
  t.normalize(0.78);
  encodeOgg('fx/snow_globe_shake', t);
}

// Tea kettle whistle.
{
  const t = new Track(1.5);
  const startIdx = 0;
  const total = Math.round(1.35 * SR);
  for (let i = 0; i < total; i++) {
    const x = i / SR;
    const env = Math.min(1, x / 0.08) * Math.min(1, (1.35 - x) / 0.15);
    const rise = Math.min(1, x / 1.1);
    const f = 1450 + 420 * rise + 18 * Math.sin(TAU * 6.5 * x);
    const s = Math.sin(TAU * f * x) * 0.5 + Math.sin(TAU * f * 2 * x) * 0.14;
    t.add(startIdx + i, s * env * 0.4);
  }
  addNoise(t, 0, 1.25, 0.09, 'band', 22);
  t.normalize(0.72);
  encodeOgg('fx/kettle_whistle', t);
}

// Music box lid/click.
{
  const t = new Track(0.4);
  addBell(t, 0, 1900, 0.18, 0.25, 1.2);
  addNoise(t, 0.0, 0.05, 0.25, 'high', 3);
  addNoise(t, 0.12, 0.06, 0.18, 'low', 4);
  t.normalize(0.72);
  encodeOgg('fx/music_box_click', t);
}

// Ornament chime.
{
  const t = new Track(1.3);
  const notes = [81, 84, 88];
  notes.forEach((m, i) => addMusicBox(t, i * 0.09, m, 0.35, 0.24, (i - 1) * 0.4));
  addNoise(t, 0, 0.2, 0.04, 'high', 83);
  t.addDelay(0.08, 0.16);
  t.normalize(0.8);
  encodeOgg('fx/ornament_chime', t);
}

// Tree level up fanfare.
{
  const t = new Track(3.4);
  const notes = [72, 76, 79, 84, 79, 84, 88, 91, 96];
  notes.forEach((m, i) => {
    addMusicBox(t, i * 0.14, m, 0.45, 0.26, Math.sin(i) * 0.5);
    addTone(t, i * 0.14, m - 12, 0.35, 0.06, 'triangle');
  });
  addPad(t, 0.5, [60, 64, 67, 72], 2.4, 0.12);
  addNoise(t, 0, 1.6, 0.04, 'high', 101);
  t.addDelay(0.12, 0.16);
  t.normalize(0.86);
  encodeOgg('fx/tree_levelup', t);
}

// Festival mood level up fanfare.
{
  const t = new Track(3.2);
  const melody = [72, 76, 79, 84, 86, 88];
  melody.forEach((m, i) => {
    addMusicBox(t, i * 0.16, m + 12, 0.5, 0.26, Math.sin(i * 1.7) * 0.5);
    addBell(t, i * 0.16, midiHz(m), 0.7, 0.11, 0.8);
  });
  addPad(t, 0.0, [60, 64, 67], 1.2, 0.13);
  addPad(t, 0.95, [65, 69, 72, 76], 2.0, 0.13);
  addNoise(t, 0, 1.8, 0.035, 'high', 202);
  t.addDelay(0.13, 0.18);
  t.normalize(0.87);
  encodeOgg('fx/festival_levelup', t);
}

// Mailbox open: page rustle + chime.
{
  const t = new Track(1.5);
  addNoise(t, 0, 0.35, 0.16, 'band', 61);
  addNoise(t, 0.22, 0.3, 0.1, 'high', 62);
  addBell(t, 0.08, 1320, 0.8, 0.18, 0.8);
  addMusicBox(t, 0.15, 84, 0.3, 0.2, -0.3);
  addMusicBox(t, 0.27, 88, 0.3, 0.2, 0.3);
  t.addDelay(0.09, 0.12);
  t.normalize(0.78);
  encodeOgg('fx/mailbox_open', t);
}

// Gift unwrap / sparkle burst.
{
  const t = new Track(1.6);
  addNoise(t, 0, 0.28, 0.22, 'band', 71);
  const rand = rng(44);
  for (let i = 0; i < 11; i++) {
    addMusicBox(t, 0.12 + i * 0.06, 86 + Math.floor(rand() * 20), 0.3, 0.17, rand() - 0.5);
  }
  addBell(t, 0.1, 880, 0.9, 0.14, 0.9);
  t.addDelay(0.1, 0.14);
  t.normalize(0.82);
  encodeOgg('fx/gift_open', t);
}

// Table ready fanfare.
{
  const t = new Track(3.1);
  const melody = [79, 84, 86, 88, 91];
  melody.forEach((m, i) => {
    addMusicBox(t, i * 0.18, m, 0.5, 0.25, Math.sin(i * 2.1) * 0.4);
    addBell(t, i * 0.18 + 0.02, midiHz(m - 12), 1.0, 0.12, 0.9);
  });
  addPad(t, 0.0, [64, 67, 72], 1.4, 0.12);
  addPad(t, 1.0, [65, 69, 72, 76], 2.0, 0.12);
  t.addDelay(0.12, 0.15);
  t.normalize(0.85);
  encodeOgg('fx/table_ready', t);
}

// Feast blessing soft chime.
{
  const t = new Track(1.5);
  [72, 76, 79, 84].forEach((m, i) => addMusicBox(t, i * 0.09, m, 0.4, 0.22, (i - 1.5) * 0.3));
  addPad(t, 0, [60, 64, 67], 1.1, 0.12);
  t.addDelay(0.1, 0.16);
  t.normalize(0.78);
  encodeOgg('fx/feast_blessing', t);
}

// Paper wrap rustle.
{
  const t = new Track(0.9);
  addNoise(t, 0, 0.22, 0.22, 'band', 81);
  addNoise(t, 0.16, 0.26, 0.18, 'high', 82);
  addNoise(t, 0.38, 0.2, 0.12, 'band', 83);
  t.normalize(0.72);
  encodeOgg('fx/wrap_rustle', t);
}

// Fireplace stoke.
{
  const t = new Track(1.2);
  addNoise(t, 0, 0.55, 0.35, 'low', 91);
  addNoise(t, 0.05, 0.35, 0.15, 'high', 92);
  addBell(t, 0.05, 1800, 0.3, 0.08, 1.2);
  t.normalize(0.75);
  encodeOgg('fx/fire_stoke', t);
}

// Planner open / page turn.
{
  const t = new Track(0.8);
  addNoise(t, 0, 0.2, 0.14, 'high', 111);
  addMusicBox(t, 0.05, 84, 0.25, 0.16, -0.2);
  t.addDelay(0.08, 0.1);
  t.normalize(0.7);
  encodeOgg('fx/planner_open', t);
}

console.log('Audio generation complete.');
