"""第二批：月洞门、隔扇门、竹帘、包袋、炉口风箱、寨墙木桩、垂绳垂绸、石栏杆、门墩、雀替、屏风、条案、柜架。北面是正面。
大件超过一格的，MODELS 里按「件名__部件序」拆开，OFFSET 记部件偏移，出图时拼回去。"""
import math
import numpy as np
import kit
from kit import Kit, Atlas, H
kit.MAT.update({
    "plaster": (H("a8a196 b8b2a7 c8c2b7 d5d0c5 dfdbd1 e8e5dc f0eee7"), "stone", 4.0),   # 粉墙
    "marble":  (H("8f908e a3a4a1 b6b7b3 c7c8c3 d6d6d1 e3e3de efefeb"), "stone", 4.0),   # 汉白玉
    "paper":   (H("a8946a bda97d cfbd92 dccda6 e6d9b8 eee4c9"), "cloth", 3.4),
    "hemp":    (H("5f4a2c 74603a 8a754a 9d885a ad996a bda97c ccba91"), "cloth", 3.2),
    "linen":   (H("8d8878 a29d8c b6b1a0 c7c3b3 d6d3c5 e2e0d5 ecebe3"), "cloth", 3.6),
    "bamboo":  (H("5d5426 736a31 8a803d a0954b b4a95c c6bb70 d6cc89"), "wood", 3.4),
    "clayb":   (H("3f2a22 55382c 6b4636 7f5542 93654f a5765e b58a72"), "stone", 3.0),   # 炉壁
    "soot":    (H("0d0c0c 151313 1e1b1a 282423 332e2c 3f3936"), "stone", 2.0),
    "ember":   (H("5a1206 8a1f08 bb360b e0590f f3861d fbb23a ffdc74"), "stone", 3.4),
    "ash":     (H("3b3836 4b4745 5c5855 6d6966 7f7b77 928e89"), "stone", 2.6),
    "gild":    (H("6b4a14 8a6119 a87a22 c4942e d9ae45 e9c767 f5de93"), "metal", 3.4),
})
GROUPS = {}; MODELS = []; OFFSET = {}
def atlas(n): GROUPS[n] = GROUPS.get(n) or Atlas(n); return GROUPS[n]
def reg(k, zh, off=(0, 0, 0)): MODELS.append((k.id, zh, k)); OFFSET[k.id] = off; return k

# ---------- 月洞门：三格见方，原点在底排正中 ----------
A = atlas("moon_gate"); C = (8, 22); HOLE = 17.5
def edge(y0, y1):                      # 这一排墙从圆心往外多远开始
    far = max(abs(y0-C[1]), abs(y1-C[1])); near = 0 if y0 <= C[1] <= y1 else min(abs(y0-C[1]), abs(y1-C[1]))
    return 0 if near >= HOLE else min(math.sqrt(max(0, 21.6**2 - far**2)), 24)
ROWS = [(0, 2)] + [(y, y+4) for y in range(2, 42, 4)] + [(42, 48)]
lo, hi = Kit("moon_gate__0", A), Kit("moon_gate__1", A)
for y0, y1 in ROWS:
    k, d = (lo, 0) if y1 <= 22 else (hi, 16); e = edge(y0, y1)
    spans = [(-16, 0), (0, 16), (16, 32)] if e == 0 else [(-16, 8-e), (8+e, 32)]
    for x0, x1 in spans: k.box((x0, y0-d, 4), (x1, y1-d, 12), "plaster", grain=0, edge=False, tone=-1.6 if y0 == 0 else 0)
R = 19.6; S = 2 * (R + 2) * math.tan(math.radians(11.25))
for i in range(16):                    # 十六段磨砖圈
    a = i * 22.5; c = (C[0] + R*math.sin(math.radians(a)), C[1] - R*math.cos(math.radians(a))); f = (a + 45) % 180 - 45
    k, d = (lo, 0) if c[1] <= 22 else (hi, 16); hx, hy, g = (S/2, 2, 0) if f <= 45 else (2, S/2, 1); w = 5.2 + .02 * (i % 2); f = f if f <= 45 else f - 90
    k.box((c[0]-hx, c[1]-d-hy, 8-w), (c[0]+hx, c[1]-d+hy, 8+w), "tile_hi", grain=g, tone=1.2, var=i % 3, rot=("z", f, (c[0], c[1]-d, 8)) if f else None)
