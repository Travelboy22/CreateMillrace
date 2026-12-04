"""Writes the Ponder scene structures to src/main/resources/assets/createmillrace/ponder/.

Run from the repo root:  python tools/gen_ponder.py <1.21.1|1.20.1>

Both scenes share one layout, 9 x 10 x 9 with a checkered base plate at y=0:
  - the wheel turns around the Z axis, centre (4, 4, 4); its water ring is 3 blocks out
  - a channel of water along y=1, z=4 (the bottom edge), between stone brick walls
  - a waterfall on the east side (x=7) and one on the west side (x=1), y=2..7, fed by a source at y=8
  - the output: shaft(s) south of the wheel (behind it, seen from the Ponder camera) to a speedometer at (4, 4, 7) on an andesite casing pillar
big_water_wheel.nbt holds a 7x7 wheel (with its invisible filler blocks); water_wheel_bearing.nbt holds a Water
Wheel Bearing at (4, 4, 5) facing north and a 5x5 wheel built from spruce in front of it.

It also writes the scenes' lang lines into en_us.json, read from the Java scenes so the text lives in one place:
each scene.title("id", "Header") starts a scene and every .text("...") after it is text_1, text_2 and so on.
"""
import json
import re
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import nbt  # noqa: E402

VERSION = sys.argv[1] if len(sys.argv) > 1 else "1.21.1"
DATA_VERSION = {"1.21.1": 3955, "1.20.1": 3465}[VERSION]
OUT = "src/main/resources/assets/createmillrace/ponder"

SX, SY, SZ = 9, 10, 9
CX, CY, CZ = 4, 4, 4
RING = 3


class Structure:
    def __init__(self):
        self.cells = {}

    def set(self, pos, name, props=None, be=None):
        self.cells[pos] = (name, tuple(sorted((props or {}).items())), be)

    def save(self, path):
        palette, index, blocks = [], {}, []
        for pos in sorted(self.cells, key=lambda p: (p[1], p[2], p[0])):
            name, props, be = self.cells[pos]
            key = (name, props)
            if key not in index:
                index[key] = len(palette)
                entry = {"Name": name}
                if props:
                    entry["Properties"] = dict(props)
                palette.append(entry)
            block = {"pos": nbt.List([nbt.Int(c) for c in pos]), "state": nbt.Int(index[key])}
            if be is not None:
                block["nbt"] = be
            blocks.append(block)
        root = {
            "size": nbt.List([nbt.Int(SX), nbt.Int(SY), nbt.Int(SZ)]),
            "entities": nbt.List([], tag=10),
            "blocks": nbt.List(blocks),
            "palette": nbt.List(palette),
            "DataVersion": nbt.Int(DATA_VERSION),
        }
        nbt.save(path, root)


def kinetic(be_id):
    return {"id": be_id, "Speed": nbt.Float(0.0)}


def base(s):
    for x in range(SX):
        for z in range(SZ):
            s.set((x, 0, z), "minecraft:white_concrete" if (x + z) % 2 == 0 else "minecraft:snow_block")
    # channel along the bottom edge of the water ring
    for x in range(SX):
        s.set((x, 1, CZ - 1), "minecraft:stone_bricks")
        s.set((x, 1, CZ + 1), "minecraft:stone_bricks")
        s.set((x, 1, CZ), "minecraft:water", {"level": "0"})
    # waterfalls down both sides; the scenes show one at a time
    for side in (1, -1):
        x = CX + side * RING
        for y in range(2, 8):
            s.set((x, y, CZ), "minecraft:water", {"level": "8"})
        s.set((x, 8, CZ), "minecraft:water", {"level": "0"})
        s.set((x, 8, CZ + 1), "minecraft:stone_bricks")
        s.set((x + side, 8, CZ), "minecraft:stone_bricks")
        s.set((x, 9, CZ), "minecraft:stone_brick_slab", {"type": "bottom", "waterlogged": "false"})
    # output: speedometer on a casing pillar
    for y in range(1, CY):
        s.set((CX, y, 7), "create:andesite_casing")
    s.set((CX, CY, 7), "create:speedometer", {"facing": "up", "axis_along_first": "false"},
          kinetic("create:speedometer"))


