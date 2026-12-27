"""市集、家宅、田庄、行旅、公门这批家什的来路和图鉴归类，packs.py 并进各自的表。写法同 acquire.py。"""
SHAPED = {
    "butcher_hook_rack": "LSL/NNN/LPL", "oil_umbrella_drying": "OOO/OSO/ S ", "dye_vat": "VbV/VuV/VVV", "washing_stones": "  S/kKk",
    "cutting_table": "nNS/PPP/S S", "lantern_frame_bench": "BOr/PPP/S S", "barber_carrying_stand": "SBS/C P/h P",
    "youtiao_fry_station": "IEP/VhS/V S", "flatbread_barrel_oven": "VVV/PhP/PPP", "soymilk_barrel_stand": "PTP/PPP/S S",
    "wonton_carrying_stand": "BBB/IHP/VhP", "noodle_drying_rods": "SSS/EEE/S S", "dough_kneading_trough": "wEw/PPP/S S",
    "pastry_mold_rack": "PPP/LSL/PPP", "pastry_glass_counter": "TTT/PaP/S S", "candied_haw_pole": "AEA/ESE/ S ", "sweet_potato_oven": "N N/VhV/VVV",
    "tavern_banner": "SS /Tu / u ", "storyteller_table": "RRR/PPP/S S", "rice_display_bins": "PPP/EEE/PPP", "grain_measure_set": "PSP/NPN",
    "crockery_straw_crate": "EVE/BVB/BBB", "oil_salt_jar_counter": "VVV/PPP/P P", "glazed_jar_shelf": "VVV/PPP/VVV",
    "peddler_wicker_tray": "BTB/BBB/S S", "cloth_bolt_shelf": "PuP/PwP/PWP", "cloth_measuring_counter": "cuW/PPP/S S",
    "charcoal_iron_stand": "wIh/PPP/S S", "sole_stitching_clamp": "TU /PPP/S S", "hat_block_shelf": "wBw/S S/PPP", "dye_sample_board": "uRy/PPP",
    "anvil_stump": "III/ I /NLN", "farm_tool_forge_rack": "SSS/NIN/S S", "carpenter_tool_wall": "INI/PPP/STS",
    "bamboo_splitting_horse": "BBB/SNS/P P", "tinker_stove": "VIV/VhU/kkk", "herb_sieve_stack": "TWT/S S/PPP", "herb_guillotine": " IS/PPP/S S",
    "moxa_treatment_chair": "BTh/BBB/B B", "decoction_stove_row": "VVV/hhh/PPP", "cupping_jar_tray": "BBB/PTP", "pill_rolling_board": "SLS/PPP",
    "bandage_boiling_pot": "SNS/IWI/hIh", "free_medicine_stand": "LOO/uuu/S S", "plank_bed_poor": "EwE/PPP/S S", "bamboo_couch": "BBB/TTT/B B",
    "scholar_day_bed": "POP/uuP/L L", "inn_double_bunk": "SwS/PPP/SwS", "wooden_cradle": "SSS/PWP/SPS", "trundle_child_bed": "RuW/PPP/L L",
    "camphor_chest_stack": "LcL/PPP/LcL", "washstand_basin": "S S/PCP/S S", "charcoal_brazier_low": "ChC/SPS", "baby_walker_frame": "P P/BPB/PPP",
    "mending_corner_basket": "uTN/BBB/B B", "chamber_pot_screen": "BBB/wrB/BPB", "low_dining_table_set": "VaV/PPP/SLS",
    "clay_stove_small": "VIV/VhV/VkV", "bowl_cupboard": "PPP/BVB/PVP", "pickle_jar_row": "V V/VVV/PPP", "rice_wine_brew_vat": "uPu/VEV/VVV",
    "tofu_hanging_cloth": "SSS/TWT/PPP", "koi_vat_lotus": "VfV/VvV/VVV", "porcelain_garden_stool": "VbV/VcV/VbV", "vase_plum_table": "SVC/PPP/S S",
    "parrot_stand": "CTC/CSC/ C ", "bamboo_chicken_cage": "BBB/BTB/B B", "pigsty_gate_panel": "LPL/LTL", "rope_twisting_hook": "S  /LEE/P P",
    "wardrobe_painted": "PrP/PWP/PyP", "wooden_plough": "S  /SLL/ IP", "field_harrow": "SPS/SkS/NNN", "bailing_bucket_rope": "T T/PPP/TPT",
    "seed_drill_cart": "S S/PEP/NSN", "seedling_carrier": "SSS/T T/BEB", "flail_rack": "SBS/TBT/SES", "mulberry_ladder_basket": "S S/SSS/SBv",
    "fruit_picking_crate": "WS /BAB/BBB", "mulberry_leaf_table": "NvB/PPP/S S", "cocoon_straw_hills": "E E/TET/BBB",
    "silk_doubling_frame": "SSS/TTT/SNS", "silk_hank_pole": "BBB/TTT/BkB", "cotton_bow_bench": "STS/WWW/PPP", "cotton_gin_rollers": "SLS/WIW/S S",
    "hemp_retting_bundle": "vvv/SNS/L L", "quilt_stitching_frame": "SWS/WuW/S S", "warping_pegs_wall": "STS/PTP/PSP",
    "indigo_vat_mash": "PSP/PbP/PNP", "fish_market_tubs": "PfP/PPP/S S", "fish_scaling_block": "fNS/PPP/S S", "salted_fish_racks": "fTf/SSS/SVS",
    "fortune_teller_table": "OyB/PPP/S S", "sugar_painting_stall": " SC/KPP/PhP", "dough_figurine_box": "PrP/EEE/PPP",
    "toy_seller_frame": "OSO/UBr/SSS", "shadow_puppet_booth": "SWS/UHU/PuP", "stage_mask_board": "OOO/rDZ/PPP", "weapon_props_barrel": "SOS/PrP/PPP",
    "makeup_mirror_table": "HCH/PPP/S S", "school_child_desks": "O O/PPP/SPS", "teacher_ruler_desk": "SOD/PPP/L L",
    "abacus_wall_teaching": "LLL/SPS/LLL", "striking_post_padded": "TLT/TLT/ k ", "liniment_shelf_dojo": "PVP/PWP/S S",
    "candle_rack_tiered": "HHH/NNN/I I", "coffin_trestles_empty": "PPP/S S/E E", "grave_offering_spread": "aAS/www",
    "bathhouse_soaking_tub": "PWP/PIP/PPP", "barber_chair_wood": "P S/PPP/SUS", "hot_towel_steamer": "BWB/VhV/V V",
    "brick_molding_table": "VSV/PPP/S S", "roof_tile_stack": "VVV/VVV/ h ", "wheel_spare_rack": "SSS/PNP/PIP", "hay_loft_ladder": "S S/YSY/YSY",
    "muleteer_wall_harness": "SSS/UTU/UcU", "inn_guest_board": "TTT/OOO/PPP", "kitchen_god_send_altar": "PPP/OrO/VVV",
    "spring_paste_table": "rOD/PPP/S S", "bamboo_firecracker_fire": "B B/BhB/SSS", "hanging_firecracker_string": "SrO/SrO/k  ",
    "running_horse_lantern": "SOS/OHO/SFS", "riddle_lantern_string": "TTT/OHO/OrO", "new_year_table_reunion": "faE/PPP/SPS",
    "red_paper_cut_window": "SOS/OrO/SOS", "zongzi_wrapping_bench": "BET/PPP/S S", "needle_floating_bowls": "VNV/PPP/S S",
    "moon_altar_courtyard": "HAH/PPP/S S", "jade_rabbit_toy_rows": "VZV/PPP/PSP", "ice_lantern_bucket": "P P/PHP/PPP",
    "cargo_seal_table": "OrT/PPP/S S", "wheel_grease_corner": "PLS/S S/h P", "departure_wine_table": "VRV/PPP/S S", "pigeon_loft_box": "PPP/FSF/PPP",
    "decoy_cart_crates": "PPP/PkP/POP", "oil_pot": "w  /NCN/ N ", "hammer_rack": "SSS/ISI/P P", "saddle_rack": "UUU/SPS/S S",
    "cloak_hooks": "PPP/N N/wRw", "hand_warmer_shelf": "ShS/CCC/PPP", "tofu_boards": "kPk/SWS/PPP", "grain_rule": "SNS/P P/PPP",
    "night_soil_bucket": "BBB/P P/P P", "robe_stand": "SSS/WDW/RSR", "waterside_bench_rail": "SSS/PPP/L L",
    "waterside_bench_rail_corner": "SSL/PPS/L S", "baby_cabinet": "PRP/PuP/PPP", "inn_sign": "N N/PrP/ S ", "bowl_rack": "PVP/SVS/SVS",
    "pit_saw": "S S/III/LLL", "medicine_ice_box": "PPP/VEV/PPP", "towel_basin": "wSW/PPP/S S", "meal_bucket_ladle_cart": "PVP/PPP/LSL",
    "iron_sand_wok": "IsI/VhV", "giant_rice_steamer_cart": "PEP/PTP/SPS", "water_grindstone_bench": "SK /PKP/S S",
    "scabbard_clamp_row": "TST/PPP/S S", "visiting_card_box": "rPr/POP/S S", "letter_drying_line": "TOT/ODO/PPP",
    "sword_manual_reading_stand": " O /PNP/ S ", "broken_practice_sword_bin": "SNS/BTB/BBB", "caulking_kit_tray": "STV/PPP",
    "hammock_net_bed": "L L/TTT/L L", "fish_sauce_barrels": "k k/PfP/PPP", "diving_stone_basket": "T S/BkB/BTB",
    "ship_wheel_council_seat": "SPS/POP/SLS", "patched_shanty_door": "PSP/LNP/PRL", "begging_bowl_stack": "V V/VcV/VVV",
    "shared_pot_porridge_bucket": "SSS/PEP/PPP", "rag_strip_quilt_frame": "SRS/uWy/S S", "crutch_and_cane_barrel": "SSS/PRP/PPP",
    "letter_writer_crate": "FOD/PPP/B B", "winter_brazier_drum": "VhV/VSV/kkk", "fire_watch_bucket_row": "SCS/PTP/PPP",
}
DEBRIS = {
    "floor_loom": [["stick", 4, 8], ["string", 3, 8]], "oil_press": [["oak_log", 2, 4], ["stick", 3, 6]],
    "wine_warming_stove": [["cobblestone", 3, 6], ["charcoal", 1, 2]], "wine_dipper_counter": [["brick", 4, 8], ["clay_ball", 1, 3]],
    "tiger_stove": [["brick", 6, 12], ["charcoal", 1, 3]], "bird_cage_hook_rack": [["bamboo", 3, 6], ["stick", 2, 4]],
    "dish_dumbwaiter_shelf": [["clay_ball", 3, 6], ["stick", 2, 4]], "rice_huller_mill": [["clay_ball", 3, 7], ["stick", 2, 5]],
    "big_steelyard": [["stick", 2, 4], ["iron_nugget", 2, 5]], "broom_brush_bundle": [["wheat", 2, 5], ["bamboo", 1, 3]],
    "dried_goods_hanging": [["stick", 2, 3], ["string", 2, 5]], "quench_trough": [["cobblestone", 3, 6]],
    "pole_lathe": [["oak_planks", 3, 5], ["stick", 2, 4]], "frame_saw_trestle": [["oak_log", 1, 2], ["stick", 3, 5]],
    "herb_bale_stack": [["stick", 4, 8], ["string", 1, 3]], "clay_kang_corner": [["clay_ball", 8, 14], ["wheat", 1, 3]],
    "carved_wedding_bed": [["oak_planks", 8, 14], ["stick", 4, 8]], "long_communal_bed": [["oak_planks", 6, 10], ["brick", 3, 6]],
    "straw_shed_nest": [["wheat", 3, 6]], "brick_stove_two_hole": [["brick", 5, 9], ["cobblestone", 3, 6]],
    "hanging_kettle_hearth": [["cobblestone", 3, 6], ["stick", 1, 3]], "firewood_nook": [["cobblestone", 2, 5], ["stick", 3, 6]],
    "drying_rack_kitchen": [["bamboo", 2, 5], ["string", 1, 2]], "noodle_press_bench": [["oak_planks", 2, 5], ["cobblestone", 2, 4]],
    "taihu_rock_tall": [["calcite", 3, 6], ["cobblestone", 2, 4]], "garden_swing": [["oak_log", 2, 4], ["string", 1, 3]],
    "covered_rain_barrel_chain": [["cobblestone", 2, 4], ["copper_nugget", 2, 5]], "duck_pond_shelter": [["oak_planks", 2, 5], ["wheat", 2, 4]],
    "pig_trough_pen": [["cobblestone", 3, 6]], "root_cellar_hatch": [["brick", 3, 6], ["oak_planks", 1, 3]],
    "corn_crib_hanging": [["stick", 4, 8], ["wheat_seeds", 3, 7]], "dog_kennel_thatch": [["brick", 3, 6], ["wheat", 2, 4]],
    "manure_heap_fork": [["dirt", 3, 6], ["bone_meal", 2, 5]], "gourd_trellis": [["bamboo", 6, 12], ["vine", 2, 4]],
    "paddy_sluice_gate": [["cobblestone", 3, 6], ["oak_planks", 1, 2]], "well_sweep": [["oak_log", 2, 4], ["cobblestone", 2, 5]],
    "dock_crane_wooden": [["oak_log", 4, 8], ["string", 2, 5]], "cargo_tally_booth": [["oak_planks", 4, 8], ["stick", 2, 4]],
    "lift_net_frame": [["bamboo", 3, 6], ["string", 3, 7]], "cargo_crate_stack": [["oak_planks", 5, 9], ["wheat", 2, 5]],
    "gangplank_ribbed": [["oak_planks", 3, 5], ["string", 1, 2]], "boat_hull_ribs": [["oak_planks", 5, 9], ["stick", 3, 6]],
    "street_lamp_post": [["oak_log", 1, 2], ["paper", 1, 3]], "water_well_shared": [["cobblestone", 8, 14], ["oak_planks", 1, 3]],
    "notice_wall_layered": [["oak_planks", 3, 6], ["paper", 2, 5]], "street_shrine_corner": [["cobblestone", 3, 6], ["clay_ball", 1, 2]],
    "alley_spring_trough": [["cobblestone", 4, 8], ["bamboo", 1, 2]], "book_stall_barrow": [["oak_planks", 2, 4], ["paper", 2, 5]],
    "paper_burning_furnace": [["stone_bricks", 3, 6], ["cobblestone", 1, 3]], "corpse_slab_covered": [["cobblestone", 4, 8], ["white_wool", 1, 2]],
    "vagrant_camp_corner": [["stick", 2, 4], ["charcoal", 1, 2]], "magistrate_bench_small": [["oak_planks", 3, 6], ["red_wool", 1, 2]],
    "holding_cell_front": [["oak_log", 2, 5], ["stick", 2, 5]], "patrol_gear_wall": [["oak_planks", 3, 6], ["stick", 2, 4]],
    "pawned_goods_cage": [["iron_nugget", 5, 10], ["oak_planks", 1, 3]], "pawnshop_peephole_door": [["oak_planks", 2, 4], ["iron_nugget", 2, 4]],
    "animal_roller_mill": [["cobblestone", 8, 14], ["oak_planks", 1, 3]], "brick_drying_rows": [["clay_ball", 6, 12], ["wheat", 1, 3]],
    "fired_brick_stack": [["stone_bricks", 4, 8], ["stick", 1, 3]], "kiln_door_bricked": [["stone_bricks", 6, 12], ["brick", 3, 6]],
    "oil_seed_ram": [["oak_log", 3, 5], ["string", 2, 4]], "seed_roasting_pan_wide": [["brick", 6, 12], ["iron_nugget", 2, 5]],
    "sugarcane_press_gears": [["oak_log", 3, 6], ["cobblestone", 2, 4]], "sugar_boiling_pots": [["stone_bricks", 5, 9], ["iron_nugget", 3, 6]],
    "broken_cart_repair": [["oak_planks", 4, 8], ["stick", 3, 6]], "road_water_barrel_cart": [["oak_planks", 3, 6], ["stick", 2, 4]],
    "caravan_camp_fire": [["cobblestone", 3, 6], ["charcoal", 1, 3]], "lantern_wheel_tower": [["stick", 4, 8], ["paper", 3, 6]],
    "snow_lion_pair_half": [["snowball", 6, 12], ["stick", 1, 1]], "star_bridge_lamp_bower": [["bamboo", 5, 10], ["string", 3, 6]],
    "chrysanthemum_tower": [["clay_ball", 4, 8], ["stick", 3, 6]], "climbing_height_rest_rock": [["cobblestone", 4, 8]],
    "laba_porridge_cauldron": [["brick", 4, 8], ["charcoal", 1, 2]], "strongroom_floor_hatch": [["cobblestone", 2, 4], ["iron_nugget", 2, 5]],
    "half_millstone": [["cobblestone", 3, 6]], "stone_roller": [["cobblestone", 4, 8], ["stick", 2, 4]],
    "mooring_posts": [["oak_log", 2, 4], ["string", 1, 3]], "carved_days": [["cobblestone", 1, 2]], "charcoal_marks": [["charcoal", 1, 1]],
    "fuel_notches": [["stick", 1, 2]], "tally_wall": [["gravel", 1, 2]], "pillar_scrawl_1": [["stick", 1, 1]], "pillar_scrawl_2": [["stick", 1, 1]],
    "pillar_scrawl_3": [["stick", 1, 1]], "pillar_scrawl_4": [["stick", 1, 1]], "wall_writing": [["cobblestone", 2, 4]],
    "stone_gate_left": [["cobblestone", 8, 14]], "stone_gate_right": [["cobblestone", 8, 14], ["iron_nugget", 1, 3]],
    "stone_gate_open": [["cobblestone", 14, 22], ["iron_nugget", 1, 3]], "cell_door_bar_wood": [["oak_planks", 5, 9], ["iron_nugget", 2, 5]],
    "cell_straw_corner": [["wheat", 3, 6], ["clay_ball", 1, 2]], "wall_day_scratches": [["cobblestone", 3, 6]],
    "cangue_rack_wall": [["oak_planks", 3, 6], ["iron_nugget", 1, 3]], "jailer_brazier_desk": [["oak_planks", 4, 7], ["charcoal", 1, 3]],
    "loose_stone_escape": [["cobblestone", 2, 4]], "visitors_low_window": [["oak_planks", 4, 8], ["clay_ball", 2, 4]],
    "liniment_vat_wall": [["oak_planks", 2, 5], ["clay_ball", 4, 9]], "beacon_bell_rope_post": [["stone_bricks", 2, 5], ["string", 1, 3]],
    "drill_ground_command_flags": [["cobblestone", 2, 5], ["stick", 2, 4]], "sword_washing_basin": [["cobblestone", 3, 6]],
    "apology_kneeling_stone": [["cobblestone", 4, 8]], "tung_oil_boiling_pot": [["brick", 4, 9], ["iron_nugget", 2, 5]],
    "lighthouse_fire_basket": [["iron_nugget", 4, 9], ["stick", 2, 5]], "overturned_boat_shelter": [["oak_planks", 5, 10], ["stick", 3, 7]],
    "scrap_sorting_heap": [["iron_nugget", 2, 5], ["string", 2, 4]], "tunnel_mouth_straw": [["cobblestone", 3, 6], ["wheat", 3, 7]],
}
FOUND = """
    hot_water_flask_rack leftover_banquet_table wall_dish_tallies finished_robe_form embroidery_frame_stand shoe_last_rack old_clothes_rail
    half_made_chair locksmith_box medicine_wine_jars ancestor_shelf_home wall_pegs_household penjing_stand steward_key_board family_portrait_scroll
    porter_shoulder_pads costume_trunk_open fortune_slip_cabinet clan_genealogy_case clan_rules_board thanks_plaque_cluster wanted_poster_board
    traveler_luggage_pile courier_mail_rack dragon_boat_head_stand route_map_wall_pins returned_escort_hooks escort_bunk_kit compensation_ledger_stand
    broken_gear burnt_chest spade defence_map charcoal_tally floating_dead_lamp key_ring_big_hook confiscated_goods_shelf rolled_mats_heap
    big_saber_forge_blank children_shoe_line master_wine_and_ledger gift_register_table drowned_men_shoe_shelf
""".split()
RELICS = """
    water_clock_tiers milestone_carved steel_plate_back_rack sword_history_cabinet ship_figurehead_wall
""".split()
PAGES = [["market", "食肆与市集", "Eateries and Markets"], ["home", "家宅起居", "Home Life"], ["street", "街巷、学塾与公门", "Streets, Schools and Offices"], ["road", "行旅与码头", "Roads and Docks"], ["festival", "节令", "Festivals"]]
# 图鉴页: 件
ITEMS = {
    "market": """
    butcher_hook_rack oil_umbrella_drying barber_carrying_stand youtiao_fry_station flatbread_barrel_oven soymilk_barrel_stand wonton_carrying_stand
    noodle_drying_rods dough_kneading_trough pastry_mold_rack pastry_glass_counter candied_haw_pole sweet_potato_oven wine_warming_stove
    wine_dipper_counter tavern_banner tiger_stove hot_water_flask_rack storyteller_table bird_cage_hook_rack dish_dumbwaiter_shelf
    leftover_banquet_table wall_dish_tallies rice_display_bins grain_measure_set big_steelyard broom_brush_bundle crockery_straw_crate
    oil_salt_jar_counter dried_goods_hanging glazed_jar_shelf peddler_wicker_tray herb_sieve_stack herb_guillotine moxa_treatment_chair
    decoction_stove_row cupping_jar_tray pill_rolling_board herb_bale_stack medicine_wine_jars bandage_boiling_pot free_medicine_stand
    fish_market_tubs fish_scaling_block salted_fish_racks
""",
    "craft": """
    floor_loom dye_vat oil_press washing_stones cutting_table lantern_frame_bench rice_huller_mill cloth_bolt_shelf cloth_measuring_counter
    finished_robe_form charcoal_iron_stand embroidery_frame_stand shoe_last_rack sole_stitching_clamp hat_block_shelf dye_sample_board
    old_clothes_rail anvil_stump quench_trough farm_tool_forge_rack pole_lathe frame_saw_trestle carpenter_tool_wall half_made_chair
    bamboo_splitting_horse tinker_stove locksmith_box wooden_plough field_harrow paddy_sluice_gate well_sweep bailing_bucket_rope seed_drill_cart
    seedling_carrier flail_rack mulberry_ladder_basket fruit_picking_crate mulberry_leaf_table cocoon_straw_hills silk_doubling_frame silk_hank_pole
    cotton_bow_bench cotton_gin_rollers hemp_retting_bundle quilt_stitching_frame warping_pegs_wall indigo_vat_mash animal_roller_mill
    brick_molding_table brick_drying_rows fired_brick_stack roof_tile_stack kiln_door_bricked oil_seed_ram seed_roasting_pan_wide
    sugarcane_press_gears sugar_boiling_pots broken_gear oil_pot hammer_rack tofu_boards grain_rule half_millstone spade stone_roller pit_saw
""",
    "home": """
    plank_bed_poor clay_kang_corner bamboo_couch carved_wedding_bed scholar_day_bed inn_double_bunk long_communal_bed wooden_cradle trundle_child_bed
    straw_shed_nest wardrobe_painted camphor_chest_stack washstand_basin charcoal_brazier_low ancestor_shelf_home baby_walker_frame
    mending_corner_basket chamber_pot_screen wall_pegs_household low_dining_table_set brick_stove_two_hole clay_stove_small hanging_kettle_hearth
    bowl_cupboard pickle_jar_row firewood_nook drying_rack_kitchen noodle_press_bench rice_wine_brew_vat tofu_hanging_cloth steward_key_board
    family_portrait_scroll cloak_hooks hand_warmer_shelf robe_stand waterside_bench_rail waterside_bench_rail_corner baby_cabinet bowl_rack
    medicine_ice_box towel_basin
""",
    "yard": """
    taihu_rock_tall koi_vat_lotus penjing_stand garden_swing porcelain_garden_stool vase_plum_table covered_rain_barrel_chain parrot_stand
    duck_pond_shelter bamboo_chicken_cage pig_trough_pen pigsty_gate_panel root_cellar_hatch corn_crib_hanging dog_kennel_thatch manure_heap_fork
    rope_twisting_hook gourd_trellis night_soil_bucket charcoal_tally carved_days charcoal_marks fuel_notches tally_wall stone_gate_left
    stone_gate_right stone_gate_open floating_dead_lamp pillar_scrawl_1 pillar_scrawl_2 pillar_scrawl_3 pillar_scrawl_4 wall_writing
""",
    "road": """
    dock_crane_wooden cargo_tally_booth lift_net_frame cargo_crate_stack gangplank_ribbed porter_shoulder_pads boat_hull_ribs broken_cart_repair
    wheel_spare_rack traveler_luggage_pile courier_mail_rack road_water_barrel_cart caravan_camp_fire hay_loft_ladder muleteer_wall_harness
    inn_guest_board route_map_wall_pins strongroom_floor_hatch returned_escort_hooks cargo_seal_table wheel_grease_corner departure_wine_table
    pigeon_loft_box decoy_cart_crates escort_bunk_kit compensation_ledger_stand mooring_posts ship_figurehead_wall tung_oil_boiling_pot
    caulking_kit_tray lighthouse_fire_basket drowned_men_shoe_shelf overturned_boat_shelter hammock_net_bed fish_sauce_barrels diving_stone_basket
    ship_wheel_council_seat
""",
    "street": """
    street_lamp_post water_well_shared fortune_teller_table sugar_painting_stall dough_figurine_box toy_seller_frame shadow_puppet_booth
    notice_wall_layered street_shrine_corner alley_spring_trough costume_trunk_open stage_mask_board makeup_mirror_table weapon_props_barrel
    school_child_desks teacher_ruler_desk abacus_wall_teaching book_stall_barrow vagrant_camp_corner magistrate_bench_small holding_cell_front
    patrol_gear_wall wanted_poster_board water_clock_tiers pawned_goods_cage pawnshop_peephole_door bathhouse_soaking_tub barber_chair_wood
    hot_towel_steamer burnt_chest inn_sign patched_shanty_door begging_bowl_stack shared_pot_porridge_bucket scrap_sorting_heap rag_strip_quilt_frame
    tunnel_mouth_straw crutch_and_cane_barrel letter_writer_crate winter_brazier_drum fire_watch_bucket_row
""",
    "training": """
    striking_post_padded liniment_shelf_dojo saddle_rack defence_map iron_sand_wok liniment_vat_wall rolled_mats_heap steel_plate_back_rack
    big_saber_forge_blank giant_rice_steamer_cart beacon_bell_rope_post children_shoe_line drill_ground_command_flags master_wine_and_ledger
    sword_washing_basin water_grindstone_bench scabbard_clamp_row visiting_card_box gift_register_table sword_history_cabinet apology_kneeling_stone
    letter_drying_line sword_manual_reading_stand broken_practice_sword_bin
""",
    "ritual": """
    paper_burning_furnace candle_rack_tiered fortune_slip_cabinet clan_genealogy_case clan_rules_board thanks_plaque_cluster
""",
    "steles": """
    corpse_slab_covered coffin_trestles_empty grave_offering_spread milestone_carved
""",
    "festival": """
    kitchen_god_send_altar spring_paste_table bamboo_firecracker_fire hanging_firecracker_string running_horse_lantern lantern_wheel_tower
    riddle_lantern_string snow_lion_pair_half new_year_table_reunion red_paper_cut_window dragon_boat_head_stand zongzi_wrapping_bench
    needle_floating_bowls star_bridge_lamp_bower moon_altar_courtyard jade_rabbit_toy_rows chrysanthemum_tower climbing_height_rest_rock
    laba_porridge_cauldron ice_lantern_bucket
""",
    "arms": """
    cell_door_bar_wood cell_straw_corner wall_day_scratches cangue_rack_wall jailer_brazier_desk key_ring_big_hook meal_bucket_ladle_cart
    confiscated_goods_shelf loose_stone_escape visitors_low_window
""",
}
