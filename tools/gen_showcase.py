"""Writes a datapack that builds the Millrace showcase in a superflat world (ground top at y=-61).

Usage: python tools/gen_showcase.py <world folder>
Then in game: /reload, /function millrace_showcase:build, and right-click each Water Wheel Bearing with an empty
hand to assemble it.

Rows (every wheel turns around the Z axis in the plane z = row, its output goes north to a stressometer):
  z = 0   the three sizes: 7x7, 9x9 and 11x11 (wood)
  z = 24  five 7x7 wheels, one per material: wood, andesite, copper, brass, industrial iron
  z = 48  two custom wheels on Water Wheel Bearings: a 5x5 spruce wheel and a 7x7 dark oak wheel
  z = 80  custom bearing wheels from the smallest (one block) to odd shapes, thick (glued) and long drums
  z = 120 the largest custom wheel the default config allows: reach 15, a 31x31 wheel
  z = 170 wheels built to the shape rules (70% of the outer edge, enough spokes), and two that break them
          (also in millrace_showcase:rules)
The custom rows are also in their own function, millrace_showcase:extreme, to add them to a built world.
Each wheel sits over a channel of water along the bottom edge of its water ring, with a waterfall down its east
side fed by a source at the top corner, so it turns as soon as it is built.
"""
import math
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


# ---------------------------------------------------------------- custom bearing wheels (the extreme rows)

def connected(cells):
    """Keeps the cells joined to the hub through faces (what the bearing can pick up without glue)."""
    keep, todo = set(), [(0, 0)]
    while todo:
        c = todo.pop()
        if c in keep or c not in cells:
            continue
        keep.add(c)
        u, v = c
        todo += [(u + 1, v), (u - 1, v), (u, v + 1), (u, v - 1)]
    return {c: cells[c] for c in keep}


def disc(reach, rings):
    """Filled disc; rings = list of (outer radius, block) from the outside in."""
    cells = {}
    for u in range(-reach, reach + 1):
        for v in range(-reach, reach + 1):
            d = math.hypot(u, v)
            for r, block in rings:
                if d <= r + 0.5:
                    cells[(u, v)] = block
    return cells


