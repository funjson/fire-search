# 04 Data Model

## 1. 存储分工

| store_id | 存储 | 用途 | 非用途 |
|---|---|---|---|
| STORE-001 | PostgreSQL | 权限、策略、Run、Provider、Dataset、Experiment、版本事实和 Outbox | 大规模正文 blob、长期高基数 trace |
| STORE-002 | S3-compatible object storage | 可选正文、原始响应、评测快照和导出文件 | 权限事实、可变事务状态 |
| STORE-003 | Redis | 队列、deadline/budget reservation、短期缓存、分布式锁 | 长期事实源 |
| STORE-004 | Observation projection tables | 观测页面热查询、时间桶聚合 | Run 原始事实源 |

## 2. 身份与治理表

| DATA ID / 表 | 关键字段（类型建议） | 约束与索引 | 生命周期/隐私 | 追踪 |
|---|---|---|---|---|
| DATA-001 `tenant` | `id uuid`, `name varchar`, `status`, timestamps | PK id；name 可不唯一 | 软删除；租户隔离根 | FEAT-009 |
| DATA-002 `project` | `id uuid`, `tenant_id`, `name`, `environment`, `status` | FK tenant；UNQ `(tenant_id,name,environment)` | 软删除 | FEAT-009 |
| DATA-003 `api_principal` | `id uuid`, `project_id`, `type`, `display_name`, `role_set jsonb`, `status` | IDX project/status | 不保存 secret 明文 | FEAT-001、009 |
| DATA-004 `retrieval_policy_version` | `id uuid`, `project_id nullable`, `version int`, `scope`, `rules jsonb`, `content_hash`, `status`, `valid_from/to` | UNQ `(project_id,version)`；IDX status/valid | 只追加；Run 引用快照 | BR-009、AC-037..040 |
| DATA-005 `provider_profile_version` | `id uuid`, `provider_key`, `version`, `type`, `capabilities jsonb`, `governance_labels jsonb`, `config_ref`, `status` | UNQ `(provider_key,version)`；不含凭据 | 只追加；config_ref 指向 secret/config | FEAT-002 |

## 3. Retrieval 主链路表

