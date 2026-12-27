"""python3 tools/acquire.py <树的资源目录> [输出资源目录]：摆件的来路——配方、扛不走的场景敲碎掉料、古物标签。
各家再并资源会把掉落表冲回「掉自己」，并完要重跑。进不了创造页的不出配方。扛不走的带精准采集敲才掉它自己，和原版玻璃一样。"""
import glob, json, pathlib, sys
import packs
NS = "meridian_decor"; R = pathlib.Path(sys.argv[1]); O = pathlib.Path(sys.argv[2] if len(sys.argv) > 2 else sys.argv[1])
K = {"P": "#minecraft:planks", "L": "#minecraft:logs", "S": "minecraft:stick", "B": "minecraft:bamboo", "T": "minecraft:string", "O": "minecraft:paper",
     "U": "minecraft:leather", "I": "minecraft:iron_ingot", "N": "minecraft:iron_nugget", "C": "minecraft:copper_ingot", "c": "minecraft:copper_nugget", "G": "minecraft:gold_nugget",
     "K": "minecraft:stone", "Q": "minecraft:stone_bricks", "k": "minecraft:cobblestone", "V": "minecraft:clay_ball", "E": "minecraft:wheat", "Y": "minecraft:hay_block",
     "H": "minecraft:torch", "h": "#minecraft:coals", "F": "minecraft:feather", "f": "#minecraft:fishes", "A": "minecraft:apple", "a": "minecraft:bread", "m": "minecraft:porkchop",
     "D": "minecraft:black_dye", "Z": "minecraft:white_dye", "b": "minecraft:blue_dye", "r": "minecraft:red_dye",
     "W": "minecraft:white_wool", "w": "minecraft:light_gray_wool", "R": "minecraft:red_wool", "y": "minecraft:yellow_wool", "u": "minecraft:blue_wool",
     "o": "minecraft:orange_wool", "n": "minecraft:cyan_wool", "p": "minecraft:pink_wool", "v": "minecraft:vine", "M": "minecraft:bone",
     "s": "minecraft:sand", "x": "minecraft:stone_axe", "X": "minecraft:iron_axe", "j": f"{NS}:abacus"}
