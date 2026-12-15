# Third-party models and textures

Thaumic Yule ships no hand-drawn models or textures. The files under `src/main/resources/assets/thaumicyule/models/`
and `.../textures/models/` are converted copies or scripted compositions of the sources listed here. The generation
scripts are `tools/models/convert_models.mjs`, `tools/models/generate_tree.mjs` and `tools/models/generate_icons.mjs`;
they are run manually and their outputs are committed. The build itself never downloads anything.

## Sources

### BlockModels.com

These cuboid models were downloaded from BlockModels.com with their creator credits (the download pages state that
the models may be used in maps/projects when the creator and page are credited):

| Source file | Model | Creator | Source | Changes |
| --- | --- | --- | --- | --- |
| `172_a_modern_wooden_table` | A Modern Wooden Table | Good | https://blockmodels.com/model/172/ | Converted to baked quads; vanilla textures resolved from Minecraft 26.4 assets. |
| `133_candy_cane` | Candy Cane | Jannis | https://blockmodels.com/model/133/ | Converted, translated, recentred and scaled non-uniformly to fill one decoration block. |
| `141_gingerbreadhouse` | Gingerbreadhouse | Jannis | https://blockmodels.com/model/141/ | Converted to baked quads, scaled 1.25x vertically to fill the block. |
| `134_fir_branch_with_candle` | Fir Branch with Candle | Jannis | https://blockmodels.com/model/134/ | Converted to baked quads, recentred and scaled non-uniformly (0.72x along its length) to fill one block. |
| `150_sled` | Sled | Jannis | https://blockmodels.com/model/150/ | Converted to baked quads, recentred and scaled non-uniformly (0.52x along its length) so the sled fills its block without overlapping neighbours. |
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
`tools/models/generate_tree.mjs` as a layered octagonal fir with five overlapping branch tiers and a spruce trunk. It
uses only the Mojang 26.4 `spruce_leaves.png` (tinted evergreen in the script, because 1.7.10 has no biome colour pass)
and `spruce_log.png` textures. The cone heights, radii and ornament ring positions are kept in sync with
`RenderYuleTree`.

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

### Generated ornament colour variants and star toppers

`tools/models/generate_ornament_assets.mjs` creates the extra tree ornament variants and star toppers. New colour
variants (`purple`, `orange`, `aqua`, `rose`, `amber`, `crimson`, `jade`, `prismatic`, `midnight` for baubles plus
`radiant` for garlands/tinsel) are generated as recoloured copies of the converted Noel/Happy Holidays red ornament
base textures and reuse the existing converted model geometry. The five `yule_topper_*` models are simple crossed
planes textured with recoloured copies of the Mojang 26.4 nether-star icon (`textures/items/treat_star.png`). All of
these are generated outputs, not hand-drawn assets. The shared `generate_icons.mjs` script renders their 16x16
inventory icons.

### Generated inventory icons

The block item icons (including the 32 decoration icons and the Holiday Planning Table icon) under
`assets/thaumicyule/textures/blocks/` and the hangable ornament/garland/tinsel item icons under
`assets/thaumicyule/textures/items/` are 16x16 renders of the models, produced by `tools/models/generate_icons.mjs`.
They are not hand-drawn; each icon is a downsampled software render of the corresponding model. Placeable blocks use
their real 3D models in inventory slots through `YuleBlockItemRenderer`, while ordinary items keep 2D item textures.

## Updating a model

1. Replace the source JSON/texture under `tools/models/source/` and update this file.
2. Run `node tools/models/generate_tree.mjs` from the mod repository root (regenerates the Thaum-Yolka model).
3. Run `node tools/models/convert_models.mjs`. It expects the workspace's
   `docs/MinecraftReference/_src264` and `mods/Neorism-1.7.10-GMRS` vanilla texture folders for legacy texture names.
4. Run `node tools/models/generate_icons.mjs`.
5. Run `./gradlew build` and commit the source, generated JSON, textures and scripts together.

The compact model format is JSON with `bounds` in model pixels and a list of quads. Each quad stores a texture index,
four vertex positions, four normalised UVs and a baked outward-face shade (`s`) so top faces are brighter and
north/west sides and undersides are darker; `YuleModelRenderer` draws these quads directly with alpha blending and a
soft bottom-to-top gradient. For zero-thickness plane elements the converter keeps only one face (rendering is
double-sided with culling disabled), preventing coincident duplicate geometry and Z-fighting. The converter also
supports inserting a `s` shade field on generated models such as the layered tree.
