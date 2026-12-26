"""BATCH=batch3、batch4 各跑一遍 python3 tools/build.py --json 之后，跑 python3 tools/emit3.py <树的资源目录>：
把第三、四批的构件、陈设和陷坑机关写进资源。只写自己的文件，标签和语言是并进去的，可重复跑。"""
import json, pathlib, sys
from emitkit import Emit, FACE, NS, ap, prop, rd, w
N = json.loads((pathlib.Path(__file__).resolve().parent / "names3.json").read_text()); E = Emit(sys.argv[1], "batch3", "batch4"); A = E.A

# ---------- 构件 ----------
for id in ("palace_wall", "palace_wall_foot", "terrace_edge", "terrace_corner", "terrace_inner_corner", "terrace_spout", "terrace_steps", "terrace_ramp", "shop_counter_corner", "sharp_stakes"): E.turned(id, [({}, id)]); E.item(id, [id])
def two(id, key, on, off, icon): E.turned(id, [({key: "true"}, on), ({key: "false"}, off)]); E.item(id, [icon])
two("cloth_curtain", "open", "cloth_curtain_drawn", "cloth_curtain", "cloth_curtain"); two("paper_window", "lit", "paper_window_lit", "paper_window", "paper_window")
for id in ("candle_stand", "oil_lamp", "stone_lamp"): two(id, "lit", id, id + "_out", id)
two("plum_stake", "end", "plum_stake_top", "plum_stake", "plum_stake_top")
# 架子床：整件画在床脚那格；模型朝北时床头在东，所以朝向东对应不转
w(A / "blockstates/canopy_bed.json", {"multipart": [{"when": {"facing": f, "part": "foot"}, "apply": ap(m, y - 90)} for m in E.model("canopy_bed") for f, y in FACE.items()]}); E.item("canopy_bed", ["canopy_bed"])
# 虚掩草皮：枝架上盖一层原版草方块的顶面，颜色跟群系走
E.turned("false_turf", [({}, "false_turf")]); E.item("false_turf", ["false_turf"]); p = A / "models/block/false_turf.json"; m = rd(p)
m["textures"] |= {"grass": "minecraft:block/grass_block_top", "soil": "minecraft:block/dirt", "particle": "minecraft:block/grass_block_top"}
g = lambda uv, **k: {"uv": uv, "texture": "#grass", "tintindex": 0, **k}
m["elements"].insert(0, {"from": [0, 14, 0], "to": [16, 16, 16], "faces": {"up": g([0, 0, 16, 16], cullface="up"), "down": {"uv": [0, 0, 16, 16], "texture": "#soil"}, **{s: g([0, 0, 16, 2], cullface=s) for s in FACE}}})
w(p, m); p = A / "items/false_turf.json"; i = rd(p); i["model"]["tints"] = [{"type": "minecraft:grass", "downfall": 1.0, "temperature": .5}]; w(p, i)

