# Create: Millrace (Forge 1.20.1)

A [Create](https://github.com/Creators-of-Create/Create) add-on for big water power. Requires Create and
[Patchouli](https://modrinth.com/mod/patchouli).

- **Bigger water wheels:** 7x7, 9x9 and 11x11 wheels, the next steps after Create's water wheel (3x3) and
  Large Water Wheel (5x5).
- **Water Wheel Bearing:** build a water wheel out of any blocks and turn it on a bearing. The whole build,
  centre block included, turns as a real Create contraption, the way a windmill bearing turns its sails.
- **Materials:** wheels and bearings come in wood, andesite, copper, brass and industrial iron, each stronger
  than the last. Materials, their stats and their recipes are plain datapack files, so modpacks can change them
  or add new ones.

This branch is the **Minecraft 1.20.1 / Forge** version, built against **Create 6.0.8**. The NeoForge 1.21.1
version is on the [`1.21.1` branch](../../tree/1.21.1).

## Sizes

Sizes are counted like Create's own wheels, including the ring of water cells the wheel checks:

| Wheel | Solid blocks | Water checked | Speed | Stress (wood) |
|---|---|---|---|---|
| Create water wheel | 1x1 | 1 block out (3x3) | 8 RPM | 256 SU |
| Create large water wheel | 3x3 | 2 blocks out (5x5) | 4 RPM | 512 SU |
| **Water Wheel (7x7)** | 5x5 | 3 blocks out | 2.67 RPM | 1,152 SU |
| **Water Wheel (9x9)** | 7x7 | 4 blocks out | 2 RPM | 2,048 SU |
| **Water Wheel (11x11)** | 9x9 | 5 blocks out | 1.6 RPM | 3,200 SU |

Speed keeps falling the way Create's does (8 RPM / ring) and stress grows with the wheel's area. All of it is in
the server config.

## How the big wheels turn

Water can't flow over the top of a wheel this big. Look at the ring of cells just outside the wheel:

- **Under the wheel:** at least half of the cells along the bottom edge hold water (source or flowing).
- **Down one side:** at least half of the cells along the left *or* right edge hold moving water (flowing or
  falling, not source blocks).

The side with the moving water sets the direction, the same way water falling past that side of a Create wheel
turns it. Moving water down **both** sides cancels out and the wheel stops. The top edge doesn't matter. Wheels
only go on a horizontal axis. Wear Engineer's Goggles to see how many cells are wet on each edge (a turning wheel shows only the side that drives
it).

A typical build is a channel under the wheel, plus a waterfall down one side, fed from a source above that side's
top corner.

## Water Wheel Bearing

1. Place the bearing facing where the wheel goes (sideways only).
2. Build the wheel in front of it from any blocks. In the bearing's front layer, blocks that touch each other join
   the wheel without super glue. Deeper layers need super glue or chassis, so the channel walls beside the wheel
   are never picked up.
3. Right-click the bearing with an empty hand to assemble; again to take it apart.

The bearing measures the wheel as a circle: N is its farthest block from the axle as the crow flies (rounded), so a
square's corners count and a square wheel measures as the bigger circle around it. It needs water by the same rule in
the ring N+1 blocks out, or up to 1 block further in (2 from a 13x13 wheel, 3 from a 25x25 one), so the water can run
right through the wheel's outer blocks, and every layer of the wheel's depth counts on its own: a 5x5 wheel 9 layers deep has 45 cells
under it and 45 down each side, and needs at least half of each wet. One waterfall can't turn a long drum; run a
trough of water along the top of the side so the waterfall covers the whole depth. It turns at 8/(N+1) RPM and gives 75% of a fixed big
wheel of that size, +50% for each extra layer of depth (up to 3 layers). All of this is configurable.

Water inside the ring (running through the wheel's outer blocks) goes in once the wheel is turning: until it's assembled the wheel is solid blocks, and a waterfall
would land on them and spread everywhere. Once it turns, the water falls straight through it.

Limits (also configurable): a bearing wheel may reach up to **15 blocks** from the axis (a 31x31 wheel, with its
water ring 16 blocks out) and be up to **32 layers** deep. The smallest is a single block in front of the bearing
(water ring 1 block out, like Create's small wheel).

Shape rules (also configurable), so a few sticks poking into the water don't count as a wheel. They apply to wheels
that reach 2 or more blocks from the axis:
- **Outer edge**: at least **70%** of the way round, the wheel must reach out to its edge (within half a block of its
  full reach), averaged over its layers. A round rim, a ring of paddles or a disc pass. A star of spokes doesn't, nor
  does a square (only its corners reach its measured edge), nor a drum whose middle layers are hollow.
- **Spokes**: the rim must be joined to the hub by at least **3 spokes, plus one for every 4 blocks of reach**. A
  spoke is a line of blocks touching through faces that runs from near the hub out to the rim; a solid disc always
  passes. A rim on a single spoke doesn't turn.

A wheel that breaks a rule still assembles, but it doesn't turn; Engineer's Goggles on the bearing show how much of
the edge is filled and how many spokes it has.

## Materials (Greate-style tiers)

Right-click a wheel (any part of it) or a bearing with a material to upgrade it:

| Material | Item | Big wheels cost | Bearing cost | Stress |
|---|---|---|---|---|
| Wood | any planks (also changes the look, like Create) | 2 / 3 / 4 | 1 | x1 |
| Andesite | Andesite Alloy | 8 / 12 / 16 | 4 | x1.5 |
| Copper | Copper Sheets (`#forge:plates/copper`) | 8 / 12 / 16 | 4 | x2 |
| Brass | Brass Sheets (`#forge:plates/brass`) | 8 / 12 / 16 | 4 | x3 |
| Industrial Iron | Block of Industrial Iron | 2 / 3 / 4 | 1 | x4 |

Big wheels cost the material's `count` times 2, 3 or 4 (7x7, 9x9, 11x11). Wheels take the material's look: the
metal goes on the outside (rim and paddles) with the inside (spokes and hub) in spruce for andesite and brass,
industrial iron for copper, and weathered iron for industrial iron.

### For modpack makers

Everything is data-driven:

- **Materials:** `data/<namespace>/millrace/wheel_materials/<name>.json`. Override ours by id
  (`createmillrace:brass` is `data/createmillrace/millrace/wheel_materials/brass.json`) or add your own. Changes
  apply on `/reload`, including to wheels already built.

  ```json
  {
    "ingredient": { "tag": "forge:plates/brass" },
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

  `textures` are block-atlas sprites: `planks` for the outside (rim and paddles), `log` and `log_top` for the inside
  (spokes, braces and hub). `wheels` / `bearings` say what the material can upgrade, and `enabled: false` switches
  a material off entirely. `retexture_from_item: true` takes the look
  from the planks you click with instead (Create's own wheel behaviour). Name it in a lang file with
  `material.<namespace>.<name>`.
- **Recipes:** normal JSON recipes in `data/createmillrace/recipes/` (`water_wheel_7x7`, `water_wheel_9x9`,
  `water_wheel_11x11`, `water_wheel_bearing`). Replace or remove them like any recipe; KubeJS works too.
- **Which fluids drive wheels:** the fluid tag `createmillrace:drives_water_wheels` (default `#minecraft:water`, plus
  TerraFirmaCraft's salt, spring and river water through the optional `#tfc:any_infinite_water` when TFC is installed).
- **Config** (`serverconfig/createmillrace-server.toml`): speed and stress of every size, the bearing's
  efficiency, base stress, speed factor, depth bonus, maximum radius and depth, the shape rules (outer edge fill and spokes), how far water may run into a bearing wheel, glue-free building, global
  speed/stress multipliers and the water check interval.
- **Settings from a datapack:** every config value can also be set from data, so a modpack or KubeJS script can
  change it without the TOML. Files in `data/<namespace>/millrace/settings/*.json` are merged; keys you leave out
  keep the config value.

  ```json
  {
    "wheels": {
      "7x7": { "speed": 2.6667, "stress": 1152 },
      "9x9": { "speed": 2.0, "stress": 2048 },
      "11x11": { "speed": 1.6, "stress": 3200 }
    },
    "bearing": {
      "efficiency": 0.75, "layer_bonus": 0.5, "max_layers": 3,
      "max_radius": 15, "max_depth": 32,
      "base_stress": 512, "speed_factor": 8,
      "glueless_front_layer": true,
      "min_rim_fill": 0.7, "min_spokes": 3, "spoke_per_reach": 4, "shape_rules_from_reach": 2,
      "water_inset_max": 3, "water_inset_per_reach": 6
    },
    "speed_multiplier": 1.0,
    "stress_multiplier": 1.0,
    "water_check_interval": 20
  }
  ```

### KubeJS

Materials, settings, recipes, the fluid tag and the handbook catalyst tag are all normal data, so KubeJS can change
every one of them. A server script (`kubejs/server_scripts/millrace.js`; event names are KubeJS 6's for 1.20.1, check the
KubeJS docs for your version):

```js
ServerEvents.highPriorityData(event => {
  // settings: stronger 11x11, bearing wheels up to 41x41 and 5 layers deep
  event.addJson('createmillrace:millrace/settings/my_pack.json', {
    wheels: { '11x11': { stress: 6000 } },
    bearing: { max_radius: 20, max_depth: 5 }
  })
  // switch copper off, add a gold tier
  event.addJson('createmillrace:millrace/wheel_materials/copper.json', {
    ingredient: { tag: 'forge:plates/copper' }, enabled: false
  })
  event.addJson('my_pack:millrace/wheel_materials/gold.json', {
    ingredient: { tag: 'forge:ingots/gold' }, count: 4, tier: 5, stress_multiplier: 5.0,
    textures: { planks: 'minecraft:block/gold_block', log: 'minecraft:block/spruce_log',
                log_top: 'minecraft:block/spruce_log_top' }
  })
})

ServerEvents.recipes(event => {
  event.remove({ id: 'createmillrace:water_wheel_11x11' })
  event.shaped('createmillrace:water_wheel_11x11', ['AAA', 'ABA', 'AAA'],
    { A: 'createmillrace:water_wheel_9x9', B: 'create:brass_casing' })
})

ServerEvents.tags('fluid', event => {
  event.add('createmillrace:drives_water_wheels', 'minecraft:lava') // if you want lava wheels
})
```

## Ponder scenes

Hold **W** over a big wheel or the bearing (Create's Ponder) to watch how it works: the water rule, which side sets the
direction, material upgrades, and building and assembling a bearing wheel. The scenes are under the Create: Millrace
tag in the Ponder index and in Create's Kinetic Sources. `tools/gen_ponder.py` writes the scene structures and their
lang lines.

## The Millwright's Handbook

A [Patchouli](https://modrinth.com/mod/patchouli) guide book (Patchouli is a **required dependency**) with categories
for the wheels, the bearing and the materials, recipe pages, and four tasks. Each task's entry opens once you finish
the one before it, and its last goal is an advancement that gives a small reward. Craft the book from a **Book** and
**any Millrace water wheel or the bearing** (item tag `createmillrace:guide_catalysts`); the wheel stays in the crafting
grid, like the milk buckets in a cake. The recipe (`data/createmillrace/recipes/millwrights_handbook.json`), the tag,
the advancements and their reward loot tables are data files. `tools/gen_handbook.py` writes the book.

## Recipes

- **Water Wheel (7x7):** 4 Large Water Wheels, 4 planks, Andesite Casing.
- **Water Wheel (9x9):** a 7x7 wheel, 4 Large Water Wheels, 4 planks.
- **Water Wheel (11x11):** a 9x9 wheel, 4 Large Water Wheels, 4 logs.
- **Water Wheel Bearing:** a Water Wheel on top of a Windmill Bearing.

## Building

```bash
./gradlew build                # jar in build/libs
./gradlew runGameTestServer    # GameTests: placement, water rule, spin direction, materials, bearing
```

`tools/gen_wheel_models.py` generates the wheels' OBJ models; `tools/gen_bearing_texture.py` makes the bearing
texture from Create's windmill bearing texture.

## Credits

By Travelboy22. MIT licence. Uses Create's textures by reference (the wheels share Create's wheel texture slots),
and the bearing texture is derived from Create's windmill bearing texture; Create is MIT licensed by the
Creators of Create.
