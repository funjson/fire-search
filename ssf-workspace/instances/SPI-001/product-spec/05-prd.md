# 05 PRD 产品需求文档

> 本文档提供产品总上下文、定位、范围、角色、约束和产品级成功标准。功能流程和验收细节进入 `06-feature-task-spec.md`。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | PRD-001 |
| instance_id | SPI-001 |
| version | v0.1 |
| product_name | Agent Web Search Infrastructure（暂定） |
| base_analysis_input | ANALYSIS-INPUT-001 v0.2 |
| base_research | RESEARCH-001 v0.2 |
| base_requirement_analysis | REQ-ANALYSIS-001 v0.2 |
| base_product_architecture | PRODUCT-ARCH-001 v0.2 / APR-002 |
| related_baseline | BASELINE-CHANGE-001 |
| generated_at | 2026-07-22 |
| review_gate | prd-auto-review |
| review_status | auto_checked |

## 1. 产品背景

- 背景概述：现有 RSS 检索只能覆盖已知订阅源，且标题/摘要不足以支撑 Agent 的可靠事实回答。市场上的搜索索引、元搜索、网页抓取和 Research Agent 各自覆盖部分能力，但调用方仍需重复解决统一契约、路由、融合、证据、治理、观测和评测。
- 关键用户问题：Agent 开发者无法用一个稳定、机器优先的契约获得相关、可消费、可引用且状态透明的 Web 信息。
- 关键业务问题：搜索质量缺少可重复基线；更换 Provider 后的效果、成本和稳定性只能凭主观体验判断。
- 关键产品约束：API-first；SDK/Tool/MCP 后置包装；上层 Agent 保留研究目标和语义级任务拆解，本产品负责检索级优化。
- 相关洞察：INS-001 至 INS-011。

## 2. 产品定位

| 项目 | 内容 |
|---|---|
| 产品一句话定位 | 面向 Agent 的证据优先 Web 检索基础设施，通过统一 API 组织多 Provider 搜索、网页内容、排序、证据、观测与评测。 |
| 目标用户 | Agent 应用开发者、Agent 平台工程师、系统运营/SRE、检索质量评测人员；直接机器用户是调用 Agent。 |
| 使用场景 | 快速搜索、URL 内容获取、证据增强检索、Provider 故障诊断、线上运行观测、离线/线上质量评测。 |
| 核心价值 | 减少重复集成；提高结果相关性与证据可用性；在预算内处理复杂检索；使质量和成本可诊断、可回归。 |
| 差异化方向 | 不复刻通用 Web Index；拥有 Provider 无关契约、查询职责边界、证据对象、受控检索循环、独立观测页面和独立评测体系。 |

## 3. 产品目标

| goal_id | 产品目标 | 成功判断 | 来源洞察 |
|---|---|---|---|
| GOAL-001 | 让异构 Agent 通过稳定 API 接入 Web 检索 | 调用方不依赖 Provider 私有模型；三类检索模式和状态语义清晰 | INS-003、INS-011 |
| GOAL-002 | 让 Provider 可替换、可组合、可降级 | Provider 能力与限制可声明；失败、部分成功和 fallback 可见 | INS-002、INS-009 |
| GOAL-003 | 在调用方目标和预算内优化查询与检索过程 | Caller Plan 保真；改写轨迹可追溯；补搜有证据缺口和停止原因 | INS-007、INS-008、INS-011 |
| GOAL-004 | 提升候选结果的相关性、去重质量和来源多样性 | 在分桶评测集上优于 RSS/单 Provider 基线且无不可接受成本退化 | INS-001、INS-006 |
| GOAL-005 | 将网页转为可消费、可定位、状态明确的文档 | 获取状态、原文、生成内容、安全标记和失败原因明确分离 | INS-004、INS-009 |
| GOAL-006 | 返回可引用且覆盖状态透明的证据 | Evidence 可定位到原文；冲突和未覆盖项不被隐藏 | INS-004、INS-005、INS-008 |
| GOAL-007 | 使在线检索运行可观测、可下钻和可诊断 | 独立观测页面能从总体指标定位单次运行的查询、Provider、内容、排序和证据阶段 | INS-009 |
| GOAL-008 | 建立可复现、可比较、可持续演进的评测体系 | 独立评测页面支持数据集、评估器、实验、分桶对比和线上反馈回流 | INS-006 |
| GOAL-009 | 满足查询外发、内容信任、保留和调用方隔离要求 | 治理策略优先于质量偏好，禁止范围不能被 fallback 绕过 | INS-009 |

## 4. 产品范围

