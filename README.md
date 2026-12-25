# 记班了 · ShiftPay

[![License: Noncommercial](https://img.shields.io/badge/License-PolyForm%20Noncommercial-orange.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3ddc84.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7f52ff.svg)](https://kotlinlang.org)
[![Release](https://img.shields.io/github/v/release/LIUshuaiqi19/shiftpay)](https://github.com/LIUshuaiqi19/shiftpay/releases/latest)

给倒班的人用的排班 + 工资 App：按轮班模板自动排出整年班次，导入公司考勤表后算清这个月到底该拿多少，再导出同样格式的 Excel 交回去。

自己做给自己用的，所以只保留倒班真正会用到的部分：班次色块、加班时长、夜班补贴、社保个税拆解、年度汇总。界面按 iOS 那种液态玻璃做，深色浅色、主题色、自定义背景图都能换。

<p>
  <img src="docs/month.jpg" width="240" alt="月历" />
  <img src="docs/year.jpg" width="240" alt="年视图" />
  <img src="docs/settle.jpg" width="240" alt="结算" />
</p>

## 功能

**排班**

- 轮班模板：3 班倒 / 2 班倒 / 白夜休休 / 单休 / 双休 / 大小周 / 一周一倒 / 半月倒 等
- 按 4 天循环（锚点日期可改）自动铺满月历，改模板会提示先备份再清空重排
- 月历色块＝班次，左上/右上角金色徽章标 2 倍 / 3 倍工资日；法定节假日加圆角边框并显示节日名
- 农历、干支、节气随日期联动

**考勤与工资**

- 导入公司考勤 `.xlsx`，按符号识别班次：`/8` `中/8` 正常出勤、`Z` 迟到早退、`T` 调休、`$` 出差、`N` 年假、`△` 事假、`B` 病假、`H` 婚假、`F` 法定假、`C` 产假/陪产假、`P` 哺乳假、`G` 工伤、`S` 丧假，符号可自定义
- 工资架构可增删改：底薪 / 绩效 / 技能 / 房补 / 夜班补贴 / 中班补贴 / 高温补贴
- 社保公积金拆到子项，总额随子项联动；个税单独一项，带计算过程
- 结算页可临时加减项目（其他收入 / 其他支出）并当场重算到手
- 年度统计：按月、按年看工作天数、工时、税前税后
- 导出与导入同格式的 Excel

**其他**

- 节假日数据来自 [timor.tech](https://timor.tech/api/holiday) 的免费公开 API，本地缓存
- 备份 / 恢复：整库 JSON 导出导入
- 内置检查更新，只读本仓库的 GitHub Releases
- 月视图 ↔ 年视图的一镜到底：捏合是快通道，点按是慢通道

## 安装

只从本仓库的 Releases 装。同包名同签名（证书 SHA-256 `afc6a084…d06d`）可以覆盖安装，数据不丢。

1. 打开 [Releases](https://github.com/LIUshuaiqi19/shiftpay/releases/latest)
2. 下载 `jibanle-v<版本>.apk`（约 2.4 MB）
3. 覆盖安装 —— **不要先卸载**，卸载等于清数据

要求 Android 8.0（API 26）及以上。只在 arm64 真机上跑过，没在模拟器上适配。

## 从源码构建

```bash
# 需要 JDK 17 + Android SDK 34
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk

./gradlew :app:assembleDebug        # 或 :app:assembleRelease
# 产物：app/build/outputs/apk/*/app-*.apk
```

Release 用仓库外的本地 keystore 签名，不随源码分发；自己构建请在 `app/build.gradle.kts` 里换掉 `signingConfigs`。

## 技术栈

| | |
|---|---|
| 语言 | Kotlin |
| UI | Jetpack Compose（Material 3 之上自绘玻璃材质） |
| 版本 | minSdk 26，targetSdk 34，compileSdk 34 |
| 构建 | Gradle 8.5 + AGP，JDK 17 |
| 依赖 | 仅 AndroidX / Compose，没有第三方 UI 库、没有第三方图表库 |
| 存储 | 本地 JSON，不联网也能用 |

代码结构：

```
app/src/main/java/com/shuaiqi/shiftpay/
├── MainActivity.kt
├── core/     Engine 工资引擎、Pension 养老金、Sfx 音效、Blur 位图模糊、Dbg 日志、Tick
├── data/     Model 数据模型、Calendar 班次日历、Pattern 轮班模板、Backup、HolidaySync、Lunar、Symbols
├── io/       Xlsx 读写、AttendanceIo 考勤导入、AudioPeaks
└── ui/       App 主壳、Theme、Glass 玻璃材质、CalendarView 日历、YearWheel 年轮、YearStats
```

工资规则集中在 `core/Engine.kt`，一条一条写着，没有散在 UI 里；要改算法看那一个文件就够。

## 隐私

- 工资、考勤、姓名全部留在本机，App 不上传任何数据
- 只有两处联网：拉节假日数据（timor.tech）、检查更新（GitHub 公开 API）
- 没有统计埋点、没有广告 SDK、没有登录

## 文档

| 文档 | 内容 |
| --- | --- |
| [使用指引](GUIDE.md) | 三步上手：填底数、选模式、记一天 |
| [隐私政策](PRIVACY.md) | 不收集什么、数据存在哪、什么时候联网 |
| [用户协议](TERMS.md) | 授权范围、算钱口径、免责 |
| [开源许可](LICENSES.md) | 本 App 与各依赖的许可、数据来源 |
| [更新日志](CHANGELOG.md) | 版本倒序，每条对应一个 Release |

App 里也内置了同样的内容：我的 → 关于应用（或「使用指引」）。

## 更新日志

见 [CHANGELOG.md](CHANGELOG.md)，版本倒序，每一条都对应一个 Release。

## 许可证

[PolyForm Noncommercial License 1.0.0](LICENSE) —— **源码开放，但不是开源许可**，禁止商业使用。

**可以**

- 自己装着用、装给家人朋友用
- 读代码、学习、fork、改、自己编译
- 学校、慈善机构、公立研究机构、公立医疗/安全机构、环保组织、政府机构内部使用（不论经费来源）
- 在非商业项目里引用或参考

**不可以**

- 上架应用商店、卖出、随硬件捆绑销售
- 接进任何收费产品、订阅服务、SaaS
- 公司内部经营使用（含试用、评估后投入生产）
- 拿它做培训课程、付费社群、咨询交付的交付物

商业授权单独谈：`2936656278@qq.com`。

分发时（包括改过的版本）必须原样带上 `LICENSE` 和开头那行 `Required Notice`。

## 免责

工资计算按你填的规则算，结果只作参考，不能替代公司财务口径；考勤导入依赖表格格式，格式不符的会跳过而不是瞎猜。这是个人项目，不提供任何担保。
