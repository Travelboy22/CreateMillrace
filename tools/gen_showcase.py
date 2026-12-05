"""Writes a datapack that builds the Millrace showcase in a superflat world (ground top at y=-61).

Usage: python tools/gen_showcase.py <world folder>
Then in game: /reload, /function millrace_showcase:build, and right-click each Water Wheel Bearing with an empty
hand to assemble it.

Rows (every wheel turns around the Z axis in the plane z = row, its output goes north to a stressometer):
  z = 0   the three sizes: 7x7, 9x9 and 11x11 (wood)
  z = 24  five 7x7 wheels, one per material: wood, andesite, copper, brass, industrial iron
  z = 48  two custom wheels on Water Wheel Bearings: a 5x5 spruce wheel and a 7x7 dark oak wheel
Each wheel sits over a channel of water along the bottom edge of its water ring, with a waterfall down its east
side fed by a source at the top corner, so it turns as soon as it is built.
"""
import os
import sys

GROUND = -60  # first air layer of a default superflat world
NS = "millrace_showcase"

MATERIALS = {
    "wood": None,
    "andesite": ("create:block/andesite_casing", "create:block/andesite_block", "create:block/andesite_block", 1.5),
    "copper": ("create:block/copper_casing", "minecraft:block/cut_copper", "minecraft:block/cut_copper", 2.0),
    "brass": ("create:block/brass_casing", "create:block/brass_block", "create:block/brass_block", 3.0),
    "industrial_iron": ("create:block/industrial_iron_block", "create:block/weathered_iron_block",
                        "create:block/industrial_iron_block_top", 4.0),
}
MATERIAL_NAMES = {"wood": "Wood", "andesite": "Andesite", "copper": "Copper", "brass": "Brass",
                  "industrial_iron": "Industrial Iron"}


def material_nbt(name):
    m = MATERIALS[name]
    if m is None:
        return None
    planks, log, top, stress = m
    return ('{Material:{Id:"createmillrace:%s",TexPlanks:"%s",TexLog:"%s",TexLogTop:"%s",Stress:%sf,Speed:1.0f}}'
            % (name, planks, log, top, stress))


def sign(out, x, z, lines):
    msgs = ",".join("'%s'" % ('"%s"' % t) for t in (lines + ["", "", "", ""])[:4])
    out.append('setblock %d %d %d minecraft:spruce_sign[rotation=0]{front_text:{messages:[%s]}}' % (x, GROUND, z, msgs))


def water_rig(out, cx, z, ring):
    """Channel along the bottom edge of the ring, waterfall down the east side, output pillar to the north.
    Returns the centre height."""
    cy = GROUND + ring
    x0, x1 = cx - ring - 1, cx + ring + 1
    # channel: walls front and back, ends, then water
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x0, GROUND, z - 1, x1, GROUND, z - 1))
    out.append("fill %d %d %d %d %d %d minecraft:glass" % (x0, GROUND, z + 1, x1, GROUND, z + 1))
    out.append("setblock %d %d %d minecraft:stone_bricks" % (x0, GROUND, z))
    out.append("setblock %d %d %d minecraft:stone_bricks" % (x1, GROUND, z))
    # waterfall tower east of the ring, a spout over the ring's top-right corner cell
    top = cy + ring
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x1, GROUND + 1, z, x1, top + 1, z))
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x1 - 1, top + 1, z - 1, x1, top + 1, z + 1))
    out.append("setblock %d %d %d minecraft:stone_bricks" % (cx + ring, top, z - 1))
    out.append("setblock %d %d %d minecraft:stone_bricks" % (cx + ring, top, z + 1))
    out.append("setblock %d %d %d minecraft:stone_bricks" % (cx + ring - 1, top, z))
    # output: stressometer on an andesite casing pillar, north of the wheel
    out.append("fill %d %d %d %d %d %d create:andesite_casing" % (cx, GROUND, z - 4, cx, cy - 1, z - 4))
    out.append("setblock %d %d %d create:stressometer[facing=up,axis_along_first=false]" % (cx, cy, z - 4))
    return cy


def add_water(out, cx, z, ring):
    cy = GROUND + ring
    out.append("fill %d %d %d %d %d %d minecraft:water" % (cx - ring, GROUND, z, cx + ring, GROUND, z))
    out.append("setblock %d %d %d minecraft:water" % (cx + ring, cy + ring, z))


