"""python3 tools/guide.py <树的资源目录> [输出资源目录]：按构件表和各家摆件表生成图鉴（暂停菜单里的对话框，分类一页一页），并重写 wiki 里的清单。
只收进得了创造页的。新件没归类会报错。输出目录省略就写回树里。"""
import glob, json, pathlib, sys
import packs
NS = "meridian_decor"; R = pathlib.Path(sys.argv[1]); O = pathlib.Path(sys.argv[2] if len(sys.argv) > 2 else sys.argv[1])
CATS = [  # (页, 中文, 英文, 构件名, 摆件名开头)
    ("roof", "瓦作与屋脊", "Roof Tiles and Ridges", "tile_ wall_ridge main_ridge sloping_ upturned_ ridge_ glazed_", ""),
    ("carpentry", "斗拱、窗与栏杆", "Brackets, Windows and Railings", "bracket_ ice_crack stepped_lattice mullion railing leaning_bench lattice_door bamboo_blind stone_railing beam_brace palisade cloth_curtain paper_window", "moon_gate drum_door_stone"),
    ("palace", "宫墙与台基", "Palace Walls and Terraces", "palace_wall terrace_", ""),
    ("furnishing", "家具与陈设", "Furniture and Household Things", "eight_immortals long_bench square_stool round_back official_hat wine_jar smelter_mouth shop_counter_corner canopy_bed",
     "chess_table stove_wok chopping_block hide_frame net_rack spirit_tablet kite_ scarecrow well_ hitching_post salt_sack hemp_sack box_bellows folding_screen long_table scroll_shelf curio_shelf medicine_cabinet shop_counter "
     "luohan_bed seat_screen robe_rack dressing_table pawn_counter rush_cushion tea_set wine_set writing_set hanging_scroll_ door_knocker shoes_row straw_sandal ledger_open bedroll_ white_brow_ bear_pelt_bedding sutra_stone_case shoal_bone_case jade_sword_case"),
    ("lights", "灯烛", "Lamps and Candles", "candle_stand oil_lamp stone_lamp", "ever_burning_lamp"),
    ("yard", "灶间与院落", "Kitchen and Yard", "", "water_vat rice_jar grain_bin woven_basket steamer_stack cutting_board feed_trough millstone drying_ winnowing_tray hay_stack firewood_pile stone_mortar herb_rack signpost bird_nest camp_pot axe_hook_ hanging_fruit_ hollow_offerings resin_drip amber_lump cormorant_ jade_grinding_bench"),
    ("carry", "器物与乐器", "Things to Carry and Play", "",
     "pipa paper_lantern rope_coil punt_pole open_ledger abacus wiping_cloth guqin xiao dizi erhu suona gong bangzi scroll maobi yantai palace_lantern "
     "storm_lantern fish_basket shoulder_pole torch fishing_pole hoe sickle straw_broom dishcloth clay_cup grinding_block bronze_jue bronze_zun bronze_ding lacquer_ clay_jar clay_urn vine_ fallen_lantern fallen_pack bone_carry_frame bone_sorting_cloth"),
    ("training", "练武器械", "Training Gear", "wooden_dummy plum_stake", "stone_barbell sand_bag archery_target training_sandbag"),
    ("arms", "兵器、刑具与陷坑", "Arms, Punishment and Pitfalls", "weapon_rack sharp_stakes false_turf",
     "broken_sword halberd_ torture_rack escort_flag barricade_ sword_throne war_drum beast_trap greatsword_in_burl wedged_ iron_piton fallen_claw frost_sword_cradle ice_bound_arms frost_bedside_rack thunder_sword_stone thunder_chain_stake chief_ niche_broken_chain"),
    ("figures", "石像、佛像与兵俑", "Statues and Clay Figures", "", "clay_ stone_guardian stone_lion idol_ buddha_ arhat_ figurine_ tomb_beast stone_horse amber_sleeper_ dusty_lotus_seat spine_seat fallen_buddha_finger"),
    ("steles", "碑石与坟茔", "Steles and Graves", "", "turtle_stele stele_ boundary_stone grave_ coffin_ stone_sarcophagus ice_coffin burial_chest bone_pile remains_in_vines carved_names_ thunder_name_stele shoal_paw_stele shoal_spear_stone mason_tally_stele dust_footprints"),
    ("ritual", "钟鼓、香炉与仪象", "Bells, Drums and Instruments", "", "bronze_bell bell_striker drum_ stone_drum incense_ offering_table merit_box armillary gnomon sundial prayer_flag temple_block bowl_chime offering_dishes wish_ dead_votive_lamps tooth_offering thunder_rain_altar"),
    ("cloth", "布匹、垂绳与布棚", "Cloth, Rope and Awnings", "hanging_", "cloth_"),
    ("transport", "车船与攻城器械（摆设）", "Carts, Boats and Siege Engines (Decorative)", "",
     "escort_cart prison_cart ox_cart wheelbarrow carriage sedan_ litter awning_boat ferry fishing_boat raft pleasure_boat bed_crossbow stone_thrower siege_ battering_ram"),
]
CATS = [(k, zh, en, a, b + " " + packs.PREFIXES.get(k, "")) for k, zh, en, a, b in CATS[:-1] + [(*p, "", "") for p in packs.PAGES] + CATS[-1:]]
ROW = 26  # 图鉴一行几个汉字：一字 9 宽，两边各留 4
def w(p, o): p = O / p; p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, ensure_ascii=False, indent=2) + "\n")
lang = {}
for f in glob.glob(str(R / "assets/*/lang/zh_cn.json")): lang |= json.loads(pathlib.Path(f).read_text())
props = {}
whole = dict(packs.ITEM_PAGE)  # 指名归哪一页的件
for f in sorted((R / f"data/{NS}/prop").glob("*.json")):
    table = json.loads(f.read_text()); props |= table
    if f.stem in packs.TABLE_PAGE: whole |= dict.fromkeys(table, packs.TABLE_PAGE[f.stem])
