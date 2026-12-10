# Proposal: Add daily activity report

## Intent

建立第一条完整业务链路，让快捷指令上传每日健康汇总后，系统能够保存数据并生成可发送的日报。

## Scope

- 增加用户上传凭证模型
- 增加每日活动上传接口
- 按用户和日期幂等保存数据
- 生成日报领域对象和查询结果
- 为后续邮件发送预留报告状态

## Out of scope

- 原生 iOS App
- HealthKit 原生集成
- 周报、月报和复杂 AI 分析
- 独立前端页面
