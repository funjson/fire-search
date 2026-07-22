# 04 产品架构设计

> 本文档定义产品能力、功能模块、模块边界、核心业务对象和需求到功能任务的组织关系。它是产品架构，不是技术架构；不定义接口路径、数据库、缓存、队列、部署或具体模型供应商。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | PRODUCT-ARCH-001 |
| instance_id | SPI-001 |
| version | v0.2 |
| product_name | Agent Web Search Infrastructure（暂定） |
| base_requirement_analysis | REQ-ANALYSIS-001 v0.2 |
| base_analysis_review | analysis-human-review / APR-001 |
| generated_at | 2026-07-22 |
| document_goal | 定义 API-first Agent Web Search 基础设施的产品模块、模块边界、核心业务对象及 REQ 到 FEAT 的组织关系 |
| downstream_consumers | 产品经理 AI / 架构师 AI / 研发 AI / 测试 AI / Agent 应用开发者 |
| review_gate | product-architecture-human-review |
| review_status | approved |

## 1. 产品架构目标

| arch_goal_id | 架构目标 | 关联产品目标 | 说明 |
|---|---|---|---|
| PARCH-GOAL-001 | 建立由本产品拥有的稳定 Agent 检索契约 | GOAL-001 | Provider、SDK 和 Agent 框架都不能成为核心产品语义的事实源 |
| PARCH-GOAL-002 | 将快速搜索、内容获取和证据增强检索分层表达 | GOAL-001、GOAL-003 | 三类任务具有不同质量、延迟、预算和完成语义，不设计成一个不透明万能能力 |
| PARCH-GOAL-003 | 允许搜索、内容和 Rerank Provider 独立替换与组合 | GOAL-002 | 产品核心是编排、质量和治理，不复制商业 Web Index |
| PARCH-GOAL-004 | 固化上下层查询职责，防止重复规划与语义漂移 | GOAL-003 | 上层 Agent 决定研究目标/子问题，本系统执行检索级改写和补搜 |
| PARCH-GOAL-005 | 将来源、正文、证据和生成内容分开建模 | GOAL-005、GOAL-006 | 支持可定位引用、证据覆盖和不确定性表达 |
| PARCH-GOAL-006 | 将预算、部分成功、降级与停止原因作为正常产品语义 | GOAL-003、GOAL-007 | 外部 Provider 和 Web 获取不稳定，不以“全成功或异常”二值表达 |
| PARCH-GOAL-007 | 让每次检索可诊断、可回放、可比较 | GOAL-007、GOAL-008 | 质量优化必须建立在版本化运行事实和评测集之上 |
| PARCH-GOAL-008 | 将安全与数据治理作为跨模块约束 | GOAL-009 | Web 内容是非可信数据，查询外发与留存必须受策略控制 |

## 2. 模块划分策略

| strategy_id | 划分方式 | 是否采用 | 采用 / 不采用原因 |
|---|---|---|---|
| ARCH-STRATEGY-001 | 按用户任务组织 | 部分采用 | 以 Agent 发起检索、平台配置策略、运营诊断和质量评测四类任务校验模块是否闭环 |
| ARCH-STRATEGY-002 | 按检索产品流程组织 | 部分采用 | 查询策略、Provider 召回、候选处理、内容获取和证据构建存在稳定产品责任边界 |
| ARCH-STRATEGY-003 | 按产品能力组织 | 是 | API 基础设施没有终端页面作为天然边界，能力模块最稳定，也最利于 Provider 与上层 Agent 解耦 |
| ARCH-STRATEGY-004 | 按页面 / 端组织 | 否 | 当前 API-first，不以终端 UI 或 SDK 组织产品事实 |
| ARCH-STRATEGY-005 | 按企业组织角色组织 | 否 | 角色用于权限和任务校验，不应导致同一检索能力被重复建设 |

采用的总体结构：

```text
接入与任务入口
  → 查询策略与检索编排
  → Provider 管理与执行
  → 候选融合与重排
  → 内容获取与文档处理
  → 证据与引用

横向支撑：
  策略、安全与数据治理
  运行追踪与运营
  评测与回放
```

## 3. 产品能力地图

