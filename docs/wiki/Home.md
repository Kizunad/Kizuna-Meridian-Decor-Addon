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

配方：瓦类用切石机从深板岩瓦切出来，木器用木板和木棍，酒坛用陶瓦。

## 摆设

石像、碑、钟鼓、布棚、兵俑、车船这些单件摆设，对着地面放下就朝向自己，大件会占好几格，打掉任何一格整件掉回来。放下之前会看地方够不够。

名字里带「（摆设）」的车船和攻城器械只能看，不能乘、不能用。渔船、竹筏、床弩不在创造页里，用 `/give` 拿得到。

游戏里按 Esc，在暂停菜单的附加选项里有「摆设与构件图鉴」，分类列出每一件。

## 清单（149 件）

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
| `pipa` | 琵琶 |
| `paper_lantern` | 提杆纸灯笼 |
| `rope_coil` | 麻绳圈 |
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

### 兵器与刑具

| 方块 | 名字 |
|---|---|
| `weapon_rack` | 兵器架 |
| `weapon_rack_filled` | 满架兵器 |
| `wooden_dummy` | 木人桩 |
| `sword_throne` | 废剑座 |
| `broken_sword_ground` | 插地断剑 |
| `broken_sword_leaning` | 斜插锈剑 |
| `broken_sword_lying` | 倒地断剑 |
| `broken_sword_cliff` | 石座古剑 |
| `halberd_broken` | 断戟 |
| `halberd_broken_low` | 倒插断戟 |
| `war_drum` | 校场战鼓 |
| `archery_target` | 箭靶 |
| `torture_rack` | 刑具架 |
| `escort_flag` | 镖旗 |
| `barricade_spiked_3` | 拒马 |
| `barricade_spiked_5` | 长拒马 |

### 石像、佛像与兵俑

| 方块 | 名字 |
|---|---|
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

### 碑石与坟茔

| 方块 | 名字 |
|---|---|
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

### 钟鼓、香炉与仪象

| 方块 | 名字 |
|---|---|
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

### 布匹与布棚

| 方块 | 名字 |
|---|---|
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
