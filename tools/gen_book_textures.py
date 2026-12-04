"""Textures for The Millwright's Handbook.

- GUI: the two-page infobook layout (Cyclops Core's ScreenInfoBook layout, as used by the other Travelboy22
  handbooks), with its green trim recoloured to millwright brown.
- Item: a 16x16 leather book with a water-wheel emblem, drawn here.

Usage: python tools/gen_book_textures.py <path to a handbook gui texture with the standard layout>
"""
import colorsys
import sys
from PIL import Image

OUT = "src/main/resources/assets/createmillrace/textures/"

src = Image.open(sys.argv[1]).convert("RGBA")
gui = src.copy()
for y in range(src.height):
    for x in range(src.width):
        r, g, b, a = src.getpixel((x, y))
        if a == 0:
            continue
        h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
        if s > 0.25 and 0.2 < h < 0.5:  # the green trim
            nr, ng, nb = colorsys.hsv_to_rgb(0.075, min(1, s * 1.05), min(1, v * 1.08))
            gui.putpixel((x, y), (int(nr * 255), int(ng * 255), int(nb * 255), a))
gui.save(OUT + "gui/millwrights_handbook.png")

P = {
    ".": (0, 0, 0, 0),
    "D": (0x2a, 0x1a, 0x0e, 255),  # dark leather edge
    "L": (0x5a, 0x37, 0x1c, 255),  # leather
    "l": (0x6e, 0x45, 0x24, 255),  # leather highlight
    "S": (0x45, 0x2a, 0x15, 255),  # spine
    "p": (0xe6, 0xd6, 0xb0, 255),  # pages
    "q": (0xc9, 0xb8, 0x92, 255),  # page shade
    "W": (0xb0, 0x84, 0x4c, 255),  # wheel wood
    "w": (0x8a, 0x63, 0x34, 255),  # wheel wood dark
    "B": (0x4a, 0x8c, 0xc8, 255),  # water
    "b": (0x2a, 0x5f, 0x9e, 255),  # deep water
    "M": (0x9a, 0x9a, 0x9a, 255),  # metal hub
}
ITEM = [
    "................",
    "...DDDDDDDDDDD..",
    "...DSLLLLLLLLpq.",
    "...DSlllllllLpq.",
    "...DSl.WWWW.Lpq.",
    "...DSlWw.wWlLpq.",
    "...DSlW.MM.WLpq.",
    "...DSlW.MM.WLpq.",
    "...DSlWw.wWlLpq.",
    "...DSl.WWWW.Lpq.",
    "...DSlBBBBBBLpq.",
    "...DSbbBbbBbLpq.",
    "...DSLLLLLLLLpq.",
    "...DSLLLLLLLLpq.",
    "...DDDDDDDDDDD..",
    "................",
]
item = Image.new("RGBA", (16, 16))
for y, row in enumerate(ITEM):
    for x, ch in enumerate(row):
        c = P[ch]
        if ch == "." and 5 < x < 12 and 3 < y < 10:
            c = P["l"]  # inside the wheel: leather shows through
        item.putpixel((x, y), c)
item.save(OUT + "item/millwrights_handbook.png")
print("ok")