reg(lo, "月洞门"); reg(hi, "", (0, 16, 0))

# ---------- 隔扇门：门板贴北沿，上下两截 ----------
A = atlas("lattice_door"); lo, hi = Kit("lattice_door__0", A), Kit("lattice_door__1", A)
for k in (lo, hi):
    for x in (0, 13.8): k.box((x, 0, .1), (x+2.2, 16, 2.9), "red", grain=1, skip="up" if k is lo else "down")
B = lambda k, a, b, m="red", **q: k.box((a[0], a[1], q.pop("z", .1)), (b[0], b[1], q.pop("z1", 2.9)), m, **q)
B(lo, (2.2, 0), (13.8, 1.8), grain=0); B(lo, (2.2, 9), (13.8, 10.4), grain=0); B(lo, (2.2, 13.6), (13.8, 15), grain=0)
B(lo, (2.2, 1.8), (13.8, 9), z=.9, z1=2.1, tone=-.7); B(lo, (2.2, 10.4), (13.8, 13.6), z=.9, z1=2.1, tone=-.7)   # 裙板、绦环板
B(lo, (4, 3), (12, 7.8), z=.55, z1=2.45, tone=.5); B(lo, (6, 4.2), (10, 6.6), "gild", z=.35, z1=2.65); B(lo, (4.6, 11.4), (11.4, 12.6), "gild", z=.6, z1=2.4)
B(lo, (2.2, 15), (13.8, 16), "paper", z=1.2, z1=1.8, edge=False)
B(hi, (2.2, 0), (13.8, 14.2), "paper", z=1.2, z1=1.8, edge=False); B(hi, (2.2, 14.2), (13.8, 16), grain=0)
for x in (4.1, 6.05, 9.05, 11): B(hi, (x, 0), (x+.9, 14.2), z=.5, z1=2.5, grain=1)
for y in (1.6, 5, 8.4, 11.8): B(hi, (2.2, y), (13.8, y+.9), z=.54, z1=2.46, grain=0)
B(hi, (6.95, 5.9), (9.05, 8.4), "gild", z=.7, z1=2.3)
reg(lo, "隔扇门"); reg(hi, "", (0, 16, 0))

# ---------- 竹帘：挂在梁下，能卷能放 ----------
A = atlas("blind")
def slats(t, w, h):
    for y in range(h): t[y] += (.8, 0, -1.4)[y % 3]
    return t
k = Kit("bamboo_blind", A); k.box((0, 14.4, 6.8), (16, 16, 9.2), "walnut", grain=0)
k.box((.5, 0, 7.6), (15.5, 14.4, 8.4), "bamboo", grain=0, paint={"north": slats, "south": slats}, edge=False)
for x in (3, 12): k.box((x, 0, 7.3), (x+1, 14.4, 8.7), "cloth_r", grain=1)
k.box((.2, 0, 7.1), (15.8, 1.2, 8.9), "bamboo", grain=0, tone=-1); reg(k, "竹帘（放下）")
k = Kit("bamboo_blind_rolled", A); k.box((0, 14.4, 6.8), (16, 16, 9.2), "walnut", grain=0); k.oct_x(12, 8, .5, 15.5, 4.6, "bamboo")
for x in (3, 12): k.box((x, 9.5, 5.5), (x+1, 14.5, 10.5), "cloth_r", grain=1); k.box((x+.3, 5.4, 5.5), (x+.7, 9.5, 5.9), "rope"); k.box((x, 4, 5.3), (x+1, 5.5, 6.1), "cloth_r")
reg(k, "竹帘（卷起）")

