# Thaumic Yule

Holiday magic for Minecraft 1.7.10, powered by Thaumcraft 4. Place a wall-mounted Holiday Planning Table to create a
holiday mood region, feed festive treats dropped by gifts to the Thaum-Yolka, evolve it by draining essentia from nearby
warded jars, hang tiered ornaments, unlock holiday effects and passive upgrades, receive gifts from Frost's magic
mailbox, and build a 2x2 holiday table covered with eight magical dishes.

## Contents

- **Holiday Planning Table.** A wall-mounted 3D calendar/board crafted from 3 paper, a book and a feather (shaped).
  Placing it creates a starting 15x15 region (half-extent 7) around the table. Mood can be raised even without a tree
  using snow, decorations and tables, but the top level cannot be reached without a tree. Right-click the table to open
  the region screen with the current tree level, holiday mood level, score breakdown, region size, gift count/spawn
  interval, a 3D region toggle, tabbed Holiday Effects, Passive upgrades and question-mark help tooltips.
- **Thaum-Yolka.** The Frozen Solstice Sapling grows through nine stages (tree levels 0-8; 2.5, 6, 10.5, 15.5, 21.5,
  28, 34.5, 41 and 48 blocks). Each level has two steps:
  1. **Treats.** Gifts drop festive treats (three types: Baking, Sweets and Toys; three tiers each). Right-click the
     tree with a treat to fill its matching bar. Treat tiers fill 1/2/4 points; the rare Winter Star treat fills all
     three bars by 2. All three bars must be full before the tree can evolve.
  2. **Essentia evolution.** Place ordinary Thaumcraft Warded Jars (not Void Jars) with the required essentia within
     the configured radius and press Evolve in the tree screen. Evolution drains the jars, plays an essentia suction
     animation and then grows the tree with fireworks, sound and a chat announcement. Only one tree (the strongest one)
     counts for a planning-table region.
- **Tree screen.** A compact near-square container screen (340x320) with the tree level and height, mood points, three
  treat bars, the Evolve button, essence aspect rows showing the aspect icon, name and available/required amounts,
  the ornament mood points, ten hangable slots (3 bauble, 3 garland, 3 tinsel, 1 topper), a separate paint slot that never
  affects mood, plus player inventory.
  Aspect names follow Thaumcraft discovery: an unknown aspect shows `???`, and its name appears only after discovery;
  the tooltip explains why `???` is shown and lists the aspect components when known. Long explanations are shown
  through question-mark help badges and hover tooltips. Ornament slots show padlock overlays while locked.
- **Tree ornaments.** Each of the three hanging categories has 3 slots — unlocked at tree levels 1, 2 and 3 — and the
  tree has one topper slot unlocked at level 1. Every hanging category has 15 variants (3 colour variants for each of
  5 tiers); the bauble category also has three glowing blocky candle ornaments (red, gold and green) at tier 3, and the
  topper has 5 glowing cube tiers. The ornament tier is the minimum tree level required, and a higher-level tree can
  always wear lower-tier ornaments; every next tier is crafted from 4 copies of the same colour variant plus a new
  resource. Mood points per hanging slot are 10/20/30/45/60 by tier; topper points are 20/40/60/90/120. Player-hung
  ornaments render on seven rings covering the expanded lower tiers up to the top (two rings at level 1, three at
  level 2, four at level 3 and all seven from level 4+): glossy cube baubles with a metal cap scale with tree level
  (`0.17 + stage*0.012`) and are distributed evenly by arc length around the rounded-square canopy. Each filled
  garland or tinsel slot wraps one thin continuous wavy helical strand from the very top to the bottom with 2.4-4
  crossing turns (half the previous cross-section; garlands with fixed multicoloured bulbs, tinsel as a thin ribbon),
  and multiple filled slots spread their starting points evenly around the circumference. The tree itself is
  static and each stage model has its own baked stand, small base trinket ring and (from level 4) trunk tinsel wrap:
  level 0-1 have a simple wooden stand with four legs (level 1 adds a cloth top with gold rim), then the widening
  layered skirt gains a middle band (level 3), snow ruffle (level 4), contrasting second skirt layer (level 6) and
  extra accent trim (level 7+), always low enough to step onto. Smaller baked presents, gumdrops, candy canes and
  baubles rest on the stand, and one to three tinsel strands spiral around the exposed trunk from level 4 (no
  ornaments are baked onto the branches). Candle ornaments burn with animated flame frames and emissive light. The
  topper renders a raised luminous cube with small crown cubes on the trunk spire above the foliage, and the tree's
  aura grows stronger and reaches farther with every ornament. The slightly faceted, more blocky tree uses a varied
  evergreen palette and baked sun/AO-style shading (brighter light-facing branches, darker lower/inner shells and
  undersides) so the tree reads with depth instead of one flat green. Breaking and replacing a tree keeps its level
  and treat progress on the dropped item.
