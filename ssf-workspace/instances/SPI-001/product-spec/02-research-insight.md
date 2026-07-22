# 02 产品调研与洞察报告

> 本文档把用户输入、市场替代方案和开源实现调研转化为设计洞察。它用于需求分析，不是供应商选型结论或研发执行规格。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | RESEARCH-001 |
| instance_id | SPI-001 |
| version | v0.2 |
| base_analysis_input | ANALYSIS-INPUT-001 |
| product_name | Agent Web Search Infrastructure |
| generated_at | 2026-07-22 |
| input_sources | 用户当前指令 / 历史讨论 / 当前工作区检查 / 官方产品文档 / 官方开源仓库 |
| target_output | 为需求分析、产品架构、API 产品规格、功能任务与验收提供输入 |
| review_gate | analysis-human-review |
| review_status | approved |

## 1. 项目基本描述

| 字段 | 内容 |
|---|---|
| 产品 / 项目名称 | Agent Web Search Infrastructure（暂定） |
| 产品形态 | API-first 基础设施服务；后续可包装多语言 SDK |
| 业务领域 | Agent 基础设施 / Web 信息检索 / 证据检索 |
| 目标客户 / 使用用户 | Agent 应用开发团队；直接用户包括 Agent 开发者、平台工程师、运维和质量评测人员（待确认） |
| 当前业务现状 | 从零开始；已有 RSS 搜索质量不满意的背景，但没有代码、日志、评测集或正式服务等级 |
| 本次设计目标 | 定义一个不绑定单一搜索供应商、能持续优化质量并向 Agent 返回可追踪证据的基础设施产品 |
| 已有系统 / 旧流程 / 替代方案 | RSS；调用单一搜索 API；SearXNG；Brave；Tavily；Exa；Firecrawl；开源 Deep Research Agent |
| 已知约束 | API 优先；SDK 后置；首版不应以自建通用 Web 索引为前提（建议，待确认） |
| 输入材料清单 | ANALYSIS-INPUT-001、MAT-001 至 MAT-003、SRC-001 至 SRC-106 |

## 2. 调研目标

- 验证“高质量 Web Search”到底需要哪些可分离能力，而不是把它等同为某个供应商 API。
- 区分可直接复用的开源组件、可接入的商业 Provider，以及必须由本产品自研的核心能力。
- 识别 Agent 调用方、平台运营方和质量评测方的不同任务。
- 明确产品应返回“搜索结果”“可消费正文”“证据包”还是“最终答案”。
- 找出首版不应承担的高成本范围，尤其是通用 Web 爬虫与独立索引。

## 3. 用户需求调研

### 3.1 调研对象与资料来源

| source_id | 来源类型 | 对象 / 资料 | 获取方式 | 可信度 | 备注 |
|---|---|---|---|---|---|
| SRC-001 | 产品发起人输入 | 当前用户指令 | 对话 | 高 | 明确 API-first 和从零设计 |
| SRC-002 | 产品发起人历史反馈 | 《WebSearch 优化方案》 | 对话记录 | 高 | 明确 RSS 质量不满意及目标方向 |
| SRC-003 | 现状资料 | 当前工作区 | 只读检查 | 高 | 未发现代码和规格资产 |
| SRC-101 | 官方文档 | SearXNG Search API | 官方文档 | 高 | https://docs.searxng.org/dev/search_api.html |
| SRC-102 | 官方文档 | Brave Search API | 官方文档 | 高 | https://api-dashboard.search.brave.com/documentation |
| SRC-103 | 官方文档 | Tavily APIs | 官方文档 | 高 | https://docs.tavily.com/documentation/api-reference/introduction |
| SRC-104 | 官方文档 | Exa Search / Contents | 官方文档 | 高 | https://exa.ai/docs/reference/search |
| SRC-105 | 官方仓库 | Firecrawl | 官方 GitHub | 高 | https://github.com/firecrawl/firecrawl |
| SRC-106 | 官方仓库 | GPT Researcher / Open Deep Research | 官方 GitHub | 高 | https://github.com/assafelovic/gpt-researcher；https://github.com/langchain-ai/open_deep_research |

