# 仓库协作约定

- 本仓只放 Minecraft Java 版 26.2 的通用摆设和建筑构件方块，不带字；带字的匾、联、碑归 Plaques。
- 建筑构件和家具的模型、贴图、方块状态、战利品表、配方、语言由 `tools/` 里的脚本生成，别手改：`build.py` 出模型，`emit.py` 写成资源（只写空目录，再把自己的文件拷回来；`mineable` 两个标签里还有摆件，要合并，别整个盖掉）。
- 第二批构件、陈设和黄琉璃瓦在 `tools/batch2.py`、`tools/names2.json`，用 `BATCH=batch2` 跑 `build.py`，再跑 `emit2.py` 直接并进资源目录。
- 第三、四批（宫墙台基、内室、灯烛、院落、练武器械、陷坑）在 `tools/batch3.py`、`tools/batch4.py`、`tools/names3.json`，`BATCH=batch3`、`BATCH=batch4` 各跑一遍 `build.py --json`，再跑 `emit3.py`。写资源的共用部分在 `emitkit.py`。
- 加一件构件要改三处：`tools/batch1.py` 的模型、`tools/names.json`、`DecorKind`；`emit.py` 里还要给它配方。
- 摆件不写代码，在 `data/meridian_decor/prop/` 的表里加一条，配上模型、图标、战利品表和语言。
- 加减任何一件以后跑 `python3 tools/guide.py src/main/resources`，图鉴和 wiki 清单一起更新。
- 摆件的来路（配方、扛不走的只掉碎料、古物标签）在 `tools/acquire.py`；加了摆件、并了别家的资源以后重跑 `python3 tools/acquire.py src/main/resources`，没归类会报错。
- 捕兽夹的合拢（`BeastTrapBlock`）靠表里的 `trap` 和三种 `jaws` 状态；模型包重拷会冲掉，拷完重跑 `python3 tools/trap.py src/main/resources`。
- 模型守住 Archivox 的限制：一个模型最多 32 块，单轴转角 0、±22.5、±45，贴图 32×32。
- 主代码不依赖别的 Kizuna 附属。
- 简体中文沟通、文档与注释；公开标识符用英文。文档唯一编辑源为 `docs/wiki/`。
- 未获授权不提交、推送或远端建仓。许可为 PolyForm Noncommercial 1.0.0。
- 构建、测试一律走工作区的 `kz`，不直接运行 `./gradlew`。
