# Third-party models and textures

Thaumic Yule ships no hand-drawn models or textures. The files under `src/main/resources/assets/thaumicyule/models/`
and `.../textures/models/` are converted copies or scripted compositions of the sources listed here. The generation
scripts are `tools/models/convert_models.mjs`, `tools/models/generate_tree.mjs`,
`tools/models/generate_ornament_assets.mjs`, `tools/models/generate_cozy_decor.mjs`,
`tools/models/generate_music_box_assets.mjs`, `tools/models/generate_furniture_assets.mjs`,
`tools/models/generate_food_assets.mjs`,
`tools/models/generate_paint_assets.mjs`, `tools/models/generate_fx_assets.mjs`,
`tools/models/generate_aura_assets.mjs`, `tools/models/generate_stand_models.mjs`, `tools/models/generate_icons.mjs`,
`tools/models/generate_item_icons.mjs`, `tools/models/generate_planner_assets.mjs`,
`tools/models/icon_style.mjs` (shared 16x16 outline/lighting helper) and `tools/audio/generate_audio.mjs`; they are
run manually and their outputs are committed. The build itself never downloads anything.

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
`red_gumdrop`, `green_gumdrop`, `blue_gumdrop`, `kettle_side` and `kettle_top` textures), and the item icons for
Mulled Wine and Icy Gingerbread, plus the base for Magic Mandarin. Changes: converted Minecraft JSON models to baked
quads with standard 0..16 UV space normalized to texture coordinates (fixing non-16px textures such as the 48x32
bauble sheets and 64x64 festive sheets); wall-mounted stocking, wreath and candle models were recentred or scaled for
free-standing decoration blocks; the mistletoe, tea kettle, mini spruce, candle, stocking and baubles were recentred or
scaled to fill one block; zero-thickness detail planes are reduced to one face to avoid coplanar Z-fighting; the Magic
Mandarin icon is the Noel sugar-plum icon with its hue shifted toward orange. The downloaded `advent_calendar` Noel
model and its textures remain in `tools/models/source/noel/` for reference only and are no longer converted: the
Holiday Planning Table is now the scripted 3x2 board described below.

### Happy Holidays by jumpcutfindo (MIT)

Repository: https://github.com/jumpcutfindo/happy-holidays (branch `master`); the repository `LICENSE.txt` (MIT) is
kept at `tools/models/source/happy_holidays/LICENSE.txt`. Used for the hangable garland and tinsel models and textures:
`red_christmas_lights`, `gold_christmas_lights`, `blue_christmas_lights`, `green_christmas_lights`,
`silver_christmas_lights`, `red_tinsel`, `gold_tinsel`, `green_tinsel`, `blue_tinsel` and `silver_tinsel`; and for the
festive world decoration models and textures
`big_red_bauble`, `big_gold_bauble`, `big_blue_bauble`, `big_green_bauble`, `red_christmas_bells`,
`gold_christmas_bells`, `silver_christmas_bells`, `green_christmas_bells`, `nutcracker_ornament`, `santa_elf_ornament`,
`milk_and_cookies`, `log_cake`, `christmas_ham`, `christmas_pudding` and `gift_wrapping_station`. Changes:
converted Minecraft JSON models to baked quads for repeating around the Thaum-Yolka and for free-standing decoration
blocks; textures copied; models were recentred/scaled to fill their blocks; zero-thickness detail planes are reduced to
one face to remove coplanar Z-fighting; the garland light-string models are rendered unlit/emissive on the tree and the
tree block emits light when one is hung. The Happy Holidays `music_box` source is kept under
`tools/models/source/happy_holidays/` for reference only and is no longer converted: the Holiday Music Box is now a
scripted red open-lid jewellery box generated by `tools/models/generate_music_box_assets.mjs`.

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
is mapped V 0..1 over a tall 16 x 448 strip of 28 tiled `spruce_log.png` copies (alternating flip variants to avoid a
visible grid), preserving one-block bark density while letting trunk paints target only the lower trunk. The base
`yule_tree.json` has no baked stand or trunk decoration. The cone heights, radii and ornament ring positions are kept in
sync with `RenderYuleTree`.

### Mojang / Minecraft 26.4 assets