### 3.2 用户原始需求与观察记录

| raw_need_id | 来源 | 用户原话 / 观察事实 | 发生场景 | 当前处理方式 | 初步判断 |
|---|---|---|---|---|---|
| RAW-001 | SRC-001 | “从0开始设计” | 新产品定义 | 尚无正式产品规格 | 真实约束 |
| RAW-002 | SRC-001 | “可以提供api 可以包装调用sdk这种 先实现api就行” | Agent 接入基础设施 | 仅有方向性讨论 | 真实需求 |
| RAW-003 | SRC-002 | RSS 搜索信息质量不满意 | Agent 获取网络信息 | RSS 召回与摘要 | 真实问题，不应直接翻译成“换一家 API” |
| RAW-004 | SRC-002 | 希望寻找开源实现并判断复刻难度 | 基础设施技术选型 | 讨论 SearXNG、Firecrawl 等 | 真实需求，需要明确复用/自研边界 |
| RAW-101 | SRC-101 | SearXNG 提供简单 HTTP Search API并聚合搜索引擎 | 自托管召回 | 由下游引擎提供结果 | 能力事实 |
| RAW-102 | SRC-102 | Brave 提供独立索引及 Web/News 等搜索能力 | 商业召回 | 直接调用 API | 能力事实 |
| RAW-103 | SRC-103 | Tavily 同时提供 Search、Extract、Crawl、Map、Research | Agent Web 工具 | 单供应商一体化 | 能力事实 |
| RAW-104 | SRC-104 | Exa Search 可返回内容/highlights，Contents 支持网页、动态内容和 PDF 清洗 | 搜索与内容读取 | 单供应商一体化 | 能力事实 |
| RAW-105 | SRC-105 | Firecrawl 是可自托管的 Web 搜索、抓取和交互 API | 页面内容获取 | 开源组件或托管服务 | 能力事实 |
| RAW-106 | SRC-106 | 开源 Research Agent 已实现规划、并行搜索、汇总、引用和评测接入 | 深度研究 | 以 Agent/Harness 运行 | 能力事实 |

### 3.3 用户角色

| user_role_id | 用户角色 | 目标 | 痛点 | 典型使用场景 |
|---|---|---|---|---|
| ROLE-001 | 产品发起人 / 平台负责人 | 建立可长期演进的 Agent Web Search 基础设施 | 不清楚复用边界、建设难度和产品核心资产 | 定义产品范围、供应商策略和质量目标 |
| ROLE-002 | Agent 应用开发者 | 通过稳定接口获得与问题相关、可引用的 Web 信息 | 每个 Agent 重复接入搜索、抓取、去重和重排；供应商格式不一致 | 在 Agent Tool 中调用快速搜索或证据检索 |
| ROLE-003 | Agent 平台工程师 | 配置 Provider、模型、策略、预算与降级 | 单一供应商锁定；失败模式不透明；策略散落在应用代码 | 为不同 Agent/任务配置检索策略 |
| ROLE-004 | 系统运营 / SRE | 保证服务稳定、成本受控、问题可诊断 | 外部 Provider 超时、限流、抓取失败和成本波动 | 查看单次请求轨迹、失败和成本，执行降级 |
| ROLE-005 | 检索质量评测人员 | 量化比较版本、Provider 和策略 | 没有固定评测集时，质量只能凭主观感受判断 | 离线回放查询并比较相关性、证据覆盖和成本 |
| ROLE-006 | 调用 Agent | 在有限上下文和预算内获得结构化结果 | 结果重复、正文缺失、来源不可靠、引用不可定位 | 自主决定继续搜索、读取页面或生成答案 |

### 3.4 用户痛点

