# Third-party models and textures

Thaumic Yule ships no hand-drawn models or textures. The files under `src/main/resources/assets/thaumicyule/models/`
and `.../textures/models/` are converted copies or scripted compositions of the sources listed here. The generation
scripts are `tools/models/convert_models.mjs`, `tools/models/generate_tree.mjs`,
`tools/models/generate_ornament_assets.mjs`, `tools/models/generate_cozy_decor.mjs`,
`tools/models/generate_furniture_assets.mjs`, `tools/models/generate_food_assets.mjs`,
`tools/models/generate_paint_assets.mjs`, `tools/models/generate_fx_assets.mjs`,
`tools/models/generate_tree_stages.mjs`, `tools/models/generate_icons.mjs` and `tools/audio/generate_audio.mjs`; they
are run manually and their outputs are committed. The build itself never downloads anything.

## Sources

### BlockModels.com

These cuboid models were downloaded from BlockModels.com with their creator credits (the download pages state that
the models may be used in maps/projects when the creator and page are credited):

| Source file | Model | Creator | Source | Changes |
| --- | --- | --- | --- | --- |
| `133_candy_cane` | Candy Cane | Jannis | https://blockmodels.com/model/133/ | Converted, translated, recentred and scaled non-uniformly to fill one decoration block. |
| `141_gingerbreadhouse` | Gingerbreadhouse | Jannis | https://blockmodels.com/model/141/ | Converted to baked quads; the single-block variant is scaled to fill one block and the enlarged 2x2-footprint house fits a 2-block-tall box with uniform scaling to keep natural proportions. |
| `134_fir_branch_with_candle` | Fir Branch with Candle | Jannis | https://blockmodels.com/model/134/ | Converted to baked quads, recentred and scaled non-uniformly (0.72x along its length) to fill one block. |
| `150_sled` | Sled | Jannis | https://blockmodels.com/model/150/ | Converted to baked quads; the enlarged sled rotates the source so its long axis runs along X and fits a 2x1 footprint with uniform scaling. |
| `153_snowman` | Snowman | dragonmaster95 | https://blockmodels.com/model/153/ | Converted, recentred and scaled 0.72x to fit one block; vanilla textures resolved from Minecraft 26.4 assets. |

### Noel by YourMediocrePal (CC0 1.0)

Repository: https://github.com/YourMediocrePal/Noel (branch `1.17.1_Fabric`). The repository `LICENSE` is CC0 1.0 and
is kept at `tools/models/source/noel/LICENSE-CC0.txt`.

Used for: the wreath model and ribbon texture, stocking model, present model and textures, candle model and texture,
the hangable bauble models and textures (`ornament_red_floor`, `ornament_gold_floor`, `ornament_blue_floor`,
`ornament_green_floor`, `ornament_diamond_floor`, `ornament_emerald_floor` and their block textures;
`ornament_floor.json` is the shared parent geometry), the world decoration models and textures `mistletoe_floor`,
`red_gumdrop_floor`, `green_gumdrop_floor`, `blue_gumdrop_floor`, `tea_kettle`, `lamp` and `shrub_tree` (`mistletoe`,
`red_gumdrop`, `green_gumdrop`, `blue_gumdrop`, `kettle_side` and `kettle_top` textures), the wall-mounted Holiday
Planning Table model `advent_calendar` and its `advent_calendar`/`advent_calendar_back` textures, and the item icons
for Mulled Wine and Icy Gingerbread, plus the base for Magic Mandarin. Changes: converted Minecraft JSON models to
baked quads with standard 0..16 UV space normalized to texture coordinates (fixing non-16px textures such as the
48x32 bauble sheets and 64x64 festive sheets); wall-mounted stocking, wreath and candle models were recentred or scaled
for free-standing decoration blocks; the mistletoe, tea kettle, mini spruce, candle, stocking and baubles were
recentred or scaled to fill one block; zero-thickness detail planes are reduced to one face to avoid coplanar
Z-fighting; the planning table stays a thin 1px wall-mounted calendar; the Magic Mandarin icon is the Noel sugar-plum
icon with its hue shifted toward orange.

### Happy Holidays by jumpcutfindo (MIT)

