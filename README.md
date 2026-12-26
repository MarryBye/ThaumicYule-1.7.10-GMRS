# Thaumic Yule

Holiday magic for Minecraft 1.7.10, powered by Thaumcraft 4. Place a wall-mounted Holiday Planning Table to create a
holiday mood region, feed festive treats dropped by gifts to the Thaum-Yolka, evolve it by draining essentia from nearby
warded jars, hang tiered ornaments, unlock holiday effects and passive upgrades, receive gifts from Frost's magic
mailbox, and build a 2x2 holiday table covered with eight magical dishes.

## Contents

- **Holiday Planning Table.** A wall-mounted 3-wide x 2-high wooden investigation board with cork backing, pinned
  notes, red strings, brass pins and a red title ribbon ("Holiday Planning Table"); crafted from 3 paper, a book and a
  feather (shaped). The board is a proper 3x2 multi-block occupying all six cells, with the bottom-centre cell as the
  master and the other five cells hidden markers linked to it.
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
  the ornament mood points, ten hangable slots (3 bauble, 3 garland, 3 tinsel, 1 topper), five cosmetic slots in one
  compact row under the left column (foliage paint, stand, trunk paint, trunk garland and aura) and the player inventory.
  Aspect names follow Thaumcraft discovery: an unknown aspect shows `???`, and its name appears only after discovery;
  the tooltip explains why `???` is shown and lists the aspect components when known. Long explanations are wrapped
  and shown through question-mark help badges and hover tooltips. Ornament slots show padlock overlays while locked.
- **Tree ornaments.** Each of the three hanging categories has 3 slots — unlocked at tree levels 1, 2 and 3 — and the
  tree has one topper slot unlocked at level 1. Every hanging category has **120 variants**: for each tree level 1-8
  there are 3 colour/style variants for each of the five rarities (Common, Uncommon, Rare, Super Rare, Unique), using
  a shared 24-colour palette. An ornament's native level is the minimum tree level required; a higher-level tree can
  wear lower-level ornaments. Points depend on rarity rather than level: Common 10, Uncommon 15, Rare 25, Super Rare
  40, Unique 50, plus +10 when hung on a tree of the ornament's native level; the topper doubles the points (maximum
  9 x 60 + 120 = 660). Each item tooltip shows rarity, required level, base and native-level points, properties and
  animation; paints and stands also show rarity and properties. Unique ornaments are animated: unique baubles spin,
  pulse or bob and use patterned glowing textures; unique garlands have special light shows; unique tinsel and toppers
  shimmer, cycle colours or spin. Player-hung ornaments render on seven rings covering the expanded lower tiers up to
  the top (two rings at level 1, three at level 2, four at level 3 and all seven from level 4+): glossy cube baubles
  scale with tree level (`0.17 + stage*0.012`) and are distributed evenly by arc length around the rounded-square
  canopy. Each filled garland or tinsel slot wraps one continuous wavy helical strand from top to bottom with its own
  animation type; all garlands use neutral bulbs tinted per segment so each of up to three equipped garlands can run
  a different animation independently (Steady, Blink, Chase, Twinkle, Wave, Rainbow, Sparkles, plus unique Borealis,
  Heartbeat and Disco), turning bulbs on/off and changing colour over time. The trunk garland slot uses the same
  per-variant animation. The tree itself is static and its model is only foliage and trunk: stands and trunk garlands
  are never baked into it. The stand slot accepts 12 standalone stand models (wooden, white cloth, red/green velvet,
  snowdrift, royal gold, silver frost, crimson court, emerald court, prismatic, starlight and aurora) with custom
  scripted 32x32 textures; they fit the current tree stage, render as low step-on platforms and become solid collision
  only while placed; without a stand the tree stands directly on its trunk. Trunk paints recolour the bark while the
  separate foliage paint recolours the needles. Breaking and replacing a tree keeps its level and treat progress.
