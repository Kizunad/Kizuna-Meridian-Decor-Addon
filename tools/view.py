"""离线出图：读模型 JSON，软件光栅（正交、背面剔除、最近邻、按原版四档面光）。"""
import json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from kit import FACES, SHADE
FONT = "/usr/share/fonts/opentype/noto/NotoSerifCJK-Bold.ttc"
def rotm(x, y, z):
    x, y, z = map(math.radians, (x, y, z)); c, s = math.cos, math.sin
    return np.array([[c(z),-s(z),0],[s(z),c(z),0],[0,0,1]]) @ np.array([[c(y),0,s(y)],[0,1,0],[-s(y),0,c(y)]]) @ np.array([[1,0,0],[0,c(x),-s(x)],[0,s(x),c(x)]])
def quads(model, tex, offset=(0,0,0), turn=0, cull=()):
    """turn：绕 y 顺时针（俯视）转的次数，和方块状态 y=90 一致。返回 (点4x3, uv4x2 像素, 贴图)。"""
    out = []; look = tex; T = rotm(0, -90 * turn, 0)
    for e in model["elements"]:
        a, b = np.array(e["from"]), np.array(e["to"]); r = e.get("rotation")
        for f, s in e["faces"].items():
            if s.get("cullface") in cull and turn == 0: continue
            p = np.array([[b[i] if c[i] else a[i] for i in range(3)] for c in FACES[f][0]], float)
            if r:
                o = np.array(r["origin"]); ang = {r["axis"]: r["angle"]} if "axis" in r else r
                p = (p - o) @ rotm(ang.get("x", 0), ang.get("y", 0), ang.get("z", 0)).T + o
            p = (p - 8) @ T.T + 8 + np.array(offset, float)
            tex = look(model["textures"][s["texture"][1:]]) if callable(look) else look; N = tex.shape[0]
            u0, v0, u1, v1 = [v * N / 16 for v in s["uv"]]
            out.append((p, np.array([(u0,v0),(u1,v0),(u1,v1),(u0,v1)]), tex))
    return out
def render(Q, yaw, pitch, W, Hh, scale, center, bg=(150,158,166), ss=1):
    W, Hh, scale = W * ss, Hh * ss, scale * ss
    y, q = math.radians(yaw), math.radians(pitch); cy, sy, cp, sp = math.cos(y), math.sin(y), math.cos(q), math.sin(q)
    right = np.array([-cy, 0, -sy]); fwd = np.array([-sy * cp, -sp, cy * cp]); up = np.cross(right, fwd)
    up = up if up[1] > 0 else -up
    img = np.empty((Hh, W, 3), np.float32); img[:] = bg; zb = np.full((Hh, W), 1e9, np.float32)
    C = np.array(center, float)
    for p, uv, tex in Q:
        n = np.cross(p[3] - p[0], p[1] - p[0]); L = np.linalg.norm(n)
        if L < 1e-9: continue
        n /= L
        if n @ fwd >= -1e-6: continue
        sh = SHADE[np.argmax(SHADE[:, :3] @ n + np.array([0,0,1e-4,0,0,0])), 3]
        d = p - C; X = W/2 + d @ right * scale; Y = Hh/2 - d @ up * scale; Z = d @ fwd
        x0, x1 = max(0, int(X.min())), min(W, int(X.max()) + 2); y0, y1 = max(0, int(Y.min())), min(Hh, int(Y.max()) + 2)
        if x0 >= x1 or y0 >= y1: continue
        # 平行四边形：直接解 s,t
        ex, ey, fx, fy = X[1]-X[0], Y[1]-Y[0], X[3]-X[0], Y[3]-Y[0]; det = ex*fy - fx*ey
        if abs(det) < 1e-6: continue
        gx, gy = np.arange(x0, x1) + .5 - X[0], (np.arange(y0, y1) + .5 - Y[0])[:, None]
        s = (gx*fy - fx*gy) / det; t = (ex*gy - gx*ey) / det
        z = Z[0] + s*(Z[1]-Z[0]) + t*(Z[3]-Z[0])
        ok = (s >= 0) & (s < 1) & (t >= 0) & (t < 1) & (z < zb[y0:y1, x0:x1])
        if not ok.any(): continue
        U = uv[0,0] + s*(uv[1,0]-uv[0,0]); V = uv[0,1] + t*(uv[3,1]-uv[0,1]); m = tex.shape[0] - 1
        px = tex[np.clip(np.floor(V), 0, m).astype(int), np.clip(np.floor(U), 0, m).astype(int)]
        zb[y0:y1, x0:x1][ok] = z[ok]; img[y0:y1, x0:x1][ok] = px[ok][:, :3] * sh
    im = Image.fromarray(img.clip(0, 255).astype(np.uint8))
    return im.resize((W // ss, Hh // ss), Image.LANCZOS) if ss > 1 else im
def bounds(Q): P = np.concatenate([q[0] for q in Q]); return P.min(0), P.max(0)
def fit(Q, W, Hh, pitch=25, pad=.86):
    lo, hi = bounds(Q); c = (lo + hi) / 2; r = math.hypot(hi[0]-lo[0], hi[2]-lo[2]); h = (hi[1]-lo[1])*math.cos(math.radians(pitch)) + r*math.sin(math.radians(pitch))
    return c, min(W * pad / r, Hh * pad / h)
def label(im, text, size=22, xy=(8, 4)):
    ImageDraw.Draw(im).text(xy, text, font=ImageFont.truetype(FONT, size), fill=(255,255,255), stroke_width=2, stroke_fill=(30,30,30)); return im
