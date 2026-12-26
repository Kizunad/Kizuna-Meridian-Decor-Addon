"""第一批 ★：屋面、翘角、脊饰、斗拱、花窗、栏杆、八仙桌、凳、椅、酒坛、兵器架、木人桩。北面是正面。"""
import math
import numpy as np
from kit import Kit, Atlas
GROUPS = {}; MODELS = []      # (id, 中文名, kit)
def reg(k, zh): MODELS.append((k.id, zh, k)); return k
def atlas(n): GROUPS[n] = GROUPS.get(n) or Atlas(n); return GROUPS[n]
def swap_copy(k, start):
    """把 start 之后的元素沿对角线（x、z 互换）翻一份。"""
    sw = {"north": "west", "west": "north", "south": "east", "east": "south"}; ax = {"x": "z", "z": "x", "y": "y"}
    for e in k.els[start:]:
        f2 = {}; r = e["rot"]
        for f, (i, fl) in e["faces"].items():
            if f in sw: f2[sw[f]] = [i, not fl]
            else:
                im = k.atlas.rects[i]; f2[f] = [k.atlas.add(np.ascontiguousarray(im.transpose(1,0,2) if f == "up" else im[::-1, ::-1].transpose(1,0,2))), False]
        k.els.append(dict(a=e["a"][::-1], b=e["b"][::-1], name=e["name"], faces=f2, rot=r and (ax[r[0]], -r[1], tuple(r[2][::-1]))))

# ---------- 屋面 ----------
def courses(n, shade=None):
    """顺坡一片压一片：每片下沿亮、上端收进阴影。第 0 行是坡下。"""
    def p(t, w, h):
        for y in range(h):
            c = y * n / h; f = c - math.floor(c + 1e-6)
            t[y] += 1.3 if f < n / h * .99 else (-1.5 if f > 1 - n / h * 1.01 else 0)
        if shade: 
            for x in range(w): t[:, x] += shade(x, w)
        return t
    return p
def snap(dy, dz): return round(-math.degrees(math.atan2(dy, dz)) / 22.5) * 22.5
def plane(k, x0, x1, A, B, y0, y1, mat="tile", paint=None, **kw):
    """yz 面里 A(低) → B(高) 的斜板，y0..y1 是离坡面线的高。"""
    (za, ya), (zb, yb) = A, B; L = math.hypot(zb - za, yb - ya); c = ((za+zb)/2, (ya+yb)/2); ang = snap(yb-ya, zb-za)
    k.box((x0, c[1]+y0, c[0]-L/2), (x1, c[1]+y1, c[0]+L/2), mat, grain=2, rot=("x", ang, (8, c[1], c[0])), paint={"up": paint} if paint else None, edge=paint is None, **kw)
def cut(A, B, z):                      # 坡线在 z 处的点
    t = (z - A[0]) / (B[0] - A[0]); return (z, A[1] + t * (B[1] - A[1]))
def cover(k, x, A, B, n):
    plane(k, x-1.8, x+1.8, A, B, -.4, 1.3, paint=courses(n), skip="down")
    plane(k, x-1.15, x+1.15, A, B, 1.3, 2.1, "tile_hi", tone=.5, paint=courses(n), skip="down")
def pan(k, x0, x1, A, B, n, board=True):
    plane(k, x0, x1, A, B, -1.7, 0, paint=courses(n, lambda x, w: -1.1), skip="down" if board else ())
    if board: plane(k, x0, x1, A, B, -2.8, -1.7, "walnut", skip="up")
def disc(k, x, A, B):                  # 瓦当：筒瓦头的圆面
    (za, ya), (zb, yb) = A, B; ang = snap(yb-ya, zb-za); o = (8, ya, za)
    f = lambda w, h, z0, z1, m, **q: k.box((x-w/2, ya+.55-h/2, za+z0), (x+w/2, ya+.55+h/2, za+z1), m, rot=("x", ang, o), **q)
    f(4.6, 3, -.8, .4, "tile_hi"); f(3, 4.6, -.75, .4, "tile_hi"); f(1.6, 1.6, -1.2, -.8, "tile_hi", tone=1.4, edge=False)
def drip(k, x0, x1, xc, A, B):         # 滴水：两垄之间垂下来的如意头
    (za, ya), (zb, yb) = A, B
    for w, h0, h1 in ((2.6, 0, -2), (1.7, -2, -3.3), (.8, -3.3, -4.3)):
        a, b = max(x0, xc-w), min(x1, xc+w)
        if b > a: k.box((a, ya+h1, za-.5), (b, ya+h0, za+.2), "tile_hi", tone=-.3, var=0)
def rafters(k, A, B, xs):              # 椽子，出头刷旧绿
    for x in xs: plane(k, x-1.1, x+1.1, A, B, -4.9, -2.8, "red", over={"north": "teal"})
def run(k, P, Q, w, y0, y1, mat="tile", **kw): k.bar(P, Q, w, 1, mat, off=(y0, y1), **kw)
def ridge_run(k, P, Q, s=1.0):
    run(k, P, Q, 4.8*s, -1.5, 2.2*s, "tile"); run(k, P, Q, 3.4*s, 2.2*s, 4.2*s, "tile_hi", tone=-1); run(k, P, Q, 4.2*s, 4.2*s, 5.0*s, "tile_hi"); run(k, P, Q, 2.4*s, 5.0*s, 6.0*s, "tile_hi", tone=.5)
def dbox(k, t0, t1, w, y0, y1, mat, **kw):   # 沿 x=z 对角线放的块
    c, L = (t0+t1)/2, (t1-t0)*math.sqrt(2)
    k.box((c-w/2, y0, c-L/2), (c+w/2, y1, c+L/2), mat, grain=2, rot=("y", 45, (c, 8, c)), **kw)
