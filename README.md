# HealthPlan

HealthPlan 是一个面向 Apple Watch 用户的健康数据分析后端。第一版不开发独立前端，用户通过 iPhone 快捷指令读取 Apple 健康中的数据并上传，系统生成日报、周报和月报，再通过邮件发送报告。

## 当前范围

- 快捷指令作为数据入口
- Spring Boot 接收每日健康汇总
- 按用户和日期保存数据，支持重复上传和补传
- 生成日报，后续扩展周报、月报和健身计划
- 通过邮件通知用户
- 使用 OpenSpec 管理需求、设计、任务和规格变更

快捷指令需要用户在 iPhone 解锁后运行，因为锁屏时健康数据可能无法读取。同步接口应支持上传最近几天的数据，让用户可以补齐漏报。

## 技术栈

- Java 21
- Spring Boot 4
- Spring MVC 与 Bean Validation
- PostgreSQL
- Spring Data JPA
- Flyway 数据库迁移
- JUnit 5、MockMvc、Testcontainers
- Maven Wrapper

当前代码库是 Spring Boot 初始骨架，依赖会随 OpenSpec 变更逐步加入。第一条业务变更见 [openspec/changes/add-daily-activity-report](openspec/changes/add-daily-activity-report/)。整体架构见 [docs/architecture.md](docs/architecture.md)。

## 开始开发

```powershell
./mvnw.cmd test
```

启动服务后，局域网中的 iPhone 可以访问 `http://电脑局域网IP:8080`。当前测试上传凭证为 `dev-token`，示例请求如下：

```powershell
curl.exe -X POST http://localhost:8080/api/v1/activity/daily `
  -H "Authorization: Bearer dev-token" `
  -H "Content-Type: application/json" `
  -d '{"activityDate":"2026-12-10","timeZone":"Asia/Shanghai","steps":8000,"exerciseMinutes":35}'
```

当前接口使用内存保存数据，重启服务后数据会清空。它用于验证快捷指令和局域网链路，后续 OpenSpec 任务会替换为 PostgreSQL 和正式用户凭证。

OpenSpec 的 CLI 安装和初始化命令如下：

```powershell
npm install -g @fission-ai/openspec
openspec init
```

常用工作流如下：

```text
/opsx:explore       梳理想法和边界
/opsx:propose       创建 proposal、spec、design、tasks
/opsx:apply         按任务实现代码
/opsx:sync          将实现结果同步回规格
/opsx:archive       完成后归档变更
```

每次实现后，使用项目约定的讲解 Skill 阅读本次变更的规格、代码差异和测试结果，说明请求链路、模块职责、设计原因和验证方式。

## 数据链路

```text
Apple Watch → iPhone 健康 → iPhone 快捷指令 → HTTPS → Spring Boot → PostgreSQL
                                                        ↓
                                              报告生成 → 邮件发送
```

上传凭证识别用户，数据表使用 `user_id + date` 唯一约束保证重复上传不会重复累计。未来升级原生 App 时沿用现有后端接口和报告领域逻辑。

## 健康数据边界

系统只收集实现健康分析所需的字段，并向用户说明用途。健康数据不用于广告或营销。应用升级为原生 iOS App 时，再增加 HealthKit 授权、后台同步和真机测试。
