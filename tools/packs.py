"""战场、魔教、寺观、宗门四家摆设的来路和图鉴归类，acquire.py、guide.py 并进各自的表。写法同 acquire.py。"""
SHAPED = {
    "cushion_new": "EyE", "cushion_worn": "EwE", "sword_rack_twelve": "SIS/PPP/SIS", "lot_tube": "SSS/B B/BBB", "merit_chest": "PNP/PcP/PPP",
    "sutra_shelf": "PPP/OOO/PPP", "reading_desk": "O  /PPP/S S", "refectory_table": "PPP/L L", "refectory_bench": "PPP/T T/S S",
    "refectory_cauldron": "N N/III/kkk", "scripture_cabinet_revolving": "POP/OLO/POP", "sutra_blocks_rack": "SPS/SPS/SDS",
    "wooden_fish_long": "T T/LPL", "cloud_gong": "TTT/CCC/ C ", "stove_giant": "IkI/kkk/VhV", "firewood_stack": "SLS/LLL",
    "ding_tripod": "C C/CCC/c c", "incense_burner_giant": "LPL/CCC/CCC", "bagua_burner": "CDC/CZC", "stone_lantern": "QQQ/QHQ/ Q ",
    "temple_banner_long": "Sy /Sy /SR ", "daoist_banner": "Sn /Sn /SZ ", "whisk_stand": "W/S/P", "bronze_mirror": " C /CGC/ S ",
    "altar_table": "RRR/PPP/L L", "altar_set": "H H/cCc", "scripture_box": "OOO/PyP", "geomancer_compass": "PcP/cNc/PcP",
    "ledger_long_table": "O O/PPP/L L", "star_ledger_shelf": "PPP/ObO/PPP", "incense_goods_tray": "rEr/PPP", "gate_great_lamp": "CCC/HHH/CCC",
    "incense_stall": "RWR/SHS/PPP", "sutra_drying_rack": "OOO/S S/S S", "bead_string_rack": "STS/LLL/S S", "dummy_ring_post": "CLC/ L ",
    "dummy_spinning": "SLS/SLS/ k ", "dummy_straw": "EYE/ S ", "rack_spear": "N N/S S/PPP", "rack_saber": "II /PPP", "rack_staff": "S S/S S/PPP",
    "alley_dummy": " L /SLS/PLP", "stone_lock_small": "S/K", "stone_lock_medium": "SS/KK", "stone_lock_large": "SSS/KKK",
    "training_vat": "V V/V V/VVV", "water_buckets": "S S/SSS/P P", "sword_test_stone": "I/K/K", "dog_staff_rack": "B B/B B/PPP",
    "name_tag_rack": "PPP/SOS/SOS", "ice_gear_rack": "N N/SSS/S S", "signal_mirror": " C /CCC/S S", "acupoint_figure": "WDW/ W /W W",
    "medicine_cabinet_tall": "PvP/PEP/PvP", "medicine_roller": " S /NIN/ K ", "herb_tray_roots": "vBv", "herb_tray_petals": "rBy",
    "sickbed": "W  /EEE/PPP", "herb_name_slip": "BD", "healer_price_board": "PDP/ S ", "herb_dengzi": " S /cNc", "pulse_pillow": "uEu",
    "splint_rack": "SSS/PWP/S S", "herb_chart_scroll": "S/O/v", "hanging_medicine_pouches": " T /wEw", "scholar_desk": "ODF/PPP/S S",
    "roll_book": " OF/PPP", "tiger_chair": "PoP/PUP/S S", "printing_blocks": "D /PP", "library_ladder": "SPS/S S/SPS",
    "mountain_river_map": "OOO/ObO/OOO", "wen_book_casket": "cOc/PCP", "gift_box_pile": "RPR/PPP", "gear_peg_rack": "cCc/PPP/cCc",
    "spyglass_stand": "GCC/ S /S S", "motto_board": "PPP/DGD", "trap_floor": "PPP/ N /PPP", "step_plates": "K K/QNQ/K K", "food_chute": "PNP/PPP/P  ",
    "boulder_chute": "k  /PPP/L L", "bowl_table": "VVV/PPP/S S", "beggar_bowl": "VkV", "hanging_bowl": "T/V", "patchwork_canopy": "RuW/S S/S S",
    "mooring_post": " T /TLT/ L ", "fishing_net_pile": "TTT/TkT", "lever_winch": "SI /TIT/ L ", "conch_rack": "SMS/S S", "ice_fishing": " S /ST /PkP",
    "garden_fence": "SvS/SSS", "garden_fence_corner": "Sv/SS", "garden_fence_gate": "S S/SvS", "water_wheel": "SPS/PLP/SPS", "stone_mill": "SK /KKK",
    "farm_buckets": "STS/P P", "carry_load": "SSS/T T/P P", "flower_rack_open": " v /SSS/S S", "flower_rack_shut": "www/SvS/S S",
    "tea_stove": "N N/VkV/VhV", "withering_rack": "BBB/SvS/BBB", "hide_drying_rail": "SSS/UUU/S S", "bee_hives": "BYB/PPP",
    "casting_crucible": "S S/VhV/VVV", "planing_bench": "PIP/L L", "great_snow_broom": " S /BBB/BBB", "spinning_wheel": "STS/PTP",
    "butter_churn": " S /PPP/PUP", "empty_eagle_perch": "SUS/ S ", "lacquer_black_bucket": "PDP/ P ", "lacquer_white_bucket": "PZP/ P ",
    "lacquer_wringing_rack": "SwS/S S", "dressed_stone_pile": "KQK/QKQ", "ropeway_pulley_frame": "LSL/STS/L L", "bamboo_flume": "B B/BBB",
    "bamboo_flume_end": "B B/ B ", "tea_basket_scale": "SNS/BTB/S S", "winnowing_machine": "PPP/SLS/PPP", "dragon_bone_pump": "SLS/PTP/PPP",
    "threshing_tub": "BBB/PEP/PPP", "potter_wheel": " V /PPP/ L ", "saggar_stack": "V V/VVV/V V", "silkworm_tray_rack": "BWB/BWB/BWB",
    "silk_reeler": "SLS/TVT/VhV", "hen_coop": "EEE/PFP/S S", "mudbrick_rack": "VEV/PPP/VEV", "noodle_cauldron": "I I/EkE/khk",
    "command_arrow_tube": "SFS/BrB/BBB", "sand_table": "bEr/PPP/L L", "drum_cart": "rUr/PLP/S S", "stretcher": "SWS/SWS/S S",
    "field_medicine_chest": "PnP/PIP/PPP", "army_cauldron": "I I/ChC/III", "standing_pavise": "PIP/PPP/S  ", "armor_stand_general": "IUI/ S /PPP",
    "campaign_map_screen": "SOS/OOO/P P", "patient_mat": "EEE/WWU", "horse_trough": "L L/LLL", "crossbow_rack": "STS/SSS/P P",
    "camp_flagpole": "Suu/Soo/S  ", "camp_lantern_pole": "STS/SOH/SOH", "field_forge": "UhU/kIk/kkk", "wind_bell": " T /CCC/ c ",
    "abatis": "S S/LSL/SLS", "camp_bonfire": "S S/LhL/kLk", "boulder_heap": " k /kkk", "tent_pup": " S /WTW/WSW", "tent_squad": "SSS/WWW/WTW",
    "tent_captain": "WLW/WoW/WTW", "bandage_line": "TTT/SWS/S S", "fodder_rack": "SYS/SSS/S S", "scaling_ladder": "NSN/SSS/S S",
    "war_saddle_rack": "U U/SLS/S S", "army_waterskin_rack": "SSS/UTU/S S", "picket_rope": "TTT/L L", "boots_by_fire": "U U/SSS/ h ",
    "camp_latrine_screen": "SES/E E/SES", "fletcher_bench": "FTF/PPP/S S", "armor_mending_bench": "NUN/PPP/S S", "letter_table": "OD /PPP/P P",
    "folded_tent_bundle": "TWT/WSW/TWT", "night_watch_drum": "SST/S B/k  ", "earth_gabion": "SVS/SkS/SkS", "sandbag_wall": "TwT/wsw",
    "stake_wall": "S S/LTL/LTL", "caltrop_scatter": " N /N N/ N *2", "scavenger_sorting_mat": "NcN/www", "grave_offering_row": "EaA/VVV",
    "ribbon_branch": "RSW/ S /kkk",
}
CUT = {
    "pond_railing": "stone", "pond_railing_post": "stone", "pond_railing_corner": "stone", "pond_railing_end": "stone", "terrace_table": "stone",
}
# 扛不走的，敲掉只剩碎料：[(物品, 最少, 最多)]
DEBRIS = {
    "buddha_teaching_seat": [("cobblestone", 4, 8)], "buddha_teaching": [("cobblestone", 4, 8)], "buddha_teaching_halo": [("stick", 4, 8)],
    "buddha_dhyana_seat": [("cobblestone", 4, 8)], "buddha_dhyana": [("cobblestone", 4, 8)], "buddha_dhyana_halo": [("stick", 2, 5)],
    "buddha_healing_seat": [("cobblestone", 4, 8)], "buddha_healing": [("cobblestone", 4, 8)], "buddha_healing_halo": [("stick", 4, 8)],
    "guardian_heng": [("cobblestone", 4, 8)], "guardian_ha": [("cobblestone", 4, 8)], "heavenly_king_chiguo": [("clay_ball", 4, 8)],
    "heavenly_king_zengzhang": [("clay_ball", 4, 8)], "heavenly_king_guangmu": [("clay_ball", 4, 8)], "heavenly_king_duowen": [("clay_ball", 4, 8)],
    "weituo_standing": [("clay_ball", 1, 3)], "temple_guardian_open": [("cobblestone", 1, 3)], "temple_guardian_shut": [("cobblestone", 1, 3)],
    "zhenwu_general_flag": [("clay_ball", 1, 3)], "zhenwu_general_sword": [("clay_ball", 1, 3)], "zhenwu_general_book": [("clay_ball", 1, 3)],
    "zhenwu_general_whip": [("clay_ball", 1, 3)], "maitreya_seated": [("clay_ball", 4, 8)], "jianzhai_bodhisattva": [("clay_ball", 1, 3)],
    "samantabhadra_on_elephant": [("clay_ball", 4, 8)], "zhenwu_great": [("clay_ball", 4, 8)], "swordsman_standing": [("cobblestone", 2, 5)],
    "zhenwu_seated": [("cobblestone", 2, 5)], "snow_beast": [("cobblestone", 2, 5)], "primordial_lady": [("cobblestone", 2, 5)],
    "vairocana_bronze": [("copper_nugget", 4, 8)], "dragon_general": [("clay_ball", 1, 3)], "tiger_general": [("clay_ball", 2, 5)],
    "arhat_mural_east": [("cobblestone", 4, 8)], "arhat_mural_west": [("cobblestone", 4, 8)], "arhat_mural_back": [("cobblestone", 4, 8)],
    "white_elephant": [("cobblestone", 4, 8)], "shadow_wall": [("cobblestone", 2, 5)], "stone_beast_horned": [("cobblestone", 1, 3)],
    "stone_beast_winged": [("cobblestone", 1, 3)], "sutra_pillar": [("cobblestone", 2, 5)], "plum_post_new": [("stick", 1, 3)],
    "plum_post_worn": [("stick", 1, 3)], "plum_post_split": [("stick", 1, 3)], "sunken_tile_a": [("cobblestone", 1, 3)],
    "sunken_tile_b": [("cobblestone", 1, 3)], "donor_stele": [("cobblestone", 1, 3)], "small_stupa_blank": [("cobblestone", 1, 3)],
    "small_stupa_carved": [("cobblestone", 1, 3)], "ridge_tag_post": [("stick", 1, 3)], "water_post": [("stick", 1, 3)],
    "loose_step_a": [("cobblestone", 1, 3)], "loose_step_b": [("cobblestone", 1, 3)], "loose_step_c": [("cobblestone", 1, 3)],
    "elephant_kneeling_a": [("cobblestone", 2, 5)], "elephant_kneeling_b": [("cobblestone", 2, 5)], "cliff_plea_sign": [("stick", 1, 3)],
    "nameless_grave_tablet": [("stick", 1, 3)], "thousand_buddha_a": [("cobblestone", 1, 3)], "thousand_buddha_b": [("cobblestone", 1, 3)],
    "drill_rule_board": [("stick", 1, 3)], "valley_stone": [("cobblestone", 1, 3)], "beggar_rules_wall": [("cobblestone", 1, 3)],
    "quarry_wedge_face": [("cobblestone", 4, 8)], "kinnara_fire_staff": [("stick", 2, 5)], "arhat_a01": [("clay_ball", 1, 3)],
    "arhat_a02": [("clay_ball", 1, 3)], "arhat_a03": [("clay_ball", 1, 3)], "arhat_a04": [("clay_ball", 1, 3)], "arhat_a05": [("clay_ball", 1, 3)],
    "arhat_a06": [("clay_ball", 1, 3)], "arhat_a07": [("clay_ball", 1, 3)], "arhat_a08": [("clay_ball", 1, 3)], "arhat_a09": [("clay_ball", 1, 3)],
    "arhat_a10": [("clay_ball", 1, 3)], "arhat_a11": [("clay_ball", 1, 3)], "arhat_a12": [("clay_ball", 1, 3)], "arhat_a13": [("clay_ball", 1, 3)],
    "arhat_a14": [("clay_ball", 1, 3)], "arhat_a15": [("clay_ball", 1, 3)], "arhat_a16": [("clay_ball", 1, 3)], "arhat_a17": [("clay_ball", 1, 3)],
    "arhat_a18": [("clay_ball", 1, 3)], "charcoal_road": [("charcoal", 1, 1)], "charcoal_people": [("charcoal", 1, 1)],
    "charcoal_count": [("charcoal", 1, 1)], "great_blade_up": [("iron_ingot", 2, 4)], "great_blade_down": [("iron_ingot", 2, 4)],
    "gear_wall_large": [("copper_nugget", 4, 8)], "gear_wall_small": [("copper_nugget", 2, 5)],
    "gear_shaft_upright": [("copper_nugget", 2, 5), ("stick", 1, 3)], "turntable_floor": [("oak_planks", 2, 4), ("copper_nugget", 2, 5)],
    "medicine_jar_row": [("brick", 1, 3)], "scolding_letters": [("paper", 1, 2)], "ship_nail_chest": [("iron_nugget", 4, 8)],
    "rope_twister": [("string", 2, 5), ("stick", 1, 3)], "ropeway_basket": [("bamboo", 2, 5), ("string", 1, 2)],
    "nan_pit_oven": [("clay_ball", 4, 8)], "trap_floor_open": [("oak_planks", 2, 4)], "arrow_store": [("arrow", 4, 8), ("stick", 2, 4)],
    "rolling_logs": [("oak_log", 3, 5)], "ration_stack": [("wheat", 2, 4)], "tent_infirmary": [("white_wool", 4, 8), ("oak_log", 2, 4)],
    "grain_cart": [("oak_planks", 3, 6), ("wheat", 3, 6)], "water_cart": [("oak_planks", 3, 6), ("iron_nugget", 4, 9)],
    "spear_stack": [("stick", 2, 4), ("iron_nugget", 3, 6)], "shield_stack": [("oak_planks", 2, 4)],
    "gate_blade_cart": [("oak_log", 2, 4), ("iron_ingot", 2, 4)], "mantlet_cart": [("oak_log", 2, 4), ("leather", 1, 3)],
    "nest_cart": [("oak_log", 4, 8), ("leather", 1, 2)], "wolf_fang_slab": [("oak_log", 3, 5), ("iron_ingot", 2, 5)],
    "fire_oil_engine": [("copper_ingot", 3, 5), ("iron_ingot", 1, 2)], "relic_intact_jian": [("iron_nugget", 1, 3)],
    "relic_intact_saber": [("iron_nugget", 1, 3)], "relic_intact_spear": [("iron_nugget", 1, 3), ("stick", 1, 1)],
    "relic_intact_pair": [("iron_nugget", 2, 4)], "relic_sword_1": [("iron_nugget", 1, 2)], "relic_sword_2": [("iron_nugget", 1, 2)],
    "relic_sword_3": [("iron_nugget", 1, 2)], "relic_sword_5": [("iron_nugget", 1, 2)], "relic_sword_7": [("iron_nugget", 1, 2)],
    "relic_sword_4": [("iron_nugget", 3, 6)], "relic_sword_6": [("iron_nugget", 2, 4)], "relic_sword_8": [("iron_nugget", 1, 3)],
    "relic_sword_9": [("iron_nugget", 1, 2), ("cobblestone", 1, 1)], "relic_sword_10": [("iron_nugget", 2, 4)],
    "surrendered_arms": [("iron_nugget", 4, 9), ("stick", 2, 3)], "dropped_arms": [("iron_nugget", 4, 9), ("stick", 1, 2)],
    "torn_standard": [("stick", 1, 2)], "fallen_standard": [("stick", 1, 2), ("string", 1, 1)], "shattered_armor": [("iron_nugget", 2, 4)],
    "buried_war_drum": [("leather", 1, 1), ("stick", 2, 4)], "broken_spear_thicket": [("stick", 3, 5)], "arrow_ridden_post": [("stick", 2, 3)],
    "rotted_siege_wreck": [("stick", 3, 6), ("iron_nugget", 2, 4)], "named_grave_stone": [("cobblestone", 1, 3)],
    "nameless_stone_1": [("cobblestone", 1, 3)], "nameless_stone_2": [("cobblestone", 1, 3)], "nameless_stone_3": [("cobblestone", 1, 3)],
    "pagoda_finial": [("cobblestone", 2, 5), ("copper_nugget", 3, 7)], "pagoda_finial_fallen": [("copper_nugget", 8, 16)],
    "wind_bell_fallen": [("copper_nugget", 3, 6)], "chain_anchor": [("cobblestone", 4, 8), ("iron_nugget", 2, 5)],
    "broken_giant_chain": [("iron_ingot", 1, 2)], "stake_wall_breach": [("stick", 3, 6), ("string", 1, 2)],
    "spent_arrows": [("arrow", 1, 3), ("stick", 1, 3)], "burnt_tent": [("charcoal", 1, 3)], "collapsed_tent": [("white_wool", 2, 4), ("stick", 1, 3)],
    "overturned_cart": [("oak_planks", 2, 5), ("wheat", 1, 3)], "split_ram_log": [("oak_log", 1, 3), ("iron_nugget", 2, 5)],
    "sword_in_trunk": [("oak_log", 1, 2), ("iron_nugget", 1, 2)], "wheel_half_sunk": [("stick", 2, 4)],
    "rusted_arms_pile": [("iron_nugget", 4, 8), ("stick", 1, 3)], "trench_overgrown": [("dirt", 1, 3)],
    "unclaimed_belongings_rows": [("string", 1, 2)], "helmets_on_stakes": [("iron_nugget", 3, 7), ("stick", 2, 4)],
    "returned_armband_basket": [("string", 2, 4)], "shroud_cloth_cutting_spot": [("white_wool", 1, 3), ("stick", 2, 4)],
    "lamp_collecting_crate": [("brick", 1, 3), ("stick", 1, 3)], "horse_waiting_saddle": [("leather", 1, 3)],
    "gravediggers_resting_shovels": [("stick", 2, 5), ("iron_nugget", 2, 4)], "grain_returned_sacks": [("wheat", 3, 6), ("stick", 1, 3)],
    "burned_banner_ash_ring": [("charcoal", 1, 2), ("copper_nugget", 1, 3)], "new_grass_arrow_field": [("stick", 1, 3), ("feather", 1, 2)],
    "demon_high_seat": [("cobblestone", 2, 5), ("stick", 1, 3)], "seal_stele": [("cobblestone", 4, 8)],
    "gate_winch": [("stick", 4, 8), ("iron_nugget", 3, 7)], "cliff_basket": [("stick", 2, 6), ("string", 1, 3)], "corpse_bed": [("stick", 2, 5)],
    "chained_coffin": [("stick", 2, 6), ("iron_nugget", 3, 7)], "demon_altar": [("cobblestone", 4, 8)],
    "fire_temple_altar": [("copper_nugget", 6, 12), ("cobblestone", 1, 3)], "unsleeping_stele": [("cobblestone", 4, 8)],
    "iron_cage": [("iron_nugget", 6, 12)], "wall_shackles": [("iron_nugget", 2, 5)], "water_cell_grate": [("iron_nugget", 3, 7)],
    "gu_urn": [("brick", 1, 3)], "corpse_bell_post": [("stick", 1, 3), ("copper_nugget", 2, 5)], "snake_basket": [("bamboo", 2, 4)],
    "gu_tally_rack": [("bamboo", 1, 3)], "war_proclamation": [("paper", 1, 1)], "empty_lamp_niche": [("sandstone", 1, 3)],
    "courtesy_water_ledge": [("sandstone", 1, 3)], "cinnabar_trough": [("cobblestone", 2, 5), ("red_dye", 1, 2)],
    "leaning_post_row": [("stick", 2, 6), ("string", 1, 3)], "herb_specimen_wall": [("bamboo", 2, 4), ("paper", 1, 4)],
    "village_name_boards": [("stick", 2, 5)], "name_plaque_wall": [("stick", 2, 5)],
}
# 只在场景里捡得到、整件拿得走
FOUND = """
    saber_manual borrowed_book_box spade_in_bank empty_tea_tins lost_child_shoe commander_banner sect_banner_temple sect_banner_taoist
    sect_banner_peak sect_banner_snow sect_banner_twin sect_banner_sail sect_banner_healer sect_banner_scholar cauldron_garden returned_letter_jar
    altar_lamp_lit altar_lamp_new altar_lamp_out altar_vessels bell_staff_stand bitter_water_vat bronze_light_mirror camel_saddle_rack corpse_lamp
    demon_field_flag demon_fire_basin demon_long_banner demon_totem_pole face_washing_stand gu_gauze_cage gu_jar_shelf gu_listen_stool
    guest_antidote_tray justice_board lamp_oil_jar lamp_oil_jar_open long_pole_rack mask_rack mosquito_smudge_pot packed_bundle_by_door
    paper_attendant paper_craft_bench paper_drying_frame patrol_tally_box poison_furnace probe_pole_rack sacred_brazier sand_rake_stand sand_sledge
    snake_slough_drape sole_writing_stand stone_scripture_rubbing_frame unpaid_bill_spike venom_shelf verdigris_lamp waterskin_rack
""".split()
RELICS = ["helmet_bird_nest", "spent_oil_lamp"]
# 图鉴：整包归一页的，和按件归的
TABLE_PAGE = {"warprops": "camp", "sectprops_b": "cult"}
PAGES = [["temple", "寺观陈设", "Temple Furnishings"], ["camp", "营寨与战场", "Camp and Battlefield"], ["cult", "魔教与边地", "Cults and Borderlands"], ["craft", "作坊、田庄与机关", "Workshops, Farms and Mechanisms"]]
PREFIXES = {
    "temple": """
    cushion_ lot_tube merit_chest sutra_ reading_desk scripture_ wooden_fish_long cloud_gong ding_tripod bagua_burner stone_lantern temple_banner_long
    daoist_banner whisk_stand bronze_mirror altar_ geomancer_compass incense_burner_giant incense_stall incense_goods_tray thousand_buddha_
    arhat_mural_ shadow_wall gate_great_lamp bead_string_rack donor_stele small_stupa_ pond_railing
""",
    "figures": """
    guardian_ heavenly_king_ weituo_ temple_guardian_ zhenwu_ maitreya_ jianzhai_ white_elephant samantabhadra_ swordsman_standing stone_beast_
    snow_beast elephant_kneeling_ primordial_lady vairocana_ dragon_general tiger_general kinnara_ arhat_a
""",
    "training": """
    sword_rack_twelve dummy_ rack_spear rack_saber rack_staff stone_lock_ plum_post_ sunken_tile_ training_vat water_buckets sword_test_stone
    dog_staff_rack name_tag_rack water_post great_blade_ alley_dummy ice_gear_rack drill_rule_board acupoint_figure
""",
    "furnishing": """
    refectory_table refectory_bench medicine_cabinet_tall scholar_desk tiger_chair ledger_long_table terrace_table sickbed roll_book bowl_table
    star_ledger_shelf healer_price_board herb_dengzi pulse_pillow splint_rack herb_chart_scroll medicine_jar_row hanging_medicine_pouches
    scolding_letters saber_manual printing_blocks library_ladder mountain_river_map borrowed_book_box wen_book_casket gift_box_pile motto_board
""",
    "yard": """
    refectory_cauldron stove_giant firewood_stack beggar_bowl hanging_bowl flower_rack_ garden_fence patchwork_canopy noodle_cauldron nan_pit_oven
    butter_churn great_snow_broom hen_coop lost_child_shoe empty_eagle_perch charcoal_
""",
    "steles": """
    cliff_plea_sign nameless_grave_tablet valley_stone beggar_rules_wall
""",
    "craft": """
    medicine_roller herb_tray_ herb_name_slip mooring_post fishing_net_pile water_wheel stone_mill farm_buckets carry_load tea_ withering_rack
    ridge_tag_post lever_winch conch_rack ice_fishing hide_drying_rail loose_step_ gear_ turntable_floor signal_mirror bee_hives spade_in_bank
    ropeway_ empty_tea_tins casting_crucible planing_bench ship_nail_chest rope_twister spyglass_stand spinning_wheel lacquer_ dressed_stone_pile
    quarry_wedge_face bamboo_flume step_plates trap_floor boulder_chute food_chute winnowing_machine dragon_bone_pump threshing_tub potter_wheel
    saggar_stack silk mudbrick_rack
""",
}

import packs_cloud as cloud, packs_origin as origin
SHAPED |= cloud.SHAPED; DEBRIS |= cloud.DEBRIS; FOUND += cloud.FOUND; RELICS += cloud.RELICS; PAGES += cloud.PAGES
SHAPED |= origin.SHAPED; DEBRIS |= origin.DEBRIS; FOUND += origin.FOUND; TABLE_PAGE |= origin.TABLE_PAGE
ITEM_PAGE = {i: page for table in (cloud.ITEMS, origin.ITEMS) for page, ids in table.items() for i in ids.split()}
import packs_stools as stools
SHAPED |= stools.SHAPED; ITEM_PAGE |= {i: page for page, ids in stools.ITEMS.items() for i in ids.split()}
