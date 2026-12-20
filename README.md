# 幕间 · 影视站客户端（增强版 = 基础版 + 伴生桌面小组件）

> 1 学分《移动互联网应用开发实战》课程设计 · 增强版交付  
> 鲁佳城 · 202405100114 · 物联网工程241 · 2026 年 12 月

**增强版“幕间”**：基础版全部功能（影视发现、搜索、追剧管理、统计推荐与离线放映）+ **伴生模块：桌面追剧看板小组件（AppWidget）**。
基础版（不含小组件）见 2 学分《Android 移动终端应用开发技术》的另一份交付物。

版本：**1.1.0**（versionCode 2）。

## 基础功能（与基础版一致）

- **发现**：7 日放送日历、今日主推、当日放送、为你推荐、本周口碑、放映厅入口、应用内提醒条；
- **搜索**：关键词搜索、全部 / 动画 / 影视筛选、最近 12 条搜索历史；
- **详情**：想看 / 在看 / 看过、10 分制评分、备注、逐集勾选进度、离线缓存标记；
- **片库**：状态筛选、统计、本周柱状图、连续打卡、口味画像、逐部进度；
- **我的**：每日提醒与通知权限降级、JSON 导出分享、关于；
- **放映厅**：3 段内置短片，Media3 播放与续播；
- **离线**：Room 缓存兜底、无网可用已缓存内容。

## 伴生模块（本课程重点）：桌面追剧看板小组件

- 4×2 深色卡片：在看数量、本周已看、连续打卡、收藏数，以及当前在追条目的进度条与“已看 X / Y 集”；
- 添加方式：“我的 → 桌面小组件 · 伴生模块 → 添加到桌面”（requestPinAppWidget + 系统确认框），或长按桌面 → 小组件 → “幕间 · 追剧看板”；
- 数据同源：与主 App 同进程直接读取 Room，统计口径复用 `TasteEngine`，不新建表、不缓存副本、无额外权限、无需联网；
- 刷新：系统 `onUpdate / onEnabled`、卡片“刷新”按钮、主 App 6 个写方法后的即时刷新、30 分钟 WorkManager 保底；
- 快捷入口：点击卡片或“打开幕间”直达片库 Tab（singleTop + `extra_open_tab=library`）；
- 状态：有数据（在看优先，其次最新收藏）/ 空数据 / 读取失败错误卡片。

## 技术栈

Kotlin（AGP 9.5.3 内置 Kotlin 2.2.10）· Jetpack Compose（BOM 2025.10.01）· Material 3 · Navigation Compose · Room 2.7.2（KSP）· Retrofit 2.11 / OkHttp 4.12 / Gson · Coil 2.7 · WorkManager 2.10.5 · Media3 ExoPlayer 1.8 · **AppWidget / RemoteViews** · JUnit 4。  
minSdk 26 · targetSdk / compileSdk 36 · AGP 9.5.3 · Gradle 9.6.0 · JDK 17。

## 运行

```bash
# Windows
gradlew.bat :app:assembleDebug
gradlew.bat :app:testDebugUnitTest

# macOS / Linux
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

- 需要 JDK 17、Android SDK Platform 36 与 Build-Tools 36.0.0；用 Android Studio 打开本目录也可直接同步运行。
- 首次构建需联网下载 Gradle 依赖（`settings.gradle.kts` 已配置 Google、Maven Central 与阿里云镜像）。
- `local.properties` 不随项目提交；命令行请设置 `ANDROID_HOME` 或自行创建 `sdk.dir`。
- 数据来自 Bangumi 公开只读 API（`https://api.bgm.tv`），无需 API Key；模拟器若无法直连外网，可设置系统 HTTP 代理，应用会读取全局 `http_proxy`。
- 调试 APK：`交付物/apk/幕间-1.1.0-debug.apk`。