def spoked(reach, spokes, hub, spoke, rim, paddle=None, rim_r=None, paddle_every=1):
    """Hub, spokes, a round rim and paddles reaching out to `reach`."""
    rim_r = reach - 1 if rim_r is None else rim_r
    cells = {(0, 0): hub}
    for k in range(spokes):
        a = 2 * math.pi * k / spokes
        prev = (0, 0)
        for i in range(1, rim_r * 4):
            r = i / 4
            c = (round(r * math.cos(a)), round(r * math.sin(a)))
            if c[0] != prev[0] and c[1] != prev[1]:
                cells.setdefault((c[0], prev[1]), spoke)  # keep the spoke joined through faces
            cells.setdefault(c, spoke)
            prev = c
    for u in range(-reach, reach + 1):
        for v in range(-reach, reach + 1):
            d = math.hypot(u, v)
            if abs(d - rim_r) <= 0.72:  # wide enough that the rim's blocks touch through faces
                cells[(u, v)] = rim
    if paddle:
        for u in range(-reach, reach + 1):
            for v in range(-reach, reach + 1):
                if (u, v) in cells or abs(math.hypot(u, v) - (rim_r + 1)) > 0.5:
                    continue
                # a paddle needs a face neighbour on the rim
                if any((u + du, v + dv) in cells and cells[(u + du, v + dv)] == rim
                       for du, dv in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    # every `paddle_every`-th slot around the wheel, counted by angle
                    slot = int((math.atan2(v, u) + math.pi) / (2 * math.pi) * 8 * (reach + 1))
                    if slot % paddle_every == 0:
                        cells[(u, v)] = paddle
    cells[(0, 0)] = hub
    return connected({c: b for c, b in cells.items() if max(abs(c[0]), abs(c[1])) <= reach})


# ---------------------------------------------------------------- shape rules (mirror of bearing/WheelShape.java)

def _rays(radius):
    return max(16, round(4 * math.pi * radius))


def rim_fill(cells, reach):
    if reach < 1:
        return 1.0
    n, hit = _rays(reach), 0
    for k in range(n):
        a = 2 * math.pi * (k + 0.5) / n
        c, s = math.cos(a), math.sin(a)
        t = reach - 0.5
        while t <= reach + 0.5 + 1e-9:
            if (round(t * c), round(t * s)) in cells:
                hit += 1
                break
            t += 0.05
    return hit / n


def spoke_count(layers, reach):
    cells = set().union(*layers)
    m = max(1.0, reach / 2)
    n = _rays(m)
    cov = [(round(m * math.cos(2 * math.pi * (k + 0.5) / n)), round(m * math.sin(2 * math.pi * (k + 0.5) / n))) in cells
           for k in range(n)]
    if all(cov):
        return 99
    return sum(1 for k in range(n) if cov[k] and not cov[k - 1])


def shape_ok(layers, reach):
    """(passes, rim fill, spokes, spokes needed) with the default rules: 70% edge, 3 spokes + 1 per 4 reach."""
    if reach < 2:
        return True, 1.0, 99, 0
    fill = sum(rim_fill(l, reach) for l in layers) / len(layers)
    spokes = spoke_count(layers, reach)
    need = 3 + reach // 4
    return fill + 1e-4 >= 0.7 and spokes >= need, fill, spokes, need


def custom_wheel(out, cx, z, cells, label, depth=1, back_cells=None, material="wood", expect=True):
    """A wheel of `cells` ({(u, v): block}) on a Water Wheel Bearing facing south, `depth` layers deep (layers after
    the first are `back_cells`, or the same, and are held on with one Super Glue box). Water: a channel under all
    layers and a waterfall down the east side. A one-layer wheel's waterfall is fed from a basin behind it; a deeper
    wheel needs its waterfall across every layer, so a trough of sources runs above the side over the glued layers
    and spills down the front layer too (no solid block touches the front layer, which assembles without glue)."""
    reach = max(max(abs(u), abs(v)) for u, v in cells)
    ring = reach + 1
    layers = [set(cells)] + [set(back_cells if back_cells is not None else cells)] * (depth - 1)
    ok, fill, spokes, need = shape_ok(layers, reach)
    print("  %-28s reach %2d  edge %3.0f%%  spokes %-5s %s" % (" ".join(label)[:28], reach, fill * 100,
          "solid" if spokes == 99 else spokes, "turns" if ok else "TOO SPARSE / FEW SPOKES"))
    if expect is not None:
        assert ok == expect, (label, fill, spokes, need)
    cy = GROUND + ring
    x0, x1 = cx - ring - 1, cx + ring + 1
    zl = z + depth - 1
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x0, GROUND, z - 1, x1, GROUND, z - 1))
    out.append("fill %d %d %d %d %d %d minecraft:glass" % (x0, GROUND, zl + 1, x1, GROUND, zl + 1))
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x0, GROUND, z, x0, GROUND, zl))
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x1, GROUND, z, x1, GROUND, zl))
    top = cy + ring
    fx = cx + ring
    if depth == 1:
        # basin behind the wheel: source at (fx, top, zl + 1), walled on three sides and below
        out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (fx, GROUND + 1, zl + 1, fx, top - 1, zl + 1))
        out.append("setblock %d %d %d minecraft:stone_bricks" % (fx - 1, top, zl + 1))
        out.append("setblock %d %d %d minecraft:stone_bricks" % (fx + 1, top, zl + 1))
        out.append("setblock %d %d %d minecraft:stone_bricks" % (fx, top, zl + 2))
        sources = "setblock %d %d %d minecraft:water" % (fx, top, zl + 1)
    else:
        # trough over layers 2..last; its water also spills north and falls down the front layer's side
        out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (fx - 1, top, z + 1, fx - 1, top, zl))
        out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (fx + 1, top, z + 1, fx + 1, top, zl))
        out.append("setblock %d %d %d minecraft:stone_bricks" % (fx, top, zl + 1))
        sources = "fill %d %d %d %d %d %d minecraft:water" % (fx, top, z + 1, fx, top, zl)
    # bearing, output and stressometer
    out.append("fill %d %d %d %d %d %d create:shaft[axis=z]" % (cx, cy, z - 3, cx, cy, z - 2))
    out.append("setblock %d %d %d createmillrace:water_wheel_bearing[facing=south]" % (cx, cy, z - 1))
    nbt = material_nbt(material)
    if nbt:
        out.append("data merge block %d %d %d %s" % (cx, cy, z - 1, nbt))
    out.append("fill %d %d %d %d %d %d create:andesite_casing" % (cx, GROUND, z - 4, cx, cy - 1, z - 4))
    out.append("setblock %d %d %d create:stressometer[facing=up,axis_along_first=false]" % (cx, cy, z - 4))
    for layer in range(depth):
        layer_cells = cells if layer == 0 or back_cells is None else back_cells
        for (u, v), block in sorted(layer_cells.items()):
            out.append("setblock %d %d %d %s" % (cx + u, cy + v, z + layer, block))
    if depth > 1:
        # the glue entity keeps its box centred on its own position (bottom centre), so summon it there
        hx, hz = reach + 0.5, depth / 2
        out.append("summon create:super_glue %.1f %.1f %.1f {From:[%.1fd,0.0d,%.1fd],To:[%.1fd,%.1fd,%.1fd]}"
                   % (cx + 0.5, cy - reach, z + hz, -hx, -hz, hx, 2 * reach + 1.0, hz))
    sign(out, cx, zl + 3, label)
    return lambda: (
        out.append("fill %d %d %d %d %d %d minecraft:water" % (cx - ring, GROUND, z, cx + ring, GROUND, zl)),
        out.append(sources),
    )


