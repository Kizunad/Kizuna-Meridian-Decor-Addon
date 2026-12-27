# 经脉 · 摆设与构件

盖中式房子用的构件和屋里的家什。瓦坡能走上去、挡雨挡光；长凳、方凳、椅子、美人靠右键坐下，潜行起身。

## 屋面怎么拼

| 位置 | 用什么 |
|---|---|
| 最下一排 | tile_roof_eave；悬山两头 upturned_eave，四坡屋角 upturned_corner |
| 往上各排 | tile_roof_slope；山墙边 sloping_ridge 或 sloping_ridge_beasts；四坡外角 tile_roof_hip，内角 tile_roof_valley |
| 屋顶，进深单数 | main_ridge；悬山两头 main_ridge_end，四坡两头 main_ridge_hip_end；ridge_dragon 放在脊端的上一格 |
| 屋顶，进深双数 | main_ridge_even 放在最上一排瓦坡的上一格，脊骑在两格之间；ridge_dragon_even 顶替最末一段 |
| 墙头 | wall_ridge |

`side` 的左右按人站在屋外、面对檐口看。手放时会自己接：垂脊和翘角挨着瓦收边，脊端背着脊收口，鸱吻跟着脊端，望柱自己伸向旁边的栏杆。

黄琉璃的一套名字前面加 `glazed_`，和灰瓦一件对一件，拼法一样。

配方：灰瓦用切石机从深板岩瓦切出来，黄琉璃瓦从黄色带釉陶瓦切，白石栏杆和望柱从平滑石英块切；木器用木板和木棍，酒坛用陶瓦。手里的小件、家什、布篷、香炉棺木和拒马在工作台上做；石狮、石香炉、界石用切石机。断剑、断戟和随葬的古物没有配方。

## 能动的几样

| 方块 | 怎么用 |
|---|---|
| lattice_door | 和原版木门一样，手推、红石、村民都开得了 |
| bamboo_blind | 右键卷起、放下，卷起来不挡路 |
| hanging_rope_*、hanging_silk_* | 挂在方块底下，一段接一段往下放，最末一段自己带梢；上头断了整条掉。垂绳能攀 |
| smelter_mouth | 锹盖灭，打火石或火焰弹点着，进水就熄 |
| stone_railing_post | 只接旁边的白石栏杆，不接木栏杆 |
| beam_brace | 点着柱子的侧面放，贴着柱子撑上去 |
| box_bellows | 右键拉一下，有风声 |
| cloth_curtain | 右键撩起、放下，垂着也走得过去 |
| paper_window、candle_stand、oil_lamp、stone_lamp | 右键点上、吹灭，进水就灭 |
| canopy_bed | 能睡、能记出生点，和原版床一样；占两格长，上面那格要空着 |
| plum_stake | 一段段往上接，最顶上那段自己缠绳 |
| false_turf | 人和猪羊往上的活物一踩就塌，连着的几格跟着陷，什么也不掉，从高处摔上去照样受伤；狼、狐狸、鸡这些小的踩不塌 |
| sharp_stakes | 摔在上面照滴水石锥的算法加重，走上去没事 |
| luohan_bed、rush_cushion | 右键坐下，潜行起身 |
| door_knocker、sand_bag、millstone | 右键有响声 |
| door_knocker、hanging_scroll_* | 只能贴着实心墙面放，墙没了就掉 |
| sand_bag、wish_ribbons | 只能挂在方块底下，梁没了就掉；吊梁沙袋往下占两格 |

## 台基和宫墙

terrace_edge 摆直边，terrace_corner 是外角，terrace_inner_corner 是往里拐的角；terrace_spout 隔几格换一块，出水口朝外。上台基用 terrace_steps，中间夹一道 terrace_ramp。palace_wall_foot 打底，上头砌 palace_wall，墙头压 glazed_wall_ridge。白石件用切石机从石英块切。

## 摆设

石像、碑、钟鼓、布棚、兵俑、车船这些单件摆设，对着地面放下就朝向自己，大件会占好几格，打掉任何一格整件掉回来。大佛、巨钟、石椁、碑、兵俑这些扛不走，敲掉只剩碎石、碎陶、碎铜；要原样挪走，得用带精准采集的工具敲。放下之前会看地方够不够。

名字里带「（摆设）」的车船和攻城器械只能看，不能乘、不能用。渔船、竹筏、床弩不在创造页里，用 `/give` 拿得到。

能拿在手里的小件（灯笼、乐器、文具、农具这些）右键摆在桌面或地上，敲一下就收回来；底下空了会掉。废剑座能坐。

游戏里按 Esc，在暂停菜单的附加选项里有「摆设与构件图鉴」，分类列出每一件。

## 清单（1116 件）

### 瓦作与屋脊

| 方块 | 名字 |
|---|---|
| `tile_roof_slope` | 筒瓦坡面 |
| `tile_roof_hip` | 筒瓦外转角 |
| `tile_roof_valley` | 筒瓦天沟 |
| `tile_roof_eave` | 檐口 |
| `wall_ridge` | 墙脊 |
| `main_ridge` | 正脊 |
| `main_ridge_even` | 骑缝正脊 |
| `main_ridge_end` | 正脊端头 |
| `sloping_ridge` | 垂脊 |
| `upturned_eave` | 翘角 |
| `upturned_corner` | 转角翘角 |
| `ridge_beast` | 蹲脊兽 |
| `sloping_ridge_beasts` | 垂脊走兽 |
| `ridge_dragon` | 鸱吻 |
| `ridge_dragon_even` | 骑缝鸱吻 |
| `main_ridge_hip_end` | 四坡正脊端头 |
| `glazed_tile_roof_slope` | 黄琉璃坡面 |
| `glazed_tile_roof_hip` | 黄琉璃外转角 |
| `glazed_tile_roof_valley` | 黄琉璃天沟 |
| `glazed_tile_roof_eave` | 黄琉璃檐口 |
| `glazed_wall_ridge` | 黄琉璃墙脊 |
| `glazed_main_ridge` | 黄琉璃正脊 |
| `glazed_main_ridge_even` | 黄琉璃骑缝正脊 |
| `glazed_main_ridge_end` | 黄琉璃正脊端头 |
| `glazed_main_ridge_hip_end` | 黄琉璃四坡正脊端头 |
| `glazed_sloping_ridge` | 黄琉璃垂脊 |
| `glazed_sloping_ridge_beasts` | 黄琉璃垂脊走兽 |
| `glazed_upturned_eave` | 黄琉璃翘角 |
| `glazed_upturned_corner` | 黄琉璃转角翘角 |
| `glazed_ridge_beast` | 黄琉璃蹲脊兽 |
| `glazed_ridge_dragon` | 黄琉璃鸱吻 |
| `glazed_ridge_dragon_even` | 黄琉璃骑缝鸱吻 |

### 斗拱、窗与栏杆

| 方块 | 名字 |
|---|---|
| `bracket_set` | 柱头斗拱 |
| `bracket_set_corner` | 转角斗拱 |
| `ice_crack_window` | 冰裂纹花窗 |
| `stepped_lattice_window` | 步步锦花窗 |
| `mullion_window` | 直棂窗 |
| `railing` | 寻杖栏杆 |
| `railing_post` | 栏杆望柱 |
| `leaning_bench_rail` | 美人靠 |
| `lattice_door` | 隔扇门 |
| `bamboo_blind` | 竹帘 |
| `stone_railing` | 白石栏杆 |
| `stone_railing_post` | 白石望柱 |
| `beam_brace` | 雀替 |
| `palisade` | 寨墙木桩 |
| `palisade_top` | 寨墙尖桩 |
| `cloth_curtain` | 布帘 |
| `paper_window` | 纸窗 |
| `moon_gate` | 月洞门 |
| `drum_door_stone` | 石鼓门墩 |

### 宫墙与台基

| 方块 | 名字 |
|---|---|
| `palace_wall` | 红宫墙 |
| `palace_wall_foot` | 红宫墙墙脚 |
| `terrace_edge` | 白石台基 |
| `terrace_corner` | 白石台基转角 |
| `terrace_inner_corner` | 白石台基阴角 |
| `terrace_spout` | 白石螭首 |
| `terrace_steps` | 白石台阶 |
| `terrace_ramp` | 白石御路 |

### 家具与陈设