Vanilla textures are taken from the workspace copy of the Minecraft 26.4 assets at
`docs/MinecraftReference/_src264/assets/minecraft/textures/`. They include the plank/log/wool/glass/snow/quartz
textures used by the converted table, snowman, Noel and Happy Holidays models (including anvil, red terracotta, brown
wool, glass, torch, oak log/planks, red stained glass and lime terracotta for the tea kettle, lantern and miniature
spruce), the spruce leaves/log textures used by the generated Thaum-Yolka model, plus the Frozen Solstice Sapling
item icon (spruce sapling). These textures remain Mojang assets. The Holiday Almanac book, Winter Star treat, nine
festive treat icons, Naughty Coal, all 33 Frost's Gift Finder compass frames, the eight dish icons, twelve stand
icons, fifteen aura icons and the 3x2 Holiday Planning Table board with its textures are original scripted outputs,
not Mojang item textures; see the generated sections below.

### Generated ornament colour variants and cube toppers

`tools/models/generate_ornament_assets.mjs` creates all tree ornament variants and glowing cube toppers. A shared
24-colour palette (`red`, `gold`, `blue`, `green`, `purple`, `orange`, `aqua`, `rose`, `amber`, `silver`, `crimson`,
`jade`, `radiant`, `prismatic`, `midnight`, `emerald`, `ice`, `coral`, `violet`, `lime`, `teal`, `bronze`, `ivory`,
`obsidian`) drives 24 glossy cube bauble models, 24 recoloured garland/tinsel colour variants (recoloured copies of
the converted Happy Holidays red base textures and geometry), 24 topper models and 24 unique animated bauble models
(`yule_bauble_unique_0..23`, patterned cube textures with extra studs/halo/caps for the three unique styles). The
metal cap/hook texture comes from the converted Noel ornament set; the shared animated 8-frame candle flame strip
and the legacy candle ornament models are scripted there as well. `yule_lights_cycle` and `yule_tinsel_cycle` reuse
the converted geometry with generated neutral white textures so the renderer can tint bulbs and animated tinsel per
segment (colour, on/off, chase, twinkle, wave, sparkle, unique Borealis/Heartbeat/Disco shows). The script also
generates 480 catalog item icons (`textures/items/yule_<category>_icon_<meta>.png`, 120 metas for each of the four
categories: 8 native tree levels x 5 rarities x 3 colour/style variants) as scripted JAPPA-inspired pixel art. All of
these are generated outputs from the scripts.

### Generated foliage paints, trunk paints and stands

`tools/models/generate_paint_assets.mjs` recolours the generated `yule_tree_0.png` leaf sheet into 24
`yule_tree_paint_<id>.png` foliage textures (12 simple colours, 5 static patterns and 7 animated paints: aurora,
sunset, rainbow, midnight, starlight, plasma and galaxy, each with 8 generated frames `_1.._7`) and draws the matching
16x16 paint-can item icons (`yule_paint_<id>.png`) as scripted JAPPA-inspired pixel art. It also recolours the tall
generated `yule_tree_1.png` trunk strip into 20 `yule_tree_trunk_paint_<id>.png` bark textures (solid colours,
whitewash, birch/sakura/checker patterns and 5 animated paints: rainbow, midnight, starlight, plasma, nebula;
Soviet Whitewash keeps natural bark above and paints only the lower rows white) and draws the matching scripted 16x16
log-shaped `yule_trunk_paint_<id>.png` item icons. It runs after `generate_tree.mjs`; no external paint textures are
downloaded.

`tools/models/generate_stand_models.mjs` generates 108 standalone stand models (`yule_stand_<variant>_<stage>.json`,
12 variants: wood, cloth, red, green, snow, gold, silver, crimson, emerald, prismatic, starlight, aurora, for all 9
tree stages) plus 15 custom scripted 32x32 seamless stand textures (`yule_stand_tex_<material>.png` with woven fabric,
velvet, metallic filigree, snow, wood grain, starry, prismatic and aurora patterns). Each variant fits the existing low
step-on height and radius of its stage (wooden four-leg stand with top, legs plus white cloth and gold rim, or rich
layered skirts with gold rim, contrasting second skirt, band, accent trim and stage-4+ snow ruffle); nothing is baked
into the tree model, and `RenderYuleTree` draws only the variant chosen in the stand slot (the unique aurora stand has
an animated glow). `generate_icons.mjs` renders the 12 16x16 `yule_stand_<variant>.png` item icons from the stage-0
stand models.

### Generated cozy and connectable decoration models

