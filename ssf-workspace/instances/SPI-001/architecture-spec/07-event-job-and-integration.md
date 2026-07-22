# 07 Events, Jobs and Integrations

## 1. 异步任务

| JOB ID | 任务 | 输入 | 幂等键 | 重试/补偿 | 追踪 |
|---|---|---|---|---|---|
| JOB-001 | Retrieval execution | run_id | run_id + plan_version | worker lease；仅重试未提交阶段；外调 attempt 独立 | FEAT-001/003 |
| JOB-002 | Fetch document | run_id + url_hash + fetch_profile | 同左 | 按 adapter/error class 有界重试；失败形成文档状态 | FEAT-005 |
| JOB-003 | Observation projection | run_event_id | event_id | 至少一次；upsert + checkpoint；可全量重建 | FEAT-007 |
| JOB-004 | Metric bucket rollup | project + bucket + watermark | 同左 | 迟到事件重算窗口 | SCR-001 |
| JOB-005 | Evaluation experiment | experiment_id | experiment_id | 调度 Case/Variant jobs，预算共享 | FEAT-008 |
| JOB-006 | Evaluation case run | experiment/case/variant/repeat | 唯一键 | 只补跑 missing/failed retryable | AC-030/035 |
| JOB-007 | Evaluator execution | eval_run + evaluator version | 唯一键 | deterministic 可重试；Judge 受预算/版本约束 | BR-011 |
| JOB-008 | Retention cleanup | policy/version/time bucket | schedule key | tombstone→object delete→metadata expire；审计 | FEAT-009 |
| JOB-009 | Provider contract probe | provider version | provider+version+probe | sandbox only；不带用户查询 | AC-008 |

## 2. 领域事件合同

事件 envelope：`event_id`、`event_type`、`schema_version`、`aggregate_type/id/version`、`tenant_id/project_id`、`occurred_at`、`trace_id/span_id`、`payload_redacted`。

| Event | 生产者 | 消费者 | 关键 payload |
|---|---|---|---|
| RetrievalRunAccepted/Started/Completed | Entry/Orch | Projection、Eval online sampler | run/status/mode/versions/stop reason |
| PolicyEvaluated | Policy | Run fact、Audit | policy_version/decision/reason codes |
| DerivedQueryCreated | Orchestration | Run detail/Eval L3 | parent/rewrite type/purpose/fingerprint |
| ProviderInvocationFinished | Provider | Ranking/Projection | provider version/status/rank count/usage/error |
| CandidateSetFused | Ranking | Content/Projection | algorithm version/count/diversity |
| DocumentFetched/FetchFailed | Content | Evidence/Projection | status/type/hash/locator/security labels |
| EvidenceBundleUpdated | Evidence | Orchestration/Projection | coverage/gaps/conflict/version |
| EvaluationCaseCompleted | Eval worker | Eval aggregate | variant/run/evaluator statuses |
| ExperimentCompleted | Eval | Gate/Notification future | coverage/comparability/gate |

## 3. Queue 与交付语义

- 采用 at-least-once；业务幂等而非依赖 exactly-once。
- Outbox dispatcher 只发布已提交事件；消费者 inbox/event_id 去重。
- 消息不放正文和 secret，只放 ID、版本和脱敏摘要。
- dead-letter 进入运营告警；修复后显式 replay，不自动无限重试。
- 每个 job 有 absolute deadline 和 budget context，排队时间计入运行延迟。

## 4. Provider 集成

Adapter 必须实现 capability descriptor、command/result mapper、error classifier、usage mapper、contract test fixture 和 redaction hook。SDK 升级先跑录制 fixture/沙箱契约测试；schema drift 标准化为 `provider_contract_error`。

首批 Provider 名称尚未确认，架构不把任何供应商字段放入公共 API。建议能力组合：通用 Search、自托管 Search、静态 HTTP Fetch、动态页面 Fetch fallback、一个 Rerank；具体选择通过初始 Dataset 基准确定。

## 5. OpenTelemetry 集成

- Trace root 与 `retrieval_run.id`/`evaluation_experiment.id` 关联；每次 provider/fetch/rerank/evaluator 调用一个 span。
- Metrics：request status、stage latency、provider error/fallback、budget/cost、fetch success、evidence coverage、experiment throughput。
- Logs 仅结构化 reason/error，默认不含 query/body。
- OTel exporter failure 不阻塞业务；产品观测页面查询自身 projection，而非绑定特定 OTel 后端。

## 6. 定时任务

- Provider probe：低频、无真实用户查询。
- Observation rollup/late event repair：每分钟/小时，具体周期配置化。
- Dataset stale reference scan：按时间敏感 Case 的 `valid_to/reference_snapshot_at`。
- Retention cleanup：按 policy，先可见性过期，再物理清理对象。
- Evaluator drift/calibration reminder：只产生任务，不自动批准评估器。

## 7. 通知

首版不建设用户通知产品能力。严重 queue/projection/provider 健康问题通过现有运维告警集成；Experiment 完成由页面轮询状态，未来 Webhook/notification 必须另做产品变更评审。

