# 10 Backend Task Handoff

## 1. 角色与当前许可

你是 SPI-001 后端研发 AI。当前架构为 `needs_human_review`；在用户确认 HR-ARCH-001..005 或明确允许按默认假设实现前，不开始正式代码修改。获得许可后按 `09-implementation-slices.md` 从 SLICE-001 推进。

## 2. 必读文件

1. `manifest.md`
2. `architecture-spec/00-architecture-brief.md`
3. `architecture-spec/14-architecture-review-checklist.md`
4. `architecture-spec/01-domain-model.md`
5. `architecture-spec/03-service-module-design.md`
6. `architecture-spec/04-data-model.md`
7. `architecture-spec/05-api-contracts.md`
8. `architecture-spec/06-auth-permission-policy.md`
9. `architecture-spec/07-event-job-and-integration.md`
10. `architecture-spec/09-implementation-slices.md`
11. `architecture-spec/12-test-and-acceptance-map.md`

## 3. 建议工程与模块

若无现有工程，按 ADEC-003 创建 Java/Maven 多模块最小工程；若已有工程，先读取现有包名、构建、数据库迁移和错误规范，不强行重构。领域模块不得依赖 provider SDK、Spring controller 或数据库实现。

每个模块建议分 `domain / application / ports / adapters`；公共对象只放 ID、money、time、error envelope 等真正稳定类型，避免 common 巨石。

## 4. 实现顺序

1. SLICE-001：migration、Run aggregate、policy、idempotency、outbox、fake executor、contract tests。
2. SLICE-002：Provider SPI、fake/首个 Search Adapter、query mode、canonicalization、API-001。
3. SLICE-003：multi-provider/fallback/RRF/rerank port/budget。
4. SLICE-004：safe fetch/extract/chunk/object store。
5. SLICE-005：Evidence/Coverage loop。
6. SLICE-006：Observation projection/query APIs。
7. SLICE-007：Evaluation dataset/evaluator/experiment/gate。
8. SLICE-008：线上候选回流与审计。

每个切片必须保持应用可启动、migration 可回滚（或有 forward fix）、OpenAPI 可生成、测试通过。

## 5. Mock 与 Stub

- 先实现 `FakeSearchProvider`、`FakeFetchProvider`、`NoopReranker`、`DeterministicQueryRewriter`、`DeterministicEvaluator`。
- fixture 必须覆盖 success/empty/timeout/rate-limit/contract-error/partial。
- Mock 只能在 adapter/test profile；领域服务不能按 provider name 写分支。
- 真实 Provider 凭据从 secret ref 注入；测试日志不得出现 key/header/body。

## 6. 数据迁移顺序

`identity/policy → provider profile → retrieval run/request/plan/budget → invocation/hit → document/chunk → evidence/coverage → events/outbox → observation projection → evaluation`。

所有表包含审计时间；租户表包含 project/tenant scope；高频时间表考虑分区。不要先创建未被当前切片使用的全部表。

## 7. API 实现要求

- 以 `05-api-contracts.md` 为事实源，并生成/校验 OpenAPI；公共响应禁止出现 SDK 原始对象。
- Controller 只做 transport/auth/validation；应用服务编排事务；adapter 映射外部错误。
- 所有 create command 支持幂等；所有外调携带 absolute deadline、budget reservation、run/trace IDs。
- 状态和 reason code 不能通过异常文本推断。

## 8. 验收与每轮报告

每轮输出：选择的 SLICE、修改文件、migration、API/AC 追踪、验证命令、测试结果、未确认假设和剩余风险。至少运行 unit、DB integration、API contract；Provider Adapter 运行 fixture contract；涉及队列时运行 duplicate/replay tests。

## 9. 禁止事项

- 不新增最终答案、通用索引、自动发布、SDK/MCP、前端或未批准管理能力。
- 不修改 product-spec 产品事实。
- 不把查询/正文/secret 写日志或 OTel attributes。
- 不绕过 Policy 直接 fallback；不跨 Provider 直接比较 raw score。
- 不把 Observation projection 当 Run 事实源；不把 LLM Judge 当唯一门禁。