- **Tree paints and customization.** The tree screen has five cosmetic slots that never add or remove mood points and
  can be swapped or removed at any time:
  - **Foliage paint (24):** simple evergreen, blue, cyan, gold, silver, crimson, purple, frost, emerald, coral, amber
    and violet colours, static patterns (polka dots, candy stripes, royal stripes, sakura, snowflakes) and animated
    paints (aurora, sunset, rainbow, midnight, starlight, plasma, galaxy) that cycle generated texture frames.
  - **Trunk paint (20):** simple whitewash, gold, silver, crimson, blue, frost, emerald, bronze, ivory and obsidian
    bark paints plus candy, royal, birch, sakura, checker patterns and animated rainbow, midnight, starlight, plasma
    and nebula paints. Soviet Whitewash keeps natural bark above and paints only the lower trunk white.
  - **Stands (12):** wooden, white cloth, red velvet, green velvet, snowdrift, royal gold, silver frost, crimson court,
    emerald court, prismatic, starlight and aurora; stands up to Rare are crafted around the basic wooden stand (`2 sticks over
    3 oak planks`) plus rarity-appropriate materials, while prismatic, starlight and aurora stand variants are
    found only in gifts and mailbox letters. The aurora stand has an animated glow.
  - **Trunk garland:** place a garland or tinsel item here to wrap it around the trunk instead of the branches; its
    native level cannot exceed the tree level and it keeps the item's own light animation and colour.
  - **Aura (15):** three effects for each rarity (Common, Uncommon, Rare, Super Rare, Unique): Warm Embers, Frost
    Kisses, Candle Sparks; Star Drift, Snow Ring, Golden Orbit; Spiral Lights, Winter Roses, Rainbow Ribbon; Aurora
    Veil, Constellation, Meteor Trail; Celestial Halo, Phoenix Flight, Galaxy Dance. Auras are rendered additively
    around the whole tree (drifting motes, rings, spirals, ribbons, constellations, meteors, halos, figure-eight
    phoenix trails and a galaxy swirl); the tree itself emits no ambient sparkles without an aura.
  `/yuletide kit` includes all 24 foliage paints, 20 trunk paints, 12 stands, 15 auras and 480 hanging ornament variants.
  Every rarity tier has a weighted loot pool of ornaments, auras, foliage paints, trunk paints, stands and resources of
  that rarity; gifts and mailbox letters roll an unlocked tier and then a weighted reward from its pool.
- **Holiday mood scoring.**
  | Source | Points | Cap / limit |
  | --- | --- | --- |
  | Snow blocks and snow layers | +3 each | 6 counted per mood level, caps at 54 blocks from level 9 (18..162 points) |
  | Decorations (all decoration, furniture and crate blocks) | +5 each | 6 counted per mood level, caps at 54 blocks from level 9 (30..270 points) |
  | Tree ornaments | 10/15/25/40/50 by rarity (+10 on native level); topper x2 | 9 hanging slots + 1 topper (660 points max) |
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
  Bountiful Gifts adds 2) and the spawn attempt interval is `max(40, 6000 - 300 x (level - 1))` ticks (300 s at level 1
  down to 165 s at level 10; Bountiful Gifts is 20% faster). Gifts always spawn on the top surface within a fixed
  256-block horizontal radius of the planning table (never underground, on bare ground or in a layer of snow), keeping 15 blocks of clearance from the tree
  when they are close enough, so they are spread out and must be searched for.
- **Holiday Effects.** The planning-table screen has an Effects tab with a level-gated list of vanilla beneficial potion
  effects. No effects are available at mood levels 0-2. Unlocks: level 3 - Speed, Haste, Night Vision; level 4 -
  Regeneration, Fire Resistance; level 5 - Resistance, Jump Boost, Water Breathing (8 effects total); level 6 -
  Absorption, Health Boost; level 7 - Strength; level 8 - Invisibility. Effect points available are `max(0, level - 2)`
  (1 at level 3, 3 at level 5, 8 at level 10). The active effect limit is 1 at levels 3-4, 3 at levels 5-6, 4 at levels
  7-8 and 5 at levels 9-10 (Festive Focus adds 1). Click a row to toggle an effect; use the `<` and `>` buttons to spend
  or refund one point per effect level (display levels 1-4). Locked effects are grey, show their unlock level and have
  tooltips; available points and selected/max slots are shown above the list. Absorption hearts come back once a minute.
- **Passive upgrades.** Unlocked by mood level and toggled in the Passive tab of the planning-table screen:
  - Bountiful Gifts (level 3): +2 gift capacity and 20% faster gift spawns.
  - Quick Mail (level 4): mailbox delivers gifts 15% faster.
  - Yule Fortune (level 5): raises the gift reward roll by one effective mood level for unlock tiers and odds.
  - Treat Basket (level 6): opening any gift gives +1 extra treat.
  - Star Luck (level 7): +10% chance for the rare Winter Star treat from gifts.
  - Festive Focus (level 9): +1 active holiday effect slot.