# ---------- 陈设 ----------
UP = [[0, 0, 0], [0, 1, 0]]; WIDE = [[0, 0, 0], [1, 0, 0]]; FOUR = [[0, 0, 0], [1, 0, 0], [0, 1, 0], [1, 1, 0]]; NONE = [[]]
scroll = lambda: prop("CLOTH", [[.6, 0, 14.5, 15.4, 16, 16]], [[.6, 0, 14.5, 15.4, 15, 16]], parts=UP, collision=[[], []])
PROPS = {
    "door_knocker": prop("METAL", [[3.5, 1, 12.6, 12.5, 15, 16]], collision=NONE, sound="minecraft:item.shield.block", pitch=.7),
    "luohan_bed": prop("WOOD", [[.4, 0, 1, 16, 8.8, 15], [.4, 8.8, 13.5, 16, 16, 15.2]], [[0, 0, 1, 15.6, 8.8, 15], [0, 8.8, 13.5, 15.6, 16, 15.2]], parts=WIDE, seat=[8.8, 6]),
    "seat_screen": prop("WOOD", [[1, 0, 5, 16, 16, 11]], [[0, 0, 5, 15, 16, 11]], [[1, 0, 7, 16, 15.6, 9]], [[0, 0, 7, 15, 15.6, 9]], parts=FOUR),
    "robe_rack": prop("WOOD", [[.8, 0, 4, 15.2, 16, 12]], [[0, 0, 5.8, 16, 12.4, 9.8]], parts=UP, collision=[[[.8, 0, 5.8, 15.2, 16, 9.8]], [[.8, 0, 5.8, 15.2, 12, 9.8]]]),
    "dressing_table": prop("WOOD", [[.4, 0, 2, 15.6, 12.4, 14.6], [3.6, 12.4, 9, 12.4, 21.6, 13]]),
    "pawn_counter": prop("WOOD", [[0, 0, 3, 16, 16, 14]], [[0, 0, 2, 16, 3.6, 14.6], [0, 3.6, 7, 16, 16, 9.6]], parts=UP),
    "offering_table": prop("WOOD", [[.2, 0, 2, 16, 15.6, 14]], [[0, 0, 2, 15.8, 15.6, 14]], parts=WIDE),
    "water_vat": prop("CERAMIC", [[1, 0, 1, 15, 14.6, 15]]), "rice_jar": prop("CERAMIC", [[2, 0, 2, 14, 13, 14]]), "grain_bin": prop("CLOTH", [[.5, 0, .5, 15.5, 16.8, 15.5]]),
    "woven_basket": prop("WOOD", [[2.2, 0, 2.2, 13.8, 9.2, 13.8]]), "rush_cushion": prop("CLOTH", [[1.3, 0, 1.3, 14.7, 4.5, 14.7]], seat=[4.5, 8]),
    "tea_set": prop("CERAMIC", [[1.6, 0, 3, 14.4, 6, 13]], collision=NONE, handheld=True), "wine_set": prop("METAL", [[2, 0, 2.2, 14, 7.2, 13]], collision=NONE, handheld=True),
    "writing_set": prop("CLOTH", [[.6, 0, .4, 15, 2.2, 15.4]], collision=NONE, handheld=True), "steamer_stack": prop("WOOD", [[1.8, 0, 1.8, 14.2, 13.4, 14.2]]), "cutting_board": prop("WOOD", [[2, 0, 2.4, 14, 4, 14.4]], collision=NONE, handheld=True),
    "hanging_scroll_landscape": scroll(), "hanging_scroll_blossom": scroll(), "hanging_scroll_blank": scroll(),
    "stone_barbell": prop("STONE", [[.5, 0, 2, 5.5, 12, 14], [5.5, 5, 7, 16, 7, 9]], [[10.5, 0, 2, 15.5, 12, 14], [0, 5, 7, 10.5, 7, 9]], parts=WIDE),
    "sand_bag": prop("CLOTH", [[3.5, 0, 3.5, 12.5, 16, 12.5]], [[5, 0, 5, 11, 4, 11], [6.6, 4, 6.6, 9.4, 16, 9.4]], parts=UP, sound="minecraft:entity.player.attack.strong", pitch=.7),
    "merit_box": prop("WOOD", [[1.4, 0, 3, 14.6, 13, 13]]), "feed_trough": prop("WOOD", [[.2, 0, 2.8, 16, 11.6, 13.2]], [[0, 0, 2.8, 15.8, 11.6, 13.2]], parts=WIDE),
    "millstone": prop("STONE", [[0, 0, 0, 16, 8, 16], [2.8, 8, 2.8, 13.2, 14.4, 13.2]], sound="minecraft:block.grindstone.use", pitch=.6),
    "drying_pole": prop("WOOD", [[.6, 0, 2, 2, 16, 14], [2, 9, 6.7, 16, 16, 9.5]], [[14, 0, 2, 15.4, 16, 14], [0, 9, 6.7, 14, 16, 9.5]], [[0, 0, 6.7, 16, 7.6, 9.5]], [[0, 0, 6.7, 16, 7.6, 9.5]], parts=FOUR, collision=[[[.6, 0, 6, 2, 16, 10]], [[14, 0, 6, 15.4, 16, 10]], [], []]),
    "winnowing_tray": prop("WOOD", [[0, 0, 0, 16, 9, 16]]), "hay_stack": prop("CLOTH", [[-2.5, 0, -2.5, 18.5, 15, 18.5]], [[0, 0, 0, 16, 5, 16], [3, 5, 3, 13, 12, 13]], parts=UP), "firewood_pile": prop("WOOD", [[0, 0, .4, 16, 15, 15.6]])}
assert set(PROPS) == set(N["props"]); E.props("household_more", PROPS); E.textures()