def extreme(out):
    waters = []
    # the smallest: one block (water ring 1 out, like Create's small wheel), and a 3x3
    waters.append(custom_wheel(out, 0, 80, {(0, 0): "minecraft:oak_log[axis=z]"},
                               ["Smallest", "1 block", "ring 1 out"]))
    cross = {(0, 0): "minecraft:stripped_oak_log[axis=z]", (1, 0): "minecraft:oak_planks",
             (-1, 0): "minecraft:oak_planks", (0, 1): "minecraft:oak_planks", (0, -1): "minecraft:oak_planks"}
    waters.append(custom_wheel(out, 8, 80, cross, ["Compact", "3x3 cross"]))
    # a star: six long spokes and nothing else
    star = spoked(7, 6, "minecraft:polished_andesite", "minecraft:polished_andesite", "minecraft:air", rim_r=7)
    star = connected({c: b for c, b in star.items() if b != "minecraft:air"})
    for c in list(star):
        if max(abs(c[0]), abs(c[1])) >= 6:
            star[c] = "minecraft:cyan_stained_glass"
    waters.append(custom_wheel(out, 26, 80, star, ["Too sparse:", "only 23% of the", "edge reaches", "the water"],
                               expect=False))
    # a rainbow disc
    rainbow = disc(6, [(6, "minecraft:red_wool"), (5, "minecraft:orange_wool"), (4, "minecraft:yellow_wool"),
                       (3, "minecraft:lime_wool"), (2, "minecraft:light_blue_wool"), (1, "minecraft:blue_wool"),
                       (0, "minecraft:purple_wool")])
    waters.append(custom_wheel(out, 48, 80, rainbow, ["Rainbow", "13x13 disc"], material="andesite"))
    # thick: a 9x9 spoked wheel three layers deep (glued), brass bearing
    thick = spoked(4, 8, "minecraft:stripped_birch_log[axis=z]", "minecraft:birch_planks", "minecraft:birch_planks",
                   "minecraft:birch_slab[type=double]")
    waters.append(custom_wheel(out, 68, 80, thick, ["Thick", "9x9, 3 deep", "Brass bearing"], depth=3,
                               material="brass"))
    # long: a 5x5 paddle drum nine layers deep
    drum = spoked(2, 4, "minecraft:stripped_spruce_log[axis=z]", "minecraft:spruce_planks", "minecraft:spruce_planks",
                  "minecraft:spruce_planks", rim_r=1)
    waters.append(custom_wheel(out, 86, 80, drum, ["Long drum", "5x5, 9 deep"], depth=9))
    # the largest the default config allows: reach 15 (31x31), industrial iron bearing
    giant = spoked(15, 12, "minecraft:stripped_dark_oak_log[axis=z]", "minecraft:dark_oak_log[axis=z]",
                   "minecraft:dark_oak_planks", "minecraft:spruce_planks", paddle_every=2)
    waters.append(custom_wheel(out, 30, 120, giant, ["Largest", "31x31 (reach 15)", "Industrial iron", "bearing"],
                               material="industrial_iron"))
    for w in waters:
        w()


