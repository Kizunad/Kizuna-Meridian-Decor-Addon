"""python3 tools/sheets.py <树的资源目录>：把每件摆件的 32×32 小贴图拼成一整张，模型的贴图坐标跟着挪。
游戏拼方块图集时每张贴图四周都留 16 像素的边，32 见方的一张要占 64 见方；两万多张小图光留边就把图集撑大一倍。
不透明、镂空、半透明的分开拼（游戏按整张贴图定画法）；碎屑用的那张单留；动画条、被别的模型继承的不动。
拼完逐面比一遍像素，对不上就不写。可重跑，拼过的不再动。拷完各家资源，item3d 之后跑。"""
import collections, json, math, pathlib, re, sys
import numpy as np
from PIL import Image
NS = "meridian_decor"; A = pathlib.Path(sys.argv[1]) / f"assets/{NS}"; TILE = 32; MOST = 8
models = {p: json.loads(p.read_text()) for p in sorted((A / "models").rglob("*.json"))}
file = lambda t: A / f"textures/{t.split(':')[1]}.png"
size = lambda w, h: (TILE * w + 32) * (TILE * h + 32)
GRID = {n: min(((w, h) for w in range(1, MOST + 1) for h in range(1, MOST + 1) if w * h >= n), key=lambda g: (size(*g), g)) for n in range(1, MOST * MOST + 1)}
parents = {m["parent"] for m in models.values() if m.get("parent", "").startswith(NS)}
name = lambda p: f"{NS}:" + p.relative_to(A / "models").with_suffix("").as_posix()
fixed, uses = set(), {}
for p, m in models.items():
    tex = m.get("textures", {})
    if "elements" not in m or name(p) in parents: fixed |= set(tex.values()); continue
    assert not any(v.startswith("#") for v in tex.values()), p
    uses[p] = {tex[f["texture"][1:]] for e in m["elements"] for f in e["faces"].values()}
pixels = {}
def tile(t):
    if t in fixed or not t.startswith(f"{NS}:block/") or file(t).with_suffix(".png.mcmeta").exists(): return False
    if t not in pixels:
        im = Image.open(file(t)); pixels[t] = np.asarray(im.convert("RGBA")) if im.size == (TILE, TILE) else None
    return pixels[t] is not None
def kind(a): return "" if (a[..., 3] == 255).all() else "_cut" if np.isin(a[..., 3], (0, 255)).all() else "_clear"
root = {}
def find(t):
    while root.setdefault(t, t) != t: t = root[t]
    return t
for ts in uses.values():
    ts = sorted(filter(tile, ts))
    for t in ts: root[find(t)] = find(ts[0])
groups = collections.defaultdict(list)
for t in sorted(root, key=lambda t: [int(x) if x.isdigit() else x for x in re.split(r"(\d+)", t)]): groups[find(t), kind(pixels[t])].append(t)
where, sheets, before, after = {}, {}, 0, 0
for (_, k), ts in sorted(groups.items()):
    same = {}
    for t in ts: same.setdefault(pixels[t].tobytes(), []).append(t)
    if len(same) < 2: continue
    each = list(same.values())
    for n in range(0, len(each), MOST * MOST):
        part = each[n:n + MOST * MOST]; w, h = GRID[len(part)]; base = re.sub(r"_\d+$", "", ts[0]) + "_sheet" + k + (f"_{n // 64 + 1}" if n else "")
        assert base not in sheets, base
        sheet = np.tile(pixels[part[0][0]], (h, w, 1)) if not k else np.zeros((h * TILE, w * TILE, 4), np.uint8)
        for i, who in enumerate(part):
            x, y = i % w, i // w; sheet[y * TILE:(y + 1) * TILE, x * TILE:(x + 1) * TILE] = pixels[who[0]]
            for t in who: where[t] = (base, x, y, w, h)
        sheets[base] = sheet; before += sum(map(len, part)) * size(1, 1); after += size(w, h)
def cut(a, uv):
    h, w = a.shape[:2]; u, v = sorted(uv[::2]), sorted(uv[1::2])
    return a[math.floor(v[0] / 16 * h + 1e-3):math.ceil(v[1] / 16 * h - 1e-3), math.floor(u[0] / 16 * w + 1e-3):math.ceil(u[1] / 16 * w - 1e-3)]
keep, faces, changed = set(), 0, {}
for p, m in models.items():
    tex = m.get("textures", {})
    if p not in uses or not any(t in where for t in uses[p]): keep |= set(tex.values()); continue
    names, out = {}, {}
    for e in m["elements"]:
        for f in e["faces"].values():
            t = tex[f["texture"][1:]]
            if t in where:
                base, x, y, w, h = where[t]; old = f["uv"]
                f["uv"] = [round((old[0] + 16 * x) / w, 5), round((old[1] + 16 * y) / h, 5), round((old[2] + 16 * x) / w, 5), round((old[3] + 16 * y) / h, 5)]
                assert np.array_equal(cut(pixels[t], old), cut(sheets[base], f["uv"])), (p, t, old); faces += 1; t = base
            key = names.setdefault(t, f"p{len(names)}"); out[key] = t; f["texture"] = "#" + key
    m["textures"] = ({"particle": tex["particle"]} if "particle" in tex else {}) | out; keep |= set(m["textures"].values()); changed[p] = m
for base, a in sheets.items(): im = Image.fromarray(a); (im if base.endswith("_sheet") is False else im.convert("RGB")).save(file(base), optimize=True)
for p, m in changed.items(): p.write_text(json.dumps(m, ensure_ascii=False, separators=(",", ":")) + "\n")
gone = [t for t in where if t not in keep]
for t in gone: file(t).unlink()
print(f"拼成 {len(sheets)} 张，撤掉小图 {len(gone)} 张；{len(changed)} 个模型 {faces} 个面像素都对得上；连留边 {before / 1e6:.1f} → {after / 1e6:.1f} 百万像素")
