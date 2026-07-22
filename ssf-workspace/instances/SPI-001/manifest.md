# 实例 Manifest

## 1. 实例身份

| 字段 | 内容 |
|---|---|
| instance_id | SPI-001 |
| instance_name | Agent Web Search Infrastructure |
| product_name | Agent Web Search Infrastructure |
| task_type | 新系统 |
| workflow_type | full-run + architecture-run + backend-run |
| current_phase | backend-implementation |
| active_gate | 无（正式前端单独受 prototype-input 门禁阻塞） |
| blocked | no |
| current_blocker | 无后端阻塞；首批真实 Provider 具体选择待后续 bake-off |
| next_allowed_actions | backend-run / SLICE-002 / test-run |
| status | in_progress |
| created_at | 2026-07-22 |
| updated_at | 2026-07-22 |
| root_path | ssf-workspace/instances/SPI-001 |
| frontend_input_mode | blocked_by_missing_prototype_input |

## 2. 实例摘要

| 项目 | 内容 |
|---|---|
| 产品形态 | API-first 基础设施服务，SDK 后置 |
| 核心目标 | 向 Agent 提供高质量、可追踪、可替换供应商、可评测的 Web 检索能力 |
| 产品基线 | v0.1；9 模块；独立观测域和独立评测域 |
| 技术架构草案 | 模块化单体控制面 + Retrieval/Evaluation/Projection Worker；REST API；Provider Ports/Adapters；独立 Observation/Evaluation 数据面 |
| 关键边界 | 不自建通用 Web Index；不默认生成答案；前端正式研发暂不启动 |

## 3. 文档状态

| 文档 | 路径 | 状态 | 最近更新时间 | review_gate / 说明 |
|---|---|---|---|---|
| Intake 信息收集 | intake.md | completed | 2026-07-22 | 公共入口能力 |
| 01-03 Analysis | product-spec/01-03 | approved | 2026-07-22 | analysis-human-review / APR-001 |
| 04 产品架构 | product-spec/04-product-architecture.md | approved | 2026-07-22 | product-architecture-human-review / APR-002 |
| 05 PRD | product-spec/05-prd.md | auto_checked | 2026-07-22 | ACR-PRD-001 |
| 06 功能任务规格 | product-spec/06-feature-task-spec.md | auto_checked | 2026-07-22 | ACR-FEATURE-001 |
| 07 UI IA | product-spec/07-ui-ia-screen-inventory.md | auto_checked | 2026-07-22 | ACR-UIIA-001 |
| 08 UI/交互规格 | product-spec/08-structured-ui-interaction-spec.md | auto_checked | 2026-07-22 | ACR-UISPEC-001 |
| 09 原型 Prompt/标注 | product-spec/09-prototype-prompt-ui-annotation.md | auto_checked | 2026-07-22 | ACR-PROTOTYPE-001；未生成真实原型 |
| 10 产品基线 | product-spec/10-product-baseline-change.md | auto_checked | 2026-07-22 | ACR-BASELINE-001 |
| Architecture Spec 00-15 | architecture-spec/ | approved | 2026-07-22 | architecture-auto-review pass / architecture-human-review APR-ARCH-001 |
| Backend SLICE-001 | backend/ + pom.xml | completed | 2026-07-22 | Java 21 / Spring Boot 3.5 / Maven；单元与 API 集成测试通过 |
| Backend SLICE-002 | provider-spi、module-orchestration、module-ranking、provider-adapters、migration V2 | completed | 2026-07-22 | 单 Provider、Derived Query、URL 规范化/去重、标准 Search Hit |
| Backend SLICE-003 | multi-provider executor、RRF、migration V3 | completed | 2026-07-22 | Provider 预算、跨源融合、失败/fallback 和 degraded 语义 |
| Prototype Input 02/03/06 | prototype-input/ | missing |  | 前端正式研发阻塞 |

## 4. Review Gate 状态

| gate_id | gate_type | status | must_stop | blocked | evidence_id | updated_at | blocking_issues |
|---|---|---|---|---|---|---|---|
| analysis-human-review | human_review | approved | yes | no | APR-001 | 2026-07-22 | 无 |
| product-architecture-human-review | human_review | approved | yes | no | APR-002 | 2026-07-22 | 无 |
| prd/feature/ui/prototype/baseline auto reviews | auto_review | passed | no | no | ACR-PRD-001..ACR-BASELINE-001 | 2026-07-22 | 无 |
| architecture-auto-review | auto_review | passed | no | no | ACR-ARCH-001 | 2026-07-22 | 结构、追踪、API、数据、测试和 handoff 检查通过 |
| architecture-human-review | human_review | approved | yes | no | APR-ARCH-001 | 2026-07-22 | 默认技术架构获准继续；具体 Provider 后续 bake-off |
| prototype-alignment-check | human/auto | pending | yes_for_frontend | yes_for_frontend | 无 |  | prototype-input/02/03/06 缺失 |

## 5. 人工确认与风险决定

