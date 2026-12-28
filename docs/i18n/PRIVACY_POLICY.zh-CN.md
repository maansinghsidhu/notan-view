# NotanView 隐私政策

**生效日期：** 2026年12月28日  
**开发者：** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**地址：** 89 Queens Head Road, Birmingham, UK

## 1. 离线优先与最简权限
NotanView 旨在 100% 离线运行，无广告且无第三方广告跟踪器。
- **相机 (`android.permission.CAMERA`):** 严格仅用于在设备端渲染实时亮度明度图并捕获本地野外小品。未经您的明确操作，原始相机画面绝不会被上传。
- **本地存储：** 捕获的小品、颜料调配卡以及偏好设置通过 Room 和 DataStore 本地存储在您的设备上。

## 2. 可选云端同步与 AI 评析 (Pro)
- **可选 Google 登录：** 登录绝非强制。如果您选择在设置中启用云端速写本同步，Firebase 认证 (`notan-view-35949`) 和 Cloud Firestore (`notan-view`) 仅在您的私有用户文档下存储您自己的小品元数据和颜料备注。
- **AI 明度评析（通过 Firebase AI Logic 的 Gemini 2.5 Flash）：** 当您明确轻触*分析明度块体 (AI)* 时，仅发送所选小品缩略图及明度分布度量用于生成评析。
- **Google Play 计费：** 应用内购买和订阅仅由 Google Play Billing 处理。

## 3. 数据删除与联系方式
您可以在应用中直接删除单个小品和颜料卡、随时退出登录，或联系 `support@northfieldsoftware.co.uk` 请求删除云端记录。
