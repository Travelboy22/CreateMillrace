"""Generates The Millwright's Handbook (a Patchouli book): book.json, categories, entries, the tutorial
advancements with their reward loot tables, the crafting recipe and the lang lines.

Run from the repo root:  python tools/gen_handbook.py 1.21.1     (or 1.20.1)
The two versions differ only in folder names and a few JSON formats.
"""
import json
import os
import sys

MC = sys.argv[1] if len(sys.argv) > 1 else "1.21.1"
OLD = MC == "1.20.1"
NS = "createmillrace"
BOOK = "millwrights_handbook"
K = f"book.{NS}.{BOOK}"
RES = "src/main/resources/"
BOOK_ASSETS = f"{RES}assets/{NS}/patchouli_books/{BOOK}/en_us/"
ADV_DIR = f"{RES}data/{NS}/" + ("advancements/" if OLD else "advancement/")
LOOT_DIR = f"{RES}data/{NS}/" + ("loot_tables/" if OLD else "loot_table/")
RECIPE_DIR = f"{RES}data/{NS}/" + ("recipes/" if OLD else "recipe/")

lang = {}


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", newline="\n", encoding="utf-8") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def icon(item):
    return {"item": item} if OLD else {"id": item}


# ---------------------------------------------------------------- book.json
w(f"{RES}data/{NS}/patchouli_books/{BOOK}/book.json", {
    "name": f"{K}.name",
    "landing_text": f"{K}.landing",
    "subtitle": f"{K}.subtitle",
    "use_resource_pack": True,
    "i18n": True,
    "dont_generate_book": False,  # True leaves Patchouli without a book item: the header then reads "Air"
    "creative_tab": f"{NS}:main",
    "model": f"{NS}:{BOOK}",
    "book_texture": "patchouli:textures/gui/book_brown.png",
    # millwright theme: brass nameplate and progress bar on timber brown, water-blue links, brass item names
    "nameplate_color": "E0B25A",
    "header_color": "4A2E17",
    "link_color": "2F6CB0",
    "link_hover_color": "5FA8E0",
    "progress_bar_color": "C9952C",
    "progress_bar_background": "5E3B1E",
    "macros": {"$(item)": "$(#8A5F14)"},
    "advancements_tab": f"{NS}:root",
    "show_progress": True,
    "version": 1,
})
lang[f"{K}.name"] = "The Millwright's Handbook"
lang[f"{K}.subtitle"] = "Create: Millrace"
lang[f"{K}.landing"] = ("Water wheels bigger than Create's own, and a bearing that turns any wheel you build into one."
                        "$(br2)New here? Read $(l)Getting Started$(), then work through the $(l)Tasks$().")

# ---------------------------------------------------------------- categories
CATEGORIES = [
    ("getting_started", "Getting Started", "What this mod does and how to begin.", f"{NS}:water_wheel_7x7"),
    ("tasks", "Tasks", "Small goals that walk you through the mod. Finishing one opens the next, and each gives a small reward.", "minecraft:writable_book"),
    ("big_wheels", "Big Water Wheels", "The 7x7, 9x9 and 11x11 wheels, and the water they need.", f"{NS}:water_wheel_11x11"),
    ("bearing", "Water Wheel Bearing", "Turn a wheel of your own design.", f"{NS}:water_wheel_bearing"),
    ("materials", "Materials", "Upgrade wheels and bearings for more power.", "create:brass_sheet"),
]
for n, (key, name, desc, ic) in enumerate(CATEGORIES):
    lang[f"{K}.category.{key}"] = name
    lang[f"{K}.category.{key}.desc"] = desc
    w(f"{BOOK_ASSETS}categories/{key}.json", {
        "name": f"{K}.category.{key}", "description": f"{K}.category.{key}.desc", "icon": ic, "sortnum": n})


def entry(cat, key, name, ic, sortnum, texts, crafting=(), advancement=None, spotlight=None):
    base = f"{K}.entry.{cat}.{key}"
    lang[base] = name
    pages = []
    if spotlight:
        lang[f"{base}.spotlight"] = texts[0]
        pages.append({"type": "patchouli:spotlight", "item": spotlight, "text": f"{base}.spotlight"})
        texts = texts[1:]
    for i, t in enumerate(texts, 1):
        lang[f"{base}.p{i}"] = t
        pages.append({"type": "patchouli:text", "text": f"{base}.p{i}"})
    for r in crafting:
        pages.append({"type": "patchouli:crafting", "recipe": r})
    e = {"name": base, "icon": ic, "category": f"{NS}:{cat}", "sortnum": sortnum, "pages": pages}
    if advancement:
        e["advancement"] = advancement
    w(f"{BOOK_ASSETS}entries/{cat}/{key}.json", e)