def shaft(s, pos):
    s.set(pos, "create:shaft", {"axis": "z", "waterlogged": "false"}, kinetic("create:simple_kinetic"))


def towards_centre(u, v):
    # BigWaterWheelBlock.towardsCentre for axis Z (across = EAST)
    if abs(u) >= abs(v):
        return "west" if u > 0 else "east"
    return "down" if v > 0 else "up"


def big_wheel():
    s = Structure()
    base(s)
    hw = RING - 1
    for u in range(-hw, hw + 1):
        for v in range(-hw, hw + 1):
            if u or v:
                s.set((CX + u, CY + v, CZ), "createmillrace:water_wheel_structure", {"facing": towards_centre(u, v)})
    s.set((CX, CY, CZ), "createmillrace:water_wheel_7x7", {"axis": "z"},
          kinetic("createmillrace:big_water_wheel"))
    shaft(s, (CX, CY, CZ + 1))
    shaft(s, (CX, CY, CZ + 2))
    s.save(os.path.join(OUT, "big_water_wheel.nbt"))


def bearing():
    s = Structure()
    base(s)
    be = kinetic("createmillrace:water_wheel_bearing")
    be.update({"Running": nbt.Byte(0), "Angle": nbt.Float(0.0)})
    s.set((CX, CY, CZ + 1), "createmillrace:water_wheel_bearing", {"facing": "north"}, be)
    shaft(s, (CX, CY, CZ + 2))
    # a 5x5 wheel: log hub, log arms, plank rim with the corners left out
    s.set((CX, CY, CZ), "minecraft:stripped_spruce_log", {"axis": "z"})
    for d in (1, -1):
        s.set((CX + d, CY, CZ), "minecraft:stripped_spruce_log", {"axis": "x"})
        s.set((CX, CY + d, CZ), "minecraft:stripped_spruce_log", {"axis": "y"})
    for u in range(-2, 3):
        for v in range(-2, 3):
            if max(abs(u), abs(v)) == 2 and not (abs(u) == 2 and abs(v) == 2):
                s.set((CX + u, CY + v, CZ), "minecraft:spruce_planks")
    s.save(os.path.join(OUT, "water_wheel_bearing.nbt"))


SCENES = "src/main/java/dev/travelboy/createmillrace/client/ponder/MillraceScenes.java"
PLUGIN = "src/main/java/dev/travelboy/createmillrace/client/ponder/MillracePonderPlugin.java"
LANG = "src/main/resources/assets/createmillrace/lang/en_us.json"
STRING = r'"((?:[^"\\]|\\.)*)"'


def lang():
    entries = {}
    scene = None
    count = 0
    pattern = r'scene\.title\("([a-z0-9_]+)",\s*' + STRING + r'\)|\.text\(' + STRING + r'\)'
    for m in re.finditer(pattern, open(SCENES, encoding="utf-8").read()):
        if m.group(1):
            scene, count = m.group(1), 0
            entries[f"createmillrace.ponder.{scene}.header"] = m.group(2)
        else:
            count += 1
            entries[f"createmillrace.ponder.{scene}.text_{count}"] = m.group(3)
    plugin = open(PLUGIN, encoding="utf-8").read()
    entries["createmillrace.ponder.tag.millrace"] = re.search(r'\.title\(' + STRING + r'\)', plugin).group(1)
    entries["createmillrace.ponder.tag.millrace.description"] = re.search(r'\.description\(' + STRING + r'\)', plugin).group(1)
    bad = [k for k, v in entries.items() if any(ord(c) > 127 for c in v)]
    assert not bad, bad
    old = json.load(open(LANG, encoding="utf-8"))
    old = {k: v for k, v in old.items() if not k.startswith("createmillrace.ponder.")}
    old.update(entries)
    with open(LANG, "w", newline="\n", encoding="utf-8") as f:
        json.dump(old, f, indent=2, ensure_ascii=False)
        f.write("\n")
    return len(entries)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    big_wheel()
    bearing()
    print("lang lines:", lang())
