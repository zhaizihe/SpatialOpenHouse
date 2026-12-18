# 空间看房 · Spatial Open House（PICO Space Program 2026 参赛 MVP）

一句话：**在真实空间里按 1:1 摆出一套一室一厅，走进去用身体感受大小；点户型图高亮房间，问一句"客厅放得下 1.8 米床吗"就能得到尺寸判断。**

工程已在本机通过命令行 `assembleDebug` 编译（生成 `app/build/outputs/apk/debug/app-debug.apk`），但**还没有在 PICO Emulator / 真机上运行过**——界面与 3D 位置需要你在 Android Studio 里跑一遍确认。

## 已经实现的功能

| 要求 | 状态 | 说明 |
| --- | --- | --- |
| 1 个示例户型（一室一厅） | ✅ | 约 42㎡：客厅 4.2×3.6、主卧 3.6×3.6、厨房 2.2×1.8、卫生间 2.0×1.8、阳台 3.6×1.8（米） |
| 1:1 墙 + 地 + 门洞，摆在真实地面 | ✅ | 代码按米生成：地板 0.06m 厚、墙高 2.6m、墙厚 0.12m、门洞高 2.05m 并带过梁；样板间放在用户正前方（z = -4.4m 中心） |
| 人能走进去 | ✅（待在模拟器/真机验证） | 进入全空间 Stage 后，房间围绕用户，可自由走动查看 |
| 户型平面图窗口高亮当前房间 | ✅ | 2D 窗口左侧平面图：点任意房间（或问问题时提到房间）→ 该房间高亮，3D 地面同步变橙色 |
| 尺寸问答"客厅放得下 1.8 米床吗" | ✅ | 本地规则引擎，不依赖网络/API Key；支持床/衣柜/书桌/沙发/餐桌/冰箱/洗衣机 + 任意尺寸 |
| 进入 / 退出样板间 | ✅ | 2D 窗口底部两个按钮，调 `openStage` / `closeStage` |

## 没做（加分项，有余力再加）

- 第 2 个户型切换
- 手势拖拽家具盒（建议下一步：先做"点按钮在卧室放一个 1.8×2.0 床的盒子"）
- 地面尺寸标尺
- 空间音频脚步声
- 多窗口（目前是 1 个 2D 控制窗口 + 全空间 Stage；要拿交互分建议再加一个悬浮的平面图/问答 WindowContainer）

## 目录结构（关键文件）

```
app/src/main/java/com/tju/spatial/openhouse/
├── Main.kt                     # 入口：DefaultWindowContainer(2D 面板) + Stage(3D 样板间)
├── platform/
│   ├── SpatialApplication.kt   # Application，调 launch(::mainApp)
│   └── LaunchActivity.kt       # 继承 SpatialLaunchActivity
├── data/
│   ├── FloorPlan.kt            # 户型数据：房间坐标、尺寸、墙段、门洞
│   └── Qa.kt                   # 尺寸问答规则引擎
├── state/ShowroomState.kt      # 2D ↔ 3D 共享状态 + 房间高亮
├── showroom/
│   ├── RoomScene.kt            # 用 MeshResource.createBox 造地板/墙/门洞
│   └── ShowroomStage.kt        # SpatialView + IBL 光照 + 高亮联动
└── ui/OpenHouseApp.kt          # 2D 面板：户型平面图 + 尺寸问答 + 按钮
```

## 环境准备（已自动装好，只剩一步要点“是”）

已在你的机器上就位：

- **Android Studio 2026.2.3**：`C:\Users\37688\AppData\Local\Android\AndroidStudio`（桌面脚本 `AndroidStudio.bat` 启动）
- **PICO Spatial (CN) 插件 6.3.0**：已放进 `AndroidStudio\plugins\SpatialPlugin`
- **Android SDK 平台 35 + build-tools 35.0.0 + platform-tools**：`tools/android-sdk`（本工程 `local.properties` 指向它，**不要删**）
- **PICO Emulator 6.3.0**（含 AVD `Pico`）：`C:\Users\37688\PICO\Emulator\swan_rls_spaceos_K_pico_emulator_win64_20261130`
- **PICO Spatial Editor 6.3.8**：`C:\Users\37688\PICO\SpatialEditor`