- **Tree paints.** The tree screen has a dedicated paint slot that changes only the foliage colour/pattern and never
  adds or removes mood points. There are 15 paints: simple evergreen, blue, cyan, gold, silver, crimson, purple and
  frost solid colours, plus rare pattern paints — aurora, sunset, polka dots, candy stripes, royal stripes, rainbow and
  midnight. Simple paints appear in common/rare gifts and mailbox letters; rare pattern paints only appear in
  epic/legendary rewards, so they are much rarer. Paint stays in the slot and can be swapped or removed at any time.
  `/yuletide kit` includes all 15 paints.
- **Holiday mood scoring.**
  | Source | Points | Cap / limit |
  | --- | --- | --- |
  | Snow blocks and snow layers | +3 each | 6 counted per mood level, caps at 54 blocks from level 9 (18..162 points) |
  | Decorations (all decoration, furniture and crate blocks) | +5 each | 6 counted per mood level, caps at 54 blocks from level 9 (30..270 points) |
  | Tree ornaments | 10/20/30/45/60 per hanging slot, 20/40/60/90/120 topper | 9 hanging slots + 1 topper (660 points max) |
  | Active 2x2 holiday tables | +50 each | only active tables count; cap 1/2/3/4/5 by mood level, 4 at level 4 and 5 from level 5 (250 points max) |
  | Thaum-Yolka | 40 + 55 x tree level | 1 tree fixed (480 points at level 8) |

  The potential total is **1822 points** (tree 480 + ornaments 660 + 5 active tables 250 + 54 decorations 270 + 54
  snow 162). Mood levels 1-10 start at 0, 150, 320, 540, 780, 1000, 1200, 1400, 1560 and **1700** points: close to
  the old 1596-point setup, but still requiring active tables, decorations and snow (without tables the ceiling is
  1572, without decorations 1552, without snow 1660). Snow and decoration caps plateau at level 9. Without a tree the
  level-scaled caps leave the region at level 1 (98 points), so the top level always needs a tree.
- **Holiday mood effects.** The square region starts at 15x15 blocks (half-extent 7) and grows by 6 blocks of diameter
  per mood level (half-extent 7 + 3 x (level - 1)): 15x15 at level 1, 39x39 at level 6 and 69x69 at level 10. The same
  half-extent is the buff range from the table. Gift capacity is `3 x mood level` (3 at level 1, 30 at level 10;
  Bountiful Gifts adds 2) and the spawn attempt interval is `max(40, 3600 - 180 x (level - 1))` ticks (180 s at level 1
  down to 99 s at level 10; Bountiful Gifts is 20% faster). Gifts spawn only on the top surface (never underground);
  with a tree they keep at least 15 blocks of horizontal clearance at level 4+ (smaller regions use the largest
  feasible clearance: 7/10/13 blocks at levels 1-3), so they are spread out and must be searched for.