SHAPED = {  # 件名: 行用 / 隔开，末尾 *n 是一次出几件
    # 手里拿的
    "pipa": " S/PT/PT", "guqin": "PPP/TTT", "erhu": " S/TS/U ", "xiao": "B/B/B", "dizi": "BBB/  T", "suona": "S/S/C", "gong": "T T/ C /  S", "bangzi": "LS",
    "paper_lantern": " S /OHO/ O ", "palace_lantern": "PSP/OHO/PTP", "storm_lantern": "NON/OHO/NON", "torch": "W/N/S",
    "rope_coil": "TT/TT/TT*2", "punt_pole": "N/B/B", "shoulder_pole": "BBB/T T", "fish_basket": "BTB/BfB/ B ", "fishing_pole": "  B/ BT/B T",
    "hoe": "NN/ S/ S", "sickle": "NN/S ", "straw_broom": "S/E/E", "grinding_block": "K/L", "clay_cup": "V/V*2", "wiping_cloth": "TW*2", "dishcloth": "T/w*2",
    "open_ledger": "OO/bT", "abacus": "SCS/PPP/SSS", "scroll": "S/O/T", "scroll_open": "SOS", "maobi": "F/B", "yantai": "D/K",
    # 自己做得出的家什
    "scarecrow": " E /SES/ S ", "chopping_block": "I/L", "stove_wok": "I I/khk", "net_rack": "STS/STS/S S", "hide_frame": "SSS/SUS/S S", "well_windlass": "STS/SLS/k k",
    "archery_target": "O/Y/S", "signpost": "SP/PS/S ", "beast_trap": "NNN/I I", "camp_pot": " S /SIS/ShS", "herb_rack": "BBB/SES/BBB", "drum_on_stand": "U/L/S", "war_drum": "URU/PPP/S S",
    # 订做
    "chess_table": "DZ/KK", "stele_blank": "K/K/Q", "sundial_stone": " C/KK", "hitching_post": "L/T/L", "incense_burner_large": "C C/CCC/C C", "incense_burner_table": " S /C C/ C ",
    "spirit_tablet": "G/P/r", "temple_block": "L/r/S", "bowl_chime": "C C/ C / R ", "ever_burning_lamp": "H/C/K", "offering_dishes": "AaA/VVV", "wish_rack": "PPP/SRS/S S",
    "wish_ribbons": "R R/TcT", "prayer_flag_pole": "SR/Sy/Su", "idol_earth_god": "VGV/VVV", "idol_mountain_god": "PPP/PLP/PrP", "bronze_bell_hung": "SLS/CCC/C C",
    "bell_striker": "T T/LLL", "coffin_plain": "PPP/PTP/PPP", "coffin_black": "PPP/PDP/PPP",
    # 布料与杂货
    "kite_large": "OSO/SOS/ T ", "clay_jar_painted": "VrV/VVV", "drying_basket_grain": "EEE/BBB", "drying_basket_chili": "rrr/BBB", "escort_flag": "WWS/WWS/  S", "shoes_row": "EUw", "straw_sandal_broken": "ET", "ledger_open": "OOO/ D ",
    # 建木下、练功院里也做得出来的
    "axe_hook_empty": "N/T", "axe_hook_1": "N/T/x", "axe_hook_2": "N/T/X", "axe_hook_new": "NR/T /x ", "bedroll_tied": "www/T T/www", "bedroll_folded": "WW/ww",
    "vine_hat": "B/v", "vine_waterskin": "v/U/U", "vine_abacus": "v/j", "bone_carry_frame": "STS/SMS/T T", "bone_sorting_cloth": "MM/ww", "training_sandbag": "LLL/LUL/LsL",
    **{f"cloth_bolt_hanging_{n}": f"S/{w}/{w}" for n, w in dict(indigo="u", slate="n", madder="R", rose="p", gardenia="y", plain="W").items()},
    **{f"cloth_awning_{k}_{n}": p.replace("*", w) for k, p in dict(sag="***/***/S S", lean="** /***/S S", gable=" * /*S*/* *").items() for n, w in dict(cream="W", ochre="o", slate="n").items()},
    "barricade_spiked_3": "S S/LLL/S S", "barricade_spiked_5": "SSS/LLL/SSS",
}
CUT = {"stone_lion": "stone", "stone_lion_cub": "stone", "stone_mortar": "stone", "incense_burner_stone": "stone", "boundary_stone": "cobblestone"}
# 扛不走的场景：敲掉只剩碎料。料: [(物品, 最少, 最多)]
STONE, POT, TIMBER, PLATE = "cobblestone", "brick", "stick", "copper_nugget"
DEBRIS = {
    **{i: [(STONE, 1, 3)] for i in "stone_guardian_broken stele_broken stele_fallen stele_square arhat_tiger arhat_brow arhat_laugh idol_sea_goddess".split()},
    **{i: [(STONE, 2, 5)] for i in "stone_guardian stele_twin stele_leaning stone_lion_large stone_lion_large_cub arhat_dragon stone_sarcophagus stone_horse".split()},
    **{i: [(STONE, 4, 8)] for i in "turtle_stele stone_drum_gong stone_drum_shang stone_drum_jue stone_drum_zhi stone_drum_yu".split()},
    "gnomon_scale": [(STONE, 3, 6), (PLATE, 2, 5)],
    **{i: [(POT, 1, 3)] for i in "clay_archer clay_kneeling_archer clay_halberdier clay_general clay_archer_far clay_kneeling_archer_far clay_halberdier_far clay_half_buried clay_fallen clay_horse".split()},
    **{i: [("clay_ball", 2, 4)] for i in "idol_medicine_king idol_guandi idol_guanping idol_zhoucang idol_city_god idol_sage".split()},
    **{i: [(TIMBER, 1, 3)] for i in "grave_board grave_board_cross grave_board_split well_windlass_broken".split()},
    **{i: [(TIMBER, 2, 6)] for i in "clay_chariot coffin_hanging coffin_unfinished ice_coffin".split()},
    "greatsword_in_burl": [(TIMBER, 1, 3), ("iron_nugget", 2, 5)], "remains_in_vines": [("bone", 1, 3), ("vine", 1, 2)],
    "torture_rack": [(TIMBER, 2, 5), ("iron_nugget", 2, 6)], "drum_giant": [(TIMBER, 4, 8), ("leather", 1, 2)],
    "bronze_bell_frame": [(TIMBER, 1, 3), (PLATE, 3, 7)], "bronze_bell_sunken": [(PLATE, 8, 16)], "bronze_bell_giant": [(PLATE, 8, 16)],
    "buddha_seated": [(PLATE, 8, 16), ("gold_nugget", 1, 4)], "buddha_seated_small": [(PLATE, 5, 10)], "armillary_sphere": [(PLATE, 6, 12)],
    # 建木：断兵拔不出来，琥珀和刻名带不走
    **{i: [("iron_nugget", 1, 3)] for i in "wedged_sword wedged_spear wedged_saber iron_piton fallen_claw".split()}, "wedged_arrows": [(TIMBER, 1, 3), ("flint", 1, 2)],
    **{i: [("resin_clump", 2, 4)] for i in "amber_sleeper_1 amber_sleeper_2 amber_sleeper_3 amber_lump".split()}, "resin_drip": [("resin_clump", 1, 2)],
    **{i: [(TIMBER, 1, 2)] for i in ("carved_names_1", "carved_names_2")},
    # 龙骨滩、卧佛崖
    "spine_seat": [("bone", 2, 5)], **{i: [(STONE, 1, 3)] for i in "shoal_paw_stele shoal_spear_stone mason_tally_stele dusty_lotus_seat fallen_buddha_finger".split()},
    "niche_broken_chain": [(PLATE, 2, 5)], "dust_footprints": [], "dust_footprints_end": [],
    # 寒玉洞、引雷台、黑松寨：搬不动的座子
    "frost_sword_cradle": [(STONE, 1, 3)], "jade_grinding_bench": [(TIMBER, 1, 3), (STONE, 1, 1)], "ice_bound_arms": [("iron_nugget", 1, 4)], "frost_bedside_rack": [(TIMBER, 1, 3)],
    **{i: [(STONE, 1, 3)] for i in "thunder_sword_stone thunder_sword_stone_split thunder_name_stele".split()}, "thunder_chain_stake": [(PLATE, 3, 7)],
    "thunder_rain_altar": [(STONE, 1, 3), (PLATE, 1, 4)], "chief_blade_stand": [(TIMBER, 2, 4)], "chief_trophy_rack": [(TIMBER, 2, 4), ("iron_nugget", 1, 4)], "chief_arms_chain": [("iron_nugget", 2, 5)],
}
# 只在场景里捡得到、整件拿得走，又不算古物
FOUND = ("axe_hook_3 hanging_fruit_s hanging_fruit_m hanging_fruit_l hollow_offerings fallen_lantern fallen_pack shoal_bone_case shoal_bone_case_open tooth_offering sutra_stone_case "
         "sutra_stone_case_open dead_votive_lamps jade_sword_case jade_sword_case_open cormorant_perched cormorant_drying").split()