| id | gate/decision | user_words | scope | result | time | notes |
|---|---|---|---|---|---|---|
| APR-001 | analysis-human-review | 好的 我同意你的设计 你继续吧 | product-spec/01-03 | approved | 2026-07-22 | 查询职责边界确认 |
| APR-002 | product-architecture-human-review | 评测和观测要有自己独立的页面 还有就是评测体系如何建设这个要参考目前主流方案 这些是后面架构设计的约束 然后你可以继续了 | product-spec/04 | approved_with_constraints | 2026-07-22 | 独立观测/评测产品域 |
| DEC-ARCH-001 | architecture input target | 使用当前的工作空间就可以 | 当前 ssf-workspace / SPI-001 | accepted | 2026-07-22 | 结合上一轮明确的 SPI-001 目标继续 |
| DEC-ARCH-002 | prototype risk | 接受 | 缺少 prototype-input 时生成受限后端优先架构草案；前端正式研发不启动 | accepted | 2026-07-22 | frontend_input_mode=blocked_by_missing_prototype_input |
| APR-ARCH-001 | architecture-human-review | 继续吧 | architecture-spec/00-15 的默认技术栈、部署/存储、身份与保留原则 | approved | 2026-07-22 | 授权进入 backend-run；不改变前端门禁 |

## 6. 自动检查记录

| check_run_id | gate_id | checked_documents | result | failed_checks | repair_action |
|---|---|---|---|---|---|
| ACR-ANALYSIS-001 | analysis precheck | product-spec/01-03 | pass | 无 | 无 |
| ACR-PRD-001 | prd-auto-review | product-spec/05 | pass | 无 | 无 |
| ACR-FEATURE-001 | feature-spec-auto-review | product-spec/06 | pass | 无 | 无 |
| ACR-UIIA-001 | ui-ia-auto-review | product-spec/07 | pass | 无 | 无 |
| ACR-UISPEC-001 | ui-spec-auto-review | product-spec/08 | pass | 无 | 无 |
| ACR-PROTOTYPE-001 | prototype-auto-review | product-spec/09 | pass | 无 | 未生成真实原型 |
| ACR-BASELINE-001 | baseline-auto-review | product-spec/01-10 | pass | 无 | 无 |
| ACR-ARCH-001 | architecture-auto-review | architecture-spec/00-15 | pass | 无 | 架构通过 APR-ARCH-001；前端缺口继续单独记录 |
| ACR-BE-S001-001 | backend-run / SLICE-001 | pom.xml、backend/module-*、backend/app-api、migration V1 | pass | 无 | `mvn.cmd test`：Reactor 5/5 SUCCESS，领域测试 2、API 集成测试 4 |
| ACR-BE-S002-001 | backend-run / SLICE-002 | Provider SPI、Derived Query、Candidate Normalizer、migration V2 | pass | 初次查询投影返回空值问题已修复 | API 返回标准候选；幂等重放恢复持久化 Hit |
| ACR-BE-S003-001 | backend-run / SLICE-003 | MultiProviderRetrievalExecutor、RRF、预算消耗、migration V3 | pass | 无 | 最终 `mvn.cmd test`：9 tests，0 failures，0 errors |

## 7. 运行记录

| time | execution_mode | user_intent | result | affected_documents |
|---|---|---|---|---|
| 2026-07-22 | full-run / analysis | 从 0 设计 API-first Agent Web Search | Analysis 通过 APR-001 | product-spec/01-03 |
| 2026-07-22 | full-run / product design | 独立观测/评测及主流评测体系 | 产品架构通过 APR-002，完成 v0.1 基线 | product-spec/04-10 |
| 2026-07-22 | architecture-run | 使用当前 workspace；接受缺原型输入风险，后端/API 优先 | 生成 architecture-spec/00-15；ACR-ARCH-001 needs_human_review | architecture-spec/00-15、manifest.md |
| 2026-07-22 | backend-run / SLICE-001 | 用户批准默认架构并要求继续 | 完成可治理 Retrieval Run 骨架：鉴权上下文、策略、幂等、预算、状态机、Flyway、Run Event/Outbox；测试通过 | pom.xml、backend/、manifest.md |
| 2026-07-22 | backend-run / SLICE-002/003 | 继续构建高质量搜索主链路 | 完成 Provider SPI、Derived Query、标准候选、多 Provider RRF、预算与失败降级；9 项测试通过 | backend/、migration V2/V3、manifest.md |

## 8. 下一步建议

| action_id | 动作 | 条件 | 状态 |
|---|---|---|---|
| NEXT-ARCH-001 | architecture-human-review | 已通过 APR-ARCH-001 | completed |
| NEXT-ARCH-002 | backend-run / SLICE-001 | 架构获批 | completed |
| NEXT-ARCH-003 | backend-run / SLICE-002/003 | SLICE-001 测试通过 | completed |
| NEXT-ARCH-004 | backend-run / SLICE-004：安全 Fetch 与 Web Document | SLICE-003 测试通过 | current |
| NEXT-ARCH-005 | Provider bake-off | 初始 Dataset 和候选 Provider 可用 | pending |
| NEXT-ARCH-006 | prototype-alignment-check + frontend-run | prototype-input/02/03/06 ready 且对齐通过 | blocked |
| NEXT-ARCH-007 | test-run | 与每个后端切片同步 | in_progress |

## 9. 待确认问题

首批真实 Provider 的具体候选和凭据尚未确定；现有 Fake Adapters 用于契约验证，后续通过 Dataset bake-off 选择真实实现。