| 方块 | 名字 |
|---|---|
| `eight_immortals_table` | 八仙桌 |
| `long_bench` | 长凳 |
| `square_stool` | 方凳 |
| `round_back_chair` | 圈椅 |
| `official_hat_chair` | 官帽椅 |
| `wine_jar` | 酒坛 |
| `wine_jar_sealed` | 泥封酒坛 |
| `wine_jar_stack` | 叠放酒坛 |
| `smelter_mouth` | 炉口 |
| `shop_counter_corner` | 曲尺柜转角 |
| `canopy_bed` | 架子床 |
| `salt_sack` | 盐包 |
| `salt_sack_stack` | 盐包（三包） |
| `hemp_sack` | 麻袋 |
| `hemp_sack_stack` | 麻袋（三只） |
| `box_bellows` | 手拉风箱 |
| `folding_screen` | 屏风 |
| `long_table` | 条案 |
| `scroll_shelf` | 书架 |
| `curio_shelf` | 博古架 |
| `medicine_cabinet` | 百子药柜 |
| `shop_counter` | 柜台 |
| `door_knocker` | 兽面铺首 |
| `luohan_bed` | 罗汉床 |
| `seat_screen` | 座屏 |
| `robe_rack` | 衣架 |
| `dressing_table` | 梳妆台 |
| `pawn_counter` | 当铺高柜 |
| `rush_cushion` | 蒲团 |
| `tea_set` | 茶具 |
| `wine_set` | 酒具 |
| `writing_set` | 文房四宝 |
| `hanging_scroll_landscape` | 挂轴（山水） |
| `hanging_scroll_blossom` | 挂轴（花鸟） |
| `hanging_scroll_blank` | 挂轴（空白） |
| `bedroll_tied` | 扎好的铺盖卷 |
| `bedroll_folded` | 叠齐的旧铺盖 |
| `jade_sword_case` | 玉匠的剑匣 |
| `jade_sword_case_open` | 掀开的剑匣 |
| `shoal_bone_case` | 骨箍石匣 |
| `shoal_bone_case_open` | 开着的骨箍石匣 |
| `sutra_stone_case` | 石经匣 |
| `sutra_stone_case_open` | 揭开的石经匣 |
| `herb_dengzi` | 戥子 |
| `pulse_pillow` | 脉枕 |
| `splint_rack` | 夹板架 |
| `herb_chart_scroll` | 药草图 |
| `medicine_jar_row` | 一排药罐 |
| `hanging_medicine_pouches` | 挂梁药袋 |
| `scolding_letters` | 一叠骂信 |
| `saber_manual` | 翻开的刀谱 |
| `printing_blocks` | 书版 |
| `library_ladder` | 藏书梯 |
| `mountain_river_map` | 山川图 |
| `borrowed_book_box` | 借书的木匣 |
| `wen_book_casket` | 机关匣 |
| `gift_box_pile` | 礼盒堆 |
| `motto_board` | 庄训木匾 |
| `refectory_table` | 斋堂长桌 |
| `refectory_bench` | 斋堂条凳 |
| `medicine_cabinet_tall` | 整墙药柜 |
| `scholar_desk` | 书案 |
| `tiger_chair` | 虎皮交椅 |
| `ledger_long_table` | 弟子册大条桌 |
| `terrace_table` | 望云台小桌 |
| `sickbed` | 病床 |
| `roll_book` | 点名册小案 |
| `bowl_table` | 摆满空碗的长桌 |
| `star_ledger_shelf` | 星册架 |
| `healer_price_board` | 价目木牌 |
| `kite_large` | 大沙燕纸鸢 |
| `scarecrow` | 稻草人 |
| `hitching_post` | 拴马桩 |
| `chopping_block` | 劈柴墩 |
| `chess_table` | 石棋桌 |
| `stove_wok` | 土灶铁锅 |
| `net_rack` | 晒网架 |
| `hide_frame` | 兽皮架 |
| `well_windlass` | 井台辘轳 |
| `well_windlass_broken` | 破辘轳 |
| `spirit_tablet` | 神主牌位 |
| `shoes_row` | 一排旧鞋 |
| `ledger_open` | 糊了墨的账本 |
| `straw_sandal_broken` | 破草鞋 |

### 灯烛

| 方块 | 名字 |
|---|---|
| `candle_stand` | 落地烛台 |
| `oil_lamp` | 油灯 |
| `stone_lamp` | 石灯 |
| `ever_burning_lamp` | 长明灯 |

### 灶间与院落

| 方块 | 名字 |
|---|---|
| `taihu_rock_tall` | 立着的太湖石 |
| `koi_vat_lotus` | 养鱼的荷花缸 |
| `penjing_stand` | 盆景架 |
| `garden_swing` | 花架下的秋千 |
| `porcelain_garden_stool` | 鼓形瓷凳 |
| `vase_plum_table` | 插梅花的条几 |
| `covered_rain_barrel_chain` | 接雨的铜链水斗 |
| `parrot_stand` | 站架上的鹦鹉架 |
| `duck_pond_shelter` | 水边的鸭棚 |
| `bamboo_chicken_cage` | 倒扣的竹鸡罩 |
| `pig_trough_pen` | 石猪槽 |
| `pigsty_gate_panel` | 猪圈的矮栅 |
| `root_cellar_hatch` | 菜窖口 |
| `corn_crib_hanging` | 屋檐下的玉米架 |
| `dog_kennel_thatch` | 看院狗的草窝 |
| `manure_heap_fork` | 沤肥堆 |
| `rope_twisting_hook` | 搓草绳的木架 |
| `gourd_trellis` | 葫芦架 |
| `night_soil_bucket` | 一担粪桶 |
| `charcoal_tally` | 炭笔名册板 |
| `carved_days` | 刻下的日子 |
| `charcoal_marks` | 暗道里的炭画 |
| `fuel_notches` | 存柴的刻痕 |
| `tally_wall` | 墙上的记数 |
| `stone_gate_left` | 石室石门·左扇 |
| `stone_gate_right` | 石室石门·右扇 |
| `stone_gate_open` | 推开的石门 |
| `floating_dead_lamp` | 漂着的灭灯 |
| `pillar_scrawl_1` | 亭柱上的墨字·一 |
| `pillar_scrawl_2` | 亭柱上的墨字·二 |
| `pillar_scrawl_3` | 亭柱上的墨字·三 |
| `pillar_scrawl_4` | 亭柱上的墨字·四 |
| `wall_writing` | 满壁的字 |
| `water_vat` | 水缸 |
| `rice_jar` | 米缸 |
| `grain_bin` | 粮囤 |
| `woven_basket` | 箩筐 |
| `steamer_stack` | 蒸笼 |
| `cutting_board` | 砧板 |
| `feed_trough` | 马槽 |
| `millstone` | 石磨 |
| `drying_pole` | 晾衣杆 |
| `winnowing_tray` | 晒谷匾 |
| `hay_stack` | 草垛 |
| `firewood_pile` | 柴垛 |
| `axe_hook_1` | 挂斧铁钩（樵斧） |
| `axe_hook_2` | 挂斧铁钩（板斧） |
| `axe_hook_3` | 挂斧铁钩（断柄斧） |
| `axe_hook_new` | 挂斧铁钩（新斧） |
| `axe_hook_empty` | 空铁钩 |
| `amber_lump` | 根间琥珀 |
| `hanging_fruit_s` | 垂果（小） |
| `hanging_fruit_m` | 垂果（中） |
| `hanging_fruit_l` | 垂果（大） |
| `hollow_offerings` | 洞口供物 |
| `resin_drip` | 洞沿垂脂 |
| `jade_grinding_bench` | 冻住的砣凳 |
| `great_snow_broom` | 大扫雪帚 |
| `nan_pit_oven` | 馕坑 |
| `butter_churn` | 打酥油桶 |
| `empty_eagle_perch` | 鹰架 |
| `hen_coop` | 鸡舍 |
| `noodle_cauldron` | 煮面的汤锅台 |
| `lost_child_shoe` | 落下的小鞋 |
| `refectory_cauldron` | 斋堂大锅 |
| `beggar_bowl` | 破碗 |
| `garden_fence` | 豆藤篱笆 |
| `garden_fence_corner` | 篱笆转角 |
| `garden_fence_gate` | 菜畦柴门 |
| `stove_giant` | 三眼大灶 |
| `firewood_stack` | 长柴垛 |
| `flower_rack_open` | 花架 |
| `flower_rack_shut` | 遮了帘的花架 |
| `hanging_bowl` | 挂碗 |
| `charcoal_road` | 炭画·路 |
| `charcoal_people` | 炭画·人 |
| `charcoal_count` | 炭画·数 |
| `patchwork_canopy` | 百家布篷 |
| `drying_basket_grain` | 晒谷竹匾 |
| `drying_basket_chili` | 晒椒竹匾 |
| `stone_mortar` | 石臼 |
| `signpost` | 岔路木牌 |
| `bird_nest` | 鸟巢 |
| `camp_pot` | 篝火吊锅 |
| `herb_rack` | 晒药架 |
| `cormorant_perched` | 蹲着的鸬鹚 |
| `cormorant_drying` | 晾翅的鸬鹚 |