- **Gifts and treats.** Opening a gift around the planning table or claiming a mailbox gift gives the rolled reward
  and festive treats (no Holiday Almanacs or Nether Stars). Rarity controls the number of treats and the chance of higher
  tiers; every rarity also has a small chance (increased by Star Luck) for the rare Winter Star treat that fills every
  tree treat bar. The planner `?` gift help panel shows only the rarity rows and gift chances, and mailbox rarity rows
  show unlock state with mailbox/gift odds; both point to the Holiday Almanac (Mailbox tab) for the full drop lists.
  Treat drops: Baking (Gingerbread Bell, Snowglazed Star Bun, Yule Log Roll), Sweets (Peppermint Swirl, Frostberry
  Truffle, Aurora Caramel), Toys (Painted Spinning Top, Clockwork Snowman, Toy Drum).
- **Player-wrapped gifts.** Right-click the Gift Wrapping Table (`yule_decor_festive` meta 14) to open a dedicated
  wrapping screen: put any item or stack in the left slot, check the materials list on the right (1 paper, 1 string and
  1 gold nugget per wrapped stack; creative players wrap for free) and press Wrap. The slot then contains a Wrapped Gift
  item that stores the original stack and shows its contents in the tooltip; closing the screen returns anything left in
  the slot. Place the Wrapped Gift in the world (it is a dedicated block, distinct from the region-spawned Gift under
  the Tree and the decorative present boxes), then right-click it to unwrap: the box shakes, its lid pops off and spins
  away, and the stored item/stack drops with a gift-open sound and particles. Breaking an unopened placed gift drops
  the Wrapped Gift item with the original stack still inside; wrapped gifts cannot be nested and do not stack.
- **3D region display.** The planning-table screen has a "Show region in 3D" button that toggles a translucent gold
  box around the current region bounds in the world; open the table again to show or hide it.
- **Models and lighting.** All decoration, ornament, table and tree models convert Blockbench UVs in the standard
  0..16 space (fixing non-16px texture sheets), remove duplicate faces from zero-thickness planes to prevent Z-fighting,
  and bake a per-face directional shade with a soft bottom-to-top gradient. Non-uniform scale options fill blocks with
  small source models such as the sled, kettle, baubles and nutcracker. The music box is a scripted red open-lid
  jewellery box with an upright decorated winter-scene lid, brass latch and hinges, soft cream lining, a rotating pinned
  brass drum linked by a visible brass axle and bearing blocks to a hand crank on its right side. The player-wrapped
  gift is a scripted blue snowflake-patterned box with a gold ribbon cross, a 3D satin bow and a cream gift tag, split
  into body and lid models for the unwrap animation. The connectable fir branch is a scripted asymmetric bough with alpha-cutout
  needle sprays, holly sprigs with red berries and hanging pinecones. The Thaum-Yolka uses a calmer, low-contrast 4x4 alpha-cutout
  Mojang spruce-leaves and paint sheet with larger leaf clusters and non-shearing UVs (constant U along vertical
  generator edges, whole-number texture repeats per shell) on five widely spaced, twelve-sided overlapping branch
  tiers with three offset leafy shells and small sawtooth fringe teeth per tier; its slim trunk runs all the way
  through the canopy to support the raised glowing cube topper and uses a tall tiled spruce-log strip mapped once over
  the whole trunk so trunk paints can target only the lower part. Stands are separate models drawn from the stand slot
  (12 variants fitted to all nine stages with custom scripted 32x32 textures, roughly half a block high, solid only
  while placed), and the canopy collision starts high enough to walk underneath. Inventory icons are
  generated as crisp, hard-edged 16x16 pixel art with dark coloured JAPPA-style outlines and upper-left lighting
  (tree, paint-can, aura, treat, Winter Star, Naughty Coal, Gift Finder and Holiday Almanac book icons are scripted;
  dish and stand icons start as model renders) instead of blurry soft-filtered renders. Every decoration records
  its mount face (floor, ceiling or wall) and rotation, so stockings and wreaths sit flush against the clicked wall,
  bells can hang from ceilings, and floor items face the placer. Fireplaces draw animated vanilla fire frames additively,
  candles and candle ornaments draw an animated 8-frame flame strip, and lit decorations emit embers, smoke and light.
  The whole multi-block tree is solid and selectable along its full current height through World mixins, clicks work
  anywhere on the tree, and decorated trees cast a radius-scaled glow through chunk and entity light hooks.
