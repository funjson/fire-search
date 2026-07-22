# 00 Architecture Brief

## 1. 文档状态

| 字段 | 内容 |
|---|---|
| instance_id | SPI-001 |
| architecture_id | ARCH-SPI-001-v0.1 |
| status | approved |
| generated_at | 2026-07-22 |
| architecture_mode | restricted_draft_with_backend_priority |
| ssf_workspace_path | C:\Users\funjson\.codex\.chatgpt-projects\g-p-6a603c6ac06c81918d34251bdca14ef7\ssf-workspace |
| spi_id | SPI-001 |
| target_instance | C:\Users\funjson\.codex\.chatgpt-projects\g-p-6a603c6ac06c81918d34251bdca14ef7\ssf-workspace\instances\SPI-001 |
| output_dir | C:\Users\funjson\.codex\.chatgpt-projects\g-p-6a603c6ac06c81918d34251bdca14ef7\ssf-workspace\instances\SPI-001\architecture-spec |
| frontend_input_mode | blocked_by_missing_prototype_input |

默认技术架构已由用户通过 `APR-ARCH-001` 批准；prototype-input 缺口仍只阻塞正式前端研发。

## 2. 架构目标与范围

本架构把 `REQ-001..016`、`MOD-001..009`、`FEAT-001..009` 转换为 API-first 可实现方案。首版交付重点是：

1. 三类稳定 API：快速搜索、URL 内容获取、证据增强检索。
2. Provider 无关适配、受控查询改写、融合重排、正文和 Evidence 主链路。
3. 可回放的 Retrieval Run，以及独立观测读模型。
4. 独立的 Dataset、Evaluator、Experiment 与发布门禁评测域。
5. 策略、预算、权限、数据留存和非可信 Web 内容边界。

不包含自建通用 Web Index、默认答案生成、绕过站点访问策略、SDK/MCP 首版实现或正式前端研发。

## 3. 输入完整性

| 输入 | 状态 | 结论 |
|---|---|---|
| `ssf-workspace/index.md`、`manifest.md` | ready | 目标实例明确 |
| `product-spec/03-10` | ready | 产品架构 APR-002 已批准，PRD/FEAT/UI/基线自检通过 |
| `prototype-input/02-screen-contracts.md` | missing | 前端正式研发阻塞 |
| `prototype-input/03-flow-contracts.md` | missing | 前端正式研发阻塞 |
| `prototype-input/06-ui-annotation-handoff.md` | missing | 前端正式研发阻塞 |
| 用户风险决定 | accepted_restricted_draft | 用户接受先做后端/API 架构，明确暂不启动前端正式研发 |

readiness_status：`draft_allowed_with_risk`。

## 4. 关键架构决策

| decision_id | 决策 | 状态 | 追踪 |
|---|---|---|---|
| ADEC-001 | 首版采用模块化单体控制面 + 可独立扩缩的 Retrieval/Evaluation Worker，不立即拆微服务 | architecture_assumption | MOD-001..009 |
| ADEC-002 | 核心 API 使用 REST/JSON；快速查询可同步等待，所有请求都创建 Run；长任务用异步状态查询，未来可加 SSE/Webhook | architecture_assumption | FEAT-001、AC-001、AC-004 |
| ADEC-003 | Java 21 + Spring Boot 3.x + Maven 多模块作为后端默认栈 | architecture_assumption | FEAT-001..009 |
| ADEC-004 | PostgreSQL 保存事务元数据和版本事实；S3 兼容对象存储保存大正文/快照；Redis 用于队列、短缓存和分布式锁 | architecture_assumption | FEAT-005、FEAT-007、FEAT-008 |
| ADEC-005 | Retrieval Run 领域事件写 Outbox，再投递到 Worker 与观测投影，保证业务状态和事件一致 | architecture_assumption | FEAT-007、BR-004、BR-010 |
| ADEC-006 | 内部运行语义与 OpenTelemetry trace/span 关联；产品自己的 Run/Event 是可回放事实，OTel 是外部观测信号，不互相替代 | architecture_assumption | MOD-007、AC-025..029 |
| ADEC-007 | Provider 通过端口/适配器插件接入，凭据只由运行环境/密钥系统注入，不进入 Profile 或 Trace | architecture_assumption | FEAT-002、FEAT-009 |
| ADEC-008 | 评测执行复用同一 Retrieval Engine，但固定 Dataset、策略、Provider、Evaluator 和快照版本 | architecture_assumption | FEAT-008、BR-010、AC-030 |
| ADEC-009 | 观测与评测拥有独立查询 API、权限和读模型；只通过 `run_id`、`experiment_id`、`case_id` 关联 | approved_product_constraint | BR-012、SCR-001..005 |
| ADEC-010 | 默认不保存敏感查询全文和网页正文到热观测表；展示字段来自经策略处理的投影 | architecture_assumption | FEAT-009、AC-040 |

## 5. 推荐运行形态

```text
API / Control Plane process
  ├─ request, policy, run lifecycle, admin/eval APIs
  └─ PostgreSQL transaction + outbox

Retrieval Worker process
  ├─ query strategy, providers, fusion/rerank
  └─ fetch, evidence, run event emission

Evaluation Worker process
  ├─ paired experiment execution/replay
  └─ deterministic/rule/judge evaluator execution

Projection Worker process
  ├─ observability read model
  └─ evaluation aggregate read model
```

首版可以由同一代码库、同一镜像以不同 profile 启动；后续按吞吐量独立扩缩。

## 6. 需人工确认的技术假设

| issue_id | 问题 | 推荐默认值 | 是否阻塞 |
|---|---|---|---|
| HR-ARCH-001 | 后端技术栈 | Java 21 / Spring Boot 3.x / Maven | 已由 APR-ARCH-001 接受 |
| HR-ARCH-002 | 存储与运行环境 | PostgreSQL + Redis + S3 compatible，容器化部署 | 已由 APR-ARCH-001 接受 |
| HR-ARCH-003 | 首批 Provider | 一个通用 Search、一个自托管 Search、一个 Fetch、一个 Rerank；均经 Adapter 接入 | 原则已接受，具体供应商由 bake-off 确定 |
| HR-ARCH-004 | 最小身份层级 | `tenant -> project -> api_principal`，页面用户映射角色 | 已由 APR-ARCH-001 接受 |
| HR-ARCH-005 | 保留策略 | 热 Run 元数据 30 天、聚合 180 天、正文默认不持久化或短期加密保存 | 已由 APR-ARCH-001 接受，生产部署前仍做合规复核 |
| HR-ARCH-006 | prototype-input 缺失 | 前端保持阻塞，后端优先 | 不阻塞后端契约设计 |

## 7. 架构原则

- API 契约是 SDK、Tool 和管理页面共同事实源。
- 原始问题/Caller Plan 不可变，Derived Query 只能追加。
- Provider 原始 score 不跨源直接比较；RRF/统一 reranker 形成融合排序。
- Search Hit、Web Document、Evidence、生成内容使用不同类型和存储边界。
- 所有外部调用先执行有效策略；fallback 不得绕过禁止项。
- 所有补搜、抓取、重排和评测均消耗显式预算。
- Run 事实不可被 OTel 或日志替代；缺失数据不得显示为零。
- 评测先确定性指标，LLM Judge 版本化、校准且不能成为唯一发布依据。

## 8. 下游入口

- 总实现顺序：`09-implementation-slices.md`
- 后端：`10-backend-task-handoff.md`
- 前端：`11-frontend-task-handoff.md`（当前阻塞）
- 测试：`12-test-and-acceptance-map.md`
- 新窗口研发 AI：`15-development-agent-prompt.md`
