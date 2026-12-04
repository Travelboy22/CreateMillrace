"""Makes the Water Wheel Bearing's side texture from Create's windmill bearing side (Create is MIT licensed):
the badge becomes a blue water badge and the light band becomes spruce wood, to match the wooden top.

Usage: python tools/gen_bearing_texture.py <path to create/textures/block/windmill_bearing_side.png>
"""
import sys
from PIL import Image

src = Image.open(sys.argv[1]).convert("RGBA")
im = src.copy()

badge = [
    ["9cd0f0", "9cd0f0", "6fb0e0", "4a8cc8"],
    ["6fb0e0", "2a5f9e", "1f4a80", "4a8cc8"],
    ["6fb0e0", "1f4a80", "2a5f9e", "3a78b4"],
    ["4a8cc8", "3a78b4", "3a78b4", "2a5f9e"],
]
for dy, row in enumerate(badge):
    for dx, c in enumerate(row):
        im.putpixel((6 + dx, 8 + dy), tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,))

# spruce band (rows 4-5): keep the shading, swap the colour
spruce = [(0x3b, 0x28, 0x15), (0x5a, 0x40, 0x24), (0x73, 0x55, 0x32), (0x8a, 0x68, 0x3e), (0x9e, 0x7b, 0x4d)]
for y in (4, 5):
    for x in range(16):
        r, g, b, a = src.getpixel((x, y))
        lum = (r + g + b) / 3
        idx = min(len(spruce) - 1, max(0, int((lum - 0x48) / (0xb0 - 0x48) * len(spruce))))
        im.putpixel((x, y), spruce[idx] + (a,))

im.save("src/main/resources/assets/createmillrace/textures/block/water_wheel_bearing_side.png")
print("ok")