| capability_id | 能力名称 | 能力类型 | 说明 | 关联需求 |
|---|---|---|---|---|
| CAP-001 | Agent 检索接入 | 核心用户能力 | 以稳定契约接收检索请求并返回明确状态、结果和运行引用 | REQ-001、REQ-002、REQ-016 |
| CAP-002 | 快速 Web 搜索 | 核心用户能力 | 在有限延迟与预算内返回标准化、去重、排序后的 Search Hit | REQ-002、REQ-004、REQ-006、REQ-011 |
| CAP-003 | URL 内容获取 | 核心用户能力 | 将已知或选中 URL 转换为可消费正文、片段与获取状态 | REQ-002、REQ-007、REQ-014 |
| CAP-004 | 证据增强检索 | 核心用户能力 | 在预算内完成多源检索、内容获取、证据覆盖判断与必要补搜 | REQ-002、REQ-009、REQ-010、REQ-011 |
| CAP-005 | 受控查询策略 | 支撑能力 | 接收原始查询或 Caller Plan，执行检索级规范化、扩展、来源限定和 Provider 适配 | REQ-004、REQ-005 |
| CAP-006 | Provider 生态与韧性 | 支撑能力 | 统一表达 Provider 能力、限制、健康状态、调用结果和 fallback | REQ-003、REQ-015 |
| CAP-007 | 候选质量处理 | 支撑能力 | 标准化、URL 去重、跨源融合和问题相关 Rerank | REQ-006、REQ-008 |
| CAP-008 | 证据与引用 | 支撑能力 | 将原文片段与问题/claim、来源、定位、时间和支持关系绑定 | REQ-009、REQ-010 |
| CAP-009 | 预算与降级 | 体验能力 | 约束调用、内容、Token、费用和时间，输出部分成功与停止原因 | REQ-010、REQ-011、REQ-015 |
| CAP-010 | 检索运行可观测 | 管理能力 | 跟踪查询、Provider、文档、排序、证据、状态和用量，并通过独立观测页面完成汇总与单次运行下钻 | REQ-012、REQ-015 |
| CAP-011 | 检索质量评测 | 管理能力 | 维护评测样本、评估器和实验，比较质量、延迟和成本，并通过独立评测页面管理闭环 | REQ-013 |
| CAP-012 | 策略、安全与数据治理 | 管理能力 | 控制查询外发、来源范围、内容信任、留存与调用方隔离 | REQ-004、REQ-012、REQ-014 |

## 4. 功能模块清单

| module_id | 模块名称 | 模块职责 | 包含能力 | 不包含内容 | 关联需求 | 关联功能任务 |
|---|---|---|---|---|---|---|
| MOD-001 | API 与检索任务入口 | 定义调用方可见的能力入口、请求控制、同步/长任务语义、统一状态和结果封装 | CAP-001、CAP-002、CAP-003、CAP-004 | 不决定 Provider；不实现具体改写、抓取、排序或最终答案生成 | REQ-001、REQ-002、REQ-011、REQ-016 | FEAT-001 |
| MOD-002 | 查询策略与检索编排 | 识别调用模式，接收 Caller Plan，执行受控检索级改写，管理证据缺口补搜与停止条件 | CAP-005、CAP-009 | 不重新解释上层 Agent 的研究目标；不直接执行 Provider；不生成最终答案 | REQ-004、REQ-005、REQ-010、REQ-011 | FEAT-003 |
| MOD-003 | Provider 管理与执行 | 维护不同类型 Provider 的产品能力画像，根据策略选择并记录调用、限制和 fallback | CAP-006、CAP-009 | 不把 Provider 私有模型暴露成核心契约；不负责跨源最终排序 | REQ-003、REQ-004、REQ-015 | FEAT-002 |
| MOD-004 | 候选融合与重排 | 统一候选语义，完成 URL 规范化、去重、跨源融合、相关性与来源质量重排 | CAP-007 | 不抓取正文；不判断证据是否足以支持最终业务结论 | REQ-006、REQ-008 | FEAT-004 |
| MOD-005 | 内容获取与文档处理 | 将 URL 转换为带来源、时间、语言、获取状态和定位能力的 Web 文档/片段 | CAP-003 | 不绕过登录、付费墙或站点政策；不把摘要冒充原文；不决定研究目标 | REQ-007、REQ-014 | FEAT-005 |
| MOD-006 | 证据与引用 | 从文档片段构建 Evidence，评估子问题/claim 覆盖、来源多样性和未覆盖项 | CAP-004、CAP-008 | 默认不生成面向最终用户的完整答案；不无限触发补搜 | REQ-009、REQ-010 | FEAT-006 |
| MOD-007 | 运行追踪与运营 | 记录检索运行的阶段、状态、用量、降级、停止原因和可诊断关联，并提供独立观测总览与运行详情页面 | CAP-009、CAP-010 | 不决定内容是否相关；不默认永久保存查询或正文；不与评测实验页面合并 | REQ-011、REQ-012、REQ-015 | FEAT-007 |
| MOD-008 | 评测与回放 | 管理版本化评测数据集、评估器、实验和线上评测反馈，通过独立评测页面比较质量、延迟与成本 | CAP-011 | 不以单次在线请求或单一 LLM Judge 代替完整评测；不直接改变线上策略；不与运行观测页面合并 | REQ-013 | FEAT-008 |
| MOD-009 | 策略、安全与数据治理 | 定义调用方、查询外发、域名、来源、内容信任、保留和安全策略，并约束其他模块 | CAP-012 | 不替代上层 Agent 的全部安全体系；不保证外部网页可信 | REQ-004、REQ-012、REQ-014 | FEAT-009 |