### 器物与乐器

| 方块 | 名字 |
|---|---|
| `pipa` | 琵琶 |
| `paper_lantern` | 提杆纸灯笼 |
| `rope_coil` | 麻绳圈 |
| `punt_pole` | 竹篙 |
| `open_ledger` | 摊开的账本 |
| `abacus` | 算盘 |
| `wiping_cloth` | 拭剑布 |
| `guqin` | 七弦琴 |
| `xiao` | 洞箫 |
| `dizi` | 竹笛 |
| `erhu` | 二胡 |
| `suona` | 唢呐 |
| `gong` | 铜锣 |
| `bangzi` | 木梆 |
| `scroll` | 书卷 |
| `scroll_open` | 摊开的书卷 |
| `maobi` | 毛笔 |
| `yantai` | 砚台 |
| `palace_lantern` | 宫灯 |
| `storm_lantern` | 风灯 |
| `fish_basket` | 鱼篓 |
| `shoulder_pole` | 扁担 |
| `torch` | 火把（摆设） |
| `fishing_pole` | 鱼竿（摆设） |
| `hoe` | 锄头（摆设） |
| `sickle` | 镰刀（摆设） |
| `straw_broom` | 扫帚 |
| `dishcloth` | 抹布 |
| `clay_cup` | 粗陶酒杯 |
| `grinding_block` | 磨刀石墩（摆设） |
| `vine_hat` | 藤上斗笠 |
| `vine_waterskin` | 藤上水囊 |
| `vine_abacus` | 藤上算盘 |
| `fallen_lantern` | 摔瘪的风灯 |
| `fallen_pack` | 摔裂的背篓 |
| `bone_carry_frame` | 捡骨人的背架 |
| `bone_sorting_cloth` | 摆骨布 |
| `bronze_jue` | 青铜爵 |
| `bronze_zun` | 青铜尊 |
| `bronze_ding` | 青铜鼎 |
| `clay_jar_painted` | 彩绘陶罐 |
| `clay_urn_broken` | 破陶瓮 |

### 练武器械

| 方块 | 名字 |
|---|---|
| `wooden_dummy` | 木人桩 |
| `plum_stake` | 梅花桩 |
| `striking_post_padded` | 缠绳的打桩 |
| `liniment_shelf_dojo` | 武馆的跌打架 |
| `saddle_rack` | 马厩鞍架 |
| `defence_map` | 布防图 |
| `iron_sand_wok` | 练掌的铁砂锅 |
| `liniment_vat_wall` | 药酒坛子墙 |
| `rolled_mats_heap` | 卷起来的一堆铺盖 |
| `steel_plate_back_rack` | 靠背的铁板架 |
| `big_saber_forge_blank` | 没开刃的大刀坯 |
| `giant_rice_steamer_cart` | 一次蒸全院饭的木甑 |
| `beacon_bell_rope_post` | 敲钟的绳桩 |
| `children_shoe_line` | 门槛边的一溜小鞋 |
| `drill_ground_command_flags` | 点将台上的旧旗座 |
| `master_wine_and_ledger` | 掌门的小桌 |
| `sword_washing_basin` | 洗剑的石盆 |
| `water_grindstone_bench` | 坐着踩的磨剑轮 |
| `scabbard_clamp_row` | 夹着胶的剑鞘 |
| `visiting_card_box` | 收拜帖的匣架 |
| `gift_register_table` | 登记礼单的长桌 |
| `sword_history_cabinet` | 历代佩剑的抽屉柜 |
| `apology_kneeling_stone` | 思过的石板 |
| `letter_drying_line` | 晾着的信稿 |
| `sword_manual_reading_stand` | 站着看谱的高架 |
| `broken_practice_sword_bin` | 装断剑的筐 |
| `sand_bag` | 吊梁沙袋 |
| `acupoint_figure` | 练穴布人 |
| `sword_rack_twelve` | 十二剑架 |
| `dummy_ring_post` | 套环木桩 |
| `dummy_spinning` | 转臂木桩 |
| `dummy_straw` | 草扎靶人 |
| `rack_spear` | 架上长枪 |
| `rack_saber` | 架上单刀 |
| `rack_staff` | 架上齐眉棍 |
| `stone_lock_small` | 小石锁 |
| `stone_lock_medium` | 中石锁 |
| `stone_lock_large` | 大石锁 |
| `plum_post_new` | 梅花桩 |
| `plum_post_worn` | 磨旧的梅花桩 |
| `plum_post_split` | 开裂的梅花桩 |
| `sunken_tile_a` | 踩陷的地砖 |
| `sunken_tile_b` | 跺裂的地砖 |
| `training_vat` | 练功场水缸 |
| `water_buckets` | 挑水桶 |
| `sword_test_stone` | 试剑石 |
| `dog_staff_rack` | 打狗棒架 |
| `name_tag_rack` | 山门名牌架 |
| `water_post` | 水桩 |
| `great_blade_up` | 铁背大刀 |
| `great_blade_down` | 放倒的铁背大刀 |
| `alley_dummy` | 巷中木人 |
| `ice_gear_rack` | 冰镐雪杖架 |
| `drill_rule_board` | 练功规矩牌 |
| `archery_target` | 箭靶 |
| `training_sandbag` | 木架沙袋 |
| `stone_barbell` | 石担 |

### 兵器、刑具与陷坑

| 方块 | 名字 |
|---|---|
| `weapon_rack` | 兵器架 |
| `weapon_rack_filled` | 满架兵器 |
| `sharp_stakes` | 木尖桩 |
| `false_turf` | 虚掩草皮 |
| `cell_door_bar_wood` | 粗木的牢门 |
| `cell_straw_corner` | 牢里的草铺 |
| `wall_day_scratches` | 数日子的墙 |
| `cangue_rack_wall` | 挂枷的木架 |
| `jailer_brazier_desk` | 狱卒的火盆桌 |
| `key_ring_big_hook` | 一大圈钥匙 |
| `meal_bucket_ladle_cart` | 送牢饭的小推车 |
| `confiscated_goods_shelf` | 收缴的东西 |
| `loose_stone_escape` | 松了的墙石 |
| `visitors_low_window` | 探监的矮窗 |
| `wedged_sword` | 嵌树断剑 |
| `wedged_spear` | 嵌树折枪 |
| `wedged_saber` | 嵌树环首刀 |
| `wedged_arrows` | 嵌树箭簇 |
| `iron_piton` | 半腰铁楔 |
| `fallen_claw` | 锈烂的飞爪 |
| `sword_throne` | 废剑座 |
| `frost_sword_cradle` | 寒玉剑座 |
| `ice_bound_arms` | 冰里的旧兵器 |
| `frost_bedside_rack` | 结霜的兵器架 |
| `thunder_sword_stone` | 插剑石 |
| `thunder_sword_stone_split` | 拔空的裂石 |
| `thunder_chain_stake` | 引雷铜桩 |
| `chief_blade_stand` | 座旁刀台 |
| `chief_trophy_rack` | 挂兵器的架 |
| `chief_arms_chain` | 封兵器的锁链 |
| `niche_broken_chain` | 断开的封龛铜链 |
| `broken_sword_ground` | 插地断剑 |
| `broken_sword_leaning` | 斜插锈剑 |
| `broken_sword_lying` | 倒地断剑 |
| `broken_sword_cliff` | 石座古剑 |
| `halberd_broken` | 断戟 |
| `halberd_broken_low` | 倒插断戟 |
| `war_drum` | 校场战鼓 |
| `torture_rack` | 刑具架 |
| `escort_flag` | 镖旗 |
| `greatsword_in_burl` | 树瘤旧剑 |
| `beast_trap` | 捕兽夹 |
| `barricade_spiked_3` | 拒马 |
| `barricade_spiked_5` | 长拒马 |

### 石像、佛像与兵俑

