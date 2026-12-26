"""第四批（器物、练武、户外）：缸囤筐篓、灯烛、茶酒文房、挂轴、蒸笼砧板、梅花桩石锁石担沙袋、功德箱、马槽、石磨、晾晒、草垛柴垛。北面是正面。"""
import math
import numpy as np
from kit import Kit, Atlas
from batch3 import around, landscape   # 连带登记材质
GROUPS = {}; MODELS = []; OFFSET = {}
def atlas(n): GROUPS[n] = GROUPS.get(n) or Atlas(n); return GROUPS[n]
def reg(k, zh, off=(0, 0, 0)): MODELS.append((k.id, zh, k)); OFFSET[k.id] = off; return k
def weave(t, w, h):                    # 编篾：两宽一换，上下错
    return t + np.array([[(.8 if ((x // 2 + y // 2) % 2) else -.7) for x in range(w)] for y in range(h)])
def bands(n, d=-1.4): return lambda t, w, h: t + np.where(np.arange(h)[:, None] % n == n - 1, d, 0)

def ring(k, y0, y1, d, th, m, **q):     # 八边的圈口
    s = d * math.tan(math.pi / 8)
    for i in range(8):
        a = i * 45; r = d/2 - th/2; c = (8 + r*math.sin(math.radians(a)), 8 - r*math.cos(math.radians(a))); e = .012 * (i % 2); diag = i % 2
        hx, hz = (s/2, th/2) if a % 180 != 90 else (th/2, s/2)
        k.box((c[0]-hx, y0+e, c[1]-hz), (c[0]+hx, y1-e, c[1]+hz), m, grain=0 if hx > hz else 2, rot=("y", -45 if a % 180 == 45 else 45, (c[0], 8, c[1])) if diag else None, edge=False, **q)
# ---------- 缸、囤、筐 ----------
A = atlas("vessels")
def vat(k, m, prof):
    for y0, y1, d, t in prof: k.oct(8, 8, y0, y1, d, m, tone=t, edge=False)
k = Kit("water_vat", A); vat(k, "glaze", ((0, 2, 9.6, -.6), (2, 5, 12.2, 0), (5, 11, 14, .4), (11, 13, 13, 0)))
ring(k, 13, 14.6, 14, 1.8, "glaze", tone=1.2); k.oct(8, 8, 13, 13.7, 11, "teal", tone=1.4, edge=False)
k.box((6, 13.2, 6), (10, 15.4, 10), "pale", tone=.3); k.box((7.4, 14.6, 10), (8.6, 15.6, 18), "pale", grain=2, tone=.6); reg(k, "水缸")
k = Kit("rice_jar", A); vat(k, "pot", ((0, 2, 8.6, -.6), (2, 8, 11.6, 0), (8, 10.4, 10, .3))); k.oct(8, 8, 10.4, 11.8, 11, "brown", tone=.4); k.box((6.4, 11.8, 7.3), (9.6, 13, 8.7), "walnut", grain=0)
k.box((6.4, 4.3, 1.9), (9.6, 7.5, 2.25), "paper_r", rot=("z", 45, (8, 5.9, 2)), only=("north",)); reg(k, "米缸")
k = Kit("grain_bin", A)
for y0, y1, d, t in ((0, 1.6, 15, -.8), (1.6, 14, 14.2, 0), (14, 15.4, 15, .4)):
    k.oct(8, 8, y0, y1, d, "mat", tone=t, edge=False)
for y in (5, 10): k.oct(8, 8, y, y+.8, 14.6, "bamboo", tone=-1, edge=False)
k.box((2.6, 15.4, 2.6), (13.4, 16.8, 13.4), "straw", tone=.8, edge=False); k.box((4.6, 16.8, 4.4), (11.6, 18.2, 11.4), "straw", tone=1.2, edge=False, rot=("y", 22.5, (8, 17, 8)))
k.box((10, 15.6, 5), (13, 18.6, 8.6), "bamboo", tone=.4, rot=("z", 22.5, (11, 17, 7))); reg(k, "粮囤")
k = Kit("woven_basket", A); P = around(weave)
k.box((3.4, 0, 3.4), (12.6, 1, 12.6), "bamboo", tone=-1)
for y0, y1, r in ((1, 4, 4.8), (4, 8, 5.4)):
    for a, b in (((8-r, y0, 8-r), (8+r, y1, 9-r)), ((8-r, y0, 7+r), (8+r, y1, 8+r)), ((8-r, y0, 9-r), (9-r, y1, 7+r)), ((7+r, y0, 9-r), (8+r, y1, 7+r))): k.box(a, b, "bamboo", paint=P, edge=False)
for a, b in (((2.2, 8, 2.2), (13.8, 9.2, 3.6)), ((2.2, 8, 12.4), (13.8, 9.2, 13.8)), ((2.2, 8, 3.6), (3.6, 9.2, 12.4)), ((12.4, 8, 3.6), (13.8, 9.2, 12.4))): k.box(a, b, "bamboo", tone=.9)
for x, z, c in ((5.4, 5.6, "straw"), (9.2, 6.2, "cloth_r"), (6.6, 9, "cloth_r"), (9.8, 9.8, "straw")): k.box((x-1.6, 5.4, z-1.6), (x+1.6, 8.4, z+1.6), c, tone=.6, rot=("y", 22.5, (x, 7, z)))
for z in (2.6, 12.6): k.box((5.6, 9.2, z), (6.4, 12, z+.8), "rope", grain=1); k.box((9.6, 9.2, z), (10.4, 12, z+.8), "rope", grain=1); k.box((5.6, 12, z), (10.4, 12.8, z+.8), "rope", grain=0)
reg(k, "箩筐")

# ---------- 蒲团 ----------
k = Kit("rush_cushion", atlas("cushion"))
for y0, y1, d, t in ((0, 1.4, 12.6, -.8), (1.4, 3, 13.4, 0), (3, 4, 11.4, .5), (4, 4.3, 7, -.4), (4.3, 4.5, 3, 1)): k.oct(8, 8, y0, y1, d, "mat", tone=t, edge=False)
reg(k, "蒲团")

# ---------- 灯烛 ----------
A = atlas("lights")
def flame(k, x, y, z, s=1): k.box((x-.7*s, y, z-.7*s), (x+.7*s, y+1.6*s, z+.7*s), "ember", tone=1.6, edge=False, name="glow"); k.box((x-.35*s, y+1.6*s, z-.35*s), (x+.35*s, y+2.8*s, z+.35*s), "warm", tone=2, edge=False, name="glow")
for lit in (True, False):
    e = "" if lit else "_out"; z_ = "" if lit else "（灭）"
    k = Kit("candle_stand" + e, A)     # 落地烛台，三头
    k.oct(8, 8, 0, 1.4, 8, "iron", tone=-.4); k.box((7.3, 1.4, 7.3), (8.7, 20, 8.7), "iron", grain=1, tone=.4)
    for y in (6, 12.6): k.box((6.7, y, 6.7), (9.3, y+1, 9.3), "brass", tone=.6)
    k.box((1.6, 17, 7.5), (14.4, 18, 8.5), "iron", grain=0, tone=.6)
    for x, y in ((2.4, 18), (8, 20), (13.6, 18)):
        k.box((x-1.8, y, 6.2), (x+1.8, y+.8, 9.8), "brass"); h = 4 if x != 8 else 5; k.box((x-.9, y+.8, 7.1), (x+.9, y+.8+h, 8.9), "cloth_r", grain=1, tone=.6)
        if lit: flame(k, x, y+.8+h, 8, .9)
        else: k.box((x-.15, y+.8+h, 7.85), (x+.15, y+1.8+h, 8.15), "soot", edge=False)
    reg(k, "落地烛台" + z_)
    k = Kit("oil_lamp" + e, A)         # 案头油灯
    k.oct(8, 8, 0, 1.2, 6, "pot", tone=-.4); k.box((7, 1.2, 7), (9, 5.6, 9), "pot", grain=1); k.box((6.4, 3, 6.4), (9.6, 3.9, 9.6), "pot", tone=.6)
    k.oct(8, 8, 5.6, 6.6, 7, "pot"); 
    ring(k, 6.6, 7.6, 7, 1, "pot", tone=.7)
    k.box((5.6, 6.6, 5.8), (10.4, 7.1, 10.2), "glaze", only=("up",), tone=.6); k.box((7.6, 7, 4.2), (8.4, 7.7, 7), "linen", grain=2, tone=-1)
    if lit: flame(k, 8, 7.6, 4.8, .9)
    else: k.box((7.7, 7.6, 4.2), (8.3, 8.2, 4.8), "soot")
    reg(k, "油灯" + z_)
    k = Kit("stone_lamp" + e, A); S = "stone"   # 石灯，一格半高
    k.box((3, 0, 3), (13, 2, 13), S, tone=-.5); k.oct(8, 8, 2, 3.4, 8, S, tone=.4); k.oct(8, 8, 3.4, 10, 4.4, S); k.oct(8, 8, 10, 11.6, 9, S, tone=.5)
    k.box((4.6, 11.6, 4.6), (11.4, 12.6, 11.4), S)
    for x in (4.6, 9.9):
        for z in (4.6, 9.9): k.box((x, 12.6, z), (x+1.5, 17, z+1.5), S, grain=1)
    k.box((5.4, 12.6, 5.4), (10.6, 17, 10.6), "warm" if lit else "paper", edge=False, tone=1 if lit else -.4, skip="up down", name="glow" if lit else None)
    k.box((2.6, 17, 2.6), (13.4, 18.4, 13.4), S, tone=.2); k.box((4, 18.4, 4), (12, 19.8, 12), S, tone=.5); k.box((5.8, 19.8, 5.8), (10.2, 21, 10.2), S, tone=.7); k.box((7, 21, 7), (9, 23.4, 9), S, tone=1)
    reg(k, "石灯" + z_)

# ---------- 案头小件 ----------
A = atlas("tabletop")
def cup(k, x, z, m, s=1.1, h=1.5): k.box((x-s, 0, z-s), (x+s, h, z+s), m, tone=.6, skip="up"); k.box((x-s+.3, h-.4, z-s+.3), (x+s-.3, h-.35, z+s-.3), "glaze", only=("up",), tone=1, edge=False)
def on(k, y, n):                       # 从第 n 块起整体抬高
    for e in k.els[n:]:
        e["a"][1] += y; e["b"][1] += y
        if e["rot"]: r = e["rot"]; e["rot"] = (r[0], r[1], (r[2][0], r[2][1]+y, r[2][2]))
k = Kit("tea_set", A); k.box((1.6, 0, 3), (14.4, 1, 13), "walnut", grain=0, tone=.4)
for a, b in (((1.6, 1, 3), (14.4, 1.7, 3.7)), ((1.6, 1, 12.3), (14.4, 1.7, 13)), ((1.6, 1, 3.7), (2.3, 1.7, 12.3)), ((13.7, 1, 3.7), (14.4, 1.7, 12.3))): k.box(a, b, "walnut", tone=.9)
n = len(k.els); k.oct(9.4, 9.4, 0, 3.6, 4.6, "clayb", tone=.6); k.box((8, 3.6, 8), (10.8, 4.2, 10.8), "clayb", tone=1.2); k.box((9, 4.2, 9), (9.8, 5, 9.8), "clayb", tone=.4)
k.box((5.6, 2, 9), (7.4, 2.9, 9.8), "clayb", tone=.8, rot=("z", -22.5, (7.4, 2.4, 9.4))); k.box((11.6, 2.9, 9), (13, 3.6, 9.8), "clayb"); k.box((12.4, 1, 9), (13, 2.9, 9.8), "clayb"); k.box((11.6, .6, 9), (12.6, 1.2, 9.8), "clayb")
for x, z in ((4, 5.6), (7.4, 5.4), (10.8, 5.8)): cup(k, x, z, "plaster")
on(k, 1, n); reg(k, "茶具")
k = Kit("wine_set", A)
k.oct(10, 9.6, 0, 3.4, 4.8, "steel", tone=-.6); k.box((8.8, 3.4, 8.4), (11.2, 5.6, 10.8), "steel", grain=1); k.box((8.2, 5.6, 7.8), (11.8, 6.4, 11.4), "steel", tone=.8); k.box((9.2, 6.4, 8.8), (10.8, 7.2, 10.4), "cloth_r")
k.box((7, 1.8, 9.2), (7.9, 5.4, 10), "steel", grain=1, rot=("z", 22.5, (7.6, 1.8, 9.6))); k.box((12.2, 1.4, 9.2), (13.6, 2, 10), "steel"); k.box((13, 2, 9.2), (13.6, 4.4, 10), "steel"); k.box((11, 4.2, 9.2), (13.6, 4.8, 10), "steel")
for x, z in ((3.6, 6), (7.4, 4.6)): cup(k, x, z, "steel", 1, 1.7)
k.oct(11.8, 4.4, 0, .8, 4.4, "plaster", tone=.4)
for x, z in ((11, 4), (12.4, 3.8), (11.8, 5.2)): k.box((x-.5, .8, z-.5), (x+.5, 1.5, z+.5), "brown", tone=1.5)
reg(k, "酒具")
k = Kit("writing_set", A)
k.box((.8, 0, 3), (9.6, .3, 13.6), "paper", grain=2, tone=.8, edge=False); k.box((1, .3, 3.2), (9.4, .32, 13.4), "ink", only=("up",), edge=False, paint={"up": lambda t, w, h: np.array([[4 if x % 2 == 1 and y % 8 != 7 and y < h - 2 and (x*7+y*5) % 11 > 1 and x < 7 else 0 for x in range(w)] for y in range(h)], float)})
for z in (2.6, 13): k.box((.6, .3, z), (9.8, 1.1, z+.9), "walnut", grain=0, tone=.9)
k.box((11, 0, 9), (15, 1.4, 13.6), "tile", tone=.6); k.box((11.7, 1.4, 9.7), (14.3, 1.45, 11.9), "soot", only=("up",), edge=False)
k.box((12.6, 0, 3.4), (13.4, 1, 5.6), "teal"); k.box((11.4, 0, 3.4), (12.6, 1.6, 4.4), "teal", tone=.6); k.box((13.4, 0, 3.4), (14.8, 2, 4.4), "teal", tone=.9)       # 笔山
k.box((11.9, 1.6, 1.6), (12.4, 2.1, 8), "bamboo", grain=2, tone=1); k.box((11.8, 1.5, .4), (12.5, 2.2, 1.7), "soot")
k.oct(12.6, 14.8-.4, 0, .01+.6, 2, "tile"); reg(k, "文房四宝")
k = Kit("steamer_stack", A)
for i in range(3): k.oct(8, 8, i*3.4, i*3.4+3, 12.4, "bamboo", tone=(.0, .5, .2)[i], edge=False); k.oct(8, 8, i*3.4+2.4, i*3.4+3.4, 12.8, "bamboo", tone=-1.2, edge=False)
k.oct(8, 8, 10.2, 11.4, 12.4, "straw", tone=.6, edge=False); k.oct(8, 8, 11.4, 12.4, 8, "straw", tone=1, edge=False); k.box((6.6, 12.4, 7.4), (9.4, 13.4, 8.6), "bamboo", tone=-.6); reg(k, "蒸笼")
k = Kit("cutting_board", A)
k.oct(8, 8.4, 0, 2.6, 12, "pale", tone=.4); k.box((9.6, 2.6, 4), (10, 5.4, 10), "steel", tone=.6, grain=2, rot=("y", 22.5, (10, 3, 8))); k.box((9.5, 3.8, 10), (10.1, 4.9, 13.4), "walnut", grain=2, rot=("y", 22.5, (10, 3, 8)))
for i, (x, z) in enumerate(((4.4, 6), (4.9, 7.3), (5.4, 8.6))): k.box((x, 2.6, z), (x+3, 3.4, z+.9), "linen", tone=.8); k.box((x+3, 2.6, z), (x+4, 3.3, z+.9), "teal", tone=1.4)
k.box((4, 2.6, 10.4), (6.6, 4, 12.6), "cloth_r", tone=1, rot=("y", 22.5, (5, 3, 11))); reg(k, "砧板")

# ---------- 挂轴：背贴墙（南），两格高 ----------
A = atlas("hanging_scroll")
def blossom(t, w, h):                  # 折枝花鸟
    t[:] = 1
    for i in range(h): 
        x = int(1 + i*.36 + (i % 5 == 0)); y = h-1-i
        if 4 < i < h*.8 and x < w: t[y, x] = 4; t[y, min(w-1, x+1)] = 3 if i < 12 else 1
    for x, y in ((3, 13), (6, 9), (4, 6), (7, 4), (2, 10), (8, 12)):
        if y < h: t[y, x] = 5; t[y-1, x] = 5; t[y, min(w-1, x+1)] = 5; t[max(0, y-2), x] = 7
    for x, y in ((5, 15), (1, 14), (8, 7), (3, 4)): t[y, x:x+2] = 6
    t[2, 1:4] = 4; t[3, 2:5] = 3; t[3, 4] = 7; t[1, 1] = 4; t[4, 3] = 4; t[-3:-1, -3:-1] = 5; return t
for id, zh, pic, m in (("landscape", "山水", landscape(0, 10), "teal"), ("blossom", "花鸟", blossom, "brown"), ("blank", "空白", lambda t, w, h: t*0+1, "indigo")):
    k = Kit(f"hanging_scroll_{id}", A)
    k.box((1.6, 1, 15.3), (14.4, 29.4, 15.9), m, edge=False, tone=.4, skip="south", paint={"north": lambda t, w, h: np.clip(t, 3, 4.6)}); k.box((3, 5.4, 15.2), (13, 23.6, 15.3), "ink", edge=False, only=("north",), paint={"north": pic})
    for y in (4.6, 23.6): k.box((3, y, 15.2), (13, y+.8, 15.35), "gild", only=("north",), tone=.4)
    k.box((1.2, 29.4, 14.9), (14.8, 30.4, 16), "walnut", grain=0); k.box((.6, 0, 14.5), (15.4, 1.6, 16), "walnut", grain=0, tone=.4)
    for x in (0, 15): k.box((x, .1, 14.6), (x+1, 1.5, 15.9), "linen" if id != "blossom" else "gild", tone=.6)
    for x, a in ((7.8, 1), (4.4, -1)): k.box((x, 30.6, 15.3), (x+3.8, 30.9, 15.6), "rope", rot=("z", -22.5*a, (8, 31.2, 15.4)), edge=False)
    for x in (4.6, 10.8): k.box((x, 23.8, 15.1), (x+.6, 29.4, 15.3), "gild" if id == "landscape" else "linen", grain=1, edge=False)
    reg(k, f"挂轴（{zh}）")

# ---------- 练武 ----------
A = atlas("training")
def stake(k, top):
    k.oct(8, 8, 0, 16 if not top else 15, 6.4, "brown", tone=.2)
    if top: k.oct(8, 8, 14, 16, 7, "rope", tone=-.4, edge=False); k.oct(8, 8, 15.8, 16.1, 5.6, "pale", tone=.8, edge=False)
k = Kit("plum_stake", A); stake(k, False); reg(k, "梅花桩（下段）")
k = Kit("plum_stake_top", A); stake(k, True); reg(k, "梅花桩")
S = "stone"
k = Kit("stone_barbell", A)            # 两格长
for x in (1, 27): k.oct_x(6, 8, x, x+4, 12, S, tone=.1); k.oct_x(6, 8, x-.5, x+4.5, 6, S, tone=-.7)
for x0, x1 in ((-1, 16), (16, 33-1)): k.box((x0, 5, 7), (x1, 7, 9), "pale", grain=0, tone=.3)
for x in (10, 18): k.box((x, 4.8, 6.8), (x+4, 7.2, 9.2), "hide", grain=0); 
reg(k, "石担")
k = Kit("sand_bag", A)                 # 吊在梁下的沙袋，两格高（上一格是绳）
k.oct(8, 8, 1, 17, 8.6, "hide", tone=.2, edge=False); k.oct(8, 8, 0, 1, 7, "hide", tone=-1); k.oct(8, 8, 17, 18.4, 6, "hide", tone=-.6)
for y in (4, 12.6): k.oct(8, 8, y, y+1.4, 9, "rope", tone=-.4, edge=False)
k.box((5.6, 7, 3.4), (10.4, 11.4, 3.8), "linen", tone=-.6); k.box((7.3, 18.4, 7.3), (8.7, 32, 8.7), "rope", grain=1, edge=False); k.box((6.4, 18.4, 6.4), (9.6, 20, 9.6), "rope", tone=.6); k.box((6.6, 30.6, 6.6), (9.4, 32, 9.4), "iron"); reg(k, "沙袋")

# ---------- 庙宇、户外 ----------
A = atlas("yard")
k = Kit("merit_box", A); W = "red"
k.box((1.4, 0, 3), (14.6, 1.8, 13), W, grain=0, tone=-.6); k.box((2, 1.8, 3.6), (14, 11.6, 12.4), W, grain=0); k.box((1.4, 11.6, 3), (14.6, 13, 13), W, grain=0, tone=.6)
k.box((5, 13, 7.4), (11, 13.05, 8.6), "soot", only=("up",), edge=False)
for x in (1.8, 12.8): k.box((x, 1.8, 3.4), (x+1.4, 11.6, 12.6), W, grain=1, tone=.4)
k.box((4.6, 3.4, 3.3), (11.4, 10, 3.6), "gild", tone=-.4, only=("north", "up", "down", "east", "west")); k.box((5.4, 4.2, 3.15), (10.6, 9.2, 3.3), W, tone=.4)
k.box((7.1, 10.2, 2.6), (8.9, 12.4, 3.6), "brass"); k.box((7.4, 8.4, 2.4), (8.6, 10.2, 3.2), "brass", tone=.8); reg(k, "功德箱")
k = Kit("feed_trough", A)              # 两格长
for x in (3, 25):
    for z, a in ((3.4, -22.5), (11, 22.5)): k.box((x, 0, z), (x+2, 7.6, z+1.6), "walnut", grain=1, rot=("x", a, (x, 7, z+.8)))
k.box((.6, 5, 4), (31.4, 6.2, 12), "brown", grain=0, tone=-.6)
for z in (3, 11.6): k.box((.6, 6.2, z), (31.4, 11, z+1.4), "brown", grain=0, tone=.2)
for x in (.2, 30.4): k.box((x, 5, 2.8), (x+1.4, 11.6, 13.2), "brown", grain=2, tone=.6)
k.box((1.6, 6.2, 4.4), (30.4, 9.2, 11.6), "straw", edge=False, tone=.2, only=("up",))
for x, z, a in ((4, 6, 22.5), (12, 8, -22.5), (20, 6, 45), (25, 8.4, -22.5)): k.box((x, 9, z), (x+4, 10.4, z+2.2), "straw", grain=0, tone=.9, rot=("y", a, (x+2, 9, z+1)))
reg(k, "马槽")
k = Kit("millstone", A)
k.oct(8, 8, 0, 6, 9, S, tone=-.8); k.oct(8, 8, 6, 8, 16, S, tone=.1); k.oct(8, 8, 8, 8.05, 14, "straw", tone=1, edge=False); k.oct(8, 8, 8, 11, 10.4, S, tone=-.3); k.oct(8, 8, 11.2, 14.4, 10.4, S, tone=.5)
k.box((5.4, 14.41, 6), (7, 14.45, 7.6), "soot", only=("up",), edge=False); k.box((12.4, 12, 7.2), (18, 13.4, 8.8), "brown", grain=0, tone=.6); k.box((16.4, 13.4, 7.4), (17.6, 17, 8.6), "pale", grain=1); reg(k, "石磨")
k = Kit("drying_pole", A)              # 两格长、两格高
for x in (.6, 30):
    for a in (22.5, -22.5): k.box((x, -.4, 7.4), (x+1.4, 24, 8.8), "bamboo", grain=1, tone=.2, rot=("x", a, (x, 21, 8.1)))
    k.box((x-.2, 20, 6.9), (x+1.6, 21.8, 9.3), "rope")
for x0, x1 in ((-1, 16), (16, 32)): k.box((x0, 21.8, 7.4), (x1, 23, 8.8), "bamboo", grain=0, tone=.8)
for x0, x1, y0, m, t in ((4, 12, 9, "indigo", 0), (14, 19, 12.4, "linen", 0), (21, 28, 7.6, "cloth_r", -.4)): k.box((x0, y0, 6.7), (x1, 23.2, 7.4), m, grain=1, tone=t); k.box((x0, y0+3, 8.8), (x1, 23.2, 9.5), m, grain=1, tone=t-.5); k.box((x0, 23, 6.7), (x1, 23.6, 9.5), m, tone=t+.6)
reg(k, "晾衣杆")
k = Kit("winnowing_tray", A)
for x, z in ((2.6, 2.6), (11.8, 2.6), (2.6, 11.8), (11.8, 11.8)): k.box((x, 0, z), (x+1.6, 7, z+1.6), "bamboo", grain=1, tone=-.4)
for z in (2.8, 12): k.box((1, 6.2, z), (15, 7.2, z+1.2), "bamboo", grain=0)
k.oct(8, 8, 7.2, 8.2, 16, "bamboo", tone=-.2, edge=False); k.oct(8, 8, 8.2, 9, 16.4, "bamboo", tone=.8, edge=False); k.oct(8, 8, 9, 9.06, 14.4, "straw", tone=.4, edge=False)
for x, z, w, c in ((5.4, 5.6, 4, "cloth_r"), (9.8, 6.4, 3.6, "straw"), (6.6, 10, 4.4, "straw"), (10.6, 10.4, 3, "cloth_r")): k.box((x-w/2, 9, z-1.6), (x+w/2, 9.8, z+1.6), c, edge=False, tone=.8, rot=("y", 22.5, (x, 9, z)))
reg(k, "晒谷匾")
A = atlas("stacks")
k = Kit("hay_stack", A)                # 圆草垛，两格高，草顶收尖
for y0, y1, d, t in ((0, 8, 20, -.6), (8, 14, 17.6, 0), (14, 19.4, 13.6, .4), (19.4, 24, 9.4, .7), (24, 28, 5, 1.1)): k.oct(8, 8, y0, y1, d, "straw", tone=t, edge=False)
for y0, y1, r, w, t in ((5.4, 19, 8.1, 10, .5), (16.6, 28.2, 4.1, 5.6, 1)):       # 四面斜披的草，盖住台阶
    for dx, dz, ax, an in ((0, -1, "x", 22.5), (0, 1, "x", -22.5), (1, 0, "z", 22.5), (-1, 0, "z", -22.5)):
        c = (8 + dx*r, (y0+y1)/2, 8 + dz*r); hx, hz = (w/2, 1.1) if dz else (1.1, w/2); k.box((c[0]-hx, y0, c[2]-hz), (c[0]+hx, y1, c[2]+hz), "straw", grain=1, tone=t + .3*(dx+dz), edge=False, rot=(ax, an, c))
for x, z, a in ((-1, -2, 22.5), (13, -1.6, -22.5)): k.box((x, 0, z), (x+3.6, 1.2, z+3), "straw", tone=.6, rot=("y", a, (x+2, 0, z+1)))
k.box((7.4, 26, 7.4), (8.6, 31.6, 8.6), "brown", grain=1); reg(k, "草垛")
k = Kit("firewood_pile", A)
rng = np.random.default_rng(4); y = 0
for r, n in enumerate((4, 4, 4, 3)):
    for i in range(n):
        x = (0.2 if n == 4 else 2.2) + i*3.95; h = 3.7; zz = rng.uniform(0, 1.2)
        k.box((x, y, .4+zz), (x+3.7, y+h, 14.4+zz), ("dark", "brown", "walnut")[rng.integers(0, 3)], grain=2, tone=rng.choice([0, .5, 1]), over={"north": "pale", "south": "pale"}, var=i % 3)
    y += 3.75
reg(k, "柴垛")

# ---------- 陷坑：木尖桩、虚掩草皮的枝架（草皮面由 emit3 补，用原版草方块贴图带群系色） ----------
A = atlas("traps")
k = Kit("sharp_stakes", A)
for i, (x, z, h, d, rot) in enumerate(((8, 8, 10, 2.6, None), (3.4, 3.8, 8, 2.2, ("x", 22.5)), (12.6, 3.6, 8.6, 2.2, ("z", -22.5)), (3.6, 12.4, 8.8, 2.2, ("z", 22.5)), (12.4, 12.4, 8, 2.2, ("x", -22.5)))):
    r = lambda: (rot[0], rot[1], (x, 0, z)) if rot else None
    k.box((x-d/2, 0, z-d/2), (x+d/2, h, z+d/2), "brown", grain=1, tone=(.2, -.4, .5, 0, -.2)[i], rot=r()); y = h
    for w, dy in ((.72, 1.8), (.44, 1.6), (.18, 1.4)): k.box((x-d*w/2, y, z-d*w/2), (x+d*w/2, y+dy, z+d*w/2), "pale", grain=1, tone=.6, rot=r(), edge=False); y += dy
for x, z, w in ((5.6, 7, 3), (9.4, 10.6, 2.4), (6.4, 1.6, 2.6)): k.box((x, 0, z), (x+w, .8, z+w), "brown", tone=-1, edge=False)
reg(k, "木尖桩")
k = Kit("false_turf", A)
for x in (2, 7.4, 12.6): k.box((x, 12.6, 0), (x+1.2, 13.8, 16), "brown", grain=2, tone=-.3)
for z in (3, 9, 13): k.box((0, 13.2, z), (16, 14.1, z+1), "brown", grain=0, tone=.3)
k.box((3, 15.9, 5), (9, 16.3, 5.6), "brown", grain=0, tone=.8, rot=("y", 22.5, (6, 16, 5.3))); k.box((10, 15.9, 10), (13.6, 16.3, 10.5), "brown", grain=0, tone=.4, rot=("y", -45, (11.8, 16, 10.2)))
reg(k, "虚掩草皮（枝架）")