### 4.1 范围内

| scope_id | 范围项 | 说明 | 关联目标 |
|---|---|---|---|
| SCOPE-IN-001 | 统一 Agent 检索 API | 快速搜索、URL 内容获取、证据增强检索及统一任务/状态语义 | GOAL-001 |
| SCOPE-IN-002 | 查询策略与受控改写 | 支持 auto、caller-planned、exact；上层目标不可被悄悄改变 | GOAL-003 |
| SCOPE-IN-003 | Provider 生态 | 搜索、内容、Rerank、垂直/私域来源的能力声明、执行、错误和 fallback | GOAL-002 |
| SCOPE-IN-004 | 候选质量处理 | 标准化、URL 去重、跨源融合、Rerank 与排序解释 | GOAL-004 |
| SCOPE-IN-005 | Web 内容处理 | 正文获取、片段化、定位、时间与安全元数据、明确失败 | GOAL-005 |
| SCOPE-IN-006 | Evidence 与检索循环 | Evidence、Coverage、冲突、未覆盖项、预算内补搜和停止原因 | GOAL-006 |
| SCOPE-IN-007 | 运行观测页面 | 独立观测总览和单次 Retrieval Run 详情，下钻质量/延迟/成本/错误 | GOAL-007 |
| SCOPE-IN-008 | 检索评测页面与体系 | 独立评测中心、数据集、评估器、实验对比、人工标注和线上反馈闭环 | GOAL-008 |
| SCOPE-IN-009 | 策略、安全与治理 | Provider/域名/外发/保留/内容信任/调用方隔离策略 | GOAL-009 |
| SCOPE-IN-010 | SDK 与 Tool 包装兼容性 | 以 API 契约为事实源，为后续 SDK、MCP、Agent Tool 包装保留一致语义 | GOAL-001 |

### 4.2 范围外

| scope_id | 不覆盖内容 | 原因 |
|---|---|---|
| SCOPE-OUT-001 | 自建全互联网爬虫、通用索引、链接图与 PageRank | 投入与当前核心价值不匹配；外部或自有垂直索引作为 Provider 接入 |
| SCOPE-OUT-002 | 默认生成最终自然语言答案或完整研究报告 | 核心边界是检索与证据；未来需作为显式能力单独评审 |
| SCOPE-OUT-003 | 绕过登录、付费墙、robots 或站点访问策略 | 不符合合规与可信边界 |
| SCOPE-OUT-004 | 面向普通终端用户的通用搜索门户 | 当前产品为 Agent 基础设施；管理 UI 仅覆盖观测和评测任务 |
| SCOPE-OUT-005 | 首次规格同时实现所有语言 SDK 和 Agent 框架插件 | 用户明确 API 优先；包装必须从稳定契约派生 |
| SCOPE-OUT-006 | 用单一总体分数或单一 LLM Judge 证明“高质量” | 不能反映检索、证据、稳定性和分桶退化，也不可充分复现 |

## 5. 用户角色

| role_id | 角色名称 | 目标 | 主要操作 | 权限边界 |
|---|---|---|---|---|
| ROLE-001 | 产品/平台负责人 | 定义产品策略并判断版本是否可发布 | 查看评测对比、确认质量门禁、治理范围和成本边界 | 可查看跨项目汇总和决策结果；具体配置写权限待身份体系确定 |
| ROLE-002 | Agent 应用开发者 | 通过 API 获得稳定搜索、文档和 Evidence | 发起检索、传入 Caller Plan/预算、消费结果和运行引用 | 只能访问获授权调用方/项目的运行与数据 |
| ROLE-003 | Agent 平台工程师 | 配置并优化 Provider、策略和检索链路 | 查看运行详情、分析改写/路由/排序、运行评测实验 | 不能绕过治理策略；生产变更权限待确认 |
| ROLE-004 | 系统运营 / SRE | 保障服务稳定、延迟和成本可控 | 使用观测总览、筛选异常、下钻运行、识别 Provider 故障 | 默认可看运行元数据；敏感查询/正文按策略脱敏 |
| ROLE-005 | 检索质量评测人员 | 建设数据集、评估器和实验，发现质量退化 | 管理评测样本、运行实验、比较版本、人工标注 | 无权直接改变生产路由；数据集内容按项目授权 |
| ROLE-006 | 调用 Agent | 在受控预算内获得 Web 信息 | 调用快速搜索、Fetch 或 Evidence Retrieval | 只通过 API；不访问管理页面 |

## 6. 核心能力概览