| 方块 | 名字 |
|---|---|
| `amber_sleeper_1` | 琥珀中人（够果） |
| `amber_sleeper_2` | 琥珀中人（抱包袱） |
| `amber_sleeper_3` | 琥珀中人（侧睡） |
| `spine_seat` | 龙脊骨座 |
| `dusty_lotus_seat` | 积灰的莲台 |
| `fallen_buddha_finger` | 断落的佛指 |
| `kinnara_fire_staff` | 拿烧火棍的菩萨 |
| `buddha_teaching_seat` | 说法佛莲座 |
| `buddha_teaching` | 说法佛 |
| `buddha_teaching_halo` | 说法佛背光 |
| `buddha_dhyana_seat` | 入定佛莲座 |
| `buddha_dhyana` | 入定佛 |
| `buddha_dhyana_halo` | 入定佛背光 |
| `buddha_healing_seat` | 药钵佛莲座 |
| `buddha_healing` | 药钵佛 |
| `buddha_healing_halo` | 药钵佛背光 |
| `guardian_heng` | 哼将 |
| `guardian_ha` | 哈将 |
| `arhat_a01` | 抱膝罗汉 |
| `arhat_a02` | 掏耳罗汉 |
| `arhat_a03` | 托塔罗汉 |
| `arhat_a04` | 看经罗汉 |
| `arhat_a05` | 伸腰罗汉 |
| `arhat_a06` | 骑鹿罗汉 |
| `arhat_a07` | 芭蕉罗汉 |
| `arhat_a08` | 布袋罗汉 |
| `arhat_a09` | 擎杖罗汉 |
| `arhat_a10` | 抚狮罗汉 |
| `arhat_a11` | 沉思罗汉 |
| `arhat_a12` | 敲磬罗汉 |
| `arhat_a13` | 捧炉罗汉 |
| `arhat_a14` | 数珠罗汉 |
| `arhat_a15` | 挠背罗汉 |
| `arhat_a16` | 合掌罗汉 |
| `arhat_a17` | 怒目罗汉 |
| `arhat_a18` | 睡罗汉 |
| `swordsman_standing` | 披发仗剑神像 |
| `zhenwu_seated` | 按剑坐像 |
| `heavenly_king_chiguo` | 持国天王 |
| `heavenly_king_zengzhang` | 增长天王 |
| `heavenly_king_guangmu` | 广目天王 |
| `heavenly_king_duowen` | 多闻天王 |
| `weituo_standing` | 韦陀 |
| `temple_guardian_open` | 张口力士 |
| `temple_guardian_shut` | 闭口力士 |
| `zhenwu_general_flag` | 执旗神将 |
| `zhenwu_general_sword` | 捧剑神将 |
| `zhenwu_general_book` | 捧册神将 |
| `zhenwu_general_whip` | 执鞭神将 |
| `maitreya_seated` | 大肚弥勒 |
| `jianzhai_bodhisattva` | 监斋菩萨 |
| `white_elephant` | 石雕白象 |
| `samantabhadra_on_elephant` | 骑象菩萨 |
| `zhenwu_great` | 披发仗剑大像 |
| `stone_beast_horned` | 独角石兽 |
| `stone_beast_winged` | 翼石兽 |
| `snow_beast` | 镇山雪兽 |
| `primordial_lady` | 元君坐像 |
| `elephant_kneeling_a` | 卧象（卷鼻） |
| `elephant_kneeling_b` | 卧象（搭膝） |
| `vairocana_bronze` | 毗卢佛铜坐像 |
| `dragon_general` | 青龙神君 |
| `tiger_general` | 白虎神君 |
| `clay_archer` | 立射兵俑 |
| `clay_kneeling_archer` | 跪射兵俑 |
| `clay_halberdier` | 持戟兵俑 |
| `clay_general` | 将军俑 |
| `clay_archer_far` | 立射兵俑（远观） |
| `clay_kneeling_archer_far` | 跪射兵俑（远观） |
| `clay_halberdier_far` | 持戟兵俑（远观） |
| `clay_half_buried` | 半埋兵俑 |
| `clay_fallen` | 倒地断俑 |
| `clay_horse` | 陶马 |
| `stone_guardian` | 翁仲 |
| `stone_guardian_broken` | 断腰翁仲 |
| `clay_chariot` | 朽坏的单辕战车 |
| `idol_earth_god` | 泥塑土地公 |
| `idol_mountain_god` | 山神小龛 |
| `idol_sea_goddess` | 石雕海神 |
| `stone_lion` | 踩球石狮 |
| `stone_lion_cub` | 抚崽石狮 |
| `stone_lion_large` | 宫门踩球石狮 |
| `stone_lion_large_cub` | 宫门抚崽石狮 |
| `buddha_seated` | 大殿坐佛 |
| `buddha_seated_small` | 塔中坐佛 |
| `arhat_dragon` | 降龙罗汉 |
| `arhat_tiger` | 伏虎罗汉 |
| `arhat_brow` | 长眉罗汉 |
| `arhat_laugh` | 笑腹罗汉 |
| `idol_guandi` | 关帝坐像 |
| `idol_guanping` | 关平立像 |
| `idol_zhoucang` | 周仓立像 |
| `idol_city_god` | 城隍坐像 |
| `idol_sage` | 先师坐像 |
| `figurine_maid` | 侍女俑 |
| `figurine_musician` | 乐俑 |
| `figurine_dancer` | 长袖舞俑 |
| `tomb_beast` | 镇墓兽 |
| `stone_horse` | 石马 |
| `idol_medicine_king` | 泥塑药王 |

### 碑石与坟茔

| 方块 | 名字 |
|---|---|
| `corpse_slab_covered` | 停灵的石台 |
| `coffin_trestles_empty` | 等棺材的两条凳 |
| `grave_offering_spread` | 坟前摆的吃食 |
| `milestone_carved` | 里程石 |
| `carved_names_1` | 洞壁刻名（一） |
| `carved_names_2` | 洞壁刻名（二） |
| `thunder_name_stele` | 刻名残碑 |
| `shoal_paw_stele` | 爪印滩碑 |
| `shoal_spear_stone` | 插断矛的滩石 |
| `mason_tally_stele` | 崖工刻数残碑 |
| `dust_footprints` | 灰上的脚印 |
| `dust_footprints_end` | 站住的脚印 |
| `cliff_plea_sign` | 劝回木牌 |
| `nameless_grave_tablet` | 没有名字的木牌 |
| `valley_stone` | 谷内石 |
| `beggar_rules_wall` | 帮规墨字墙 |
| `turtle_stele` | 龟趺驮碑 |
| `stele_twin` | 并肩双碑 |
| `stele_leaning` | 歪帽瘦碑 |
| `stele_broken` | 断碑 |
| `stele_fallen` | 仆碑 |
| `stele_square` | 方首小碑 |
| `boundary_stone` | 界石 |
| `grave_board` | 木墓牌 |
| `grave_board_cross` | 钉板墓牌 |
| `grave_board_split` | 劈木墓牌 |
| `coffin_hanging` | 悬棺 |
| `coffin_black` | 黑漆棺 |
| `coffin_plain` | 白木棺 |
| `coffin_unfinished` | 未完工的棺材 |
| `remains_in_vines` | 藤中遗骨 |
| `bone_pile` | 骨堆 |
| `stone_sarcophagus` | 石椁 |
| `ice_coffin` | 冰封的棺 |
| `burial_chest` | 随葬漆箱 |
| `stele_blank` | 无字碑 |

### 钟鼓、香炉与仪象

| 方块 | 名字 |
|---|---|
| `paper_burning_furnace` | 化纸的砖塔炉 |
| `candle_rack_tiered` | 插满蜡烛的铁架 |
| `fortune_slip_cabinet` | 取签文的小柜 |
| `clan_genealogy_case` | 装族谱的木匣架 |
| `clan_rules_board` | 祠堂的族规板 |
| `thanks_plaque_cluster` | 还愿挂的小木牌 |
| `offering_table` | 供桌 |
| `merit_box` | 功德箱 |
| `thunder_rain_altar` | 雷纹供台 |
| `tooth_offering` | 系红布的龙牙 |
| `dead_votive_lamps` | 灭了的供灯 |
| `bronze_bell_frame` | 挂架铜钟 |
| `bronze_bell_sunken` | 沉潭古钟 |
| `drum_on_stand` | 旧军鼓 |
| `bronze_bell_hung` | 绿锈铜钟 |
| `bell_striker` | 撞木 |
| `stone_drum_gong` | 石鼓·宫 |
| `stone_drum_shang` | 石鼓·商 |
| `stone_drum_jue` | 石鼓·角 |
| `stone_drum_zhi` | 石鼓·徵 |
| `stone_drum_yu` | 石鼓·羽 |
| `incense_burner_stone` | 石香炉 |
| `incense_burner_large` | 三足大香炉 |
| `bronze_bell_giant` | 钟楼巨钟 |
| `drum_giant` | 鼓楼巨鼓 |
| `armillary_sphere` | 浑仪 |
| `gnomon_scale` | 圭表 |
| `sundial_stone` | 石日晷 |
| `prayer_flag_pole` | 布条幡木杆 |
| `temple_block` | 木鱼 |
| `bowl_chime` | 铜磬 |
| `incense_burner_table` | 案头香炉 |
| `offering_dishes` | 供盘 |
| `wish_rack` | 祈愿架 |
| `wish_ribbons` | 红绸树挂 |

