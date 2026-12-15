# Thaumic Yule

Holiday magic for Minecraft 1.7.10, powered by Thaumcraft 4. Awaken the Thaum-Yolka with essentia drawn passively from
nearby Thaumcraft jars, choose its beacon-like blessing as it grows from a frozen sapling to a 28-block tree, receive
gifts from Frost's magic mailbox decorated with holiday blocks, and set a holiday table with four magical dishes.

## Contents

- **Thaum-Yolka.** The Frozen Solstice Sapling grows through six stages (2.5, 6, 10.5, 15.5, 21.5 and 28 blocks).
  It scans Thaumcraft jars within the configured radius and drains the aspects listed in its GUI. Stage-ups trigger
  fireworks particles, a sound and a chat announcement. From stage 2 it applies one of three selectable blessings
  (Resistance and Fire Resistance, Speed and Haste, or Regeneration and Saturation) to players within its radius.
  At stage 5 it spawns wrapped gifts around its base.
- **Frost's Magic Mailbox.** Once per real-time interval (60 minutes by default) it rolls one gift. Decorations
  within 15 blocks decide the rarity: Common, Rare, Epic or Legendary. The gift waits in the mailbox until opened
  through its GUI; the timer keeps running while you are offline.
- **Magic Holiday Table.** Put Nether Mulled Wine, Archmage's Olivier, Icy Gingerbread and Yuletide Cake on the
  table. A complete table becomes a buffet with five servings; every serving restores hunger and grants the
  long-lasting Feast of Yule blessing (Regeneration, Resistance and Saturation).
- **Decorations.** Holiday wreath, stocking, candle, candy cane, gingerbread house, fir branch with candle, sled,
  snowman and gift box. All of them count towards the mailbox's gift rarity.
- **Item interactions.** Right-click a Frozen Star to open the shared Holiday Almanac, or right-click a tree with it
  to feed a spark of essence into the current stage. Every dish grants its own potion effect when eaten; Naughty Coal
  crumbles into black smoke. Placeable blocks use their real 3D models in inventory slots, while ordinary items stay
  2D.
- **In-game screens.** Each object has its own frost-and-gold screen built from the shared `client.ui` components,
  and the Almanac adds tabbed pages for stages, blessings, mailbox rarity and dishes. All options are also available
  on the shared Config UI screen. `/yuletide` helpers make testing quick and work without enabling cheats.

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

### Thaum-Yolka

Place the Frozen Solstice Sapling and right-click it to open its screen. Put Thaumcraft essentia jars (not void jars)
around it within the configured radius. Each feeding pass takes one point of every aspect still needed for the current
stage. The stage requirements are:

| Stage | Aspects |
| --- | --- |
| Frozen Sapling to Barren Fir | Cold 8, Light 8 |
| Barren Fir to Dressed Fir | Tree 12, Plant 8 |
| Dressed Fir to Lantern Fir | Order 12, Crystal 8 |
| Lantern Fir to Starlit Fir | Fire 12, Energy 8 |
| Starlit Fir to Grand Yule Tree | Magic 12, Aura 8, Greed 8 |

Select the blessing in the same screen. The blessing radius scales with the stage and reaches 12 blocks by default.

### Frost's Magic Mailbox

Place the mailbox and open its screen to see the next delivery and the decoration score. Each decoration block in
range adds one point; 4, 8 and 12 points unlock Rare, Epic and Legendary gifts. Rarity is rolled when the gift
arrives. The gift is stored until you press "Open gift".

### Holiday Table

Right-click the table while holding each of the four dishes to place them. When all four are present the table turns
into a buffet. The table screen shows the checklist, remaining servings, the blessing description and buttons to eat
or remove uncooked dishes. Eating a dish directly also grants a small effect: Night Vision (Magic Mandarin), Fire
Resistance (Mulled Wine), Saturation (Olivier), Speed (Icy Gingerbread) or Regeneration (Yuletide Cake).

### Commands

`/yuletide` is available to every player and acts on the nearest object within 16 blocks:

- `/yuletide kit` gives a debug kit with every block, decoration variant, dish and 64 Frozen Stars.
- `/yuletide tree <0-5>` sets the tree stage; `tree feed` completes the current stage; `tree info` prints the
  stage, jars, blessing, radius and aspect progress; `tree reset` returns it to stage 0; `tree bless <0-2>` selects
  a blessing for testing.
- `/yuletide mailbox ready` makes the mailbox prepare the next gift immediately; `mailbox info` shows decorations,
  interval and pending gift/timer; `mailbox reset` restarts the full timer.
- `/yuletide table fill`, `table clear` and `table info` fill, empty or inspect the table.

## Development status

The first build is a playable vertical slice, not a content-complete release. The planned work is tracked in
[`docs/PLAN.md`](docs/PLAN.md): the Thaumonomicon research and infusion recipes, Holiday Imp wave events, Botania and
Tinkers' integration, additional gift tables, and polish of the model library.

## Credits and licence

Models were downloaded from BlockModels.com, Noel and MightyMail, and the layered Thaum-Yolka model is generated from
Mojang spruce textures; see [`ATTRIBUTION.md`](ATTRIBUTION.md) for creators, source links, licences and the generation
pipeline. The mod's own code and documentation are released under the MIT licence; see [`LICENSE`](LICENSE).
