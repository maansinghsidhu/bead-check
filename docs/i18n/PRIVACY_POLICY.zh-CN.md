# 隐私政策 — BeadCheck

**生效日期：** 2026年12月28日  
**开发者：** Northfield Software LTD (英国伯明翰皇后头路 89 号)  
**联系邮箱：** maanindersinghsidhu@gmail.com

## 1. 离线优先架构

BeadCheck 的核心焊接参数矩阵、交互式焊道截面模拟器、缺陷指南以及本地工艺保存功能在您的设备上 100% 离线运行，无需账号或互联网连接。

## 2. 相机与照片访问权限

- `android.permission.CAMERA` 及相册照片选择权限仅在您选择拍摄或挑选焊缝照片以进行专业版 AI 焊缝评测时使用。
- 当使用实时 Gemini 2.5 Flash 评测 (专业版) 时，所选的焊缝照片和当前焊接参数将被安全传输至 Firebase AI Logic，仅用于生成诊断结果，绝不出售或用于广告用途。

## 3. 可选账号与云端同步

- 使用 Google 登录（通过 Android Credential Manager 和 Firebase Authentication）完全是可选的。
- 如果您登录并启用了设备库同步，您的焊机设备档案、焊接工艺和焊缝评测将被存储在 Cloud Firestore 中您专属隔离的用户路径下 (`fleet-04-maani` / `bead-check`)，仅用于多设备备份。

## 4. 订阅与支付

应用内购买 (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) 由 Google Play 计费处理。Northfield Software LTD 不收集或存储支付卡号。

## 5. 数据删除与请求

您可以随时在应用内退出登录或删除已保存的工艺和设备，也可以发送电子邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端同步的记录。
