"""Writes a datapack that builds the Millrace showcase in a superflat world (ground top at y=-61).

Usage: python tools/gen_showcase.py <world folder> [1.20.1]
(the optional 1.20.1 writes the datapack in that version's format: pack format 15, "functions" folder, Count tags)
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
  z = 210 river mode (flowing water under the wheel, no waterfall), two touching wheels and a wheel beside rocks in
          a river, upgrading a wheel by hand from a chest (with one plank too few), and a sign on Create Picky Wheels
          (also in millrace_showcase:features). The datapack's settings turn on spin.bottom_flow_spins and
          spin.river_ignores_waterfall_push for this world.
The custom rows are also in their own function, millrace_showcase:extreme, to add them to a built world.
Water that runs inside a wheel's edge (the 31x31, the classic and the paddle wheel) is left out of the build: start
the bearings first, then run millrace_showcase:water_through, or the waterfalls land on the still-solid wheels and
spill everywhere.
Each wheel sits over a channel of water along the bottom edge of its water ring, with a waterfall down its east
side fed by a source at the top corner, so it turns as soon as it is built.
"""
import math
import os
import sys

LEGACY = False  # True: write the datapack for 1.20.1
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


def ring_cells(r0, r1):
    """Every cell whose centre is from r0 - 0.5 to under r1 + 0.5 from the axle: a clean circle band, whole
    rings of the usual Minecraft circle stacked, so neighbours touch through faces."""
    return {(u, v) for u in range(-r1 - 1, r1 + 2) for v in range(-r1 - 1, r1 + 2)
            if r0 - 0.5 <= math.hypot(u, v) < r1 + 0.5}


def ray_cells(angle, r0, r1, width=1):
    """A straight radial line from r0 to r1, kept joined through faces; width 2 adds the cells beside it."""
    cells, prev = set(), None
    steps = int((r1 - r0) * 8) + 1
    for i in range(steps + 1):
        r = r0 + (r1 - r0) * i / steps
        for w in range(width):
            t = (w - (width - 1) / 2) * 0.9
            c = (round(r * math.cos(angle) - t * math.sin(angle)), round(r * math.sin(angle) + t * math.cos(angle)))
            cells.add(c)
        c = (round(r * math.cos(angle)), round(r * math.sin(angle)))
        if prev and c[0] != prev[0] and c[1] != prev[1]:
            cells.add((c[0], prev[1]))
        prev = c
    return {c for c in cells if math.hypot(*c) < r1 + 0.5}


def round_wheel(reach, spokes, hub, spoke, rim, paddle, rim_rings=1, paddles=0, paddle_width=2, hub_r=0):
    """A wheel drawn from clean circles: a hub disc, straight spokes, a rim band `rim_rings` thick ending one block
    inside `reach`, and `paddles` evenly spaced paddles reaching out to `reach` (0: the rim goes all the way out)."""
    rim_out = reach - 1 if paddles else reach
    cells = {}
    for c in ring_cells(0, hub_r):
        cells[c] = hub
    for k in range(spokes):
        for c in ray_cells(2 * math.pi * k / spokes, hub_r, rim_out - rim_rings + 1):
            cells.setdefault(c, spoke)
    for c in ring_cells(rim_out - rim_rings + 1, rim_out):
        cells[c] = rim
    for k in range(paddles):
        a = 2 * math.pi * (k + 0.5) / paddles
        for c in ray_cells(a, rim_out, reach, paddle_width):
            if round(math.hypot(*c)) <= reach:
                cells.setdefault(c, paddle)
    cells[(0, 0)] = hub
    return connected(cells)


