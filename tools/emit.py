"""python3 tools/emit.py <空的资源目录> <状态表.json>：先跑过 build.py，再把 batch1 的模型、贴图、方块状态、物品模型、中英文写成模组资源；左右成对的并成 side 属性。"""
import json, pathlib, shutil, sys
import numpy as np
import view, underlay, even_dragon
R, T = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2]); HERE = pathlib.Path(__file__).resolve().parent; D = HERE.parent / "build/decor-models/batch1"
NS = "meridian_decor"; A = R / "assets" / NS; names = json.loads((HERE / "names.json").read_text()); table = {}; zh, en = {}, {}
def w(p, o): p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, ensure_ascii=False, indent=2) + "\n")
FACE = {"north": 0, "east": 90, "south": 180, "west": 270}
LOW = {"long_bench": .55, "square_stool": .55, "leaning_bench_rail": 1.15, "wine_jar": .9, "wine_jar_sealed": .9}
assert not (R / f"data/{NS}/prop").exists(), "这棵树里有别家的摆件，整份重写会删掉它们；先出到空目录再只拷自己的文件"
for d in ("textures/block", "models/block", "models/item"): shutil.rmtree(A / d, ignore_errors=True)   # 自己生成的，整份重写
for t in (D / "_textures").glob("*.png"): (A / "textures/block").mkdir(parents=True, exist_ok=True); shutil.copy(t, A / "textures/block")
for id, (z, e, zd, ed) in names.items():
    sides = {s: f"{id}_{s}" for s in ("left", "right")} if (D / f"{id}_right").exists() else {None: id}; st = []
    for s, m in sides.items():
        fs = sorted((D / m).glob("*.json"))
        for f in fs: (A / "models/block").mkdir(parents=True, exist_ok=True); shutil.copy(f, A / "models/block")
        for face, y in FACE.items(): st.append(({"facing": face, **({"side": s} if s else {})}, [dict(model=f"{NS}:block/{f.stem}", **({"y": y} if y else {})) for f in fs]))
    if all(len(ms) == 1 for _, ms in st): bs = {"variants": {",".join(f"{k}={v}" for k, v in c.items()): ms[0] for c, ms in st}}
    else: bs = {"multipart": [{"when": c, "apply": m} for c, ms in st for m in ms]}
    if id == "railing_post":             # 不分朝向，四面按邻居接栏杆
        shutil.copy(D / "railing_post_side/railing_post_side.json", A / "models/block")
        bs = {"multipart": [{"apply": {"model": f"{NS}:block/{id}"}}] + [{"when": {f: "true"}, "apply": {"model": f"{NS}:block/{id}_side", **({"y": y} if y else {})}} for f, y in FACE.items()]}
    w(A / f"blockstates/{id}.json", bs)
    first = [f"{NS}:block/{f.stem}" for f in sorted((D / sides.get("right", sides.get(None, id))).glob("*.json"))]
    # 图标：按整件的外廓缩进格子里，几个模型叠的用同一套缩放
    P = []
    for f in sorted((D / sides.get("right", sides.get(None, id))).glob("*.json")): P += [p for q in view.quads(json.loads(f.read_text()), np.zeros((1, 1, 3))) for p in q[0]]
    M = view.rotm(30, 0, 0) @ view.rotm(0, 225, 0); V = (np.array(P) - 8) @ M.T; lo, hi = V.min(0), V.max(0)
    s = min(.625, 15 / max(hi[0] - lo[0], hi[1] - lo[1])); t = -s * (lo + hi) / 2; ms = []
    for i, m in enumerate(first):
        n = id if i == 0 else f"{id}_{i+1}"
        w(A / f"models/item/{n}.json", {"parent": m, "display": {"gui": {"rotation": [30, 225, 0], "translation": [round(float(t[0]), 2), round(float(t[1]), 2), 0], "scale": [round(float(s), 3)] * 3}}})
        ms.append({"type": "minecraft:model", "model": f"{NS}:item/{n}"})
    w(A / f"items/{id}.json", {"model": ms[0] if len(ms) == 1 else {"type": "minecraft:composite", "models": ms}})
    p = {"facing": list(FACE), **({"side": ["left", "right"]} if len(sides) == 2 else {}), "waterlogged": ["true", "false"]}
    if id == "railing_post": table[f"{NS}:{id}"] = {"p": {**{f: ["true", "false"] for f in FACE}, "waterlogged": ["true", "false"]}, "d": {**{f: "false" for f in FACE}, "waterlogged": "false"}, "box": [0, 1.5]}
    else: table[f"{NS}:{id}"] = {"p": p, "d": {"facing": "north", **({"side": "right"} if len(sides) == 2 else {}), "waterlogged": "false"}, "box": [0, 1.5 if "railing" in id else LOW.get(id, 1)]}
    for L, n, d in ((zh, z, zd), (en, e, ed)): L[f"block.{NS}.{id}"] = n; L[f"block.{NS}.{id}.description"] = d

