"""python3 underlay.py <资源目录>：给屋面方块垫一层只朝上的底板。
瓦的底面整面遮光，压在实心方块上时那块的顶面会被剔掉，从瓦缝里能看穿地面；垫板补住它，从屋里往上看不见。可重复跑。"""
import json, pathlib, sys
import numpy as np
from PIL import Image
import kit
NS = "meridian_decor"; TEX = f"{NS}:block/roof_underlay"; LIMIT = 32
ROOFS = ("tile_roof_slope tile_roof_hip tile_roof_valley tile_roof_eave main_ridge main_ridge_end main_ridge_hip_end "
         "sloping_ridge_left sloping_ridge_right upturned_eave_left upturned_eave_right upturned_corner "
         "sloping_ridge_beasts_left sloping_ridge_beasts_right").split()
BOARD = {"from": [0, .01, 0], "to": [16, .01, 16], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#under"}}}

def texture():
    ramp, kind, base = kit.MAT["dark"]
    t = kit.pattern(kind, 16, 16, np.random.default_rng(7)) + base - .6
    t[:, ::4] -= 1.4                     # 板缝
    return Image.fromarray(np.array(ramp, np.uint8)[np.clip(t.round().astype(int), 0, len(ramp) - 1)])

def apply(res):
    a = pathlib.Path(res) / "assets" / NS; m = a / "models/block"
    texture().save(a / "textures/block/roof_underlay.png")
    for id in ROOFS:
        files = [m / f"{id}.json"] + sorted(m.glob(f"{id}_[0-9].json"))
        models = [json.loads(f.read_text()) for f in files]
        if any("under" in x["textures"] for x in models):
            for f, x in zip(files, models):  # 旧板离地 0.1 像素，边上会漏一线天光，换成贴地的
                if "under" in x["textures"]:
                    x["elements"] = [BOARD if any(q["texture"] == "#under" for q in e["faces"].values()) else e for e in x["elements"]]
                    f.write_text(json.dumps(x, ensure_ascii=False))
            continue
        room = next((i for i, x in enumerate(models) if len(x["elements"]) < LIMIT), None)
        if room is not None:
            models[room]["textures"]["under"] = TEX; models[room]["elements"].append(BOARD)
            files[room].write_text(json.dumps(models[room], ensure_ascii=False)); continue
        assert len(files) == 1, id       # 满了就另起一个模型，方块状态改成叠放
        extra = {"parent": "minecraft:block/block", "textures": {"particle": TEX, "under": TEX}, "elements": [BOARD]}
        (m / f"{id}_2.json").write_text(json.dumps(extra, ensure_ascii=False))
        p = a / f"blockstates/{id}.json"; old = json.loads(p.read_text())["variants"]; parts = []
        for key, model in old.items():
            when = dict(k.split("=") for k in key.split(","))
            parts += [{"when": when, "apply": model}, {"when": when, "apply": {**model, "model": f"{NS}:block/{id}_2"}}]
        p.write_text(json.dumps({"multipart": parts}, ensure_ascii=False, indent=2) + "\n")
if __name__ == "__main__": apply(sys.argv[1])
