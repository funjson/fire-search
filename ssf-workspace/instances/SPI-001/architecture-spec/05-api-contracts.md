# 05 API Contracts

## 1. 通用约定

- Base path：`/v1`；JSON 使用 `snake_case`；时间使用 RFC 3339 UTC；ID 使用 UUID。
- Header：`Authorization: Bearer <token|api-key>`、`Idempotency-Key`（创建类推荐/部分必填）、`X-Request-Id`。
- 所有成功响应包含 `request_id`；检索响应包含 `run_id`；错误包含稳定 `code`、`message`、`field_errors`、`retryable`、`run_id?`。
- 列表分页使用 cursor：`limit` 默认 50、最大 200，返回 `next_cursor`；排序字段使用 allowlist。
- 频控按 principal/project/operation 配置，超限返回 `429 rate_limited` 和 `Retry-After`。
- `POST` 同一 project+operation+idempotency key+相同 payload 返回同一资源；不同 payload 返回 `409 idempotency_conflict`。

### 1.1 通用状态

`accepted | queued | running | success | partial | degraded | rejected | failed | cancelling | cancelled`。

### 1.2 通用错误

`invalid_request(400)`、`unauthorized(401)`、`forbidden(403)`、`not_found(404)`、`conflict(409)`、`policy_denied(403)`、`capability_unavailable(422)`、`budget_invalid(422)`、`rate_limited(429)`、`provider_unavailable(503)`、`deadline_exceeded(504)`、`internal_error(500)`。

## 2. 核心检索 API

| API ID | 方法与路径 | 权限 | 请求 | 响应 | 关键错误 | 追踪 |
|---|---|---|---|---|---|---|
| API-001 | `POST /v1/search` | `retrieval:execute` | `query`, `query_mode`, optional caller_plan/preferences/budget/policy_ref, `wait_ms` | SearchResponse 或 accepted Run | validation/policy/capability/budget | FEAT-001/003/004；AC-001..004/011..017 |
| API-002 | `POST /v1/search:batch` | `retrieval:execute_batch` | `items[]` max 100、shared defaults | batch job/run refs | item_validation/rate/budget | FEAT-001 |
| API-003 | `POST /v1/fetch` | `content:fetch` | `url`, content preferences/budget/policy_ref, `wait_ms` | WebDocumentResponse 或 accepted | url_blocked/fetch_failed | FEAT-001/005/009；AC-018..021/037 |
| API-004 | `POST /v1/fetch:batch` | `content:fetch_batch` | URLs max 50 | batch run refs | same as fetch | FEAT-005 |
| API-005 | `POST /v1/evidence-retrievals` | `evidence:execute` | `question`, optional caller_plan/query_mode, claims/subproblems, budget, evidence policy, `wait_ms` | EvidenceBundleResponse 或 accepted | policy/budget/capability | FEAT-001/003/006；AC-022..024 |
| API-006 | `GET /v1/evidence-retrievals/{run_id}` | `run:read` | include allowlist | evidence result/status | not_found/expired/forbidden | FEAT-006/007 |
| API-007 | `GET /v1/retrieval-runs/{run_id}` | `run:read` | `include=summary,results,usage` | RunSummary + mode result | expired/restricted | FEAT-001/007/009 |
| API-008 | `POST /v1/retrieval-runs/{run_id}:cancel` | `run:cancel` | optional reason | cancelling/cancelled | terminal_run/conflict | FEAT-001 |

### 2.1 SearchRequest

```json
{
  "query": "Spring Cloud Gateway 大文件上传为什么会 OOM？",
  "query_mode": "caller_planned",
  "caller_plan": {
    "subproblems": [
      {"id": "s1", "goal": "查官方限制和内存模型", "queries": ["Spring Cloud Gateway large upload official"]}
    ]
  },
  "preferences": {
    "languages": ["zh", "en"],
    "freshness": "current",
    "include_domains": ["docs.spring.io", "github.com"]
  },
  "budget": {"max_duration_ms": 8000, "max_provider_calls": 6, "max_cost": {"amount": "0.10", "currency": "USD"}},
  "wait_ms": 3000
}
```

### 2.2 SearchResponse mock

```json
{
  "request_id": "req_...",
  "run_id": "8bd0...",
  "status": "partial",
  "results": [{
    "hit_id": "45ce...",
    "title": "...",
    "url": "https://docs.spring.io/...",
    "snippet": "...",
    "published_at": null,
    "language": "en",
    "rank": 1,
    "source_providers": [{"provider": "search-a", "provider_rank": 2}],
    "ranking_reasons": ["multi_source_match", "official_domain", "semantic_relevance"]
  }],
  "stop_reason": "deadline_reached",
  "degradations": ["reranker_timeout_fallback_to_fusion"],
  "usage": {"provider_calls": 4, "duration_ms": 3012, "cost": {"amount": "0.04", "currency": "USD"}},
  "links": {"run": "/v1/retrieval-runs/8bd0..."}
}
```

### 2.3 EvidenceBundleResponse 核心字段

`question_snapshot`、`caller_plan_snapshot`、`evidence_items[] {evidence_id,target_id,document_id,url,verbatim_excerpt,locator,support_status,relevance,source_quality}`、`coverage[] {target_id,status,source_count,conflict_state,gap_reason}`、`uncovered_items[]`、`status/stop_reason/degradations/usage/run_id`。Web 原文始终标记 `trust="untrusted_web_data"`。

## 3. 独立观测 API

