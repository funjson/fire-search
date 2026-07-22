# 12 Test and Acceptance Map

## 1. 测试分层

| level | 范围 | 必测 |
|---|---|---|
| unit | 状态机、策略合并、预算、rewrite、URL canonicalization、RRF、coverage、metrics/gate | 纯领域，无网络/DB |
| integration | PostgreSQL、outbox/inbox、Redis lease、object store、projection、migration | Testcontainers/等价隔离环境 |
| contract | OpenAPI request/response/error；Provider SPI fixtures；event schema | consumer/provider contract |
| e2e | Search/Fetch/Evidence、Observation、Evaluation 后端闭环 | fake providers + deterministic clock |
| security | authz、tenant isolation、SSRF、secret/log redaction、retention/export | negative tests |
| performance | quick search latency、worker concurrency、projection lag、experiment throughput | 以真实基线校准阈值 |
| visual/a11y | SCR-001..005 | 当前 blocked，prototype-input ready 后执行 |

## 2. AC 到测试映射

| AC | 测试 ID | 类型 | 验证点 | 关联 API/DATA/SLICE |
|---|---|---|---|---|
| AC-001 | T-001 | e2e/contract | 三模式返回统一状态/run/result | API-001/003/005；DATA-010；S1/S2/S4/S5 |
| AC-002 | T-002 | contract | mode/input 校验失败无外调 | API-001/003/005；S1 |
| AC-003 | T-003 | security | policy deny 不 fallback | DATA-004/015；S1/S3 |
| AC-004 | T-004 | unit/e2e | budget exhausted 保留部分事实 | DATA-014；S1/S3/S5 |
| AC-005 | T-005 | unit/contract | capability 匹配 | DATA-005；PORT-SEARCH；S2 |
| AC-006 | T-006 | e2e | 无匹配不静默放宽 | API-001；S2 |
| AC-007 | T-007 | fault injection | timeout fallback chain/degraded | DATA-015；S3 |
| AC-008 | T-008 | provider contract | schema drift 隔离 | API-032；S2 |
| AC-009 | T-009 | e2e | original/caller/derived trace | DATA-011..013；S2/S5 |
| AC-010 | T-010 | unit | caller_planned 语义保持 | DATA-012/013；S2 |
| AC-011 | T-011 | unit/eval | auto rewrite 有 purpose/contribution | DATA-013；S2/S7 |
| AC-012 | T-012 | unit | exact 不扩展 | DATA-013；S2 |
| AC-013 | T-013 | unit/e2e | 多源融合不混 raw score | DATA-016/017；S3 |
| AC-014 | T-014 | unit | canonical dedupe 保留 sources | DATA-016/017；S2/S3 |
| AC-015 | T-015 | contract | Search Hit 标准语义 | API-001；DATA-016；S2 |
| AC-016 | T-016 | fault/e2e | rerank 变化及 fallback 可解释 | S3；PORT-RERANK |
| AC-017 | T-017 | unit/e2e | 选中 URL 受预算/质量约束 | DATA-016；S3/S4 |
| AC-018 | T-018 | security | URL/redirect/domain/SSRF | API-003；DATA-018；S4 |
| AC-019 | T-019 | security | Web 非可信、安全标签 | DATA-018；S4 |
| AC-020 | T-020 | fault | fetch attempts/failure/fallback | DATA-018；S4 |
| AC-021 | T-021 | e2e | chunk locator 可定位或明确受限 | DATA-019；S4 |
| AC-022 | T-022 | e2e | Evidence 引用原文 | DATA-020；API-005；S5 |
| AC-023 | T-023 | unit/e2e | support/conflict 状态 | DATA-020/021；S5 |
| AC-024 | T-024 | e2e | Coverage gap、补搜、停止 | DATA-021/014；S5 |
| AC-025 | T-025 | API/e2e | overview/list 同一筛选范围 | API-010/011；DATA-030/031；S6 |
| AC-026 | T-026 | API/e2e | Run timeline/stages/usage 一致 | API-012/013；S6 |
| AC-027 | T-027 | fault/API | partial/degraded/missing 透明 | DATA-030；S6 |
| AC-028 | T-028 | trace | stage 到 provider/doc/evidence 关联 | DATA-022/030；S6 |
| AC-029 | T-029 | replay/security | projection replay、采样/脱敏/过期 | DATA-030..032；S6 |
| AC-030 | T-030 | e2e | 同 Dataset 成对 baseline/candidate | DATA-041..048；API-025；S7 |
| AC-031 | T-031 | API | L1-L4 + bucket comparison/downlink | API-027/028；S7 |
| AC-032 | T-032 | unit/e2e | 小样本/缺标注为 insufficient | DATA-041/051；S7 |
| AC-033 | T-033 | unit/e2e | 条件不同为 non_comparable | DATA-046..048；S7 |
| AC-034 | T-034 | unit/security | uncalibrated Judge 非唯一门禁 | DATA-044/049/051；S7/S8 |
| AC-035 | T-035 | queue/e2e | 部分实验覆盖透明、仅续跑缺失 | DATA-047；JOB-006；S7 |
| AC-036 | T-036 | time/e2e | stale reference 隔离 | DATA-042/043；S7 |
| AC-037 | T-037 | security | deny 优先且不可 fallback 绕过 | DATA-004；S1..S5 |
| AC-038 | T-038 | security | policy missing fail closed | S1 |
| AC-039 | T-039 | unit/security | policy conflict 更严格/拒绝 | API-042；S1 |
| AC-040 | T-040 | authorization/e2e | 页面/API/导出同一字段权限 | API-010..029；S6/S8 |

## 3. 关键异常矩阵

必须组合测试：Provider timeout/rate-limit/contract error；所有 Provider fail；rerank unavailable；fetch blocked/oversized/dynamic failure；deadline/budget exhaustion；duplicate events；projection lag/rebuild；Dataset stale/leak/low coverage；Judge uncalibrated；experiment partial；policy conflict；object expired；跨项目直接 ID。

## 4. API Contract Tests

- 从 `05-api-contracts.md` 生成 OpenAPI 后做 breaking-change diff。
- 每个 endpoint 验证 auth、scope、validation、idempotency、错误 envelope、cursor、ETag（适用时）。
- 核心响应 snapshot 不得包含 provider SDK 字段、secret、raw prompt、未授权 query/body。

## 5. 前端测试门禁

当前只准备 API mocks 和 E2E 数据场景。visual/component/UI E2E 在 prototype-input ready 且对齐检查通过前标记 `blocked`，不得伪报 pass。

