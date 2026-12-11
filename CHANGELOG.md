# Create: Millrace 1.0.3 for 1.21.1 and 1.20.1

A bug fix on top of 1.0.2, which added support for Create Picky Wheels. Both versions have the same changes.

## Fixed

- Right-clicking a wheel or bearing with too few items for an upgrade (for example one oak plank on a 7x7 wheel, which takes two) showed "Needs 2 x Oak Planks" and then placed the plank against the wheel anyway. The click now ends there and nothing is placed. The same goes for an upgrade that a KubeJS script cancels.

## Other changes

- Seven new GameTests (49 in all, passing on both versions with and without KubeJS and Create Picky Wheels): crafting recipes, drops when a wheel is broken, save and load, the `spin.water_fraction`, `spin.both_sides_cancel` and upgrade cost settings, and the too-few-items fix.
- The README now says that a broken wheel drops as a plain wheel (as Create's wheels do); an upgrade material on it is not given back.

## Changes in 1.0.2

### New: Millrace's wheels follow Create Picky Wheels

- When [Create Picky Wheels](https://modrinth.com/mod/create-picky-wheels) is installed, Millrace's big wheels (7x7, 9x9, 11x11) and Water Wheel Bearing wheels follow its water wheel rules, as Create's own wheels do. Before, Picky Wheels only limited Create's wheels, so Millrace's wheels worked anywhere.
- The rules are read from Picky Wheels itself, so a pack tunes both mods in one place:
  - Biomes: outside the biome tag `createpickywheels:waterwheels_whitelist` (the overworld by default) a wheel gives no power. In `createpickywheels:waterwheels_boosted` (rivers by default) it gets Picky Wheels' biome boost (`waterwheelBiomeRPMBoost`, `waterwheelBiomeSTRESSBoost`, default x1.0 speed and x1.25 stress); elsewhere in the whitelist its biome penalty (`waterwheelBiomeRPMPenalty`, `waterwheelBiomeSTRESSPenalty`, default x0.75 and x0.5).
  - Body of water: starting from the wheel's water ring, the connected water is counted the way Picky Wheels counts it (source and waterlogged blocks, plus flowing water if `waterwheelsAcceptsFlowing` is on and its level is within `waterwheelsMinimumShallowness`; so with Picky Wheels' defaults a wheel turned only by flowing water, such as a waterfall, gets the penalty even next to a lake), up to `waterwheelSourceThreshold` (512) within `waterwheelSourceRange` (64). Reaching it gives the source boost (`waterwheelSourceRPMBoost`, `waterwheelSourceSTRESSBoost`, default x1.5 and x1.25). Falling short gives the source penalty (x0.5 and x0.5), or no power if `waterwheelsPorqueNoLosDos` is off.
  - `waterwheelsEnabled = false` in Picky Wheels switches all of this off.
- Millrace's own spin rule still decides whether a wheel turns and which way; Picky Wheels' rules scale its speed and stress, or stop it.
- Engineer's Goggles show a "Picky Wheels" line with the multipliers, or why the wheel gives no power.
- New server config option `compat.followPickyWheels` (default `true`; datapack and KubeJS setting `compat.follow_picky_wheels`) to turn this off.
- Picky Wheels stays optional: Millrace reads its config by reflection and its tags by id, and does nothing extra when it isn't installed.

### Other changes

- The build has `-PwithPickyWheels` to run the game or the GameTests with Picky Wheels; all 42 GameTests pass with and without it on both versions.
- New GameTest for the Picky Wheels rules (small pool penalty, large body boost, the option switched off).

## Requirements

- 1.21.1: NeoForge 21.1 or newer, Create 6.0.10 or newer, Patchouli 1.21.1-93 or newer.
- 1.20.1: Forge 47.4 or newer, Create 6.0.8 or newer, Patchouli 1.20.1-85 or newer.
- Optional: KubeJS, TerraFirmaCraft, Create Picky Wheels.