def preview(path, designs):
    """Top-down PNG of designs (name, cells) side by side, one pixel block per cell, for checking the circles."""
    from PIL import Image, ImageDraw
    import zlib
    k = 12
    size = max(2 * wheel_reach(c) + 3 for _, c in designs)
    img = Image.new("RGB", (len(designs) * size * k, size * k + 16), (40, 40, 40))
    d = ImageDraw.Draw(img)
    for i, (name, cells) in enumerate(designs):
        ox = i * size * k + size * k // 2
        oy = size * k // 2
        R = wheel_reach(cells)
        d.ellipse([ox - (R + 0.5) * k, oy - (R + 0.5) * k, ox + (R + 0.5) * k, oy + (R + 0.5) * k], outline=(80, 80, 160))
        for (u, v), b in cells.items():
            h = zlib.crc32(b.encode())
            col = (90 + h % 150, 60 + (h >> 8) % 150, 40 + (h >> 16) % 120)
            d.rectangle([ox + (u - 0.5) * k, oy - (v + 0.5) * k, ox + (u + 0.5) * k - 1, oy - (v - 0.5) * k - 1], fill=col)
        d.text((i * size * k + 4, size * k + 2), name, fill=(230, 230, 230))
    img.save(path)


# ---------------------------------------------------------------- shape rules (mirror of bearing/WheelShape.java)

def jround(x):
    """Java's Math.round (halves go up), so the checks here match the mod's exactly."""
    return math.floor(x + 0.5)


def _rays(radius):
    return max(16, jround(4 * math.pi * radius))


def rim_fill(cells, reach):
    if reach < 1:
        return 1.0
    n, hit = _rays(reach), 0
    for k in range(n):
        a = 2 * math.pi * (k + 0.5) / n
        c, s = math.cos(a), math.sin(a)
        t = reach - 0.5
        while t <= reach + 0.5 + 1e-9:
            if (jround(t * c), jround(t * s)) in cells:
                hit += 1
                break
            t += 0.05
    return hit / n


def circle_cover(cells, m):
    n = _rays(m)
    return sum((jround(m * math.cos(2 * math.pi * (k + 0.5) / n)), jround(m * math.sin(2 * math.pi * (k + 0.5) / n)))
               in cells for k in range(n)) / n


def spoke_count(layers, reach):
    """Spokes: the separate groups of blocks (touching through faces) between 40% of the way out and the rim that
    run from near the inner edge of that band out to the rim; the rim starts at the first circle from halfway out that is 90% filled. 99 (solid) when every
    circle from halfway out is 90% filled, or the wheel is filled right up to its rim."""
    cells = set().union(*layers)
    radii = [reach * 0.5 + 0.5 * i for i in range(int(reach) + 2) if reach * 0.5 + 0.5 * i <= reach + 1e-9]
    full = [m for m in radii if circle_cover(cells, m) >= 0.9]
    if len(full) == len(radii):
        return 99
    rim = full[0] if full else reach + 0.5
    lo = max(1.0, reach * 0.4)
    band = {c for c in cells if lo <= math.hypot(*c) <= rim - 0.5}
    if rim - 0.5 < lo:
        return 99
    seen, count = set(), 0
    for start in band:
        if start in seen:
            continue
        stack, comp = [start], []
        seen.add(start)
        while stack:
            c = stack.pop()
            comp.append(c)
            for du, dv in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nb = (c[0] + du, c[1] + dv)
                if nb in band and nb not in seen:
                    seen.add(nb)
                    stack.append(nb)
        ds = [math.hypot(*c) for c in comp]
        if max(ds) >= rim - 1.5 and min(ds) <= lo + 1.5:  # runs from near the hub out to the rim
            count += 1
    return count


def wheel_reach(cells):
    """A wheel's size is its farthest block from the axle as the crow flies, rounded: a square's corners count."""
    return jround(max(math.hypot(u, v) for u, v in cells))


