# Thaumic Yule

Holiday magic for Minecraft 1.7.10, powered by Thaumcraft 4. Place a wall-mounted Holiday Planning Table to create a
holiday mood region, feed festive treats dropped by gifts to the Thaum-Yolka, evolve it by draining essentia from nearby
warded jars, hang tiered ornaments, unlock holiday effects and passive upgrades, receive gifts from Frost's magic
mailbox, and set a holiday table with four magical dishes.

## Contents

- **Holiday Planning Table.** A wall-mounted 3D calendar/board crafted from 3 paper, a book and a feather (shaped).
  Placing it creates a starting 15x15 region (half-extent 7) around the table. Mood can be raised even without a tree
  using snow, decorations and tables, but the top level cannot be reached without a tree. Right-click the table to open
  the region screen with the current tree level, holiday mood level, score breakdown, region size, gift count/spawn
  interval, a 3D region toggle, tabbed Holiday Effects, Passive upgrades and question-mark help tooltips.
- **Thaum-Yolka.** The Frozen Solstice Sapling grows through six stages (tree levels 0-5; 2.5, 6, 10.5, 15.5, 21.5 and
  28 blocks). Each level has two steps:
  1. **Treats.** Gifts drop festive treats (three types: Baking, Sweets and Toys; three tiers each). Right-click the
     tree with a treat to fill its matching bar. Treat tiers fill 1/2/4 points; the rare Winter Star treat fills all
     three bars by 2. All three bars must be full before the tree can evolve.
  2. **Essentia evolution.** Place ordinary Thaumcraft Warded Jars (not Void Jars) with the required essentia within
     the configured radius and press Evolve in the tree screen. Evolution drains the jars, plays an essentia suction
     animation and then grows the tree with fireworks, sound and a chat announcement. Only one tree (the strongest one)
     counts for a planning-table region.
- **Tree screen.** A compact near-square container screen (340x320) with the tree level and height, mood points, three
  treat bars, the Evolve button, essence aspect rows showing the aspect icon, name and available/required amounts,
  the ornament mood points and ten hangable slots (3 bauble, 3 garland, 3 tinsel, 1 topper) plus player inventory.
  Aspect names follow Thaumcraft discovery: an unknown aspect shows `???`, and its name appears only after discovery;
  the tooltip explains why `???` is shown and lists the aspect components when known. Long explanations are shown
  through question-mark help badges and hover tooltips. Ornament slots show padlock overlays while locked.
- **Tree ornaments.** Each of the three hanging categories has 3 slots — unlocked at tree levels 1, 2 and 3 — and the
  tree has one topper slot unlocked at level 1. Every hanging category has 15 variants (3 colour variants for each of
  5 tiers); the topper has 5 star tiers. The ornament tier is the minimum tree level required, and a higher-level tree
  can always wear lower-tier ornaments; every next tier is crafted from 4 copies of the same colour variant plus a new
  resource. Mood points per hanging slot are 5/10/15/20/25 by tier; topper points are 10/20/30/40/50. All filled slots
  render their own decoration: variants are interleaved around rings covering the tree from stage 1 upward (two rings
  at stage 1, three at stage 2, four at stage 3, all five at stage 4+), and the topper renders a glowing star at the
  top. Light garlands and glowing toppers make the tree emit light.
- **Holiday mood scoring.**
  | Source | Points | Cap / limit |
  | --- | --- | --- |
  | Snow blocks and snow layers | +1 each | 6 counted per mood level (6..60 points) |
  | Decorations (both decoration blocks) | +2 each | 6 counted per mood level (12..120 points) |
  | Tree ornaments | 5/10/15/20/25 per hanging slot, 10/20/30/40/50 topper | 9 hanging slots + 1 topper (275 points max) |
  | Holiday tables | +20 empty, +50 extra when set (70 set) | 4 tables fixed (280 points max) |
  | Thaum-Yolka | 25 + 55 x tree level | 1 tree fixed (300 points at level 5) |

  The maximum is 1035 points. Mood levels 1-10 start at 0, 100, 210, 330, 460, 590, 710, 810, 890 and 1000 points.
  Snow and decoration caps grow with the current mood level. Without a tree the fixed-point maximum is 352 points
  (level 4: 24 snow + 24 decorations + 4 set tables), so the top level is impossible without a tree; missing any other
  category also keeps the score below 1000. Reaching level 10 needs the tree, high-tier ornaments, set tables,
  decorations and snow together.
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
  without the source model's full-block glass case.