underlay.apply(R)

# 掉落、配方、标签
DT = R / f"data/{NS}"; shutil.rmtree(DT, ignore_errors=True)
TILE = [i for i in names if i.startswith(("tile_", "wall_ridge", "main_ridge", "sloping_", "upturned_", "ridge_"))]; JAR = [i for i in names if i.startswith("wine_jar")]
WOOD = [i for i in names if i not in TILE + JAR]
for id in names:
    w(DT / f"loot_table/blocks/{id}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{id}"}]}], "random_sequence": f"{NS}:blocks/{id}"})
for id in TILE: w(DT / f"recipe/{id}.json", {"type": "minecraft:stonecutting", "ingredient": "minecraft:deepslate_tiles", "result": {"id": f"{NS}:{id}"}})
K = {"P": "#minecraft:planks", "S": "minecraft:stick", "L": "#minecraft:logs", "R": "minecraft:red_carpet", "T": "minecraft:terracotta", "C": "minecraft:clay_ball", "J": f"{NS}:wine_jar_sealed", "I": "minecraft:iron_sword", "A": "minecraft:iron_axe", "W": f"{NS}:weapon_rack"}
SHAPED = {"bracket_set": (2, "PPP", " S ", "PSP"), "bracket_set_corner": (2, "PPP", "SSP", " SP"), "ice_crack_window": (4, "SPS", "PSP", "SPS"), "stepped_lattice_window": (4, "PSP", "SPS", "PSP"), "mullion_window": (4, "PPP", "SSS", "PPP"),
  "railing": (3, "PPP", "S S", "PPP"), "railing_post": (2, "S", "P", "P"), "leaning_bench_rail": (2, "SS ", "PPP", "S S"), "eight_immortals_table": (1, "PPP", "SPS", "S S"), "long_bench": (2, "PPP", "S S"), "square_stool": (1, "PP", "SS"),
  "round_back_chair": (1, "SPS", "PPP", "S S"), "official_hat_chair": (1, " P ", "PPP", "S S"), "wine_jar": (2, " R ", "T T", " T "), "wine_jar_sealed": (2, " C ", "T T", " T "), "wine_jar_stack": (1, " J ", "JPJ"),
  "weapon_rack": (1, "SSS", "P P", "PPP"), "weapon_rack_filled": (1, "IA", "W "), "wooden_dummy": (1, " LS", "SL ", " L ")}
assert set(SHAPED) == set(WOOD + JAR)
for id, (n, *rows) in SHAPED.items():
    w(DT / f"recipe/{id}.json", {"type": "minecraft:crafting_shaped", "category": "building" if id in WOOD[:8] else "misc", "key": {c: K[c] for c in sorted(set("".join(rows)) - {" "})}, "pattern": rows, "result": {"id": f"{NS}:{id}", "count": n}})
for t, ids in (("pickaxe", TILE), ("axe", WOOD)): w(R / f"data/minecraft/tags/block/mineable/{t}.json", {"values": [f"{NS}:{i}" for i in sorted(ids)]})
zh[f"itemGroup.{NS}"] = "摆设与构件"; en[f"itemGroup.{NS}"] = "Decor and Building Parts"
w(A / "lang/zh_cn.json", zh); w(A / "lang/en_us.json", en); w(T, {"blocks": table, "entities": []}); print(len(table), "个方块")
even_dragon.apply(R, T)