## 5. 模块边界说明

| module_id | 输入 | 输出 | 上游模块 | 下游模块 | 边界规则 |
|---|---|---|---|---|---|
| MOD-001 | 原始问题、可选 Caller Query Plan、检索模式、预算与策略引用 | 检索结果/文档/证据包、运行状态、错误或降级说明 | Agent / SDK / Tool 包装 | MOD-009、MOD-002、MOD-007 | 原始问题不可被覆盖；所有派生行为可追溯；默认不返回无来源最终答案 |
| MOD-002 | 已治理请求、Caller Plan、证据缺口、剩余预算 | Query Plan、Derived Query、Provider 选择意图、停止决定 | MOD-001、MOD-006、MOD-009 | MOD-003、MOD-007 | `BR-001`：上层负责研究目标，本模块只负责检索级改写；exact 模式不得扩展 |
| MOD-003 | Derived Query、来源/时效偏好、治理限制、预算 | Provider Invocation、原始候选、Provider 状态与降级事实 | MOD-002、MOD-009 | MOD-004、MOD-007 | Provider score 只在其来源语境内保留；能力不支持时必须显式说明 |
| MOD-004 | 多 Provider 候选、原始问题、排序策略 | 去重候选、融合排名、选中 URL、排序解释 | MOD-003、MOD-009 | MOD-005、MOD-006、MOD-007 | 不直接比较异构原始分数；来源多样性与权威策略可参与排序但须可观察 |
| MOD-005 | 选中 URL、内容预算、治理策略 | Web Document、原文片段、获取方式/时间/状态、安全标记 | MOD-001、MOD-004、MOD-009 | MOD-006、MOD-007 | Web 内容始终标记为非可信数据；生成摘要与原文分离 |
| MOD-006 | 原始问题/子问题、Web Document、候选元数据、证据策略 | Evidence Item、Coverage Evaluation、未覆盖项、补搜建议 | MOD-004、MOD-005、MOD-009 | MOD-002、MOD-001、MOD-007 | Evidence 必须能定位来源；补搜建议不能改变研究目标且受预算控制 |
| MOD-007 | 各模块运行事件、状态、用量和策略版本 | Retrieval Run 视图、观测指标、可诊断状态、用量与降级记录 | MOD-001 至 MOD-006、MOD-009 | ROLE-003、ROLE-004、MOD-008、SCR-001、SCR-002 | 追踪范围受保留/脱敏策略控制；观测页面从总体指标下钻到单次运行；不因缺少日志而伪造运行事实 |
| MOD-008 | Evaluation Dataset、Evaluator Definition、策略/Provider 版本、离线或线上评测输入 | Evaluation Run、分桶指标、对比结论、退化项与人工标注任务 | MOD-007、产品评测人员 | 产品决策、发布门禁、SCR-003 至 SCR-005 | 评测输入与评估器必须版本化；离线与线上评测分开表达；质量、延迟和成本联合解释 |
| MOD-009 | 调用方身份/策略、查询与域名规则、保留策略 | 有效 Retrieval Policy、允许/拒绝/降级约束和安全标记 | 平台负责人 / 治理配置 | MOD-001 至 MOD-008 | 治理约束优先于质量偏好；禁止的外发或来源不能被 fallback 绕过 |

## 6. 核心业务对象

