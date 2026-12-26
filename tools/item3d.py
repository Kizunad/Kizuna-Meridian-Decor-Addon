"""python3 tools/item3d.py <树的资源目录>：没有手绘图标的摆件，物品用整件的立体模型，并准进创造页。
拆成几块、占几格的在方块状态里是分开的，物品里要拼回一整件，按图标里看到的外廓缩进格子。手绘图标到了就不管那件。拷完各家资源先跑它，再跑 trap、acquire、guide。"""
import json, pathlib, sys
import numpy as np
import view
NS = "meridian_decor"; R = pathlib.Path(sys.argv[1]); A = R / f"assets/{NS}"
GUI = view.rotm(30, 0, 0) @ view.rotm(0, 225, 0); SCALE = .625; done = []
rd = lambda p: json.loads(p.read_text())
def pieces(id, spec):
    """朝北、没动过的那个样子由哪几块拼成：[(模型, 所在格, 绕竖轴转几度)]"""
    still = {"facing": "north", "jaws": "open", "head": "left", "waterlogged": "false"}; bs = rd(A / f"blockstates/{id}.json"); out = []
    cases = [(dict(x.split("=") for x in c.split(",") if x), a) for c, a in bs["variants"].items()] if "variants" in bs else [(c.get("when", {}), c["apply"]) for c in bs["multipart"]]
    for when, apply in cases:
        if any(v not in str(when.get(k, v)).split("|") for k, v in still.items()): continue
        a = apply[0] if isinstance(apply, list) else apply; part = when.get("part")
        assert not set(a) - {"model", "weight", "uvlock", "y"} and a.get("y", 0) in (0, 180) and set(when) <= {*still, "part"}, (id, when, a)
        out.append((a["model"].split("/")[-1], spec["parts"][int(part or 0)], a.get("y", 0)))
    assert out and len(set(map(str, out))) == len(out), (id, out); return out
def half(m):
    """整块绕竖轴掉个头：模型朝南画、方块状态里转 180 度的。"""
    for e in m["elements"]:
        (x, y, z), (X, Y, Z) = e["from"], e["to"]; e["from"], e["to"] = [16 - X, y, 16 - Z], [16 - x, Y, 16 - z]; f = e["faces"]
        for side in ("up", "down"):
            if side in f: f[side]["rotation"] = (f[side].get("rotation", 0) + 180) % 360
        e["faces"] = {dict(north="south", south="north", east="west", west="east").get(k, k): v for k, v in f.items()}
        if r := e.get("rotation"):
            o = r["origin"]; r["origin"] = [16 - o[0], o[1], 16 - o[2]]
            if r.get("axis", "y") != "y": r["angle"] = -r["angle"]
            for k in ("x", "z"):
                if k in r: r[k] = -r[k]
    return m
def whole(id, spec):
    parts = []
    for name, cell, y in pieces(id, spec):
        m = rd(A / f"models/block/{name}.json"); parts.append((half(m) if y else m, np.array(cell, float) * 16))
    P = np.array([np.array(p) + off for m, off in parts for q in view.quads(m, np.zeros((1, 1, 3))) for p in q[0]])
    V = P @ GUI.T; lo, hi = V.min(0), V.max(0); s = 15 / SCALE / max(hi[0] - lo[0], hi[1] - lo[1]); mid = GUI.T @ ((lo + hi) / 2)
    s = min(s, 40 / (P.max(0) - P.min(0)).max())
    put = lambda p, off: [round(float(v), 4) for v in (np.array(p, float) + off - mid) * s + 8]
    tex, elements = {}, []
    for m, off in parts:
        assert m.get("parent") in (None, "minecraft:block/block"), (id, m.get("parent"))
        for e in m["elements"]:
            e = {k: v for k, v in e.items() if k != "name"} | {"from": put(e["from"], off), "to": put(e["to"], off)}
            if "rotation" in e: e["rotation"] = e["rotation"] | {"origin": put(e["rotation"]["origin"], off)}
            faces = {}
            for side, f in e["faces"].items():
                t = f["texture"]
                while t.startswith("#"): t = m["textures"][t[1:]]
                faces[side] = {k: v for k, v in f.items() if k != "cullface"} | {"texture": "#" + tex.setdefault(t, f"t{len(tex)}")}
            elements.append(e | {"faces": faces})
            assert all(-16 <= v <= 32 for k in ("from", "to") for v in e[k]), (id, e["from"], e["to"])
    names = {v: k for k, v in tex.items()}; names["particle"] = next(iter(tex))
    return {"parent": "minecraft:block/block", "textures": names, "elements": elements}
for table in sorted((R / f"data/{NS}/prop").glob("*.json")):
    raw = table.read_text(); props = json.loads(raw); changed = False
    for id, spec in props.items():
        if spec.get("replica") or (A / f"textures/item/{id}.png").exists() or rd(A / f"items/{id}.json")["model"]["type"] != "minecraft:model": continue
        # 有自己转法的单块件不动，只管没进创造页的、和只画出一块的
        if spec["icon"] and "elements" not in rd(A / f"models/item/{id}.json") and len(pieces(id, spec)) < 2: continue
        (A / f"models/item/{id}.json").write_text(json.dumps(whole(id, spec), separators=(",", ":")) + "\n"); done.append(id)
        if not spec["icon"]: spec["icon"] = changed = True
    if changed: table.write_text(json.dumps(props, ensure_ascii=False, indent=1 if raw[2] == " " and raw[3] != " " else 2) + "\n" * raw.endswith("\n"))
print("立体图标", len(done), " ".join(done))