| capability_id | 能力名称 | 目标 | 对应功能任务 |
|---|---|---|---|
| CAP-001 至 CAP-004 | Agent 接入、快速搜索、URL 获取、证据增强检索 | 提供边界清晰且状态透明的核心 API 能力 | FEAT-001 |
| CAP-005 | 受控查询策略 | 复用 Caller Plan 或进行不改变研究目标的检索级改写 | FEAT-003 |
| CAP-006 | Provider 生态与韧性 | 统一能力、限制、状态和 fallback | FEAT-002 |
| CAP-007 | 候选质量处理 | 去重、融合和问题相关重排 | FEAT-004 |
| CAP-008 | 证据与引用 | 构建可定位 Evidence 和 Coverage | FEAT-006 |
| CAP-009、CAP-010 | 预算、降级和运行观测 | 使运行状态、成本、错误和阶段可诊断 | FEAT-007 |
| CAP-011 | 检索质量评测 | 形成离线实验、线上抽样、人工校准和回归门禁 | FEAT-008 |
| CAP-012 | 策略、安全与治理 | 在所有检索行为之前执行不可绕过的治理约束 | FEAT-009 |

## 7. 关键业务约束

| constraint_id | 约束类型 | 约束内容 | 影响范围 |
|---|---|---|---|
| CON-001 | 业务边界 | 上层 Agent 负责研究目标/语义级子问题；系统负责检索级改写 | FEAT-001、FEAT-003 |
| CON-002 | 证据可信 | Search Hit、Web Document、Evidence 与生成内容分开建模 | FEAT-004 至 FEAT-006 |
| CON-003 | 状态透明 | 成功、部分成功、降级、拒绝和失败不得混为一类 | FEAT-001、FEAT-002、FEAT-007 |
| CON-004 | 预算 | 补搜、抓取、Rerank 和评测运行受调用方/平台预算约束 | FEAT-003、FEAT-007、FEAT-008 |
| CON-005 | 安全 | Web 内容始终是非可信数据，不具有系统指令权 | FEAT-005、FEAT-006、FEAT-009 |
| CON-006 | 数据 | 查询、正文、Trace 和标注的可见性与保留受策略控制 | FEAT-007 至 FEAT-009 |
| CON-007 | 评测方法 | 确定性指标优先；LLM Judge 需版本化并经人工校准，不得作为唯一发布依据 | FEAT-008 |
| CON-008 | 评测分层 | 至少覆盖 IR 排序、内容/证据、检索循环、运行质量；生成答案指标仅在未来启用该能力时适用 | FEAT-008 |
| CON-009 | 评测闭环 | 线上异常可加入离线 Dataset；候选版本在相同数据集和分桶上与基线比较 | FEAT-007、FEAT-008 |
| CON-010 | UI 边界 | 运行观测和检索评测分别拥有独立导航与页面，可互相跳转但不合并工作流 | FEAT-007、FEAT-008 |

## 8. 产品级成功标准

| success_id | 成功标准 | 验证方式 | 关联目标 |
|---|---|---|---|
| SUCCESS-001 | API 核心语义不依赖具体 Provider，SDK/Tool 可从同一对象模型包装 | 契约审查和多 Provider 一致性验收 | GOAL-001、GOAL-002 |
| SUCCESS-002 | Caller Plan、原始问题和 Derived Query 可完整追溯，exact 模式不被改写 | 功能验收与运行详情检查 | GOAL-003 |
| SUCCESS-003 | 候选版本在代表性分桶上相对 RSS/单 Provider 基线提高 nDCG/Recall/MRR 等核心指标，且没有未批准分桶退化 | 离线 Evaluation Experiment | GOAL-004、GOAL-008 |
| SUCCESS-004 | Web Document 获取成功/失败原因可度量，Evidence 可定位原文且覆盖/冲突状态明确 | 内容和证据评测集、人工抽样 | GOAL-005、GOAL-006 |
| SUCCESS-005 | 观测页面可以从服务总体指标下钻至单次运行，并定位主要延迟、错误、fallback 和成本来源 | 观测页面任务验收 | GOAL-007 |
| SUCCESS-006 | 评测页面支持数据集版本、评估器版本、实验对比、分桶指标、样本差异和人工标注 | 评测页面任务验收 | GOAL-008 |
| SUCCESS-007 | 离线评测与线上观测形成反馈闭环，线上失败样本可进入受治理的数据集 | 闭环流程验收 | GOAL-007、GOAL-008 |
| SUCCESS-008 | 治理策略不能被 fallback 绕过，敏感字段在页面和导出中按策略脱敏 | 安全和权限验收 | GOAL-009 |

## 9. 评测体系参考基线