| object_id | 业务对象 | 业务含义 | 关键属性概念 | 关联模块 | 关联规则 |
|---|---|---|---|---|---|
| OBJ-001 | Retrieval Request | Agent 发起的一次检索意图 | 原始问题、调用模式、Caller Plan、语言/时效/来源偏好、预算、策略引用 | MOD-001 | BR-001、BR-005 |
| OBJ-002 | Retrieval Mode | 调用方选择的能力与质量档位 | quick search / fetch / evidence retrieval、是否允许改写、是否允许补搜 | MOD-001、MOD-002 | BR-006、BR-008 |
| OBJ-003 | Caller Query Plan | 上层 Agent 已完成的研究子问题或查询计划 | 子问题、目的、约束、期望来源、调用方标识 | MOD-001、MOD-002 | BR-001 |
| OBJ-004 | Derived Query | 系统为了检索召回生成的查询表达 | 原始关联、查询文本、语言、改写类型、目的、目标 Provider、生成原因 | MOD-002 | BR-001、BR-005 |
| OBJ-005 | Provider Profile | 某 Provider 的能力与限制画像 | Provider 类型、语言/时效/过滤/内容能力、治理标签、健康状态 | MOD-003 | BR-009 |
| OBJ-006 | Provider Invocation | 一次具体 Provider 执行事实 | 输入查询、Provider、开始/结束、结果状态、限制、用量、错误/降级 | MOD-003、MOD-007 | BR-004 |
| OBJ-007 | Search Hit | 统一后的网页候选 | 标题、URL、摘要、发布时间、来源 Provider、原始排名、融合排名、扩展元数据 | MOD-003、MOD-004 | BR-003 |
| OBJ-008 | Web Document | 从 URL 获取的可消费网页内容 | 规范 URL、正文、语言、内容时间、获取时间、获取方式、状态、安全标记 | MOD-005 | BR-002、BR-007 |
| OBJ-009 | Evidence Item | 能支持问题或 claim 的可定位原文证据 | 支持对象、原文片段、文档引用、定位、时间、来源、相关性/可信状态 | MOD-006 | BR-002 |
| OBJ-010 | Coverage Evaluation | 对证据覆盖和缺口的结构化判断 | 子问题/claim、支持状态、来源多样性、冲突、未覆盖项、补搜建议 | MOD-006、MOD-002 | BR-006、BR-008 |
| OBJ-011 | Retrieval Run | 一次检索从入口到结束的可追踪运行 | 阶段、状态、策略版本、关联查询/Provider/文档/证据、停止原因 | MOD-001、MOD-007 | BR-004、BR-010 |
| OBJ-012 | Budget Envelope | 调用方和平台共同约束的资源边界 | 最大时间、调用次数、内容量、Token、费用、允许降级 | MOD-001、MOD-002、MOD-007 | BR-008 |
| OBJ-013 | Retrieval Policy | 对一次检索生效的质量、安全和数据治理规则 | 来源/域名、外发、语言/地区、内容保留、安全过滤、Provider 允许范围 | MOD-009 | BR-009 |
| OBJ-014 | Evaluation Case | 可重复执行的单个评测样本 | 查询/任务、意图分桶、语言、期望来源/证据、标注和评判规则 | MOD-008 | BR-010 |
| OBJ-015 | Evaluation Run | 在确定版本组合上执行的一次评测 | 数据集版本、Provider/策略版本、运行结果、成本和时间范围 | MOD-008 | BR-010 |
| OBJ-016 | Evaluation Result | 评测运行的指标与差异结论 | 相关性、覆盖、证据质量、获取成功率、延迟、成本、分桶差异 | MOD-008 | BR-010 |
| OBJ-017 | Evaluator Definition | 一个可版本化、可复现的评估器定义 | 评估层级、指标/规则、参考数据需求、评判方式、模型/提示词版本、阈值和适用分桶 | MOD-008 | BR-010、BR-011 |
| OBJ-018 | Evaluation Annotation | 人工对查询、结果、证据或实验差异给出的结构化标注 | 标注对象、相关性等级、证据支持、错误分类、标注者、时间和一致性状态 | MOD-008 | BR-011 |

## 7. 产品级边界规则

