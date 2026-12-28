"""BATCH=batch2 python3 tools/build.py --json 之后跑 python3 tools/emit2.py <树的资源目录>：
把第二批构件、陈设和黄琉璃瓦写进资源。只写自己的文件，标签和语言是并进去的，可重复跑。
黄琉璃瓦不另出模型：子模型引用灰瓦的，只换贴图；所以要在灰瓦写好以后跑。"""
import json, math, pathlib, re, sys
import numpy as np
from PIL import Image
import glaze
from emitkit import Emit, FACE, NS, ap, rd, w
HERE = pathlib.Path(__file__).resolve().parent; N = json.loads((HERE / "names2.json").read_text())
E = Emit(sys.argv[1], "batch2"); R, A, DT = E.R, E.A, E.DT; model, variants, turned, item, cut, tag, lang = E.model, E.variants, E.turned, E.item, E.cut, E.tag, E.lang

for id in ("stone_railing", "beam_brace", "palisade", "palisade_top"): turned(id, [({}, id)]); item(id, [id])
turned("bamboo_blind", [({"open": "false"}, "bamboo_blind"), ({"open": "true"}, "bamboo_blind_rolled")]); item("bamboo_blind", ["bamboo_blind"])
turned("smelter_mouth", [({"lit": "true"}, "smelter_mouth"), ({"lit": "false"}, "smelter_mouth_cold")]); item("smelter_mouth", ["smelter_mouth"])
HANG = [f"hanging_{a}_{b}" for a in ("rope", "silk") for b in ("red", "plain")]
for id in HANG: turned(id, [({"end": "false"}, id), ({"end": "true"}, id + "_end")]); item(id, [id + "_end"])
w(A / "blockstates/stone_railing_post.json", {"multipart": [{"apply": ap(model("stone_railing_post")[0])}] + [{"when": {f: "true"}, "apply": ap(model("stone_railing_post_side")[0], y)} for f, y in FACE.items()]}); item("stone_railing_post", ["stone_railing_post"])
# 门板贴北沿，原版的门关着时贴在朝向的背面
variants("lattice_door", [({"facing": f, "half": h, "hinge": g, "open": o}, f"lattice_door__{i}", y + 180 + ({"left": 90, "right": 270}[g] if o == "true" else 0))
                          for f, y in FACE.items() for i, h in enumerate(("lower", "upper")) for g in ("left", "right") for o in ("false", "true")]); item("lattice_door", ["lattice_door__0", "lattice_door__1"])

# ---------- 摆件表 ----------
def ring():
    """月洞门九格的碰撞：每两像素一层，圆洞以外算墙。"""
    parts = [[x, y, 0] for y in range(3) for x in (0, -1, 1)]; shapes = []
    for px, py, _ in parts:
        cell = []
        for y in range(0, 16, 2):
            dy = min(abs(16*py + v - 22) for v in (y, y + 2)); e = math.sqrt(max(0, 17.4**2 - dy**2)); a, b = 8 - e - 16*px, 8 + e - 16*px
            for lo, hi in ([(0, 16)] if e < 4 else [(0, min(16, a)), (max(0, b), 16)]):
                if hi - lo > .05:
                    if cell and [cell[-1][0], cell[-1][3]] == [round(lo, 1), round(hi, 1)] and cell[-1][4] == y: cell[-1][4] = y + 2
                    else: cell.append([round(lo, 1), y, 3.5, round(hi, 1), y + 2, 12.5])
        shapes.append(cell)
    return parts, shapes
def prop(mat, *cells, sound="", pitch=1.0, parts=None, outline=None):
    return {"material": mat, "parts": parts or [[0, 0, 0]], "outline": outline or list(cells), "collision": list(cells), "heads": False, "sound": sound, "pitch": pitch, "icon": True}