# ---------------------------------------------------------------- getting started
entry("getting_started", "welcome", "Welcome", f"{NS}:water_wheel_7x7", 0, [
    "Create: Millrace adds water wheels bigger than Create's own, and a bearing that turns any wheel you build into a water wheel.",
    "Every wheel here needs water in two places: $(l)under the wheel$(), and $(l)running down one of its sides$(). Water can't pass over the top of a wheel this size.",
    "Big wheels turn slowly but give a lot of stress capacity. Materials such as brass make any wheel stronger.",
], spotlight=f"{NS}:water_wheel_7x7")
entry("getting_started", "this_book", "This Book", "minecraft:book", 1, [
    "The $(l)Tasks$() category is a short course through the mod. Each task opens when you finish the one before it, and its last goal gives a small reward.",
    "Lost this book? Craft a new one from a book and any Millrace water wheel or the bearing. The wheel stays in the crafting grid.$(br2)Hover over a wheel or the bearing in your inventory and hold W to watch how it works.",
], crafting=[f"{NS}:{BOOK}"])

# ---------------------------------------------------------------- big wheels
entry("big_wheels", "sizes", "Three Sizes", f"{NS}:water_wheel_9x9", 0, [
    "Create counts its wheels with the ring of water around them: the small wheel is 3x3 and the Large Water Wheel is 5x5. Millrace adds the next three steps.",
    "$(l)7x7$(): 5x5 blocks of wheel, 2.7 RPM, 1,152 SU.$(br)$(l)9x9$(): 7x7 blocks of wheel, 2 RPM, 2,048 SU.$(br)$(l)11x11$(): 9x9 blocks of wheel, 1.6 RPM, 3,200 SU.$(br2)These are wood wheels; better materials give more.",
])
entry("big_wheels", "water", "Water", "minecraft:water_bucket", 1, [
    "Look at the ring of cells just outside the wheel. Two of its edges matter.$(br2)$(l)Under the wheel$(): at least half of the bottom edge must hold water. Source blocks and flowing water both count.",
    "$(l)Down one side$(): at least half of the left or right edge must hold moving water, such as a waterfall. Source blocks don't count here.$(br2)The wheel turns the way the falling water pushes it. Water down both sides cancels out and the wheel stops.",
    "Engineer's Goggles show how many cells are wet on each edge, and what the wheel is still missing.$(br2)Some packs turn on river mode: then water moving along under the wheel, such as a river, turns it without a waterfall.",
])
entry("big_wheels", "building", "Building One", f"{NS}:water_wheel_7x7", 2, [
    "A wheel only goes on a sideways axis. Place it where the whole square is clear; if it doesn't fit where you click, it tries one wheel-width further out.$(br2)Connect shafts to the centre on either face, like any Create generator.",
    "A good layout is a channel of water under the wheel and a waterfall down one side, fed by a source block above that side's top corner.",
], crafting=[f"{NS}:water_wheel_7x7", f"{NS}:water_wheel_9x9", f"{NS}:water_wheel_11x11"])

# ---------------------------------------------------------------- bearing
entry("bearing", "building", "Building a Wheel", f"{NS}:water_wheel_bearing", 0, [
    "Build your own water wheel from any blocks and turn it on this bearing. The whole build turns, centre block included, the same way a windmill bearing turns its sails.",
    "Place the bearing facing where the wheel will be. Build the wheel in front of it, then right-click the bearing with an empty hand. Right-click again to take the wheel apart.$(br2)In the front layer, touching blocks join the wheel without glue. Deeper layers need Super Glue or chassis.",
], crafting=[f"{NS}:water_wheel_bearing"])
entry("bearing", "shape", "Shape Rules", "minecraft:compass", 1, [
    "A wheel's size is a circle: its farthest block from the axle, in a straight line. A square's corners count, so a square wheel measures as the bigger circle around it. Build round.$(br2)Wheels five blocks across or bigger follow two rules.",
    # "%%" is a single percent sign: lang lines are format strings
    "$(l)Outer edge$(): at least 70%% of the way round, the wheel must reach its full size. A rim, a ring of paddles or a disc pass; a star of spokes or a square don't.$(br2)$(l)Spokes$(): the rim needs 3 spokes from hub to rim, plus one for every 4 blocks of size. A solid disc always passes.",
    "A wheel that breaks a rule still assembles, but it doesn't turn.$(br2)Goggles on the bearing show how much of the edge is filled, how many spokes it has, and which rule it breaks.",
])
entry("bearing", "power", "Water and Power", "minecraft:water_bucket", 2, [
    "If the wheel reaches N blocks from the axle, it needs water in the ring N+1 blocks out, by the same rule as the big wheels.$(br2)Once it turns, the water may also run into its outer edge: 1 block, 2 from 13 across, 3 from 25 across. It falls straight through the turning blocks.",
    "Add that water after the wheel turns. Before then its blocks are solid, and a waterfall would land on them and spread.$(br2)A thicker wheel needs water across every layer: feed the waterfall from a trough along the top of the side.",
    "It gives three quarters of a big wheel of the same size, plus half again for each extra layer of depth, up to three layers.$(br2)Goggles on the bearing show the wheel's size, its water and its shape.",
])