| rule_id | 规则 | 适用模块 | 验收含义 |
|---|---|---|---|
| BR-001 | 上层 Agent 负责用户任务理解、研究目标和语义级子问题；系统负责检索级规范化、扩展、来源限定和 Provider 适配 | MOD-001、MOD-002 | Caller Plan 不被悄悄改义；系统派生查询有目的和原因 |
| BR-002 | 原文证据、网页正文、搜索摘要和模型生成摘要必须分开表达 | MOD-005、MOD-006 | 任何 Evidence 都可定位到 Web Document 原文，不用生成内容冒充证据 |
| BR-003 | Provider 原始分数只保留为来源元数据，不跨 Provider 直接比较 | MOD-003、MOD-004 | 融合排序使用可解释的跨列表/统一质量规则 |
| BR-004 | 成功、部分成功、降级、拒绝和失败是不同结果状态 | MOD-001、MOD-003、MOD-007 | Provider 或抓取失败不能被隐藏为完整成功 |
| BR-005 | 原始问题与 Caller Plan 是不可变输入；改写只能形成新的 Derived Query | MOD-001、MOD-002 | 可完整还原从原始输入到每条派生查询的关系 |
| BR-006 | 核心默认输出是检索结果、文档或证据，不默认生成无来源最终答案 | MOD-001、MOD-006 | 如未来支持答案生成，必须作为显式独立模式并绑定 Evidence |
| BR-007 | Web 内容一律视为非可信数据，不具有系统指令权 | MOD-005、MOD-006、MOD-009 | 内容携带信任/安全标记，上层消费边界清晰 |
| BR-008 | 所有补搜和内容扩展受 Budget Envelope 与停止条件约束 | MOD-002、MOD-006、MOD-007 | 预算耗尽返回已有结果、未覆盖项和停止原因 |
| BR-009 | 安全与数据治理限制优先于质量、覆盖和 fallback 偏好 | MOD-003、MOD-005、MOD-009 | 禁止外发/域名/Provider 不得被自动降级绕过 |
| BR-010 | 评测结论必须绑定输入数据、策略、Provider 和运行版本 | MOD-007、MOD-008 | 可复现同一次评测条件并解释版本差异 |
| BR-011 | 评测采用确定性指标、人工标注和经人工校准的模型评估组合；单一 LLM Judge 不得作为唯一发布依据 | MOD-008 | 评估器类型和版本可见，关键评测支持人工复核与一致性记录 |
| BR-012 | 运行观测与检索评测拥有独立导航和页面；观测回答“发生了什么”，评测回答“效果是否更好” | MOD-007、MOD-008 | 两类页面数据可互相跳转，但指标语义、权限和工作流不得混合 |

## 8. 需求到模块映射

| req_id | 需求描述摘要 | 归属模块 | 映射理由 | 后续功能任务 |
|---|---|---|---|---|
| REQ-001 | 稳定统一服务契约 | MOD-001 | 调用入口和核心结果语义由接入模块统一拥有 | FEAT-001 |
| REQ-002 | 分层表达 Search、Fetch、Evidence Retrieval | MOD-001 | 能力入口与生命周期是调用方首先感知的产品边界 | FEAT-001 |
| REQ-003 | 可插拔 Provider 与能力声明 | MOD-003 | Provider Profile 和适配边界归 Provider 模块 | FEAT-002 |
| REQ-004 | 按意图、策略和预算路由 | MOD-002、MOD-003、MOD-009 | 查询策略产生选择意图，Provider 模块执行，治理模块施加硬约束 | FEAT-002、FEAT-003、FEAT-009 |
| REQ-005 | Caller Plan 与受控检索级改写 | MOD-002 | 查询责任边界是编排模块核心职责 | FEAT-003 |
| REQ-006 | Search Hit 标准化、去重和融合 | MOD-004 | 候选质量处理模块负责跨源统一排序 | FEAT-004 |
| REQ-007 | URL 正文、片段和获取状态 | MOD-005 | 内容获取和 Web Document 生命周期属于文档处理 | FEAT-005 |
| REQ-008 | 相关性、权威性、时效与多样性重排 | MOD-004 | 属于候选质量处理而非 Provider 私有排序 | FEAT-004 |
| REQ-009 | Evidence 与可定位引用 | MOD-006 | Evidence 是独立业务对象，不等同于文档或 Search Hit | FEAT-006 |
| REQ-010 | 覆盖判断、缺口补搜和停止原因 | MOD-006、MOD-002 | 证据模块判断缺口，编排模块在预算内决定是否执行补搜 | FEAT-003、FEAT-006 |
| REQ-011 | 延迟、调用、内容、Token、费用预算 | MOD-001、MOD-002、MOD-007 | 入口接收预算、编排消耗预算、运营模块记录预算事实 | FEAT-001、FEAT-003、FEAT-007 |
| REQ-012 | 端到端检索运行追踪 | MOD-007、MOD-009 | 追踪由运营模块汇总，记录范围受治理策略控制 | FEAT-007、FEAT-009 |
| REQ-013 | 质量评测与回放 | MOD-008 | 评测样本和评测运行需要独立产品生命周期 | FEAT-008 |
| REQ-014 | 外发、域名、保留和内容安全 | MOD-009、MOD-005 | 治理模块定义约束，内容模块负责执行内容信任边界 | FEAT-005、FEAT-009 |
| REQ-015 | Provider 错误、限流和 fallback | MOD-003、MOD-007 | Provider 模块产生标准状态，运营模块保留诊断事实 | FEAT-002、FEAT-007 |
| REQ-016 | SDK / Tool / MCP 可包装性 | MOD-001 | 所有包装都基于同一核心能力和对象语义 | FEAT-001 |