- **Frost's Magic Mailbox.** Once per real-time interval (60 minutes by default, 15% faster with Quick Mail) it rolls
  one gift. The holiday mood level of the planning-table region covering the mailbox decides the rarity: Common, Rare
  (level 3), Epic (5) or Legendary (7). The gift waits in the mailbox until opened through its GUI; the timer keeps
  running while you are offline.
- **Magic Holiday Table.** Put Nether Mulled Wine, Archmage's Olivier, Icy Gingerbread and Yuletide Cake on the
  table. A complete table becomes a buffet with five servings; every serving restores hunger and grants the
  long-lasting Feast of Yule blessing (Regeneration, Resistance and Saturation). Up to four tables count towards the
  region mood; set tables give the full bonus.
- **World decorations.** 32 placeable decoration variants across two metadata blocks. `yule_decor` holds 16: holiday
  wreath, stocking, candle, candy cane, gingerbread house, fir branch with candle, sled, snowman, gift box, mistletoe
  ball, red/green/blue gumdrops, spiced tea kettle, holiday lantern and miniature spruce. `yule_decor_festive` holds
  16: giant red/gold/blue/green baubles, red/gold/silver/green jingle bells, nutcracker, holiday elf, milk and
  cookies, yule log cake, holiday ham, Christmas pudding, gift wrapping station and music box. Every variant is a
  purely decorative block with its own craft and model-fitted selection/collision hitbox.
- **Frost's Gift Finder.** Right-click to point toward the nearest holiday gift block within 64 blocks by distance and
  direction.
- **Item interactions.** Right-click a Frozen Star to open the shared Holiday Almanac. Right-click a tree with a treat
  to feed it; frozen stars no longer advance the tree. Every dish grants its own potion effect when eaten; Naughty Coal
  crumbles into black smoke. Placeable blocks use their real 3D models in inventory slots, while ordinary items stay
  2D.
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
centred on the table (half-extent 7, +3 half-extent per mood level). Snow, decorations and set tables can raise mood
even without a tree, but the fixed-point maximum without a tree is level 4 (352 points), so the top level needs a tree.
Right-clicking the table opens the region controls. Breaking the table removes the region; breaking the wall it hangs
on drops the table.

Tree and ornament craft recipes:

- Frozen Solstice Sapling: spruce sapling + 2 snowballs + Frozen Star.
- Holiday Planning Table: 3 paper + book + feather (shaped: `" P "`, `"PBP"`, `" F "`).
- Hanging ornaments: 3 colour variants per tier (15 variants per category); the base tier is crafted from glass/dye
  (bauble), glowstone/string/redstone (garland) or paper/string/dye (tinsel), and every next tier is shapeless
  `4 previous-tier copies of the same colour variant + resource` (tier 2 gold ingot, tier 3 diamond, tier 4 emerald,
  tier 5 diamond block).
- Star toppers: 5 tiers (crimson, gold, azure, emerald, frost); tier 1 is Frozen Star + red dye, then each next tier is
  previous topper + gold ingot / diamond / emerald / diamond block.

#### World decorations

All 32 world decorations are crafted at a normal crafting table; placement has no GUI. Each placed decoration adds
+2 mood points in the region; 6 decorations count per mood level (up to 60 blocks = 120 points at level 10). Snow
+layers also count +1 each up to 6 blocks per mood level (60 points at level 10).

- Mistletoe ball: spruce leaves + string + bone meal. Gumdrops (2 each): sugar + slime ball + red, green or lapis-blue
  dye. Spiced tea kettle: 4 iron ingots + bowl (shaped). Holiday lantern: 4 glass + torch (shaped). Miniature spruce:
  spruce sapling + flower pot + red dye.
- Giant baubles: 4 glass + red, blue or green dye; the gold bauble also needs a gold nugget.
- Jingle bells (2 each): 4 gold nuggets + string + red, green, yellow or light-gray dye.
- Nutcracker: sticks, oak planks and a gold nugget (shaped). Holiday elf: red wool + white wool + green dye + gold
  nugget. Milk and cookies: milk bucket + 2 cookies. Yule log cake: cake + cocoa beans + sugar. Holiday ham: 2 cooked
  porkchops + bowl + sugar. Christmas pudding: sugar + wheat + egg + cocoa beans. Gift wrapping station: 6 oak planks +
  chest + 2 sticks (shaped). Music box: 4 spruce planks + note block (shaped).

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

**2. Essentia.** Place ordinary Thaumcraft Warded Jars (not Void Jars) with the listed aspects within the configured
radius (6 blocks by default). The tree screen shows how much of each required aspect is available in nearby jars. Once
all treat bars are full and the essentia is available, press Evolve; the jars are drained during the suction animation
and the tree grows with fireworks.