parts = [k.split(".")[2] for k in json.loads((R / f"assets/{NS}/lang/zh_cn.json").read_text()) if k.startswith("block.") and k.count(".") == 2]
def cat(id, col):
    # 名字最长的那个开头说了算：war_drum 归兵器，stone_drum 归钟鼓
    hit = [(len(p), c[0]) for c in CATS for p in c[col].split() if id.startswith(p)]
    assert hit, f"{id} 没归类"; return max(hit)[1]
pages = {c[0]: [] for c in CATS}
for id in parts: pages[cat(id, 3)].append(id)
for id, spec in props.items():
    c = whole.get(id) or cat(id, 4)
    # 摆设版要写明，免得和 Vehicles 仓里能用的那件混
    assert not spec.get("replica") or lang[f"block.{NS}.{id}"].endswith("（摆设）"), id
    if spec.get("icon"): pages[c].append(id)
for k, t in lang.items():
    rows = [t[i:i + ROW] for i in range(0, len(t), ROW)] if k.startswith(f"block.{NS}.") and k.endswith(".description") else []
    # 末行只剩一两个字、标点顶在行首都难看，改句子
    assert len(rows) < 2 or len(rows[-1]) > 3 and not any(r[0] in "，。、；：」）！？" for r in rows[1:]), (k, rows)
used = [c for c in CATS if pages[c[0]]]
for c in used:
    body = []
    for id in pages[c[0]]:
        k = f"block.{NS}.{id}"; assert k in lang and k + ".description" in lang, k
        body.append({"type": "minecraft:item", "item": {"id": f"{NS}:{id}"},
                     "description": {"contents": {"translate": k, "extra": [{"text": "\n"}, {"translate": k + ".description"}]}, "width": ROW * 9 + 8}})
    w(f"data/{NS}/dialog/guide/{c[0]}.json", {"type": "minecraft:notice", "title": {"translate": f"guide.{NS}.{c[0]}"}, "body": body})
w(f"data/{NS}/dialog/guide.json", {"type": "minecraft:dialog_list", "title": {"translate": f"guide.{NS}.title"}, "columns": 2,
                                  "dialogs": [f"{NS}:guide/{c[0]}" for c in used]})
w("data/minecraft/tags/dialog/pause_screen_additions.json", {"values": [f"{NS}:guide"]})
for l, n, t in (("zh_cn", 1, "摆设与构件图鉴"), ("en_us", 2, "Decor and Building Parts")):
    w(f"assets/{NS}_guide/lang/{l}.json", {f"guide.{NS}.title": t, **{f"guide.{NS}.{c[0]}": c[n] for c in CATS}})
if len(sys.argv) < 3:
    wiki = pathlib.Path(__file__).resolve().parent.parent / "docs/wiki/Home.md"; n = sum(map(len, pages.values()))
    wiki.write_text(wiki.read_text().split("## 清单（")[0] + f"## 清单（{n} 件）\n\n" + "\n\n".join(
        f"### {c[1]}\n\n| 方块 | 名字 |\n|---|---|\n" + "\n".join(f"| `{i}` | {lang[f'block.{NS}.{i}']} |" for i in pages[c[0]]) for c in used) + "\n")
print({k: len(v) for k, v in pages.items()}, "共", sum(map(len, pages.values())))