def rules_row(out):
    """z = 170: designs that pass the shape rules (edge 70%+, enough spokes), and two that do not."""
    waters = []
    x = 0
    def place(cells, label, **kw):
        nonlocal x
        reach = max(max(abs(u), abs(v)) for u, v in cells)
        x += reach + 2
        waters.append(custom_wheel(out, x, 170, cells, label, **kw))
        x += reach + 6

    classic = spoked(5, 6, "minecraft:stripped_oak_log[axis=z]", "minecraft:oak_log[axis=z]", "minecraft:oak_planks",
                     "minecraft:oak_slab[type=double]")
    place(classic, ["Classic", "11x11, 6 spokes", "paddle rim"])
    four = spoked(4, 4, "minecraft:stripped_spruce_log[axis=z]", "minecraft:spruce_log[axis=z]", "minecraft:spruce_planks",
                  "minecraft:spruce_planks")
    place(four, ["Fewest spokes", "9x9 needs 4", "and has 4"])
    lattice = {}
    for u in range(-5, 6):
        for v in range(-5, 6):
            m = max(abs(u), abs(v))
            if m == 5 or m == 4 or (abs(u) == abs(v)) or u == 0 or v == 0:
                lattice[(u, v)] = ("minecraft:copper_block" if m >= 4 else "minecraft:cut_copper")
    lattice[(0, 0)] = "minecraft:chiseled_copper"
    place(connected(lattice), ["Lattice", "11x11 square", "copper"], material="copper")
    rose = disc(6, [(6, "minecraft:white_stained_glass"), (5, "minecraft:light_blue_stained_glass"),
                    (4, "minecraft:blue_stained_glass"), (3, "minecraft:purple_stained_glass"),
                    (2, "minecraft:magenta_stained_glass"), (1, "minecraft:pink_stained_glass"),
                    (0, "minecraft:gold_block")])
    for k in range(8):
        a = 2 * math.pi * k / 8
        for i in range(2, 13):
            r = i / 2
            rose[(round(r * math.cos(a)), round(r * math.sin(a)))] = "minecraft:gold_block"
    place(rose, ["Rose window", "13x13 glass disc", "gold tracery"], material="brass")
    paddles = spoked(7, 8, "minecraft:stripped_jungle_log[axis=z]", "minecraft:jungle_log[axis=z]",
                     "minecraft:jungle_planks", "minecraft:jungle_planks")
    place(paddles, ["Paddle wheel", "15x15, 8 spokes", "paddle on every", "slot"], material="andesite")
    drum_end = spoked(3, 6, "minecraft:stripped_birch_log[axis=z]", "minecraft:birch_log[axis=z]",
                      "minecraft:birch_planks", "minecraft:birch_planks")
    drum_mid = {c: "minecraft:birch_planks" for c, b in drum_end.items() if max(abs(c[0]), abs(c[1])) >= 2}
    drum_mid[(0, 0)] = "minecraft:stripped_birch_log[axis=z]"
    place(drum_end, ["Slatted drum", "7x7, 5 deep", "rim on every layer"], depth=5, back_cells=drum_mid)
    lolly = {c: b for c, b in spoked(4, 1, "minecraft:stripped_oak_log[axis=z]", "minecraft:oak_log[axis=z]",
                                     "minecraft:oak_planks", "minecraft:oak_planks").items()}
    place(lolly, ["Too few spokes:", "a rim on one", "spoke does", "not turn"], expect=False)
    for w in waters:
        w()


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
    ext = []
    extreme(ext)
    rules = []
    rules_row(rules)
    rules.append('tellraw @a {"text":"Shape rules row built (z = 170). Right-click each bearing with an empty hand.","color":"aqua"}')
    ext += rules
    ext.append('tellraw @a {"text":"Custom wheels built. Right-click each bearing with an empty hand.","color":"aqua"}')
    out += ext
    out.append('tellraw @a {"text":"Millrace showcase built.","color":"aqua"}')
    with open(os.path.join(fn, "build.mcfunction"), "w", newline="\n") as f:
        f.write("\n".join(out) + "\n")
    with open(os.path.join(fn, "rules.mcfunction"), "w", newline="\n") as f:
        f.write("\n".join(rules) + "\n")
    with open(os.path.join(fn, "extreme.mcfunction"), "w", newline="\n") as f:
        f.write("\n".join(ext) + "\n")
    print(len(out), "commands,", len(ext), "in extreme")


if __name__ == "__main__":
    main()