- **Immersive reactions and holiday audio.** Decorations stay static between interactions instead of constant motion or
  exaggerated squash/bounce/spin transforms. Only the previously approved reactions remain: the snow globe swirls
  snowflakes inside its glass without shaking the model; stockings sway gently; jingle bells ring with a slightly
  softer sway; the nutcracker waves both arms and clacks its jaw; the holiday elf bobs and turns. Right-clicking the
  Gift Wrapping Table opens its wrapping screen (item slot, paper/string/gold-nugget materials and Wrap button). Every
  other world decoration is inert on right-click with no custom sound, animation or GUI: wreath, candles, candy cane,
  gingerbread house, sled, snowman, presents, mistletoe, gumdrops, tea kettle, lantern, miniature spruce, giant baubles,
  decorative foods, fireplaces, firewood stack, ribbons, benches, tables, chairs, beds and cushions, mailbox, crates and
  kitchen blocks. Right-clicking the music box opens a compact dedicated screen with twelve public-domain
  holiday and New Year melodies (Jingle Bells, Deck the Halls, Silent Night, We Wish You a Merry Christmas,
  O Christmas Tree, Joy to the World, Auld Lang Syne, The Little Fir Tree / В лесу родилась ёлочка, Carol of the Bells,
  Jolly Old Saint Nicholas, O Come, All Ye Faithful and Hark! The Herald Angels Sing, all original synthesized
  music-box arrangements): pick a melody and press Play, and press Stop before choosing another. Its interior brass drum, connecting axle and side crank rotate only while a tune
  is playing. The tree, mailbox, table, Almanac, gift wrapping table, music box and planning board screens share one
  opening sound; crates,
  kitchen cabinets and wall cabinets do not use that shared sound — they play only the mechanical drawer-slide or
  door-creak sound as they open, while sink water drawing plays the water-pour sound. Ambient sparkle/glint effects were removed from
  decorations, mailbox, planner, crates, dishes/table and the tree itself; only fireplaces and candles keep logical
  fire/smoke effects, and hanging ornaments keep their own mechanical animations/glints. The tree and the 3x2 planning
  board are completely static (the planning board never bounces on click); the tree chimes when ornaments are hung or
  removed, plays a fanfare on stage-ups and only shows sparkles through the selected Aura slot. The holiday table's
  centrepiece candle burns; mailbox/table reactions are short model motion or sound without ambient particles. A
  waiting mailbox gift is a smaller present that slowly turns and gently bobs above the mailbox. All audio is original
  synthesized material generated by `tools/audio/generate_audio.mjs` (no third-party recordings; traditional
  public-domain melodies only).
- **Frost's Magic Mailbox.** Once per real-time interval (10 minutes by default, 15% faster with Quick Mail) it rolls
  one gift using weighted rarity tables. Common is always available; Uncommon, Rare, Super Rare and Unique unlock at
  mood levels 2, 3, 5 and 7 (configurable). Higher mood levels keep all unlocked tiers in the roll and improve the
  chances of rarer tiers, and the mailbox has better rare-tier odds than world gifts. All mailboxes in the same
  planning-table region share one timer and one pending gift (mailboxes outside any region share one global delivery
  per dimension), so placing many boxes never multiplies letters. The gift waits in the mailbox until opened through
  its GUI; the timer keeps running while you are offline. Hovering a rarity row shows its unlock state and mailbox and
  gift chances; the Holiday Almanac Mailbox tab lists the full cosmetic and resource drops for each rarity.
- **Magic Holiday Table.** Four `yule_table` blocks placed in a 2x2 square form one merged multiblock table; an
  incomplete block does not respond to right-clicks. A formed table keeps its four blocks: tables placed side by side
  stay separate and do not affect each other. The merged table has its own clean 2x2 model (four outer legs,
  full plank top, no overlapping glass/quartz faces or Z-fighting). Right-click the completed structure to open the
  table screen: green dish buttons deliver one portion per click from the player's inventory (creative mode needs no
  items), turn red on hover and glow gold once a dish is complete; portions are consumed one at a time. A completed
  table enables the Eat button. The screen shows delivered/required counts for every dish and its scripted 3D dish
  models (ceramic plates, goblet/bowl with visible red wine/punch, 3D roast goose and ham, cake, cookies) appear on the
  tabletop. When all requirements are met the table becomes active and every player can eat once per cooldown (30
  minutes by default) to restore hunger and gain a 5-minute Feast of Yule blessing (Regeneration, Resistance and
  Saturation). One activation feeds up to 10 servings total; after that the dishes disappear and the table must be set
  again, and breaking the structure also loses the delivered progress. Only active 2x2 tables give mood points (+50
  each); the table cap grows with mood level (1 at level 1, 4 at level 4, 5 from level 5).