def dridge(k, t0, t1, ya, yb, n):      # 斜脊：一片叠一片往上走
    d = (t1 - t0) / n
    for i in range(n):
        a = t0 + i*d; y = ya + (yb-ya) * (i+.5) / n; o = .3 if yb >= ya else 0
        dbox(k, a-o, a+d+.3-o, 4.8, y-2.4, y+2.4, "tile_hi", tone=-.9); dbox(k, a-o-.25, a+d, 3, y+2.4, y+4.3, "tile_hi", tone=.5)
S0, S1 = (0, 0), (16, 16)
E0, E1, E2 = (-1.5, 8 - 9.5*.41421), (8, 8), (16, 16)    # 檐口：下段放缓，出檐一格半像素
R = atlas("roof")

def base_slope(k, covers=(4, 12), x0=0, x1=16):
    pan(k, x0, x1, S0, S1, 4)
    for x in covers: cover(k, x, S0, S1, 4)
k = Kit("tile_roof_slope", R); base_slope(k); reg(k, "筒瓦坡面")

def hip_half(k):                       # 外转角的北坡半边：越往角上越短
    for a in range(0, 16, 4): pan(k, a, a+4, S0, cut(S0, S1, a+2.4), max(1, a//4 + .5), False)
    for a in (0, 8): plane(k, a, a+8, S0, cut(S0, S1, a+3), -2.8, -1.7, "walnut", skip="up")
    cover(k, 4, S0, cut(S0, S1, 4.5), 1); cover(k, 12, S0, cut(S0, S1, 12.5), 3)
k = Kit("tile_roof_hip", R); hip_half(k); swap_copy(k, 0); dridge(k, 0, 16, 0, 16, 6); reg(k, "筒瓦外转角")

def valley_half(k):                    # 内转角：越靠沟越短
    for a in range(0, 16, 4): pan(k, a, a+4, cut(S0, S1, a+1.6), S1, max(1, 4 - a//4 - .5))
    cover(k, 4, cut(S0, S1, 5.5), S1, 3); cover(k, 12, cut(S0, S1, 13.2), S1, 1)
k = Kit("tile_roof_valley", R); valley_half(k); swap_copy(k, 0)
[dbox(k, 2.667*i, 2.667*(i+1)+.3, 3.6, 2.667*i-1.6, 2.667*i+1.5, "tile_hi", tone=-1.4) for i in range(6)]; reg(k, "筒瓦天沟")

def eave_fascia(k, x0, x1): k.box((x0, .4, 0), (x1, 2.2, 1.2), "red", grain=0)
def base_eave(k, covers=(4, 12)):
    pan(k, 0, 16, E0, E1, 2); pan(k, 0, 16, E1, E2, 2)
    for x in covers: cover(k, x, E0, E1, 2); cover(k, x, E1, E2, 2); disc(k, x, E0, E1)
    for a, b, c in ((0, 2.2, 0), (5.8, 10.2, 8), (13.8, 16, 16)): drip(k, a, b, c, E0, E1)
    rafters(k, cut(E0, E1, .2), E1, (4, 12)); rafters(k, E1, E2, (4, 12)); 
k = Kit("tile_roof_eave", R); base_eave(k); reg(k, "檐口")

def main_ridge(k, y=0, x0=0, x1=16):
    B = lambda w, a, b, m="tile", **q: k.box((x0, y+a, 8-w/2), (x1, y+b, 8+w/2), m, grain=0, **q)
    B(9, -3.5, 1.2, tone=-.6); B(7.6, 1.2, 2.4, "tile_hi")
    lat = lambda t, w, h: np.where(np.add.outer(np.arange(h) * 1, np.arange(w)) % 4 == 0, t + 1.6, t - .8) if h > 3 else t
    B(4.4, 2.4, 7.4, tone=-.4, paint={"north": lat, "south": lat})
    B(6.4, 7.4, 8.6, "tile_hi"); B(4.4, 8.6, 9.8, "tile_hi"); B(2.6, 9.8, 10.5, "tile_hi", tone=.6)
def shifted(k, id, dy=0, dz=0):
    m = Kit(id, k.atlas); mv = lambda p: (p[0], p[1]+dy, p[2]+dz)
    m.els = [dict(e, a=list(mv(e["a"])), b=list(mv(e["b"])), rot=e["rot"] and (e["rot"][0], e["rot"][1], mv(e["rot"][2]))) for e in k.els]
    return m
k = Kit("wall_ridge", R); main_ridge(k); reg(k, "墙脊"); reg(shifted(k, "main_ridge_even", 0, 8), "正脊（双数进深，骑缝）")
def flipz(k, start, end=None):         # 把一段元素前后翻一份
    for e in k.els[start:end]:
        r = e["rot"]; g = {}
        for f, (i, fl) in e["faces"].items():
            if f in ("up", "down"): g[f] = [k.atlas.add(np.ascontiguousarray(k.atlas.rects[i][::-1])), fl]
            else: g[{"north": "south", "south": "north"}.get(f, f)] = [i, not fl]
        k.els.append(dict(e, a=[e["a"][0], e["a"][1], 16-e["b"][2]], b=[e["b"][0], e["b"][1], 16-e["a"][2]], faces=g,
                          rot=r and (r[0], r[1] if r[0] == "z" else -r[1], (r[2][0], r[2][1], 16-r[2][2]))))
k = Kit("main_ridge", R); H8 = (8, 8)
pan(k, 0, 16, S0, H8, 2); cover(k, 4, S0, H8, 2); cover(k, 12, S0, H8, 2); flipz(k, 0)
main_ridge(k, 8); reg(k, "正脊")
SADDLE = k

def barge(k, A, B): plane(k, -.05, 1.3, A, B, -8, -1.7, "red")   # 博风板
k = shifted(SADDLE, "main_ridge_end"); [e["a"].__setitem__(0, -.04) for e in k.els[-6:]]; barge(k, (0,0), (5.4,5.4)); n = len(k.els)-1; e = k.els[n]
k.els.append(dict(e, a=[-.03, e["a"][1], 16-e["b"][2]], b=[e["b"][0], e["b"][1], 16-e["a"][2]], rot=("x", 45, (8, e["rot"][2][1], 16-e["rot"][2][2])))); reg(k, "正脊端头")
k = Kit("main_ridge_hip_end", R)       # 四坡顶的脊端：西头也收一面小坡
pan(k, 0, 4, S0, (2.4, 2.4), 1, False); pan(k, 4, 8, S0, (6.4, 6.4), 1.5, False); plane(k, 0, 8, S0, (2.8, 2.8), -2.8, -1.7, "walnut", skip="up"); cover(k, 4, S0, (4.5, 4.5), 1)
swap_copy(k, 0); n = len(k.els); pan(k, 8, 16, S0, H8, 2); cover(k, 12, S0, H8, 2); flipz(k, 0); main_ridge(k, 8, 4); reg(k, "四坡正脊端头")
def verge(k):
    pan(k, 0, 16, S0, S1, 4); cover(k, 12, S0, S1, 4); cover(k, 6.2, S0, S1, 4); barge(k, S0, S1)
    ridge_run(k, (2.4, 0, 0), (2.4, 16, 16))
k = Kit("sloping_ridge_right", R); verge(k); reg(k, "垂脊（右）"); reg(k.mirrored("sloping_ridge_left"), "垂脊（左）")

# ---------- 翘角 ----------
def horn(k, pts, sizes):
    for (p, q), s in zip(zip(pts, pts[1:]), sizes): ridge_run(k, q, p, s)
def horn_tip(k, p, q, w):
    run(k, p, q, w, -.9, .9, "tile_hi", tone=.6)
k = Kit("upturned_eave_right", R); base_eave(k, (12,)); cover(k, 6.4, E0, E1, 2); cover(k, 6.4, E1, E2, 2); disc(k, 6.4, E0, E1)
barge(k, E1, E2); plane(k, 0, 1.3, cut(E0, E1, -.5), E1, -6.5, -1.7, "red")
x = 2.4
horn(k, [(x,16,16), (x,8,8), (x,4.9,.52), (x,4.9,-3)], (1, 1, .95))
run(k, (x,6.6,-2.4), (x,8.3,-6.5), 3.4, -2.6, 2, "tile"); run(k, (x,8.4,-2.4), (x,10.1,-6.5), 2.4, 0, 1.6, "tile_hi")
k.bar((x,8.6,-5.6), (x,11.8,-8.8), 2.7, 3, "tile_hi", tone=-.5); k.bar((x,11.2,-8.4), (x,15,-10), 2.1, 2.1, "tile_hi", tone=.2); k.bar((x,14.6,-9.9), (x,17.4,-9.9), 1.3, 1.3, "tile_hi", tone=.7)
k.box((x-1.3,.6,-3.8), (x+1.3,3.4,8), "red", grain=2, over={"north": "teal"})
reg(k, "翘角（右）"); reg(k.mirrored("upturned_eave_left"), "翘角（左）")

def corner_half(k):
    lo = E0[0]
    for a, b, z in ((lo, 2, .4), (2, 6, 4.2), (6, 16, 8)): pan(k, a, b, E0, cut(E0, E1, z), 2 if z > 7 else 1)
    for a, b, z in ((8, 12, 10.4), (12, 16, 14.4)): pan(k, a, b, E1, cut(E1, E2, z), 1)
    cover(k, 4, E0, cut(E0, E1, 4.4), 1); cover(k, 12, E0, E1, 2); cover(k, 12, E1, cut(E1, E2, 12.4), 1)
    disc(k, 4, E0, E1); disc(k, 12, E0, E1)
    drip(k, 5.8, 10.2, 8, E0, E1); drip(k, 13.8, 16, 16, E0, E1); rafters(k, cut(E0, E1, .2), E1, (12,))
k = Kit("upturned_corner", R); corner_half(k); swap_copy(k, 0)
dridge(k, 8, 16, 8.2, 16, 3); dridge(k, 0, 8, 5, 8.2, 2)
for t0, t1, w, a, b, tn in ((-3.4,.2,4.6,2.6,7.4,-.8), (-3.4,-.2,2.8,7.4,9.2,.5), (-5.2,-3,3.8,4.4,9.6,-.6), (-6.6,-4.8,3.2,6.6,12.4,-.3), (-7.6,-6.2,2.5,9.6,15.4,0), (-8.2,-7.2,1.6,13.4,18.6,.6)): dbox(k, t0, t1, w, a, b, "tile_hi", tone=tn)
dbox(k, -3.6, 8, 2.8, .2, 2.8, "red", over={"north": "teal"})
reg(k, "转角翘角")

# ---------- 脊兽、鸱吻 ----------
def beast(k, x, y, z, s=1.0, horn=False, m="tile_hi"):
    """蹲兽，脸朝北。x,y,z 是座底中心。"""
    B = lambda a, b, rot=None, **q: k.box([p + v*s for p, v in zip((x,y,z), a)], [p + v*s for p, v in zip((x,y,z), b)], m,
        rot=None if rot is None else (rot[0], rot[1], tuple(p + v*s for p, v in zip((x,y,z), rot[2]))), **q)
    B((-1.5,0,-2.2), (1.5,.7,2.4), tone=-1); B((-1.3,.7,-.2), (1.3,3,2.2))                    # 座、后臀
    B((-1.1,1.2,-1.4), (1.1,4.8,.6), ("x", 22.5, (0,1.2,-.4)))                                  # 胸
    for d in (-1.15, .35): B((d,.7,-2), (d+.8,3,-1.2))                                        # 前腿
    B((-1.2,4.2,-2.4), (1.2,6.5,0), tone=.4); B((-.8,4.3,-3.4), (.8,5.4,-2.4))                # 头、吻
    B((-1.55,4.9,-.7), (1.55,6.1,.5), tone=-.8)                                               # 鬃
    for d in (-1.2, .5): B((d,6.5,-1.1), (d+.7,7.4,-.4))
    B((-.45,2,2), (.45,5.6,2.9), ("x", -22.5, (0,2,2.4)), tone=.5)                              # 尾
    if horn: B((-.35,6.4,-1.8), (.35,8.8,-1.1), ("x", 22.5, (0,6.4,-1.4)), tone=1)
k = Kit("ridge_beast", R)
k.box((5.2,0,3), (10.8,1.3,13), "tile"); k.box((5.9,1.3,3.6), (10.1,2.3,12.4), "tile_hi"); beast(k, 8, 2.3, 8, 1.5, True); reg(k, "蹲脊兽")
k = Kit("sloping_ridge_beasts_right", R); verge(k)
for i, z in enumerate((3.2, 10.8)):
    k.box((1, z+4.5, z-4.6), (3.8, z+6.4, z-.4), "tile", tone=-.5); beast(k, 2.4, z+6.4, z-2.4, .92, i == 1)
reg(k, "垂脊走兽（右）"); reg(k.mirrored("sloping_ridge_beasts_left"), "垂脊走兽（左）")

k = Kit("ridge_dragon", R)      # 鸱吻：尾在 x 小的一头，张口咬住往 +x 去的正脊
main_ridge(k, 0, 8.5, 16)
def scales(t, w, h):
    for y in range(h):
        for x in range(w): t[y, x] += 1.2 if (x + (y//2 % 2)) % 2 == 0 and y % 2 == 0 else -.7
    return t
Z = lambda p, q, w, d, m="tile", sc=False, **kw: k.bar((p[0],p[1],8), (q[0],q[1],8), d, w, m, paint={"north": scales, "south": scales} if sc else None, **kw)
k.box((.5,-3.5,3.4), (9.5,1.2,12.6), "tile", tone=-.6); k.box((.8,1.2,4), (9.4,2.4,12), "tile_hi")
Z((5,2), (4.4,10), 8, 6.6, sc=True); Z((4.6,9), (4,15.5), 6.4, 5.8, sc=True); Z((4,14.5), (5.6,20), 5, 5, sc=True)   # 身
Z((5.2,19), (8.6,22.6), 4, 4.2, sc=True); Z((8,22.6), (11.8,22.2), 3.2, 3.6); Z((11.3,22.8), (12.4,19.4), 2.5, 3); Z((12.4,19.9), (10.4,18.6), 1.8, 2.4, "tile_hi")  # 卷尾
k.box((7,10.6,4.2), (14,13.4,11.8), "tile_hi", tone=.7); k.box((13,11,4.8), (15.9,14.4,11.2), "tile_hi", tone=1); k.box((7.4,2.4,4.6), (14.4,4.8,11.6), "tile_hi", tone=.7)                 # 上颚、鼻
k.box((14.6,14.4,5.6), (15.9,15.6,10.4), "tile_hi", tone=.8); k.box((7,13.2,3.8), (11,15,12.2), "tile_hi")             # 鼻卷、额
for z in (4, 11): k.box((9.4,11.4,z-.6), (11.2,13.2,z+1.6), "tile_hi", tone=2.6, edge=False); k.box((13.4,8.6,z+.6), (14.8,11,z+1.2), "tile_hi", tone=2.4, edge=False)   # 眼、牙
Z((8.4,14.6), (6.8,18.4), 1.6, 8.4, "tile_hi"); k.box((8.4,4.6,5.2), (13.6,10.6,10.8), "tile", tone=-3, edge=False)                                      # 角、鳃
for y, x in ((4.4,.2), (8,-.4), (11.6,-.2), (15.4,.4)): k.box((x,y,7.2), (x+2.4,y+2.2,8.8), "tile_hi", rot=("z", 45, (x+1.2,y+1.1,8)), tone=.6)  # 背鳍
k.box((6.4,20.6,7.3), (7.8,26,8.7), "tile", rot=("z", 0, (7,20.6,8))); k.box((5.6,25,6.8), (7.2,26.8,9.2), "tile_hi", rot=("z", 0, (7,20.6,8)))      # 剑把
reg(shifted(k, "ridge_dragon", -8), "鸱吻"); reg(shifted(k, "ridge_dragon_even", 0, 8), "鸱吻（双数进深，骑缝）")

# ---------- 斗拱 ----------
G = atlas("bracket")
def dou(k, x, y, z, w, h, taper=True, rot=None):   # 斗：上口大、下底收
    r = lambda: ("y", 45, (x, 8, z)) if rot else None
    k.box((x-w/2, y+(h*.4 if taper else 0), z-w/2), (x+w/2, y+h, z+w/2), "brown", rot=r())
    if taper: k.box((x-w/2+.7, y, z-w/2+.7), (x+w/2-.7, y+h*.4, z+w/2-.7), "brown", tone=-1.2, rot=r())
def gong(k, lo, hi, y, ax, w=2.6, h=3, z=8):          # 拱：两头下角收短；ax 0 沿 x、2 沿 z
    for a, b, d in ((0, 1.2, 1.6), (1.2, h, 0)):
        k.box((lo+d, y+a, z-w/2) if ax == 0 else (z-w/2, y+a, lo+d), (hi-d, y+b, z+w/2) if ax == 0 else (z+w/2, y+b, hi-d), "red", grain=ax)
k = Kit("bracket_set", G)
dou(k, 8, 0, 8, 8, 3.8); gong(k, 2, 14, 2.6, 0); gong(k, 1, 14, 2.62, 2)
for x, z in ((3.4,8), (12.6,8), (8,2.4)): dou(k, x, 5.6, z, 3.6, 2.2)
dou(k, 8, 5.6, 12.8, 3.6, 2.2, False)
gong(k, 0, 16, 7.8, 0); gong(k, -4.6, 15, 7.82, 2); gong(k, 2, 14, 7.8, 0, z=2.4)
for x, z in ((3.4,2.4), (12.6,2.4), (8,-3.2)): dou(k, x, 10.8, z, 3.6, 2.2)
for x in (1.8, 14.2): dou(k, x, 10.8, 8, 3.6, 2.2, False)
k.box((0,13,6.4), (16,16,9.6), "walnut", grain=0); k.box((0,13,1), (16,16,3.8), "walnut", grain=0); k.box((0,13,-4.4), (16,15,-2), "walnut", grain=0)
reg(k, "柱头斗拱")
k = Kit("bracket_set_corner", G)       # 角在西北（x=0、z=0）：朝北、朝西两面出跳，斜 45 度出角拱
dou(k, 8, 0, 8, 8, 3.8); gong(k, 1, 14, 2.6, 0); gong(k, 1, 14, 2.62, 2)
dbox(k, 2, 9, 2.6, 2.8, 5.6, "red")
for x, z in ((2.4,8), (8,2.4)): dou(k, x, 5.6, z, 3.6, 2.2)
for x, z in ((13,8), (8,13)): dou(k, x, 5.6, z, 3.6, 2.2, False)
dou(k, 3.2, 5.62, 3.2, 3.6, 2.2, rot=True)
gong(k, -4.6, 16, 7.8, 0); gong(k, -4.6, 16, 7.82, 2)
dbox(k, -2.6, 8, 2.6, 7.84, 9, "red"); dbox(k, -3.8, 9, 2.6, 9, 10.8, "red")
for x, z in ((-3.2,8), (8,-3.2)): dou(k, x, 10.8, z, 3.6, 2.2)
dou(k, -2.4, 10.82, -2.4, 3.8, 2.2, rot=True)
k.box((-4.4,13,6.4), (16,16,9.6), "walnut", grain=0); k.box((6.4,13.02,-4.4), (9.6,15.98,16), "walnut", grain=2)
k.box((-4.4,13,-4.4), (16,15,-2), "walnut", grain=0); k.box((-4.4,13.02,-4.4), (-2,14.98,16), "walnut", grain=2)
dbox(k, -6.2, 7, 2.4, 13.04, 15.6, "red", over={"north": "teal"})
reg(k, "转角斗拱")

# ---------- 花窗 ----------
W = atlas("window")
def frame(k, t=1.6, d=2.8, m="walnut"):
    k.box((0,0,8-d/2), (16,t,8+d/2), m, grain=0); k.box((0,16-t,8-d/2), (16,16,8+d/2), m, grain=0)
    for x in (0, 16-t): k.box((x,t,8-d/2), (x+t,16-t,8+d/2), m, grain=1, skip="up down")
def stick(k, p, q, w=.9, d=1.3, m="brown", i=0):
    L = math.hypot(q[0]-p[0], q[1]-p[1]); c = ((p[0]+q[0])/2, (p[1]+q[1])/2); d = d - .04 * (i % 4); k.bar((p[0],p[1],8), (q[0],q[1],8), d, w, m)
k = Kit("ice_crack_window", W); frame(k)
for i, s in enumerate((((1.4,9.6),(6,11.505)), ((6,11.505),(7.28,14.6)), ((6,11.505),(9.2,8.305)), ((9.2,8.305),(14.6,10.54)), ((11.6,9.3),(9.4,14.6)), ((6,11.505),(4.05,6.8)), ((4.05,6.8),(1.4,5.7)),
        ((4.05,6.8),(9.2,4.667)), ((9.2,8.305),(9.2,4.667)), ((9.2,4.667),(14.6,6.9)), ((9.2,4.667),(7.85,1.4)), ((2.6,6.2),(4.59,1.4)), ((12,5.83),(13.83,1.4)), ((3.4,10.43),(3.4,14.6)), ((12.4,9.63),(12.4,6)))): stick(k, *s, i=i)
reg(k, "冰裂纹花窗")
k = Kit("stepped_lattice_window", W); frame(k)
for i, s in enumerate((((1.6,4.3),(14.4,4.3)), ((1.6,11.7),(14.4,11.7)), ((4.3,1.6),(4.3,14.4)), ((11.7,1.6),(11.7,14.4)), ((6.4,6.4),(9.6,6.4)), ((6.4,9.6),(9.6,9.6)), ((6.4,6),(6.4,10)), ((9.6,6),(9.6,10)),
        ((8,1.6),(8,6.4)), ((8,9.6),(8,14.4)), ((1.6,8),(6.4,8)), ((9.6,8),(14.4,8)))): stick(k, *s, i=i)
reg(k, "步步锦花窗")
k = Kit("mullion_window", W); frame(k)
for x in (3.4, 5.7, 8, 10.3, 12.6): k.box((x-.55,1.6,7.45), (x+.55,14.4,8.55), "brown", grain=1, rot=("y", 45, (x,8,8)), skip="up down")
for y in (4.6, 10.8): k.box((1.6,y,7.5), (14.4,y+.7,8.5), "walnut", grain=0, tone=1)
reg(k, "直棂窗")

# ---------- 栏杆 ----------
L = atlas("railing")
k = Kit("railing", L)
k.box((0,0,6.4), (16,1.6,9.6), "walnut", grain=0); k.box((0,7.4,6.7), (16,8.6,9.3), "walnut", grain=0)
for x in (0, 7.4, 14.8): k.box((x,1.6,7.2), (x+1.2,7.4,8.8), "walnut", grain=1, skip="up down")
for x0 in (1.2, 8.6):                   # 两方华板：回纹透空
    for a, b in (((0,1.6),(6.2,2.4)), ((0,6.6),(6.2,7.4))): k.box((x0+a[0],a[1],7.5), (x0+b[0],b[1],8.5), "brown", grain=0)
    k.box((x0+1.3,3.5,7.55), (x0+4.9,4.1,8.45), "brown", grain=0); k.box((x0+1.3,4.9,7.55), (x0+4.9,5.5,8.45), "brown", grain=0)
    for x, a, b in ((1.3,2.4,3.5), (4.3,2.4,3.5), (1.3,5.5,6.6), (4.3,5.5,6.6), (2.8,4.1,4.9)): k.box((x0+x,a,7.6), (x0+x+.6,b,8.4), "brown", grain=1)
for x in (4, 12):                      # 瓶形短柱托云头
    k.box((x-.8,8.6,7.2), (x+.8,9.6,8.8), "brown"); k.box((x-1.4,9.6,6.8), (x+1.4,11.6,9.2), "brown"); k.box((x-2.2,11.6,7), (x+2.2,13.5,9), "walnut", grain=0)
k.box((0,13.5,6.9), (16,15.6,9.1), "walnut", grain=0, tone=.4); k.box((0,14,6.5), (16,15.1,9.5), "walnut", grain=0, tone=.4); reg(k, "寻杖栏杆")
k = Kit("railing_post", L)             # 望柱：接在一段栏杆的端头
k.box((6,0,6), (10,2,10), "walnut", tone=-.5); k.box((6.5,2,6.5), (9.5,16.4,9.5), "walnut", grain=1); k.box((6,16.4,6), (10,17.2,10), "brown")
k.box((7,17.2,7), (9,17.9,9), "walnut"); k.box((6.4,17.9,6.4), (9.6,20,9.6), "brown", grain=1); k.box((6.4,17.95,6.4), (9.6,19.6,9.6), "brown", grain=1, rot=("y",45,(8,8,8))); k.box((7.2,20,7.2), (8.8,21,8.8), "brown", tone=.8)
reg(k, "栏杆望柱")
k = Kit("railing_post_side", L)        # 望柱朝北伸的接头，方块状态按四邻叠
for y0, y1, w, t in ((0,1.6,3.2,0), (7.4,8.6,2.6,0), (13.5,15.6,2.2,.4), (14,15.1,3,.4)): k.box((8-w/2,y0,0), (8+w/2,y1,6.5), "walnut", grain=2, tone=t, skip="south")
reg(k, "望柱接头")
k = Kit("leaning_bench_rail", L)       # 美人靠：坐在里侧（南），靠背向外（北）探
k.box((0,6.9,3), (16,8.2,12.6), "walnut", grain=0); k.box((0,5.6,3.6), (16,6.9,4.8), "walnut", grain=0, tone=-.6); k.box((0,5.6,10.8), (16,6.9,11.8), "walnut", grain=0, tone=-.6)
k.box((0,0,3.4), (16,1.3,5.2), "walnut", grain=0)
for x in (1, 5.2, 9.4, 13.6): k.box((x,1.3,3.8), (x+1.4,5.6,4.8), "brown", grain=1, skip="up down")
for x in (.6, 13.6): k.box((x,0,10.4), (x+1.8,5.6,12.2), "walnut", grain=1)
C = ((8,4), (10.4,1.6), (13.4,.36), (17.2,-1.2))
for x in (2, 6, 10, 14):
    for (y0,z0), (y1,z1) in zip(C, C[1:]): k.bar((x,y0-.2,z0), (x,y1+.2,z1), 1.2, 1.4, "brown")
k.box((0,12.9,0), (16,13.8,1.3), "walnut", grain=0); k.box((0,16.8,-3), (16,18.4,-.6), "walnut", grain=0)
reg(k, "美人靠")

# ---------- 桌凳椅 ----------
T = atlas("furniture")
def panel(t, w, h):                    # 攒边装板：边框浅、芯板深一道缝
    if min(w, h) < 8: return t
    for i in (2, ): t[i, i:w-i] -= 1.8; t[h-1-i, i:w-i] -= 1.8; t[i:h-i, i] -= 1.8; t[i:h-i, w-1-i] -= 1.8
    return t
k = Kit("eight_immortals_table", T)
k.box((0,13.7,0), (16,15.2,16), "walnut", grain=0, paint={"up": panel}, tone=.4); k.box((1.2,12.7,1.2), (14.8,13.7,14.8), "walnut", grain=0, tone=-1.4, skip="up")
for x in (.9, 13.1):
    for z in (.9, 13.1): k.box((x,0,z), (x+2,12.7,z+2), "walnut", grain=1);
for s in (1.1, 13.7):                  # 牙条、罗锅枨
    k.box((2.9,11,s), (13.1,12.7,s+1.2), "walnut", grain=0, tone=.3); k.box((s,11,2.9), (s+1.2,12.7,13.1), "walnut", grain=2, tone=.3)
    c = s + .6
    for ax in (0, 2):
        P = lambda u, y: (u, y, c) if ax == 0 else (c, y, u)
        k.bar(P(2.7,7.6), P(5.6,10.5), 1, 1, "walnut"); k.bar(P(5.2,10.2), P(10.8,10.2), 1.02, 1, "walnut"); k.bar(P(13.3,7.6), P(10.4,10.5), 1, 1, "walnut")
reg(k, "八仙桌")
k = Kit("long_bench", T)
k.box((0,7.4,5.4), (16,8.8,10.6), "brown", grain=0)
for x, sx in ((2.4,-1), (13.6,1)):
    for z, sz in ((6.3,-1), (9.7,1)): k.bar((x,7.6,z), (x,.1,z+sz*3.1), 1.4, 1.3, "brown", tone=-.4)
    k.box((x-.45,3,5), (x+.45,4.1,11), "brown", grain=2, tone=-.6)
    k.box((min(x,x+sx*-2.4),6.4,6), (max(x,x+sx*-2.4),7.4,6.7), "brown", grain=0, tone=-.8); k.box((min(x,x+sx*-2.4),6.4,9.3), (max(x,x+sx*-2.4),7.4,10), "brown", grain=0, tone=-.8)
reg(k, "长凳")
k = Kit("square_stool", T)
k.box((3,7.5,3), (13,8.8,13), "walnut", grain=0, paint={"up": panel}, tone=.4); k.box((3.8,6.8,3.8), (12.2,7.5,12.2), "walnut", tone=-1.4, skip="up")
for x in (3.5, 10.9):
    for z in (3.5, 10.9): k.box((x,0,z), (x+1.6,6.8,z+1.6), "walnut", grain=1)
for s in (3.8, 11.2):
    k.box((5.1,5.6,s), (10.9,6.8,s+1), "walnut", grain=0); k.box((s,5.6,5.1), (s+1,6.8,10.9), "walnut", grain=2)
    k.box((5.1,2.2,s+.1), (10.9,3.1,s+.9), "walnut", grain=0, tone=-.4); k.box((s+.1,2.8,5.1), (s+.9,3.7,10.9), "walnut", grain=2, tone=-.4)
reg(k, "方凳")
def chair_base(k):
    k.box((1.6,7.4,2.4), (14.4,8.7,13.6), "walnut", grain=0, skip="up"); 
    k.box((1.6,8.7-.01,2.4), (14.4,8.72,13.6), "walnut", grain=0, only=("up",), tone=.4)
    k.box((3.2,8.72,3.9), (12.8,8.95,12.1), "rope", edge=False, tone=-.6)
    for x in (2, 12.6):
        for z in (2.8, 11.8): k.box((x,0,z), (x+1.4,7.4,z+1.4), "walnut", grain=1)
    k.box((3.4,6.3,2.9), (12.6,7.4,3.7), "walnut", grain=0, tone=-.3); k.box((3.4,6.3,12.3), (12.6,7.4,13.1), "walnut", grain=0, tone=-.3)
    k.box((2.2,6.3,4.2), (3,7.4,11.8), "walnut", grain=2, tone=-.3); k.box((13,6.3,4.2), (13.8,7.4,11.8), "walnut", grain=2, tone=-.3)
    k.box((2,1.4,2.2), (14,2.4,3.6), "walnut", grain=0); k.box((2.3,2.4,4.2), (3.1,3.3,11.8), "walnut", grain=2); k.box((12.9,2.4,4.2), (13.7,3.3,11.8), "walnut", grain=2); k.box((3.4,3.2,12.1), (12.6,4.1,12.9), "walnut", grain=0)
def medal(t, w, h):                    # 靠背板上的一小块开光
    if h > 5 and w > 3: t[h//2-1:h//2+1, 1:w-1] += 1.8; t[h//2+1, 1:w-1] -= 1.5
    return t
k = Kit("round_back_chair", T); chair_base(k)
for s in (0, 1):
    X = lambda x: 16 - x if s else x
    k.bar((X(1.6),12.8,1.4), (X(1.6),12.8,5.8), 1.5, 1.3, "walnut", tone=.5); k.bar((X(1.6),12.7,5.4), (X(1.6),14.7,10.2), 1.5, 1.3, "walnut", tone=.5); k.bar((X(1.4),14.8,9.6), (X(5.4),14.8,13.6), 1.5, 1.3, "walnut", tone=.5)
    k.bar((X(2.1),8.7,3.4), (X(2.1),12.4,3.4), 1.1, 1.1, "walnut"); k.bar((X(2),8.7,7.6), (X(2),13.2,7.6), .8, .8, "walnut"); k.bar((X(3.4),8.7,12), (X(3.4),14.3,12), 1.2, 1.2, "walnut")
k.box((4.6,14.6,12.6), (11.4,16,14.1), "walnut", grain=0, tone=.6)
k.bar((8,8.6,12.4), (8,12.6,12.4), 4.2, .8, "walnut", tone=.8, paint={"up": medal, "down": medal}); k.bar((8,12.4,12.4), (8,15,13.4), 4.2, .8, "walnut", tone=.8)
reg(k, "圈椅")
k = Kit("official_hat_chair", T); chair_base(k)
for s in (0, 1):
    X = lambda x: 16 - x if s else x
    k.bar((X(2.7),8.7,12.5), (X(2.7),14.4,12.5), 1.3, 1.3, "walnut"); k.bar((X(2.7),14.2,12.5), (X(2.7),20,14.9), 1.3, 1.3, "walnut")
    k.box((X(1.6),12.7,1.4), (X(2.9),13.9,12.6), "walnut", grain=2, tone=.4)
    k.bar((X(2.3),8.7,3.4), (X(2.3),12.8,3.4), 1.1, 1.1, "walnut"); k.bar((X(2.3),8.7,7.8), (X(2.3),12.8,7.8), .8, .8, "walnut")
    k.box((X(5),19.4,14.2), (X(.2),20.7,15.6), "walnut", grain=0, tone=.5)
k.box((4.8,19.8,14), (11.2,21.4,15.7), "walnut", grain=0, tone=.6)
k.bar((8,8.6,12.5), (8,14.4,12.5), 4.4, .8, "walnut", tone=.8, paint={"up": medal, "down": medal}); k.bar((8,14.2,12.5), (8,20.2,15), 4.4, .8, "walnut", tone=.8)
reg(k, "官帽椅")

# ---------- 酒坛 ----------
J = atlas("jar")
def plus(k, x, z, y0, y1, d, mat, **q):  # 小圆：两块十字叠
    c = d * .32
    k.box((x-d/2,y0,z-c), (x+d/2,y1,z+c), mat, grain=1, **q); k.box((x-c,y0+.015,z-d/2), (x+c,y1-.015,z+d/2), mat, grain=1, **q)
def paper(k, x, y, z, r): k.box((x-r,y-r,z-.12), (x+r,y+r,z-.02), "paper_r", rot=("z", 45, (x,y,8)), skip="south")
def jar(k):
    plus(k, 8, 8, 0, 1.6, 7.8, "pot", tone=-1); k.oct(8, 8, 1.6, 3.8, 10.4, "pot"); k.oct(8, 8, 3.8, 8.6, 12.4, "glaze", tone=.4); k.oct(8, 8, 8.6, 10.6, 10.6, "glaze", tone=.9); k.oct(8, 8, 10.6, 11.6, 8.2, "glaze")
k = Kit("wine_jar", J); jar(k); plus(k, 8, 8, 11.6, 12.8, 6.4, "rope"); k.oct(8, 8, 12.8, 14.6, 7.6, "cloth_r"); paper(k, 8, 6.2, 1.8, 2.6); reg(k, "酒坛")
k = Kit("wine_jar_sealed", J); jar(k); k.oct(8, 8, 11.6, 13.4, 7.8, "mudseal"); plus(k, 8, 8, 13.4, 14.8, 5.4, "mudseal", tone=.6); k.oct(8, 8, 8.8, 9.7, 11.3, "rope"); reg(k, "泥封酒坛")
k = Kit("wine_jar_stack", J)
for x, y, z, m in ((3.9,0,9.6,"mudseal"), (12.1,0,9.2,"mudseal"), (8,9.2,6.8,"cloth_r")):
    plus(k, x, z, y, y+1.8, 6, "pot"); k.oct(x, z, y+1.8, y+5.6, 7.8, "glaze", tone=.4); plus(k, x, z, y+5.6, y+7, 6, "glaze", tone=.9); plus(k, x, z, y+7, y+9 if m == "mudseal" else y+8.8, 4.4, m)
k.box((.4,9.02,2.6), (15.6,9.2+.4,11.4), "brown", grain=0); paper(k, 8, 12.9, 2.9, 1.6); reg(k, "叠放酒坛")

# ---------- 兵器架 ----------
A = atlas("rack")
def rack(k):
    for x in (.4, 13.8):
        k.box((x,0,2), (x+1.8,1.8,14), "walnut", grain=2); k.box((x,1.8,6.9), (x+1.8,20,9.1), "walnut", grain=1); k.box((x-.2,20,6.6), (x+2,21,9.4), "walnut", tone=.6)
        for s in (0, 1): z = lambda v: 16 - v if s else v; k.bar((x+.9,1.6,z(3.4)), (x+.9,6,z(7.4)), 1.1, 1, "walnut", tone=-.4)
    k.box((2.2,3,6.2), (13.8,4.4,9.8), "walnut", grain=0); k.box((2.2,17,7.4), (13.8,18.6,8.6), "walnut", grain=0)
    k.box((2.2,9.6,7.5), (13.8,10.8,8.5), "walnut", grain=0, tone=-.4)
    for x in (2.2, 4.75, 7.45, 10.15, 12.85): k.box((x,17.1,5.4), (x+.95,18.5,7.4), "brown")    # 卡口
k = Kit("weapon_rack", A); rack(k); reg(k, "兵器架（空）")
k = Kit("weapon_rack_filled", A); rack(k)
x = 3.95; k.box((x-.5,4.4,5.9), (x+.5,26,6.9), "pale", grain=1); k.box((x-1,24.4,5.4), (x+1,26.6,7.4), "cloth_r"); k.box((x-.4,26,6), (x+.4,27.6,6.8), "steel")     # 枪
k.box((x-1,27.2,6.15), (x+1,29.4,6.65), "steel"); k.box((x-.6,29.4,6.15), (x+.6,31.4,6.65), "steel", tone=.8)
x = 6.65; k.box((x-.5,4.4,5.9), (x+.5,20.6,6.9), "red", grain=1); k.box((x-1,20.4,5.6), (x+1,21.4,7.2), "brass")                                                    # 朴刀
k.box((x-.9,21.4,6.1), (x+.9,26.4,6.7), "steel"); k.box((x-.9,25.6,6.12), (x+.9,30,6.68), "steel", rot=("z", -22.5, (x-.9,25.6,6.4)), tone=.4); k.box((x-1.5,24.4,6.2), (x-.9,25.6,6.6), "steel")
x = 9.35; k.box((x-.9,5.2,5.8), (x+.9,17,7), "hide", grain=1, tone=-1.4); k.box((x-1.05,4.4,5.7), (x+1.05,6,7.1), "brass"); k.box((x-1.05,14.6,5.7), (x+1.05,16,7.1), "brass")   # 剑
k.box((x-1.9,17,5.8), (x+1.9,18,7), "brass"); k.box((x-.55,18,5.9), (x+.55,22,6.9), "rope", tone=-1.4); k.box((x-.95,22,5.7), (x+.95,23.4,7.1), "brass"); k.box((x-.3,17.6,5.3), (x+.3,22.2,5.8), "cloth_r", grain=1)
x = 12.05; k.box((x-.6,4.4,5.8), (x+.6,27.6,7), "brown", grain=1, tone=.6)                                                                                       # 齐眉棍
for y in (4.6, 25.4): k.box((x-.75,y,5.65), (x+.75,y+1.8,7.15), "iron")
reg(k, "兵器架（满）")

# ---------- 木人桩 ----------
M = atlas("dummy")
k = Kit("wooden_dummy", M)
k.oct(8, 7, 0, 28, 6.6, "pale", tone=-1); k.oct(8, 7, 26, 27.4, 7.1, "iron"); k.oct(8, 7, 5.6, 6.8, 7.1, "iron")
k.oct(8, 7, 14, 17.4, 6.75, "pale", tone=.7, caps=False)                                      # 打得发亮的一段
for x in (0, 14.2): k.box((x,0,9.6), (x+1.8,29,12), "walnut", grain=1); k.box((x-.1,0,3), (x+1.9,1.8,16), "walnut", grain=2)
for y in (8.4, 23.6): k.box((-.6,y,10.2), (16.6,y+1.8,11.4), "walnut", grain=0, tone=.4)
def arm(p, q):                         # 桩手：根粗梢细
    p, q = np.array(p, float), np.array(q, float); m = p + (q - p) * .5; k.bar(p, m, 2.2, 2.2, "brown", tone=.6); k.bar(m, q, 1.6, 1.6, "brown", tone=1.2)
arm((6.6,21.2,5), (2.2,21.2,-5.6)); arm((9.4,19.6,5), (13.8,19.6,-5.6)); arm((8,14.4,5), (8,14.4,-5.4))
k.bar((8,10,5), (8,6.6,-3.2), 2.4, 2.4, "brown", tone=.4); k.box((7,0,-4.6), (9,7.4,-2.6), "brown", grain=1, tone=.8)   # 桩脚
reg(k, "木人桩")