Repository: https://github.com/jumpcutfindo/happy-holidays (branch `master`); the repository `LICENSE.txt` (MIT) is
kept at `tools/models/source/happy_holidays/LICENSE.txt`. Used for the hangable garland and tinsel models and textures:
`red_christmas_lights`, `gold_christmas_lights`, `blue_christmas_lights`, `green_christmas_lights`,
`silver_christmas_lights`, `red_tinsel`, `gold_tinsel`, `green_tinsel`, `blue_tinsel` and `silver_tinsel`; and for the
festive world decoration models and textures
`big_red_bauble`, `big_gold_bauble`, `big_blue_bauble`, `big_green_bauble`, `red_christmas_bells`,
`gold_christmas_bells`, `silver_christmas_bells`, `green_christmas_bells`, `nutcracker_ornament`, `santa_elf_ornament`,
`milk_and_cookies`, `log_cake`, `christmas_ham`, `christmas_pudding`, `gift_wrapping_station` and `music_box`. Changes:
converted Minecraft JSON models to baked quads for repeating around the Thaum-Yolka and for free-standing decoration
blocks; textures copied; models were recentred/scaled to fill their blocks; zero-thickness detail planes are reduced to
one face to remove coplanar Z-fighting; the `music_box` full-block glass-case element (`bb_main`) was omitted so the
music box mechanism itself is the decoration; the garland light-string models are rendered unlit/emissive on the tree
and the tree block emits light when one is hung.

### MightyMail by MrCrayfish (MIT)

Repository: https://github.com/MrCrayfish/MightyMail (branch `multiloader/1.21.8`); the repository `LICENSE` (MIT) is
kept at `tools/models/source/mighty_mail/LICENSE`. The mailbox model `mail_box.json` and its spruce texture are used
for Frost's Magic Mailbox. Changes: converted to baked quads, scaled 0.8x to fit one block. The model file's original
header credit is preserved in the source copy.

### Generated Thaum-Yolka model

The downloaded BlockModels Christmas Tree (Jannis, model 175) was a sparse branch sculpture that read as a broken
pole when scaled into a giant tree, so it is no longer used or shipped. The current `yule_tree` model is built by
`tools/models/generate_tree.mjs` as five widely spaced, slightly faceted twelve-sided fir tiers with a rounded-square
superellipse cross-section, three offset leafy shells per tier, small sawtooth fringe teeth on each outer tier,
underside rings, a slim spruce trunk that runs up through the canopy to the raised cube topper. It uses only the Mojang
26.4 `spruce_leaves.png` (its alpha cutout preserved, composed into a 4x4 sheet of flipped copies in the script with a
narrow low-contrast evergreen palette because 1.7.10 has no biome colour pass) and `spruce_log.png` textures. Its baked
per-quad shade adds directional side lighting, brighter upper branches, darker lower/inner shells and undersides for
depth. Leaf UVs use the rounded-square arc fraction with a whole-number repeat count per shell and constant U along
vertical generator edges, so leaves and paint patterns do not shear into diagonal streaks on tapering tiers; the trunk
repeats the log texture at one block per sprite. The cone heights, radii and ornament ring positions are kept in sync
with `RenderYuleTree`.

### Mojang / Minecraft 26.4 assets

Vanilla textures are taken from the workspace copy of the Minecraft 26.4 assets at
`docs/MinecraftReference/_src264/assets/minecraft/textures/`. They include the plank/log/wool/glass/snow/quartz
textures used by the converted table, snowman, Noel and Happy Holidays models (including anvil, red terracotta, brown
wool, glass, torch, oak log/planks, red stained glass and lime terracotta for the tea kettle, lantern and miniature
spruce), the spruce leaves/log textures used by the generated Thaum-Yolka model, plus item icons for Frozen Star
(nether star), Naughty Coal (coal), Archmage's Olivier (rabbit stew), Yuletide Cake (cake), the Frozen Solstice Sapling
item icon (spruce sapling) and Frost's Gift Finder (clock). The festive treat item icons are also Mojang 26.4 item
textures, downloaded from
`https://github.com/InventivetalentDev/minecraft-assets/tree/26.4/assets/minecraft/textures/item`: `cookie.png` as
`treat_cookie.png`, `pumpkin_pie.png` as `treat_pumpkin_pie.png`, `cake.png` as `treat_cake.png`,
`sweet_berries.png` as `treat_sweet_berries.png`, `glow_berries.png` as `treat_glow_berries.png`,
`honey_bottle.png` as `treat_honey.png`, `snowball.png` as `treat_snowball.png`, `firework_star.png` as
`treat_firework_star.png`, `bell.png` as `treat_bell.png` and `nether_star.png` as `treat_star.png`. These textures
remain Mojang assets. The Holiday Planning Table block icon is generated from the Noel advent-calendar model rather
than a Mojang item texture.

### Generated ornament colour variants and cube toppers

