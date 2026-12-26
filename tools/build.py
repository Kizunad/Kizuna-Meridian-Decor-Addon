"""python3 tools/build.py [id…]：出模型 JSON、贴图、四视图到 build/decor-models/；不带参数出全批并拼总图，--json 不出图。第二批前面加 BATCH=batch2。"""
import importlib, json, os, sys, pathlib
import numpy as np
from PIL import Image
import view
batch = os.environ.get("BATCH", "batch1"); OUT = pathlib.Path(__file__).resolve().parent.parent / "build/decor-models" / batch; B = importlib.import_module(batch)
NS = "meridian_decor"; tex = {}
(OUT / "_textures").mkdir(parents=True, exist_ok=True)
for old in (OUT / "_textures").glob("*.png"): old.unlink()
for n, a in B.GROUPS.items():
    for p, im in enumerate(a.pack()): Image.fromarray(im).save(OUT / "_textures" / f"{n}_{p}.png"); tex[f"{NS}:block/{n}_{p}"] = im.astype(np.float32)
    print(n, len(a.pages), "页", len(a.rects), "面")
QUICK = "--json" in sys.argv; want = [a for a in sys.argv[1:] if a[0] != "-"]; tiles = []
for id, zh, k in B.MODELS:
    d = OUT / id; d.mkdir(exist_ok=True); ps = k.parts(f"{NS}:block/{k.atlas.name}")
    for old in d.glob("*.json"): old.unlink()
    for i, m in enumerate(ps): (d / (f"{id}.json" if i == 0 else f"{id}_{i+1}.json")).write_text(json.dumps(m, indent=1))
    if QUICK or want and id not in want: continue
    Q = [q for m in ps for q in view.quads(m, tex.get)]; S = Image.new("RGB", (1600, 400))
    for i, (y, p) in enumerate(((35, 24), (0, 4), (90, 4), (215, 24))):
        c, s = view.fit(Q, 400, 400, p); S.paste(view.render(Q, y, p, 400, 400, s, c), (400*i, 0))
    view.label(S, f"{zh}  {id}  {len(k.els)} 块" + (f"（{len(ps)} 个模型叠）" if len(ps) > 1 else "")); S.save(d / "views.png"); tiles.append(S); print(id, len(k.els), len(ps))
if tiles:
    T = Image.new("RGB", (1600, 400 * len(tiles))); [T.paste(t, (0, 400*i)) for i, t in enumerate(tiles)]; T.save(OUT / "_check.png")