`tools/models/generate_cozy_decor.mjs` creates `yule_decor_cozy` and `yule_decor_extra` models from Mojang 26.4 block
textures and the existing converted models. Brick and stone fireplaces (single 1x1 plus merged rectangular variants
for 1..3 wide x 1..2 high with proportionally larger openings and more logs), the firewood stack, snow globe, candle
cluster, ribbon strips, bench, festive table, three full-block holiday beds (red, green and blue blankets) and floor
cushions are scripted cuboid/lathe compositions using copied Mojang 26.4 `bricks`, `stone_bricks`, `stone`,
`dark_oak_planks`, `coal_block`, `spruce_log`, `snow`, `glass`, `gold_block` and colored `*_wool` textures; the
animated fireplace quads use Mojang 26.4 `fire_0.png`/`fire_1.png` strips and the candle cluster reuses the generated
candle wax textures with renderer-drawn flame strips. The connectable fir branch uses a spruce-log bark spine with
scripted alpha-cutout 32x32 needle-spray textures (`yule_fir_spray.png`, `yule_fir_spray_b.png`), a scripted holly
sprig with red berries (`yule_fir_holly.png`) and a scripted 16x16 pinecone scale texture
(`yule_fir_pinecone.png`), all drawn procedurally in the generator. The five colored stockings reuse the converted
Noel stocking geometry with Mojang 26.4 colored `*_wool` textures, and the red/green/blue gift boxes reuse the
converted Noel present geometry with a recoloured present texture. The script also builds the scripted
player-wrapped gift models (`yule_wrapped_gift`, `yule_wrapped_gift_body`, `yule_wrapped_gift_lid`) and three 16x16
textures drawn procedurally in the script: blue snowflake wrapping paper with a gold ribbon cross
(`yule_wrapped_gift_wrap.png`), a satin gold ribbon for the 3D bow (`yule_wrapped_gift_ribbon.png`) and a cream gift
tag with red greeting lines (`yule_wrapped_gift_tag.png`). The split body and lid models drive the unwrap animation
and are not derived from any third-party model. The `bounds` values in `BlockYuleDecorCozy` and
`BlockYuleDecorExtra` are copied from the generator output.

### Generated Holiday Music Box

`tools/models/generate_music_box_assets.mjs` procedurally draws the scripted red open-lid Holiday Music Box and its
five 16x16/32x32 pixel-art textures: red ornamented walls (`yule_music_box_red.png`), brown trim
(`yule_music_box_trim.png`), brass gold (`yule_music_box_gold.png`), cream interior lining
(`yule_music_box_interior.png`) and a 32x32 winter-scene lid (`yule_music_box_lid.png`, with a snowman, Christmas tree,
reindeer, snow and stars in a gold frame). It builds `yule_music_box` (inventory/static icon model),
`yule_music_box_body` (open red box with hinged decorated lid, brass clasp, interior lining and wall bearings),
`yule_music_box_drum` (rotating pinned brass pin drum with a visible connecting axle, cog collars and the right-wall
spindle link) and `yule_music_box_crank` (rotating side hand crank). No external textures or source models are used;
the drum and crank are animated only while the selected melody plays.

### Generated furniture, food and enlarged decoration models

`tools/models/generate_furniture_assets.mjs` builds the oak/spruce/dark-oak cushioned chairs and stools, plain wooden
chairs and stools, full-height connectable tables, table legs and commode crates from copied Mojang 26.4
`oak_planks`, `spruce_planks`, `dark_oak_planks`, colored wool, gold, iron block and spruce log textures. Each wood
species also gets a darker matching trim texture (`yule_furn_<wood>_trim.png`, scripted by darkening the copied plank
texture) so oak, spruce and dark-oak furniture never mix another wood's trim. Commode crates are split into
full/body/drawer models for single and double-width variants so drawers slide out while open. The script also creates
the 15 full-block standing kitchen models (3 plain kitchen tables without drawers or storage, drawer cabinets, door
cabinets, hybrids and sinks) and 9 wall-mounted cabinet models (drawers, doors and hybrids), each split into a body
plus separate drawer/door models for opening animation; all use the same-wood trim textures and clean full-width
carcass/door geometry without dark side stiles so modules meet seamlessly in straight or L-shaped runs. Sink basin
water (`yule_kitchen_water.png`) is scripted in the generator and the steel basin/faucet uses Mojang 26.4 iron block
(`yule_kitchen_metal.png`). It also enlarges existing converted
decoration models by rescaling their baked quads to multi-block spans: sled (2 long x 1 wide, rotated so its long axis
runs along X), snowman (1x2), gingerbread house (2x2 footprint, 2 blocks tall), miniature spruce (1x2) and firewood
(2x2 footprint of horizontal logs using Mojang spruce log and log-top textures); the original single-block models
remain for the stage base trinkets and recipes. The holiday table models are generated cleanly in the same script
(`yule_table` 1x1 and `yule_table_2x2`) from `yule_furn_oak.png`/`yule_furn_dark_oak.png`, replacing the old
converted glass/quartz table that caused Z-fighting. Snowman and nutcracker bodies and arms (both nutcracker arms are
split separately) are split from the same source elements so the nutcracker can wave on right-click. Painted chair
connector rails share one geometry model whose texture slot is overridden per chair wood by the renderer.
`tools/models/generate_food_assets.mjs` builds
the eight 3D table dishes (octagonal ceramic plates, goblets/bowls with visible liquid, 3D roast goose/ham from
ellipsoid slices, tiered cakes and cookies) with scripted 16x16 ceramic/food textures generated in the script and the
existing generated cozy decor textures; `generate_icons.mjs` renders the unique 16x16
`mulled_wine`, `mage_olivier`, `ice_gingerbread`, `yule_cake`, `yule_goose`, `glazed_ham`, `star_cookies` and
`snowberry_punch` item icons directly from those dish models.

