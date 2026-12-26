"""python3 even_dragon.py <资源目录> [状态表.json]：双数进深的鸱吻骑在格边上，翻面后要骑到另一条边，转向凑不出来，另出一个左件。
模型前后对称（差不到半像素），左件就是整体往北挪一格。可重复跑。"""
import json, pathlib, sys
NS = "meridian_decor"; ID = "ridge_dragon_even"
def apply(res, table=None):
    a = pathlib.Path(res) / "assets" / NS; m = json.loads((a / f"models/block/{ID}.json").read_text())
    z = [v[2] for e in m["elements"] for v in (e["from"], e["to"])]; assert abs(min(z) + max(z) - 32) < .3, "模型前后不对称"
    for e in m["elements"]:
        for v in (e["from"], e["to"], *([e["rotation"]["origin"]] if "rotation" in e else [])): v[2] = round(v[2] - 16, 4)
    (a / f"models/block/{ID}_left.json").write_text(json.dumps(m, ensure_ascii=False) + "\n")
    turn = lambda y: {"y": y} if y else {}
    v = {f"facing={f},side={s}": {"model": f"{NS}:block/{ID}{x}", **turn(y)} for s, x in (("left", "_left"), ("right", "")) for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}
    (a / f"blockstates/{ID}.json").write_text(json.dumps({"variants": v}, indent=2) + "\n")
    if table:
        p = pathlib.Path(table); t = json.loads(p.read_text()); e = t["blocks"][f"{NS}:{ID}"]
        e["p"] = {"facing": e["p"]["facing"], "side": ["left", "right"], "waterlogged": e["p"]["waterlogged"]}
        e["d"] = {"facing": "north", "side": "right", "waterlogged": "false"}
        p.write_text(json.dumps(t, ensure_ascii=False, indent=2) + "\n")
if __name__ == "__main__": apply(*sys.argv[1:])