# ---------------------------------------------------------------- materials
entry("materials", "upgrading", "Upgrading", "create:brass_sheet", 0, [
    "Right-click a wheel or a bearing with a material to upgrade it. Big wheels take 2, 3 or 4 times the listed amount (7x7, 9x9, 11x11).$(br2)A big wheel takes on the material's look: a brass wheel gets brass paddles and rims.",
    "$(l)Wood$(): any planks, x1. Changes the wheel's wood.$(br)$(l)Andesite$(): 4 Alloy, x1.5.$(br)$(l)Copper$(): 4 Copper Sheets, x2.$(br)$(l)Brass$(): 4 Brass Sheets, x3.$(br)$(l)Industrial Iron$(): 1 Block of Industrial Iron, x4.",
])
entry("materials", "pack_makers", "For Pack Makers", "minecraft:knowledge_book", 1, [
    "Materials, recipes and the fluids that drive wheels are all data files, so a datapack can change them or add new ones.$(br2)Materials live in data/<namespace>/millrace/wheel_materials. A material can also be switched off.",
    "Speeds, stress, upgrade costs, the spin rule, the bearing's limits and the shape rules are in the server config. Every one of them can also be set from data/<namespace>/millrace/settings, so a datapack can change them too.",
    "With KubeJS, server scripts can change settings and add materials through Millrace, and listen to MillraceEvents: wheelOutput, materialApplied and wheelShape. The mod's README lists every option.",
])