### Generated audio and sparkle texture

`tools/audio/generate_audio.mjs` synthesizes all `.ogg` files under `assets/thaumicyule/sounds/` from scratch with
Node and encodes them with ffmpeg (ffmpeg is only a build-time local tool and is not shipped). No recordings, samples
or third-party audio are used. The twelve music-box tunes are original synthesized arrangements of traditional
public-domain melodies: Jingle Bells (James Lord Pierpont, 1857), Deck the Halls (traditional Welsh melody, 16th
century), Silent Night (Franz Xaver Gruber / Joseph Mohr, 1818), We Wish You a Merry Christmas (traditional English
carol), O Christmas Tree / O Tannenbaum (traditional German melody, 16th century; words Ernst Anschütz, 1824), Joy to
the World (ANTIOCH, Lowell Mason 1836 after Handel; words Isaac Watts, 1719), Auld Lang Syne (traditional Scottish
melody; words Robert Burns, 1788), В лесу родилась ёлочка / The Little Fir Tree (music Leonid Beckman, 1905; words
Raisa Kudasheva, 1903), Carol of the Bells / Shchedryk (Mykola Leontovych, 1916, from a traditional Ukrainian New
Year song), Jolly Old Saint Nicholas (traditional; first printed in James R. Murray's School Chimes, 1874),
O Come, All Ye Faithful / Adeste Fideles (John Francis Wade, c. 1743) and Hark! The Herald Angels Sing (Felix
Mendelssohn, 1840; words Charles Wesley, 1739).
The sound effects (jingle bells, sparkle, bell ring,
nutcracker clack, snow globe shake, kettle whistle, music-box click, ornament chime, tree/festival/table fanfares,
mailbox open, gift open, feast blessing, paper rustle, fireplace stoke, planner open, leaf/cloth rustles, candy tap,
cookie crunch, sleigh bell, frost puff, glass chime, metal clink, candle whoosh, wood creak, drawer slide, door creak
and water pour) are original procedural synthesis. `tools/models/generate_fx_assets.mjs` generates the additive `textures/models/yule_sparkle.png` glint used
by `YuleGlintRenderer`.

### Generated aura assets

`tools/models/generate_aura_assets.mjs` generates the additive white `textures/models/yule_aura_glow.png` glow sprite
used by `YuleAuraRenderer` and 15 scripted JAPPA-style 16x16 aura item icons (`textures/items/yule_aura_<id>.png`,
3 emblems — star, orb, four-petal flower — for each of the 5 rarities) with coloured dark outlines and upper-left
lighting from `icon_style.mjs`. All aura visuals are runtime additive quads built from that generated glow and the
generated `yule_sparkle.png` texture; no external aura textures are used.

### Generated Holiday Planning Table board

`tools/models/generate_planner_assets.mjs` creates the 3-wide x 2-high wall-mounted `yule_planner` board model
(`yule_planner.json`, 74 baked quads) and all of its scripted textures: light wood frame, speckled cork backing, five
pinned paper note variants (checklist, notes, tree sketch, wish list and timeline), brass pin sprite, braided red
string and the red/gold title ribbon with "HOLIDAY PLANNING TABLE" drawn using a built-in 5x7 pixel font. No external
board textures are used. The master block is the bottom-centre cell; five invisible marker cells complete the 3x2
footprint. `generate_icons.mjs` renders the block icon from this model.

### Generated inventory icons

`tools/models/generate_icons.mjs` renders block and item icons as crisp hard-alpha 16x16 pixel art (a majority
colour/alpha downsample instead of a blurry box filter). Block icons keep the model silhouette; item icons are rendered
slightly inset and passed through `icon_style.mjs` for a JAPPA-style dark coloured silhouette outline, upper-left light
rim and lower-right shade. This applies to the eight dish icons and twelve stand icons rendered from their models, and
`generate_paint_assets.mjs` scripts the foliage/trunk paint icons. The script also overwrites
`textures/blocks/yule_tree.png` with a scripted JAPPA-style pixel-art tree icon. `tools/models/generate_item_icons.mjs`
creates the Holiday Almanac book, the golden Winter Star with icy core, the nine original festive treat icons
(Gingerbread Bell, Snowglazed Star Bun, Yule Log Roll, Peppermint Swirl, Frostberry Truffle, Aurora Caramel, Painted
Spinning Top, Clockwork Snowman, Toy Drum), the ember-crack Naughty Coal chunk, and the 33 Frost's Gift Finder frames
(32 compass needle directions plus the muted no-target frame) as scripted JAPPA-style pixel art. All of these are
generated outputs; placeable blocks use their real 3D models in inventory slots through `YuleBlockItemRenderer`,
while ordinary items keep 2D item textures.

## Updating a model

1. Replace the source JSON/texture under `tools/models/source/` and update this file.
2. Run `node tools/models/convert_models.mjs`. It expects the workspace's
   `docs/MinecraftReference/_src264` and `mods/Neorism-1.7.10-GMRS` vanilla texture folders for legacy texture names.
3. Run `node tools/models/generate_tree.mjs` (regenerates the Thaum-Yolka model).
4. Run `node tools/models/generate_ornament_assets.mjs` (24-colour baubles/garlands/tinsel/toppers, cycle models,
   unique animated baubles and 480 catalog item icons).
5. Run `node tools/models/generate_cozy_decor.mjs` (cozy decor models and textures, scripted fir bough textures,
   fireplace multiblock variants and the scripted player-wrapped gift body/lid models and textures; it reuses textures
   from step 4).
6. Run `node tools/models/generate_music_box_assets.mjs` (scripted red open-lid Holiday Music Box body, drum, crank
   and textures).
7. Run `node tools/models/generate_furniture_assets.mjs` (furniture, per-wood trim textures, commode crates,
   kitchen/wall cabinets, plain kitchen tables, kitchen water/metal textures and enlarged multi-block decor models).
8. Run `node tools/models/generate_food_assets.mjs` (eight 3D table dish models and their textures).
9. Run `node tools/models/generate_paint_assets.mjs` (foliage/trunk paint textures and paint-can/log icons).
10. Run `node tools/models/generate_fx_assets.mjs` (additive sparkle glint texture).
11. Run `node tools/models/generate_aura_assets.mjs` (additive aura glow texture and 15 aura item icons).
12. Run `node tools/models/generate_stand_models.mjs` (12 standalone stand variants x 9 stages + custom 32x32 stand
    textures).
13. Run `node tools/audio/generate_audio.mjs` (original synthesized music-box tunes and sound effects; requires
    `ffmpeg` on PATH or set `FFMPEG`).
14. Run `node tools/models/generate_planner_assets.mjs` (generates the 3x2 Holiday Planning Table board model and its
    wood/cork/paper/pin/string/ribbon textures).
15. Run `node tools/models/generate_icons.mjs` (renders dish item icons, furniture/enlarged decor icons, stand item
    icons and the planner block icon with the shared JAPPA outline/lighting pass).
16. Run `node tools/models/generate_item_icons.mjs` (generates the Holiday Almanac book, Winter Star, nine treats,
    Naughty Coal and 33 Gift Finder compass frames).
17. Run `./gradlew build` and commit the source, generated JSON, textures, audio and scripts together.

The compact model format is JSON with `bounds` in model pixels and a list of quads. Each quad stores a texture index,
four vertex positions, four normalised UVs and a baked outward-face shade (`s`) so top faces are brighter and
north/west sides and undersides are darker; `YuleModelRenderer` draws these quads directly with alpha blending and a
soft bottom-to-top gradient. For zero-thickness plane elements the converter keeps only one face (rendering is
double-sided with culling disabled), preventing coincident duplicate geometry and Z-fighting. The converter also
supports inserting a `s` shade field on generated models such as the layered tree.
