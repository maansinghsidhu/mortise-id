# 隐私政策 — MortiseID

**生效日期：** 2026年12月28日  
**开发商：** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com

## 1. 本地优先的鉴定数据
MortiseID 完全离线运行，无需注册账号。家具鉴定、遗产巡查、修复计算及添加的照片均通过 Android Room 与 DataStore 本地存储在您的设备上。

## 2. 可选的云端同步与 Google 登录
如果您在**工作室**标签页中选择使用 Google 登录，您的身份将通过 Google Play Services Credential Manager 和 Firebase Authentication 进行验证，以便将您的遗产巡查、家具记录和偏好同步至 Cloud Firestore。您可以随时退出登录。

## 3. 可选的 Pro AI 微距鉴赏
当您在 MortiseID Pro 中触发 AI 微距鉴定时，所选的特写照片和鉴定备注将被安全发送至 Firebase AI Logic (`gemini-2.5-flash`)，以便返回结构年代、木材与工坊指导。图像绝不出售或用于第三方广告。

## 4. 订阅与支付
Pro 升级（`mortiseid_pro_monthly`、`mortiseid_pro_yearly`、`mortiseid_pro_lifetime`）均由 Google Play Billing 严格处理。Northfield Software LTD 不会收集或存储支付卡号。

## 5. 数据删除
您可以直接在应用内的遗产台账中删除单条家具记录，卸载应用以清除本地存储，或发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端同步的记录。