- **World decorations.** 55 placeable decoration variants across four metadata blocks, plus 15 furniture pieces, 3
  commode crates, 15 kitchen blocks and 9 hanging wall cabinets. `yule_decor` holds 16: holiday wreath, stocking, candle, candy cane, gingerbread house (2x2 footprint, 2 blocks
  tall), fir branch with candle, sled (2 blocks long), snowman (now 1x2), gift box, mistletoe ball, red/green/blue
  gumdrops, spiced tea kettle, holiday lantern and miniature spruce (now 1x2). `yule_decor_festive` holds 16: giant red/gold/blue/green baubles,
  red/gold/silver/green jingle bells, nutcracker, holiday elf, milk and cookies, yule log cake, holiday ham, Christmas
  pudding, gift wrapping table and music box. `yule_decor_cozy` holds 13: brick and stone fireplaces (identical
  adjacent floor fireplaces merge into a rectangular multiblock up to 3 wide x 2 high with a wider/taller firebox,
  more logs and a larger animated fire), red/green/blue/gold/white gift stockings, red/green/blue gift boxes, a 2x2
  firewood pile, a snow globe and a lit candle cluster. Light-emitting decorations (candles, fir branch candle lamps,
  lantern and candle cluster) emit maximum light level 15 like glowstone, matching the already max-light fireplaces. `yule_decor_extra` holds 10: connectable natural fir boughs
  with needle sprays, holly leaves, red berries and pinecones, red and gold ribbons, a sitting holiday bench, festive
  table, red/green/blue sitting holiday beds and red/gold floor cushions. `yule_furniture` adds same-wood oak, spruce
  and dark-oak cushioned chairs and stools, plain wooden chairs and stools and connectable full-height tables
  (right-click to sit even while holding a block; chairs connect up to four blocks in a 2x2 square; tables connect up
  to 3x3, keep their legs at the outer corners and join seamlessly across the top, including L-shaped runs).
  `yule_crate` adds oak/spruce/dark-oak commode crates with 27-slot storage, sliding-drawer opening animation and
  full-block height; two matching crates placed side-by-side merge into one double-width 54-slot crate with a combined
  four-drawer model. `yule_kitchen` adds full-block same-wood oak/spruce/dark-oak kitchen tables (plain storage-free
  blocks), drawer cabinets, door cabinets, drawer+door hybrids and sinks; all use matching per-wood trim textures with
  clean full-width sides so modules join seamlessly in straight or L-shaped runs, and sinks fill empty buckets with
  water and empty glass bottles with water bottles. `yule_wall_cabinet` adds hanging oak/spruce/dark-oak cabinets
  with drawers, doors or a drawer+door hybrid. All kitchen blocks and tables share the same full-block top height so
  tables, crates, cabinets and vanilla furnaces line up. Larger decorations occupy their full multi-block space, render
  one shared model and drop a single item when any part is broken. Every variant has its own craft and model-fitted
  selection and collision hitbox; pieces mounted on walls or ceilings sit flush against the supporting surface and
  rotate with the placement side. Jingle bells tied next to miniature spruces, fir branches or other bells render a
  short matching ribbon between them.
- **Frost's Gift Finder.** A custom brass-and-ice compass whose needle rotates like a vanilla compass to point to the
  nearest holiday gift block within 64 blocks (32 direction frames, plus a muted no-target frame). Right-click reports
  the nearest gift's distance and direction. Crafted from a compass, 2 snowballs, a gold nugget and redstone (not from
  Almanacs).
- **Item interactions.** Right-click the Holiday Almanac to open the shared Holiday Almanac screen; it is a craftable
  non-stacking book (book + snowball; internal registry id remains `frozen_star`). Right-click a tree with a treat to
  feed it; Holiday Almanacs never advance the tree. Every dish grants its own potion effect when eaten; Naughty Coal
  uses its own glowing ember-crack texture and crumbles into black smoke. Magic Mandarin is crafted from an apple,
  orange dye and a gold nugget, and its tooltip shows the recipe. Placeable blocks use their real 3D models in inventory
  slots, in the hand and as dropped items (scaled to fit the slot), while ordinary items stay 2D.
- **In-game screens.** Each object has its own screen built exclusively from RetroMC Renewed components and layouts, including
  the Gift Wrapping Table screen and the compact music box screen listing all twelve melodies with Play/Stop;
  question-mark badges and row tooltips carry short explanations and point to the Almanac where details live. The
  360x304 Almanac has tabbed pages for tree stages/aspects, effects, mailbox rarity loot pools and dishes. All options
  are also available on the shared RetroMC Renewed configuration screen.
  `/yuletide` helpers make testing quick and work in your own singleplayer world without enabling cheats.

## Requirements