# 配方在野兽仓（用它的虎王皮、虎王头骨、熊皮），这里不出
FOUND += ["white_brow_rug", "white_brow_skull_stand", "bear_pelt_bedding"]
RELICS = ("broken_sword_ground broken_sword_leaning broken_sword_lying broken_sword_cliff halberd_broken halberd_broken_low bronze_jue bronze_zun bronze_ding lacquer_ear_cups "
          "figurine_maid figurine_musician figurine_dancer tomb_beast clay_urn_broken burial_chest bone_pile bird_nest").split()

SHAPED |= packs.SHAPED; CUT |= packs.CUT; DEBRIS |= packs.DEBRIS; FOUND += packs.FOUND; RELICS += packs.RELICS

def w(p, o): p = O / p; p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, ensure_ascii=False, indent=2) + "\n")
props = {}
for f in sorted((R / f"data/{NS}/prop").glob("*.json")): props |= json.loads(f.read_text())
made = set(SHAPED) | set(CUT); own = {p.stem for p in (R / f"data/{NS}/recipe").glob("*.json")}
assert not made & set(DEBRIS) and not made & set(RELICS) and not set(DEBRIS) & set(RELICS)
assert not set(FOUND) & (made | set(DEBRIS) | set(RELICS))
known = made | set(DEBRIS) | set(RELICS) | set(FOUND)
assert known <= set(props), sorted(known - set(props))
# 车船器械的摆设版由 Vehicles 仓那件拆出来，废剑座世上一座：都不在这里给来路
lost = [i for i, p in props.items() if i not in known | own and i != "sword_throne" and (not p.get("replica") or p.get("handheld"))]
assert not lost, f"没定来路：{lost}"
wait = sorted(i for i in made if not props[i]["icon"])
for i, s in SHAPED.items():
    if i in wait: continue
    s, _, n = s.partition("*"); rows = s.split("/"); m = max(map(len, rows)); rows = [r.ljust(m) for r in rows]
    w(f"data/{NS}/recipe/{i}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": {c: K[c] for c in sorted(set("".join(rows)) - {" "})},
                                     "pattern": rows, "result": {"id": f"{NS}:{i}", "count": int(n or 1)}})
for i, s in CUT.items():
    if i not in wait: w(f"data/{NS}/recipe/{i}.json", {"type": "minecraft:stonecutting", "ingredient": f"minecraft:{s}", "result": {"id": f"{NS}:{i}"}})
SILK = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
WHOLE = {"condition": "minecraft:survives_explosion"}
for i, d in DEBRIS.items():
    w(f"data/{NS}/loot_table/blocks/{i}.json", {"type": "minecraft:block", "pools": [
        {"rolls": 1.0, "conditions": [SILK], "entries": [{"type": "minecraft:item", "name": f"{NS}:{i}"}]}] + [
        {"rolls": 1.0, "conditions": [WHOLE, {"condition": "minecraft:inverted", "term": SILK}],
         "entries": [{"type": "minecraft:item", "name": f"minecraft:{n}", "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": float(a), "max": float(b)}}]}]}
        for n, a, b in d], "random_sequence": f"{NS}:blocks/{i}"})
for t, ids in (("leaves_debris", DEBRIS), ("relics", RELICS), ("found", FOUND)): w(f"data/{NS}/tags/block/{t}.json", {"values": sorted(f"{NS}:{i}" for i in ids)})
w(f"data/{NS}/tags/item/relics.json", {"values": sorted(f"{NS}:{i}" for i in RELICS)})
print(f"配方 {len(made) - len(wait)}，等图标 {len(wait)}：{' '.join(wait)}；碎料 {len(DEBRIS)}；古物 {len(RELICS)}")
