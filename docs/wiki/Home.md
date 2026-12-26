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

## 清单（789 件）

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