- **Holiday Effects.** The planning-table screen has an Effects tab with a level-gated list of vanilla beneficial potion
  effects. No effects are available at mood levels 0-2. Unlocks: level 3 - Speed, Haste, Night Vision; level 4 -
  Regeneration, Fire Resistance; level 5 - Resistance, Jump Boost, Water Breathing (8 effects total); level 6 -
  Absorption, Health Boost; level 7 - Strength; level 8 - Invisibility. Effect points available are `max(0, level - 2)`
  (1 at level 3, 3 at level 5, 8 at level 10). The active effect limit is 1 at levels 3-4, 3 at levels 5-6, 4 at levels
  7-8 and 5 at levels 9-10 (Festive Focus adds 1). Click a row to toggle an effect; use the `<` and `>` buttons to spend
  or refund one point per effect level (display levels 1-4). Locked effects are grey, show their unlock level and have
  tooltips; available points and selected/max slots are shown above the list.
- **Passive upgrades.** Unlocked by mood level and toggled in the Passive tab of the planning-table screen:
  - Bountiful Gifts (level 3): +2 gift capacity and 20% faster gift spawns.
  - Quick Mail (level 4): mailbox delivers gifts 15% faster.
  - Yule Fortune (level 5): +3 rarity score for gifts spawned in the region.
  - Treat Basket (level 6): opening any gift gives +1 extra treat.
  - Star Luck (level 7): +10% chance for the rare Winter Star treat from gifts.
  - Festive Focus (level 9): +1 active holiday effect slot.
- **Gifts and treats.** Opening a gift under the tree or claiming a mailbox gift gives the usual reward, 1-2 Frozen
  Stars and festive treats. Rarity controls the number of treats and the chance of higher tiers; rarer gifts can also
  include the rare Winter Star treat that fills every tree treat bar. Treat drops: Baking (Sugar Cookie, Pumpkin Pie,
  Festive Cake), Sweets (Sweet Berry, Glow Berry, Honey Drop), Toys (Snow Charm, Firework Star, Golden Bell).
- **3D region display.** The planning-table screen has a "Show region in 3D" button that toggles a translucent gold
  box around the current region bounds in the world; open the table again to show or hide it.
- **Models and lighting.** All decoration, ornament, table and tree models convert Blockbench UVs in the standard
  0..16 space (fixing non-16px texture sheets), remove duplicate faces from zero-thickness planes to prevent Z-fighting,
  and bake a per-face directional shade with a soft bottom-to-top gradient. Non-uniform scale options fill blocks with
  small source models such as the sled, kettle, baubles and nutcracker; the music box uses its wooden mechanism
  without the source model's full-block glass case. The Thaum-Yolka uses a calmer, low-contrast 4x4 alpha-cutout
  Mojang spruce-leaves and paint sheet with larger leaf clusters and non-shearing UVs (constant U along vertical
  generator edges, whole-number texture repeats per shell) on five widely spaced, twelve-sided overlapping branch
  tiers with three offset leafy shells and small sawtooth fringe teeth per tier; its slim trunk runs all the way
  through the canopy to support the raised glowing cube topper, the solid baked stand grows from a simple wooden
  four-leg piece to a rich layered skirt roughly half a block high, and the canopy collision starts high enough to walk
  underneath. Inventory icons are
  generated as crisp, hard-edged 16x16 pixel art (with hand-scripted tree and paint-can icons) instead of blurry
  soft-filtered renders. Every decoration records
  its mount face (floor, ceiling or wall) and rotation, so stockings and wreaths sit flush against the clicked wall,
  bells can hang from ceilings, and floor items face the placer. Fireplaces draw animated vanilla fire frames additively,
  candles and candle ornaments draw an animated 8-frame flame strip, and lit decorations emit embers, smoke and light.
  The whole multi-block tree is solid and selectable along its full current height through World mixins, clicks work
  anywhere on the tree, and decorated trees cast a radius-scaled glow through chunk and entity light hooks.