def big_wheel(out, cx, z, ring, label, material="wood"):
    cy = water_rig(out, cx, z, ring)
    span = 2 * ring + 1
    out.append("fill %d %d %d %d %d %d create:shaft[axis=z]" % (cx, cy, z - 3, cx, cy, z - 1))
    out.append("setblock %d %d %d createmillrace:water_wheel_%dx%d[axis=z]" % (cx, cy, z, span, span))
    nbt = material_nbt(material)
    if nbt:
        out.append("data merge block %d %d %d %s" % (cx, cy, z, nbt))
    sign(out, cx, z + 3, label)
    return (cx, z, ring)


def bearing_wheel(out, cx, z, reach, plank, log, label, material="wood"):
    ring = reach + 1
    cy = water_rig(out, cx, z, ring)
    out.append("fill %d %d %d %d %d %d create:shaft[axis=z]" % (cx, cy, z - 3, cx, cy, z - 2))
    out.append("setblock %d %d %d createmillrace:water_wheel_bearing[facing=south]" % (cx, cy, z - 1))
    nbt = material_nbt(material)
    if nbt:
        out.append("data merge block %d %d %d %s" % (cx, cy, z - 1, nbt))
    # hub, arms and a rim at distance `reach`, corners left out (all touching, so no glue is needed)
    out.append("setblock %d %d %d %s[axis=z]" % (cx, cy, z, log))
    for d in range(1, reach):
        out.append("setblock %d %d %d %s[axis=x]" % (cx + d, cy, z, log))
        out.append("setblock %d %d %d %s[axis=x]" % (cx - d, cy, z, log))
        out.append("setblock %d %d %d %s[axis=y]" % (cx, cy + d, z, log))
        out.append("setblock %d %d %d %s[axis=y]" % (cx, cy - d, z, log))
    for u in range(-reach, reach + 1):
        for v in range(-reach, reach + 1):
            if max(abs(u), abs(v)) == reach and not (abs(u) == reach and abs(v) == reach):
                out.append("setblock %d %d %d %s" % (cx + u, cy + v, z, plank))
    sign(out, cx, z + 3, label)
    return (cx, z, ring)


def main():
    world = sys.argv[1]
    root = os.path.join(world, "datapacks", NS)
    fn = os.path.join(root, "data", NS, "function")
    os.makedirs(fn, exist_ok=True)
    with open(os.path.join(root, "pack.mcmeta"), "w", newline="\n") as f:
        f.write('{"pack": {"pack_format": 48, "description": "Create: Millrace showcase"}}\n')

    out = [
        "gamerule doDaylightCycle false",
        "time set 6000",
        "weather clear",
        "gamerule doWeatherCycle false",
        "gamerule doMobSpawning false",
    ]
    wheels = []
    wheels.append(big_wheel(out, 0, 0, 3, ["Water Wheel", "7x7"]))
    wheels.append(big_wheel(out, 16, 0, 4, ["Water Wheel", "9x9"]))
    wheels.append(big_wheel(out, 34, 0, 5, ["Water Wheel", "11x11"]))
    for i, m in enumerate(MATERIALS):
        wheels.append(big_wheel(out, 12 * i, 24, 3, ["7x7", MATERIAL_NAMES[m]], m))
    wheels.append(bearing_wheel(out, 0, 48, 2, "minecraft:spruce_planks", "minecraft:stripped_spruce_log",
                                ["Bearing wheel", "5x5 spruce", "Click bearing", "to start"]))
    wheels.append(bearing_wheel(out, 18, 48, 3, "minecraft:dark_oak_planks", "minecraft:stripped_dark_oak_log",
                                ["Bearing wheel", "7x7 dark oak", "Copper bearing", "Click to start"],
                                "copper"))
    for cx, z, ring in wheels:
        add_water(out, cx, z, ring)
    out.append('tellraw @a {"text":"Millrace showcase built.","color":"aqua"}')
    with open(os.path.join(fn, "build.mcfunction"), "w", newline="\n") as f:
        f.write("\n".join(out) + "\n")
    print(len(out), "commands")


if __name__ == "__main__":
    main()