### 添加桌面小组件
1. 打开“幕间” → “我的” → “桌面小组件 · 伴生模块” → “添加到桌面”，在系统确认框中点“添加到主屏幕”；
2. 或长按桌面 → “小组件” → “幕间 · 追剧看板”；
3. 点击卡片或“打开幕间”进入片库；点“刷新”立即重新读取 Room。

## 目录结构（关键部分）

```
app/src/main/java/com/edufy/mujian/
├─ MainActivity.kt / MujianApplication.kt   入口、小组件 Tab 深链与周期刷新注册
├─ data/model · data/net · data/local · data/repo   网络 / Room / 仓库（写操作后通知小组件）
├─ domain/TasteEngine.kt · domain/OpenFilms.kt      画像、推荐、周报；内置短片元数据
├─ companion/                                ★ 伴生模块
│  ├─ WidgetSnapshot.kt                      快照数据类 + WidgetSnapshotBuilder（纯 Kotlin，可单测）
│  ├─ WidgetUpdater.kt                       读取 Room、构建 RemoteViews、绑定 PendingIntent、错误卡片
│  ├─ WidgetRefreshWorker.kt                 30 分钟 WorkManager 保底刷新
│  └─ widget/MujianWidgetProvider.kt         AppWidgetProvider：onUpdate / ACTION_REFRESH / onEnabled
├─ work/ReminderScheduler.kt · ReminderWorker.kt   WorkManager 每日提醒
├─ ui/theme · ui/components · ui/home · search · detail · library · profile · player
└─ ui/MujianRoot.kt                          底部 Tab、NavHost、extra_open_tab 切换
app/src/main/res/layout/widget_mujian.xml    小组件 RemoteViews 布局
app/src/main/res/xml/mujian_widget_info.xml  4×2、可缩放、预览图等元数据
app/src/main/res/drawable/widget_*.xml       小组件背景与按钮
app/src/main/res/drawable-nodpi/widget_preview.png  小组件预览图
app/src/test/.../TasteEngineTest.kt          3 个 JUnit 用例（基础功能逻辑）
app/src/test/.../WidgetSnapshotTest.kt       3 个 JUnit 用例（伴生快照逻辑）
交付物/
  02_伴生模块_移动互联网应用开发实战/        开发文档（DOCX/PDF，22 页）、PPT（10 页）、代码问答卷
  screenshots/ · figures/ · apk/
```

## 测试

- 单元测试：`TasteEngineTest` 3 个 + `WidgetSnapshotTest` 3 个，共 **6/6 通过**；
- 设备走查（MuMu Android 12 / API 32，Lawnchair 桌面）：基础功能走查（API、搜索、状态/评分/选集、JSON 导出、放映厅）+ 小组件走查（requestPinAppWidget 系统确认框、桌面 4×2 卡片显示真实数据、点击/深链打开片库、ACTION_REFRESH 广播完成、dumpsys appwidget 可见 Provider 与 RemoteViews）；
- 未覆盖：Android 13/14 权限实机流程、其他 Launcher 差异、真实 30 分钟周期任务触发等（详见开发文档）。

## 交付物

- 本课程材料：`交付物/02_伴生模块_移动互联网应用开发实战/`（开发文档 DOCX/PDF、答辩 PPT、代码问答卷）；
- 公共材料：运行截图 `交付物/screenshots/`、架构与预览图 `交付物/figures/`、APK `交付物/apk/幕间-1.1.0-debug.apk`；
- 基础版（2 学分）为不含小组件的“幕间”工程，见另一门课程的压缩包与报告。

## 权限与隐私

- 权限：`INTERNET`、`ACCESS_NETWORK_STATE`、`POST_NOTIFICATIONS`；小组件不新增任何权限。
- 用户数据只保存在本机 Room / SharedPreferences；不登录、不上传；桌面卡片只展示本机追剧统计。

> 开发与文档在 AI 编程助手辅助下完成初版；课程允许 AI 辅助，提交前请本人逐项复核并能解释关键代码。