- **Immersive reactions, sparkles and holiday audio.** Decorations stay static between interactions; they have
  glint sparkles and simple right-click reactions instead of constant motion. Click reactions and sounds: the snowman
  waves its twig arm, the music box cycles three holiday tunes (Jingle Bells, Deck the Halls and Silent Night, arranged
  as an original synthesized music box) while its keys bounce, the nutcracker lifts and waves its arm, jingle bells
  ring and rock, the holiday elf dances, the snow globe shakes up a snowstorm, the tea kettle whistles with steam,
  fireplaces can be stoked, giant baubles spin, presents bounce, and gift wrapping rustles. Glints are drawn additively
  for shiny objects (baubles, bells, lanterns, ribbon gifts, dishes, mailbox, planner, tree ornaments and toppers), with
  extra twinkle particles. The tree is static, twinkles with glints near its ornaments and top, chimes when ornaments
  are hung or removed, and plays a fanfare on stage-ups. The holiday table's candle burns, dishes twinkle and steam
  rises; completing or eating from the table plays the feast fanfare and glint burst. The mailbox rocks open, spins and
  sparkles when a gift arrives or is claimed; the planner glints and celebrates mood level-ups with a fanfare and burst.
  All audio is original synthesized material generated by `tools/audio/generate_audio.mjs` (no third-party recordings;
  traditional public-domain melodies only).
- **Frost's Magic Mailbox.** Once per real-time interval (60 minutes by default, 15% faster with Quick Mail) it rolls
  one gift. The holiday mood level of the planning-table region covering the mailbox decides the rarity: Common, Rare
  (level 3), Epic (5) or Legendary (7). All mailboxes in the same planning-table region share one timer and one pending
  gift (mailboxes outside any region share one global delivery per dimension), so placing many boxes never multiplies
  letters. The gift waits in the mailbox until opened through its GUI; the timer keeps running while you are offline.
- **Magic Holiday Table.** Four `yule_table` blocks placed in a 2x2 square form one merged multiblock table; an
  incomplete block does not respond to right-clicks. The merged table has its own clean 2x2 model (four outer legs,
  full plank top, no overlapping glass/quartz faces or Z-fighting). Right-click the completed structure with each of
  eight dishes to deliver portions (creative delivers one portion per click); the table screen highlights dishes
  brought in full and greys unfinished ones, shows delivered/required counts for every dish and its scripted 3D dish
  models (ceramic plates, goblet/bowl with visible red wine/punch, 3D roast goose and ham, cake, cookies) appear on the
  tabletop. When all requirements are met the table becomes active and every player can eat once per cooldown (30
  minutes by default) to restore hunger and gain a 5-minute Feast of Yule blessing (Regeneration, Resistance and
  Saturation). One activation feeds up to 10 servings total; after that the dishes disappear and the table must be set
  again, and breaking the structure also loses the delivered progress. Only active 2x2 tables give mood points (+50
  each); the table cap grows with mood level (1 at level 1, 4 at level 4, 5 from level 5).
- **World decorations.** 53 placeable decoration variants across four metadata blocks, plus 9 furniture pieces and 3
  crates. `yule_decor` holds 16: holiday wreath, stocking, candle, candy cane, gingerbread house (2x2 footprint, 2 blocks
  tall), fir branch with candle, sled (2 blocks long), snowman (now 1x2), gift box, mistletoe ball, red/green/blue
  gumdrops, spiced tea kettle, holiday lantern and miniature spruce (now 1x2). `yule_decor_festive` holds 16: giant red/gold/blue/green baubles,
  red/gold/silver/green jingle bells, nutcracker, holiday elf, milk and cookies, yule log cake, holiday ham, Christmas
  pudding, gift wrapping station and music box. `yule_decor_cozy` holds 13: brick and stone fireplaces with animated
  fire, rising embers and light, red/green/blue/gold/white gift stockings, red/green/blue gift boxes, a 2x2 firewood
  pile, a snow globe and a lit candle cluster. `yule_decor_extra` holds 8: connectable fir branches, red and gold
  ribbons, a sitting holiday bench, festive table, sitting holiday bed and red/gold floor cushions. `yule_furniture`
  adds oak/spruce/dark-oak chairs and stools (right-click to sit; chairs connect up to four blocks in a 2x2 square)
  and connectable tables (groups up to 3x3 keep their legs at the outer corners and join seamlessly across the top).
  `yule_crate` adds oak/spruce/dark-oak
  storage crates with 27-slot chest screens. Larger decorations occupy their full multi-block space, render one shared
  model and drop a single item when any part is broken. Every variant has its own craft and model-fitted selection and
  collision hitbox; pieces mounted on walls or ceilings sit flush against the supporting surface and rotate with the
  placement side. Jingle bells tied next to miniature spruces, fir branches or other bells render a short matching
  ribbon between them.
