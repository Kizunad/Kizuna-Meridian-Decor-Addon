"""写资源的共用部分：拷模型和贴图、写方块状态、物品模型、掉落、配方、标签、语言。emit2、emit3 用。"""
import importlib, json, pathlib, shutil
import numpy as np
import view
NS = "meridian_decor"; HERE = pathlib.Path(__file__).resolve().parent
FACE = {"north": 0, "east": 90, "south": 180, "west": 270}
HOLD = {"gui": ([30, 225, 0], [0, 0, 0], .625), "ground": ([0, 0, 0], [0, 3, 0], .25), "fixed": ([0, 0, 0], [0, 0, 0], .5), "thirdperson_righthand": ([75, 45, 0], [0, 2.5, 0], .375),
        "firstperson_righthand": ([0, 45, 0], [0, 0, 0], .4), "firstperson_lefthand": ([0, 225, 0], [0, 0, 0], .4)}
def rd(p): return json.loads(p.read_text())
def w(p, o): p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, ensure_ascii=False, indent=2) + "\n")
def ap(m, y=0): return {"model": f"{NS}:block/{m}", **({"y": y % 360} if y % 360 else {})}

class Emit:
    def __init__(self, resources, *batches):
        self.R = R = pathlib.Path(resources); self.A = R / "assets" / NS; self.DT = R / f"data/{NS}"; self.used = {}; self.dir = {}; self.off = {}
        for b in batches:
            m = importlib.import_module(b); self.off |= m.OFFSET; self.dir |= {i: HERE.parent / "build/decor-models" / b for i, _, _ in m.MODELS}
    def files(self, name): return sorted((self.dir[name] / name).glob("*.json"))
    def model(self, name):
        """拷一件的模型，返回名字；部件序的双下划线换成单个。"""
        out = []
        for i, f in enumerate(self.files(name)):
            n = name.replace("__", "_") + (f"_{i+1}" if i else ""); m = rd(f); w(self.A / f"models/block/{n}.json", m); out.append(n)
            for t in m["textures"].values(): self.used[t.split("/")[-1]] = self.dir[name]
        assert out, name; return out
    def variants(self, id, states):      # states: [(条件, 模型件名, 转角)]
        st = [(c, self.model(m), y) for c, m, y in states]
        if all(len(ms) == 1 for _, ms, _ in st): bs = {"variants": {",".join(f"{k}={v}" for k, v in c.items()): ap(ms[0], y) for c, ms, y in st}}
        else: bs = {"multipart": [{"when": c, "apply": ap(m, y)} for c, ms, y in st for m in ms]}
        w(self.A / f"blockstates/{id}.json", bs)
    def turned(self, id, cases): self.variants(id, [({"facing": f, **c}, m, y) for c, m in cases for f, y in FACE.items()])
    def item(self, id, pieces, yaw=225):
        """物品模型：按整件外廓缩进格子；拆开的件每一块按自己的转法补上偏移。yaw 是图标里转到哪面。"""
        rot = lambda r: view.rotm(r[0], 0, 0) @ view.rotm(0, r[1], 0); P = []; hold = {**HOLD, "gui": ([30, yaw, 0], *HOLD["gui"][1:])}
        for n in pieces:
            off = np.array(self.off[n], float)
            for f in self.files(n): P += [np.array(p) + off for q in view.quads(rd(f), np.zeros((1, 1, 3))) for p in q[0]]
        V = (np.array(P) - 8) @ rot(hold["gui"][0]).T; lo, hi = V.min(0), V.max(0); s = min(.625, 15 / max(hi[0] - lo[0], hi[1] - lo[1])); ms = []; many = len(pieces) > 1
        for n in pieces:
            off = np.array(self.off[n], float); disp = {}
            for ctx, (r, t, k) in hold.items():
                if ctx != "gui" and not many: continue
                k = s if ctx == "gui" else k * min(1, s / .4); t = np.array([-s * (lo + hi)[0] / 2, -s * (lo + hi)[1] / 2, 0]) if ctx == "gui" else np.array(t, float)
                t = t + k * rot(r) @ off; disp[ctx] = {"rotation": r, "translation": [round(float(v), 2) + 0.0 for v in t], "scale": [round(float(k), 3)] * 3}
            for m in self.model(n): w(self.A / f"models/item/{m}.json", {"parent": f"{NS}:block/{m}", "display": disp}); ms.append({"type": "minecraft:model", "model": f"{NS}:item/{m}"})
        w(self.A / f"items/{id}.json", {"model": ms[0] if len(ms) == 1 else {"type": "minecraft:composite", "models": ms}})
    def props(self, table, specs, yaw={}):
        """摆件表；一格的转四面，多格的只有原点那格带模型。"""
        w(self.DT / f"prop/{table}.json", specs)
        for id, p in specs.items():
            if len(p["parts"]) == 1: self.turned(id, [({}, id)])
            else: w(self.A / f"blockstates/{id}.json", {"multipart": [{"when": {"facing": f, "part": "0"}, "apply": ap(m, y)} for m in self.model(id) for f, y in FACE.items()]})
            self.item(id, [id], yaw.get(id, 225))
    def textures(self):
        for t, d in self.used.items():
            if (d / f"_textures/{t}.png").exists(): shutil.copy(d / f"_textures/{t}.png", self.A / f"textures/block/{t}.png")
    def loot(self, id, only=None):
        entry = {"type": "minecraft:item", "name": f"{NS}:{id}"}
        if only: entry["conditions"] = [{"condition": "minecraft:block_state_property", "block": f"{NS}:{id}", "properties": only}]   # 两截的只掉一份
        w(self.DT / f"loot_table/blocks/{id}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [entry]}], "random_sequence": f"{NS}:blocks/{id}"})
    def cut(self, id, src, n=1): w(self.DT / f"recipe/{id}.json", {"type": "minecraft:stonecutting", "ingredient": src, "result": {"id": f"{NS}:{id}", **({"count": n} if n > 1 else {})}})
    def shaped(self, id, key, n, rows, building):
        w(self.DT / f"recipe/{id}.json", {"type": "minecraft:crafting_shaped", "category": "building" if building else "misc", "key": {c: key[c] for c in sorted(set("".join(rows)) - {" "})}, "pattern": list(rows), "result": {"id": f"{NS}:{id}", "count": n}})
    def tag(self, path, ids):
        p = self.R / "data/minecraft/tags" / path; old = rd(p)["values"] if p.exists() else []; new = [f"{NS}:{i}" for i in ids]
        w(p, {"values": sorted(set(v for v in old if v[0] != "#") | set(new)) + [v for v in old if v[0] == "#"]})
    def lang(self, ns, table, pre=""):
        for l, i in (("zh_cn", 0), ("en_us", 1)):
            p = self.R / f"assets/{ns}/lang/{l}.json"; o = rd(p) if p.exists() else {}
            for id, t in table.items(): o[f"block.{NS}.{pre}{id}"] = t[i]; o[f"block.{NS}.{pre}{id}.description"] = t[i + 2]
            w(p, o)
def prop(mat, *cells, parts=None, collision=None, **more):
    return {"material": mat, "parts": parts or [[0, 0, 0]], "outline": list(cells), "collision": collision if collision is not None else list(cells), "heads": False, "sound": "", "pitch": 1.0, "icon": True, **more}
