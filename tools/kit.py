"""摆设和构件的模型工具：摆块 → 原版方块模型 JSON（26.2，元素可任意角度、可 x/y/z 三轴转）+ 每组一张图集。
坐标是模型像素，北面（z 小）是正面。贴图一格模型像素对一个贴图像素，和原版同密度。
颜色只取 MAT 里的几档（从原版方块取的色），纹路成条成块，不逐点撒噪点。"""
import json, math, zlib
import numpy as np
from PIL import Image

def H(s): return [tuple(int(c[i:i+2], 16) for i in (0, 2, 4)) for c in s.split()]
# 名字: (色阶由暗到亮, 纹路, 底档)
MAT = {
    "tile":    (H("1f2022 28292b 323335 3d3e40 48494c 545659 63666a 747779"), "clay", 3.6),
    "tile_hi": (H("28292b 323335 3d3e40 48494c 545659 63666a 747779 868988"), "clay", 4.0),
    "stone":   (H("565656 646464 707070 7b7b7c 868687 929292 a0a19c"), "stone", 3.2),
    "dark":    (H("1d1209 291a0c 34210f 3e2912 492f17 54371b 624122 72502c"), "wood", 3.6),
    "walnut":  (H("24140c 321c10 402415 4e2d1b 5c3721 6a4228 7b5033 8d6242"), "wood", 3.6),
    "brown":   (H("3d2913 4d351b 5e4424 6d502b 7a5a34 86643b 957246 a88557"), "wood", 3.6),
    "pale":    (H("67502c 7e6237 927846 a3854c b2915a be9d66 cbac77 d6ba88"), "wood", 3.6),
    "red":     (H("3d1112 4d1719 5d1c1e 6b2524 753136 7f3a34 8b4d3a 9c5f48"), "wood", 3.3),
    "teal":    (H("1f332f 273e36 2d4940 345648 3c6355 487263 5c8576 7a9d8d"), "wood", 3.3),
    "glaze":   (H("1c110c 291911 382217 482c1d 5a3824 6e472d 8a5e3c b08457"), "glaze", 3.0),
    "pot":     (H("4a342a 5e4335 705040 82604b 93705a a27f66 b39178"), "clay", 3.0),
    "mudseal": (H("6a4f41 7d5f4d 89654d 957150 a07c5c ae8b69 bd9d7b"), "stone", 3.0),
    "iron":    (H("2e2f31 3a3b3e 47494c 56585c 686b70 7f8388 9ba0a4 bcc0c2"), "metal", 3.0),
    "steel":   (H("5a5d61 6d7176 83888c 9aa0a3 b1b6b8 c8cccc dfe2e0"), "metal", 3.4),
    "brass":   (H("4f3512 6b4a1b 876126 a27a33 bb9445 d0ad5e e5c981"), "metal", 2.8),
    "cloth_r": (H("5e1416 701a1a 82201d 922521 a02d26 ad3a30 bc5041"), "cloth", 3.0),
    "paper_r": (H("7c2019 8f281e a03124 ae3d2c b94c38 c66049"), "cloth", 2.8),
    "rope":    (H("5c4826 735c33 8a7140 a0854e b3985f c4aa73 d4bd8b"), "rope", 3.0),
    "straw":   (H("6d5722 83692a 998033 ae953f c0a750 d0ba68"), "wood", 3.0),
    "hide":    (H("4b3524 5d432d 705338 846445 967553 a88866"), "cloth", 2.8),
}
FACES = {  # 从外面看：左上、右上、右下、左下；宽轴、高轴
    "north": (((1,1,0),(0,1,0),(0,0,0),(1,0,0)), 0, 1), "south": (((0,1,1),(1,1,1),(1,0,1),(0,0,1)), 0, 1),
    "west": (((0,1,0),(0,1,1),(0,0,1),(0,0,0)), 2, 1), "east": (((1,1,1),(1,1,0),(1,0,0),(1,0,1)), 2, 1),
    "up": (((0,1,0),(1,1,0),(1,1,1),(0,1,1)), 0, 2), "down": (((0,0,1),(1,0,1),(1,0,0),(0,0,0)), 0, 2)}
SHADE = np.array([[1,0,0,.6],[-1,0,0,.6],[0,1,0,1],[0,-1,0,.5],[0,0,1,.8],[0,0,-1,.8]])