还差一步（需要管理员权限，只能由你点一下确认）：

1. 双击桌面 **`安装模拟器加速驱动.bat`** → 弹出 UAC 时点「是」→ 窗口出现 `done.` 即可（装的是 PICO 模拟器自带的 AEHD 加速驱动，装完不用重启）。
2. 双击桌面 **`PICO模拟器.bat`** 启动模拟器。

## 运行步骤

1. 启动模拟器后，在命令行执行：
   `tools\android-sdk\platform-tools\adb.exe install -r SpatialOpenHouse\app\build\outputs\apk\debug\app-debug.apk`
2. 模拟器里打开「空间看房」；或打开 Android Studio → Open `SpatialOpenHouse` → 点 Run ▶。
3. 预期效果：
   - 先看到一个深色 1280×720 的 2D 面板：左边户型平面图，右边"尺寸 AI 问答"。
   - 点平面图里的「主卧」或点问题「主卧放得下 1.8 米床吗？」→ 主卧变橙色，答案更新。
   - 点「进入 1:1 空间样板间」→ 进入全空间，正前方 1.7m 处是 1:1 的样板间（阳台最近，客厅/主卧最远，入户门在左手边）。
   - 走进去：卧室 3.6×3.6、客厅 4.2×3.6，墙高 2.6m。

## 首次运行可能要调的地方（先看这里）

| 现象 | 原因 / 调整 |
| --- | --- |
| 进入样板间后一片黑 | IBL 没生效。确认 `app/src/main/assets/ibl.ktx` 存在（132 字节），`ShowroomStage.kt` 里 `buildIblEntity()` 正常加到 content |
| 样板间不在正前方 / 太远太近 | 改 `RoomScene.kt` 的 `PLAN_CENTER_Z`（默认 `-4.4f`，单位米；负数是用户前方） |
| 地面没有高亮变化 | 看 `ShowroomState.applyHighlight()` 是否被调用；材质 `valid` 为 false 时跳过 |
| 文字太小 / 超出窗口 | 面板固定 1280×720 设计尺寸；调 `OpenHouseApp.kt` 里的 `fontSize` / 间距 |
| 平面图与 3D 方向对不上 | 3D 的 z 轴：户型"下边"（阳台）离用户最近；想反过来可把 `wz()` 取负 |

## 下一步加分项建议（按性价比排序）

1. **点问题同时在 3D 里放一个"床的轮廓盒子"**（1.8×2.0×0.4 米），用户能直观看到放不放得下——最出彩、评审一眼懂。
2. **多窗口**：把"尺寸问答"拆成第二个悬浮 WindowContainer（`WindowContainer(id, form = Form.Planar, defaultSize = ...)` + `navigator.openWindowContainer("qa")`），直接补交互分的硬要求。
3. **户型切换**：再加一个 `TWO_BEDROOM_PLAN`，`ShowroomState.plan` 改成可变 state，切户型时重建 3D 实体。
4. **空间标尺**：沿墙脚放细长盒子 + 1m 刻度，或地面贴文字纹理。

## 自测记录

- 构建命令：`gradle assembleDebug`（Gradle 8.10.2 / AGP 8.8.0 / Kotlin 2.0.0 / PICO Spatial BOM 6.3.4 / compileSdk 35）
- 结果：`BUILD SUCCESSFUL`，产物 `app/build/outputs/apk/debug/app-debug.apk`（约 11MB）
- 未做：PICO Emulator 运行验证（Android Studio、插件、模拟器、编辑器已在本机装好；模拟器还需管理员确认一次 AEHD 驱动安装）