# ---------- 盐包、麻袋 ----------
A = atlas("sack")
def cloth(seed, along):                # 布褶：顺着袋身几道长褶，越往下越暗，不描边
    def p(t, w, h):
        rng = np.random.default_rng(seed)
        for _ in range(max(1, (w if along else h) // 4)):
            i = rng.integers(0, w if along else h); n = rng.integers(2, 6); j = rng.integers(0, max(1, (h if along else w) - 2))
            if along: t[j:j+n, i] -= 1.1
            else: t[i, j:j+n] -= 1.1
        return t - np.linspace(-.5, 1, h)[:, None] if h > 2 else t
    return p
SEG = ((-7, -6, .62, .5), (-6, -4.4, .86, .8), (-4.4, 2.4, 1, 1), (2.4, 4.2, .86, .86), (4.2, 5.3, .56, .6))   # 沿袋身的粗细：底圆、肚鼓、往口上收
def sack(k, c, m, L=14, W=9, T=6.4, turn=False, flip=False, rot=None, mark=None, tone=0, sewn=False, seed=1):
    """横躺的一包。c 是底面中心；rot 整包一起转。sewn 两头缝死、四角留耳朵；否则一头扎口。"""
    f = L / 14; s = -1 if flip else 1; mid = .44 * T; n = [seed]
    def b(u0, u1, w, y0, y1, mat=m, v=0, **q):
        u0, u1 = sorted((u0*f*s, u1*f*s)); n[0] += 1; h = w / 2
        lo, hi = ((u0, v-h), (u1, v+h)) if not turn else ((v-h, u0), (v+h, u1)); g = q.pop("edge", False)
        P = {} if mat != m else {d: cloth(n[0]*7 + i, d == "up" and turn) for i, d in enumerate(("north", "south", "east", "west", "up"))}
        k.box((c[0]+lo[0], c[1]+y0, c[2]+lo[1]), (c[0]+hi[0], c[1]+y1, c[2]+hi[1]), mat, grain=2 if turn else 0, edge=g, rot=rot, paint=P, tone=tone + q.pop("t", 0), **q)
    segs = SEG if not sewn else SEG[:2] + ((-4.4, 4.4, 1, 1), (4.4, 6, .86, .8), (6, 7, .62, .5))
    for u0, u1, w, h in segs:
        lo, hi = max(0, mid - h*T*.5), mid + h*T*.56
        b(u0, u1, W*w*.74, lo, hi, t=.5); b(u0+.05, u1-.05, W*w*.9, lo+.03, lo+(hi-lo)*.87, t=.2)
        if h > .7: b(u0+.1, u1-.1, W*w, lo+.35, lo+(hi-lo)*.66)
    if sewn:
        for u in (-1, 1):
            for v in (-1, 1): b(*sorted((u*5.8, u*7.9)), 1.7, mid-.6, mid+.9, v=v*W*.35, t=.7)
            b(*sorted((u*6.9, u*7.3)), W*.62, mid-.3, mid+.3, t=-1.2)
    else:
        b(5.3, 6.1, W*.33, mid-1.4, mid+1.5, "rope" if m != "hemp" else "brown"); b(6.1, 7, W*.46, mid-1.7, mid+1.9, t=.4); b(7, 8, W*.62, mid-2.1, mid+2.4, t=.8); b(8, 8.04, W*.44, mid-.2, mid+.5, t=-1.8)
    if mark: b(-2.4, 1.4, W*.5, mid+.56*T, mid+.56*T+.1, mark, skip="down")
k = Kit("salt_sack", A); sack(k, (8, 0, 8), "linen", 14, 10.4, 7, sewn=True, mark="paper_r"); reg(k, "盐包")
k = Kit("hemp_sack", A)                # 单只的立着放：下面坠、口上扎
for y0, y1, d, t in ((0, 1.4, 11.2, -1), (1.4, 7, 12.6, -.3), (7, 8.6, 11.2, .1)): k.oct(8, 8, y0, y1, d, "hemp", tone=t, edge=False)
for ax, w in (("z", 5), ("x", 4.9)):  # 肩：两道斜面交叉，往口上收
    h = 3.7; lo, hi = [8-h, 7.4-h, 8-w/2], [8+h, 7.4+h, 8+w/2]
    if ax == "x": lo, hi = [lo[2], lo[1], lo[0]], [hi[2], hi[1], hi[0]]
    k.box(lo, hi, "hemp", grain=1, tone=.4, edge=False, rot=(ax, 45, (8, 7.4, 8)), skip="down")
k.box((5.4, 8.4, 5.4), (10.6, 10.4, 10.6), "hemp", grain=1, tone=.2, edge=False, rot=("y", 45, (8, 8, 8)))
k.oct(8, 8, 10.4, 11.8, 4.6, "hemp", tone=.2, edge=False); k.oct(8, 8, 11.6, 12.8, 5.2, "brown", tone=-.6)
for i, (x, z, ax, a) in enumerate(((6.9, 8, "z", 22.5), (9.1, 8, "z", -22.5), (8, 6.9, "x", -22.5), (8, 9.1, "x", 22.5))):   # 口上散开的布边
    k.box((x-1.4, 12.7, z-1.4), (x+1.4, 15.4 - .5*(i % 2), z+1.4), "hemp", grain=1, tone=.6 - .5*(i % 2), edge=False, rot=(ax, a, (x, 12.7, z)))
reg(k, "麻袋")
for id, zh, m, mk in (("salt_sack", "盐包", "linen", "paper_r"), ("hemp_sack", "麻袋", "hemp", None)):
    k = Kit(id + "_stack", A); sw = mk is not None
    sack(k, (8, 0, 11.6), m, 14, 8, 6, sewn=sw, tone=-.3, seed=11); sack(k, (7.6, 0, 4.4), m, 13.4, 7.6, 5.6, flip=True, sewn=sw, rot=("y", 22.5, (7.6, 0, 4.4)), seed=31)
    sack(k, (8.4, 5.1, 8.2), m, 13, 8, 5.6, sewn=sw, mark=mk, rot=("z", -22.5, (8.4, 7.6, 8.2)), tone=.3, seed=51); reg(k, zh + "（三包）")

# ---------- 炉口、风箱 ----------
A = atlas("smelter")
def mouth(k, lit):
    M = "clayb"; F = lambda t, w, h: t + np.where(np.arange(h)[:, None] % 4 == 3, -1.6, 0)
    pt = {f: F for f in ("north", "south", "east", "west")}
    k.box((0, 0, 7), (16, 16, 16), M, grain=0, paint=pt, skip="north")
    k.box((0, 0, 0), (3, 16, 7), M, grain=0, paint=pt); k.box((13, 0, 0), (16, 16, 7), M, grain=0, paint=pt); k.box((3, 11, 0), (13, 16, 7), M, grain=0, paint=pt); k.box((3, 0, 0), (13, 1.6, 7), M, grain=0, paint=pt)
    for x, s in ((3, 1), (13, -1)): k.box((min(x, x+s*2), 9, .02), (max(x, x+s*2), 11, 7), M, grain=2, tone=-.6)                # 收口
    k.box((3, 1.6, 6.9), (13, 11, 7), "soot", edge=False, only=("north",), tone=1.2 if lit else 0)
    for x0, x1, m in ((1.6, 3.4, 0), (12.6, 14.4, 1)): k.box((x0, 1.6, -.6), (x1, 10.4, .4), "clayb", grain=1, tone=.9)          # 炉门砖框
    k.box((2.6, 10.4, -.8), (13.4, 12.6, .4), "clayb", grain=0, tone=1.1); k.box((2, 0, -2.2), (14, 1.4, .4), "stone", grain=0)
    k.box((5, 12.6, -.05), (11, 16, 0), "soot", only=("north",), edge=False, tone=1)                                             # 烟熏
    for i, (x, z, w, h) in enumerate(((4.6, 4.4, 3.4, 2), (8.4, 4, 3.6, 2.6), (6.4, 3, 3, 1.5), (10, 2.6, 2.4, 1.2))):
        k.box((x-1, 1.6, z-1), (x-1+w, 1.6+h, z+2), "ember" if lit and i != 3 else ("soot" if i % 2 else "ash"), tone=(.6 if i == 1 else 0) if lit else 0, rot=("y", (0, 22.5, -22.5, 45)[i], (x, 2, z)))
    k.box((3.2, 1.6, .6), (12.8, 2.1, 6.9), "ember" if lit else "ash", edge=False, only=("up",), tone=-.8)
k = Kit("smelter_mouth", A); mouth(k, True); reg(k, "炉口（余火）"); k = Kit("smelter_mouth_cold", A); mouth(k, False); reg(k, "炉口（熄）")
k = Kit("box_bellows", atlas("bellows"))
k.box((0, 1, 3), (16, 12, 13), "brown", grain=0); k.box((-.3, 12, 2.6), (16.3, 13.2, 13.4), "brown", grain=0, tone=.6)
for x in (1.4, 12.8): k.box((x, 0, 2.7), (x+1.8, 12.1, 13.3), "walnut", grain=1)
for z in (5, 10): k.box((-9, 7.6, z), (0, 8.8, z+1), "pale", grain=0)
k.box((-10.4, 6.8, 4.2), (-9, 9.6, 11.8), "walnut", grain=2, tone=.6); k.box((-.2, 6.4, 4), (.1, 10, 12), "walnut", grain=2)
k.box((5, 2.6, 2.4), (11, 6.4, 3.1), "walnut", grain=0); k.box((5.8, 3.2, 2.2), (10.2, 5.8, 2.5), "brown", grain=0, tone=1)       # 进风的活门
k.box((16, 3, 6), (18.4, 6.6, 10), "walnut", grain=0); k.box((18.4, 3.8, 6.9), (22, 5.8, 9.1), "iron", grain=0); reg(k, "手拉风箱")

# ---------- 寨墙木桩 ----------
A = atlas("palisade"); XS = ((2.7, 7.6, 5.2), (8, 8.5, 5.4), (13.3, 7.8, 5.2))
def lash(k, y):
    k.box((0, y, 10.2), (16, y+2, 11.8), "brown", grain=0, tone=-.4)
    for x, z, d in XS: k.box((x-.7, y-.6, z-d/2-.35), (x+.7, y+2.6, 12.1), "rope", grain=1)
k = Kit("palisade", A)
for i, (x, z, d) in enumerate(XS): k.oct(x, z, 0, 16, d, "brown", tone=(.2, -.5, .5)[i])
lash(k, 6); reg(k, "寨墙木桩")
k = Kit("palisade_top", A)
for i, (x, z, d) in enumerate(XS):
    h = (9, 11, 8)[i]; k.oct(x, z, 0, h, d, "brown", tone=(.2, -.5, .5)[i])
    for j, (r, dy) in enumerate(((.74, 2.6), (.46, 2.4), (.2, 2))): k.box((x-d*r/2, h, z-d*r/2), (x+d*r/2, h+dy, z+d*r/2), "pale", grain=1, tone=.3*j, rot=("y", 45 if j % 2 else 0, (x, 8, z))); h += dy
lash(k, 3); reg(k, "寨墙尖桩")

# ---------- 垂绳、垂绸：一段接一段往下挂，最末一段带梢 ----------
A = atlas("hanging")
def twist(k, y0, y1, m): 
    k.box((7.2, y0, 7.2), (8.8, y1, 8.8), m, grain=1, paint={f: (lambda t, w, h: t + np.array([[(1.2, 0, -1.4)[(x + y) % 3] for x in range(w)] for y in range(h)])) for f in ("north", "south", "east", "west")}, edge=False)
for c, zh, m, m2 in (("red", "红", "cloth_r", "gild"), ("plain", "素", "rope", "hemp")):
    k = Kit(f"hanging_rope_{c}", A); twist(k, 0, 16, m); reg(k, f"垂绳（{zh}）")
    k = Kit(f"hanging_rope_{c}_end", A); twist(k, 8, 16, m); k.box((6.4, 6, 6.4), (9.6, 9, 9.6), m, tone=.6); k.box((6.9, 5.2, 6.9), (9.1, 6, 9.1), m2)
    k.box((6.6, .6, 6.6), (9.4, 5.2, 9.4), m, grain=1, tone=-.4); k.box((6.9, 0, 6.9), (9.1, .8, 9.1), m, grain=1, tone=-1); reg(k, f"垂绳（{zh}，绳梢）")
FOLD = ((2.6, 5.4, 7.5, -.7), (5.2, 8.2, 6.9, .5), (8, 10.8, 7.6, -.4), (10.6, 13.4, 7, .3))
for c, zh, m in (("red", "红", "cloth_r"), ("plain", "素", "linen")):
    k = Kit(f"hanging_silk_{c}", A)
    for x0, x1, z, t in FOLD: k.box((x0, 0, z), (x1, 16, z+1.3), m, grain=1, tone=t, skip="up down")
    reg(k, f"垂绸（{zh}）")
    k = Kit(f"hanging_silk_{c}_end", A)
    for (x0, x1, z, t), y in zip(FOLD, (1, 4.4, 4.8, .4)): k.box((x0, y, z), (x1, 16, z+1.3), m, grain=1, tone=t); k.box((x0, y, z-.1), (x1, y+1, z+1.4), m, tone=-1.4, edge=False)
    reg(k, f"垂绸（{zh}，绸梢）")

# ---------- 白石栏杆、石鼓门墩 ----------
A = atlas("marble")
k = Kit("stone_railing", A); M = "marble"
k.box((0, 0, 5.4), (16, 2, 10.6), M, grain=0, tone=-.4); k.box((0, 2, 6.4), (16, 8.4, 9.6), M, grain=0)
k.box((1.6, 3.2, 6.05), (14.4, 7.4, 9.95), M, grain=0, tone=.6); k.box((3, 4.3, 5.8), (13, 6.3, 10.2), M, grain=0, tone=-.5)
for x in (0, 7, 14): k.box((x, 8.4, 6.8), (x+2, 12.6, 9.2), M, grain=1, tone=-.2, skip="up down")
for x in (4.5, 11.5): k.box((x-1, 8.4, 7), (x+1, 10, 9), M, tone=.3); k.box((x-2, 10, 6.7), (x+2, 11.6, 9.3), M, tone=.5); k.box((x-1.3, 11.6, 7), (x+1.3, 12.6, 9), M, tone=-.2)
k.box((0, 12.6, 6.2), (16, 15, 9.8), M, grain=0, tone=.4); k.box((0, 13.1, 5.9), (16, 14.5, 10.1), M, grain=0, tone=.4); reg(k, "白石栏杆")
k = Kit("stone_railing_post", A)
k.box((5, 0, 5), (11, 2.2, 11), M, tone=-.5); k.box((5.6, 2.2, 5.6), (10.4, 16, 10.4), M, grain=1); k.box((6.4, 4, 5.35), (9.6, 13.6, 10.65), M, grain=1, tone=.6); k.box((5.35, 4, 6.4), (10.65, 13.6, 9.6), M, grain=1, tone=.6)
k.box((5.2, 16, 5.2), (10.8, 17.2, 10.8), M, tone=.3); k.oct(8, 8, 17.2, 18.2, 4, M, tone=-.8); k.oct(8, 8, 18.2, 22.6, 5.2, M, tone=.4); k.oct(8, 8, 22.6, 23.8, 3.6, M, tone=.8); reg(k, "白石望柱")
k = Kit("stone_railing_post_side", A)
for y0, y1, w, t in ((0, 2, 5.2, -.4), (2, 8.4, 3.2, 0), (12.6, 15, 3.6, .4), (13.1, 14.5, 4.2, .4)): k.box((8-w/2, y0, 0), (8+w/2, y1, 5.7), M, grain=2, tone=t, skip="south")
reg(k, "白石望柱接头")
k = Kit("drum_door_stone", atlas("door_stone")); S_ = "stone"
k.box((3, 0, 0), (13, 3, 16), S_, grain=2, tone=-.6); k.box((3.8, 3, .8), (12.2, 5.6, 15.2), S_, grain=2); k.box((3.4, 5.6, 1.6), (12.6, 6.6, 14.4), S_, grain=2, tone=.6)
k.box((4.6, 6.6, 4.6), (11.4, 8.2, 11.4), S_, tone=-.8)
k.oct_x(13.6, 8, 4, 12, 12, S_, tone=.2); k.oct_x(13.6, 8, 3.5, 12.5, 8.4, S_, tone=-.7); k.oct_x(13.6, 8, 3, 13, 3.6, S_, tone=1)
k.box((5.6, 19.4, 5.4), (10.4, 21, 11), S_, tone=.3); k.box((6.2, 21, 5), (9.8, 24, 8.4), S_, tone=.7); k.box((6.8, 21.2, 4), (9.2, 22.8, 5), S_)
for x in (6, 9): k.box((x, 23.6, 6.4), (x+1, 24.8, 7.6), S_, tone=-.6)
k.box((6.6, 21, 8.4), (9.4, 22.6, 11), S_); reg(k, "石鼓门墩")

# ---------- 雀替：贴柱子托梁头，柱子在西 ----------
k = Kit("beam_brace", atlas("brace"))
for y, w, t in ((13, 15.6, 0), (10, 11.4, .2), (7, 7.6, 0), (4, 4.4, .2), (1.6, 2.2, 0)):
    h = 3 if y != 1.6 else 2.4; k.box((0, y, 6.4), (w, y+h, 9.6), "red", grain=0, tone=t); k.box((w-1.4, y-.4, 6), (w+.4, y+1.2, 10), "gild", tone=.2)
for x, y, w in ((2, 10.6, 7), (2, 7.6, 3.6), (3, 13.8, 9.4)): k.box((x, y, 6.05), (x+w, y+1.6, 9.95), "teal", grain=0, tone=.4)
for x, y in ((1, 4.8), (4, 14.1), (9, 14.1)): k.box((x, y, 5.8), (x+1.4, y+1.2, 10.2), "gild", tone=.8)
reg(k, "雀替")

# ---------- 屏风：一格两扇，接着摆就是一长道 ----------
def hills(seed):
    def p(t, w, h):
        rng = np.random.default_rng(seed); t[:] = 3.6
        for base, amp, dark in ((.45, .16, -1.2), (.62, .2, -2.2), (.8, .12, -3.2)):
            ph = rng.random() * 6
            for x in range(w): t[int(h * (base + amp * math.sin(x * .8 + ph) * .6)):, x] = 3.6 + dark
        t[int(h*.9):] = 2.6; return t
    return p
k = Kit("folding_screen", atlas("screen"))
for i, (x0, ang, z) in enumerate(((0, 22.5, 8), (8, -22.5, 8))):
    r = lambda: ("y", ang, (x0+4, 8, z)); q = dict(rot=r()); w0, w1 = x0-.33, x0+8.33
    k.box((w0, 0, z-.6), (w0+1, 28, z+.6), "walnut", grain=1, rot=r()); k.box((w1-1, 0, z-.6), (w1, 28, z+.6), "walnut", grain=1, rot=r())
    for y, h in ((1.6, 1), (7, 1), (26.6, 1)): k.box((w0+1, y, z-.55), (w1-1, y+h, z+.55), "walnut", grain=0, rot=r())
    k.box((w0+1, 2.6, z-.3), (w1-1, 7, z+.3), "brown", grain=0, rot=r(), tone=.4); k.box((w0+2.4, 4, z-.5), (w1-2.4, 5.6, z+.5), "gild", rot=r())
    k.box((w0+1, 8, z-.25), (w1-1, 26.6, z+.25), "paper", rot=r(), edge=False, paint={"north": hills(3+i), "south": hills(7+i)})
reg(k, "屏风")

# ---------- 条案：两格长，原点在西 ----------
k = Kit("long_table", atlas("table2"))
k.box((.6, 14, 3), (16, 15.4, 13), "walnut", grain=0, tone=.4); k.box((16, 14, 3), (31.4, 15.4, 13), "walnut", grain=0, tone=.4)
for x in (.2, 29.8): k.box((x, 15.2, 3), (x+2, 16.4, 13), "walnut", grain=2, tone=.7)
for x in (3.4, 26.8):
    for z in (3.8, 10.8): k.box((x, 0, z), (x+1.8, 14, z+1.4), "walnut", grain=1)
    k.box((x+.4, 3, 5.2), (x+1.4, 12.4, 10.8), "walnut", grain=1, tone=-.6); k.box((x+.2, 5.6, 5), (x+1.6, 9.6, 11), "brown", grain=1, tone=.4)
    k.box((x-.4, 0, 3.4), (x+2.2, 1.2, 12.6), "walnut", grain=2, tone=-.4)
for z in (3.9, 11.3):
    k.box((5.2, 12, z), (26.8, 14, z+.8), "walnut", grain=0)
    for x in (5.2, 23.6): k.box((x, 10.2, z+.1), (x+3.2, 12, z+.7), "walnut", grain=0, tone=.5)
reg(k, "条案")

# ---------- 柜架 ----------
A = atlas("shelf")
def carcass(k, h, d0=3, d1=13, back=True):
    for x in (0, 14.6): k.box((x, 0, d0), (x+1.4, h, d1), "walnut", grain=1)
    k.box((0, h, d0-.4), (16, h+1.2, d1), "walnut", grain=0, tone=.5); k.box((1.4, 1, d0+.2), (14.6, 2.2, d1), "walnut", grain=0)
    if back: k.box((1.4, 2.2, d1-.8), (14.6, h, d1), "walnut", grain=1, tone=-1.2)
k = Kit("scroll_shelf", A); carcass(k, 27)
for y in (10.2, 18.6): k.box((1.4, y, 3.4), (14.6, y+1.1, 12.2), "walnut", grain=0)
def books(k, x, y, n, m): 
    for i in range(n): k.box((x, y+i*1.25, 4.4), (x+5, y+1.15+i*1.25, 11), m, grain=0, over={"north": "paper", "east": "paper"}, tone=(-.6, .3, 0)[i % 3])
books(k, 2.2, 2.2, 4, "teal"); books(k, 8.4, 2.2, 3, "brown"); books(k, 8.6, 11.3, 4, "teal"); books(k, 2.2, 19.7, 3, "brown")
for x, y in ((3.2, 12.3), (5.6, 12.3), (4.4, 14.4), (9.6, 20.7), (12, 20.7), (10.8, 22.8)): k.box((x-1, y-1, 4), (x+1, y+1, 11.4), "paper", grain=2); k.box((x-.45, y-.45, 3.2), (x+.45, y+.45, 4), "walnut" if x > 5 else "red")
reg(k, "书架")
k = Kit("curio_shelf", A); carcass(k, 27, back=False)
for a, b, m in (((1.4, 9.6), (9, 10.6), 0), ((9, 7), (14.6, 8), 0), ((5.4, 17.4), (14.6, 18.4), 0), ((1.4, 20.6), (6.4, 21.6), 0)): k.box((a[0], a[1], 3.6), (b[0], b[1], 12.6), "walnut", grain=0, tone=.3)
for a, b in (((8.2, 2.2), (9.2, 17.4)), ((5.4, 17.4), (6.4, 27))): k.box((a[0], a[1], 3.7), (b[0], b[1], 12.5), "walnut", grain=1, tone=-.2)
k.box((3, 10.6, 6), (6.6, 14.6, 9.6), "glaze", tone=.8); k.box((4, 14.6, 7), (5.6, 16, 8.6), "glaze")                    # 瓶
k.box((3.4, 2.2, 5.6), (7, 3, 10), "walnut", tone=.8); k.box((4, 3, 6.4), (6.4, 6.4, 9.2), "teal", tone=1)                   # 玉山子
k.box((10.6, 8, 6), (13.6, 9, 9.6), "brass"); k.box((10.2, 9, 5.6), (14, 11.4, 10), "brass", tone=.6); k.box((11.4, 11.4, 7), (12.8, 12.6, 8.6), "brass")   # 小炉
k.box((9.8, 2.2, 6), (13.8, 4, 9.6), "pot"); k.box((10.4, 4, 6.6), (13.2, 5.2, 9), "pot", tone=.8)
k.box((8, 18.4, 7.4), (13, 23, 8.2), "marble", tone=.4); k.box((7.6, 18.4, 6.6), (13.4, 19.2, 9), "walnut")                  # 石插屏
k.box((2.4, 21.6, 6), (4.8, 24, 9), "plaster", tone=.6); reg(k, "博古架")
k = Kit("medicine_cabinet", A)
k.box((0, 0, 4), (16, 16, 16), "walnut", grain=1, tone=-.4)
for i in range(4):
    for j in range(4):
        x, y = .5 + 3.8*i, .5 + 3.8*j; k.box((x, y, 3.3), (x+3.6, y+3.6, 4), "brown", grain=0, skip="south", tone=(i*3+j) % 3 * .3 - .3)
for i in range(4): 
    for j in range(3 if i == 3 else 4): x, y = 2.3 + 3.8*i, 2.1 + 3.8*j; k.box((x-.5, y-.5, 2.8), (x+.5, y+.5, 3.3), "brass", tone=.6, edge=False, skip="south")
reg(k, "百子药柜")
k = Kit("shop_counter", A)            # 对着客人的北面是一整块竖拼挡板，台面往外挑
k.box((0, 0, 3.6), (16, 2, 14), "walnut", grain=0, tone=-.8); k.box((0, 2, 4.4), (16, 12, 13.6), "brown", grain=1, tone=-.2)
k.box((0, 12, 3.2), (16, 13.6, 14), "walnut", grain=0, tone=-.4); k.box((0, 13.6, 0), (16, 15, 15.4), "walnut", grain=0, tone=.4); k.box((0, 15, -.8), (16, 16, 16), "walnut", grain=0, tone=.9)
for x in (3.9, 7.9, 11.9): k.box((x, 2, 4.32), (x+.4, 12, 4.4), "dark", grain=1, only=("north",), edge=False, tone=-1)
for x in (.6, 13.8): k.box((x, 9.4, 1.4), (x+1.6, 13.6, 4.4), "walnut", grain=1, tone=.2); k.box((x+.2, 7.6, 2.8), (x+1.4, 9.4, 4.4), "walnut", grain=1)   # 托台面的牛腿
reg(k, "柜台")
