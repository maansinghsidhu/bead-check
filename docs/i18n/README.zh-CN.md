# BeadCheck: 焊接参数设置 &amp; 评测 (`com.northfield.beadcheck`)

**BeadCheck** 是一款商用离线优先的 Android 焊接参数计算器、交互式焊道截面模拟器和 AI 焊缝缺陷评测应用，采用 Kotlin 和 Jetpack Compose 构建。

## 核心功能

- **双轴参数矩阵 (免费、100% 离线)：** 涵盖低碳钢、不锈钢和铝材，支持从 `24 ga` (`0.6 mm`) 到 `1/2"` (`12.7 mm`) 的 MIG (GMAW)、TIG (GTAW)、焊条电弧焊 (SMAW 6010/6011/6013/7018) 及药芯焊丝 (FCAW) 参数调节。
- **动态焊道截面轮廓画布：** 微调电弧电压、送丝速度/电流及焊接速度，实时直观显示余高、根部熔深、热影响区 (HAZ)、咬边及飞溅风险。
- **离线缺陷原因指南：** 针对气孔、咬边、冷搭接、烧穿、钨极夹渣和飞溅提供逐步修正的面板参数调整指南。
- **车间手套模式与 Glance 小组件：** 超大 `56dp+` 手套触控目标、等宽遥测数据读取及主屏幕 Glance 小组件。
- **BeadCheck Pro (Play Billing v8)：**
  - Gemini 2.5 Flash 多模态焊缝照片智能评测，支持一键 `+/- 电压、送丝速度与保护气` 微调。
  - 可打印的车间焊接工艺规程 (WPS) PDF 卡片。
  - 无限多焊机设备档案与焊缝评测历史。
  - 可选的 Google 登录与多租户 Cloud Firestore 车间备份。

## 支持与法律条款

- **开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
- **隐私政策：** [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)