### 布匹、垂绳与布棚

| 方块 | 名字 |
|---|---|
| `hanging_rope_red` | 垂绳（红） |
| `hanging_rope_plain` | 垂绳（素） |
| `hanging_silk_red` | 垂绸（红） |
| `hanging_silk_plain` | 垂绸（素） |
| `cloth_bolt_hanging_indigo` | 垂挂的布匹（靛青） |
| `cloth_bolt_hanging_slate` | 垂挂的布匹（灰青） |
| `cloth_bolt_hanging_madder` | 垂挂的布匹（茜红） |
| `cloth_bolt_hanging_rose` | 垂挂的布匹（浅茜） |
| `cloth_bolt_hanging_gardenia` | 垂挂的布匹（栀黄） |
| `cloth_bolt_hanging_plain` | 垂挂的布匹（素白） |
| `cloth_awning_sag_cream` | 兜底布篷（米白） |
| `cloth_awning_sag_ochre` | 兜底布篷（赭） |
| `cloth_awning_sag_slate` | 兜底布篷（灰青） |
| `cloth_awning_lean_cream` | 单坡布篷（米白） |
| `cloth_awning_lean_ochre` | 单坡布篷（赭） |
| `cloth_awning_lean_slate` | 单坡布篷（灰青） |
| `cloth_awning_gable_cream` | 双坡布篷（米白） |
| `cloth_awning_gable_ochre` | 双坡布篷（赭） |
| `cloth_awning_gable_slate` | 双坡布篷（灰青） |

### 寺观陈设

| 方块 | 名字 |
|---|---|
| `bead_string_rack` | 念珠架 |
| `cushion_new` | 新蒲团 |
| `cushion_worn` | 旧蒲团 |
| `lot_tube` | 签筒 |
| `merit_chest` | 大功德箱 |
| `sutra_shelf` | 经架 |
| `reading_desk` | 诵经案 |
| `incense_burner_giant` | 亭盖大香炉 |
| `bagua_burner` | 八卦香炉 |
| `stone_lantern` | 石灯 |
| `sutra_pillar` | 经幢 |
| `temple_banner_long` | 寺院长幡 |
| `whisk_stand` | 拂尘架 |
| `bronze_mirror` | 镜架铜镜 |
| `daoist_banner` | 道观长幡 |
| `altar_table` | 供桌 |
| `altar_set` | 五供 |
| `scripture_box` | 道经匣 |
| `geomancer_compass` | 罗盘 |
| `incense_stall` | 香烛摊 |
| `donor_stele` | 功德碑 |
| `pond_railing` | 放生池石栏 |
| `pond_railing_post` | 莲苞望柱石栏 |
| `pond_railing_corner` | 放生池转角石栏 |
| `pond_railing_end` | 放生池收头石栏 |
| `sutra_drying_rack` | 晒经架 |
| `scripture_cabinet_revolving` | 转轮藏 |
| `sutra_blocks_rack` | 经版架 |
| `shadow_wall` | 面壁石 |
| `wooden_fish_long` | 鱼梆 |
| `cloud_gong` | 云板 |
| `ding_tripod` | 四足方鼎 |
| `small_stupa_blank` | 无字小塔 |
| `small_stupa_carved` | 刻字小塔 |
| `gate_great_lamp` | 关口长明灯 |
| `arhat_mural_east` | 罗汉壁画·渡江 |
| `arhat_mural_west` | 罗汉壁画·听松 |
| `arhat_mural_back` | 罗汉壁画·练拳 |
| `thousand_buddha_a` | 千佛壁 |
| `thousand_buddha_b` | 千佛壁·剥落 |
| `incense_goods_tray` | 敞口线香货匣 |

### 营寨与战场

| 方块 | 名字 |
|---|---|
| `command_arrow_tube` | 令箭筒 |
| `abatis` | 鹿角栅 |
| `commander_banner` | 联军帅旗 |
| `sand_table` | 军帐沙盘 |
| `drum_cart` | 行军鼓车 |
| `stretcher` | 伤兵担架 |
| `field_medicine_chest` | 军医药箱 |
| `camp_bonfire` | 营地大篝火 |
| `army_cauldron` | 行军大锅 |
| `arrow_store` | 成捆的箭垛 |
| `rolling_logs` | 滚木 |
| `boulder_heap` | 礌石堆 |
| `standing_pavise` | 立地大盾牌 |
| `armor_stand_general` | 主将甲架 |
| `campaign_map_screen` | 军情舆图屏 |
| `ration_stack` | 军粮垛 |
| `gate_blade_cart` | 塞门刀车 |
| `mantlet_cart` | 木幔车 |
| `nest_cart` | 巢车 |
| `wolf_fang_slab` | 狼牙拍 |
| `fire_oil_engine` | 猛火油柜 |
| `scaling_ladder` | 攻城飞梯 |
| `sect_banner_temple` | 少林莲花幡 |
| `sect_banner_taoist` | 武当剑云旗 |
| `sect_banner_peak` | 峨眉叠峰旗 |
| `sect_banner_snow` | 昆仑雪峰旗 |
| `sect_banner_twin` | 断石山庄双锋旗 |
| `sect_banner_sail` | 覆舟帮帆旗 |
| `sect_banner_healer` | 樟荫谷葫芦幡 |
| `sect_banner_scholar` | 半月书院墨竹旗 |
| `relic_sword_1` | 斜插的锈剑 |
| `relic_sword_2` | 拦腰断剑 |
| `relic_sword_3` | 环首锈刀 |
| `relic_sword_4` | 无主巨剑 |
| `relic_sword_5` | 弯折的剑 |
| `relic_sword_6` | 交叉双剑 |
| `relic_sword_7` | 只剩剑茎的剑 |
| `relic_sword_8` | 半埋的护手钩 |
| `relic_sword_9` | 石中蛇形剑 |
| `relic_sword_10` | 镇住的黑剑 |
| `relic_intact_jian` | 完好的锈剑 |
| `relic_intact_saber` | 完好的锈刀 |
| `relic_intact_spear` | 完好的锈枪 |
| `relic_intact_pair` | 并插的双刀 |
| `surrendered_arms` | 叠放的兵器堆 |
| `torn_standard` | 残破旧旗 |
| `fallen_standard` | 倒地的断旗 |
| `shattered_armor` | 半埋的碎甲 |
| `buried_war_drum` | 半埋的战鼓 |
| `nameless_stone_1` | 压着锈盔的无名碑 |
| `nameless_stone_2` | 歪斜的无名碑 |
| `nameless_stone_3` | 双石夹剑的无名碑 |
| `pagoda_finial` | 高塔塔刹 |
| `pagoda_finial_fallen` | 削落的塔刹 |
| `wind_bell` | 塔檐铜铃 |
| `wind_bell_fallen` | 落在草里的铜铃 |
| `chain_anchor` | 锁塔镇石 |
| `broken_giant_chain` | 断开的巨链 |
| `broken_spear_thicket` | 断枪丛 |
| `rotted_siege_wreck` | 朽烂的器械残骸 |
| `arrow_ridden_post` | 插满朽箭的残柱 |
| `dropped_arms` | 扔了一地的兵器 |
| `named_grave_stone` | 刻满名字的碑 |
| `tent_pup` | 双人矮帐 |
| `tent_squad` | 十人营帐 |
| `tent_captain` | 校尉圆帐 |
| `tent_infirmary` | 两不相帮的白棚 |
| `bandage_line` | 晾着的绷带 |
| `patient_mat` | 伤兵的草铺 |
| `grain_cart` | 押粮车 |
| `water_cart` | 拉水车 |
| `horse_trough` | 饮马的木槽 |
| `fodder_rack` | 草料架 |
| `spear_stack` | 攒立的长枪 |
| `shield_stack` | 靠着的一排盾 |
| `crossbow_rack` | 营中弩架 |
| `camp_flagpole` | 营旗杆 |
| `camp_lantern_pole` | 认营的号灯杆 |
| `field_forge` | 随军铁匠炉 |
| `spent_oil_lamp` | 没油的旧灯 |
| `war_saddle_rack` | 鞍架 |
| `army_waterskin_rack` | 水囊架 |
| `picket_rope` | 拴马长绳 |
| `boots_by_fire` | 烤靴的木架 |
| `camp_latrine_screen` | 茅坑草帘 |
| `fletcher_bench` | 箭匠的矮凳 |
| `armor_mending_bench` | 补甲的案子 |
| `letter_table` | 代写家书的小案 |
| `folded_tent_bundle` | 捆着的帐篷 |
| `night_watch_drum` | 巡夜梆架 |
| `earth_gabion` | 装土的柳条笼 |
| `sandbag_wall` | 土袋矮墙 |
| `stake_wall` | 削尖的木栅 |
| `stake_wall_breach` | 撞开的木栅 |
| `caltrop_scatter` | 撒开的铁蒺藜 |
| `spent_arrows` | 落了一地的箭 |
| `burnt_tent` | 烧剩的帐架 |
| `collapsed_tent` | 塌了的帐篷 |
| `overturned_cart` | 翻倒的辎重车 |
| `split_ram_log` | 裂了的撞木 |
| `helmet_bird_nest` | 头盔里的鸟窝 |
| `sword_in_trunk` | 长进树里的剑 |
| `cauldron_garden` | 长了草的行军锅 |
| `wheel_half_sunk` | 陷在土里的车轮 |
| `rusted_arms_pile` | 收拢的锈兵器 |
| `scavenger_sorting_mat` | 拾荒人的分拣摊 |
| `grave_offering_row` | 坟前的供物 |
| `ribbon_branch` | 系满布条的枯枝 |
| `trench_overgrown` | 淤平的壕沟 |
| `returned_letter_jar` | 埋信的陶坛 |
| `unclaimed_belongings_rows` | 等人认的东西 |
| `helmets_on_stakes` | 插在桩上的头盔 |
| `returned_armband_basket` | 交回来的布带 |
| `shroud_cloth_cutting_spot` | 裁白布的地方 |
| `lamp_collecting_crate` | 收灯的木箱 |
| `horse_waiting_saddle` | 没人骑回来的鞍 |
| `gravediggers_resting_shovels` | 歇着的铁锹 |
| `grain_returned_sacks` | 还给村里的粮 |
| `burned_banner_ash_ring` | 烧旗的灰圈 |
| `new_grass_arrow_field` | 长在箭头间的草 |