| pain_id | 用户痛点 | 发生场景 | 当前替代方案 | 严重程度 | 对产品设计的影响 |
|---|---|---|---|---|---|
| PAIN-001 | RSS 不是开放 Web 索引，召回覆盖与排序不满足通用查询 | Agent 搜索 | RSS / Feed 聚合 | 高 | 必须支持通用搜索 Provider；RSS 仅作为垂直/监控来源 |
| PAIN-002 | 搜索结果摘要不足以成为可靠证据 | Agent 回答事实和技术问题 | 直接把 title/snippet 交给模型 | 高 | 需要正文获取、内容清洗、片段定位和抓取状态 |
| PAIN-003 | 不同供应商数据格式、分数和过滤能力不一致 | 多 Provider 接入 | 每个 Agent 单独适配 | 高 | 需要统一请求/结果模型和 Provider 能力声明 |
| PAIN-004 | 单次搜索难以覆盖复杂问题，且无证据充分性判断 | 复杂研究查询 | 搜索一次后总结 | 高 | 需要受预算约束的查询改写、补搜和停止条件 |
| PAIN-005 | “效果不好”无法被稳定复现和回归 | 质量优化 | 人工试几个问题 | 高 | 评测与回放是核心产品能力，不是上线后的附属工具 |
| PAIN-006 | 搜索、抓取和模型成本不可预测 | 高并发 Agent | 固定调用链 | 中高 | 请求必须携带预算/深度，系统需要成本与延迟轨迹及降级 |
| PAIN-007 | 外部 Web 内容可能含提示注入、有害内容或敏感信息 | Agent 消费网页 | 原样送入模型 | 高 | 内容与指令隔离、来源元数据、安全过滤必须进入产品约束 |

### 3.5 典型场景

| scenario_id | 场景名称 | 参与角色 | 场景描述 | 用户期望结果 | 后续影响 |
|---|---|---|---|---|---|
| SCN-001 | Agent 快速搜索 | ROLE-002、ROLE-006 | Agent 在单轮推理中查询一个事实或主题 | 在严格延迟预算内返回去重、排序、带来源的结果 | 需要同步、低延迟搜索能力 |
| SCN-002 | Agent 获取页面正文 | ROLE-002、ROLE-006 | Agent 已知 URL 或从搜索结果选择 URL | 获得干净正文、关键片段、内容时间与抓取状态 | 需要独立内容获取能力 |
| SCN-003 | Agent 证据增强检索 | ROLE-002、ROLE-006 | 问题需要多来源核对或若干子问题 | 返回覆盖问题要点、来源多样且可引用的证据包 | 需要规划、融合、Rerank、证据评估和受控补搜 |
| SCN-004 | Provider 配置与故障降级 | ROLE-003、ROLE-004 | 某搜索源超时、限流或质量下降 | 请求自动转向可接受替代源，并保留可诊断记录 | 需要路由、健康状态与降级规则 |
| SCN-005 | 检索质量回归 | ROLE-005、ROLE-003 | 新 Provider 或排序策略准备发布 | 能与现有版本及 RSS 基线比较，识别质量/成本退化 | 需要版本化评测集、可重复执行和对比结果 |
| SCN-006 | 企业安全调用 | ROLE-003、ROLE-004 | Agent 查询可能包含业务敏感上下文 | 可控制日志、外发 Provider、域名和内容保留策略 | 需要策略与治理能力 |

## 4. 市场 / 行业背景

| 观察项 | 内容 | 对产品设计的影响 | 关联洞察 ID |
|---|---|---|---|
| 行业趋势 | Agent 搜索产品正从单一 Search 端点扩展到 Search、Extract、Crawl、Research 的组合 | 产品必须定义分层能力，不能把所有行为塞进一个含糊的 `web_search` | INS-001 |
| 供应格局 | 独立索引商业 API、自托管元搜索、抓取基础设施和 Research Harness 分属不同层 | Provider 抽象需要按能力类型建模；不能把搜索源和内容抓取器视为同一接口 | INS-002 |
| 用户行为变化 | Agent 而不是人类搜索用户直接消费结果，对结构、上下文预算和证据定位更敏感 | 返回模型必须机器优先、可裁剪、可续跑、可解释 | INS-003 |
| 技术机会 | 开源研究 Agent 和公开评测基准提供了检索循环与评测参考 | 可复用思想与测试方法，但基础设施仍需独立生命周期和稳定契约 | INS-004 |
| 风险环境 | Web 内容不可信，外部 Provider 受限流、条款、区域与可用性影响 | 安全、合规、可替换和降级是核心非功能需求 | INS-005 |