def water_inset(reach):
    """How many cells inside the water ring the water may also be: 1 + 1 per 6 blocks of reach, at most 3, and
    never closer to the axle than the block next to the hub."""
    return max(0, min(3, 1 + reach // 6, reach - 1))


def shape_ok(layers, reach):
    """(passes, rim fill, spokes, spokes needed) with the default rules: 70% edge, 3 spokes + 1 per 4 reach."""
    if reach < 2:
        return True, 1.0, 99, 0
    fill = sum(rim_fill(l, reach) for l in layers) / len(layers)
    spokes = spoke_count(layers, reach)
    need = 3 + reach // 4
    return fill + 1e-4 >= 0.7 and spokes >= need, fill, spokes, need


# Water that runs inside a wheel's edge can only go in once the wheel turns: until then the wheel is solid blocks,
# and the waterfall would land on them and spill everywhere. Those sources are kept here and written to their own
# function, millrace_showcase:water_through, to run after the bearings are started.
WATER_THROUGH = []


def custom_wheel(out, cx, z, cells, label, depth=1, back_cells=None, material="wood", expect=True, water_in=0):
    """A wheel of `cells` ({(u, v): block}) on a Water Wheel Bearing facing south, `depth` layers deep (layers after
    the first are `back_cells`, or the same, and are held on with one Super Glue box). Water: a channel under all
    layers and a waterfall down the east side. A one-layer wheel's waterfall is fed from a basin behind it; a deeper
    wheel needs its waterfall across every layer, so a trough of sources runs above the side over the glued layers
    and spills down the front layer too (no solid block touches the front layer, which assembles without glue)."""
    reach = wheel_reach(set(cells) | set(back_cells or {}))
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
    fx = cx + ring - water_in  # the waterfall may run up to water_inset(reach) cells inside the ring
    assert water_in <= water_inset(reach), (label, water_in, water_inset(reach))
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
        (WATER_THROUGH if water_in else out).append(sources),
    )


def extreme(out):
    waters = []
    # the smallest: one block (water ring 1 out, like Create's small wheel), and a 3x3
    waters.append(custom_wheel(out, 0, 80, {(0, 0): "minecraft:oak_log[axis=z]"},
                               ["Smallest", "1 block", "ring 1 out"]))
    cross = {(0, 0): "minecraft:stripped_oak_log[axis=z]", (1, 0): "minecraft:oak_planks",
             (-1, 0): "minecraft:oak_planks", (0, 1): "minecraft:oak_planks", (0, -1): "minecraft:oak_planks"}
    waters.append(custom_wheel(out, 8, 80, cross, ["Compact", "3x3 cross"]))
    # a star: six long spokes and nothing else (breaks the outer edge rule)
    star = {}
    for k in range(6):
        for c in ray_cells(2 * math.pi * k / 6, 0, 7):
            star[c] = "minecraft:cyan_stained_glass" if math.hypot(*c) >= 6 else "minecraft:polished_andesite"
    star = connected(star)
    fill = rim_fill(set(star), wheel_reach(star))
    waters.append(custom_wheel(out, 26, 80, star, ["Too sparse:", "only %d%% of the" % round(fill * 100), "edge reaches",
                                                    "the water"], expect=False))
    # a rainbow disc
    rainbow = disc(6, [(6, "minecraft:red_wool"), (5, "minecraft:orange_wool"), (4, "minecraft:yellow_wool"),
                       (3, "minecraft:lime_wool"), (2, "minecraft:light_blue_wool"), (1, "minecraft:blue_wool"),
                       (0, "minecraft:purple_wool")])
    waters.append(custom_wheel(out, 48, 80, rainbow, ["Rainbow", "13x13 disc"], material="andesite"))
    # thick: a 9x9 paddle wheel three layers deep (glued), brass bearing
    thick = round_wheel(4, 6, "minecraft:stripped_birch_log[axis=z]", "minecraft:birch_log[axis=z]",
                        "minecraft:birch_planks", "minecraft:birch_slab[type=double]", paddles=16, paddle_width=1)
    waters.append(custom_wheel(out, 68, 80, thick, ["Thick", "9x9, 3 deep", "Brass bearing"], depth=3,
                               material="brass"))
    # long: a round 5x5 drum nine layers deep
    drum = disc(2, [(2, "minecraft:spruce_planks"), (0, "minecraft:stripped_spruce_log[axis=z]")])
    waters.append(custom_wheel(out, 86, 80, drum, ["Long drum", "5x5, 9 deep"], depth=9))
    # the largest the default config allows: reach 15 (31x31), clean circles, water running 3 cells into it
    giant = round_wheel(15, 12, "minecraft:stripped_dark_oak_log[axis=z]", "minecraft:dark_oak_log[axis=z]",
                        "minecraft:dark_oak_planks", "minecraft:stripped_dark_oak_wood", rim_rings=2, paddles=32,
                        paddle_width=1, hub_r=2)
    waters.append(custom_wheel(out, 30, 120, giant, ["Largest", "31x31 (reach 15)", "water runs 3", "blocks into it"],
                               material="industrial_iron", water_in=3))
    for w in waters:
        w()


def square_lattice():
    lattice = {}
    for u in range(-5, 6):
        for v in range(-5, 6):
            m = max(abs(u), abs(v))
            if m == 5 or m == 4 or (abs(u) == abs(v)) or u == 0 or v == 0:
                lattice[(u, v)] = ("minecraft:copper_block" if m >= 4 else "minecraft:cut_copper")
    lattice[(0, 0)] = "minecraft:chiseled_copper"
    return connected(lattice)


def rules_row(out):
    """z = 170: designs that pass the shape rules (edge 70%+, enough spokes), and three that do not."""
    waters = []
    x = 0
    def place(cells, label, **kw):
        nonlocal x
        reach = wheel_reach(cells)
        x += reach + 3
        waters.append(custom_wheel(out, x, 170, cells, label, **kw))
        x += reach + 6

    classic = round_wheel(5, 6, "minecraft:stripped_oak_log[axis=z]", "minecraft:oak_log[axis=z]", "minecraft:oak_planks",
                          "minecraft:oak_slab[type=double]", paddles=16, paddle_width=1)
    place(classic, ["Classic", "11x11, 6 spokes", "water runs 1", "block into it"], water_in=1)
    four = round_wheel(4, 4, "minecraft:stripped_spruce_log[axis=z]", "minecraft:spruce_log[axis=z]",
                       "minecraft:spruce_planks", None)
    place(four, ["Fewest spokes", "9x9 needs 4", "and has 4"])
    copper = round_wheel(5, 8, "minecraft:chiseled_copper", "minecraft:cut_copper", "minecraft:copper_block", None,
                         rim_rings=2)
    place(copper, ["Copper ring", "11x11"], material="copper")
    square = square_lattice()
    fill = rim_fill(set(square), wheel_reach(square))
    place(square, ["Square: corners", "make it 15x15,", "only %d%% of that" % round(fill * 100), "edge is filled"],
          material="copper", expect=False)
    rose = disc(6, [(6, "minecraft:white_stained_glass"), (5, "minecraft:light_blue_stained_glass"),
                    (4, "minecraft:blue_stained_glass"), (3, "minecraft:purple_stained_glass"),
                    (2, "minecraft:magenta_stained_glass"), (1, "minecraft:pink_stained_glass"),
                    (0, "minecraft:gold_block")])
    for k in range(8):
        for c in ray_cells(2 * math.pi * k / 8, 1, 6):
            rose[c] = "minecraft:gold_block"
    place(rose, ["Rose window", "13x13 glass disc", "gold tracery"], material="brass")
    paddles = round_wheel(7, 8, "minecraft:stripped_jungle_log[axis=z]", "minecraft:jungle_log[axis=z]",
                          "minecraft:jungle_planks", "minecraft:jungle_planks", paddles=24, paddle_width=1)
    place(paddles, ["Paddle wheel", "15x15, 24 paddles", "water runs 2", "blocks into it"], material="andesite",
          water_in=2)
    drum_end = round_wheel(3, 6, "minecraft:stripped_birch_log[axis=z]", "minecraft:birch_log[axis=z]",
                           "minecraft:birch_planks", None)
    drum_mid = {c: "minecraft:birch_planks" for c in ring_cells(3, 3)}
    drum_mid[(0, 0)] = "minecraft:stripped_birch_log[axis=z]"
    place(drum_end, ["Slatted drum", "7x7, 5 deep", "rim on every layer"], depth=5, back_cells=drum_mid)
    lolly = round_wheel(4, 1, "minecraft:stripped_oak_log[axis=z]", "minecraft:oak_log[axis=z]",
                        "minecraft:oak_planks", None)
    place(lolly, ["Too few spokes:", "a rim on one", "spoke does", "not turn"], expect=False)
    for w in waters:
        w()


def river_wheels(out, cx, z, lanes, wheel_lanes, rocks=()):
    """7x7 wheels (one per lane in `wheel_lanes`, touching along the axle) over a channel of flowing water with no
    waterfall: river mode (spin.bottom_flow_spins, on in this showcase's settings). A source at the west end of each
    lane flows east under the wheels' bottom edge. `rocks` are (x offset, lane) blocks standing in the water.
    Returns a function that adds the water."""
    ring = 3
    cy = GROUND + ring
    x0, x1 = cx - ring - 2, cx + ring + 3
    zl = z + lanes - 1
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x0, GROUND, z - 1, x1, GROUND, z - 1))
    out.append("fill %d %d %d %d %d %d minecraft:glass" % (x0, GROUND, zl + 1, x1, GROUND, zl + 1))
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x0, GROUND, z, x0, GROUND, zl))
    out.append("fill %d %d %d %d %d %d minecraft:stone_bricks" % (x1, GROUND, z, x1, GROUND, zl))
    for dx, lane in rocks:
        out.append("setblock %d %d %d minecraft:mossy_cobblestone" % (cx + dx, GROUND, z + lane))
    out.append("fill %d %d %d %d %d %d create:andesite_casing" % (cx, GROUND, z - 4, cx, cy - 1, z - 4))
    out.append("setblock %d %d %d create:stressometer[facing=up,axis_along_first=false]" % (cx, cy, z - 4))
    out.append("fill %d %d %d %d %d %d create:shaft[axis=z]" % (cx, cy, z - 3, cx, cy, z - 1))
    for lane in wheel_lanes:
        out.append("setblock %d %d %d createmillrace:water_wheel_7x7[axis=z]" % (cx, cy, z + lane))
    return lambda: [out.append("setblock %d %d %d minecraft:water" % (x0 + 1, GROUND, z + lane)) for lane in range(lanes)]