### 魔教与边地

| 方块 | 名字 |
|---|---|
| `demon_high_seat` | 教主高座 |
| `sacred_brazier` | 圣火大火盆 |
| `seal_stele` | 封印石碑 |
| `demon_fire_basin` | 四足铁火盆 |
| `demon_totem_pole` | 圣火图腾柱 |
| `demon_long_banner` | 三叉火长幡 |
| `iron_cage` | 铁囚笼 |
| `wall_shackles` | 墙上镣铐 |
| `water_cell_grate` | 水牢铁栅 |
| `gu_urn` | 封口蛊瓮 |
| `poison_furnace` | 三足毒炉 |
| `gate_winch` | 提闸绞盘 |
| `cliff_basket` | 崖壁吊篮 |
| `corpse_bed` | 尸床 |
| `chained_coffin` | 锁链悬棺 |
| `mask_rack` | 面具架 |
| `demon_altar` | 圣火祭坛 |
| `altar_vessels` | 祭坛铜器 |
| `fire_temple_altar` | 拜火铜坛 |
| `corpse_bell_post` | 赶尸铃桩 |
| `snake_basket` | 竹蛇笼 |
| `demon_field_flag` | 教旗 |
| `corpse_lamp` | 引路白纸灯 |
| `venom_shelf` | 毒寨药架 |
| `altar_lamp_lit` | 点着的灯座 |
| `altar_lamp_out` | 灭了的灯座 |
| `altar_lamp_new` | 没点过的灯座 |
| `unsleeping_stele` | 不夜碑 |
| `justice_board` | 刑堂木牌 |
| `patrol_tally_box` | 夜巡竹筹匣 |
| `gu_tally_rack` | 喂虫竹牌架 |
| `gu_listen_stool` | 听瓮矮凳 |
| `paper_attendant` | 纸扎童女 |
| `war_proclamation` | 檄文 |
| `herb_specimen_wall` | 认草标本墙 |
| `gu_gauze_cage` | 飞虫纱笼 |
| `gu_jar_shelf` | 虫罐架 |
| `village_name_boards` | 七块寨名牌 |
| `bitter_water_vat` | 苦水缸 |
| `snake_slough_drape` | 搭竿蛇蜕 |
| `verdigris_lamp` | 铜绿灯 |
| `mosquito_smudge_pot` | 熏蚊烟盆 |
| `probe_pole_rack` | 探水棍架 |
| `guest_antidote_tray` | 解药托盘 |
| `empty_lamp_niche` | 空灯龛 |
| `lamp_oil_jar` | 封口灯油缸 |
| `lamp_oil_jar_open` | 揭开的灯油缸 |
| `bronze_light_mirror` | 借光铜镜 |
| `camel_saddle_rack` | 驼鞍架 |
| `waterskin_rack` | 水囊架 |
| `courtesy_water_ledge` | 留水石台 |
| `sand_rake_stand` | 木耙架 |
| `stone_scripture_rubbing_frame` | 拓经架 |
| `packed_bundle_by_door` | 门边的包袱 |
| `sand_sledge` | 木沙橇 |
| `long_pole_rack` | 双长竿架 |
| `bell_staff_stand` | 铃杖架 |
| `paper_craft_bench` | 纸扎案 |
| `sole_writing_stand` | 写鞋底的矮案 |
| `face_washing_stand` | 洗脸架 |
| `name_plaque_wall` | 停灵名牌墙 |
| `unpaid_bill_spike` | 欠账单 |
| `cinnabar_trough` | 朱砂水槽 |
| `leaning_post_row` | 靠人的立柱 |
| `paper_drying_frame` | 晾纸架 |

### 作坊、田庄与机关