gp, gs = ring(); UP = [[0, 0, 0], [0, 1, 0]]; SHELF = ([[0, 0, 3, 16, 16, 13]], [[0, 0, 2.6, 16, 12.2, 13]])
PROPS = {"moon_gate": prop("STONE", *gs, parts=gp, outline=[c or [[0, 0, 3.5, 16, 16, 12.5]] for c in gs]) | {"walk": [gp.index([0, 0, 0]), gp.index([0, 1, 0])]},
    "salt_sack": prop("CLOTH", [[1, 0, 3, 15, 7, 13]]), "salt_sack_stack": prop("CLOTH", [[.5, 0, .5, 15.5, 6, 15.5], [2, 6, 4.2, 14.5, 12, 12.2]]),
    "hemp_sack": prop("CLOTH", [[1.7, 0, 1.7, 14.3, 8.6, 14.3], [4.5, 8.6, 4.5, 11.5, 15.4, 11.5]]), "hemp_sack_stack": prop("CLOTH", [[.5, 0, .5, 15.5, 6, 15.5], [2, 6, 4.2, 14.5, 12, 12.2]]),
    "box_bellows": prop("WOOD", [[0, 0, 2.7, 16, 13.2, 13.3]], sound="minecraft:entity.horse.breathe", pitch=.6),
    "drum_door_stone": prop("STONE", [[3, 0, 0, 13, 6.6, 16], [4, 6.6, 2, 12, 20.4, 14], [6, 20.4, 4, 10, 24.8, 11]]),
    "folding_screen": prop("WOOD", [[0, 0, 6, 16, 16, 10]], [[0, 0, 6, 16, 12, 10]], parts=UP), "long_table": prop("WOOD", [[.2, 0, 3, 16, 15.4, 13]], [[0, 0, 3, 15.8, 15.4, 13]], parts=[[0, 0, 0], [1, 0, 0]]),
    "scroll_shelf": prop("WOOD", *SHELF, parts=UP), "curio_shelf": prop("WOOD", *SHELF, parts=UP), "medicine_cabinet": prop("WOOD", [[0, 0, 3, 16, 16, 16]]), "shop_counter": prop("WOOD", [[0, 0, 0, 16, 16, 16]])}
assert set(PROPS) == set(N["props"])
w(DT / "prop/household.json", PROPS)
for id, p in PROPS.items():
    if id == "moon_gate":
        w(A / f"blockstates/{id}.json", {"multipart": [{"when": {"facing": f, "part": str(gp.index([0, i, 0]))}, "apply": ap(m, y)} for i in (0, 1) for m in model(f"{id}__{i}") for f, y in FACE.items()]}); item(id, [f"{id}__0", f"{id}__1"]); continue
    if len(p["parts"]) == 1: turned(id, [({}, id)])
    else: w(A / f"blockstates/{id}.json", {"multipart": [{"when": {"facing": f, "part": "0"}, "apply": ap(m, y)} for m in model(id) for f, y in FACE.items()]})
    item(id, [id])
E.textures()

# ---------- 黄琉璃瓦 ----------
GL = [f"glazed_{i}" for i in N["glazed"]]; tex = set()
for id in N["glazed"]:
    names = set()
    def swap(o):                         # 把引用的模型名都加上 glazed_
        s = json.dumps(o); names.update(re.findall(rf"{NS}:block/([a-z0-9_]+)", s)); return json.loads(re.sub(rf"{NS}:(block|item)/", rf"{NS}:\1/glazed_", s))
    w(A / f"blockstates/glazed_{id}.json", swap(rd(A / f"blockstates/{id}.json")))
    it = rd(A / f"items/{id}.json"); w(A / f"items/glazed_{id}.json", swap(it))
    for m in re.findall(rf"{NS}:item/([a-z0-9_]+)", json.dumps(it)): w(A / f"models/item/glazed_{m}.json", swap(rd(A / f"models/item/{m}.json")))
    for m in names:
        t = {k: v for k, v in rd(A / f"models/block/{m}.json")["textures"].items() if not v.endswith("roof_underlay")}; tex.update(t.values())
        w(A / f"models/block/glazed_{m}.json", {"parent": f"{NS}:block/{m}", "textures": {k: v.replace("block/", "block/glazed_") for k, v in t.items()}})