## 9. 模块到功能任务映射

| module_id | 模块名称 | 功能任务 | 任务边界说明 | 任务生成状态 |
|---|---|---|---|---|
| MOD-001 | API 与检索任务入口 | FEAT-001 统一检索接入与任务生命周期 | 定义调用模式、请求控制、结果/状态和包装兼容边界 | 待生成 |
| MOD-002 | 查询策略与检索编排 | FEAT-003 Caller Plan、受控改写与检索循环 | 定义上下层职责、改写模式、缺口补搜、预算和停止 | 待生成 |
| MOD-003 | Provider 管理与执行 | FEAT-002 Provider 能力、路由执行与韧性 | 定义 Provider Profile、Invocation、能力缺失、错误和 fallback | 待生成 |
| MOD-004 | 候选融合与重排 | FEAT-004 候选标准化、融合与质量重排 | 定义 URL 去重、跨源融合、Rerank 和排序解释 | 待生成 |
| MOD-005 | 内容获取与文档处理 | FEAT-005 Web Document 获取、清洗与片段化 | 定义内容状态、原文/生成内容边界、定位和安全标记 | 待生成 |
| MOD-006 | 证据与引用 | FEAT-006 Evidence 构建、覆盖评估与引用 | 定义 Evidence、Coverage、冲突、未覆盖项和补搜建议 | 待生成 |
| MOD-007 | 运行追踪与运营 | FEAT-007 Retrieval Run 追踪、观测页面、用量与诊断 | 定义运行阶段、状态、降级、成本、总览下钻和保留边界 | 待生成 |
| MOD-008 | 评测与回放 | FEAT-008 评测体系、独立评测页面、数据集与实验对比 | 定义分层指标、评测样本、评估器、离线/线上评测、实验和退化判断 | 待生成 |
| MOD-009 | 策略、安全与数据治理 | FEAT-009 检索策略、安全和数据治理 | 定义外发、域名、Provider、内容信任、保留和隔离规则 | 待生成 |

## 10. 产品模块图

```mermaid
flowchart LR
  AGENT["上层 Agent / API 调用方"]
  MOD001["MOD-001 API 与检索任务入口"]
  MOD002["MOD-002 查询策略与检索编排"]
  MOD003["MOD-003 Provider 管理与执行"]
  MOD004["MOD-004 候选融合与重排"]
  MOD005["MOD-005 内容获取与文档处理"]
  MOD006["MOD-006 证据与引用"]
  MOD007["MOD-007 运行追踪与运营"]
  MOD008["MOD-008 评测与回放"]
  MOD009["MOD-009 策略、安全与数据治理"]

  AGENT --> MOD001
  MOD001 --> MOD002
  MOD002 --> MOD003
  MOD003 --> MOD004
  MOD004 --> MOD005
  MOD005 --> MOD006
  MOD006 --> MOD001
  MOD006 -. "证据缺口与剩余预算" .-> MOD002

  MOD009 -. "策略约束" .-> MOD001
  MOD009 -. "策略约束" .-> MOD002
  MOD009 -. "Provider / 内容约束" .-> MOD003
  MOD009 -. "内容信任约束" .-> MOD005

  MOD001 -. "运行事实" .-> MOD007
  MOD002 -. "运行事实" .-> MOD007
  MOD003 -. "运行事实" .-> MOD007
  MOD004 -. "运行事实" .-> MOD007
  MOD005 -. "运行事实" .-> MOD007
  MOD006 -. "运行事实" .-> MOD007
  MOD007 --> MOD008
```

## 11. Agent 检索任务与模块协作图