`tools/models/generate_ornament_assets.mjs` creates all tree ornament variants and glowing cube toppers. The 15 bauble
colours (`red`, `gold`, `blue`, `green`, `ice`, `emerald`, `purple`, `orange`, `aqua`, `rose`, `amber`, `crimson`,
`jade`, `prismatic`, `midnight`) use a generated glossy cube model with a scripted bevel/glint face texture and the
metal cap/hook texture from the converted Noel ornament set; the shared animated 8-frame candle flame strip
(`yule_candle_flame_strip.png`) is scripted there as well. New garland/tinsel colours (`purple`, `orange`, `aqua`,
`rose`, `amber`, `crimson`, `jade`, `radiant`, `prismatic`, `midnight`) are recoloured copies of the converted Happy
Holidays red base textures and reuse the existing converted geometry. `yule_lights_cycle` reuses the Happy Holidays
lights geometry with a generated neutral white-bulb/dark-wire texture so the in-world renderer can tint the bulbs
through a rainbow colour cycle. The three `yule_candle_ornament_*` variants (tier 3 red/gold/green candles) are
generated blocky candle geometry with scripted wax textures; their flames are drawn in world space from the animated
strip. The five `yule_topper_*` models are generated glowing cubes with small crown sub-cubes and scripted luminous
face textures (the previous Mojang nether-star sphere/star planes are no longer used). All of these are generated
outputs from the scripts.

### Generated foliage paints

`tools/models/generate_paint_assets.mjs` recolours the generated `yule_tree_0.png` leaf sheet into 15
`yule_tree_paint_<id>.png` foliage textures (8 solid evergreen/blue/cyan/gold/silver/crimson/purple/frost paints and 7
rare procedural patterns: aurora, sunset, polka dots, candy stripes, royal stripes, rainbow and midnight stars) and
draws the matching 16x16 paint-can item icons (`yule_paint_<id>.png`) as scripted JAPPA-inspired pixel art. It runs
after `generate_tree.mjs`; no external paint textures are downloaded. `tools/models/generate_tree_stages.mjs` combines
the base foliage/trunk model with a stage-specific stand (wooden four-leg stand at 0-1, layered red/green/gold/snow
skirts at 2+), a small base trinket ring and stage-4+ trunk tinsel to write `yule_tree_stage_0..8.json` (and copies the
richest stage to the inventory/hand `yule_tree.json`), using Mojang red/green wool, gold block, snow and oak planks
textures for the stand and the existing generated present/bauble/gumdrop/candy-cane models around the base only.

### Generated cozy and connectable decoration models

`tools/models/generate_cozy_decor.mjs` creates `yule_decor_cozy` and `yule_decor_extra` models from Mojang 26.4 block
textures and the existing converted models. Brick and stone fireplaces, the firewood stack, snow globe, candle
cluster, connectable fir branch (reusing the generated tree leaf/log textures), ribbon strips, bench, festive table,
holiday bed and floor cushions are scripted cuboid/lathe compositions using copied Mojang 26.4 `bricks`,
`stone_bricks`, `stone`, `dark_oak_planks`, `coal_block`, `spruce_log`, `snow`, `glass`, `gold_block` and colored
`*_wool` textures; the animated fireplace quads use Mojang 26.4 `fire_0.png`/`fire_1.png` strips and the candle
cluster reuses the generated candle wax textures with renderer-drawn flame strips. The five colored stockings reuse
the converted Noel stocking geometry with Mojang 26.4 colored `*_wool` textures, and the red/green/blue gift boxes
reuse the converted Noel present geometry with a recoloured present texture. The `bounds` values in
`BlockYuleDecorCozy` and `BlockYuleDecorExtra` are copied from the generator output.

### Generated furniture, food and enlarged decoration models

`tools/models/generate_furniture_assets.mjs` builds the oak/spruce/dark-oak chairs, stools, connectable tables,
table legs and crates from copied Mojang 26.4 `oak_planks`, `spruce_planks`, `dark_oak_planks`, colored wool, gold and
spruce log textures. It also enlarges existing converted decoration models by rescaling their baked quads to multi-block
spans: sled (2 long x 1 wide, rotated so its long axis runs along X), snowman (1x2), gingerbread house (2x2 footprint,
2 blocks tall), miniature spruce (1x2) and firewood (2x2 footprint of horizontal logs using Mojang spruce log and log-top
textures); the original single-block models remain for the stage base trinkets and recipes. The holiday table models
are generated cleanly in the same script (`yule_table` 1x1 and `yule_table_2x2`) from `yule_furn_oak.png`/`yule_furn_dark_oak.png`,
replacing the old converted glass/quartz table that caused Z-fighting. Snowman/nutcracker
bodies and their waving arms, and the music-box body and bouncing keys, are split from the same source elements so the
arm/keys can animate on right-click. `tools/models/generate_food_assets.mjs` builds
the eight 3D table dishes (octagonal ceramic plates, goblets/bowls with visible liquid, 3D roast goose/ham from
ellipsoid slices, tiered cakes and cookies) with scripted 16x16 ceramic/food textures generated in the script and the
existing generated cozy decor textures; `generate_icons.mjs` renders the unique 16x16
`mulled_wine`, `mage_olivier`, `ice_gingerbread`, `yule_cake`, `yule_goose`, `glazed_ham`, `star_cookies` and
`snowberry_punch` item icons directly from those dish models.