def new_features(out):
    """z = 210: river mode, wheels in a river beside another wheel or rocks, upgrading a wheel by hand (and the
    message when there are too few items), and a note on Create Picky Wheels."""
    z = 210
    waters = []
    waters.append(river_wheels(out, 0, z, 1, [0]))
    sign(out, 0, z + 3, ["River mode:", "flowing water", "under it, no", "waterfall"])
    sign(out, -3, z + 3, ["On here:", "spin.bottom", "FlowSpins", "off by default"])
    sign(out, 3, z + 3, ["The flow sets", "the direction"])
    waters.append(river_wheels(out, 22, z, 2, [0, 1]))
    sign(out, 22, z + 4, ["River mode:", "two touching", "wheels on", "one axle"])
    sign(out, 19, z + 4, ["TFC rivers need", "the setting on", "the right sign"])
    sign(out, 25, z + 4, ["spin.river", "IgnoresWater", "FallPush", "(on here)"])
    waters.append(river_wheels(out, 44, z, 2, [0], rocks=[(-1, 1), (1, 1), (-3, 1)]))
    sign(out, 44, z + 4, ["River mode:", "a wheel beside", "rocks in the", "water"])
    sign(out, 47, z + 4, ["It also fixes", "Create wheels", "in TFC rivers"])
    # upgrading by hand: a plain wheel and a chest of materials, with one oak plank (one too few)
    cx = 66
    up = big_wheel(out, cx, z, 3, ["Upgrade it:", "right-click the", "wheel with a", "material"])
    items = [("minecraft:oak_planks", 1), ("minecraft:spruce_planks", 2), ("create:andesite_alloy", 8),
             ("create:copper_sheet", 8), ("create:brass_sheet", 8), ("create:industrial_iron_block", 2)]
    fmt = '{Slot:%db,id:"%s",Count:%db}' if LEGACY else '{Slot:%db,id:"%s",count:%d}'
    nbt = ",".join(fmt % (i, item, n) for i, (item, n) in enumerate(items))
    out.append("setblock %d %d %d minecraft:chest[facing=south]{Items:[%s]}" % (cx - 3, GROUND, z + 3, nbt))
    sign(out, cx - 5, z + 3, ["Chest: enough", "for each", "material, and", "1 oak plank"])
    sign(out, cx + 3, z + 3, ["Survival: with", "1 plank it says", "Needs 2 x Oak", "Planks"])
    sign(out, 84, z + 3, ["Create Picky", "Wheels: if it is", "installed, these", "obey its rules"])
    sign(out, 86, z + 3, ["Turn that off:", "compat.follow", "PickyWheels", "= false"])
    for w in waters:
        w()
    add_water(out, *up)
    out.append('tellraw @a {"text":"New features row built (z = 210).","color":"aqua"}')