| Tree level | Aspects |
| --- | --- |
| Frozen Sapling to Barren Fir | Cold 8, Light 8 |
| Barren Fir to Dressed Fir | Tree 12, Plant 8 |
| Dressed Fir to Lantern Fir | Order 12, Crystal 8 |
| Lantern Fir to Starlit Fir | Fire 12, Energy 8 |
| Starlit Fir to Grand Yule Tree | Magic 12, Aura 8, Greed 8 |

The screen shows the tree level, height, treat bars, available/required essence, tree and ornament mood points, ten
ornament slots (3 bauble, 3 garland, 3 tinsel, 1 topper) and the player inventory. Slot 1 of each hanging category and
the topper slot open at level 1; the second and third slots of each hanging category open at levels 2 and 3. Locked
slots show a padlock overlay and a hover tooltip; the question-mark badges explain treats, essence requirements by
level, mood and ornament tiers. Essence rows display an icon and the discovered aspect name (or `???` with a tooltip
hint until studied in the Thaumonomicon); the tooltip also lists the aspect's components when known. The tree's
selection/collision bounds follow its current level instead of staying at the sapling size.

### Holiday Effects and Passives

The planning table's right column has two tabs:

- **Effects** lists 12 vanilla beneficial effects with level-based unlocks (no effects before mood level 3). Click a row
  to select or deselect it; use `<` and `>` to spend or refund one point per effect level (levels 1-4). The header shows
  available/total points and selected/max slots. Mood level 3 grants 1 point and 1 active effect; level 5 grants 3 points
  and 3 effects (with 8 effects unlocked); level 10 grants 8 points and 5 effects. Locked rows are grey with their
  unlock level and tooltip.
- **Passives** lists six opt-in upgrades: Bountiful Gifts (3), Quick Mail (4), Yule Fortune (5), Treat Basket (6), Star
  Luck (7) and Festive Focus (9). Click an unlocked row to toggle it; tooltips describe each effect.

### Frost's Magic Mailbox

Place the mailbox and open its screen to see the next delivery and the holiday mood level covering it. The mailbox
rarity is rolled when the gift arrives from the current mood level (Common below 3, Rare at 3+, Epic at 5+, Legendary at
7+). Claiming a gift also gives festive treats. Quick Mail shortens the timer by 15%. The gift is stored until you press
"Open gift".

### Holiday Table

Right-click the table while holding each of the four dishes to place them. When all four are present the table turns
into a buffet. The table screen shows the checklist, remaining servings, the feast tooltip and buttons to eat or remove
uncooked dishes. Eating a dish directly also grants a small effect: Night Vision (Magic Mandarin), Fire Resistance
(Mulled Wine), Saturation (Olivier), Speed (Icy Gingerbread) or Regeneration (Yuletide Cake).

### Commands

`/yuletide` is available to every player and acts on the nearest object within 16 blocks:

- `/yuletide kit` gives a debug kit with every block, all 32 decoration variants, all 45 hanging ornament variants,
  all 5 star toppers, all 9 treat variants, 4 Winter Stars, Frost's Gift Finder, dishes and 64 Frozen Stars (overflow
  stacks drop at the player).
- `/yuletide tree <0-5>` sets the tree level; `tree feed` completes the current level (treats and evolution);
  `tree info` prints the level, jars, tree/ornament mood points, treat bars and available/required aspects; `tree gift`
  places one extra random gift via the nearest planning table; `tree reset` returns it to level 0.
- `/yuletide planner info` prints the mood level, points, region size, gifts, breakdown and effect summary;
  `planner gift` places one extra random gift; `planner effect <0-11>` toggles an effect;
  `planner level <0-11> <up|down>` changes an effect's level; `planner passive <0-5>` toggles an unlocked passive.
- `/yuletide mailbox ready` makes the mailbox prepare the next gift immediately; `mailbox info` shows the mood level,
  interval and pending gift/timer; `mailbox reset` restarts the full timer.
- `/yuletide table fill`, `table clear` and `table info` fill, empty or inspect the table.

## Development status

The first build is a playable vertical slice, not a content-complete release. The planned work is tracked in
[`docs/PLAN.md`](docs/PLAN.md): the Thaumonomicon research and infusion recipes, Holiday Imp wave events, Botania and
Tinkers' integration, additional gift tables, and polish of the model library.

## Credits and licence

Models were downloaded from BlockModels.com, Noel, MightyMail and Happy Holidays, and the layered Thaum-Yolka model is
generated from Mojang spruce textures; the festive treat item icons are Mojang 26.4 item textures. See
[`ATTRIBUTION.md`](ATTRIBUTION.md) for creators, source links, licences and the generation pipeline. The mod's own code
and documentation are released under the MIT licence; see [`LICENSE`](LICENSE).