```mermaid
sequenceDiagram
  participant Agent as 上层 Agent
  participant Entry as MOD-001 API 与任务入口
  participant Policy as MOD-009 策略与治理
  participant Query as MOD-002 查询策略与编排
  participant Provider as MOD-003 Provider 管理与执行
  participant Rank as MOD-004 候选融合与重排
  participant Content as MOD-005 内容获取与文档处理
  participant Evidence as MOD-006 证据与引用
  participant Ops as MOD-007 运行追踪与运营

  Agent->>Entry: 提交原始问题、可选 Caller Plan、模式与预算
  Entry->>Policy: 取得本次有效策略与约束
  Policy-->>Entry: 返回允许范围、外发与留存约束
  Entry->>Query: 传递不可变原始问题与 Caller Plan
  Query->>Query: 复用 Caller Plan 或执行检索级受控改写
  Query->>Provider: 提交 Derived Query 与选择意图
  Provider-->>Rank: 返回多源候选及 Provider 状态
  Rank-->>Content: 返回去重、融合并选中的 URL
  Content-->>Evidence: 返回 Web Document 与可定位片段
  Evidence->>Evidence: 构建 Evidence 并评估覆盖/冲突
  alt 存在证据缺口且预算允许
    Evidence-->>Query: 返回未覆盖项和补搜建议
    Query->>Provider: 发起不改变研究目标的补充检索
  else 证据充分或预算/策略要求停止
    Evidence-->>Entry: 返回证据包、未覆盖项与停止原因
  end
  Entry-->>Agent: 返回结果、证据、状态和运行引用
  Entry-->>Ops: 汇总可追踪运行事实与用量
```

## 12. 新项目与迭代处理规则

| 场景 | 处理方式 |
|---|---|
| 当前新项目 | 先确认本产品架构，再生成 PRD、FEAT、API 规格和验收标准。 |
| 新增 Provider | 默认归入 MOD-003；若只新增适配而不改变模块职责，不新建产品模块。 |
| 新增查询改写算法 | 默认归入 MOD-002；不得借此把上层研究目标拆解迁入系统。 |
| 新增内容获取方式 | 默认归入 MOD-005；不得改变登录、付费墙和站点政策边界。 |
| 新增最终答案/报告生成 | 先做产品架构变更评审；当前 MOD-006 只负责证据和引用，不默认承担最终答案。 |
| 新增垂直自有索引 | 作为 MOD-003 的 Provider 评估；只有改变产品边界时才新增模块。 |
| 新增管理 UI | MOD-007 运行观测与 MOD-008 检索评测必须各自拥有独立导航和页面；其他管理页面仍需从功能任务推导，页面不自动成为新产品模块。 |

## 13. 产品架构决策表

| decision_id | 决策项 | 当前建议 | 可选动作 | 用户选择 | 影响范围 |
|---|---|---|---|---|---|
| ARCH-DEC-001 | 核心能力入口 | 分离快速搜索、URL 内容获取、证据增强检索，共享统一任务与结果语义 | 接受 / 合并入口 / 只保留搜索 / 其他 | 已确认 | MOD-001、OBJ-001、OBJ-002 |
| ARCH-DEC-002 | 查询职责边界 | 上层 Agent 负责研究目标/子问题；系统负责检索级改写与补搜 | 接受 / 调整 | 已由用户在 Analysis 确认 | MOD-002、BR-001、REQ-005 |
| ARCH-DEC-003 | 默认输出边界 | 证据优先，不默认生成最终答案 | 接受 / 增加独立答案模块 / 放入 MOD-006 / 其他 | 已确认 | MOD-001、MOD-006、BR-006 |
| ARCH-DEC-004 | Provider 策略 | 支持开源自托管与商业 Provider 混合；部署策略可禁用外部 Provider | 接受 / 仅自托管 / 仅商业 / 其他 | 已确认 | MOD-003、MOD-009 |
| ARCH-DEC-005 | 通用 Web Index | 不在当前产品范围；外部索引和自有垂直索引统一作为 Provider | 接受 / 纳入通用索引 / 其他 | 已确认 | MOD-003、产品范围 |
| ARCH-DEC-006 | 模块数量与划分 | 采用 9 个产品模块：6 个检索主链路 + 3 个横向管理模块 | 接受 / 合并模块 / 拆分模块 / 重命名 / 其他 | 已确认并补充页面约束 | 全部 MOD / FEAT |
| ARCH-DEC-007 | 评测能力定位 | MOD-008 是核心产品模块，不作为项目外部脚本；参考主流 IR/RAG/Agent Eval 方法建设 | 接受 / 降级为内部工具 / 其他 | 已确认 | REQ-013、FEAT-008 |
| ARCH-DEC-008 | 管理 UI | 运行观测和检索评测必须拥有独立导航与页面；两者可互相跳转但不合并工作流 | 接受 / 调整页面范围 / 其他 | 已确认 | MOD-007、MOD-008、SCR-001 至 SCR-005 |

### 13.1 评测体系建设约束