## 5. 竞品与替代方案分析

### 5.1 竞品列表

| competitor_id | 竞品名称 | 类型 | 参考理由 | 主要参考范围 |
|---|---|---|---|---|
| COMP-001 | SearXNG | 开源元搜索 / 替代组件 | 自托管、统一 Search API、多引擎聚合 | 搜索召回 Provider |
| COMP-002 | Brave Search API | 商业独立索引 | 原始搜索召回、时效和语言过滤 | 通用 Web Search Provider |
| COMP-003 | Tavily | 商业 Agent Web API | Search/Extract/Crawl/Map/Research 一体化 | 产品能力标杆和可选 Provider |
| COMP-004 | Exa | 商业语义搜索与内容 API | 自然语言检索、contents/highlights | 语义召回与内容获取 Provider |
| COMP-005 | Firecrawl | 开源 Web 获取基础设施 | 抓取、清洗、爬取、交互和自托管 | 内容获取 Provider |
| COMP-006 | GPT Researcher | 开源 Research Agent | 规划、并行搜集、引用和报告 | Research Harness 参考 |
| COMP-007 | LangChain Open Deep Research | 开源 Research Agent | 多模型、多搜索工具、MCP、公开评测流程 | Research Loop 与评测参考 |
| COMP-008 | Agent 内部直连搜索工具 | 自建替代方案 | 接入最快、无独立平台 | 现状基线 |

### 5.2 能力与边界对比

| 对比项 | 我们的目标 | SearXNG | Tavily / Exa | Firecrawl | Open Deep Research 类 | 可借鉴点 / 风险 |
|---|---|---|---|---|---|---|
| 统一 Agent API | 与 Provider 无关、稳定、机器可消费 | 主要统一搜索引擎结果 | 有自有 API 模型 | 侧重 Web 获取 | 常以 Agent/Graph 运行 | 我们应拥有稳定契约，Provider 只是插件 |
| 搜索召回 | 多源、按意图路由 | 强项，但依赖下游引擎稳定性 | 强项，商业托管 | 可搜索但不是唯一核心 | 通常依赖外部搜索工具 | 召回层必须可替换并有能力声明 |
| 正文获取 | 分级抓取、清洗、定位 | 不覆盖 | 内建或可选 | 强项 | 通过工具完成 | 搜索与抓取必须解耦但能协作 |
| 融合与去重 | 跨 Provider 的可解释融合 | 有元搜索层聚合 | 供应商内部完成，外部不可控 | 非核心 | 实现差异较大 | 统一层应保留候选来源和融合解释 |
| Rerank 与证据 | 面向问题重排、证据片段可定位 | 不覆盖 | 部分内建 | 内容提取为主 | 研究过程包含筛选/总结 | 这是本产品的核心差异化之一 |
| 受控补搜 | 有预算和停止条件 | 不覆盖 | Research 类 API 可覆盖 | 不覆盖 | 强项 | 可借鉴 Harness，但要纳入服务生命周期和预算 |
| 评测与回归 | 内建、可版本化 | 不覆盖 | 外部不可完全观察 | 不覆盖 | 部分项目提供基准接入 | 评测必须属于核心产品能力 |
| 自托管与治理 | 按策略支持外部/内部混合 | 支持 | 主要托管 | 支持开源自托管 | 支持自托管 | 不应承诺所有 Provider 都能完全离线工作 |

### 5.3 API/交互观察