| DATA ID / 表 | 关键字段（类型建议） | 约束与索引 | 生命周期/隐私 | 追踪 |
|---|---|---|---|---|
| DATA-010 `retrieval_run` | `id uuid`, `tenant_id`, `project_id`, `principal_id`, `operation`, `mode`, `status`, `policy_version_id`, `strategy_version`, `idempotency_key`, `deadline_at`, `stop_reason`, `version int`, timestamps | UNQ `(project_id,operation,idempotency_key)` where key not null；IDX `(project_id,created_at desc)`, status | 热元数据默认 30 天；敏感摘要脱敏 | OBJ-011、FEAT-001/007 |
| DATA-011 `retrieval_request_snapshot` | `run_id`, `query_ciphertext nullable`, `query_fingerprint`, `url`, `caller_plan jsonb`, `request_preferences jsonb`, `budget_limits jsonb` | PK/FK run；不可 update | 原文可不保存或加密；fingerprint 用于去重不可逆 | OBJ-001..003、BR-005 |
| DATA-012 `retrieval_plan` | `id uuid`, `run_id`, `query_mode`, `round_limit`, `plan_snapshot jsonb`, `status` | UNQ run_id | Run TTL；不可覆盖 caller inputs | FEAT-003 |
| DATA-013 `derived_query` | `id uuid`, `plan_id`, `parent_type/id`, `round_no`, `text_ciphertext`, `text_fingerprint`, `language`, `rewrite_type`, `purpose`, `target_provider_type`, `created_by`, `ordinal` | IDX `(plan_id,round_no,ordinal)` | 默认脱敏展示 | OBJ-004、AC-011..014 |
| DATA-014 `budget_ledger` | `id uuid`, `run_id`, `dimension`, `reserved decimal`, `consumed decimal`, `unit`, `source_type/id`, timestamps | IDX run/dimension；consumed >=0 | 与 Run 同期 | OBJ-012、BR-008 |
| DATA-015 `provider_invocation` | `id uuid`, `run_id`, `derived_query_id nullable`, `provider_profile_version_id`, `parent_invocation_id nullable`, `attempt_no`, `operation`, `status`, `started_at`, `ended_at`, `usage jsonb`, `error_class/code`, `raw_object_ref nullable` | IDX run/time、provider/status；UNQ `(run_id,provider,operation,attempt_no,derived_query_id)` | raw response 短 TTL；凭据禁止记录 | OBJ-006、AC-005..008 |
| DATA-016 `search_hit` | `id uuid`, `run_id`, `candidate_set_id`, `canonical_url`, `url_hash`, `title`, `snippet`, `published_at`, `language`, `fusion_rank`, `rerank_score nullable`, `quality_signals jsonb` | IDX run/rank；UNQ `(candidate_set_id,url_hash)` | snippet 按内容策略 | OBJ-007、FEAT-004 |
| DATA-017 `search_hit_source` | `hit_id`, `invocation_id`, `provider_rank`, `provider_score_raw`, `provider_metadata jsonb` | PK `(hit_id,invocation_id)` | 原始 score 仅来源内解释 | BR-003、AC-015 |
| DATA-018 `web_document` | `id uuid`, `run_id`, `canonical_url`, `url_hash`, `fetch_status`, `http_status`, `content_type`, `language`, `published_at`, `fetched_at`, `extractor_version`, `content_hash`, `object_ref nullable`, `security_labels jsonb`, `failure_code` | IDX run/status、url_hash/fetched_at | 正文默认不入 DB；object TTL/加密 | OBJ-008、AC-018..021 |
| DATA-019 `document_chunk` | `id uuid`, `document_id`, `ordinal`, `locator jsonb`, `text_object_ref or text_ciphertext`, `text_hash`, `token_count` | UNQ `(document_id,ordinal)`；IDX document | 与正文同 TTL；locator 保留 | FEAT-005 |
| DATA-020 `evidence_item` | `id uuid`, `run_id`, `document_id`, `chunk_id`, `support_target_id`, `quote_start/end`, `verbatim_hash`, `relevance_score`, `support_status`, `source_quality`, `locator jsonb` | IDX run/target、document | 引用文本遵循正文权限 | OBJ-009、AC-022..024 |
| DATA-021 `coverage_evaluation` | `id uuid`, `run_id`, `target_id`, `status`, `source_count`, `conflict_state`, `gap_reason`, `next_query_hint`, `evaluator_version` | UNQ `(run_id,target_id,evaluator_version)` | 与 Run 同期 | OBJ-010、FEAT-006 |
| DATA-022 `run_event` | `id uuid`, `run_id`, `sequence bigint`, `event_type`, `stage`, `status`, `occurred_at`, `duration_ms`, `payload_redacted jsonb`, `trace_id`, `span_id` | UNQ `(run_id,sequence)`；IDX occurred/type | payload 已脱敏；事实只追加 | FEAT-007、AC-025..029 |
| DATA-023 `outbox_event` | `id uuid`, `aggregate_type/id`, `event_type`, `payload jsonb`, `created_at`, `published_at`, `attempts` | IDX unpublished | 发布后按运维策略清理 | ADEC-005 |

## 4. 独立观测读模型

| DATA ID / 表 | 关键字段 | 索引/刷新 | 追踪 |
|---|---|---|---|
| DATA-030 `obs_run_projection` | run_id, project_id, operation, mode, status, provider_set, latency_ms, first_result_ms, hit/doc/evidence counts, fallback_count, error_class, cost_amount, token_count, stop_reason, trace_id, sampling/data_coverage flags, created_at | IDX project/time/status/provider/error；事件增量更新，可重建 | SCR-001/002、AC-025..029 |
| DATA-031 `obs_metric_bucket` | project_id, bucket_start, bucket_size, dimensions jsonb/hash, counters jsonb, histograms jsonb, coverage jsonb | UNQ project/bucket/dimension hash；分钟/小时聚合 | SCR-001 |
| DATA-032 `obs_projection_checkpoint` | consumer, partition, last_event_id/sequence, updated_at | consumer 唯一 | 投影恢复 | AC-029 |

