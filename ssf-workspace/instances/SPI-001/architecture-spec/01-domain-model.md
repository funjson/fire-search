# 01 Domain Model

## 1. 限界上下文

| context_id | 限界上下文 | 聚合根 | Owner | 关联 MOD / FEAT |
|---|---|---|---|---|
| CTX-ENTRY | Retrieval Entry | RetrievalRun | entry | MOD-001 / FEAT-001 |
| CTX-ORCH | Retrieval Orchestration | RetrievalPlan | orchestration | MOD-002 / FEAT-003 |
| CTX-PROVIDER | Provider Execution | ProviderProfile、ProviderInvocation | provider | MOD-003 / FEAT-002 |
| CTX-RANK | Candidate Quality | CandidateSet | ranking | MOD-004 / FEAT-004 |
| CTX-CONTENT | Web Content | WebDocument | content | MOD-005 / FEAT-005 |
| CTX-EVIDENCE | Evidence | EvidenceBundle | evidence | MOD-006 / FEAT-006 |
| CTX-OBS | Run Observation | ObservationProjection | observation | MOD-007 / FEAT-007 |
| CTX-EVAL | Evaluation | EvaluationDataset、EvaluationExperiment | evaluation | MOD-008 / FEAT-008 |
| CTX-POLICY | Governance | RetrievalPolicy | policy | MOD-009 / FEAT-009 |

## 2. 领域对象映射

| product_obj | 工程对象 | 类型 | 聚合/上下文 | 关键关系 | 关联 FEAT |
|---|---|---|---|---|---|
| OBJ-001 | RetrievalRequestSnapshot | immutable value | RetrievalRun | Run 1:1 请求快照 | FEAT-001 |
| OBJ-002 | RetrievalMode | enum/value | RetrievalRun | quick_search/fetch/evidence_retrieval | FEAT-001 |
| OBJ-003 | CallerQueryPlan | immutable child | RetrievalPlan | 一个计划含多个 caller query | FEAT-003 |
| OBJ-004 | DerivedQuery | entity | RetrievalPlan | 关联 original/caller query 和 round | FEAT-003 |
| OBJ-005 | ProviderProfile | aggregate root | CTX-PROVIDER | 版本化 capability/policy labels | FEAT-002 |
| OBJ-006 | ProviderInvocation | entity | RetrievalRun | 每次尝试独立记录 | FEAT-002、FEAT-007 |
| OBJ-007 | SearchHit | entity/value | CandidateSet | canonical URL 去重后可含多个来源 | FEAT-004 |
| OBJ-008 | WebDocument | aggregate root | CTX-CONTENT | 可引用 object payload 和 chunks | FEAT-005 |
| OBJ-009 | EvidenceItem | entity | EvidenceBundle | 必须引用 document/chunk/locator | FEAT-006 |
| OBJ-010 | CoverageEvaluation | value/entity | EvidenceBundle | 按 subproblem/claim 记录状态 | FEAT-006 |
| OBJ-011 | RetrievalRun | aggregate root | CTX-ENTRY | 所有运行事实的关联根 | FEAT-001、FEAT-007 |
| OBJ-012 | BudgetEnvelope | immutable value | RetrievalRun | 初始上限与 consumed 分开 | FEAT-003、FEAT-007 |
| OBJ-013 | RetrievalPolicy | aggregate root/version | CTX-POLICY | 生效版本快照绑定 Run | FEAT-009 |
| OBJ-014 | EvaluationCase | entity/version | EvaluationDataset | Case 只能通过新 Dataset version 变更 | FEAT-008 |
| OBJ-015 | EvaluationRun | entity | EvaluationExperiment | baseline/candidate 每 Case 可多次尝试 | FEAT-008 |
| OBJ-016 | EvaluationResult | entity/value | EvaluationExperiment | metric/bucket/difference/gate | FEAT-008 |
| OBJ-017 | EvaluatorDefinition | aggregate root/version | CTX-EVAL | 绑定算法/模型/prompt/rubric 版本 | FEAT-008 |
| OBJ-018 | EvaluationAnnotation | entity | CTX-EVAL | 标注对象、作者、一致性状态 | FEAT-008 |

## 3. 核心生命周期

### 3.1 Retrieval Run

```mermaid
stateDiagram-v2
  [*] --> accepted
  accepted --> queued
  accepted --> running
  queued --> running
  running --> success
  running --> partial
  running --> degraded
  running --> rejected
  running --> failed
  running --> cancelling
  cancelling --> cancelled
  queued --> cancelled
  success --> [*]
  partial --> [*]
  degraded --> [*]
  rejected --> [*]
  failed --> [*]
  cancelled --> [*]
```

`rejected` 通常在外部调用前产生；`partial` 表示部分目标未完成；`degraded` 表示结果可用但走了 fallback/软约束降级，两者可同时由 reason codes 细化，但终态只取一个主状态。

### 3.2 Evaluation Dataset 与 Experiment

- Dataset：`draft -> frozen -> archived`。Frozen version 不可改；修改产生新 version。
- Evaluator：`draft -> calibrated -> active -> retired`。未校准 Judge 不可用于 blocking gate。
- Experiment：`draft -> queued -> running -> partial|completed|failed|cancelled`。
- Gate：`pass|warning|fail|insufficient_evidence|non_comparable`。

## 4. 业务不变量

| invariant_id | 不变量 | 追踪 |
|---|---|---|
| INV-001 | RetrievalRequestSnapshot、CallerQueryPlan 创建后不可原地修改 | BR-005、AC-014 |
| INV-002 | DerivedQuery 必须有 parent 和 rewrite purpose；exact 模式只能产生原查询等价表达 | BR-001、AC-011、AC-012 |
| INV-003 | ProviderInvocation 每次尝试一条；fallback 通过 parent invocation/attempt sequence 表达 | BR-004、AC-007 |
| INV-004 | EvidenceItem 必须引用未过期且可定位的 WebDocument chunk/locator | BR-002、AC-022 |
| INV-005 | Run 终态不可回退；补跑必须创建新 Run 或 EvaluationRun attempt | BR-010 |
| INV-006 | Budget consumed 只能增加；剩余不足时不得创建新外部调用 | BR-008、AC-004、AC-013 |
| INV-007 | 有效策略是平台、项目、请求三层交集；显式禁止优先 | BR-009、BR-022、AC-037 |
| INV-008 | Experiment 的 Dataset/Evaluator/strategy/provider snapshot 创建后冻结 | BR-010、AC-030 |
| INV-009 | ObservationProjection 是可重建读模型，不是 Run 事实源 | FEAT-007、AC-029 |
| INV-010 | Eval 与 Observation 不共享可变工作流，仅通过不可变 ID 引用 | BR-012、AC-031 |

## 5. 领域事件

`RetrievalRunAccepted`、`PolicyEvaluated`、`DerivedQueryCreated`、`ProviderInvocationStarted/Finished`、`CandidateSetFused`、`DocumentFetched/FetchFailed`、`EvidenceBundleUpdated`、`BudgetConsumed`、`RetrievalRunCompleted`、`EvaluationExperimentStarted/CaseCompleted/Completed`、`ObservationProjectionUpdated`。

