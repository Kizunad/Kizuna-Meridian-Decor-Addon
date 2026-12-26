"""python3 tools/trap.py <树的资源目录>：给捕兽夹挂上张开、合拢两套模型，再写明哪几件要贴墙、哪几件要挂在方块底下。模型包重拷会冲掉，拷完要重跑。"""
import json, pathlib, sys
NS = "meridian_decor"; R = pathlib.Path(sys.argv[1])
table = R / f"data/{NS}/prop/siteprops.json"; props = json.loads(table.read_text())
props["beast_trap"]["trap"] = True
table.write_text(json.dumps(props, ensure_ascii=False, indent=1))
for name, mounts in (("siteprops", {"wish_ribbons": "HANG"}), ("household_more", {"sand_bag": "HANG", "door_knocker": "WALL",
        "hanging_scroll_blank": "WALL", "hanging_scroll_landscape": "WALL", "hanging_scroll_blossom": "WALL"})):
    table = R / f"data/{NS}/prop/{name}.json"; raw = table.read_text(); props = json.loads(raw)
    for id, mount in mounts.items(): props[id]["mount"] = mount
    table.write_text(json.dumps(props, ensure_ascii=False, indent=1 if name == "siteprops" else 2) + "\n" * raw.endswith("\n"))
cases = []
for jaws, model in (("open", "beast_trap"), ("biting|shut", "beast_trap_shut")):
    for y, facing in enumerate(("north", "east", "south", "west")):
        for part in ("", "_2"):
            apply = {"model": f"{NS}:block/{model}{part}"}
            if y: apply["y"] = y * 90
            cases.append({"when": {"facing": facing, "jaws": jaws}, "apply": apply})
(R / f"assets/{NS}/blockstates/beast_trap.json").write_text(json.dumps({"multipart": cases}, indent=1) + "\n")