| 方块 | 名字 |
|---|---|
| `floor_loom` | 织机 |
| `dye_vat` | 大染缸 |
| `oil_press` | 榨油木床 |
| `washing_stones` | 洗衣石 |
| `cutting_table` | 裁衣案 |
| `lantern_frame_bench` | 扎灯笼的矮案 |
| `rice_huller_mill` | 推米的土砻 |
| `cloth_bolt_shelf` | 码布的货架 |
| `cloth_measuring_counter` | 量布的长台 |
| `finished_robe_form` | 穿着样衣的木人台 |
| `charcoal_iron_stand` | 熨衣裳的台子 |
| `embroidery_frame_stand` | 绣花绷架 |
| `shoe_last_rack` | 鞋楦架 |
| `sole_stitching_clamp` | 纳鞋底的夹凳 |
| `hat_block_shelf` | 帽撑架 |
| `dye_sample_board` | 色样板 |
| `old_clothes_rail` | 卖旧衣裳的横杆 |
| `anvil_stump` | 木墩上的铁砧 |
| `quench_trough` | 淬火的石槽 |
| `farm_tool_forge_rack` | 挂着打好的农具 |
| `pole_lathe` | 脚踏的旋木床 |
| `frame_saw_trestle` | 解板的木马 |
| `carpenter_tool_wall` | 木匠的工具墙 |
| `half_made_chair` | 打到一半的椅子 |
| `bamboo_splitting_horse` | 破篾的竹架 |
| `tinker_stove` | 补锅匠的小炉 |
| `locksmith_box` | 修锁配钥匙的箱子 |
| `wooden_plough` | 弯辕木犁 |
| `field_harrow` | 耙地的铁齿耙 |
| `paddy_sluice_gate` | 田口的闸板 |
| `well_sweep` | 桔槔 |
| `bailing_bucket_rope` | 戽水的斗 |
| `seed_drill_cart` | 三脚耧车 |
| `seedling_carrier` | 挑秧的担子 |
| `flail_rack` | 靠着的连枷 |
| `mulberry_ladder_basket` | 采桑的梯子和筐 |
| `fruit_picking_crate` | 摘果子的筐 |
| `mulberry_leaf_table` | 切桑叶的案子 |
| `cocoon_straw_hills` | 上簇的草山 |
| `silk_doubling_frame` | 并丝的架子 |
| `silk_hank_pole` | 晾着的生丝 |
| `cotton_bow_bench` | 弹棉花的弓 |
| `cotton_gin_rollers` | 轧棉籽的小车 |
| `hemp_retting_bundle` | 剥麻的木砧 |
| `quilt_stitching_frame` | 绗被子的大架 |
| `warping_pegs_wall` | 牵经线的钉墙 |
| `indigo_vat_mash` | 打蓝靛的木桶 |
| `animal_roller_mill` | 牲口拉的石碾 |
| `brick_molding_table` | 脱砖坯的台子 |
| `brick_drying_rows` | 晾着的砖坯 |
| `fired_brick_stack` | 出窑的青砖垛 |
| `roof_tile_stack` | 码着的瓦 |
| `kiln_door_bricked` | 封了一半的窑门 |
| `oil_seed_ram` | 撞油榨的吊杆 |
| `seed_roasting_pan_wide` | 炒油籽的斜灶 |
| `sugarcane_press_gears` | 榨甘蔗的木辊 |
| `sugar_boiling_pots` | 熬糖的连锅 |
| `broken_gear` | 拆下来的断齿轮 |
| `oil_pot` | 绞盘油壶 |
| `hammer_rack` | 铁锤架 |
| `tofu_boards` | 豆腐板架 |
| `grain_rule` | 斗升秤 |
| `half_millstone` | 半个磨盘 |
| `spade` | 插着的铁铲 |
| `stone_roller` | 石碌碡 |
| `pit_saw` | 两人大锯 |
| `bee_hives` | 蜂箱 |
| `spade_in_bank` | 插在土里的铁锹 |
| `ropeway_basket` | 索道竹筐 |
| `empty_tea_tins` | 三十只空茶罐 |
| `casting_crucible` | 坩埚 |
| `gear_peg_rack` | 齿轮架 |
| `planing_bench` | 刨凳 |
| `ship_nail_chest` | 船钉箱 |
| `rope_twister` | 绞绳架 |
| `spyglass_stand` | 千里镜架 |
| `spinning_wheel` | 纺车 |
| `lacquer_black_bucket` | 黑漆桶 |
| `lacquer_white_bucket` | 白水桶 |
| `lacquer_wringing_rack` | 绞漆架 |
| `dressed_stone_pile` | 石料堆 |
| `quarry_wedge_face` | 开了一半的大石 |
| `ropeway_pulley_frame` | 索道滑轮架 |
| `bamboo_flume` | 竹水槽 |
| `bamboo_flume_end` | 竹水槽口 |
| `tea_basket_scale` | 收茶的秤架 |
| `step_plates` | 踏板四块 |
| `trap_floor` | 翻板 |
| `trap_floor_open` | 翻开的翻板 |
| `boulder_chute` | 滚石槽 |
| `food_chute` | 送菜滑道口 |
| `winnowing_machine` | 扇车 |
| `dragon_bone_pump` | 脚踏水车 |
| `threshing_tub` | 打谷桶 |
| `potter_wheel` | 拉坯轮 |
| `saggar_stack` | 匣钵 |
| `silkworm_tray_rack` | 蚕架 |
| `silk_reeler` | 缫车 |
| `mudbrick_rack` | 晾坯架 |
| `medicine_roller` | 药碾 |
| `herb_tray_roots` | 晒根片的笸箩 |
| `herb_tray_petals` | 晒花瓣的笸箩 |
| `mooring_post` | 缆桩 |
| `fishing_net_pile` | 渔网堆 |
| `water_wheel` | 筒车 |
| `stone_mill` | 推杆石磨 |
| `farm_buckets` | 平底水桶和扁担 |
| `tea_stove` | 炒茶灶 |
| `withering_rack` | 晾青架 |
| `ridge_tag_post` | 垄头木牌 |
| `lever_winch` | 吊闸压杆 |
| `conch_rack` | 号螺架 |
| `carry_load` | 挑着的水担 |
| `ice_fishing` | 冰窟窿和钓具 |
| `hide_drying_rail` | 晾皮架 |
| `loose_step_a` | 松动的石阶 |
| `loose_step_b` | 裂开的石阶 |
| `loose_step_c` | 垫着的石阶 |
| `gear_wall_large` | 石堡大齿轮 |
| `gear_wall_small` | 石堡小齿轮 |
| `gear_shaft_upright` | 齿轮立轴 |
| `herb_name_slip` | 药名小竹牌 |
| `turntable_floor` | 转地板 |
| `signal_mirror` | 信号铜镜 |
| `lacquer_ear_cups` | 漆耳杯 |

### 食肆与市集

| 方块 | 名字 |
|---|---|
| `butcher_hook_rack` | 肉钩架 |
| `oil_umbrella_drying` | 晾着的油纸伞 |
| `barber_carrying_stand` | 剃头挑子 |
| `youtiao_fry_station` | 炸油条的油锅台 |
| `flatbread_barrel_oven` | 烤炉饼的桶炉 |
| `soymilk_barrel_stand` | 卖豆浆的木桶架 |
| `wonton_carrying_stand` | 馄饨挑子 |
| `noodle_drying_rods` | 晾挂面的架子 |
| `dough_kneading_trough` | 发面的木槽 |
| `pastry_mold_rack` | 糕饼模子架 |
| `pastry_glass_counter` | 糕饼匣子 |
| `candied_haw_pole` | 插糖葫芦的草把 |
| `sweet_potato_oven` | 烤红薯的缸炉 |
| `wine_warming_stove` | 烫酒的炉柜 |
| `wine_dipper_counter` | 打酒的缸台 |
| `tavern_banner` | 酒幌子 |
| `tiger_stove` | 烧开水的老虎灶 |
| `hot_water_flask_rack` | 放茶壶的格架 |
| `storyteller_table` | 说书先生的高桌 |
| `bird_cage_hook_rack` | 茶客挂鸟笼的横杆 |
| `dish_dumbwaiter_shelf` | 传菜的隔板架 |
| `leftover_banquet_table` | 吃剩的一桌 |
| `wall_dish_tallies` | 墙上的菜牌 |
| `rice_display_bins` | 米铺的斜口米柜 |
| `grain_measure_set` | 量米的斗升 |
| `big_steelyard` | 吊着的大杆秤 |
| `broom_brush_bundle` | 杂货铺檐下的一串货 |
| `crockery_straw_crate` | 稻草裹着的粗瓷 |
| `oil_salt_jar_counter` | 打油打醋的矮柜 |
| `dried_goods_hanging` | 南货铺吊着的干货 |
| `glazed_jar_shelf` | 蜜饯罐子架 |
| `peddler_wicker_tray` | 摆零碎的货匾 |
| `herb_sieve_stack` | 筛药粉的罗架 |
| `herb_guillotine` | 切药的铡刀 |
| `moxa_treatment_chair` | 做艾灸的靠椅 |
| `decoction_stove_row` | 一排煎药的小炉 |
| `cupping_jar_tray` | 拔罐的竹罐盘 |
| `pill_rolling_board` | 搓药丸的板 |
| `herb_bale_stack` | 成捆的药材垛 |
| `medicine_wine_jars` | 泡药酒的大玻璃坛 |
| `bandage_boiling_pot` | 煮布条的大锅 |
| `free_medicine_stand` | 施药的小摊 |
| `fish_market_tubs` | 鱼行的活鱼盆 |
| `fish_scaling_block` | 剖鱼的案子 |
| `salted_fish_racks` | 晒鱼的矮架 |

### 家宅起居

