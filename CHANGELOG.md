# Create: Millrace 1.0.0 for 1.21.1 and 1.20.1

First release, for Minecraft 1.21.1 (NeoForge, Create 6.0.10) and 1.20.1 (Forge, Create 6.0.8). Both versions have the same features.

## Big water wheels

- Three wheels: `createmillrace:water_wheel_7x7`, `water_wheel_9x9` and `water_wheel_11x11`. Sizes count the ring of water cells like Create's own wheels: a 7x7 is 5x5 solid blocks with water checked 3 blocks out.
- Defaults (wood): 2.67 RPM and 1,152 SU, 2 RPM and 2,048 SU, 1.6 RPM and 3,200 SU. Speed follows Create's curve (8 RPM divided by the ring distance), stress grows with area.
- The wheel is one block entity at the centre plus invisible structure blocks (`createmillrace:water_wheel_structure`) filling the square. Breaking any part breaks the wheel. A wheel that doesn't fit where it is placed tries one wheel-width further out.
- Spin rule: at least half of the cells along the bottom edge of the ring hold water (source or flowing), and at least half of the cells down one side hold moving water. The side sets the direction (the same maths as Create's wheels: flow direction dotted with the wheel's motion). Moving water down both sides cancels out. Fluids come from the fluid tag `createmillrace:drives_water_wheels`.
- Models are generated OBJ models (`tools/gen_wheel_models.py`) that use Create's large water wheel texture slots. Paddles and rims are cut from the planks texture at 1:1 (9-sliced), so casing textures show as framed boards.

## Water Wheel Bearing

- `createmillrace:water_wheel_bearing` turns any build in front of it as a Create bearing contraption. In the bearing's front layer, touching blocks join without Super Glue (a block movement check that is only active during that assembly); deeper layers need glue or chassis.
- Size is measured as a circle: the farthest block from the axle, rounded. Water is checked in the ring one block outside that, and once the wheel turns also 1 to 3 cells further in (1 + reach / 6, at most 3, never next to the hub), so water can run through the wheel's outer blocks.
- Every layer of depth counts on its own for the water rule.
- Shape rules for wheels that reach 2 or more blocks: at least 70% of the outer edge must reach the full size (rays cast round the axle, averaged over the layers), and the rim needs 3 spokes plus one per 4 blocks of reach (face-connected lines from near the hub to the rim). A wheel that breaks them assembles but doesn't turn.
- Limits: reach 15 (31x31) and 32 layers.
- Output: speed 8 / ring RPM; stress 512 x (ring / 2)^2 x 0.75, plus 50% per extra layer up to 3 layers.
- A small client-only mixin on Create's `ControlledContraptionEntity.applyLocalTransforms` draws bearing wheels 0.02 blocks inside their outer faces, so water beside and through them draws over them instead of flickering. It only affects contraptions on a Water Wheel Bearing.

## Materials

- Data-driven tiers in `data/<namespace>/millrace/wheel_materials/*.json`: wood (any planks, x1), andesite (4 Andesite Alloy, x1.5), copper (4 copper plates, x2), brass (4 brass plates, x3) and industrial iron (1 Block of Industrial Iron, x4). Big wheels cost 2, 3 or 4 times the count.
- Fields: `ingredient`, `count`, `tier`, `stress_multiplier`, `speed_multiplier`, `textures` (`planks`, `log`, `log_top`), `retexture_from_item`, `wheels`, `bearings`, `enabled`. Changes apply on `/reload`, also to wheels already built. Clients receive the materials on join and on reload.
- Big wheels take the material's look; planks retexture the wheel like Create's own wheels.

## Guide book and tutorials

- *The Millwright's Handbook*, a Patchouli book. Patchouli is a required dependency and is not bundled.
- Recipe type `createmillrace:crafting_shapeless_keep_catalyst`: a Book plus any item in `createmillrace:guide_catalysts` gives the book and leaves the catalyst in the grid.
- Four tasks gated by advancements (`createmillrace:tutorials/...`) with reward loot tables (`createmillrace:tutorials/...`).
- Ponder scenes for the big wheels, materials and the bearing, under the Create: Millrace tag and Create's Kinetic Sources.

## Modpack customization

- Server config (`createmillrace-server.toml`): speed, stress and upgrade cost per wheel size; the spin rule (`waterFraction`, `bothSidesCancel`, `sideNeedsMovingWater`); the bearing's efficiency, layer bonus, max layers, max radius, max depth, base stress, speed factor, upgrade cost, glue-free front layer, shape rules (`minRimFill`, `minSpokes`, `spokePerReach`, `shapeRulesFromReach`) and water inset (`waterInsetMax`, `waterInsetPerReach`); global speed and stress multipliers; the water check interval.
- Client config (`createmillrace-client.toml`): `wheelRenderInset`.
- Every server value can also be set from `data/<namespace>/millrace/settings/*.json` (merged in id order, keys override the config file), for example `{"bearing": {"max_radius": 20}, "spin": {"water_fraction": 0.6}}`.
- Tags: fluid `createmillrace:drives_water_wheels` (water, plus TerraFirmaCraft's infinite water when installed), items `createmillrace:guide_catalysts` and `createmillrace:big_water_wheels`.
- All recipes are normal JSON recipes.

## KubeJS (optional)

- Loaded through `kubejs.plugins.txt` only when KubeJS is installed (2101.x on 1.21.1, 2001.x on 1.20.1). The mod runs the same without it.
- Binding `Millrace`: `setting(path, value)`, `getSetting(path, fallback)`, `addMaterial(id, object)`, `getMaterials()`, `wheelSpeed(size)`, `wheelStress(size)`, `bearingSpeed(reach)`, `bearingStress(reach, layers)`, `clearScripts()`. Script settings and materials sit on top of the datapack ones and are cleared when server scripts reload.
- Server events `MillraceEvents.wheelOutput` (read or change a wheel's speed and stress), `materialApplied` (cancellable) and `wheelShape` (`setAllowed` overrides the shape rules).
- Recipe schema `createmillrace:crafting_shapeless_keep_catalyst(book, ingredients, catalyst)`.
- Java mods can use the same hooks through `dev.travelboy.createmillrace.api.MillraceHooks` and `MillraceAPI`.

## Requirements

- 1.21.1: NeoForge 21.1 or newer, Create 6.0.10 or newer, Patchouli 1.21.1-93 or newer.
- 1.20.1: Forge 47.4 or newer, Create 6.0.8 or newer, Patchouli 1.20.1-85 or newer.
- Optional: KubeJS.
