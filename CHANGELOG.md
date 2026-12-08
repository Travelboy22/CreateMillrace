# Create: Millrace 1.0.1 for 1.21.1 and 1.20.1

Two new options for wheels in rivers, made for TerraFirmaCraft packs, where waterfalls are rare and rivers are how water moves. Both are off by default, so nothing changes unless a pack switches them on. Both versions have the same changes.

## New: river mode

- New server config option `spin.bottomFlowSpins` (default `false`). Datapack and KubeJS setting: `spin.bottom_flow_spins`.
- When it is on, a big wheel (7x7, 9x9, 11x11) or a Water Wheel Bearing wheel also turns when at least `spin.waterFraction` (default 0.5) of the cells along its bottom edge hold water moving across the wheel's face. No waterfall is needed.
- The wheel then turns at its full configured speed and stress, as if fully driven. The net flow under the wheel sets the direction, with the same maths as Create's wheels (flow dotted with the wheel's motion at its bottom point).
- Water movement is read with `FluidState.getFlow`, the way Create's own wheels read it. So flowing vanilla water counts, and so does TerraFirmaCraft's river water (`tfc:river_water`), which reports its river current through `getFlow`. Only the part of the flow across the wheel's face counts; the vertical part and the part along the axle don't.
- For a thick bearing wheel, every layer's bottom cells count on their own, as for the normal rule.
- The normal rule (water underneath plus a waterfall down one side) still works alongside it.
- Engineer's Goggles show "Moving water under the wheel" and how many bottom cells have it.

## Fixed: Create's water wheels stopping in a TerraFirmaCraft river

- New server config option `spin.riverIgnoresWaterfallPush` (default `false`). Datapack and KubeJS setting: `spin.river_ignores_waterfall_push`.
- New fluid tag `createmillrace:river_water`, holding `tfc:river_water` as an optional entry (TerraFirmaCraft stays an optional dependency). Add other mods' river fluids to it as needed.
- Why: TerraFirmaCraft's river water is always in its "falling" state. Next to any solid face (a riverbank, a block, another wheel), its `getFlow` then applies the waterfall rule and returns a vector pointing almost straight down, about (0.16, -0.99, 0) instead of (1, 0, 0). Create's water wheels only count the part of the flow across their face, so a wheel beside a bank or a second wheel read no flow and stopped.
- The fix: with the option on, a fluid in that tag at the surface counts only its horizontal flow. Water falling into the cell from above keeps its downward push, so a real waterfall down a wheel's side still drives it.
- It applies to Millrace's own wheels and to Create's water wheel and Large Water Wheel, through a new mixin on Create's `WaterWheelBlockEntity.getFlowVectorAtPosition` (an inject at its return, in the common mixin list of `createmillrace.mixins.json`). The mixin changes nothing unless the option is on and the fluid is in the tag.
- Tested in a TerraFirmaCraft world: two Create wheels touching on one axle or side by side, a wheel next to stone and a lone wheel all turn at full speed in a river, and a waterfall still drives a wheel.

## For pack makers

To let wheels sit in rivers, switch both on, for example in `data/<namespace>/millrace/settings/river.json`:

```json
{ "spin": { "bottom_flow_spins": true, "river_ignores_waterfall_push": true } }
```

or in a KubeJS server script:

```js
Millrace.setting('spin.bottom_flow_spins', true)
Millrace.setting('spin.river_ignores_waterfall_push', true)
```

or in `createmillrace-server.toml`, under `[spin]`: `bottomFlowSpins = true` and `riverIgnoresWaterfallPush = true`.

## Other changes

- The Millwright's Handbook mentions river mode on its water page.
- The README lists both options and the new tag.
- New GameTests: river mode turning a wheel both ways and staying off when switched off, the mixin being applied, and the river flow rule.

## Requirements

- 1.21.1: NeoForge 21.1 or newer, Create 6.0.10 or newer, Patchouli 1.21.1-93 or newer.
- 1.20.1: Forge 47.4 or newer, Create 6.0.8 or newer, Patchouli 1.20.1-85 or newer.
- Optional: KubeJS, TerraFirmaCraft.