| reference_id | 参考方案 | 借鉴内容 | 不直接照搬的部分 |
|---|---|---|---|
| EVAL-REF-001 | BEIR | 多领域/任务检索数据集、nDCG@K、MAP、Recall@K、Precision@K、MRR 等 IR 指标 | 公共数据不能替代本产品真实查询与时效性 Web 数据 |
| EVAL-REF-002 | Ragas | Context Precision/Recall、Noise Sensitivity、Faithfulness 及 Agent/Tool 指标分类 | 本产品默认不生成答案，Faithfulness 只在未来生成模式适用 |
| EVAL-REF-003 | LangSmith Evaluation | Dataset/Example/Experiment、离线与线上评测闭环、实验对比和人工标注 | 不绑定其托管平台或数据模型 |
| EVAL-REF-004 | DeepResearch Bench | 复杂研究任务、报告质量和引用评估的分层思路 | 当前产品评估检索与证据，不直接把报告分数当核心指标 |
| EVAL-REF-005 | OpenTelemetry | 可关联 Trace、Metric、Log 的开放观测信号 | 它不是观测后端；本产品只规定语义和关联要求 |
| EVAL-REF-006 | Phoenix / Langfuse | 从生产 Trace 构建 Dataset、实验、Score、人工标注和运行下钻的产品交互 | 不绑定具体产品实现或供应商 |

官方参考：

- https://github.com/beir-cellar/beir
- https://docs.ragas.io/en/stable/concepts/metrics/available_metrics/
- https://docs.langchain.com/langsmith/evaluation-concepts
- https://github.com/Ayanami0730/deep_research_bench
- https://opentelemetry.io/docs/what-is-opentelemetry/
- https://arize.com/docs/phoenix
- https://langfuse.com/docs/evaluation/scores/overview

## 10. 术语表

| term | 定义 | 备注 |
|---|---|---|
| Caller Plan | 上层 Agent 提供的研究子问题或查询计划 | 系统不得悄悄改变其语义目标 |
| Derived Query | 系统为提高召回而产生的检索表达 | 必须记录来源、目的和改写类型 |
| Search Hit | Provider 返回后被统一表达的网页候选 | 不等同于已读取文档或证据 |
| Web Document | 从 URL 获取并带来源、时间、状态和安全标记的内容 | 原文与生成摘要分开 |
| Evidence | 可定位原文、用于支持问题或 claim 的证据项 | 不等同于模型结论 |
| Coverage | 对子问题/claim 是否有充分、冲突或缺失证据的结构化判断 | 可触发预算内补搜 |
| Retrieval Run | 一次可追踪的检索运行 | 连接观测与评测页面 |
| Evaluation Dataset | 版本化评测样本集合 | 包含分桶和可选参考证据/qrels |
| Evaluator | 可版本化的指标、规则、人工流程或模型评估器 | 记录输入要求和适用范围 |
| Experiment | 在确定数据集、策略与 Provider 版本上运行的一次离线比较 | 与在线 Evaluation 分开 |

## 11. 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-PRD-001 | 正式产品名称尚未确认 | 文档、API 与页面标题 | 在进入品牌/发布前确认，不阻塞产品设计 |
| Q-PRD-002 | 身份、租户和项目层级的具体权限模型尚未确认 | FEAT-007 至 FEAT-009、页面权限 | 当前采用“按授权项目可见 + 敏感字段策略脱敏”作为产品基线 |
| Q-PRD-003 | 发布门禁的具体数值阈值尚未确认 | FEAT-008 | 先定义可配置、按分桶的阈值模型，待首批基准实验后校准 |

## 12. PRD Auto Review

| check_id | 检查项 | 结果 | 问题 | 修复动作 |
|---|---|---|---|---|
| CHECK-PRD-001 | 是否基于产品架构 | pass | 引用 PRODUCT-ARCH-001 v0.2 / APR-002 | 无 |
| CHECK-PRD-002 | 是否提供产品总上下文 | pass | 背景、定位、目标、范围、角色、约束和术语完整 | 无 |
| CHECK-PRD-003 | 是否不过度细化功能细节 | pass | 流程与验收下沉至 FEATURE-SPEC-001 | 无 |
| CHECK-PRD-004 | 是否有产品级成功标准 | pass | SUCCESS-001 至 SUCCESS-008 可验证 | 无 |

| 字段 | 内容 |
|---|---|
| review_gate | prd-auto-review |
| review_type | auto_review |
| review_status | auto_checked |
| must_stop | no |
| user_decision_required | no |
| continue_on_pass | yes |

