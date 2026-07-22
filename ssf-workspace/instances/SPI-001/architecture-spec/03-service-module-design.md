# 03 Service and Module Design

## 1. 代码库建议

```text
backend/
  app-api/                 # REST controllers, auth, idempotency
  app-worker-retrieval/    # retrieval job runner
  app-worker-evaluation/   # experiment runner
  app-worker-projection/   # observation/eval projections
  module-entry/
  module-policy/
  module-orchestration/
  module-provider/
  module-ranking/
  module-content/
  module-evidence/
  module-observation/
  module-evaluation/
  infrastructure-persistence/
  infrastructure-queue/
  infrastructure-telemetry/
  provider-spi/
  provider-adapters/
```

模块之间通过应用服务接口和领域事件协作；禁止跨模块直接访问 repository/table。

## 2. 模块合同

| service_id | 模块 | 职责 | 输入 | 输出 | 依赖 | 拥有实体 | API |
|---|---|---|---|---|---|---|---|
| SVC-001 | Entry | 校验、幂等、Run 创建、同步/异步封装 | API commands | accepted/final response | Policy、Orchestrator | RetrievalRun | API-001..008 |
| SVC-002 | Policy | 合并平台/项目/请求策略，授权和脱敏 | identity + request | EffectivePolicy/Decision | policy repo | RetrievalPolicy | API-040..043（管理面草案） |
| SVC-003 | Orchestration | Query mode、Derived Query、round、预算/停止 | immutable request/coverage | RetrievalPlan/commands | Provider、Evidence | RetrievalPlan | internal |
| SVC-004 | Provider | capability routing、adapter execution、fallback | provider intent | Invocation + raw result | adapters/secrets | ProviderProfile/Invocation | API-030..033（运维） |
| SVC-005 | Ranking | normalize、canonicalize、dedupe、RRF、rerank | provider hits | CandidateSet | rerank port | CandidateSet/SearchHit | internal |
| SVC-006 | Content | URL guard、fetch fallback、extract/chunk | selected URL | WebDocument/status | fetch adapters/object store | WebDocument | API-003/004 |
| SVC-007 | Evidence | evidence selection、locator、coverage/conflict | docs + question plan | EvidenceBundle | optional evaluator port | EvidenceBundle | API-005/006 |
| SVC-008 | Observation | Run event ingest、projection、aggregate/query | outbox events | overview/run detail | projection store/OTel | ObservationProjection | API-010..014 |
| SVC-009 | Evaluation | Dataset、Evaluator、Experiment、paired run、gate | eval commands | results/comparison | Retrieval Engine | Eval aggregates | API-020..029 |

## 3. 核心调用关系

```mermaid
sequenceDiagram
  participant C as Client
  participant E as Entry
  participant P as Policy
  participant O as Orchestrator
  participant V as Provider
  participant R as Ranking
  participant D as Content
  participant X as Evidence
  participant F as Run Fact/Outbox

  C->>E: Search/Fetch/Evidence command
  E->>P: authorize + effective policy
  P-->>E: allow/restrict/reject
  E->>F: create Run + request snapshot
  E->>O: execute(runId)
  O->>V: derived queries + provider intent
  V-->>R: hits + invocation facts
  R-->>O: candidate set
  opt fetch/evidence mode
    O->>D: selected URLs
    D-->>X: documents/chunks
    X-->>O: evidence + coverage gaps
    O->>O: continue only if gap and budget permit
  end
  O->>F: terminal state + outbox
  E-->>C: result or accepted run reference
```

## 4. Provider SPI

| port_id | Port | 最小合同 | Adapter 示例 |
|---|---|---|---|
| PORT-SEARCH | SearchProvider | capabilities(); search(SearchCommand) -> ProviderSearchResult | Brave/Tavily/SearXNG 等未来适配器 |
| PORT-FETCH | ContentFetcher | capabilities(); fetch(FetchCommand) -> FetchResult | HTTP/Reader/Browser |
| PORT-RERANK | RerankProvider | rerank(query, candidates, limit) -> ranked IDs/scores | local cross-encoder/remote API |
| PORT-QUERY | QueryRewriteProvider | rewrite(immutable goal, constraints) -> derived queries | deterministic/LLM adapter |
| PORT-EVALUATOR | SemanticEvaluator | score(versioned rubric, inputs) -> score+reason | LLM Judge adapter |

每个调用必须携带 `run_id`、`attempt_id`、deadline、budget reservation、policy snapshot id；Adapter 只返回标准 result/error，不抛出供应商异常到领域层。

## 5. 错误与降级

| error_class | 可重试 | 主链路行为 | 状态 |
|---|---|---|---|
| validation/policy | 否 | 不产生外部调用 | rejected |
| provider_timeout/rate_limit/5xx | 有界重试或 fallback | 保留完整 invocation chain | degraded/partial/failed |
| provider_contract_error | 否（当前响应） | 隔离结果并触发 adapter 告警 | degraded/failed |
| fetch_blocked/unsupported | 否 | 保留 Search Hit，Evidence 标未覆盖 | partial |
| rerank_unavailable | 可 fallback | 使用融合排名 | degraded |
| budget_exhausted/deadline | 否 | 停止新调用并返回已有事实 | partial/degraded |
| projection/OTel failure | 异步补偿 | 不影响 Run 事实提交 | 主状态不变，运营告警 |

## 6. 一致性与并发

- Run 聚合使用乐观锁；终态更新以 `(run_id, version)` CAS。
- 幂等请求用 `(project_id, idempotency_key, operation)` 唯一约束。
- 外部调用先做 budget reservation，完成后结算，超时释放。
- 领域事实与 outbox 同事务；Projection 至少一次消费并按 `event_id` 幂等。
- Experiment Case 使用 `(experiment_id, case_id, variant, repeat_no)` 唯一键，支持续跑缺失项。

