# HealthPlan 技术架构

## 目标

第一版通过 iPhone 快捷指令把 Apple 健康中的每日汇总上传到后端。后端识别用户、保存数据、生成报告并发送邮件。没有独立前端页面，报告直接进入用户邮箱。

## 系统边界

```mermaid
flowchart LR
    W[Apple Watch] --> H[iPhone 健康]
    H --> S[iPhone 快捷指令]
    S -->|HTTPS POST + 上传凭证| API[Spring Boot API]
    API --> DB[(PostgreSQL)]
    API --> R[报告生成器]
    R --> M[邮件服务]
    M --> U[用户邮箱]
```

快捷指令是第一版的采集客户端。它读取用户授权的健康样本，组成每日汇总后调用上传接口。锁屏时健康数据可能不可读，因此同步采用解锁后执行和最近几天补传。

## 请求顺序

1. 用户在 iPhone 解锁后运行快捷指令。
2. 快捷指令查询目标日期的健康数据，建议同时上传最近几天以处理漏报。
3. 快捷指令向 `POST /api/v1/activity/daily` 发送 JSON，并在 `Authorization` 请求头中携带上传凭证。
4. API 校验凭证和请求字段，得到服务端确认的 `user_id`。
5. 应用按 `user_id + activity_date` 查询数据。没有记录时插入，有记录时更新。
6. 应用重新计算受影响日期的日报，并记录报告生成状态。
7. 邮件发送器发送报告或“报告已生成”的通知，并记录发送结果。
8. 快捷指令根据 HTTP 状态判断成功。失败时保留日期，下一次同步继续补传。

## 后端模块

```text
com.example.healthplan
├── account         用户和上传凭证
├── activity        每日健康汇总和幂等写入
├── report          日报、周报、月报和指标计算
├── plan            基于规则的健身计划
├── notification    邮件任务、发送记录和重试
└── shared          错误响应、时区和公共配置
```

每个业务模块遵循 `web → application → domain → infrastructure` 的依赖方向。Controller 只负责 HTTP 适配和参数校验，Application Service 编排用例，Domain 保存业务规则，Infrastructure 负责数据库和外部服务。

## 核心数据

| 数据 | 关键字段 | 规则 |
|---|---|---|
| 用户 | `id`、`email`、`time_zone` | 报告周期按用户时区计算 |
| 上传凭证 | `user_id`、`token_hash`、`revoked_at` | 支持撤销和重新生成 |
| 每日活动 | `user_id`、`activity_date`、`steps`、`exercise_minutes` | `user_id + activity_date` 唯一 |
| 报告 | `user_id`、`period_type`、`period_start`、`period_end`、`content` | 输入变化后可重算 |
| 邮件任务 | `report_id`、`status`、`attempt_count`、`next_attempt_at` | 失败可重试 |

## 一致性和失败处理

- 上传接口使用幂等写入，客户端重试不会重复累加。
- 报告由每日数据重新计算，补传或修正数据会刷新受影响报告。
- 邮件发送和数据保存解耦，邮件失败不会回滚已经保存的健康数据。
- 所有时间用带时区的时间戳保存，报告周期使用用户配置的 IANA 时区。
- 生产环境使用 HTTPS，上传凭证只保存哈希值，日志不记录健康数据正文和完整凭证。

## 后续升级

原生 iOS App 接入时复用上传接口、身份模型、日报计算和报告存储。App 增加 HealthKit 授权、后台 observer query、增量同步和本地失败队列。后端不依赖快捷指令的具体实现，因此客户端可以平滑替换。