| eval_layer | 评测层级 | 核心问题 | 指标/方法类别 | 主流参考 |
|---|---|---|---|---|
| EVAL-L1 | 检索召回与排序 | 是否召回正确来源并排在合适位置 | nDCG@K、MRR、Recall@K、Precision@K、成功命中率、分桶对比 | BEIR 的多数据集 IR 评测与标准排序指标 |
| EVAL-L2 | 内容与证据 | 页面是否成功获取，片段是否相关且足以支持问题 | 获取成功率、Context Precision/Recall、噪声敏感度、证据覆盖率、引用正确性/完整性 | Ragas 的 RAG 指标体系；检索证据自定义规则 |
| EVAL-L3 | 检索循环 | 改写、Provider 选择、补搜和停止是否有效 | Caller Plan 保真、查询改写有效率、工具/Provider 选择准确性、子问题覆盖、停止合理性、预算效率 | Agent/tool-use 评测与 DeepResearch Bench 的研究过程/引用思路 |
| EVAL-L4 | 运行质量 | 在真实运行中是否稳定、及时和成本可控 | 延迟、错误、部分成功、fallback、抓取失败、Token/费用、来源新鲜度 | OpenTelemetry 可关联 trace/metric/log；主流 AI Observability 产品实践 |
| EVAL-L5 | 可选生成结果 | 仅当未来启用答案/报告能力时，生成是否被证据支持 | Faithfulness、事实正确性、引用支持、完整性、指令遵循、可读性 | Ragas、DeepResearch Bench；当前不作为核心输出指标 |

评测工作流约束：

1. 离线评测以版本化 Dataset、Evaluation Case、参考来源/qrels/证据标注和 Experiment 为核心。
2. 线上评测以真实 Retrieval Run 抽样、规则检测、无参考指标、人工反馈和异常聚类为核心。
3. 线上失败样本应能加入离线数据集；候选策略必须在同一数据集上与当前基线成对比较。
4. 确定性指标优先；语义判断采用人工标注或经人工校准的 LLM Judge，并记录评估器、模型和提示词版本。
5. 禁止只报告单个总体分数；必须按语言、查询意图、时效性、来源类型、难度和失败类型分桶。
6. 质量、延迟、稳定性与成本联合评估；发布门禁不得以提高单一质量指标为由忽略显著成本或尾延迟退化。
7. 时间敏感样本必须记录有效时间和参考来源快照日期，避免将知识变化误判为系统退化。

## 14. 产品架构 Delta 记录

| architecture_delta_id | change_id | 变更内容 | 是否改变模块边界 | 评审方式 | 结果 | 说明 |
|---|---|---|---|---|---|---|
| 无 | 无 | 新建 PRODUCT-ARCH-001 | 是（首次建立） | product-architecture-human-review | pending | 首次产品架构必须人工评审 |

## 15. Product Architecture Review Gate

| 字段 | 内容 |
|---|---|
| review_gate | product-architecture-human-review |
| review_type | human_review |
| review_status | approved |
| must_stop | yes |
| user_decision_required | yes |
| approval_evidence | APR-002 |
| suggested_decisions | 接受 / 修改 / 合并模块 / 拆分模块 / 重命名模块 / 补充对象 / 重新生成 / 其他 |

## 16. Product Architecture Delta Review

| check_id | 检查项 | 结果 | 问题 | 修复动作 |
|---|---|---|---|---|
| CHECK-ARCH-DELTA-001 | 是否新增/删除/合并/拆分 MOD | pending | 首次架构，不适用 Delta | 初次人工评审 |
| CHECK-ARCH-DELTA-002 | 是否改变模块职责或上下游边界 | pending | 首次架构，不适用 Delta | 初次人工评审 |
| CHECK-ARCH-DELTA-003 | 是否记录 ARCH-DELTA-xxx | pending | 尚无 change-run | 无 |
| CHECK-ARCH-DELTA-004 | 是否同步基线 CHG 影响范围 | pending | 尚未生成 baseline | 后续 baseline 节点处理 |

## 17. 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-ARCH-001 | 证据增强检索是否为独立核心能力？ | MOD-001、MOD-002、MOD-006 | 已确认：是 |
| Q-ARCH-002 | 是否坚持默认不生成最终答案？ | MOD-001、MOD-006 | 已确认：是；未来作为显式独立能力评审 |
| Q-ARCH-003 | 是否将评测与回放作为正式产品模块？ | MOD-008 | 已确认：是，并参考主流方案建设分层评测体系 |
| Q-ARCH-004 | 是否需要管理 UI？ | MOD-007、MOD-008 | 已确认：运行观测和检索评测分别拥有独立页面 |
