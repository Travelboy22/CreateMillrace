# Create: Millrace (NeoForge 1.21.1)

A [Create](https://github.com/Creators-of-Create/Create) add-on for big water power: three bigger water wheels,
a bearing that turns any wheel you build into a water wheel, and material tiers that make both stronger.

This branch is the **Minecraft 1.21.1 / NeoForge** version, built against **Create 6.0.10**. The Forge
1.20.1 version is on the [`1.20.1` branch](../../tree/1.20.1).

## Features

- **Bigger water wheels:** 7x7, 9x9 and 11x11 wheels, the next steps after Create's water wheel (3x3) and Large
  Water Wheel (5x5). They turn slowly but give a lot of stress capacity.
- **Water Wheel Bearing:** build a water wheel from any blocks and turn it on a bearing. The whole build, centre block
  included, turns as a real Create contraption, the way a windmill bearing turns its sails. Wheels can be up to 31x31
  and 32 layers deep.
- **Materials:** wheels and bearings upgrade through wood, andesite, copper, brass and industrial iron, each stronger
  than the last. Big wheels take on the material's look.
- **The Millwright's Handbook:** a Patchouli guide book with a short course of tasks and rewards.
- **Ponder scenes:** hold W over a wheel or the bearing to watch how it works.
- **Made for modpacks:** every number is in the config and can also be set from a datapack; materials, recipes, tags
  and the fluids that drive wheels are data files; and there is an optional KubeJS integration with a binding, events
  and a recipe schema.

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1 or newer |
| [Create](https://modrinth.com/mod/create) | 6.0.10 to 6.0.x (required) |
| [Patchouli](https://modrinth.com/mod/patchouli) | 1.21.1-93 or newer (required, for the guide book) |
| [KubeJS](https://modrinth.com/mod/kubejs) | 2101.x (optional) |

The mod goes on both the server and the client.

## Blocks and items

### Big water wheels

Sizes are counted like Create's own wheels, including the ring of water cells the wheel checks:

| Wheel | Solid blocks | Water checked | Speed | Stress (wood) |
|---|---|---|---|---|
| Create water wheel | 1x1 | 1 block out (3x3) | 8 RPM | 256 SU |
| Create large water wheel | 3x3 | 2 blocks out (5x5) | 4 RPM | 512 SU |
| **Water Wheel (7x7)** | 5x5 | 3 blocks out | 2.67 RPM | 1,152 SU |
| **Water Wheel (9x9)** | 7x7 | 4 blocks out | 2 RPM | 2,048 SU |
| **Water Wheel (11x11)** | 9x9 | 5 blocks out | 1.6 RPM | 3,200 SU |

Speed falls the way Create's does (8 RPM divided by the ring distance) and stress grows with the wheel's area.

A wheel goes on a sideways axis only. Place it where its whole square is clear (if it doesn't fit where you click, it
tries one wheel-width further out) and connect shafts to the centre on either face. The rest of the square is filled
with invisible structure blocks; breaking any of them breaks the wheel. A broken wheel drops as a plain wheel, as Create's
wheels do: an upgrade material on it is not given back.

**How a big wheel turns.** Water can't flow over the top of a wheel this big. Look at the ring of cells just outside
the wheel:

- **Under the wheel:** at least half of the cells along the bottom edge hold water (source or flowing).
- **Down one side:** at least half of the cells along the left or right edge hold moving water (flowing or falling,
  not source blocks).

The side with the moving water sets the direction, the same way water falling past that side of a Create wheel turns
it. Moving water down both sides cancels out and the wheel stops. The top edge doesn't matter. A typical build is a
channel under the wheel and a waterfall down one side, fed from a source above that side's top corner. All of this is
configurable (see the spin settings below), including an optional river mode in which water moving along the bottom edge turns a wheel by itself.

### Water Wheel Bearing

1. Place the bearing facing where the wheel goes (sideways only).
2. Build the wheel in front of it from any blocks. In the bearing's front layer, blocks that touch each other join the
   wheel without Super Glue. Deeper layers need Super Glue or chassis, so channel walls beside the wheel are never
   picked up.
3. Right-click the bearing with an empty hand to assemble the wheel; right-click again to take it apart.

**Size.** The bearing measures the wheel as a circle: N is its farthest block from the axle in a straight line
(rounded), so a square's corners count and a square wheel measures as the bigger circle around it. A bearing wheel may
reach up to 15 blocks (31x31) and be up to 32 layers deep. The smallest is a single block (water ring 1 block out, like
Create's small wheel).

**Water.** The wheel needs water by the same rule as the big wheels, in the ring N+1 blocks out. Once the wheel turns,
the water may also run into its outer edge, straight through the turning blocks: 1 block in, 2 from a 13x13 wheel, 3
from a 25x25 wheel (never next to the hub). Put such water in after the wheel turns: until it's assembled the wheel is
solid blocks, and a waterfall would land on them and spread. Every layer of a thick wheel counts on its own, so a 5x5
wheel 9 layers deep has 45 cells under it and 45 down each side and needs at least half of each wet. Feed a long drum
from a trough of water along the top of the side.

**Shape rules.** So that a few sticks poking into the water don't count as a wheel, wheels that reach 2 or more blocks
from the axle must pass two checks:

- **Outer edge:** at least 70% of the way round, the wheel reaches out to its full size (within half a block), averaged
  over its layers. A round rim, a ring of paddles or a disc pass. A star of spokes doesn't, nor does a square (only its
  corners reach its measured edge), nor a drum whose middle layers are hollow.
- **Spokes:** the rim is held on by at least 3 spokes, plus one for every 4 blocks of reach. A spoke is a line of
  blocks touching through faces that runs from near the hub out to the rim. A solid disc always passes.

A wheel that breaks a rule, or the size limits, still assembles but doesn't turn.

**Power.** A bearing wheel turns at 8 / (N+1) RPM and gives 75% of a fixed big wheel of the same size, plus 50% for
each extra layer of depth, up to 3 layers.

**Goggles.** Engineer's Goggles on a wheel or bearing show its size, material, how many water cells are wet on each
edge (a turning wheel shows only the side that drives it), and for a bearing the edge fill and spokes and which rule a
wheel breaks.

### Materials

Right-click a wheel (any part of it) or a bearing with a material to upgrade it:

| Material | Item | Big wheels cost | Bearing cost | Stress |
|---|---|---|---|---|
| Wood | any planks (also changes the wood, like Create's wheels) | 2 / 3 / 4 | 1 | x1 |
| Andesite | Andesite Alloy | 8 / 12 / 16 | 4 | x1.5 |
| Copper | Copper Sheets (`#c:plates/copper`) | 8 / 12 / 16 | 4 | x2 |
| Brass | Brass Sheets (`#c:plates/brass`) | 8 / 12 / 16 | 4 | x3 |
| Industrial Iron | Block of Industrial Iron | 2 / 3 / 4 | 1 | x4 |

Big wheels cost the material's count times 2, 3 or 4 (7x7, 9x9, 11x11). A big wheel takes the material's look: the
material goes on the outside (rim and paddles, cut from the texture at 1:1 so a casing reads as a framed board) and the
inside (spokes and hub) is spruce for andesite and brass, industrial iron for copper and weathered iron for industrial
iron. A bearing's material raises its wheel's stress; the blocks you built stay as they are.

### The Millwright's Handbook

A Patchouli guide book with categories for the wheels, the bearing and the materials, recipe pages, and four tasks.
Each task opens once you finish the one before it, and its last goal is an advancement that gives a small reward.
Craft it from a Book and any Millrace water wheel or the bearing (item tag `createmillrace:guide_catalysts`); the wheel
stays in the crafting grid, like the milk buckets in a cake.

### Ponder scenes

Hold **W** over a big wheel or the bearing to watch how it works: the water rule, which side sets the direction,
material upgrades, and building and assembling a bearing wheel. The scenes are under the Create: Millrace tag in the
Ponder index and in Create's Kinetic Sources.

## Recipes

All recipes are normal JSON recipes in `data/createmillrace/recipe/`:

| Recipe id | Result | Ingredients |
|---|---|---|
| `createmillrace:water_wheel_7x7` | Water Wheel (7x7) | 4 Large Water Wheels, 4 planks, Andesite Casing |
| `createmillrace:water_wheel_9x9` | Water Wheel (9x9) | a 7x7 wheel, 4 Large Water Wheels, 4 planks |
| `createmillrace:water_wheel_11x11` | Water Wheel (11x11) | a 9x9 wheel, 4 Large Water Wheels, 4 logs |
| `createmillrace:water_wheel_bearing` | Water Wheel Bearing | a Water Wheel on top of a Windmill Bearing |
| `createmillrace:millwrights_handbook` | The Millwright's Handbook | a Book and a guide catalyst (kept) |

The handbook recipe uses the recipe type `createmillrace:crafting_shapeless_keep_catalyst`: a shapeless recipe whose
`catalyst` ingredient stays in the grid and whose result is the Patchouli book named by `book`.

## For modpack makers

### Config

Server config, `serverconfig/createmillrace-server.toml` (synced to clients). Every value can also be set from data
(see Settings below), and the setting wins over the file.

| Section and key | Default | Range | Setting path | What it does |
|---|---|---|---|---|
| `wheels.<size>.speed` | 2.6667 / 2 / 1.6 | 0.1 to 256 | `wheels.7x7.speed` | Speed in RPM of the 7x7, 9x9 and 11x11 |
| `wheels.<size>.stress` | 1152 / 2048 / 3200 | 0 to 1,000,000 | `wheels.7x7.stress` | Stress capacity in SU at full speed |
| `wheels.<size>.upgradeCost` | 2 / 3 / 4 | 0 to 64 | `wheels.7x7.upgrade_cost` | An upgrade costs this many times the material's count |
| `spin.waterFraction` | 0.5 | 0.01 to 1 | `spin.water_fraction` | Share of an edge's cells that must hold water |
| `spin.bothSidesCancel` | true | | `spin.both_sides_cancel` | Water down both sides stops the wheel (false: the wetter side wins) |
| `spin.sideNeedsMovingWater` | true | | `spin.side_needs_moving_water` | The side water must flow or fall (false: source blocks count) |
| `spin.bottomFlowSpins` | false | | `spin.bottom_flow_spins` | River mode: water moving across the wheel's face under its bottom edge (flowing water, or a river such as TerraFirmaCraft's) turns it at full speed with no waterfall; the flow sets the direction |
| `spin.riverIgnoresWaterfallPush` | false | | `spin.river_ignores_waterfall_push` | River water (tag `createmillrace:river_water`) at the surface counts only its horizontal flow, for Millrace's wheels and Create's own; fixes Create wheels stopping in a TerraFirmaCraft river beside a bank, a block or another wheel |
| `bearing.efficiency` | 0.75 | 0 to 100 | `bearing.efficiency` | Share of a fixed big wheel's stress a bearing wheel gives |
| `bearing.layerBonus` | 0.5 | 0 to 100 | `bearing.layer_bonus` | Extra stress per extra layer of depth |
| `bearing.maxLayers` | 3 | 1 to 32 | `bearing.max_layers` | Most layers that add stress |
| `bearing.maxRadius` | 15 | 1 to 64 | `bearing.max_radius` | Largest reach that still turns |
| `bearing.maxDepth` | 32 | 1 to 256 | `bearing.max_depth` | Deepest wheel that still turns |
| `bearing.baseStress` | 512 | 0 to 1,000,000 | `bearing.base_stress` | SU of a bearing wheel with its water ring 2 blocks out |
| `bearing.speedFactor` | 8 | 0.01 to 1024 | `bearing.speed_factor` | RPM times the ring distance |
| `bearing.upgradeCost` | 1 | 0 to 64 | `bearing.upgrade_cost` | A bearing upgrade costs this many times the material's count |
| `bearing.gluelessFrontLayer` | true | | `bearing.glueless_front_layer` | Touching blocks in the front layer join without glue |
| `bearing.minRimFill` | 0.7 | 0 to 1 | `bearing.min_rim_fill` | Share of the outer edge that must reach the full size (0: off) |
| `bearing.minSpokes` | 3 | 0 to 64 | `bearing.min_spokes` | Fewest spokes |
| `bearing.spokePerReach` | 4 | 0 to 64 | `bearing.spoke_per_reach` | One more spoke per this many blocks of reach (0: never more) |
| `bearing.shapeRulesFromReach` | 2 | 0 to 64 | `bearing.shape_rules_from_reach` | The shape rules apply from this reach |
| `bearing.waterInsetMax` | 3 | 0 to 16 | `bearing.water_inset_max` | Most cells inside the ring the water may run |
| `bearing.waterInsetPerReach` | 6 | 0 to 64 | `bearing.water_inset_per_reach` | One more cell of inset per this many blocks of reach |
| `compat.followPickyWheels` | true | | `compat.follow_picky_wheels` | With Create Picky Wheels installed, Millrace's wheels follow its water wheel rules (see Compatibility) |
| `general.speedMultiplier` | 1 | 0.01 to 100 | `speed_multiplier` | Multiplies every wheel's speed |
| `general.stressMultiplier` | 1 | 0 to 1000 | `stress_multiplier` | Multiplies every wheel's stress |
| `general.waterCheckInterval` | 20 | 1 to 1200 | `water_check_interval` | Ticks between water checks |

Client config, `config/createmillrace-client.toml`: `wheelRenderInset` (default 0.02, 0 to 0.25), how far a turning
bearing wheel is drawn inside its outer faces so the water beside and through it draws over it instead of flickering.

### Settings from a datapack

Files in `data/<namespace>/millrace/settings/*.json` are merged in id order. Keys you leave out keep the config value.

```json
{
  "wheels": { "11x11": { "stress": 6000, "upgrade_cost": 3 } },
  "spin": { "water_fraction": 0.6, "bottom_flow_spins": true },
  "bearing": { "max_radius": 20, "min_rim_fill": 0.5 },
  "stress_multiplier": 1.5
}
```

### Materials

`data/<namespace>/millrace/wheel_materials/<name>.json`. Override ours by id (`createmillrace:brass` is
`data/createmillrace/millrace/wheel_materials/brass.json`) or add your own. Changes apply on `/reload`, also to
wheels already built.

```json
{
  "ingredient": { "tag": "c:plates/brass" },
  "count": 4,
  "tier": 3,
  "stress_multiplier": 3.0,
  "speed_multiplier": 1.0,
  "textures": {
    "planks": "create:block/brass_casing",
    "log": "minecraft:block/spruce_log",
    "log_top": "minecraft:block/spruce_log_top"
  },
  "retexture_from_item": false,
  "wheels": true,
  "bearings": true,
  "enabled": true
}
```

| Field | Default | Meaning |
|---|---|---|
| `ingredient` | required | The item or tag that applies the material |
| `count` | 1 | Items per upgrade (times the wheel's or bearing's upgrade cost) |
| `tier` | 0 | Order when two materials match the same item (lower first) |
| `stress_multiplier` | 1 | Multiplies the wheel's stress (0 to 10000) |
| `speed_multiplier` | 1 | Multiplies the wheel's speed (0.01 to 100) |
| `textures` | none | Block-atlas sprites: `planks` for the outside (rim and paddles), `log` and `log_top` for the inside |
| `retexture_from_item` | false | Take the look from the planks you click with (Create's own wheel behaviour) |
| `wheels`, `bearings` | true | What the material can upgrade |
| `enabled` | true | false switches the material off |

Name a material in a lang file with `material.<namespace>.<name>`.

### Tags

| Tag | Default | Used for |
|---|---|---|
| `createmillrace:drives_water_wheels` (fluid) | `#minecraft:water`, plus `#tfc:any_infinite_water` when TerraFirmaCraft is installed | Which fluids count as water for every wheel |
| `createmillrace:river_water` (fluid) | `tfc:river_water` (optional) | Fluids that are rivers: at the surface only their horizontal flow counts when `spin.riverIgnoresWaterfallPush` is on |
| `createmillrace:guide_catalysts` (item) | the three wheels and the bearing | The handbook recipe's kept catalyst |
| `createmillrace:big_water_wheels` (item) | the three wheels | A convenience tag for pack recipes |

### Other data files

- Recipes: `data/createmillrace/recipe/` (see Recipes).
- Handbook tasks: advancements in `data/createmillrace/advancement/tutorials/` and their reward loot tables in
  `data/createmillrace/loot_table/tutorials/`.
- The book itself: `data/createmillrace/patchouli_books/millwrights_handbook/book.json` and
  `assets/createmillrace/patchouli_books/millwrights_handbook/`.

### KubeJS

The integration loads only when KubeJS is installed. Settings and materials set from a script sit on top of the
datapack ones and are cleared whenever server scripts reload, so a server script sets them again each time.

**Binding `Millrace`** (server scripts):

| Call | Does |
|---|---|
| `Millrace.setting(path, value)` | Sets a setting by dotted path, as in the settings JSON (`'bearing.max_radius'`, `'wheels.7x7.stress'`) |
| `Millrace.getSetting(path, fallback)` | Reads a numeric setting |
| `Millrace.addMaterial(id, object)` | Adds or replaces a wheel material, in the material file format |
| `Millrace.getMaterials()` | Ids of every loaded material |
| `Millrace.wheelSpeed(size)`, `Millrace.wheelStress(size)` | A big wheel's base speed and stress (`'7x7'`, `'9x9'`, `'11x11'`) |
| `Millrace.bearingSpeed(reach)`, `Millrace.bearingStress(reach, layers)` | A bearing wheel's base speed and stress |
| `Millrace.clearScripts()` | Removes every script setting and material (done for you on reload) |

**Events `MillraceEvents`** (server scripts):

| Event | When | Fields and methods |
|---|---|---|
| `wheelOutput` | A wheel works out its speed and stress (at most once a tick per wheel) | `level`, `pos`, `bearing`, `reach`, `layers`, `material`, `speed`, `stress`, `setSpeed(rpm)`, `setStress(su)` |
| `materialApplied` | A player puts a material on a wheel or bearing; `event.cancel()` stops it | `level`, `pos`, `player`, `material`, `bearing` |
| `wheelShape` | A bearing wheel's shape is checked against the rules | `level`, `pos`, `reach`, `layers`, `rimFill`, `spokes`, `spokesNeeded`, `passes`, `setAllowed(bool)` |

`setAllowed(true)` lets a wheel the shape rules turn down turn anyway; `setAllowed(false)` stops one they pass. The size
and depth limits still apply.

**Recipe schema** `createmillrace:crafting_shapeless_keep_catalyst`:
`event.recipes.createmillrace.crafting_shapeless_keep_catalyst(book, ingredients, catalyst)`.

Example (`kubejs/server_scripts/millrace.js`):

```js
// settings and a gold tier
Millrace.setting('bearing.max_radius', 20)
Millrace.setting('wheels.11x11.stress', 6000)
Millrace.addMaterial('my_pack:gold', {
  ingredient: { tag: 'c:ingots/gold' }, count: 4, tier: 5, stress_multiplier: 5.0,
  textures: { planks: 'minecraft:block/gold_block', log: 'minecraft:block/spruce_log',
              log_top: 'minecraft:block/spruce_log_top' }
})

// wheels below y 0 give half the stress
MillraceEvents.wheelOutput(event => {
  if (event.pos.y < 0) event.stress = event.stress / 2
})

// only bearings may take brass
MillraceEvents.materialApplied(event => {
  if (event.material == 'createmillrace:brass' && !event.bearing) event.cancel()
})

// any bearing wheel of 9 blocks or more may skip the shape rules
MillraceEvents.wheelShape(event => {
  if (event.reach >= 4) event.setAllowed(true)
})

ServerEvents.recipes(event => {
  event.remove({ id: 'createmillrace:water_wheel_11x11' })
  event.shaped('createmillrace:water_wheel_11x11', ['AAA', 'ABA', 'AAA'],
    { A: 'createmillrace:water_wheel_9x9', B: 'create:brass_casing' })
  event.recipes.createmillrace.crafting_shapeless_keep_catalyst('createmillrace:millwrights_handbook',
    ['minecraft:book', 'create:andesite_alloy'], 'create:andesite_alloy')
})

ServerEvents.tags('fluid', event => {
  event.add('createmillrace:drives_water_wheels', 'minecraft:lava') // lava wheels
})
```

Other mods can listen to the same moments in Java through `dev.travelboy.createmillrace.api.MillraceHooks` and use
`MillraceAPI` directly.

## Compatibility

- Built on Create's own generator and bearing contraption code, so wheels work with any Create kinetics, and goggles,
  Ponder and Flywheel rendering behave like Create's.
- One small client-only mixin (`createmillrace.mixins.json`) on Create's `ControlledContraptionEntity` draws bearing
  wheels slightly smaller, so water beside and through them doesn't flicker. It only touches contraptions on a Water
  Wheel Bearing.
- A second mixin (`createmillrace.mixins.json`, both sides) on Create's `WaterWheelBlockEntity.getFlowVectorAtPosition`: when
  `spin.riverIgnoresWaterfallPush` is on, river water at the surface gives Create's own water wheels its horizontal flow.
  TerraFirmaCraft's river water is always in its falling state and otherwise reads as a waterfall next to any solid
  block, which stops Create's wheels. Water falling into a cell keeps its downward push, so waterfalls still work.
- [Create Picky Wheels](https://modrinth.com/mod/create-picky-wheels): when it is installed, Millrace's big wheels and
  bearing wheels follow its water wheel rules too, read from its own config and biome tags so a pack tunes both mods
  at once. Outside the biome tag `createpickywheels:waterwheels_whitelist` a wheel gives no power; in
  `createpickywheels:waterwheels_boosted` (rivers) it gets the biome boost, elsewhere the biome penalty; and the water
  connected to the wheel's water ring, counted the way Picky Wheels counts it, gives the large body of water boost or
  the small water penalty (or no power, if Picky Wheels doesn't allow default conditions). As with Create's wheels, only
  source water touching the wheel starts the count by default, so a wheel turned by a waterfall alone gets the penalty. Millrace's own spin rule
  still decides whether and which way a wheel turns. Goggles show the Picky Wheels line. Turn it off with
  `compat.followPickyWheels`. Both mods hook Create's own water wheel in different methods, so they stack. Tested on
  both versions with `-PwithPickyWheels`.
- TerraFirmaCraft: its salt, spring and river water drive wheels through the optional fluid tag entry, and with
  `spin.bottomFlowSpins` and `spin.riverIgnoresWaterfallPush` on, wheels can be set in a river.

## Building from source

```bash
./gradlew build                                # the mod jar in build/libs
./gradlew runClient                            # a dev client
./gradlew runGameTestServer                    # GameTests: placement, water rule, directions, materials, bearing, shape rules, settings
./gradlew runGameTestServer -PwithKubeJS       # the same with KubeJS loaded
```

To test the KubeJS integration, copy `tools/kubejs-test/millrace_test.js` to `run/kubejs/server_scripts/` and run the
GameTests with `-PwithKubeJS`; the `kubejs*` tests check the binding, each event and the recipe schema (without
KubeJS they pass straight away).

Tools in `tools/` (Python 3): `gen_wheel_models.py` (the wheels' OBJ models), `gen_handbook.py` (the book, its
advancements, rewards and recipe), `gen_ponder.py` (Ponder structures and text), `gen_bearing_texture.py` and
`gen_book_icon.py` (textures), `check_zfight.py` (model check) and `gen_showcase.py` (a datapack that builds a showcase in a superflat world).

## Branches

- `1.21.1`: NeoForge 1.21.1, Create 6.0.10.
- `1.20.1`: Forge 1.20.1, Create 6.0.8 (checked out as a worktree next to the 1.21.1 folder).

Both branches have the same features.

## License and credit

MIT licence. By Travelboy22. The wheels use Create's textures by reference (they share Create's wheel texture slots)
and the bearing texture is derived from Create's windmill bearing texture; Create is MIT licensed by the Creators of
Create.