| API ID | 方法与路径 | 权限 | 请求/筛选 | 响应 | 追踪 |
|---|---|---|---|---|---|
| API-010 | `GET /v1/observability/overview` | `observation:read` | time range、project、mode、provider、status、strategy_version | KPI、timeseries、breakdowns、data_coverage | SCR-001/CMP-OBS-001..005、AC-025/027/029 |
| API-011 | `GET /v1/observability/runs` | `observation:read` | cursor filters、sort=`created_at|latency|cost` | redacted run projections | SCR-001/CMP-OBS-006 |
| API-012 | `GET /v1/observability/runs/{run_id}` | `observation:read` | include stage allowlist | Run timeline/query/provider/ranking/content/evidence/usage/policy views | SCR-002、AC-026/028 |
| API-013 | `GET /v1/observability/runs/{run_id}/events` | `observation:read_detail` | stage/type cursor | ordered redacted events | SCR-002 |
| API-014 | `POST /v1/observability/runs/{run_id}:add-evaluation-candidate` | `evaluation:candidate_create` | target dataset/draft label/reason | candidate reference | SCR-001/002→SCR-003、AC-027 |

Overview 返回必须包含 `data_coverage {sample_rate, projected_through, missing_dimensions, redaction_applied}`，缺失数据不得补零。

## 4. 独立评测 API

| API ID | 方法与路径 | 权限 | 请求/响应摘要 | 关键错误 | 追踪 |
|---|---|---|---|---|---|
| API-020 | `GET/POST /v1/evaluation/datasets` | `evaluation:read|dataset_write` | 分页列表 / 创建 Dataset | conflict | SCR-003、FEAT-008 |
| API-021 | `POST /v1/evaluation/datasets/{id}/versions` | `dataset_write` | 从 draft/copy/import 创建 version | schema_invalid | SCR-004 |
| API-022 | `GET /v1/evaluation/dataset-versions/{version_id}` | `evaluation:read` | version coverage/buckets/status | not_found | SCR-004、AC-032/036 |
| API-023 | `POST /v1/evaluation/dataset-versions/{id}/cases:import` | `dataset_write` | NDJSON/CSV object ref 或 items；异步 | import_error/duplicate | SCR-004 |
| API-024 | `GET/POST /v1/evaluation/evaluators` | `evaluation:read|evaluator_write` | versioned evaluator list/create | invalid_rubric | SCR-003 |
| API-025 | `POST /v1/evaluation/experiments` | `experiment_execute` | dataset version、evaluator versions、baseline/candidate snapshots、budget | non_comparable/uncalibrated | SCR-003、AC-030/033/034 |
| API-026 | `GET /v1/evaluation/experiments/{id}` | `evaluation:read` | experiment status/coverage/gate | expired | SCR-005 |
| API-027 | `GET /v1/evaluation/experiments/{id}/comparison` | `evaluation:read` | layer/metric/bucket filters | metrics, deltas, CI, regressions, comparability | SCR-005、AC-031..033 |
| API-028 | `GET /v1/evaluation/experiments/{id}/case-differences` | `evaluation:read` | outcome/bucket/error cursor | paired case/run diffs | SCR-005 |
| API-029 | `POST /v1/evaluation/annotations` | `annotation:write` | target, rubric_version, labels | target_restricted | SCR-004/005、AC-034 |

### 4.1 Experiment create mock

```json
{
  "dataset_version_id": "dsv_...",
  "evaluator_version_ids": ["ev_ndcg_v1", "ev_context_v2", "ev_cost_v1"],
  "variants": [
    {"name": "baseline", "role": "baseline", "strategy_version": "2026-07-a", "provider_set": ["search-a"], "budget_profile": "standard"},
    {"name": "candidate", "role": "candidate", "strategy_version": "2026-07-b", "provider_set": ["search-a", "search-b"], "budget_profile": "standard"}
  ],
  "gate_rule_version_id": "gate_technical_search_v1",
  "run_policy": {"repeat_count": 1, "max_concurrency": 8, "max_cost": {"amount": "100", "currency": "USD"}}
}
```

Comparison 响应按 `EVAL-L1..L4` 分组；每个 metric 返回 baseline/candidate/delta、sample_count、confidence/status、bucket、non_comparable reason。L5 当前返回 `not_applicable`。

## 5. 运维与策略 API（首版受限管理面）

| API ID | 方法与路径 | 权限 | 说明 | 追踪 |
|---|---|---|---|---|
| API-030 | `GET /v1/admin/provider-profiles` | `provider:read` | 只返回能力/健康/版本，不返回 secret | FEAT-002 |
| API-031 | `POST /v1/admin/provider-profiles` | `provider:write` | 创建新版本，config 使用 secret ref | AC-005/008 |
| API-032 | `POST /v1/admin/provider-profiles/{id}:validate` | `provider:test` | sandbox 契约/能力探测 | AC-008 |
| API-033 | `GET /v1/admin/provider-health` | `provider:read` | health window/failure/fallback | FEAT-002/007 |
| API-040 | `GET /v1/admin/policies` | `policy:read` | 版本列表 | FEAT-009 |
| API-041 | `POST /v1/admin/policies` | `policy:write` | 只创建 draft version | AC-037..039 |
| API-042 | `POST /v1/admin/policies/{id}:validate` | `policy:write` | 冲突/外发/域名/保留静态检查 | AC-039 |
| API-043 | `POST /v1/admin/policies/{id}:activate` | `policy:activate` | 原子切换有效版本、审计 | BR-009/022 |

## 6. 缓存与条件请求

- GET 支持 `ETag`/`If-None-Match`；版本资源强 ETag，Run 资源弱 ETag。
- Search 结果缓存只在 policy、project、query fingerprint、preferences、strategy/provider versions、freshness bucket 全部相同时命中；响应标明 cache facts。
- 时间敏感查询默认短 TTL 或禁用；Evidence 不跨项目共享正文/权限。

