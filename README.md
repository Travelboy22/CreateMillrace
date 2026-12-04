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
only go on a horizontal axis. Wear Engineer's Goggles to see how many cells are wet on each edge.

A typical build is a channel under the wheel, plus a waterfall down one side, fed from a source above that side's
top corner.

## Water Wheel Bearing

1. Place the bearing facing where the wheel goes (sideways only).
2. Build the wheel in front of it from any blocks. In the bearing's front layer, blocks that touch each other join
   the wheel without super glue. Deeper layers need super glue or chassis, so the channel walls beside the wheel
   are never picked up.
3. Right-click the bearing with an empty hand to assemble; again to take it apart.

The bearing measures the wheel: if its blocks reach N blocks from the axis, it needs water by the same rule in the
ring N+1 blocks out, over every layer of the wheel's depth. It turns at 8/(N+1) RPM and gives 75% of a fixed big
wheel of that size, +50% for each extra layer of depth (up to 3 layers). All of this is configurable.

## Materials (Greate-style tiers)

Right-click a wheel (any part of it) or a bearing with a material to upgrade it:

| Material | Item | Big wheels cost | Bearing cost | Stress |
|---|---|---|---|---|
| Wood | any planks (also changes the look, like Create) | 2 / 3 / 4 | 1 | x1 |
| Andesite | Andesite Alloy | 8 / 12 / 16 | 4 | x1.5 |
| Copper | Copper Sheets (`#forge:plates/copper`) | 8 / 12 / 16 | 4 | x2 |
| Brass | Brass Sheets (`#forge:plates/brass`) | 8 / 12 / 16 | 4 | x3 |
| Industrial Iron | Block of Industrial Iron | 2 / 3 / 4 | 1 | x4 |

Big wheels cost the material's `count` times 2, 3 or 4 (7x7, 9x9, 11x11). Wheels take the material's look.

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
      "log": "create:block/brass_block",
      "log_top": "create:block/brass_block"
    },
    "retexture_from_item": false,
    "wheels": true,
    "bearings": true
  }
  ```

  `textures` are block-atlas sprites for the boards, spokes and hub. `retexture_from_item: true` takes the look
  from the planks you click with instead (Create's own wheel behaviour). Name it in a lang file with
  `material.<namespace>.<name>`.
- **Recipes:** normal JSON recipes in `data/createmillrace/recipes/` (`water_wheel_7x7`, `water_wheel_9x9`,
  `water_wheel_11x11`, `water_wheel_bearing`). Replace or remove them like any recipe; KubeJS works too.
- **Which fluids drive wheels:** the fluid tag `createmillrace:drives_water_wheels` (default `#minecraft:water`, plus
  TerraFirmaCraft's salt, spring and river water through the optional `#tfc:any_infinite_water` when TFC is installed).
- **Config** (`serverconfig/createmillrace-server.toml`): speed and stress of every size, the bearing's
  efficiency, depth bonus, maximum size and glue-free building, global speed/stress multipliers and the water check
  interval.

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