def pattern(kind, w, h, rng):
    """返回档位偏移；高是木纹/水流方向。"""
    t = np.zeros((h, w))
    if kind == "wood":                       # 竖纹：每列一档，隔几格错一档，偶尔一道深裂
        for x in range(w):
            y, v = 0, rng.choice([-1, 0, 0, 0, .6, 1])
            while y < h:
                n = rng.integers(4, 11); t[y:y+n, x] = v; y += n
                v = np.clip(v + rng.choice([-1, 0, 0, 1]), -1.4, 1)
            if w > 3 and rng.random() < .1: s = rng.integers(0, h); t[s:s+rng.integers(3, 8), x] -= 1.6
    elif kind in ("stone", "clay"):          # 横向短段拼成块
        lo = .9 if kind == "stone" else .6
        for y in range(h):
            x = 0
            while x < w:
                n = rng.integers(2, 6); v = rng.choice([-1, 0, 0, 0, 1] if kind == "stone" else [-1, 0, 0, 0, 0, 0, 0, 1]) * lo
                if y and rng.random() < .45: v = t[y-1, min(x, w-1)]
                t[y, x:x+n] = v; x += n
    elif kind == "metal":
        ph = rng.integers(0, 9)
        for y in range(h):
            for x in range(w): t[y, x] = (1, .5, 0, 0, -.5, -.6, 0, 0, .5)[(x + y + ph) % 9]
    elif kind == "cloth":
        for y in range(h):
            for x in range(w): t[y, x] = .5 if (x + 2 * y) % 5 == 0 else (-.5 if (2 * x + y) % 7 == 0 else 0)
    elif kind == "rope":
        for y in range(h):
            for x in range(w): t[y, x] = (1, .3, -1.2)[(x + y) % 3]
    elif kind == "glaze":                    # 釉：竖向流痕，左侧一道高光
        for x in range(w):
            t[:, x] = rng.choice([-.5, 0, 0, .4])
            if rng.random() < .3: t[:rng.integers(1, h + 1), x] += .7
        if w > 4: t[: max(1, h // 2), w // 3] += 1.6
    return t

class Atlas:
    """一组模型共用一张图集；同样的面只存一份。"""
    def __init__(self, name): self.name, self.rects, self.keys = name, [], {}
    def add(self, img):
        k = img.tobytes() + bytes(img.shape[:2])
        if k not in self.keys: self.keys[k] = len(self.rects); self.rects.append(img)
        return self.keys[k]
    def pack(self):
        """分成若干张 32×32 的页：Archivox 把更大的贴图一律缩到 32，会串色。"""
        N = self.size = 32; pages, occ, self.pos = [], [], {}
        for i in sorted(range(len(self.rects)), key=lambda i: (-self.rects[i].shape[0], -self.rects[i].shape[1])):
            h, w = self.rects[i].shape[:2]
            if h > N or w > N: raise SystemExit(f"{self.name}：有一面 {w}×{h}，超过一页")
            for p in range(len(pages) + 1):
                if p == len(pages): pages.append([]); occ.append(np.zeros((N, N), bool))
                S = np.zeros((N+1, N+1), int); S[1:, 1:] = occ[p].cumsum(0).cumsum(1)
                free = np.argwhere(S[h:, w:] - S[:-h, w:] - S[h:, :-w] + S[:-h, :-w] == 0)
                if len(free): y, x = free[0]; occ[p][y:y+h, x:x+w] = True; pages[p].append(i); self.pos[i] = (p, x, y); break
        self.pages = []
        for ids in pages:                    # 空处填这一页的平均色，缩远时不发黑
            im = np.zeros((N, N, 3), np.uint8); im[:] = np.concatenate([self.rects[i].reshape(-1, 3) for i in ids]).mean(0)
            for i in ids: _, x, y = self.pos[i]; h, w = self.rects[i].shape[:2]; im[y:y+h, x:x+w] = self.rects[i]
            self.pages.append(im)
        return self.pages

class Kit:
    def __init__(self, id, atlas): self.id, self.atlas, self.els = id, atlas, []; self.tone = 0; self.ground = True
    def _face(self, mat, w, h, along_h, edge, tone, face, var, paint):
        ramp, kind, base = MAT[mat]; W, Hh = max(1, round(w)), max(1, round(h))
        rng = np.random.default_rng(zlib.crc32(f"{mat}/{W}/{Hh}/{along_h}/{var}".encode()))
        t = pattern(kind, W, Hh, rng) if along_h else pattern(kind, Hh, W, rng).T
        t = t + base + tone
        if edge:                             # 上沿和左右沿磨亮，下沿压暗；磨亮是断续的
            worn = lambda n: (rng.random(n) < .75) * 1.0
            if face == "up":
                if Hh > 2: t[0] += worn(W); t[-1] += worn(W)
                if W > 2: t[:, 0] += worn(Hh); t[:, -1] += worn(Hh)
            elif face == "down": t -= .5
            else:
                if Hh > 2: t[0] += 1.1 * worn(W); t[-1] -= 1
                if W > 3: t[1:-1, 0] += .6 * worn(Hh - 2) if Hh > 2 else 0; t[1:-1, -1] -= .5 if Hh > 2 else 0
        if paint is not None: t = paint(t, W, Hh)
        rgb = np.array(ramp, np.uint8)[np.clip(np.floor(t + .5).astype(int), 0, len(ramp) - 1)]
        return rgb
    def box(self, a, b, mat, grain=None, rot=None, skip=(), only=None, edge=True, tone=0, var=None, paint=None, over=None, name=None):
        """grain 木纹轴，缺省最长边；rot=(轴,角,原点) 或 ((x,y,z),原点)；paint={面: 函数(档位图,w,h)}；over={面: 材质}"""
        a, b = [float(v) for v in a], [float(v) for v in b]
        a, b = [min(p, q) for p, q in zip(a, b)], [max(p, q) for p, q in zip(a, b)]
        size = [q - p for p, q in zip(a, b)]
        if grain is None: grain = int(np.argmax(size))
        faces = {}
        if isinstance(skip, str): skip = skip.split()
        for f, (_, u, v) in FACES.items():
            if f in skip or (only and f not in only) or size[u] < 1e-3 or size[v] < 1e-3: continue
            m = (over or {}).get(f, mat); p = (paint or {}).get(f)
            n = 3 - u - v
            i = self.atlas.add(self._face(m, size[u], size[v], grain != u, edge, tone + self.tone - (.8 if grain == n and MAT[m][1] == "wood" else 0), f, len(self.els) % 3 if var is None else var, p))
            faces[f] = [i, False]
        self.els.append(dict(a=a, b=b, rot=rot, faces=faces, name=name)); return self
    def bar(self, p, q, w, h, mat, off=(None, None), **k):
        """两点之间的条。Archivox 只认单轴 0/±22.5/±45：取位移最小的那轴当转轴，角度就近归档，中点和长度不变。
        w 是沿转轴方向的宽，h 是另一向的厚；off=(y0,y1) 改成离中线的高（只给缓的条用）。"""
        p, q = np.array(p, float), np.array(q, float); d = q - p; L = np.linalg.norm(d); c = (p + q) / 2
        r = min((0, 2, 1), key=lambda i: abs(d[i])); at = lambda y, x: math.degrees(math.atan2(y, x))
        if r == 0: opts = ((2, -at(d[1], d[2])), (1, at(d[2], d[1])))
        elif r == 2: opts = ((0, at(d[1], d[0])), (1, -at(d[0], d[1])))
        else: opts = ((2, at(d[0], d[2])), (0, -at(d[2], d[0])))
        fold = lambda a: (a + 90) % 180 - 90
        ax, a = min(((x, fold(a)) for x, a in opts), key=lambda v: abs(v[1]) + (0 if v[0] != 1 else .01)); a = round(a / 22.5) * 22.5
        o = 3 - r - ax; lo, hi = c.copy(), c.copy(); lo[ax] -= L/2; hi[ax] += L/2
        if r == 1: lo[1] -= h/2; hi[1] += h/2; lo[o] -= w/2; hi[o] += w/2
        else: lo[r] -= w/2; hi[r] += w/2; lo[o] -= h/2; hi[o] += h/2
        if off[0] is not None: assert o == 1, "off 只给缓条"; lo[1], hi[1] = c[1] + off[0], c[1] + off[1]
        return self.box(lo, hi, mat, grain=ax, rot=("xyz"[r], a, tuple(c)) if a else None, **k)
    def oct(self, x, z, y0, y1, d, mat, caps=True, **k):
        """八棱柱：四块转 0/45/90/135 度，顶面逐块低一丝免得闪。d 是对边距离。"""
        s = d * math.tan(math.pi / 8)
        sk = () if caps else ("up", "down")
        for i, ang in enumerate((0, 90, 45, -45)):
            e = .015 * i; hx, hz = (d/2, s/2) if ang in (0, 45, -45) else (s/2, d/2)
            self.box((x-hx, y0+e, z-hz), (x+hx, y1-e, z+hz), mat, grain=1, rot=("y", ang, (x, 8, z)) if abs(ang) == 45 else None,
                     skip=sk + (("north", "south") if ang != 90 else ("east", "west")), var=i % 3, **k)
        return self
    def oct_x(self, y, z, x0, x1, d, mat, axis="x", ends=None, **k):
        """横着的八棱柱，沿 x（axis='z' 则 y,z 作 y,x）。"""
        s = d * math.tan(math.pi / 8)
        for i, ang in enumerate((0, 90, 45, -45)):
            e = .015 * i; hy, hz = (d/2, s/2) if ang != 90 else (s/2, d/2)
            if axis == "x": a, b, o = (x0+e, y-hy, z-hz), (x1-e, y+hy, z+hz), (8, y, z)
            else: a, b, o = (z-hz, y-hy, x0+e), (z+hz, y+hy, x1-e), (z, y, 8)
            self.box(a, b, mat, grain=0 if axis == "x" else 2, rot=(axis, ang, o) if abs(ang) == 45 else None, var=i % 3, **k)
        return self
    def mirrored(self, id):
        m = Kit(id, self.atlas); sw = {"east": "west", "west": "east"}
        for e in self.els:
            r = e["rot"]
            if r and isinstance(r[0], str): r = (r[0], r[1] if r[0] == "x" else -r[1], (16 - r[2][0],) + tuple(r[2][1:]))
            elif r: r = ((r[0][0], -r[0][1], -r[0][2]), (16 - r[1][0],) + tuple(r[1][1:]))
            m.els.append(dict(a=[16 - e["b"][0]] + e["a"][1:], b=[16 - e["a"][0]] + e["b"][1:], rot=r, name=e["name"],
                              faces={sw.get(f, f): [i, not fl] for f, (i, fl) in e["faces"].items()}))
        return m
    def parts(self, texture):
        """一个模型最多 32 块，超出的拆成几个，方块状态里用 multipart 叠。"""
        return [self.json(texture, self.els[i:i+32]) for i in range(0, len(self.els), 32)]
    def json(self, texture, els):
        A = self.atlas; k = 16 / A.size; out = []; used = set(); r4 = lambda v: round(float(v), 4) + 0.0
        for e in els:
            r = e["rot"]
            if r and not (isinstance(r[0], str) and abs(r[1]) in (0, 22.5, 45)): raise SystemExit(f"{self.id}: 转角不合规 {r}")
            for v in e["a"] + e["b"]:
                if not -16 <= v <= 32: raise SystemExit(f"{self.id}: 坐标越界 {e}")
            o = {"from": [r4(v) for v in e["a"]], "to": [r4(v) for v in e["b"]]}
            if e["name"] == "glow": o["light_emission"] = 15          # 夜里自己发亮的面
            elif e["name"]: o["name"] = e["name"]
            if e["rot"]:
                r = e["rot"]
                o["rotation"] = {"origin": [r4(v) for v in r[2]], "axis": r[0], "angle": r4(r[1])} if isinstance(r[0], str) else \
                    {"origin": [r4(v) for v in r[1]], **{n: r4(v) for n, v in zip("xyz", r[0])}}
            o["faces"] = {}
            for f, (i, fl) in e["faces"].items():
                p, x, y = A.pos[i]; used.add(p); h, w = A.rects[i].shape[:2]; u = [x*k, y*k, (x+w)*k, (y+h)*k]
                if fl: u[0], u[2] = u[2], u[0]
                g = {"uv": [r4(v) for v in u], "texture": f"#p{p}"}
                n = {"north": (2, 0, "a"), "south": (2, 16, "b"), "west": (0, 0, "a"), "east": (0, 16, "b"), "down": (1, 0, "a"), "up": (1, 16, "b")}[f]
                if not e["rot"] and abs(e[n[2]][n[0]] - n[1]) < 1e-6 and min(e["a"]) >= 0 and max(e["b"]) <= 16: g["cullface"] = f
                o["faces"][f] = g
            out.append(o)
        return {"parent": "minecraft:block/block", "textures": {"particle": f"{texture}_{min(used)}", **{f"p{p}": f"{texture}_{p}" for p in sorted(used)}}, "elements": out}