# ---------------------------------------------------------------- tasks (gated, with advancement rewards)
ADV = {
    "wheel_built": ("Wheelwright", "Place a big water wheel", f"{NS}:water_wheel_7x7"),
    "wheel_turning": ("Running Water", "Get a big water wheel turning", "minecraft:water_bucket"),
    "big_wheel_turning": ("Bigger Is Better", "Get a 9x9 or 11x11 wheel turning", f"{NS}:water_wheel_11x11"),
    "material_upgraded": ("Stronger Stuff", "Upgrade a wheel or bearing with a better material", "create:brass_sheet"),
    "bearing_assembled": ("Custom Build", "Assemble a wheel on a Water Wheel Bearing", f"{NS}:water_wheel_bearing"),
    "bearing_turning": ("Homemade Power", "Get a bearing wheel turning", "create:shaft"),
}
FIRST_DONE = f"{NS}:tutorials/first_wheel/wheel_turning"
TASKS = [
    ("first_wheel", "First Turn", f"{NS}:water_wheel_7x7", None, ["wheel_built", "wheel_turning"],
     [("minecraft:spruce_planks", 16), ("create:large_water_wheel", 2)],
     ["Build a 7x7 water wheel and get it turning.$(br2)Place the wheel, make a channel of water under it, and pour a waterfall down one side.",
      "$(l)Goals$(): place a big wheel, then get it turning.$(br2)$(l)Reward$(): 16 Spruce Planks and 2 Large Water Wheels.$(br2)Finishing this task opens the others."]),
    ("going_bigger", "Going Bigger", f"{NS}:water_wheel_11x11", FIRST_DONE, ["big_wheel_turning"],
     [("create:andesite_alloy", 16)],
     ["Get a 9x9 or 11x11 wheel turning.$(br2)Bigger wheels need a longer channel and a taller waterfall, but give far more power.",
      "$(l)Goal$(): get a 9x9 or 11x11 wheel turning.$(br2)$(l)Reward$(): 16 Andesite Alloy."]),
    ("stronger_stuff", "Stronger Stuff", "create:brass_sheet", FIRST_DONE, ["material_upgraded"],
     [("create:brass_sheet", 8)],
     ["Upgrade a wheel or a bearing to a better material.$(br2)Andesite Alloy is the easiest start. Each step up multiplies the stress the wheel gives.",
      "$(l)Goal$(): use any material other than wood on a wheel or bearing.$(br2)$(l)Reward$(): 8 Brass Sheets."]),
    ("own_wheel", "A Wheel of Your Own", f"{NS}:water_wheel_bearing", FIRST_DONE, ["bearing_assembled", "bearing_turning"],
     [("create:super_glue", 1), ("minecraft:stripped_spruce_log", 16)],
     ["Build a wheel on a Water Wheel Bearing and get it turning.$(br2)A round wheel of planks, five blocks across, is a good first build. The water ring is one block outside the wheel.",
      "$(l)Goals$(): assemble a bearing wheel, then get it turning.$(br2)$(l)Reward$(): Super Glue and 16 Stripped Spruce Logs."]),
]
for n, (key, name, ic, gate, goals, rewards, texts) in enumerate(TASKS):
    entry("tasks", key, name, ic, n, texts, advancement=gate)
    parent = f"{NS}:root"
    for i, g in enumerate(goals):
        title, desc, gic = ADV[g]
        lang[f"advancements.{NS}.{g}.title"] = title
        lang[f"advancements.{NS}.{g}.description"] = desc
        adv = {"parent": parent, "display": {"icon": icon(gic),
               "title": {"translate": f"advancements.{NS}.{g}.title"},
               "description": {"translate": f"advancements.{NS}.{g}.description"},
               "frame": "goal" if i == len(goals) - 1 else "task", "show_toast": True, "announce_to_chat": False},
               "criteria": {"event": {"trigger": f"{NS}:millrace", "conditions": {"event": g}}}}
        if i == len(goals) - 1:
            adv["rewards"] = {"loot": [f"{NS}:tutorials/{key}"]}
            w(f"{LOOT_DIR}tutorials/{key}.json", {"type": "minecraft:advancement_reward", "pools": [
                {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item,
                                          "functions": [{"function": "minecraft:set_count", "count": count}]}]}
                for item, count in rewards]})
        w(f"{ADV_DIR}tutorials/{key}/{g}.json", adv)
        parent = f"{NS}:tutorials/{key}/{g}"

items_pred = {"items": [f"#{NS}:guide_catalysts"]} if OLD else {"items": f"#{NS}:guide_catalysts"}
if OLD:
    items_pred = {"tag": f"{NS}:guide_catalysts"}
w(f"{ADV_DIR}root.json", {"display": {"icon": icon(f"{NS}:water_wheel_7x7"),
      "title": {"translate": f"advancements.{NS}.root.title"},
      "description": {"translate": f"advancements.{NS}.root.description"},
      "background": "minecraft:textures/block/spruce_planks.png", "show_toast": False, "announce_to_chat": False},
      "criteria": {"wheel": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [items_pred]}}}})
lang[f"advancements.{NS}.root.title"] = "Create: Millrace"
lang[f"advancements.{NS}.root.description"] = "Get a big water wheel or a Water Wheel Bearing"

# ---------------------------------------------------------------- recipe
w(f"{RECIPE_DIR}{BOOK}.json", {"type": f"{NS}:crafting_shapeless_keep_catalyst", "category": "misc",
   "ingredients": [{"item": "minecraft:book"}, {"tag": f"{NS}:guide_catalysts"}],
   "catalyst": {"tag": f"{NS}:guide_catalysts"}, "book": f"{NS}:{BOOK}"})

# ---------------------------------------------------------------- lang
p = f"{RES}assets/{NS}/lang/en_us.json"
old = json.load(open(p, encoding="utf-8"))
old = {k: v for k, v in old.items() if not (k.startswith("info_book.") or k.startswith(f"gui.{NS}.rewards")
                                           or k == f"item.{NS}.{BOOK}" or k.startswith(f"advancements.{NS}.")
                                           or k.startswith(f"{K}."))}
old.update(lang)
with open(p, "w", newline="\n", encoding="utf-8") as f:
    json.dump(old, f, indent=2, ensure_ascii=False)
    f.write("\n")

bad = [k for k, v in lang.items() if any(c in v for c in "–—") or any(ord(c) > 127 for c in v)]
print("ok", MC, "| lines with dashes or non-ASCII:", bad)