## 5. 独立评测域表

| DATA ID / 表 | 关键字段 | 约束/索引 | 生命周期 | 追踪 |
|---|---|---|---|---|
| DATA-040 `evaluation_dataset` | id, project_id, name, description, status | UNQ project/name | 软删除 | OBJ-014 |
| DATA-041 `evaluation_dataset_version` | id, dataset_id, version, schema_version, bucket_summary, annotation_coverage, valid_time_policy, content_hash, status | UNQ dataset/version；frozen 不可变 | 永久或归档 | AC-030/032/036 |
| DATA-042 `evaluation_case` | id, dataset_version_id, external_key, query/task ciphertext, caller_plan, language, intent, freshness_class, difficulty, source_type, valid_from/to, reference_snapshot_at, metadata | UNQ `(dataset_version_id,external_key)`；分桶索引 | 版本内不可变 | OBJ-014、BR-020/025 |
| DATA-043 `evaluation_reference` | id, case_id, kind(qrel/source/evidence/claim), target_url/hash, relevance_grade, object_ref, locator, valid_at | IDX case/kind | 随 Dataset version 冻结 | EVAL-L1/L2 |
| DATA-044 `evaluator_definition_version` | id, evaluator_key, version, layer, method, config/rubric, model, prompt_hash, calibration_status/stats, input_requirements, thresholds | UNQ key/version | 只追加 | OBJ-017、BR-011/019 |
| DATA-045 `evaluation_experiment` | id, project_id, dataset_version_id, evaluator_set_hash, baseline_variant_id, status, budget, coverage, gate_status, created_by, timestamps | IDX project/time/status | 长期保存决策事实 | OBJ-015/016 |
| DATA-046 `evaluation_variant` | id, experiment_id, name, role(baseline/candidate), strategy_snapshot, provider_snapshot, reranker/fetch/evidence versions, budget | UNQ experiment/name | 实验内不可变 | BR-010、AC-033 |
| DATA-047 `evaluation_run` | id, experiment_id, case_id, variant_id, repeat_no, retrieval_run_id, status, comparability_flags, error | UNQ experiment/case/variant/repeat | 支持续跑 | AC-030/033/035 |
| DATA-048 `evaluation_metric_result` | id, experiment_id, eval_run_id nullable, evaluator_version_id, layer, metric, bucket_dimensions, value, sample_count, confidence, status, explanation_ref | IDX experiment/layer/metric/bucket | 不原地覆盖 | OBJ-016、BR-019..021 |
| DATA-049 `evaluation_annotation` | id, project_id, target_type/id, rubric_version, labels jsonb, annotator_id, consistency_status, created_at | IDX target/annotator | 审计保留 | OBJ-018、BR-011 |
| DATA-050 `evaluation_gate_rule_version` | id, project_id, name, version, rules jsonb, status | UNQ project/name/version | 只追加 | BR-021 |
| DATA-051 `evaluation_gate_decision` | id, experiment_id, rule_version_id, status, triggered_rules, insufficient/non_comparable reasons, decided_at | UNQ experiment/rule | 长期审计 | AC-032..034 |

## 6. 索引、分区与迁移

- `retrieval_run`、`run_event`、`provider_invocation`、`obs_run_projection` 按月/周时间分区；首版数据量低时可先普通表但 DDL 保留分区键。
- 所有租户数据主查询索引以 `project_id` 开头，避免跨租户全表扫描。
- JSONB 只存扩展/版本快照；高频筛选字段必须独立列。
- 数据迁移顺序：身份/策略 → Provider → Run → 主链路子表 → Outbox → 观测投影 → 评测域。
- 删除 Project 时先进入 retention workflow，不级联立即删除审计/计费事实。