| 方块 | 名字 |
|---|---|
| `plank_bed_poor` | 两条凳搭的板床 |
| `clay_kang_corner` | 土炕 |
| `bamboo_couch` | 竹凉床 |
| `carved_wedding_bed` | 雕花的喜床 |
| `scholar_day_bed` | 书生的窄榻 |
| `inn_double_bunk` | 客栈的上下铺 |
| `long_communal_bed` | 大通铺 |
| `wooden_cradle` | 摇篮 |
| `trundle_child_bed` | 孩子睡的矮推床 |
| `straw_shed_nest` | 草窝铺 |
| `wardrobe_painted` | 描花的大衣柜 |
| `camphor_chest_stack` | 摞着的樟木箱 |
| `washstand_basin` | 洗脸盆架 |
| `charcoal_brazier_low` | 围着烤火的炭盆 |
| `ancestor_shelf_home` | 堂屋的祖宗搁板 |
| `baby_walker_frame` | 孩子站的木围桶 |
| `mending_corner_basket` | 补衣裳的一角 |
| `chamber_pot_screen` | 屋角的恭桶 |
| `wall_pegs_household` | 门后的挂钉 |
| `low_dining_table_set` | 矮饭桌和小凳 |
| `brick_stove_two_hole` | 双眼砖灶 |
| `clay_stove_small` | 穷人家的泥灶 |
| `hanging_kettle_hearth` | 地炉吊壶 |
| `bowl_cupboard` | 碗橱 |
| `pickle_jar_row` | 泡菜坛子 |
| `firewood_nook` | 灶边的柴窝 |
| `drying_rack_kitchen` | 挂在灶头的腊货架 |
| `noodle_press_bench` | 压饸饹的木床子 |
| `rice_wine_brew_vat` | 酿米酒的缸 |
| `tofu_hanging_cloth` | 吊浆的十字架 |
| `steward_key_board` | 管家的钥匙板 |
| `family_portrait_scroll` | 供着的先人画像 |
| `cloak_hooks` | 披风钩 |
| `hand_warmer_shelf` | 手炉架 |
| `robe_stand` | 礼服架 |
| `waterside_bench_rail` | 临水靠栏 |
| `waterside_bench_rail_corner` | 临水靠栏转角 |
| `baby_cabinet` | 肚兜柜 |
| `bowl_rack` | 碗架 |
| `medicine_ice_box` | 存药冰匣 |
| `towel_basin` | 木盆架 |

### 街巷、学塾与公门

| 方块 | 名字 |
|---|---|
| `street_lamp_post` | 路口的灯柱 |
| `water_well_shared` | 街心的公用井 |
| `fortune_teller_table` | 算卦的摊子 |
| `sugar_painting_stall` | 画糖画的担子 |
| `dough_figurine_box` | 捏面人的箱子 |
| `toy_seller_frame` | 卖玩意儿的架子 |
| `shadow_puppet_booth` | 演皮影的小台 |
| `notice_wall_layered` | 贴满告示的墙板 |
| `street_shrine_corner` | 墙角的小神龛 |
| `alley_spring_trough` | 巷口的石水槽 |
| `costume_trunk_open` | 敞着的戏箱 |
| `stage_mask_board` | 挂脸谱的板 |
| `makeup_mirror_table` | 上妆的桌子 |
| `weapon_props_barrel` | 插着戏台把子的桶 |
| `school_child_desks` | 蒙童的双人小桌 |
| `teacher_ruler_desk` | 先生的讲案 |
| `abacus_wall_teaching` | 挂在墙上的大算盘 |
| `book_stall_barrow` | 旧书摊 |
| `vagrant_camp_corner` | 破庙里过夜的一角 |
| `magistrate_bench_small` | 巡检的公案 |
| `holding_cell_front` | 临时关人的木栅 |
| `patrol_gear_wall` | 差人挂家伙的墙 |
| `wanted_poster_board` | 画像板 |
| `water_clock_tiers` | 更楼的铜壶滴漏 |
| `pawned_goods_cage` | 当铺的死当架 |
| `pawnshop_peephole_door` | 当铺的看货窗 |
| `bathhouse_soaking_tub` | 泡澡的大木桶 |
| `barber_chair_wood` | 剃头的高背椅 |
| `hot_towel_steamer` | 蒸手巾的小炉 |
| `burnt_chest` | 烧过的账箱 |
| `inn_sign` | 饭堂招牌 |
| `patched_shanty_door` | 百块板拼的门 |
| `begging_bowl_stack` | 一摞洗干净的碗 |
| `shared_pot_porridge_bucket` | 分粥的大桶 |
| `scrap_sorting_heap` | 分好类的破烂 |
| `rag_strip_quilt_frame` | 百衲被的绷架 |
| `tunnel_mouth_straw` | 草堆下的地道口 |
| `crutch_and_cane_barrel` | 拐杖桶 |
| `letter_writer_crate` | 代笔人的箱桌 |
| `winter_brazier_drum` | 过冬的破缸火盆 |
| `fire_watch_bucket_row` | 救火的水桶排 |

### 行旅与码头

| 方块 | 名字 |
|---|---|
| `dock_crane_wooden` | 码头的木吊杆 |
| `cargo_tally_booth` | 点货的小棚柜 |
| `lift_net_frame` | 扳罾 |
| `cargo_crate_stack` | 等着上船的货 |
| `gangplank_ribbed` | 上船的跳板 |
| `porter_shoulder_pads` | 脚夫歇脚的角落 |
| `boat_hull_ribs` | 没装板的小船架 |
| `broken_cart_repair` | 卸了轮子的货车 |
| `wheel_spare_rack` | 靠墙的备用车轮 |
| `traveler_luggage_pile` | 客人堆在门口的行李 |
| `courier_mail_rack` | 驿站的信格 |
| `road_water_barrel_cart` | 路边施水的小车 |
| `caravan_camp_fire` | 车队的火塘 |
| `hay_loft_ladder` | 草料棚的活梯 |
| `muleteer_wall_harness` | 墙上的套具 |
| `inn_guest_board` | 客栈挂房牌的板 |
| `route_map_wall_pins` | 插旗的走镖图 |
| `strongroom_floor_hatch` | 地窖的铁盖 |
| `returned_escort_hooks` | 没回来的人的挂钩 |
| `cargo_seal_table` | 贴封条的长案 |
| `wheel_grease_corner` | 上车油的角落 |
| `departure_wine_table` | 起镖酒的条案 |
| `pigeon_loft_box` | 信鸽的木格笼 |
| `decoy_cart_crates` | 装石头的假镖 |
| `escort_bunk_kit` | 随时能走的铺 |
| `compensation_ledger_stand` | 赔镖的账桌 |
| `mooring_posts` | 拴船桩 |
| `ship_figurehead_wall` | 挂在厅里的旧船头 |
| `tung_oil_boiling_pot` | 熬桐油的锅 |
| `caulking_kit_tray` | 捻船缝的家什 |
| `lighthouse_fire_basket` | 灯塔的铁火篮 |
| `drowned_men_shoe_shelf` | 没捞上来的人的鞋 |
| `overturned_boat_shelter` | 倒扣的小船当凉棚 |
| `hammock_net_bed` | 网兜吊床 |
| `fish_sauce_barrels` | 腌鱼的压石木桶 |
| `diving_stone_basket` | 潜水用的坠石和绳篮 |
| `ship_wheel_council_seat` | 舵轮改的长桌 |

### 节令

| 方块 | 名字 |
|---|---|
| `kitchen_god_send_altar` | 送灶神的小台 |
| `spring_paste_table` | 写春联的桌 |
| `bamboo_firecracker_fire` | 烧爆竹的火堆 |
| `hanging_firecracker_string` | 挂着的长鞭炮 |
| `running_horse_lantern` | 走马灯 |
| `lantern_wheel_tower` | 灯轮 |
| `riddle_lantern_string` | 猜谜的灯串 |
| `snow_lion_pair_half` | 堆了一半的雪狮子 |
| `new_year_table_reunion` | 年夜饭的桌 |
| `red_paper_cut_window` | 贴窗花的窗 |
| `dragon_boat_head_stand` | 请下来的龙舟头 |
| `zongzi_wrapping_bench` | 包粽子的矮桌 |
| `needle_floating_bowls` | 七夕浮针的水碗 |
| `star_bridge_lamp_bower` | 乞巧的彩线棚 |
| `moon_altar_courtyard` | 拜月的供案 |
| `jade_rabbit_toy_rows` | 兔儿泥像的货架 |
| `chrysanthemum_tower` | 堆菊花的花塔 |
| `climbing_height_rest_rock` | 登高的歇脚石 |
| `laba_porridge_cauldron` | 舍腊八粥的大锅 |
| `ice_lantern_bucket` | 冻冰灯的木桶 |

### 车船与攻城器械（摆设）

| 方块 | 名字 |
|---|---|
| `escort_cart` | 镖车（摆设） |
| `prison_cart` | 囚车（摆设） |
| `ox_cart` | 牛车（摆设） |
| `wheelbarrow` | 独轮车（摆设） |
| `carriage` | 带篷马车（摆设） |
| `sedan_chair` | 四人大轿（摆设） |
| `sedan_small` | 二人小轿（摆设） |
| `litter` | 滑竿（摆设） |
| `awning_boat` | 乌篷船（摆设） |
| `ferry` | 渡船（摆设） |
| `pleasure_boat` | 画舫（摆设） |
| `stone_thrower` | 投石机（摆设） |
| `siege_ladder` | 云梯（摆设） |
| `battering_ram` | 攻城槌（摆设） |
