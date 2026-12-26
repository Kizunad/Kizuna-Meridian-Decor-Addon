"""第三批（构件和家具）：铺首、布帘、纸窗、红宫墙、白石台基、罗汉床、架子床、座屏、衣架、梳妆台、曲尺柜、当铺高柜、供桌。北面是正面。"""
import math
import numpy as np
import kit
from kit import Kit, Atlas, H
import batch2                          # 借它登记的材质
kit.MAT.update({
    "wallred": (H("5a1c18 6a221c 782920 853126 903a2c 9b4635 a85843"), "stone", 3.4),   # 宫墙抹灰
    "brick":   (H("4b4d4f 595b5d 66696b 737678 808385 8e9193 9da0a1"), "stone", 3.2),   # 磨砖
    "warm":    (H("b8792c cf9238 e2ab4b efc263 f7d582 fce5a6 fff2c9"), "cloth", 4.0),   # 灯照着的窗纸
    "indigo":  (H("17243a 1f3049 293d59 344b69 425b79 546d8a 6c839c"), "cloth", 3.2),
    "mat":     (H("6f6233 82743f 95864b a79858 b8a967 c7ba7b d6cb93"), "rope", 3.4),    # 席子
    # 画心：0 宣纸亮 1 宣纸 2 淡墨 3 中墨 4 浓墨 5 朱 6 石绿 7 赭
    "ink":     (H("e6dcc0 d8ccab b3a98c 857d69 45413a a23327 5b7d5c 9a7446"), "cloth", 0),
})
GROUPS = {}; MODELS = []; OFFSET = {}
def atlas(n): GROUPS[n] = GROUPS.get(n) or Atlas(n); return GROUPS[n]
def reg(k, zh, off=(0, 0, 0)): MODELS.append((k.id, zh, k)); OFFSET[k.id] = off; return k
def bricks(n=4, m=8):
    """砖缝：每 n 行一道横缝，竖缝错开。"""
    def p(t, w, h):
        t = np.clip(t, 2.2, 4.6)
        for y in range(h):
            r = y // n
            if y % n == n - 1: t[y] = .6
            else: t[y, [x for x in range(w) if (x + r * m // 2) % m == m - 1]] = .8
        return t
    return p
SIDES = ("north", "south", "east", "west")
def around(f): return {s: f for s in SIDES}

# ---------- 铺首：背贴墙（南） ----------
k = Kit("door_knocker", atlas("knocker")); G = "gild"
for w, h, z, t in ((9, 6, 15.2, -.8), (6, 9, 15.25, -.8), (7.6, 7.6, 14.9, 0)): k.box((8-w/2, 9.5-h/2, z), (8+w/2, 9.5+h/2, 16), G, tone=t, skip="south")
k.box((5.6, 9.6, 13.8), (10.4, 12.4, 15), G, tone=.4); k.box((6.2, 7.2, 13.2), (9.8, 9.8, 15), G)                 # 额、吻
for x in (5.2, 9): k.box((x, 11.6, 13.3), (x+1.8, 12.9, 14.6), G, tone=1); k.box((x+.5, 10.4, 13.4), (x+1.3, 11.2, 14), "soot", edge=False)   # 眉、眼
for x, a in ((4.2, 22.5), (10.6, -22.5)): k.box((x, 12.4, 14.4), (x+1.2, 15, 15.6), G, tone=.6, rot=("z", a, (x+.6, 12.4, 15)))        # 角
k.box((7.2, 8.8, 12.6), (8.8, 10.2, 13.6), G, tone=.9); k.box((6.4, 7.6, 12.9), (9.6, 8.2, 13.4), "soot", edge=False)
for i in range(8):                     # 门环
    a = i * 45; c = (8 + 3.1*math.sin(math.radians(a)), 5 - 3.1*math.cos(math.radians(a))); f = (a + 90) % 180 - 90; hz = 1.45
    g = f if abs(f) <= 45 else 0; hx, hy = (hz, .5) if abs(f) <= 45 else (.5, hz)
    k.box((c[0]-hx, c[1]-hy, 12.8+.02*(i % 2)), (c[0]+hx, c[1]+hy, 13.8-.02*(i % 2)), "brass", tone=.6, rot=("z", g, (c[0], c[1], 13.3)) if g else None)
reg(k, "兽面铺首")

# ---------- 布帘：垂着、撩起 ----------
A = atlas("curtain")
def rod(k): k.box((0, 14.2, 7.2), (16, 15.6, 8.8), "walnut", grain=0)
k = Kit("cloth_curtain", A); rod(k)
for i, (x0, x1, z, t) in enumerate(((.4, 4.4, 7.3, -.3), (4.2, 7.9, 7.7, .4), (8.1, 11.8, 7.3, .2), (11.6, 15.6, 7.7, -.4))):
    k.box((x0, (.6, 0, .2, .7)[i], z), (x1, 14.6, z+.9), "indigo", grain=1, tone=t); k.box((x0+.8, 13.6, 6.9), (x0+2.2, 16, 9.1), "linen", tone=-.6)
    k.box((x0, (.6, 0, .2, .7)[i]+1, z-.06), (x1, (.6, 0, .2, .7)[i]+2, z+.96), "linen", edge=False)
reg(k, "布帘（垂下）")
k = Kit("cloth_curtain_drawn", A); rod(k)
for i, (x0, x1, y0, z, t) in enumerate(((.2, 2.8, 0, 7, -.3), (1.6, 4.2, .6, 7.5, .5), (3.2, 5.4, 6.6, 7.1, 0), (5, 7.4, 9, 7.5, .4), (7, 10, 11, 7.1, -.2), (9.6, 13, 12.4, 7.5, .3), (12.6, 15.8, 13, 7.1, 0))):
    k.box((x0, y0, z), (x1, 14.6, z+1.3), "indigo", grain=1, tone=t)
for x in (.8, 5.4, 9.6, 13.4): k.box((x, 13.6, 6.8), (x+1.4, 16, 9.2), "linen", tone=-.6)
k.box((0, 5.6, 6.5), (4.6, 7, 9.2), "linen"); k.box((3.8, 3.2, 6.7), (4.6, 5.6, 7.3), "linen", tone=-.5); reg(k, "布帘（撩起）")

# ---------- 纸窗：暗着、透光 ----------
A = atlas("paper_window")
for lit in (False, True):
    k = Kit("paper_window" + ("_lit" if lit else ""), A); W = "walnut"
    for y in (0, 14.4): k.box((0, y, 6), (16, y+1.6, 10), W, grain=0, tone=.3)
    for x in (0, 14.4): k.box((x, 1.6, 6), (x+1.6, 14.4, 10), W, grain=1)
    k.box((1.6, 1.6, 7.7), (14.4, 14.4, 8.3), "warm" if lit else "paper", edge=False, tone=1 if lit else 0, only=("north", "south"), name="glow" if lit else None)
    for x in (4.3, 11): k.box((x, 1.6, 7), (x+.7, 14.4, 9), W, grain=1, tone=.4)
    for y in (4.3, 11): k.box((1.6, y, 7.03), (14.4, y+.7, 8.97), W, grain=0, tone=.4)
    for a, b in (((7.65, 1.6), (8.35, 4.3)), ((7.65, 11.7), (8.35, 14.4))): k.box((a[0], a[1], 7.05), (b[0], b[1], 8.95), W, grain=1, tone=.4)
    for a, b in (((1.6, 7.65), (4.3, 8.35)), ((11.7, 7.65), (14.4, 8.35))): k.box((a[0], a[1], 7.05), (b[0], b[1], 8.95), W, grain=0, tone=.4)
    for x in (6.3, 9): k.box((x, 6.3, 7.06), (x+.7, 9.7, 8.94), W, grain=1, tone=.4)
    for y in (6.3, 9): k.box((6.3, y, 7.08), (9.7, y+.7, 8.92), W, grain=0, tone=.4)
    reg(k, "纸窗（点灯）" if lit else "纸窗")

# ---------- 红宫墙 ----------
A = atlas("palace_wall")
def plaster(seed, foot=False):         # 抹灰：成片的深浅，几道抹子印，雨水顺墙往下挂；墙脚返潮。左右上下都接得上
    def p(t, w, h):
        rng = np.random.default_rng(seed); g = rng.normal(size=(h, w))
        for _ in range(3): g = (g + np.roll(g, 1, 0) + np.roll(g, -1, 0) + 1.6 * np.roll(g, 1, 1) + 1.6 * np.roll(g, -1, 1)) / 6.2
        g -= g.mean(1, keepdims=True); g -= g.mean(0)     # 抹平行列，铺成大墙不显横条
        t[:] = 3.1 + np.clip(g / g.std(), -1.6, 1.6) * .55
        for _ in range(3): x, y, a = rng.integers(0, w), rng.integers(0, h), rng.integers(3, 6); t[y, [(x + i) % w for i in range(a)]] += .5
        for x in rng.choice(w, 2, replace=False): a = rng.integers(0, h); t[[(a + i) % h for i in range(rng.integers(6, 11))], x] -= .6
        if foot:
            for x in range(w): n = 2 + int(rng.integers(0, 3)); t[-n:, x] -= 1.2; t[-1, x] -= .8
        return t
    return p
k = Kit("palace_wall", A); k.box((0, 0, 0), (16, 16, 16), "wallred", edge=False, paint={s: plaster(5 if s in ("north", "south") else 5) for s in SIDES}); reg(k, "红宫墙")
k = Kit("palace_wall_foot", A); k.box((0, 0, 0), (16, 9, 16), "brick", edge=False, paint=around(bricks(3, 8)), skip="up")
k.box((0, 9, 0), (16, 10, 16), "brick", edge=False, tone=1.2); k.box((0, 10, 0), (16, 16, 16), "wallred", edge=False, paint=around(plaster(9, True)), skip="down"); reg(k, "红宫墙墙脚")

# ---------- 白石台基（须弥座一层） ----------
A = atlas("terrace"); M = "marble"
LAY = ((0, 2.4, 0, -.6), (2.4, 4.4, .7, .2), (4.4, 5.6, 1.6, -.2), (5.6, 10.4, 2.6, -.4), (10.4, 11.6, 1.6, -.2), (11.6, 13.6, .7, .3), (13.6, 16, 0, .6))   # 上下枋、枭、束腰
SCROLL = (".###....", "#...#...", "#.#..#..", "..#...##", "##......")
def relief(rows, ox=0, base=2.8):       # 浮雕：# 高 + 次高 o 坑；右下压一道影
    def p(t, w, h):
        at = lambda x, y: rows[y][(x + ox) % len(rows[0])] if 0 <= y < len(rows) else "."
        for y in range(h):
            for x in range(w):
                c = at(x, y); t[y, x] = {"#": 5, "+": 3.8, "o": .6}.get(c, 1.5 if x and at(x-1, y-1) in "#+" else base)
        return t
    return p
carve = relief(SCROLL)
def layers(k, x1=None, corner=False):
    for i, (y0, y1, d, t) in enumerate(LAY):
        P = around(carve) if i == 3 else None
        k.box((d if corner else 0, y0, d), (16, y1, 16), M, grain=0, tone=t, paint=P, edge=i in (0, 6), skip="" if i in (0, 6) else ("up down" if i == 3 else ""))
k = Kit("terrace_edge", A); layers(k)
for x in (0, 14.6): k.box((x, 5.6, 1.9), (x+1.4, 10.4, 2.8), M, grain=1, tone=.6, skip="south")
reg(k, "白石台基")
k = Kit("terrace_corner", A); layers(k, corner=True)
k.box((1.7, 5.6, 1.7), (3.6, 10.4, 3.6), M, grain=1, tone=.7)
reg(k, "白石台基转角")
k = Kit("terrace_inner_corner", A)     # 阴角：两面往里拐，只有西北那一小角是空的
for i, (y0, y1, d, t) in enumerate(LAY):
    if d == 0: k.box((0, y0, 0), (16, y1, 16), M, grain=0, tone=t); continue
    P = around(carve) if i == 3 else None
    k.box((d, y0, 0), (16, y1, 16), M, grain=0, tone=t, paint=P, edge=False); k.box((0, y0, d), (d, y1, 16), M, grain=0, tone=t, edge=False, skip="east")
reg(k, "白石台基阴角")
k = Kit("terrace_spout", A); layers(k)  # 螭首
k.box((5, 9.2, -5), (11, 14.2, 2), M, grain=2, tone=.3); k.box((5.6, 9.8, -9), (10.4, 12.6, -5), M, tone=.6); k.box((5.8, 8.2, -8), (10.2, 9.2, -3.4), M, tone=-.4)
k.box((6.6, 9.2, -8.6), (9.4, 9.8, -4), "soot", edge=False, tone=1); k.box((6.6, 12.6, -9.2), (9.4, 13.6, -7.4), M, tone=.9)
for x in (4.6, 9.8): k.box((x, 12.4, -5.4), (x+1.6, 14.6, -3.4), M, tone=.9); k.box((x+.1, 14, -3.4), (x+1.5, 15.6, 1), M, grain=2, tone=.2, rot=("x", 22.5, (8, 14, -3)))
for x in (4.2, 10.6): k.box((x, 9.6, -2.4), (x+1.2, 13, .6), M, tone=-.4)
reg(k, "白石螭首")
k = Kit("terrace_steps", A)
for i in range(4): k.box((0, 0 if i == 0 else 4*i, 4*i), (16, 4*i+4, 16), M, grain=0, tone=(-.2, .1, 0, .3)[i], skip="" if i == 0 else "down")
for i in range(4): k.box((0, 4*i+3, 4*i-.4), (16, 4*i+4.02, 4*i+1), M, grain=0, tone=.8, skip="south")
reg(k, "白石台阶")
DRAGON = (".............", "...#.#.......", "...####......", "..##o###.....", ".#######.....", "..##.####....", "......+###...", "..##..##+##..", ".####..####..", "..##..##+##..", ".....##+##...",
          "...###+##.##.", "..##+##..####", ".##+##....##.", ".####........", ".##+##..##...", "..##+##.####.", "...##+##.##..", ".##..####....", "####..###....", ".##....##....", "........#....", ".............")
k = Kit("terrace_ramp", A)              # 御路石：斜面跟台阶同坡
L = 16*math.sqrt(2); k.box((1.6, 8-1.2, 8-L/2), (14.4, 8, 8+L/2), M, grain=2, rot=("x", -45, (8, 8, 8)), paint={"up": relief(DRAGON[::-1])}, edge=False)
for x in (0, 14.4): k.box((x, 8-1.4, 8-L/2), (x+1.6, 8.6, 8+L/2), M, grain=2, rot=("x", -45, (8, 8, 8)), tone=.5)
for i in range(8): k.box((.05, max(0, 2*i-2), 2*i+1), (15.95, 2*i+.2, 16), M, grain=0, tone=-.4, skip="up", edge=False)
reg(k, "白石御路")

# ---------- 罗汉床：两格长，原点在西 ----------
k = Kit("luohan_bed", atlas("daybed")); W = "walnut"
k.box((.4, 5.6, 1), (31.6, 8, 15), W, grain=0, tone=.3); k.box((1.4, 8, 1.8), (30.6, 8.8, 13.6), "mat", grain=2, edge=False)
k.box((1, 4, 1.4), (31, 5.6, 2.4), W, grain=0, tone=-.3); k.box((1, 4, 13.6), (31, 5.6, 14.6), W, grain=0, tone=-.3)
for x in (.8, 28.8):
    for z in (1.2, 12.4): k.box((x, 0, z), (x+2.4, 5.8, z+2.4), W, grain=1); k.box((x-.3 if x < 9 else x+.3, 0, z-.3 if z < 5 else z+.3), (x+2.1 if x < 9 else x+2.7, 1.4, z+2.1 if z < 5 else z+2.7), W, tone=.5)
k.box((.4, 8, 13.8), (31.6, 16.4, 15), W, grain=0); k.box((8, 16.4, 13.85), (24, 18.4, 14.95), W, grain=0, tone=.5)     # 后围子
for x0, x1 in ((2, 9), (11, 21), (23, 30)): k.box((x0, 9.6, 13.5), (x1, 15.2, 15.2), "brown", grain=0, tone=.6)
for x in (.4, 30.4): k.box((x, 8, 1.4), (x+1.2, 14.2, 13.8), W, grain=2); k.box((x-.2, 9.4, 3.4), (x+1.4, 13, 12), "brown", grain=2, tone=.6)
k.box((12, 8.8, 4), (20, 9.6, 5), W); k.box((12, 8.8, 10.4), (20, 9.6, 11.4), W); k.box((11.2, 9.6, 3.4), (20.8, 11.6, 12), W, grain=0, tone=.9)   # 炕几
k.box((14.6, 11.6, 6.6), (17, 13.4, 9), "glaze", tone=1); k.box((18, 11.6, 6), (19.2, 12.4, 7.2), "plaster")
for x in (2, 26): k.box((x, 8.8, 9.6), (x+4, 11.8, 13.2), "cloth_r", grain=0); 
reg(k, "罗汉床")

# ---------- 架子床：两格长、两格高；床头在东 ----------
k = Kit("canopy_bed", atlas("canopy")); W = "red"
k.box((.2, 5, .4), (31.8, 7.4, 15.6), W, grain=0); k.box((1.4, 7.4, 1.4), (30.6, 9, 14.8), "linen", grain=0, edge=False)
k.box((1.4, 8.2, 1.2), (23, 9.9, 15), "indigo", grain=2); k.box((21, 9.8, 1.15), (23.4, 10.3, 15.05), "linen", grain=2, tone=.4); k.box((25.4, 9, 3), (29.6, 11, 13.4), "cloth_r", grain=2)
k.box((.8, 1.6, 1), (31.2, 5, 1.8), W, grain=0, tone=-.8)
for x in (4, 13, 22): k.box((x, 2.3, .8), (x+6, 4.3, 1.4), "gild", grain=0, tone=-.4)
for x in (.2, 30.2):
    for z in (.4, 14): k.box((x, 0, z), (x+1.6, 30, z+1.6), W, grain=1, tone=.4)
k.box((-.4, 30, -.2), (32, 31.6, 16), W, grain=0, tone=.6)
k.box((1.8, 26.4, .7), (30.2, 30, 1.3), W, grain=0, tone=-.4)
for x in (3.4, 12.2, 21): k.box((x, 27.2, .5), (x+7.6, 29.2, 1.5), "gild", grain=0)
for x0, x1, a, b in ((1.8, 5, 10, 26.4), (27, 30.2, 10, 26.4)): k.box((x0, a, .8), (x1, b, 1.9), "linen", grain=1); k.box((x0-.1, 15.6, .6), (x1+.1, 16.8, 2.1), "cloth_r")
k.box((1.8, 7.4, 14.4), (30.2, 30, 15), "linen", grain=1, tone=-.6)
for x in (.5, 30.7):
    for y in (10.4, 14.4): k.box((x, y, 2), (x+.9, y+.9, 14), W, grain=2, tone=.2)
    for z in (4.6, 7.6, 10.6): k.box((x+.1, 7.4, z), (x+.8, 14.4, z+.8), W, grain=1)
reg(k, "架子床")

# ---------- 座屏：两格宽两格高 ----------
def landscape(x0, total):              # 连着的一幅远山：x0 这块从整幅的第几列起
    def p(t, w, h):
        for x in range(w):
            u = x + x0; t[:, x] = 1
            for lev, base, amp, f, ph in ((2, .34, .13, .33, 1), (3, .52, .15, .27, 3.2), (4, .74, .09, .41, .6)):
                y = int(h * (base + amp * (math.sin(u*f+ph) + .5*math.sin(u*f*2.3+ph)))); t[max(0, y):y+max(2, int(h*(.12, .1, .08)[lev-2])), x] = lev
            t[int(h*.88):, x] = 1
        if x0 == 0: t[2:5, 4:7] = 5
        t[int(h*.92), 3:w-4] = 2; return t
    return p
k = Kit("seat_screen", atlas("seat_screen")); W = "walnut"
for x in (1, 29): 
    k.box((x, 0, 2.6), (x+2, 2.4, 13.4), W, grain=2, tone=.3); k.box((x+.1, 2.4, 4.6), (x+1.9, 5.6, 11.4), W, grain=2); k.box((x+.2, 2.4, 7), (x+1.8, 30.4, 9), W, grain=1, tone=.4)
    k.box((x+.4, 5.6, 5.8), (x+1.6, 9.4, 10.2), W, grain=1, tone=-.3)
k.box((3, 4, 7.2), (29, 5.6, 8.8), W, grain=0); k.box((3, 5.6, 7.5), (29, 9.4, 8.5), "brown", grain=0, tone=.2); k.box((3, 9.4, 7.2), (29, 11, 8.8), W, grain=0); k.box((3, 28.4, 7.2), (29, 30, 8.8), W, grain=0, tone=.3)
for x in (5, 14, 23): k.box((x, 6.5, 7.3), (x+4, 8.5, 8.7), "gild", grain=0)
k.box((3, 11, 7.7), (29, 28.4, 8.3), "ink", edge=False, paint={"north": landscape(0, 26), "south": landscape(9, 26)}, only=("north", "south"))
k.box((.8, 30.4, 6.6), (3.2, 31.6, 9.4), W, tone=.7); k.box((28.8, 30.4, 6.6), (31.2, 31.6, 9.4), W, tone=.7); reg(k, "座屏")

# ---------- 衣架：一格宽、两格高，搭着一件袍子 ----------
k = Kit("robe_rack", atlas("robe_rack"))
for x in (.8, 13.8): k.box((x, 0, 3), (x+1.4, 1.6, 13), W, grain=2); k.box((x+.1, 1.6, 7.3), (x+1.3, 26, 8.7), W, grain=1, tone=.3); k.box((x+.2, 1.6, 5.6), (x+1.2, 4.6, 10.4), W, grain=2, tone=-.3)
k.box((-.8, 26, 7), (16.8, 27.6, 9), W, grain=0, tone=.6); k.box((2.2, 9, 7.5), (13.8, 10.2, 8.5), W, grain=0)
for x in (-1.4, 16): k.box((x, 26.4, 6.8), (x+1.4, 28.6, 9.2), W, tone=.9)
k.box((3.4, 7, 6.2), (12.6, 27.9, 7.1), "indigo", grain=1); k.box((3.4, 11.4, 8.9), (12.6, 27.9, 9.8), "indigo", grain=1, tone=-.4); k.box((3.4, 27.5, 6.2), (12.6, 28.4, 9.8), "indigo", grain=0, tone=.6)
k.box((2.2, 15, 5.9), (4.4, 27.4, 7.2), "indigo", grain=1, tone=.4); k.box((11.6, 15, 5.9), (13.8, 27.4, 7.2), "indigo", grain=1, tone=-.5)
for x in (2.1, 11.5): k.box((x, 15, 5.8), (x+2.4, 16.6, 7.3), "linen")
k.box((7.3, 8, 6), (8.5, 27.9, 7.05), "linen", grain=1, tone=-.2); k.box((3.3, 7, 6.1), (12.7, 8.2, 7.2), "linen", grain=0, tone=-.4); k.box((3.4, 17.4, 5.95), (12.6, 19, 7.2), "cloth_r", grain=0); reg(k, "衣架")

# ---------- 梳妆台 ----------
k = Kit("dressing_table", atlas("dresser")); W = "red"
k.box((.4, 11, 2), (15.6, 12.4, 14.6), W, grain=0, tone=.6); k.box((1.2, 6.4, 3), (14.8, 11, 14), W, grain=0, tone=-.3)
for x in (1, 13.4):
    for z in (2.8, 12.6): k.box((x, 0, z), (x+1.6, 11, z+1.6), W, grain=1)
for x in (2.8, 8.2): k.box((x, 7.2, 2.6), (x+5, 10.2, 3.1), W, grain=0, tone=.7); k.box((x+2, 8.2, 2.2), (x+3, 9, 2.7), "brass", tone=.6)
k.box((4, 12.4, 9), (12, 13.4, 13), W, grain=0, tone=.3)                                     # 镜架
for x in (3.6, 11.4): k.box((x, 13.4, 10.2), (x+1, 20, 11.4), W, grain=1)
RM = ("x", 22.5, (8, 17.6, 10.8))
for w, h, t in ((8.2, 3.6, 0), (3.6, 8.2, 0), (6.4, 6.4, .2)): k.box((8-w/2, 17.6-h/2, 10.4+(.02 if w == 8.2 else 0)), (8+w/2, 17.6+h/2, 11.2), "brass", tone=t, rot=RM)
for w, h in ((6.6, 2.8), (2.8, 6.6), (5, 5)): k.box((8-w/2, 17.6-h/2, 10.26+w*.01), (8+w/2, 17.6+h/2, 10.4), "steel", tone=.8, rot=RM, only=("north",), edge=False)
k.box((1.4, 12.4, 5), (4.6, 14.4, 8), "cloth_r", tone=.3); k.box((1.2, 14.4, 4.8), (4.8, 15, 8.2), "gild"); k.box((10.6, 12.4, 4.4), (13, 13.6, 6.6), "plaster", tone=.6); k.box((11.2, 13.6, 5), (12.4, 14, 6), "cloth_r", tone=1)
k.box((6, 12.4, 4.6), (9.4, 12.8, 6), "brown", grain=0, tone=1.4); reg(k, "梳妆台")

# ---------- 曲尺柜转角、当铺高柜 ----------
A = atlas("counter")
k = Kit("shop_counter_corner", A)      # 客人在北、西两面；接北边一排往东、接西边一排往南
k.box((3.6, 0, 3.6), (16, 2, 16), "walnut", grain=0, tone=-.8); k.box((4.4, 2, 4.4), (16, 12, 16), "brown", grain=1, tone=-.2)
k.box((3.2, 12, 3.2), (16, 13.6, 16), "walnut", grain=0, tone=-.4); k.box((0, 13.6, 0), (16, 15, 16), "walnut", grain=0, tone=.4); k.box((-.8, 15, -.8), (16, 16, 16), "walnut", grain=0, tone=.9)
for v in (7.9, 11.9): k.box((v, 2, 4.32), (v+.4, 12, 4.4), "dark", grain=1, only=("north",), edge=False, tone=-1); k.box((4.32, 2, v), (4.4, 12, v+.4), "dark", grain=1, only=("west",), edge=False, tone=-1)
k.box((3.8, 2, 3.8), (5.6, 12, 5.6), "walnut", grain=1, tone=.4); k.box((13.8, 9.4, 1.4), (15.4, 13.6, 4.4), "walnut", grain=1, tone=.2); k.box((1.4, 9.4, 13.8), (4.4, 13.6, 15.4), "walnut", grain=1, tone=.2)
reg(k, "曲尺柜转角")
k = Kit("pawn_counter", A)             # 当铺高柜：柜面齐眉，上头一道木栅，中间留递当的口
k.box((0, 0, 3), (16, 3, 14), "stone", grain=0); k.box((0, 3, 4), (16, 18, 13), "dark", grain=1, tone=.8); k.box((0, 18, 2), (16, 19.6, 14.6), "walnut", grain=0, tone=.8)
for x in (1, 8.6): k.box((x, 5, 3.6), (x+6.4, 15.6, 4.1), "walnut", grain=1, tone=.1); k.box((x+1, 6.2, 3.4), (x+5.4, 14.4, 3.7), "dark", grain=1, tone=1.4)
k.box((0, 30.4, 7), (16, 32, 9.6), "walnut", grain=0, tone=.5); k.box((0, 26.4, 7.4), (16, 27.4, 9.2), "walnut", grain=0)
for x in (.2, 3, 12, 14.8): k.box((x, 19.6, 7.8), (x+1, 30.4, 8.8), "walnut", grain=1, tone=.3)
for x in (6, 9): k.box((x, 27.4, 7.8), (x+1, 30.4, 8.8), "walnut", grain=1, tone=.3)
k.box((12.6, 19.6, 10.6), (15, 21.6, 13), "brass", tone=.4); reg(k, "当铺高柜")

# ---------- 供桌：两格长，摆着香烛果品 ----------
k = Kit("offering_table", atlas("offering"))
W = "red"; k.box((.2, 14, 2), (31.8, 15.6, 14), W, grain=0, tone=.6)
for x in (.6, 29.4):
    for z in (2.4, 11.8): k.box((x, 0, z), (x+2, 14, z+1.8), W, grain=1)
k.box((2.6, 10.8, 2.9), (29.4, 14, 3.7), W, grain=0, tone=-.5); k.box((2.6, 10.8, 12.3), (29.4, 14, 13.1), W, grain=0, tone=-.5)
for x in (4, 12.6, 21.2): k.box((x, 11.6, 2.6), (x+6.8, 13.2, 3.2), "gild", grain=0)
k.box((10, 4.4, 1.6), (22, 15.7, 2.1), "cloth_r", grain=1); k.box((10, 4, 1.5), (22, 5.4, 2.2), "gild"); k.box((13.6, 8, 1.4), (18.4, 12, 1.7), "gild", tone=.3); k.box((10, 15.6, 1.6), (22, 15.9, 14), "cloth_r", grain=2)
k.box((13.4, 16.6, 6), (18.6, 19.6, 10.6), "brass", tone=.3); k.box((12.8, 19.6, 5.4), (19.2, 20.4, 11.2), "brass", tone=.8); k.box((13.6, 20.3, 6.2), (18.4, 20.45, 10.4), "ash", edge=False)
for x in (13.6, 17.2): k.box((x, 15.9, 6.2), (x+1.2, 16.6, 10.4), "brass", tone=-.6)
for x, h in ((15, 25), (15.8, 25.6), (16.6, 24.8)): k.box((x, 20.4, 8), (x+.4, h, 8.4), "cloth_r", edge=False); k.box((x, h, 8), (x+.4, h+.5, 8.4), "ember", tone=1, edge=False)
for x in (6, 24): k.box((x-1, 15.6, 7), (x+3, 16.6, 11), "brass"); k.box((x+.3, 16.6, 8.3), (x+1.7, 19.6, 9.7), "brass", tone=.6); k.box((x+.2, 19.6, 8.2), (x+1.8, 24, 9.8), "cloth_r", grain=1); k.box((x+.8, 24, 8.8), (x+1.2, 25, 9.2), "soot")
reg(k, "供桌")
