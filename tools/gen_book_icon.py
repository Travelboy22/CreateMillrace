"""Draws the 16x16 icon of The Millwright's Handbook: a timber-plank cover with brass corner fittings, a brass-rimmed
water wheel emblem and water under it. Original pixel art, drawn here pixel by pixel.

Run from the repo root:  python tools/gen_book_icon.py
"""
from PIL import Image

P = {
    ".": (0, 0, 0, 0),
    "E": (0x2b, 0x1b, 0x0e, 255),  # dark edge
    "S": (0x4a, 0x2e, 0x17, 255),  # spine
    "s": (0x5e, 0x3b, 0x1e, 255),  # spine highlight
    "T": (0x7a, 0x52, 0x2c, 255),  # timber
    "t": (0x8e, 0x63, 0x37, 255),  # timber light
    "g": (0x63, 0x42, 0x22, 255),  # plank gap
    "B": (0xc9, 0x95, 0x2c, 255),  # brass
    "b": (0x8a, 0x5f, 0x14, 255),  # brass shade
    "W": (0xd8, 0xb0, 0x6a, 255),  # wheel wood
    "w": (0xa0, 0x74, 0x3a, 255),  # wheel wood shade
    "H": (0x9a, 0x9a, 0x9a, 255),  # iron hub
    "A": (0x5f, 0xa8, 0xe0, 255),  # water light
    "a": (0x2f, 0x6c, 0xb0, 255),  # water
    "p": (0xe8, 0xda, 0xb8, 255),  # pages
    "q": (0xc6, 0xb4, 0x8c, 255),  # page shade
}

ICON = [
    "................",
    "..EEEEEEEEEEEE..",
    "..EsBBtTTTTBBpq.",
    "..EsBgggggggBpq.",
    "..EsTTt.WW.tTpq.",
    "..EsTt.W..W.Tpq.",
    "..EsgW.wHHw.Wpq.",
    "..EsTW.wHHw.Wpq.",
    "..EsTt.W..W.Tpq.",
    "..EsTTt.WW.tTpq.",
    "..EsAAaAAaAAapq.",
    "..EsaaAaaAaaApq.",
    "..EsBgggggggBpq.",
    "..EsBBtTTTTBBpq.",
    "..EEEEEEEEEEEE..",
    "................",
]

# cells left as "." inside the cover are timber
img = Image.new("RGBA", (16, 16))
for y, row in enumerate(ICON):
    assert len(row) == 16, (y, len(row))
    for x, ch in enumerate(row):
        c = P[ch]
        if ch == "." and 3 < x < 13 and 1 < y < 14:
            c = P["T"] if (x + y) % 5 else P["t"]
        img.putpixel((x, y), c)
img.save("src/main/resources/assets/createmillrace/textures/item/millwrights_handbook.png")
img.resize((256, 256), Image.NEAREST).save("build/millwrights_handbook_preview.png")
print("ok")