- **Frost's Gift Finder.** Right-click to point toward the nearest holiday gift block within 64 blocks by distance and
  direction.
- **Item interactions.** Right-click a Frozen Star to open the shared Holiday Almanac. Right-click a tree with a treat
  to feed it; frozen stars no longer advance the tree. Every dish grants its own potion effect when eaten; Naughty Coal
  crumbles into black smoke. Placeable blocks use their real 3D models in inventory slots, in the hand and as dropped
  items (scaled to fit the slot), while ordinary items stay 2D.
- **In-game screens.** Each object has its own frost-and-gold screen built from the shared `client.ui` components;
  question-mark badges and row tooltips carry longer explanations so the panels stay compact. The Almanac adds tabbed
  pages for stages, effects, mailbox rarity and dishes. All options are also available on the shared Config UI screen.
  `/yuletide` helpers make testing quick and work without enabling cheats.

## Requirements

Thaumic Yule runs on Minecraft 1.7.10 with Forge 10.13.4.1614. Every entry below is mandatory.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |
| Config UI | 1.3.0 | [GitHub releases](https://github.com/MarryBye/ConfigUI-1.7.10-GMRS/releases) |
| Thaumcraft 4 | 4.2.3.5 | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/thaumcraft) |
| Baubles-Expanded | 2.3.2 | [Modrinth](https://modrinth.com/mod/baubles-expanded) |

Thaumcraft 4 is the source of holiday magic: its jars, aspects and crucible are the intended fuel for the tree.
Botania and Tinkers' Construct are not required and are not referenced by the first build. Optional integrations with
them and with Thaumcraft addons are planned in `docs/PLAN.md`.

## Installation

### From a release

1. Download `ThaumicYule-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/ThaumicYule-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not playable.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `ThaumicYule-<version>-1.7.10-GMRS.jar`. Dependencies are resolved
   from `dependencies.gradle`; models and textures are committed, so the build downloads nothing else. Do not place
   dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies already on the classpath.

## Using the mod

### Holiday Planning Table

Craft the wall-mounted Holiday Planning Table and place it on a solid wall. It creates the starting 15x15 region
centred on the table (half-extent 7, +3 half-extent per mood level). Snow, decorations and active 2x2 tables can raise
mood even without a tree, but the level-scaled caps and table limit keep a treeless region at level 1 (98 points), so
the top level needs a tree.
Right-clicking the table opens the region controls. Breaking the table removes the region; breaking the wall it hangs
on drops the table. Multiple planning tables can coexist in the world as independent holiday regions, so every player on
a server can maintain their own region.
Regions are public by default: anyone can open the planner, tree and mailbox, feed or dress the tree and collect gifts,
while the selected holiday buffs always apply to every player standing inside the region. The owner (the player who
placed the table) can switch to private access and choose server players who are allowed to use the region (opening
the planner, tree and mailbox, feeding/evolving/changing ornaments, collecting gifts and receiving mail). Buffs still
affect all players in the region; breaking holiday blocks in a private region is also limited to the owner and allowed
players.

Tree and ornament craft recipes:

- Frozen Solstice Sapling: spruce sapling + 2 snowballs + Frozen Star.
- Holiday Planning Table: 3 paper + book + feather (shaped: `" P "`, `"PBP"`, `" F "`).
- Hanging ornaments: 3 colour variants per tier (15 variants per category); the base tier is crafted from glass/dye
  (bauble), glowstone/string/redstone (garland) or paper/string/dye (tinsel), and every next tier is shapeless
  `4 previous-tier copies of the same colour variant + resource` (tier 2 gold ingot, tier 3 diamond, tier 4 emerald,
  tier 5 diamond block). The three tier-3 candle ornaments are crafted from a candle, the matching dye and a gold nugget.
- Cube toppers: 5 tiers (crimson, gold, azure, emerald, frost); tier 1 is Frozen Star + red dye, then each next tier is
  previous topper + gold ingot / diamond / emerald / diamond block.
- Foliage paints are found in gifts and mailbox letters (simple paints in common/rare pools, rare pattern paints only in
  epic/legendary pools), in the debug kit, and in the creative tab.

#### World decorations

All world decorations, furniture and crates are crafted at a normal crafting table; placement has no GUI. Each placed
decoration, furniture or crate block adds +5 mood points in the region; 6 count per mood level (up to 54 blocks = 270
points at level 9+). Snow + layers also count +3 each up to 6 blocks per mood level (up to 54 blocks = 162 points at
level 9+).

- Mistletoe ball: spruce leaves + string + bone meal. Gumdrops (2 each): sugar + slime ball + red, green or lapis-blue
  dye. Spiced tea kettle: 4 iron ingots + bowl (shaped). Holiday lantern: 4 glass + torch (shaped). Miniature spruce:
  spruce sapling + flower pot + red dye.
- Giant baubles: 4 glass + red, blue or green dye; the gold bauble also needs a gold nugget.
- Jingle bells (2 each): 4 gold nuggets + string + red, green, yellow or light-gray dye.
- Nutcracker: sticks, oak planks and a gold nugget (shaped). Holiday elf: red wool + white wool + green dye + gold
  nugget. Milk and cookies: milk bucket + 2 cookies. Yule log cake: cake + cocoa beans + sugar. Holiday ham: 2 cooked
  porkchops + bowl + sugar. Christmas pudding: sugar + wheat + egg + cocoa beans. Gift wrapping station: 6 oak planks +
  chest + 2 sticks (shaped). Music box: 4 spruce planks + note block (shaped).
- Cozy decorations: brick fireplace: bricks + spruce log (shaped); stone fireplace: stone bricks + spruce log (shaped).
  Gift stockings: matching colored wool + white wool + string. Gift boxes: paper + matching dye + gold nugget. Firewood
  stack (2): 2 spruce logs. Snow globe: 3 glass + snowball + oak planks (shaped). Candle cluster: 2 candles + red dye.
- Connectable cozy decorations: fir branches (2): 4 spruce leaves + stick (shaped). Red/gold ribbons (2 each): matching
  colored wool + string. Holiday bench: 3 planks + 3 red wool (shaped). Festive table: 3 planks + 2 sticks (shaped).
  Holiday bed: 3 red wool + 3 planks (shaped). Red/gold floor cushions (2 each): matching wool + string.
- Wooden furniture in oak, spruce and dark oak: chairs are 4 planks + 2 sticks (shaped), stools 3 planks + 2 sticks,
  tables 3 planks + 4 sticks, and crates 8 planks around a chest. Chairs, stools, benches and the holiday bed are
  sittable (empty-hand right-click, sneak to stand up); chairs of the same wood connect up to 2x2 and tables connect
  up to 3x3 with legs only at the outer corners. Crates open a 27-slot storage screen.

### Thaum-Yolka

Place the Frozen Solstice Sapling and right-click it to open its screen. Each tree level has two requirements:

**1. Treat bars.** Gifts drop three kinds of festive treats: Baking, Sweets and Toys, each in tiers 1-3. Right-click the
tree while holding a treat to fill its matching bar. Higher treat tiers fill more points (1/2/4); the rare Winter Star
treat fills every bar by 2. Required treats per tree level:

| Tree level | Baking | Sweets | Toys |
| --- | --- | --- | --- |
| 0 to 1 | 6 | 4 | 4 |
| 1 to 2 | 10 | 8 | 6 |
| 2 to 3 | 16 | 12 | 10 |
| 3 to 4 | 24 | 18 | 14 |
| 4 to 5 | 32 | 24 | 20 |
| 5 to 6 | 40 | 30 | 26 |
| 6 to 7 | 50 | 38 | 32 |
| 7 to 8 | 64 | 48 | 40 |

**2. Essentia.** Place ordinary Thaumcraft Warded Jars (not Void Jars) with the listed aspects within the configured
radius (6 blocks by default). The tree screen shows how much of each required aspect is available in nearby jars. Once
all treat bars are full and the essentia is available, press Evolve; the jars are drained during the suction animation
and the tree grows with fireworks.

| Tree level | Aspects |
| --- | --- |
| Frozen Sapling to Barren Fir | Gelum 8, Lux 8 |
| Barren Fir to Dressed Fir | Arbor 12, Herba 10 |
| Dressed Fir to Lantern Fir | Ordo 12, Vitreus 10 |
| Lantern Fir to Starlit Fir | Ignis 12, Potentia 10 |
| Starlit Fir to Grand Yule Tree | Praecantatio 16, Auram 12, Lucrum 12 |
| Grand Yule Tree to Radiant Yule Tree | Praecantatio 24, Auram 18, Victus 16 |
| Radiant Yule Tree to Celestial Yule Tree | Praecantatio 32, Auram 24, Spiritus 24 |
| Celestial Yule Tree to Solstice Yule Tree | Praecantatio 48, Auram 36, Volatus 32 |

The screen shows the tree level, height, treat bars, available/required essence, tree and ornament mood points, ten
ornament slots (3 bauble, 3 garland, 3 tinsel, 1 topper), a paint slot and the player inventory. Slot 1 of each hanging
category and the topper slot open at level 1; the second and third slots of each hanging category open at levels 2 and 3.
The paint slot is always available and accepts only paint items. Locked ornament slots show a padlock overlay and a
hover tooltip; the question-mark badges explain treats, essence requirements by
level, mood and ornament tiers. Essence rows display an icon and the discovered aspect attribute name (`Gelum`, `Lux`,
`Mortuus`, `Ordo` and so on, or `???` with a tooltip hint until studied in the Thaumonomicon); the tooltip also lists
the aspect's component attribute names when known. The tree's
selection/collision bounds follow its current level instead of staying at the sapling size.

### Holiday Effects and Passives

The planning table's right column has three tabs:

- **Effects** lists 12 vanilla beneficial effects with level-based unlocks (no effects before mood level 3). Click a row
  to select or deselect it; use `<` and `>` to spend or refund one point per effect level (levels 1-4). The header shows
  available/total points and selected/max slots. Mood level 3 grants 1 point and 1 active effect; level 5 grants 3 points
  and 3 effects (with 8 effects unlocked); level 10 grants 8 points and 5 effects. Locked rows are grey with their
  unlock level and tooltip.
- **Passives** lists six opt-in upgrades: Bountiful Gifts (3), Quick Mail (4), Yule Fortune (5), Treat Basket (6), Star
  Luck (7) and Festive Focus (9). Click an unlocked row to toggle it; tooltips describe each effect.
- **Access** shows the region owner, a public/private toggle and a paginated list of known server players. The owner
  clicks the toggle to enable private access and clicks player rows to grant or revoke access. Allowed players are synced
  to the table and persisted in its NBT.

### Frost's Magic Mailbox

Place the mailbox and open its screen to see the next delivery and the holiday mood level covering it. The mailbox
rarity is rolled when the gift arrives from the current mood level (Common below 3, Rare at 3+, Epic at 5+, Legendary at
7+). Claiming a gift also gives festive treats. Quick Mail shortens the timer by 15%. The gift is stored until you press
"Open gift". Delivery state is shared by all mailboxes in the same planning-table region (and globally for mailboxes
outside regions): the timer, pending letter and claim are common, so 15 boxes still produce one letter per interval.
In a private region only the owner and allowed players can open a mailbox or claim its letter.

### Holiday Table

Place four Holiday Table blocks in a 2x2 square. Right-click the completed structure with each dish to deliver as many
portions as the held stack covers. Cheap dishes need larger quantities and expensive centrepiece dishes only a few:

| Dish | Required portions | Recipe |
| --- | --- | --- |
| Icy Gingerbread | 10 | frost dye + snowball + sugar + wheat |
| Star Cookies | 10 | shaped: gold nugget, sugar/wheat/sugar, egg (makes 2) |
| Nether Mulled Wine | 6 | nether wart + sugar + apple + glass bottle |
| Archmage's Olivier | 4 | bowl + baked potato + carrot + egg |
| Snowberry Punch | 4 | glass bottle + snowball + apple + sugar + glowstone dust |
| Yuletide Cake | 3 | cake + sugar + egg + Magic Mandarin |
| Roast Yule Goose | 2 | cooked chicken + apple + wheat + carrot + bowl |
| Glazed Holiday Ham | 2 | cooked porkchop + sugar + gold nugget + apple + bowl |

The table screen lists delivered/required counts for all eight dishes and shows the unique 3D dish models once any
portion is delivered. When every requirement is met the table becomes active, announcing the feast to nearby players;
the GUI shows the structure state and the Eat button. Active tables remain set for up to 10 total servings and can be
eaten from once per player cooldown (30 minutes by default, configurable), restoring 8 hunger, 1.0 saturation and the
5-minute Feast of Yule blessing (Regeneration, Resistance, Saturation); after the tenth serving the dishes disappear and
the table must be set again, and breaking the structure loses its progress. Only active 2x2 tables count for mood (+50
each); empty or unfinished tables give no points. Eating a dish directly also grants its own effect: Night Vision (Magic Mandarin), Fire Resistance
(Mulled Wine), Saturation (Olivier), Speed (Icy Gingerbread), Regeneration (Yuletide Cake), Resistance (Roast Yule
Goose), Strength (Glazed Holiday Ham), Haste (Star Cookies) or Speed (Snowberry Punch).

### Commands

`/yuletide` is available to every player and acts on the nearest matching object within 64 blocks. Every target
command accepts optional trailing `x y z` coordinates to pick one specific tree, planning table, mailbox or table on a
server with many regions, and private-region access rules are enforced just like normal interaction:

- `/yuletide kit` gives a debug kit with every block, all decoration/furniture/crate variants, 4 table blocks, all 48
  hanging ornament variants, all 5 cube toppers, all 15 foliage paints, all 9 treat variants, 4 Winter Stars, Frost's
  Gift Finder, 16 of each dish and 64 Frozen Stars (overflow stacks drop at the player).
- `/yuletide regions` lists every loaded planning-table region in the current world with its coordinates, mood level,
  owner, public/private state and chosen tree.
- `/yuletide tree <0-8>` sets the tree level; `tree feed` completes the current level (treats and evolution);
  `tree info` prints the level, jars, tree/ornament mood points, treat bars and available/required aspects; `tree gift`
  places one extra random gift via the planning table that owns this tree; `tree reset` returns it to level 0.
- `/yuletide planner info` prints the mood level, points, region size, gifts, breakdown, effect summary and access;
  `planner gift` places one extra random gift; `planner effect <0-11>` toggles an effect;
  `planner level <0-11> <up|down>` changes an effect's level; `planner passive <0-5>` toggles an unlocked passive;
  `planner private <on|off|toggle>` switches the region privacy (owner only); `planner access <list|add <name>|remove
  <name>|clear>` inspects or edits the allowed-player list (owner only for edits).
- `/yuletide mailbox ready` makes the shared mailbox group prepare the next gift immediately; `mailbox info` shows the
  mood level, interval, shared group and pending gift/timer; `mailbox reset` restarts the full shared timer.
- `/yuletide table fill`, `table clear` and `table info` fill, empty or inspect the completed 2x2 table.
- Examples: `/yuletide planner info 120 64 -40`, `/yuletide tree 5 120 64 -35`, `/yuletide mailbox ready 125 64 -38`.

## Development status

Version 1.0.0 is the first complete release. Further planned work is tracked in [`docs/PLAN.md`](docs/PLAN.md), such as
Thaumonomicon research and infusion recipes, Holiday Imp wave events, Botania and Tinkers' integration, additional gift
tables and further model polish.

## Credits and licence

Models were downloaded from BlockModels.com, Noel, MightyMail and Happy Holidays, and the layered Thaum-Yolka model is
generated from Mojang spruce textures; the festive treat item icons are Mojang 26.4 item textures. See
[`ATTRIBUTION.md`](ATTRIBUTION.md) for creators, source links, licences and the generation pipeline. The mod's own code
and documentation are released under the MIT licence; see [`LICENSE`](LICENSE).