### Generated audio and sparkle texture

`tools/audio/generate_audio.mjs` synthesizes all `.ogg` files under `assets/thaumicyule/sounds/` from scratch with
Node and encodes them with ffmpeg (ffmpeg is only a build-time local tool and is not shipped). No recordings, samples
or third-party audio are used. The three music-box tunes are original synthesized arrangements of traditional
public-domain melodies: Jingle Bells (James Lord Pierpont, 1857), Deck the Halls (traditional Welsh melody, 16th
century) and Silent Night (Franz Xaver Gruber / Joseph Mohr, 1818). The sound effects (jingle bells, sparkle, bell ring,
nutcracker clack, snow globe shake, kettle whistle, music-box click, ornament chime, tree/festival/table fanfares,
mailbox open, gift open, feast blessing, paper rustle, fireplace stoke and planner page turn) are original procedural
synthesis. `tools/models/generate_fx_assets.mjs` generates the additive `textures/models/yule_sparkle.png` glint used
by `YuleGlintRenderer`.

### Generated inventory icons

`tools/models/generate_icons.mjs` renders the block/ornament icons as crisp hard-alpha 16x16 pixel art (a majority
colour/alpha downsample instead of a blurry box filter), overwrites `textures/blocks/yule_tree.png` with a scripted
JAPPA-style pixel-art tree icon, and the paint-can icons are scripted in `generate_paint_assets.mjs`. The block item
icons (including the 53 decoration icons and the Holiday Planning Table icon) under
`assets/thaumicyule/textures/blocks/` and the hangable ornament/garland/tinsel item icons under
`assets/thaumicyule/textures/items/` are 16x16 renders of the models, produced by `tools/models/generate_icons.mjs`.
They are not hand-drawn; each icon is a downsampled software render of the corresponding model. Placeable blocks use
their real 3D models in inventory slots through `YuleBlockItemRenderer`, while ordinary items keep 2D item textures.

## Updating a model

1. Replace the source JSON/texture under `tools/models/source/` and update this file.
2. Run `node tools/models/convert_models.mjs`. It expects the workspace's
   `docs/MinecraftReference/_src264` and `mods/Neorism-1.7.10-GMRS` vanilla texture folders for legacy texture names.
3. Run `node tools/models/generate_tree.mjs` (regenerates the Thaum-Yolka model).
4. Run `node tools/models/generate_ornament_assets.mjs` (cube baubles, colour variants, cycle garland, blocky candle
   ornaments, glowing cube toppers).
5. Run `node tools/models/generate_cozy_decor.mjs` (cozy decor models and textures; it reuses textures from step 4).
6. Run `node tools/models/generate_furniture_assets.mjs` (furniture, crates and enlarged multi-block decor models).
7. Run `node tools/models/generate_food_assets.mjs` (eight 3D table dish models and their textures).
8. Run `node tools/models/generate_paint_assets.mjs` (foliage paint textures and paint-can icons from the tree leaf
   sheet).
9. Run `node tools/models/generate_fx_assets.mjs` (additive sparkle glint texture).
10. Run `node tools/models/generate_tree_stages.mjs` (stage-specific baked stands and base trinkets; also writes the
    `yule_tree.json` item model).
11. Run `node tools/audio/generate_audio.mjs` (original synthesized music-box tunes and sound effects; requires
    `ffmpeg` on PATH or set `FFMPEG`).
12. Run `node tools/models/generate_icons.mjs` (also renders the dish item icons and furniture/enlarged decor icons).
13. Run `./gradlew build` and commit the source, generated JSON, textures, audio and scripts together.

The compact model format is JSON with `bounds` in model pixels and a list of quads. Each quad stores a texture index,
four vertex positions, four normalised UVs and a baked outward-face shade (`s`) so top faces are brighter and
north/west sides and undersides are darker; `YuleModelRenderer` draws these quads directly with alpha blending and a
soft bottom-to-top gradient. For zero-thickness plane elements the converter keeps only one face (rendering is
double-sided with culling disabled), preventing coincident duplicate geometry and Z-fighting. The converter also
supports inserting a `s` shade field on generated models such as the layered tree.
