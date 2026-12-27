"""出身支线那批人手里的家什和身边的摆件：来路和图鉴归类，packs.py 并进各自的表。写法同 acquire.py。
表是 origin_hand.json、origin_props.json；item 模型里带人名后缀的（feast_wok_feast_cook 这类）是给那个人用的摆法，没有登记成物品。"""
SHAPED = {
    "feast_wok": "I I/NIN", "long_ladle": "PP / S /  S", "short_rice_ladle": "P / S", "coarse_bowl": "V V/kV ", "wine_bowl_empty": "V V/CV ",
    "squared_timber": "L/L*2", "wooden_ruler": "B/r/B", "charcoal_stick": "h/O", "pig_sticker": "I/N/S", "paperweight": "cCc", "boundary_stake": "r/S/S",
    "survey_flag": "Tw/S /S ", "incense_stick": "r/E/S", "blue_cloth_bundle": "uTu/ u ", "cloth_wrapped_scabbard": "wP/wP/ N",
    "plain_crate": "PPP/PNP/PPP", "plain_crate_open": "P P/PNP/PPP", "tofu_press": "PwP/SPS/S S", "tofu_press_lifted": "wP /SPS/S S", "meat_drying_rack": "SSS/TmT/S S",
}
DEBRIS = {"wide_old_coffin": [["stick", 3, 6]], "wide_old_coffin_lidded": [["stick", 4, 8]], "wide_old_coffin_lid": [["stick", 2, 4]]}
FOUND = "torn_ledger_page torn_sword_manual bell_gap_sketch".split()
ITEMS = {"yard": "tofu_press tofu_press_lifted meat_drying_rack", "furnishing": "plain_crate plain_crate_open", "steles": "wide_old_coffin wide_old_coffin_lidded wide_old_coffin_lid"}
TABLE_PAGE = {"origin_hand": "carry"}