for t in tex:
    t = t.split("/")[-1]; Image.fromarray(glaze.recolor(np.asarray(Image.open(A / f"textures/block/{t}.png").convert("RGB")))).save(A / f"textures/block/glazed_{t}.png")

# ---------- 掉落、配方、标签、语言 ----------
PARTS = list(N["parts"]); ALL = PARTS + list(PROPS) + GL
for id in ALL: E.loot(id, {"half": "lower"} if id == "lattice_door" else None)
for id in GL: cut(id, "minecraft:yellow_glazed_terracotta")
for id, src in (("stone_railing", "minecraft:smooth_quartz"), ("stone_railing_post", "minecraft:smooth_quartz"), ("drum_door_stone", "minecraft:stone")): cut(id, src)
K = {"P": "#minecraft:planks", "S": "minecraft:stick", "L": "#minecraft:logs", "O": "minecraft:paper", "B": "minecraft:bamboo", "T": "minecraft:string", "R": "minecraft:red_dye", "G": "minecraft:gold_nugget", "K": "minecraft:bricks", "C": "minecraft:campfire",
     "W": "minecraft:red_wool", "H": "minecraft:white_wool", "Q": "minecraft:white_concrete", "D": "minecraft:deepslate_tiles", "E": "minecraft:wheat", "A": "minecraft:sugar", "U": "minecraft:leather", "I": "minecraft:iron_ingot", "N": "minecraft:book",
     "F": "minecraft:flower_pot", "X": "minecraft:chest", "1": f"{NS}:salt_sack", "2": f"{NS}:hemp_sack"}
SHAPED = {"lattice_door": (3, "OSO", "SPS", "PPP"), "bamboo_blind": (2, "SSS", "BTB", "BTB"), "beam_brace": (4, "PPG", "PG ", "G  "), "palisade": (6, "LLL", "TTT", "LLL"), "palisade_top": (6, "S S", "LLL", "TTT"),
  "smelter_mouth": (1, "KKK", "KCK", "KKK"), "hanging_rope_red": (6, "TR", "T ", "T "), "hanging_rope_plain": (6, "S", "T", "T"), "hanging_silk_red": (6, "W", "W", "T"), "hanging_silk_plain": (6, "H", "H", "T"),
  "moon_gate": (1, "QDQ", "D D", "QDQ"), "salt_sack": (1, "TOT", "AAA", "TTT"), "hemp_sack": (1, " T ", "TET", "TTT"), "salt_sack_stack": (1, " 1 ", "1 1"), "hemp_sack_stack": (1, " 2 ", "2 2"), "box_bellows": (1, "PPP", "SUI", "PPP"),
  "folding_screen": (1, "SSS", "OOO", "PPP"), "long_table": (1, "PPP", "PSP", "S S"), "scroll_shelf": (1, "PPP", "NON", "PPP"), "curio_shelf": (1, "PPP", "F F", "PPP"), "medicine_cabinet": (1, "PPP", "XGX", "PPP"), "shop_counter": (2, "PPP", "LLL")}
for id, (n, *rows) in SHAPED.items():
    E.shaped(id, K, n, rows, id in PARTS)
assert all((DT / f"recipe/{i}.json").exists() for i in ALL)
STONE = GL + ["stone_railing", "stone_railing_post", "smelter_mouth"] + [i for i, p in PROPS.items() if p["material"] == "STONE"]
WOOD = ["lattice_door", "bamboo_blind", "beam_brace", "palisade", "palisade_top"] + [i for i, p in PROPS.items() if p["material"] == "WOOD"]
tag("block/mineable/pickaxe.json", STONE); tag("block/mineable/axe.json", WOOD)
tag("block/wooden_doors.json", ["lattice_door"]); tag("item/wooden_doors.json", ["lattice_door"]); tag("block/climbable.json", HANG[:2])
lang(NS, N["parts"]); lang(NS, N["glazed"], "glazed_"); lang(f"{NS}_household", N["props"])
print(len(PARTS), "种构件", len(PROPS), "件陈设", len(GL), "种黄琉璃瓦")