# ---------- 掉落、配方、标签、语言 ----------
PARTS = list(N["parts"]); ALL = PARTS + list(PROPS)
for id in ALL: E.loot(id, {"part": "head"} if id == "canopy_bed" else None)
for id, n in (("terrace_edge", 1), ("terrace_corner", 1), ("terrace_inner_corner", 1), ("terrace_spout", 1), ("terrace_steps", 1), ("terrace_ramp", 1)): E.cut(id, "minecraft:quartz_block", n)
for id in ("stone_lamp", "millstone"): E.cut(id, "minecraft:stone")
K = {"P": "#minecraft:planks", "S": "minecraft:stick", "L": "#minecraft:logs", "O": "minecraft:paper", "B": "minecraft:bamboo", "T": "minecraft:string", "G": "minecraft:gold_nugget", "K": "minecraft:stone_bricks", "I": "minecraft:iron_ingot", "N": "minecraft:iron_nugget", "C": "minecraft:candle",
     "Y": "minecraft:copper_ingot", "W": "minecraft:red_wool", "J": "minecraft:blue_wool", "Q": "minecraft:quartz_block", "R": "minecraft:red_dye", "D": "minecraft:black_dye", "g": "minecraft:green_dye", "b": "minecraft:brown_dye", "E": "minecraft:wheat", "H": "minecraft:hay_block", "U": "minecraft:leather", "A": "#minecraft:sand", "V": "minecraft:clay_ball", "X": "minecraft:chest", "M": "minecraft:water_bucket",
     "Z": "minecraft:red_terracotta", "F": "minecraft:feather", "t": "minecraft:short_grass", "d": "minecraft:dirt", "s": "minecraft:stone", "a": "minecraft:apple", "f": "minecraft:flint", "1": f"{NS}:shop_counter", "2": "#minecraft:beds", "w": "minecraft:white_wool", "h": f"{NS}:hanging_scroll_blank"}
SHAPED = {"palace_wall": (8, "ZZZ", "ZRZ", "ZZZ"), "palace_wall_foot": (6, "ZZZ", "KKK", "KKK"), "cloth_curtain": (2, "SSS", "JJJ", "T T"), "paper_window": (2, "SSS", "OCO", "SSS"), "candle_stand": (1, "CCC", " N ", " I "), "oil_lamp": (2, " T ", "V V", " V "),
    "shop_counter_corner": (1, "1", "1"), "canopy_bed": (1, "PPP", "S2S", "PWP"), "plum_stake": (3, "T", "L", "L"), "sharp_stakes": (2, "S S", "LfL"), "false_turf": (4, "ttt", "dSd", "SSS"),
    "door_knocker": (2, "GYG", " Y "), "luohan_bed": (1, "P P", "PWP", "S S"), "seat_screen": (1, "SOS", "SDS", "PPP"), "robe_rack": (1, "SSS", "SJS", "P P"), "dressing_table": (1, " Y ", "PPP", "SXS"), "pawn_counter": (1, "NNN", "PPP", "LLL"), "offering_table": (1, "CYC", "PWP", "S S"),
    "water_vat": (1, "VMV", "VVV"), "rice_jar": (1, " P ", "V V", "VVV"), "grain_bin": (1, "EEE", "BTB", "BBB"), "woven_basket": (2, "B B", "BaB", "BBB"), "rush_cushion": (2, "EE", "TT"), "tea_set": (1, "VVV", "PPP"), "wine_set": (1, "I I", "NVN"), "writing_set": (1, "FD", "OO"), "steamer_stack": (1, "BBB", "S S", "BBB"),
    "cutting_board": (1, "I ", "PP"), "hanging_scroll_blank": (1, "SJS", " O ", "SJS"), "hanging_scroll_landscape": (1, "Dg", "h "), "hanging_scroll_blossom": (1, "Db", "hR"), "stone_barbell": (1, "sSs",), "sand_bag": (1, "T", "U", "A"), "merit_box": (1, "PRP", "PXP", "PGP"), "feed_trough": (1, "PEP", "PPP", "S S"),
    "drying_pole": (1, "BBB", "JTW", "B B"), "winnowing_tray": (1, "EEE", "BBB", "S S"), "hay_stack": (2, " S ", "HHH"), "firewood_pile": (2, "TLT", "LLL")}
for id, (n, *rows) in SHAPED.items(): E.shaped(id, K, n, rows, id in PARTS)
assert all((E.DT / f"recipe/{i}.json").exists() for i in ALL)
by = lambda *m: [i for i, p in PROPS.items() if p["material"] in m]
E.tag("block/mineable/pickaxe.json", ["palace_wall", "palace_wall_foot", "candle_stand", "stone_lamp"] + [i for i in PARTS if i.startswith("terrace_")] + by("STONE", "METAL"))
E.tag("block/mineable/axe.json", ["paper_window", "shop_counter_corner", "canopy_bed", "plum_stake", "sharp_stakes"] + by("WOOD")); E.tag("block/mineable/shovel.json", ["false_turf"]); E.tag("block/beds.json", ["canopy_bed"]); E.tag("item/beds.json", ["canopy_bed"])
E.lang(NS, N["parts"]); E.lang(f"{NS}_household", N["props"])
print(len(PARTS), "种构件和机关", len(PROPS), "件陈设")