# blocks that 1.20.1 does not have, and what the 1.20.1 datapack uses instead
LEGACY_BLOCKS = {"minecraft:chiseled_copper": "minecraft:exposed_cut_copper"}


def join_cmds(lines):
    text = "\n".join(lines)
    if LEGACY:
        for new, old in LEGACY_BLOCKS.items():
            text = text.replace(new, old)
    return text


def main():
    global LEGACY
    world = sys.argv[1]
    LEGACY = len(sys.argv) > 2 and sys.argv[2] == "1.20.1"
    root = os.path.join(world, "datapacks", NS)
    fn = os.path.join(root, "data", NS, "functions" if LEGACY else "function")
    os.makedirs(fn, exist_ok=True)
    with open(os.path.join(root, "pack.mcmeta"), "w", newline="\n") as f:
        f.write('{"pack": {"pack_format": %d, "description": "Create: Millrace showcase"}}\n' % (15 if LEGACY else 48))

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
    rules.append('tellraw @a {"text":"Shape rules row built (z = 170). Right-click each bearing with an empty hand, then run /function millrace_showcase:water_through.","color":"aqua"}')
    ext += rules
    ext.append('tellraw @a {"text":"Custom wheels built. Right-click each bearing with an empty hand, then run /function millrace_showcase:water_through.","color":"aqua"}')
    out += ext
    feat = []
    new_features(feat)
    out += feat
    out.append('tellraw @a {"text":"Millrace showcase built.","color":"aqua"}')
    with open(os.path.join(fn, "build.mcfunction"), "w", newline="\n") as f:
        f.write(join_cmds(out) + "\n")
    # reset_water: clears every water block over the whole showcase (in slices under the fill limit), then puts back
    # exactly the build's channels and waterfalls and the water that runs through the turning wheels
    reset = []
    for x0 in range(-12, 168, 12):
        for z0 in range(-12, 220, 12):
            reset.append("fill %d %d %d %d %d %d air replace minecraft:water"
                         % (x0, GROUND, z0, x0 + 11, GROUND + 40, z0 + 11))
    reset += [l for l in out if l.endswith("minecraft:water")] + WATER_THROUGH
    reset.append('tellraw @a {"text":"Showcase water reset.","color":"aqua"}')
    with open(os.path.join(fn, "reset_water.mcfunction"), "w", newline="\n") as f:
        f.write(join_cmds(reset) + "\n")
    through = WATER_THROUGH + ['tellraw @a {"text":"Water now runs through the edges of the turning wheels.","color":"aqua"}']
    with open(os.path.join(fn, "water_through.mcfunction"), "w", newline="\n") as f:
        f.write(join_cmds(through) + "\n")
    with open(os.path.join(fn, "features.mcfunction"), "w", newline="\n") as f:
        f.write(join_cmds(feat) + "\n")
    settings = os.path.join(root, "data", NS, "millrace", "settings")
    os.makedirs(settings, exist_ok=True)
    with open(os.path.join(settings, "showcase.json"), "w", newline="\n") as f:
        f.write('{"spin": {"bottom_flow_spins": true, "river_ignores_waterfall_push": true}}\n')
    with open(os.path.join(fn, "rules.mcfunction"), "w", newline="\n") as f:
        f.write(join_cmds(rules) + "\n")
    with open(os.path.join(fn, "extreme.mcfunction"), "w", newline="\n") as f:
        f.write(join_cmds(ext) + "\n")
    print(len(out), "commands,", len(ext), "in extreme")


if __name__ == "__main__":
    main()
