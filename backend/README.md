# Fire Search Backend

当前实现状态：`SLICE-001..003` 已完成。

## 已实现

- Java 21、Spring Boot 3.5、Maven 多模块工程。
- `POST /v1/search`、`GET /v1/retrieval-runs/{runId}`、取消端点骨架。
- 开发 API key 认证适配器与 `tenant/project/principal` 访问范围。
- 标准/拒绝两种版本化策略解析。
- 请求幂等与冲突检测。
- Budget Envelope 收窄和 `budget_exhausted -> partial`。
- Retrieval Run 状态机与乐观锁。
- Run Event + Transactional Outbox 同事务写入。
- Flyway v1 schema；PostgreSQL 生产配置，H2 PostgreSQL mode 集成测试。
- Provider SPI 和两个确定性 Fake Search Adapter。
- Derived Query 及 Provider Invocation 持久化。
- HTTP(S) URL 规范化、tracking 参数清理、重复候选合并并保留来源。
- 多 Provider Reciprocal Rank Fusion；原始 Provider score 只保留，不参与跨源比较。
- Provider 调用预算、实际消耗、失败/fallback 和 `degraded` 状态。
- 当前仍不调用真实互联网搜索；Fake Adapter 用于验证核心契约与运行语义。

## 本地验证

```powershell
mvn.cmd test
```

运行 API 前准备 PostgreSQL 数据库，并配置：

```text
FIRE_SEARCH_DB_URL
FIRE_SEARCH_DB_USERNAME
FIRE_SEARCH_DB_PASSWORD
FIRE_SEARCH_DEV_API_KEY
```

然后运行：

```powershell
mvn.cmd -pl backend/app-api -am spring-boot:run
```

开发默认 key 为 `dev-fire-search-key`，仅用于本地环境，不得用于生产。

## 下一切片

`SLICE-004 URL Fetch 与 Web Document 闭环`：SSRF/重定向策略、HTTP Fetch Port、正文抽取/片段、对象存储边界和标准失败状态。
