# 开源许可与第三方声明

最后更新：2026-12-25

## 本 App

**记班了 / ShiftPay**

```
PolyForm Noncommercial License 1.0.0
Required Notice: Copyright 2026 刘帅崎 (https://github.com/LIUshuaiqi19)
```

完整条款见根目录 [LICENSE](LICENSE)，原文地址 <https://polyformproject.org/licenses/noncommercial/1.0.0>。

不是开源许可（OSI 未收录），是「源码开放 + 禁止商用」：可以读、可以改、可以自己编译，商用要单独授权。

## 依赖

| 组件 | 许可 | 说明 |
| --- | --- | --- |
| AndroidX Core / Activity / Lifecycle | Apache-2.0 | 系统兼容层 |
| Jetpack Compose（UI / Foundation / Material Icons） | Apache-2.0 | 界面、状态、图形层全由 Compose 绘制 |
| Kotlin 标准库与协程 | Apache-2.0 | 语言与并发 |

没有第三方 UI 库、没有第三方图表库、没有图片加载库、没有统计/广告/推送 SDK。

## 数据

| 内容 | 来源 | 说明 |
| --- | --- | --- |
| 农历年表（2000—2098） | 由 [lunardate](https://github.com/lidaobing/python-lunardate) 的历年数据导出后离线打包 | 只做「几月初几 / 干支 / 生肖」换算，不含宜忌黄历 |
| 法定节假日（2000—2026） | 国务院办公厅历年通知 | 内置在安装包里 |
| 节假日更新（当年 / 次年） | [timor.tech](https://timor.tech/api/holiday) 整理的国办通知 | 由用户手动触发同步，失败就继续用内置数据 |

## 素材

- **字体**：全部使用系统字体，未内置第三方字体文件
- **图标**：Material Icons（Apache-2.0）与自绘的 tab 线性图标
- **音效**：保存提示音为安装包内一段 0.5 秒短音频（`res/raw`）；用户也可以上传自己的音频，那部分版权归用户
- **插画**：`res/drawable/art_month.webp`、`art_card.webp` 为用户自备素材，不在上述许可范围内

## 反馈

发现某处许可标注有误，或者你认为某个素材不该出现在这里，发 `2936656278@qq.com`，我会改。