| insight_id | 观察 | 可借鉴交互 | 对产品规格的影响 | 关联入口建议 |
|---|---|---|---|---|
| INS-COMP-001 | 商业产品倾向将 search、extract、crawl、research 分成不同能力 | 使用清晰的能力入口和不同延迟/成本语义 | 不设计成只有一个不透明的万能接口 | API-Search / API-Fetch / API-Research（概念名） |
| INS-COMP-002 | Search 接口通常支持语言、地区、时间、域名和安全过滤 | 用统一策略表达通用过滤，并暴露 Provider 实际支持程度 | 请求模型需要“要求/偏好/不支持处理”语义 | API-Search |
| INS-COMP-003 | Research 过程耗时和步骤数明显高于普通搜索 | 使用异步任务、状态、取消与部分结果 | 不能强迫所有调用走长任务 | API-Research |
| INS-COMP-004 | Agent 更需要 highlights 和可定位内容，而非整页无差别文本 | 返回证据片段、来源、定位与抓取状态 | 内容预算和引用定位是一级字段 | API-Fetch / API-Research |

## 6. 调研洞察汇总

| insight_id | 洞察 | 来源 | 证据 ID | 产品设计影响 | 可能转化方向 |
|---|---|---|---|---|---|
| INS-001 | 高质量 Web Search 是分层检索流水线，不是单一 Provider 调用 | 用户反馈 + COMP-001 至 COMP-007 | RAW-003、RAW-101 至 RAW-106 | 需要拆分召回、内容、融合、证据和评测能力 | 产品架构 / 功能 / 验收 |
| INS-002 | 可复用组件覆盖“搜索”或“抓取”或“Research Harness”，但没有一个天然满足我们的完整基础设施边界 | 竞品对比 | COMP-001 至 COMP-007 | 产品核心应是统一契约、编排、质量与治理，而非重复实现所有底层组件 | 模块 / 规则 |
| INS-003 | API 契约必须由本产品拥有，Provider 不能把专属字段和分数直接泄漏为核心语义 | 多 Provider 能力差异 | RAW-101 至 RAW-105 | 需要统一规范、能力声明和原始元数据扩展区 | API 产品规格 / 验收 |
| INS-004 | 搜索摘要不等于证据；搜索结果与抓取内容需要分开记录来源和状态 | 用户问题 + Exa/Firecrawl 能力 | PAIN-002、RAW-104、RAW-105 | 结果模型需要 SearchHit、Document、Evidence 等不同对象 | 对象 / 功能 / 验收 |
| INS-005 | 证据优先比默认生成最终答案更适合作为通用 Agent 基础设施边界 | Agent 调用模式分析 | SCN-001 至 SCN-003 | 默认返回结构化证据；生成式总结可选，避免与上层 Agent 重复推理 | 范围 / 产品决策 |
| INS-006 | 质量优化必须建立可重复评测，而不是只凭更换 Provider 后的主观感受 | PAIN-005 + Open Deep Research 评测实践 | COMP-007、SCN-005 | 评测集、指标、回放和版本对比需进入核心能力 | 功能 / 验收 |
| INS-007 | 查询类型决定最佳 Provider、来源权威策略和时效要求 | 历史讨论 + Provider 能力差异 | PAIN-001、SCN-001、SCN-003 | 需要查询意图、策略模板和垂直 Provider 扩展 | 规则 / 模块 |
| INS-008 | 受控补搜的价值来自证据缺口，而不是固定多搜几轮 | Deep Research Harness 对比 | RAW-106、PAIN-004 | Research 模式需要子问题覆盖、预算和停止原因 | 流程 / 验收 |
| INS-009 | 外部 Web 和外部 Provider 都是不可信/不稳定边界 | 风险分析 | PAIN-006、PAIN-007 | 安全隔离、策略、超时、限流、追踪和降级是核心需求 | 规则 / 验收 |
| INS-010 | 自建通用 Web 索引会把产品重心转为搜索引擎公司，不符合当前收益/难度比 | 能力分层和开源替代分析 | COMP-001、COMP-002 | 将独立通用索引明确排除；未来只考虑垂直索引 Provider | 范围 / 产品架构 |
| INS-011 | 查询能力需要双层职责：上层 Agent 决定研究目标与语义级子问题，本系统负责检索级改写、扩展和 Provider 适配 | 用户澄清与确认 | FACT-006 | 防止重复规划、语义漂移和 Provider 耦合；系统必须保留原始查询与改写轨迹 | 边界 / 规则 / 验收 |