Thaumic Yule runs on Minecraft 1.7.10 with Forge 10.13.4.1614. Every entry below is mandatory.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft | 1.7.10 | [Minecraft Wiki](https://minecraft.wiki/w/Java_Edition_1.7.10) |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| RetroMC Renewed | 1.2.0 | [GitHub releases](https://github.com/MarryBye/RetroMCRenewed-1.7.10-GMRS/releases) |
| UniMixins | 0.3.2 | [GitHub releases](https://github.com/LegacyModdingMC/UniMixins/releases) |
| Thaumcraft 4 | 4.2.3.5 | [CurseForge file 2227552](https://www.curseforge.com/minecraft/mc-mods/thaumcraft/files/2227552) |

Thaumcraft 4 is the source of holiday magic: its jars, aspects and crucible are the intended fuel for the tree.
Every in-game screen and the configuration screen are provided by RetroMC Renewed. Optional NotEnoughItems 2.9.29 integration
shows the custom ornament rarity upgrade recipes and their usage; it is a soft dependency and the mod runs without it.

## Compatible mods

Thaumic Yule is tested with NotEnoughItems 2.9.29 for the optional ornament recipe category. Thaumcraft addons and
other holiday mods are not required.

## Installation

### From Releases

1. Download `ThaumicYule-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/ThaumicYule-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not playable.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From Source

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

Craft the wall-mounted Holiday Planning Table and place it on a solid wall. It occupies a complete 3-wide x 2-high
area (all six cells must be free and backed by a solid wall) and creates the starting 15x15 region
centred on its bottom-centre block (half-extent 7, +3 half-extent per mood level). Snow, decorations and active 2x2
tables can raise mood even without a tree, but the level-scaled caps and table limit keep a treeless region at level 1
(98 points), so the top level needs a tree.
Right-clicking any part of the board opens the region controls. Breaking any cell or a wall block behind it removes the
whole board and drops one table. Multiple planning tables can coexist in the world as independent holiday regions, so
every player on a server can maintain their own region.
Regions are public by default: anyone can open the planner, tree and mailbox, feed or dress the tree and collect gifts,
while the selected holiday buffs always apply to every player standing inside the region. The owner (the player who
placed the table) can switch to private access and choose server players who are allowed to use the region (opening
the planner, tree and mailbox, feeding/evolving/changing ornaments, collecting gifts and receiving mail). Buffs still
affect all players in the region; breaking holiday blocks in a private region is also limited to the owner and allowed
players. Private regions also protect the wall behind the planning table, keep holiday blocks safe from explosions, stop
hoppers and pipes from pulling items out of crates, cabinets and the tree, and do not let other players place their own
planning table inside. Where regions overlap, the oldest planning table decides who has access.

Setting `enabled` to `false` in the configuration pauses the mod: regions, gifts, mail, effects, screen actions and
`/yuletide` stop working, while placed blocks and their contents stay in the world.

Tree and ornament craft recipes:

- Holiday Almanac: book + snowball (shapeless, does not stack); right-click opens the Almanac.
- Magic Mandarin: apple + orange dye + gold nugget (shapeless).
- Frost's Gift Finder: compass + 2 snowballs + gold nugget + redstone (shaped: `" N "`, `"SCS"`, `" R "`).
- Frozen Solstice Sapling: spruce sapling + 2 snowballs + Holiday Almanac.
- Holiday Planning Table: 3 paper + book + feather (shaped: `" P "`, `"PBP"`, `" F "`); places a 3x2 wall board.
- Hanging ornaments: level 1 Common variants (metas 0-2 red/gold/blue) keep the base shapeless recipes from glass/dye
  (bauble), glowstone/string/redstone (garland), paper/string/dye (tinsel) or Holiday Almanac with red dye, gold
  nugget or blue dye (topper). Uncommon and Rare ornaments are crafted from any 4 ornaments of the previous rarity plus
  the target category/style resource: red dye, gold ingot or lapis dye for baubles; glowstone dust, blaze powder or
  redstone for garlands; string, feather or quartz for tinsel; Holiday Almanac, emerald or diamond for toppers. The result
  keeps the highest native level among the 4 inputs. Higher-level Common, Super Rare and Unique ornaments drop from
  gifts, mailbox loot, the debug kit and the creative tab; each category has 120 variants.
- Foliage and trunk paints up to Rare are crafted from a glass bottle, a bowl, a dye and two ingredients; Super Rare
  and Unique paints and every aura drop only from gifts and mailbox letters, the debug kit and the creative tab.
- Stand recipes start from the shaped `"S S"` / `"PPP"` wooden stand (oak planks + sticks) and combine it with cloth,
  wool, gold, iron, snow, dye and emerald materials up to Rare; prismatic, starlight and aurora stands are found in
  gifts and mailbox letters, the debug kit and the creative tab.
- When NotEnoughItems is installed, the custom ornament rarity upgrade recipes are browsable there with their usage and
  results.

#### World decorations

All world decorations, furniture, crates and kitchen blocks are crafted at a normal crafting table; placement has no
GUI. Each placed decoration, furniture, crate or kitchen block adds +5 mood points in the region; 6 count per mood level
(up to 54 blocks = 270
points at level 9+). Snow + layers also count +3 each up to 6 blocks per mood level (up to 54 blocks = 162 points at
level 9+).

- Mistletoe ball: spruce leaves + string + bone meal. Gumdrops (2 each): sugar + slime ball + red, green or lapis-blue
  dye. Spiced tea kettle: 4 iron ingots + bowl (shaped). Holiday lantern: 4 glass + torch (shaped). Miniature spruce:
  spruce sapling + flower pot + red dye.
- Giant baubles: 4 glass + red, blue or green dye; the gold bauble also needs a gold nugget.
- Jingle bells (2 each): 4 gold nuggets + string + red, green, yellow or light-gray dye.
- Nutcracker: sticks, oak planks and a gold nugget (shaped). Holiday elf: red wool + white wool + green dye + gold
  nugget. Milk and cookies: milk bucket + 2 cookies. Yule log cake: cake + cocoa beans + sugar. Holiday ham: 2 cooked
  porkchops + bowl + sugar. Christmas pudding: sugar + wheat + egg + cocoa beans. Gift wrapping table: 6 oak planks +
  chest + 2 sticks (shaped). Music box: 4 spruce planks + note block (shaped). Wrapping any item or stack at the table
  costs 1 paper, 1 string and 1 gold nugget (creative players wrap for free) and produces a placeable Wrapped Gift.
- Cozy decorations: brick fireplace: bricks + spruce log (shaped); stone fireplace: stone bricks + spruce log (shaped).
  Gift stockings: matching colored wool + white wool + string. Gift boxes: paper + matching dye + gold nugget
  (the plain gift box from `yule_decor` also needs a string; the plain stocking is white wool + red dye + string). Firewood
  stack (2): 2 spruce logs. Snow globe: 3 glass + snowball + oak planks (shaped). Candle cluster: 2 candles + red dye.
- Connectable cozy decorations: fir branches (2): 4 spruce leaves + stick (shaped). Red/gold ribbons (2 each): matching
  colored wool + string. Holiday bench: 3 planks + 3 red wool (shaped). Festive table: red wool + 3 planks + 2 sticks
  (shaped). Holiday beds: 3 wool + 3 planks + 2 sticks (red, green or blue wool; shaped). Red/gold floor cushions (2
  each): 2 matching wool + string.
- Wooden furniture in oak, spruce and dark oak: cushioned chairs are 4 planks + 2 sticks (shaped), cushioned stools 3
  planks + 2 sticks, plain wooden chairs 4 planks + 1 stick, plain wooden stools 3 planks + 1 stick, tables 3 planks
  + 4 sticks, and crates 8 planks around a chest. Chairs, stools, benches, all three beds and floor cushions are
  sittable with a normal right-click even while holding a block (sneak to stand up); Shift+right-click places the held
  block against them as in vanilla. Seated players rest directly on the cushion/mattress surface and sitting is silent.
  Chairs of the same wood connect up to 2x2 and tables connect up to 3x3 with legs only at the outer corners. Crates
  open 27-slot storage (two matching side-by-side crates form a 54-slot double crate).
- Kitchen blocks in oak, spruce and dark oak: plain kitchen tables use 7 planks around a chest (shaped) and have no
  drawers, doors, storage screen or right-click reaction, drawer cabinets 5 planks + chest + stick, door cabinets 5 planks + chest, hybrid
  drawer+door cabinets 7 planks + chest + stick, sinks 5 planks + chest + 2 iron ingots. Hanging wall cabinets use 5
  planks + chest (drawers), 4 planks + chest (doors) or 4 planks + chest + stick (hybrid). Kitchen cabinets and wall
  cabinets open storage screens; right-clicking a sink with an empty bucket or empty glass bottle fills it with
  water.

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
ornament slots (3 bauble, 3 garland, 3 tinsel, 1 topper), five cosmetic slots (foliage paint, stand, trunk paint,
trunk garland and aura) and the player inventory. Slot 1 of each hanging category and the topper slot open at level 1; the
second and third slots of each hanging category open at levels 2 and 3. The cosmetic slots are always available and accept
only their matching items (paints, stands, garland/tinsel up to the tree level, or an aura). Locked ornament slots show a padlock
overlay and a hover tooltip; the question-mark badges explain treats, mood and ornament scoring, while the essence
help points to the Almanac Tree tab for per-level aspect costs. Essence rows display an icon and the discovered aspect attribute name (`Gelum`, `Lux`,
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
rolls one gift when it arrives from weighted rarity tables: Common is always unlocked, Uncommon/Rare/Super Rare/Unique
unlock at mood levels 2/3/5/7 by default, higher mood keeps all unlocked tiers in the roll and raises rarer odds, and
the mailbox has better rare-tier odds than world gifts. The screen lists all five tiers with their current chance and
hover tooltips showing unlock state plus mailbox and gift chances; the Almanac Mailbox tab lists all cosmetic and
resource drops, and the claim chat names the reward with its stack count. Claiming a gift also gives festive treats.
Quick Mail shortens the timer by 15%. The gift is stored until you press "Open gift".
Delivery state is shared by all mailboxes in the same planning-table region (and globally for mailboxes outside
regions): the timer, pending letter and claim are common, so 15 boxes still produce one letter per interval. In a
private region only the owner and allowed players can open a mailbox or claim its letter.

### Holiday Table

Each Holiday Table block is crafted from 3 dark oak planks, red wool and 4 sticks (shaped: `"PPP"`, `"SWS"`, `"S S"`).
Place four Holiday Table blocks in a 2x2 square. Right-click the completed structure to open its screen, then click
the green dish buttons to bring one portion of that dish from your inventory per click (creative mode consumes
nothing). Full dishes turn gold and the Eat button unlocks once all eight are complete. Cheap dishes need larger
quantities and expensive centrepiece dishes only a few:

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

The table screen lists delivered/required counts for all eight dishes as green clickable buttons (red on hover, gold
when complete) and shows the unique 3D dish models once any portion is delivered. When every requirement is met the
table becomes active, announcing the feast to nearby players; the GUI enables the Eat button. Active tables remain set
for up to 10 total servings and can be eaten from once per player cooldown (30 minutes by default, configurable),
restoring 8 hunger, 1.0 saturation and the
5-minute Feast of Yule blessing (Regeneration, Resistance, Saturation); after the tenth serving the dishes disappear and
the table must be set again, and breaking the structure loses its progress. Only active 2x2 tables count for mood (+50
each); empty or unfinished tables give no points. Eating a dish directly also grants its own effect: Night Vision (Magic Mandarin), Fire Resistance
(Mulled Wine), Saturation (Olivier), Speed (Icy Gingerbread), Regeneration (Yuletide Cake), Resistance (Roast Yule
Goose), Strength (Glazed Holiday Ham), Haste (Star Cookies) or Speed (Snowberry Punch).

### Commands

`/yuletide` requires operator permission level 2 on a server; the owner of a singleplayer world can use it without
cheats. It acts on the nearest matching object within 64 blocks. Every target
command accepts optional trailing `x y z` coordinates to pick one specific tree, planning table, mailbox or table on a
server with many regions, and private-region access rules are enforced just like normal interaction:

- `/yuletide kit` gives a debug kit with every block, all decoration/furniture/crate/kitchen/wall-cabinet variants, 4
  table blocks, all 480 hanging ornament variants, all 24 foliage paints, all 20 trunk paints, all 12 tree stands, all
  9 treat variants, 4 Winter Stars, Frost's Gift Finder, 16 of each dish and 64 Holiday Almanacs (overflow stacks drop
  at the player).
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

Version 1.2.5 is the current patch release. All in-game screens and the configuration screen use RetroMC Renewed components,
required dependencies are RetroMC Renewed, UniMixins 0.3.2 and Thaumcraft 4.2.3.5 on Minecraft 1.7.10 with Forge
10.13.4.1614, and diagnostic logging is controlled by the `enableDebugLogging` config option. Further planned work is tracked in
[`docs/PLAN.md`](docs/PLAN.md), such as Thaumonomicon research and infusion recipes, Holiday Imp wave events and
further model polish.

## License

The mod's own code and documentation are released under the MIT licence; see [`LICENSE`](LICENSE).

## Credits

Models were downloaded from BlockModels.com, Noel, MightyMail and Happy Holidays, and the layered Thaum-Yolka model is
generated from Mojang spruce textures; the Holiday Almanac book, Winter Star, festive treats, Naughty Coal, 33 Gift
Finder compass frames, the 3x2 Holiday Planning Table board/textures, the scripted red music box, the scripted blue
player-wrapped gift box and the natural fir bough with needle sprays, holly and pinecones are scripted generated assets. See
[`ATTRIBUTION.md`](ATTRIBUTION.md) for creators, source links, licences and the generation pipeline.
