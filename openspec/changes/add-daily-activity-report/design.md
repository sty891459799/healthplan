# Design: Daily activity report

## API

`POST /api/v1/activity/daily`

请求头使用 `Authorization: Bearer <upload-token>`。请求体包含 `activityDate`、`timeZone`、`steps` 和 `exerciseMinutes`。服务端从凭证获得用户身份，不信任请求体中的用户 ID。

## Persistence

使用 `daily_activity` 保存每日汇总，在 `user_id, activity_date` 上建立唯一约束。上传使用 upsert 语义。报告计算读取该用户对应日期的数据。

## Learning goals

实现过程应覆盖 DTO 校验、Controller、Application Service、Repository、事务、数据库迁移、统一错误响应和 MockMvc 测试。