## 7. 洞察到需求的输入映射

| insight_id | 用户问题 / 业务问题 | 可能的产品能力 | 影响下游文档 |
|---|---|---|---|
| INS-001、INS-002 | 现成组件能力碎片化 | 分层 Web Retrieval Capability 与 Provider 插件体系 | 需求分析 / 产品架构 |
| INS-003 | 供应商模型不一致且可能锁定 | 统一请求、统一结果、能力声明、扩展元数据 | 产品架构 / API 规格 |
| INS-004、INS-005 | snippet 不足且上层 Agent 需要证据 | 内容获取、证据对象、引用定位、Token 预算 | 功能任务 / 验收 |
| INS-006 | 无法客观判断质量是否改善 | 数据集、离线评测、回放、版本比较 | 功能任务 / 测试 |
| INS-007、INS-008 | 不同查询和复杂问题需要不同策略 | 意图路由、查询改写、融合、证据评估、受控补搜 | 产品架构 / 规则 |
| INS-009 | Provider 和 Web 内容不稳定、不可信 | 策略治理、安全过滤、可观测、降级、预算 | 产品架构 / 验收 |
| INS-010 | 自建通用索引成本过高 | Provider 化外部/垂直索引，排除通用索引建设 | 范围 / 决策 |
| INS-011 | 上层任务规划与底层检索改写容易职责重叠 | Caller Query Plan、受控 Query Rewrite、Exact 模式和改写轨迹 | 产品架构 / 规则 / 验收 |

## 8. 关键假设与待验证问题

| assumption_id | 假设 | 影响范围 | 验证方式 | 未验证风险 |
|---|---|---|---|---|
| ASM-001 | 主要消费者是多个异构 Agent，而非单一 Runtime | API 通用性 | 盘点计划接入的 Agent 框架和调用模式 | 可能过度抽象或遗漏 Infinity Agent 约束 |
| ASM-002 | 商业 Provider 可以作为可选能力 | Provider 和部署 | 确认采购、网络和数据外发政策 | 若必须完全自托管，召回质量和稳定性方案会显著变化 |
| ASM-003 | 默认返回证据而非最终答案 | 产品边界 | 用 20 个真实 Agent 任务验证上层消费方式 | 若调用方强依赖直接答案，需要引入模型与报告生命周期 |
| ASM-004 | 中英文技术和事实查询是首批核心流量 | 路由和评测 | 收集真实查询样本并分类 | 错误分布会使 Provider 选型和指标失真 |
| ASM-005 | API 首版无需管理控制台 | UI 范围 | 确认运维是否可通过配置和日志完成 | 若运营角色必须自助配置，仍需要最小管理面 |

## 9. 不进入后续设计的内容

| item_id | 内容 | 不采用原因 |
|---|---|---|
| DROP-001 | 首版自建全互联网爬虫、链接图和独立通用 Web 索引 | 工程成本与产品核心价值不匹配；已有可接入搜索 Provider |
| DROP-002 | 把 RSS 完全删除 | RSS 对已知站点订阅、新闻和变更监控仍有价值，应作为垂直 Provider |
| DROP-003 | 直接复刻 Tavily/Exa 的专有 Web Index | 核心资产不可由应用层代码等价复刻，且无必要 |
| DROP-004 | 将某一个开源 Deep Research 项目直接作为唯一核心 | 其产品边界通常是 Research Agent/应用，不是稳定、框架无关的基础设施契约 |
| DROP-005 | 首版建设面向终端用户的通用搜索页面 | 用户已明确 API 优先；终端 UI 不支撑当前核心目标 |
| DROP-006 | 在没有评测集的情况下承诺固定“高质量”百分比 | 缺乏查询分布和标注基线，目标不可验证 |

## 10. Analysis Review Gate

| 字段 | 内容 |
|---|---|
| review_gate | analysis-human-review |
| review_type | human_review |
| review_status | approved |
| must_stop | yes |
| user_decision_required | yes |
| approval_evidence | APR-001 |
| suggested_decisions | 接受 / 修改 / 补充信息 / 重新生成 / 其他 |
