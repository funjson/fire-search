# 06 功能任务规格文档

> 本文档以功能任务为单位定义流程、规则、权限、页面、验收和测试关注点，供架构、研发、测试和前端实现消费。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | FEATURE-SPEC-001 |
| instance_id | SPI-001 |
| version | v0.1 |
| base_requirement_analysis | REQ-ANALYSIS-001 v0.2 |
| base_product_architecture | PRODUCT-ARCH-001 v0.2 / APR-002 |
| base_prd | PRD-001 |
| generated_at | 2026-07-22 |
| review_gate | feature-spec-auto-review |
| review_status | auto_checked |

## 1. 功能任务总览

| feature_id | 功能任务名称 | 功能目标 | 归属模块 | 关联 PRD 目标 | 关联页面 | 状态 |
|---|---|---|---|---|---|---|
| FEAT-001 | 统一检索接入与任务生命周期 | 提供 Search、Fetch、Evidence Retrieval 的统一调用和状态语义 | MOD-001 | GOAL-001、GOAL-003 | SCR-000 | 已定义 |
| FEAT-002 | Provider 能力、路由执行与韧性 | 统一 Provider 能力、调用状态和 fallback | MOD-003 | GOAL-002 | SCR-002 | 已定义 |
| FEAT-003 | Caller Plan、受控改写与检索循环 | 明确上下层职责并在预算内优化查询 | MOD-002 | GOAL-003 | SCR-002 | 已定义 |
| FEAT-004 | 候选标准化、融合与质量重排 | 提升结果相关性、去重和来源多样性 | MOD-004 | GOAL-004 | SCR-002 | 已定义 |
| FEAT-005 | Web Document 获取、清洗与片段化 | 将 URL 转换为可消费、可定位的内容 | MOD-005 | GOAL-005 | SCR-002 | 已定义 |
| FEAT-006 | Evidence 构建、覆盖评估与引用 | 返回可验证证据、冲突和未覆盖项 | MOD-006 | GOAL-006 | SCR-002 | 已定义 |
| FEAT-007 | Retrieval Run 追踪、观测页面与诊断 | 从总体运行质量下钻到单次检索全过程 | MOD-007 | GOAL-007 | SCR-001、SCR-002 | 已定义 |
| FEAT-008 | 分层评测体系、数据集与实验对比 | 建立离线/线上评测闭环和发布门禁 | MOD-008 | GOAL-008 | SCR-003、SCR-004、SCR-005 | 已定义 |
| FEAT-009 | 检索策略、安全和数据治理 | 约束查询外发、来源、内容信任、保留和权限 | MOD-009 | GOAL-009 | SCR-001 至 SCR-005 | 已定义 |

---

# FEAT-001 统一检索接入与任务生命周期

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-001 |
| feature_name | 统一检索接入与任务生命周期 |
| related_goal | GOAL-001、GOAL-003 |
| related_requirement | REQ-001、REQ-002、REQ-011、REQ-016 |
| related_insight | INS-003、INS-005、INS-011 |
| related_module | MOD-001 |
| target_roles | ROLE-002、ROLE-003、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / SDK 与 Tool 包装开发者 |

## 2.2 功能目标

- 用户目标：调用方用同一组稳定语义完成快速搜索、URL Fetch 和证据增强检索。
- 业务目标：把 Provider 与上层 Agent 解耦，使 SDK、MCP 和 Tool 从同一事实源派生。
- 完成结果：请求获得明确的结果对象、运行引用、预算消耗、停止原因和成功/部分成功/降级/拒绝/失败状态。

## 2.3 用户故事

```text
As a Agent 应用开发者
I want to 通过稳定契约选择检索模式并传入问题、Caller Plan、预算与策略
So that 不需要理解每个 Provider 的私有字段也能可靠消费结果和状态
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 调用方身份和适用策略可被识别；选择的检索模式存在 |
| 后置条件 | 形成 OBJ-011 Retrieval Run；返回与模式一致的结果或标准拒绝/失败；原始输入保持不可变 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F001-001 | Retrieval Mode | 调用方 | 是 | quick_search / fetch / evidence_retrieval |
| IN-F001-002 | 原始问题或 URL | 调用方 | 是 | Fetch 使用 URL；其他模式使用问题 |
| IN-F001-003 | Caller Query Plan | 调用方 | 否 | 上层 Agent 已规划的子问题/查询 |
| IN-F001-004 | Budget Envelope | 调用方 + 平台策略 | 否 | 调用方偏好不得超过平台上限 |
| IN-F001-005 | Retrieval Policy 引用与偏好 | 调用方 / 平台 | 否 | 语言、时效、来源、内容量等 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F001-001 | 模式对应结果 | API 结果 | Search Hit / Web Document / Evidence Bundle |
| OUT-F001-002 | Retrieval Run 引用 | API 结果 | 支持观测与评测关联 |
| OUT-F001-003 | 运行状态与停止原因 | API 结果 | 区分完整、部分、降级、拒绝和失败 |
| OUT-F001-004 | 用量与剩余/耗尽预算摘要 | API 结果 | 仅返回允许披露的维度 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 调用 Agent | 提交模式、原始问题/URL、可选 Caller Plan 和预算 | 形成不可变 Retrieval Request | SCR-000 / CMP-000 |
| 2 | 系统 | 应用身份、策略和模式校验 | 请求被允许、拒绝或约束 | SCR-000 / CMP-000 |
| 3 | 系统 | 创建 Retrieval Run 并交由对应模块处理 | 各阶段产生可追踪结果 | SCR-002 / CMP-RUN-001 |
| 4 | 系统 | 汇总模式对应结果、状态、停止原因与用量 | 形成统一结果封装 | SCR-000 / CMP-000 |
| 5 | 调用 Agent | 按状态消费完整或部分结果 | 可继续推理、调整预算或停止 | SCR-000 / CMP-000 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-001-A | mode=quick_search | 执行受控查询、Provider 搜索和候选处理，不强制抓取全部正文 | Search Hit 列表 | BR-006、BR-008 |
| FLOW-001-B | mode=fetch | 对指定 URL 执行内容获取与文档处理 | Web Document 或明确失败 | BR-002、BR-007 |
| FLOW-001-C | mode=evidence_retrieval | 在预算内执行召回、内容、Evidence 和覆盖循环 | Evidence Bundle、未覆盖项、停止原因 | BR-006、BR-008 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F001-001 | 模式与输入不匹配 | 拒绝创建有效检索阶段 | 返回字段级校验错误 | 修正请求 | AC-002 |
| EX-F001-002 | 治理策略拒绝 | 不调用任何被禁止外部能力 | 返回拒绝原因和适用策略引用 | 改用允许策略或取得授权 | AC-003 |
| EX-F001-003 | 预算在完成前耗尽 | 停止新调用，保留已有有效结果 | 返回 partial/degraded、未完成项和停止原因 | 提交新请求或增加允许预算 | AC-004 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-004 | 状态 | 任一阶段非完整成功 | 必须区分 success / partial / degraded / rejected / failed | 输出真实终态 | 显示具体停止/降级原因 | 不把部分结果伪装为成功 |
| BR-005 | 数据 | 创建请求 | original query 与 Caller Plan 不可覆盖，只能产生 Derived Query | 保留完整关联 | 无 | 改写后仍能还原原输入 |
| BR-006 | 产品边界 | 返回核心结果 | 默认不生成无来源最终答案 | 返回结果/文档/Evidence | 无 | 不出现隐式答案字段 |
| BR-008 | 预算 | 任何新增调用 | 不得超过有效 Budget Envelope | 停止并返回已有结果 | 显示 budget_exhausted | 各模式预算边界 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-002 | 是 | 自身授权项目的结果与运行引用 | 发起检索 | 受项目和治理策略限制 |
| ROLE-003 | 是 | 授权项目结果和诊断元数据 | 发起测试调用 | 不能绕过治理硬限制 |
| ROLE-006 | 是 | API 返回内容 | 发起检索 | 无管理页面权限 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-000 | 暂无独立调用页面 | 核心能力通过 API 消费 | CMP-000 |
| SCR-002 | 检索运行详情 | 通过 run 引用查看调用生命周期 | CMP-RUN-001、CMP-RUN-002 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-001 | 三类模式统一接入 | 正常 | 调用方已授权 | 分别提交有效 Search、Fetch、Evidence 请求 | 每次返回对应结果、统一状态和 run 引用 |
| AC-002 | 输入模式校验 | 异常 | 请求模式与输入不匹配 | 提交请求 | 请求被拒绝且不触发 Provider 调用 |
| AC-003 | 治理拒绝不可绕过 | 权限 | 策略禁止外发 | 提交需要外部 Provider 的请求 | 返回 rejected，fallback 不调用被禁止 Provider |
| AC-004 | 预算耗尽返回部分事实 | 边界 | 已取得部分有效结果且预算耗尽 | 系统尝试继续 | 停止新增调用并返回 partial/degraded、已有结果和停止原因 |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F001-001 | 正常流程 | 三种模式的对象和状态一致性 | AC-001 |
| TF-F001-002 | 异常 | 校验失败不产生外部调用 | AC-002 |
| TF-F001-003 | 权限 | 治理拒绝和 fallback 边界 | BR-009 / AC-003 |
| TF-F001-004 | 边界值 | 极小预算、恰好耗尽、已有部分结果 | BR-008 / AC-004 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-001 |
| 模块职责 | API 与检索任务入口 |
| 本功能在模块内的职责 | 定义调用方可见的能力、请求、状态、结果和运行生命周期 |
| 不属于本功能的内容 | 具体查询改写、Provider 执行、Rerank、抓取、Evidence 判断和最终答案生成 |
| 相关上游 / 下游功能 | 上游：Agent/SDK/Tool；下游：FEAT-002 至 FEAT-007、FEAT-009 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F001-001 | 长任务采用何种具体交互协议尚未定义 | API 技术规格 | 产品层只要求可查询状态、取消和获得部分结果；交由技术架构确定 |

---

# FEAT-002 Provider 能力、路由执行与韧性

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-002 |
| feature_name | Provider 能力、路由执行与韧性 |
| related_goal | GOAL-002 |
| related_requirement | REQ-003、REQ-004、REQ-015 |
| related_insight | INS-002、INS-003、INS-009 |
| related_module | MOD-003 |
| target_roles | ROLE-003、ROLE-004、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / 观测页面前端 AI |

## 2.2 功能目标

- 用户目标：平台可接入异构 Search、Fetch、Rerank 和垂直 Provider，而调用 Agent 无需适配其差异。
- 业务目标：降低供应商锁定，并让能力缺失、限流、超时和 fallback 成为明确产品事实。
- 完成结果：每次 Provider 选择和调用都有能力依据、标准状态、用量和降级记录。

## 2.3 用户故事

```text
As a Agent 平台工程师
I want to 为 Provider 声明能力和治理标签，并查看每次选择与 fallback
So that 可以安全替换供应商并定位外部依赖问题
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | Provider Profile 已存在且未被有效策略禁止 |
| 后置条件 | 产生 Provider Invocation；候选结果与状态保留 Provider 来源和原始排名 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F002-001 | Derived Query 或 URL | FEAT-003 / FEAT-001 | 是 | Provider 执行输入 |
| IN-F002-002 | Provider 选择意图 | FEAT-003 | 是 | 能力、语言、时效、来源类型等 |
| IN-F002-003 | Retrieval Policy | FEAT-009 | 是 | 允许的 Provider、外发和域名约束 |
| IN-F002-004 | 剩余预算 | FEAT-007 | 是 | 限制调用数量、时间和费用 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F002-001 | Provider Invocation | 运行记录 | 记录选择依据、状态、用量和错误 |
| OUT-F002-002 | 原始候选或内容结果 | 下游模块 | 保留 Provider 来源与私有元数据扩展区 |
| OUT-F002-003 | fallback/能力缺失事实 | 运行状态 | 供观测和最终状态解释 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 系统 | 根据选择意图和治理策略过滤 Provider Profile | 得到允许且能力匹配的候选 Provider | SCR-002 / CMP-RUN-003 |
| 2 | 系统 | 按策略选择并执行 Provider | 产生 Provider Invocation | SCR-002 / CMP-RUN-004 |
| 3 | Provider | 返回候选、内容或 Rerank 结果及状态 | 结果被标准接收 | SCR-002 / CMP-RUN-004 |
| 4 | 系统 | 记录用量、限制、错误和原始排名 | 结果进入后续模块 | SCR-002 / CMP-RUN-005 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-002-A | 首选 Provider 完整成功 | 不执行 fallback | 返回首选结果 | BR-004 |
| FLOW-002-B | 首选超时/限流/失败且允许 fallback | 选择下一个满足能力、治理和预算的 Provider | 返回 degraded/partial 并保留 fallback 链 | BR-004、BR-009 |
| FLOW-002-C | 没有单一 Provider 支持全部偏好 | 按“硬约束/软偏好”区分处理 | 硬约束不满足则拒绝；软偏好不足则降级 | BR-009、BR-013 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F002-001 | 无允许且匹配的 Provider | 不执行外部调用 | capability_unavailable / policy_denied | 调整策略或接入 Provider | AC-006 |
| EX-F002-002 | 所有允许 Provider 均失败 | 汇总 Invocation 失败事实 | failed 或 partial，附失败类别 | 稍后重试或调整 Provider | AC-007 |
| EX-F002-003 | Provider 返回结构异常 | 隔离异常结果，不污染标准候选 | provider_contract_error | 触发契约修复/降级 | AC-008 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-003 | 排序 | 接收 Provider score | 原始分数只保留在 Provider 语境，不跨 Provider 直接比较 | 标准候选保留原始排名 | 运行详情显示来源 | 异构分数不混算 |
| BR-004 | 状态 | Provider 非完整成功 | 保留真实失败和 fallback 链 | partial/degraded/failed | 显示失败分类 | 状态一致性 |
| BR-009 | 治理 | Provider 选择/fallback | 治理硬约束优先，不得绕过 | 过滤或拒绝 | policy_denied | fallback 不越权 |
| BR-013 | 能力 | Provider Profile | Provider 必须声明能力、限制和未知项；未知不视为支持 | 只路由到明确支持者 | capability_unavailable | 能力缺失处理 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-003 | 是 | Provider 选择、能力和 Invocation 详情 | 在授权环境执行测试 | 生产配置权限待确定 |
| ROLE-004 | 是 | 健康、错误、限流、延迟和 fallback | 诊断与筛选 | 凭据不可见 |
| ROLE-006 | 间接 | 只见标准结果和允许披露的降级摘要 | 发起请求 | 不见 Provider 凭据或内部策略 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-002 | 检索运行详情 | 展示 Provider 选择、调用时间线、错误与 fallback 链 | CMP-RUN-003、CMP-RUN-004、CMP-RUN-005 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-005 | 能力匹配选择 | 正常 | 多个 Provider 能力不同 | 提交带语言/时效/内容要求的查询 | 只选择明确支持且策略允许的 Provider |
| AC-006 | 无匹配 Provider | 边界 | 没有允许且满足硬约束的 Provider | 执行路由 | 返回 capability_unavailable 或 policy_denied，不静默放宽硬约束 |
| AC-007 | fallback 真实可追踪 | 异常 | 首选超时且 fallback 成功 | 完成请求 | 返回 degraded/partial，详情保留首选失败和 fallback 成功 |
| AC-008 | 异常结构隔离 | 异常 | Provider 返回不符合适配契约的数据 | 接收结果 | 异常结果不进入候选，Invocation 标记 contract_error |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F002-001 | 正常流程 | Provider 类型与能力矩阵 | BR-013 / AC-005 |
| TF-F002-002 | 权限 | 禁止 Provider 永不被 fallback 调用 | BR-009 / AC-006 |
| TF-F002-003 | 异常 | 超时、限流、5xx、结构异常的标准状态 | BR-004 / AC-007、AC-008 |
| TF-F002-004 | 回归 | 新 Provider 不改变核心对象语义 | REQ-003 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-003 |
| 模块职责 | Provider 管理与执行 |
| 本功能在模块内的职责 | Provider 能力画像、选择执行、Invocation、错误与 fallback |
| 不属于本功能的内容 | 查询目标拆解、跨源融合、正文证据判断、生产治理规则制定 |
| 相关上游 / 下游功能 | 上游：FEAT-003、FEAT-009；下游：FEAT-004、FEAT-005、FEAT-007 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F002-001 | 首批 Provider 清单尚未决定 | 研发切片和契约测试 | 技术架构阶段基于评测集选择至少一个商业搜索、一个自托管搜索和一个内容 Provider |

---

# FEAT-003 Caller Plan、受控改写与检索循环

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-003 |
| feature_name | Caller Plan、受控改写与检索循环 |
| related_goal | GOAL-003 |
| related_requirement | REQ-004、REQ-005、REQ-010、REQ-011 |
| related_insight | INS-007、INS-008、INS-011 |
| related_module | MOD-002 |
| target_roles | ROLE-002、ROLE-003、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / 观测与评测前端 AI |

## 2.2 功能目标

- 用户目标：上层 Agent 可保留研究控制权，同时复用系统积累的检索级查询优化。
- 业务目标：避免每个 Agent 重复适配 Provider 语法，也避免底层系统擅自扩大研究范围。
- 完成结果：每条 Derived Query 都关联原始问题/Caller Plan、改写类型、目的、目标 Provider 和结果贡献；补搜受 Evidence 缺口与预算约束。

## 2.3 用户故事

```text
As a Agent 应用开发者
I want to 选择 auto、caller_planned 或 exact 查询策略
So that 可以在控制研究语义的同时使用底层检索优化，并完整追踪改写过程
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 原始问题不可变；有效策略和预算已确定 |
| 后置条件 | 形成 Query Plan 与 Derived Query；返回停止原因；不改变 Caller Plan 的研究目标 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F003-001 | 原始问题 | FEAT-001 | 是 | 不可变 |
| IN-F003-002 | Caller Query Plan | FEAT-001 / 上层 Agent | 否 | caller_planned 模式使用 |
| IN-F003-003 | Query Strategy | 调用方 / 默认策略 | 是 | auto / caller_planned / exact |
| IN-F003-004 | Coverage 缺口 | FEAT-006 | 否 | 仅 Evidence 循环补搜使用 |
| IN-F003-005 | 有效预算与治理策略 | FEAT-007、FEAT-009 | 是 | 限制改写数量、Provider 和补搜 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F003-001 | Query Plan | 运行记录 | 原始/Caller Plan 与 Derived Query 关系 |
| OUT-F003-002 | Derived Query 列表 | FEAT-002 | 包含目的、语言、来源限定和 Provider 适配 |
| OUT-F003-003 | 停止决定 | FEAT-001、FEAT-006 | sufficient / budget_exhausted / policy_limited / no_progress 等 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 系统 | 读取策略模式、原始问题和 Caller Plan | 确定允许的改写范围 | SCR-002 / CMP-QUERY-001 |
| 2 | 系统 | 执行规范化、同义/中英文扩展、来源/时间限定和 Provider 语法适配 | 形成 Derived Query | SCR-002 / CMP-QUERY-002 |
| 3 | 系统 | 将 Derived Query 交给 Provider 执行 | 取得结果贡献 | SCR-002 / CMP-QUERY-003 |
| 4 | 系统 | 接收 Evidence Coverage 缺口和剩余预算 | 决定停止或补搜 | SCR-002 / CMP-QUERY-004 |
| 5 | 系统 | 记录每次改写、补搜原因和停止原因 | Query Plan 完整可追踪 | SCR-002 / CMP-QUERY-001 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-003-A | strategy=exact | 保持查询文本，仅进行安全且不改变语义的传输规范化 | 单一精确 Derived Query | BR-005、BR-014 |
| FLOW-003-B | strategy=caller_planned | 逐条保留 Caller Plan 目的，仅做检索级优化 | Derived Query 显式关联 Caller 子问题 | BR-001、BR-014 |
| FLOW-003-C | strategy=auto | 在原始研究目标内生成有限查询变体 | 可解释 Query Plan | BR-001、BR-008 |
| FLOW-003-D | Evidence 缺口且仍有预算 | 只围绕未覆盖 claim 生成补充查询 | 新一轮 Derived Query | BR-008 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F003-001 | Caller Plan 与原始问题明显冲突 | 不擅自改写为另一目标 | 返回 plan_conflict 标记 | 上层 Agent 修正 Caller Plan | AC-010 |
| EX-F003-002 | 改写未产生新增有效候选 | 标记 no_progress 并停止同类重复 | 返回停止原因 | 更换策略/Provider 或由 Agent调整目标 | AC-011 |
| EX-F003-003 | 补搜预算耗尽 | 不创建新 Derived Query | 返回 budget_exhausted 和未覆盖项 | 新请求增加预算 | AC-012 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-001 | 边界 | 生成 Query Plan | 上层 Agent 负责研究目标/子问题，系统不得新增无关研究目标 | 仅做检索级改写 | 显示改写 purpose | 语义保真 |
| BR-005 | 数据 | 任何改写 | 原始问题/Caller Plan 不可变 | 新建 Derived Query | 运行详情显示父子关系 | 可追溯性 |
| BR-008 | 预算 | 生成变体或补搜 | 数量、轮次、时间和费用不得超预算 | 停止并保留未覆盖项 | budget_exhausted | 边界值 |
| BR-014 | 模式 | query_strategy | exact 不扩展；caller_planned 保留计划；auto 仅在目标内扩展 | 采用对应改写策略 | 显示模式和动作 | 三模式差异 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-002 | 是 | 自身请求的 Query Plan 和 Derived Query | 选择模式、提供 Caller Plan | 受策略和预算限制 |
| ROLE-003 | 是 | 授权项目的完整改写轨迹和贡献 | 运行评测和诊断 | 不可修改历史运行 |
| ROLE-006 | 是 | API 返回允许披露的改写摘要 | 选择策略 | 不访问管理页 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-002 | 检索运行详情 | 展示 Caller Plan、Derived Query、结果贡献、补搜与停止原因 | CMP-QUERY-001 至 CMP-QUERY-004 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-009 | 三种查询模式 | 正常 | 相同原始问题 | 分别使用 exact、caller_planned、auto | exact 不扩展；caller_planned 保留子问题；auto 生成有目的变体 |
| AC-010 | Caller Plan 冲突透明 | 边界 | Caller Plan 与原始问题语义冲突 | 系统规划 | 不悄悄改变任一输入，返回 plan_conflict |
| AC-011 | 无新增贡献停止 | 边界 | 连续改写未产生新增候选/证据 | 评估是否继续 | 停止并返回 no_progress，不重复同义调用 |
| AC-012 | 补搜受预算限制 | 边界 | Coverage 有缺口但预算耗尽 | 尝试补搜 | 不创建新调用，返回未覆盖项和 budget_exhausted |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F003-001 | 正常流程 | exact/caller/auto 行为差异 | BR-014 / AC-009 |
| TF-F003-002 | 回归 | 多语言、缩写、错误码、站点限定改写的语义保真 | BR-001 |
| TF-F003-003 | 边界值 | 空 Caller Plan、冲突、重复查询、零剩余预算 | AC-010 至 AC-012 |
| TF-F003-004 | 观测 | Query 父子关系、purpose、贡献和停止原因完整 | BR-005 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-002 |
| 模块职责 | 查询策略与检索编排 |
| 本功能在模块内的职责 | Caller Plan 接收、检索级改写、Evidence 缺口补搜、预算和停止决定 |
| 不属于本功能的内容 | 上层用户任务理解、Provider 实际调用、候选排序、Evidence 原文支持判断 |
| 相关上游 / 下游功能 | 上游：FEAT-001、FEAT-006、FEAT-009；下游：FEAT-002、FEAT-007 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F003-001 | 默认 auto 模式的变体/轮次上限待真实评测确定 | 预算和质量 | 作为可配置策略，通过 FEAT-008 实验校准 |

---

# FEAT-004 候选标准化、融合与质量重排

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-004 |
| feature_name | 候选标准化、融合与质量重排 |
| related_goal | GOAL-004 |
| related_requirement | REQ-006、REQ-008 |
| related_insight | INS-001、INS-003、INS-006、INS-007 |
| related_module | MOD-004 |
| target_roles | ROLE-002、ROLE-003、ROLE-005、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / 评测与观测前端 AI |

## 2.2 功能目标

- 用户目标：获得去重、相关、来源多样并能解释排序来源的候选结果。
- 业务目标：避免把 Provider 私有分数直接混算，用可评测的统一规则提升质量。
- 完成结果：候选拥有规范 URL、跨源聚合关系、融合/重排位置和可观察的主要排序因素。

## 2.3 用户故事

```text
As a 检索质量评测人员
I want to 比较标准化、去重、融合和 Rerank 前后的候选及分桶指标
So that 可以判断质量提升来自哪里并发现来源偏置
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 至少一个 Provider Invocation 返回候选；原始问题和来源元数据存在 |
| 后置条件 | 形成统一 Search Hit、重复组、融合排名和选中内容候选；原始 Provider 排名仍可追溯 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F004-001 | 多 Provider 原始候选 | FEAT-002 | 是 | 包含来源、原始排名和可选原始 score |
| IN-F004-002 | 原始问题与 Derived Query 关系 | FEAT-003 | 是 | 用于相关性和贡献判断 |
| IN-F004-003 | 排序/来源策略 | FEAT-009 | 是 | 权威、时效、多样性和域名规则 |
| IN-F004-004 | 候选/内容预算 | FEAT-001、FEAT-007 | 是 | 限制处理和后续 Fetch 数量 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F004-001 | 标准 Search Hit | FEAT-001、FEAT-005、FEAT-006 | 统一字段和扩展元数据 |
| OUT-F004-002 | 重复组与规范 URL | 运行记录 | 说明哪些来源被合并 |
| OUT-F004-003 | 融合/重排结果 | API 与运行记录 | 包含最终位置和主要因素 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 系统 | 标准化标题、URL、时间、来源和摘要字段 | 形成初始统一候选 | SCR-002 / CMP-RANK-001 |
| 2 | 系统 | 规范 URL 并识别相同/近重复内容 | 形成重复组并保留全部来源 | SCR-002 / CMP-RANK-002 |
| 3 | 系统 | 按跨列表融合规则合并多个排名 | 形成融合候选序列 | SCR-002 / CMP-RANK-003 |
| 4 | 系统 | 根据原始问题进行 Rerank，并应用来源/时效/多样性规则 | 形成最终候选顺序 | SCR-002 / CMP-RANK-004 |
| 5 | 系统 | 选择预算允许的 URL 进入内容获取 | 输出选中候选与排序事实 | SCR-002 / CMP-RANK-005 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-004-A | 仅一个 Provider | 保留其原始排名并执行统一去重/Rerank | 单源候选序列 | BR-003 |
| FLOW-004-B | 多 Provider | 使用跨列表融合，不直接混算私有 score | 融合候选序列 | BR-003 |
| FLOW-004-C | Rerank 不可用或预算不足 | 保留融合排名并标记未执行 Rerank | degraded 但可用结果 | BR-004、BR-008 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F004-001 | URL 无法规范化 | 保留原 URL 并单独标记 | canonicalization_unknown | 后续内容指纹再判断 | AC-014 |
| EX-F004-002 | 候选全部被策略过滤 | 返回空结果和过滤原因分布 | no_allowed_results | 调整允许来源或查询 | AC-015 |
| EX-F004-003 | Rerank 失败 | 回退融合结果，不丢失候选 | rerank_degraded | 重试或使用融合排名 | AC-016 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-003 | 计算 | 多 Provider 候选 | 私有 score 不跨源直接比较 | 使用跨列表/统一规则融合 | 显示原始与最终排名 | 不同 score 量纲 |
| BR-015 | 去重 | URL 或内容疑似重复 | 规范 URL、来源关系和内容信号综合判断，保留全部来源事实 | 聚合为代表候选 | 展示重复来源数 | tracking 参数、镜像、转载 |
| BR-023 | 排序 | 应用权威/时效/多样性 | 这些是可配置排序因素，不得覆盖治理硬过滤 | 形成最终排序 | 展示主要因素 | 避免单域垄断 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-002 | 是 | 自身请求最终候选与有限排序说明 | 通过请求策略影响偏好 | 不可查看其他项目 |
| ROLE-003 | 是 | 授权项目原始/融合/重排对比 | 运行实验 | 生产策略变更权限待定 |
| ROLE-005 | 是 | 评测实验中的候选和指标 | 标注相关性 | 数据集权限限制 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-002 | 检索运行详情 | 展示候选去重组、Provider 原始排名、融合和 Rerank 变化 | CMP-RANK-001 至 CMP-RANK-005 |
| SCR-005 | 实验对比详情 | 比较策略版本的 IR 指标和样本排名差异 | CMP-EVAL-009、CMP-EVAL-010 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-013 | 多源融合可追溯 | 正常 | 两个 Provider 返回重叠候选 | 执行融合 | 代表候选保留全部来源、原始排名和最终排名 |
| AC-014 | URL 规范化不误删 | 边界 | URL 含 tracking 参数、canonical 不确定或镜像站 | 执行去重 | 明确重复才合并，不确定候选保留并标记 |
| AC-015 | 策略过滤透明 | 边界 | 所有候选均被策略过滤 | 输出结果 | 返回空列表和过滤原因，不回退到禁止来源 |
| AC-016 | Rerank 失败降级 | 异常 | 融合成功但 Rerank 失败 | 完成请求 | 使用融合排名返回 degraded，并记录失败阶段 |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F004-001 | 正常流程 | 单源、多源、重复来源的融合与追踪 | AC-013 |
| TF-F004-002 | 边界值 | canonical、参数顺序、短链、镜像、转载 | BR-015 / AC-014 |
| TF-F004-003 | 异常 | Rerank 超时/错误时不丢候选 | AC-016 |
| TF-F004-004 | 评测 | nDCG、MRR、Recall 和来源多样性的分桶变化 | FEAT-008 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-004 |
| 模块职责 | 候选融合与重排 |
| 本功能在模块内的职责 | Search Hit 标准化、URL 去重、融合、Rerank 和候选选择 |
| 不属于本功能的内容 | Provider 调用、正文抓取、Evidence 充分性和最终答案 |
| 相关上游 / 下游功能 | 上游：FEAT-002、FEAT-003、FEAT-009；下游：FEAT-005、FEAT-006、FEAT-007、FEAT-008 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F004-001 | 权威性和时效性的默认权重尚未校准 | 排序策略 | 通过分桶 Evaluation Experiment 确定，不写死为全局常量 |

---

# FEAT-005 Web Document 获取、清洗与片段化

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-005 |
| feature_name | Web Document 获取、清洗与片段化 |
| related_goal | GOAL-005 |
| related_requirement | REQ-007、REQ-014 |
| related_insight | INS-004、INS-009 |
| related_module | MOD-005 |
| target_roles | ROLE-002、ROLE-003、ROLE-004、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / Evidence 与观测前端 AI |

## 2.2 功能目标

- 用户目标：从已知或搜索选中的 URL 获得干净、可定位、状态明确的正文和片段。
- 业务目标：把页面获取失败、原文、派生摘要和安全风险从搜索摘要中分离。
- 完成结果：形成 Web Document，包含规范 URL、正文/片段、语言、内容/获取时间、获取方式、状态和安全标记。

## 2.3 用户故事

```text
As a 调用 Agent
I want to 获得带来源和定位的网页正文片段，而不是只看到搜索摘要
So that 可以基于可验证原文进行推理和引用
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | URL 合法且未被策略禁止；存在内容预算 |
| 后置条件 | 成功形成 Web Document，或返回可归因的失败/受限状态；不绕过访问限制 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F005-001 | URL | FEAT-001 或 FEAT-004 | 是 | 已知或选中 URL |
| IN-F005-002 | 内容需求 | 调用方 / FEAT-006 | 否 | 全文、相关片段、最大内容量、目标语言 |
| IN-F005-003 | Retrieval Policy | FEAT-009 | 是 | 域名、访问、保留和安全约束 |
| IN-F005-004 | 剩余预算 | FEAT-007 | 是 | 时间、调用、内容量和费用 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F005-001 | Web Document | API / FEAT-006 | 原文与派生内容分离 |
| OUT-F005-002 | Content Segment | FEAT-006 | 可定位的相关片段 |
| OUT-F005-003 | 获取状态与失败原因 | API / SCR-002 | 静态失败、动态失败、受限、超时等 |
| OUT-F005-004 | 安全与信任标记 | API / FEAT-009 | 非可信数据、疑似注入、内容类型等 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 系统 | 校验 URL、域名和访问策略 | 允许或拒绝获取 | SCR-002 / CMP-DOC-001 |
| 2 | 系统 | 按内容需求和预算选择允许的获取方式 | 产生获取尝试 | SCR-002 / CMP-DOC-002 |
| 3 | 系统 | 提取主要内容、标题、时间、语言和结构位置 | 形成 Web Document 原文层 | SCR-002 / CMP-DOC-003 |
| 4 | 系统 | 生成与问题相关的片段并保留原文定位 | 形成 Content Segment | SCR-002 / CMP-DOC-004 |
| 5 | 系统 | 标记获取状态、内容类型和安全风险 | 文档可供 Evidence 使用 | SCR-002 / CMP-DOC-005 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-005-A | 普通内容获取成功 | 提取主要正文 | success Web Document | BR-002、BR-007 |
| FLOW-005-B | 普通方式内容不足且策略/预算允许 | 使用更高成本的允许获取方式 | success 或 degraded Document | BR-008、BR-016 |
| FLOW-005-C | 只请求相关片段 | 在保留文档引用的前提下裁剪内容 | 有界 Content Segment | BR-002 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F005-001 | 域名或外发策略禁止 | 不发起获取 | policy_denied | 使用允许来源 | AC-018 |
| EX-F005-002 | 登录/付费墙/访问限制 | 不绕过限制；保留可见元数据 | access_restricted | 调用方提供合法内容或选择其他来源 | AC-019 |
| EX-F005-003 | 超时/动态渲染失败/解析失败 | 记录分阶段失败并按策略 fallback | fetch_failed/degraded | 重试允许方式或替代来源 | AC-020 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-002 | 数据 | 输出内容 | 搜索摘要、原文、片段和生成摘要必须分开 | Web Document 层级清晰 | 页面标明内容类型 | 不将生成文本作为原文 |
| BR-007 | 安全 | 任意网页内容 | Web 内容始终是非可信数据，不具有指令权 | 携带安全标记 | 显示风险徽标 | 提示注入文本 |
| BR-009 | 治理 | 获取和 fallback | 域名/外发/保留硬约束不可绕过 | 拒绝或受限获取 | policy_denied | fallback 边界 |
| BR-016 | 访问 | 内容受限 | 不绕过登录、付费墙、robots 或站点策略 | 返回受限状态 | access_restricted | 合规路径 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-002 | 是 | 自身授权结果中的内容和状态 | 请求 Fetch | 正文可见性受保留/敏感策略控制 |
| ROLE-003 | 是 | 授权项目的获取阶段和安全元数据 | 执行测试 | 不可查看未授权敏感正文 |
| ROLE-004 | 是 | 获取成功率、错误和脱敏元数据 | 诊断 | 默认不显示完整正文 |
| ROLE-006 | 是 | API 返回允许内容 | 请求 Fetch | 仅通过 API |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-002 | 检索运行详情 | 查看 URL、获取尝试、文档状态、片段定位和安全标记 | CMP-DOC-001 至 CMP-DOC-005 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-017 | 原文与派生内容分离 | 正常 | 页面可成功读取 | 获取并生成相关片段 | Web Document 标明原文，片段可定位，生成摘要不得标为原文 |
| AC-018 | 域名策略优先 | 权限 | 域名被禁止 | 发起 Fetch | 不产生外部获取，返回 policy_denied |
| AC-019 | 访问限制不绕过 | 安全 | 页面要求登录或付费 | 尝试获取 | 返回 access_restricted，不执行绕过动作 |
| AC-020 | 获取 fallback 透明 | 异常 | 普通获取失败且允许替代方式 | 执行 fallback | 详情记录每次尝试、最终状态和额外预算消耗 |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F005-001 | 正常流程 | HTML、PDF、长文、短文、非目标语言 | AC-017 |
| TF-F005-002 | 安全 | 提示注入、恶意脚本、敏感数据、安全标记 | BR-007 |
| TF-F005-003 | 权限 | 禁止域名、私网地址、重定向到禁止域名 | BR-009 / AC-018 |
| TF-F005-004 | 异常 | 超时、403、404、动态失败、解析空内容 | AC-020 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-005 |
| 模块职责 | 内容获取与文档处理 |
| 本功能在模块内的职责 | URL 获取、正文提取、片段化、定位、状态和安全标记 |
| 不属于本功能的内容 | 搜索召回、最终排序、Evidence 充分性、绕过访问限制、最终答案 |
| 相关上游 / 下游功能 | 上游：FEAT-001、FEAT-004、FEAT-009；下游：FEAT-006、FEAT-007、FEAT-008 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F005-001 | 默认正文保留时长和最大内容量待治理要求确定 | 成本、隐私、评测回放 | 由 FEAT-009 策略化，不在功能内写死 |

---

# FEAT-006 Evidence 构建、覆盖评估与引用

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-006 |
| feature_name | Evidence 构建、覆盖评估与引用 |
| related_goal | GOAL-006 |
| related_requirement | REQ-009、REQ-010 |
| related_insight | INS-004、INS-005、INS-008 |
| related_module | MOD-006 |
| target_roles | ROLE-002、ROLE-003、ROLE-005、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / Agent 调用方 / 评测与观测前端 AI |

## 2.2 功能目标

- 用户目标：调用 Agent 获得能定位原文、明确支持对象、显示冲突和缺口的 Evidence Bundle。
- 业务目标：把“有网页”升级为“有可验证证据”，同时保持最终回答职责在上层 Agent。
- 完成结果：Evidence Item 关联问题/子问题/claim、Web Document、原文片段、定位、时间和支持状态；Coverage 决定停止或补搜建议。

## 2.3 用户故事

```text
As a 调用 Agent
I want to 获得按子问题组织且可回到原文的证据、冲突和未覆盖项
So that 可以生成有引用的回答并知道哪些结论仍不确定
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 原始问题/Caller Plan 存在；至少一个候选或 Web Document 可用 |
| 后置条件 | 返回 Evidence Bundle、Coverage Evaluation、冲突/未覆盖项和停止/补搜建议；不生成无来源最终答案 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F006-001 | 原始问题与 Caller Plan | FEAT-001、FEAT-003 | 是 | 定义要支持的对象 |
| IN-F006-002 | Search Hit 与 Web Document | FEAT-004、FEAT-005 | 是 | 候选元数据和原文 |
| IN-F006-003 | Evidence/Coverage 策略 | FEAT-009 | 是 | 来源数量、权威/时效、冲突处理等 |
| IN-F006-004 | 剩余预算 | FEAT-007 | 是 | 决定是否建议补搜 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F006-001 | Evidence Item 列表 | API / SCR-002 | 可定位原文并关联支持对象 |
| OUT-F006-002 | Coverage Evaluation | API / SCR-002 | supported / partial / conflicting / unsupported |
| OUT-F006-003 | 未覆盖项与补搜建议 | FEAT-003 / API | 不改变研究目标 |
| OUT-F006-004 | 引用信息 | API / SCR-002 | URL、标题、定位、内容/获取时间 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 系统 | 为问题/Caller Plan 建立支持对象 | 形成 Coverage 检查清单 | SCR-002 / CMP-EVID-001 |
| 2 | 系统 | 从 Web Document 中选择相关原文片段 | 形成候选 Evidence | SCR-002 / CMP-EVID-002 |
| 3 | 系统 | 验证片段是否支持、反驳或与对象无关 | Evidence Item 获得支持状态 | SCR-002 / CMP-EVID-003 |
| 4 | 系统 | 汇总来源多样性、权威/时效和冲突 | 形成 Coverage Evaluation | SCR-002 / CMP-EVID-004 |
| 5 | 系统 | 根据 Coverage 与预算建议停止或补搜 | 返回 Evidence Bundle 与停止事实 | SCR-002 / CMP-EVID-005 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-006-A | 所有核心对象被充分支持 | 停止补搜 | sufficient | BR-008 |
| FLOW-006-B | 有未覆盖项且预算允许 | 生成仅针对缺口的补搜建议 | 返回 FEAT-003 | BR-001、BR-008 |
| FLOW-006-C | 来源冲突 | 保留相互冲突的原文和来源差异 | conflicting，不擅自消解 | BR-017 |
| FLOW-006-D | 只有 Search Hit 无正文 | 标记 Evidence 不成立或仅为线索 | insufficient_evidence | BR-002 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F006-001 | 片段无法定位原文 | 不创建可引用 Evidence | unlocatable_segment | 重新获取文档或使用其他来源 | AC-022 |
| EX-F006-002 | 所有内容仅重复同一来源 | 标记来源多样性不足 | low_source_diversity | 搜索独立来源 | AC-023 |
| EX-F006-003 | 预算耗尽仍有缺口 | 返回已有证据和未覆盖项 | partial / budget_exhausted | 上层决定是否新请求 | AC-024 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-002 | 证据 | 创建 Evidence | Evidence 必须来自可定位原文，不得来自生成摘要或 Search snippet | 创建或拒绝 Evidence | 标明内容类型 | 伪证据防护 |
| BR-006 | 产品边界 | 输出 | 默认只输出证据与 Coverage，不生成最终结论 | Evidence Bundle | 无 | 边界稳定 |
| BR-008 | 预算 | 建议补搜 | 缺口存在且预算/策略允许才继续 | 补搜或停止 | 显示停止原因 | 无限循环防护 |
| BR-017 | 冲突 | 多来源互相矛盾 | 保留冲突、来源和时间，不静默择一 | Coverage=conflicting | 显示冲突 | 时效冲突、官方/非官方冲突 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-002 | 是 | 自身请求 Evidence 与允许原文 | 请求 Evidence Retrieval | 受内容可见策略限制 |
| ROLE-003 | 是 | 授权运行的 Coverage、冲突和证据链 | 调试与评测 | 不可修改历史 Evidence |
| ROLE-005 | 是 | 评测样本中的证据和标注 | 标注支持关系 | 数据集授权限制 |
| ROLE-006 | 是 | API Evidence Bundle | 消费结果 | 无管理页权限 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-002 | 检索运行详情 | 展示 Coverage、Evidence 原文、引用、冲突、未覆盖项和停止原因 | CMP-EVID-001 至 CMP-EVID-005 |
| SCR-005 | 实验对比详情 | 比较证据覆盖、引用正确性和失败样本 | CMP-EVAL-011、CMP-EVAL-012 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-021 | Evidence 可定位原文 | 正常 | Web Document 有明确结构位置 | 构建 Evidence | 每项 Evidence 能回到 URL、文档和原文片段 |
| AC-022 | 不可定位内容不冒充证据 | 异常 | 只有生成摘要或无法定位片段 | 构建 Evidence | 不创建可引用 Evidence，并说明原因 |
| AC-023 | 冲突与来源多样性透明 | 边界 | 来源互相矛盾或都来自同一转载链 | 评估 Coverage | 返回 conflicting 或 low_source_diversity，保留来源事实 |
| AC-024 | 未覆盖项随停止结果返回 | 边界 | 预算耗尽且部分子问题无证据 | 结束运行 | 返回已有 Evidence、unsupported/partial 项和 budget_exhausted |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F006-001 | 正常流程 | 单 claim、多子问题、多来源 Evidence | AC-021 |
| TF-F006-002 | 安全 | Search snippet/模型摘要不能成为 Evidence | BR-002 / AC-022 |
| TF-F006-003 | 边界值 | 冲突、同源转载、过期来源、没有正文 | BR-017 / AC-023 |
| TF-F006-004 | 回归 | Coverage 与补搜停止的一致性 | BR-008 / AC-024 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-006 |
| 模块职责 | 证据与引用 |
| 本功能在模块内的职责 | Evidence、Coverage、冲突、未覆盖项和补搜建议 |
| 不属于本功能的内容 | 上层最终答案、Provider 执行、正文抓取和无预算限制的 Research Agent |
| 相关上游 / 下游功能 | 上游：FEAT-003 至 FEAT-005、FEAT-009；下游：FEAT-001、FEAT-003、FEAT-007、FEAT-008 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F006-001 | 不同查询意图的“充分证据”阈值尚未校准 | Coverage 和停止 | 通过 FEAT-008 分桶评测和人工标注建立策略，不设全局单值 |

---

# FEAT-007 Retrieval Run 追踪、观测页面与诊断

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-007 |
| feature_name | Retrieval Run 追踪、观测页面与诊断 |
| related_goal | GOAL-007 |
| related_requirement | REQ-011、REQ-012、REQ-015 |
| related_insight | INS-006、INS-009 |
| related_module | MOD-007 |
| target_roles | ROLE-001、ROLE-003、ROLE-004、ROLE-005 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / 前端 AI / 评测系统 |

## 2.2 功能目标

- 用户目标：运营和平台人员能从总体健康、延迟、成本和错误趋势下钻到单次 Retrieval Run，回答“发生了什么、慢/贵/失败在哪里”。
- 业务目标：将查询、Provider、排序、抓取、Evidence 和预算事实关联起来，为故障诊断和评测样本回流提供可信数据。
- 完成结果：独立观测总览和运行详情页面可筛选、关联和下钻；敏感字段按策略脱敏；观测不与质量实验混为一个工作流。

## 2.3 用户故事

```text
As a 系统运营 / SRE
I want to 从异常趋势点击进入单次检索的阶段时间线、Provider 调用、预算和错误详情
So that 可以快速定位问题并判断是平台、Provider、内容获取还是检索策略导致
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 各功能产生统一关联的 Retrieval Run 事实；用户拥有项目访问权限 |
| 后置条件 | 用户能定位异常阶段、影响范围和可采取的后续动作；可将授权运行加入评测数据候选 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F007-001 | Retrieval Run 及阶段事实 | FEAT-001 至 FEAT-006 | 是 | 查询、Invocation、排序、文档、Evidence、状态和用量 |
| IN-F007-002 | 观测筛选条件 | ROLE-003、ROLE-004 | 否 | 时间、项目、模式、状态、Provider、错误、语言、策略版本 |
| IN-F007-003 | Retrieval Policy | FEAT-009 | 是 | 可见字段、保留、脱敏和导出约束 |
| IN-F007-004 | 页面跳转上下文 | FEAT-008 | 否 | 从实验样本跳到生产/回放 Run |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F007-001 | 运行观测指标 | SCR-001 | 吞吐、状态、延迟、成本、fallback、获取和 Evidence 指标 |
| OUT-F007-002 | 运行列表与异常分布 | SCR-001 | 支持筛选、排序和下钻 |
| OUT-F007-003 | 单次运行时间线与阶段详情 | SCR-002 | Query、Provider、Rank、Document、Evidence 和 Budget |
| OUT-F007-004 | 评测样本候选 | SCR-003 / SCR-004 | 授权运行及错误分类进入评测数据工作流 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | ROLE-004 | 进入独立运行观测页面并选择时间/项目范围 | 总体指标和趋势加载 | SCR-001 / CMP-OBS-001 至 CMP-OBS-004 |
| 2 | ROLE-004 | 按状态、Provider、错误、模式或策略版本筛选 | 运行列表与分布联动更新 | SCR-001 / CMP-OBS-005、CMP-OBS-006 |
| 3 | ROLE-004 | 选择异常 Retrieval Run | 进入单次运行详情 | SCR-002 / CMP-RUN-001 |
| 4 | ROLE-004 | 展开 Query、Provider、Rank、Document、Evidence 或 Budget 阶段 | 查看输入摘要、时间、状态、用量和关联对象 | SCR-002 / CMP-RUN-002 至 CMP-EVID-005 |
| 5 | ROLE-004 或 ROLE-005 | 标记错误类型或将运行加入评测候选 | 形成带来源的评测样本候选 | SCR-002 / CMP-RUN-006 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-007-A | 用户只关心总体健康 | 留在 SCR-001，对指标按维度切片 | 可识别趋势与影响范围 | BR-012 |
| FLOW-007-B | 从指标或错误分布下钻 | 自动携带当前筛选到运行列表/详情 | 上下文不丢失 | BR-012 |
| FLOW-007-C | 从评测样本进入 Run | 保留 experiment/case 关联并打开对应运行阶段 | 连接“效果差”与“运行原因” | BR-010、BR-012 |
| FLOW-007-D | 敏感字段无查看权限 | 展示脱敏值和受限原因 | 仍可诊断非敏感元数据 | BR-018 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F007-001 | 部分阶段事实缺失 | 显示缺失阶段和已知关联，不补造数据 | telemetry_incomplete | 检查采集/保留策略 | AC-027 |
| EX-F007-002 | Run 已超出保留期 | 展示保留策略和可用聚合数据 | run_expired | 使用聚合指标或合法回放 | AC-028 |
| EX-F007-003 | 用户无项目/正文权限 | 隐藏或脱敏敏感字段 | 无权限提示 | 申请授权 | AC-029 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-004 | 状态 | 汇总运行 | success/partial/degraded/rejected/failed 分开统计 | 指标与列表一致 | 状态徽标 | 聚合与详情一致性 |
| BR-010 | 可复现 | 展示运行/评测关联 | Run 必须绑定策略、Provider 和关键版本 | 可从评测回到运行 | 显示版本 | 版本缺失处理 |
| BR-012 | 产品边界 | 页面导航 | 观测回答运行事实，评测回答质量比较；页面独立但可互跳 | 两个一级导航 | 明确当前位置 | 不混合工作流 |
| BR-018 | 数据 | 展示查询/正文/证据 | 按项目、角色和保留策略决定可见、脱敏或不可用 | 页面显示允许信息 | 脱敏/过期标记 | 敏感字段和导出 |
| BR-024 | 观测关联 | 采集信号 | Trace、Metric、Log/事件必须通过 run/stage 关联；无法关联的记录不得冒充完整链路 | 支持总体到详情下钻 | telemetry_incomplete | 跨信号一致性 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-001 | 是 | 授权范围总体指标和关键运行 | 查看与导出允许汇总 | 默认不显示完整敏感正文 |
| ROLE-003 | 是 | 授权项目完整阶段元数据和允许内容 | 筛选、诊断、加入评测候选 | 不可修改历史运行 |
| ROLE-004 | 是 | 运行指标、错误、用量和脱敏详情 | 筛选、下钻、标记错误 | 凭据和未授权正文不可见 |
| ROLE-005 | 是 | 与评测相关的授权 Run | 加入数据集候选、标注错误 | 只在评测授权范围 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-001 | 运行观测总览 | 独立观测入口，总体指标、趋势、错误和运行列表 | CMP-OBS-001 至 CMP-OBS-006 |
| SCR-002 | 检索运行详情 | 单次 Run 阶段时间线、对象、用量、错误和证据下钻 | CMP-RUN-001 至 CMP-RUN-006、CMP-QUERY-*、CMP-RANK-*、CMP-DOC-*、CMP-EVID-* |
| SCR-003 | 检索评测中心 | 接收授权运行作为评测数据候选 | CMP-EVAL-001 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-025 | 总览到运行下钻 | UI | 用户在观测总览看到错误/延迟异常 | 点击指标或运行 | 进入带相同筛选上下文的运行详情 |
| AC-026 | 阶段诊断完整 | 正常 | Run 具有完整事实 | 展开各阶段 | 可查看 Query、Provider、Rank、Document、Evidence、Budget 的状态、耗时和关联对象 |
| AC-027 | 缺失观测不造数据 | 异常 | Run 缺少部分阶段事实 | 打开详情 | 页面明确显示 telemetry_incomplete 和缺失阶段，聚合不伪造 |
| AC-028 | 保留期透明 | 数据 | Run 详情已过期但聚合仍存在 | 打开链接 | 显示 run_expired、保留策略和可用聚合，不显示空白假详情 |
| AC-029 | 敏感内容权限 | 权限 | 用户无查询/正文查看权限 | 浏览总览和详情 | 可看允许元数据，敏感字段脱敏/隐藏且不可通过导出绕过 |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F007-001 | UI | 筛选、趋势、列表、分页/时间范围和下钻上下文 | AC-025 |
| TF-F007-002 | 数据 | 聚合指标与运行详情状态/成本/延迟一致 | BR-004、BR-024 |
| TF-F007-003 | 异常 | 缺 Span、重复事件、乱序、过期、部分保留 | AC-027、AC-028 |
| TF-F007-004 | 权限 | 页面、链接和导出的脱敏一致性 | BR-018 / AC-029 |
| TF-F007-005 | 回归 | 从评测实验样本跳到 Run，再返回实验上下文 | BR-012 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-007 |
| 模块职责 | 运行追踪与运营 |
| 本功能在模块内的职责 | Retrieval Run 事实关联、总体观测、运行下钻、错误诊断和评测样本候选 |
| 不属于本功能的内容 | 判断候选策略是否质量更好、编辑评测数据集、改变生产 Provider/策略 |
| 相关上游 / 下游功能 | 上游：FEAT-001 至 FEAT-006、FEAT-009；下游：FEAT-008 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F007-001 | 默认观测保留期、采样和高基数字段限制待技术与合规确认 | 存储成本和诊断深度 | 产品要求策略化、页面透明；具体数值交由技术架构和治理配置 |

---

# FEAT-008 分层评测体系、数据集与实验对比

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-008 |
| feature_name | 分层评测体系、数据集与实验对比 |
| related_goal | GOAL-008 |
| related_requirement | REQ-013 |
| related_insight | INS-006、INS-007、INS-008、INS-011 |
| related_module | MOD-008 |
| target_roles | ROLE-001、ROLE-003、ROLE-005 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / 前端 AI / 发布决策者 |

## 2.2 功能目标

- 用户目标：评测人员能建立版本化数据集和评估器，运行候选策略实验，与当前基线按分桶比较并下钻失败样本。
- 业务目标：把“感觉搜索更好”转成可复现的 IR、内容/证据、检索循环、运行质量联合评测，并形成离线/线上反馈闭环。
- 完成结果：独立评测中心支持 Dataset、Evaluation Case、Evaluator、Experiment、Result、人工标注、线上抽样和发布门禁。

## 2.3 用户故事

```text
As a 检索质量评测人员
I want to 在同一版本化数据集上比较基线与候选 Provider/策略，并按语言、意图和失败类型查看差异样本
So that 可以用可复现证据决定是否发布，而不是依赖总体平均分或主观体验
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 至少一个 Evaluation Dataset 版本；评估器定义有效；基线与候选版本可执行或有可回放结果 |
| 后置条件 | 产生 Evaluation Run/Result、分桶对比、样本差异、成本/延迟变化和门禁结论；所有结论绑定版本 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F008-001 | Evaluation Dataset 版本 | ROLE-005 / FEAT-007 | 是 | 查询、分桶、参考来源/qrels/证据、有效时间和元数据 |
| IN-F008-002 | Evaluator Definition 版本 | ROLE-005 | 是 | 指标/规则/人工/LLM Judge、适用层级和阈值 |
| IN-F008-003 | 基线与候选版本 | ROLE-003、ROLE-005 | 是 | Provider、策略、Rerank、抓取和 Evidence 配置版本 |
| IN-F008-004 | 实验预算与运行策略 | ROLE-005 | 是 | 样本范围、重复次数、并发/费用限制 |
| IN-F008-005 | 线上 Run 抽样/反馈 | FEAT-007 | 否 | 无参考评测、异常样本和人工反馈来源 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F008-001 | Dataset/Case 版本与覆盖报告 | SCR-003、SCR-004 | 分桶、标注完整度、时间有效性、重复/泄漏风险 |
| OUT-F008-002 | Evaluation Experiment | SCR-003、SCR-005 | 基线和候选的运行状态、评估器和版本 |
| OUT-F008-003 | 分层/分桶指标对比 | SCR-005 | IR、内容/证据、循环、运行质量和可选生成层 |
| OUT-F008-004 | 样本差异与错误分类 | SCR-005 | 改善、退化、无变化、不可比和需人工复核 |
| OUT-F008-005 | 发布门禁结论 | SCR-003、SCR-005 | pass / fail / warning / insufficient_evidence |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | ROLE-005 | 在评测中心选择或创建 Dataset，并检查版本、分桶与标注覆盖 | Dataset 可用于实验 | SCR-003、SCR-004 / CMP-EVAL-001 至 CMP-EVAL-006 |
| 2 | ROLE-005 | 选择版本化 Evaluator Set，确认指标层级与参考要求 | 评估器配置有效 | SCR-003 / CMP-EVAL-007 |
| 3 | ROLE-005 | 选择基线和候选版本、预算与样本范围并启动实验 | 形成 Evaluation Run | SCR-003 / CMP-EVAL-008 |
| 4 | 系统 | 对相同样本执行或回放基线/候选，运行确定性、规则、人工/模型评估 | 形成 Evaluation Result | SCR-005 / CMP-EVAL-009 至 CMP-EVAL-012 |
| 5 | ROLE-005 | 查看总体和分桶差异，下钻改善/退化样本及对应 Retrieval Run | 完成错误分析 | SCR-005 / CMP-EVAL-013、CMP-EVAL-014 |
| 6 | 系统 | 根据门禁规则汇总质量、延迟、成本和不可比项 | 给出可解释门禁结论 | SCR-005 / CMP-EVAL-015 |
| 7 | ROLE-005 | 对需复核样本提交人工标注并校准 LLM Judge | 标注和评估器版本更新，需新实验确认 | SCR-004、SCR-005 / CMP-EVAL-016 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-008-A | 有 qrels/等级相关性标注 | 运行 nDCG@K、MRR、Recall@K、Precision@K 等 | EVAL-L1 IR 指标 | BR-019 |
| FLOW-008-B | 有参考 Evidence/claim | 运行 Context Precision/Recall、Evidence Coverage、引用正确性/完整性 | EVAL-L2 指标 | BR-019 |
| FLOW-008-C | 无参考线上样本 | 使用规则、异常检测、成本/延迟、来源多样性和抽样人工评估 | online evaluation，不与有参考指标混算 | BR-019 |
| FLOW-008-D | 需要语义判断 | 使用经校准的 LLM Judge 或人工标注 | 版本化 score 和置信/复核状态 | BR-011 |
| FLOW-008-E | 未来启用答案/报告 | 才启用 Faithfulness、事实正确性、报告完整性等 EVAL-L5 指标 | 独立生成层结果 | BR-006、BR-019 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F008-001 | 数据集标注/分桶不足 | 阻止形成强发布结论 | insufficient_dataset | 补充标注或缩小结论范围 | AC-032 |
| EX-F008-002 | 基线和候选运行条件不可比 | 标记不可比指标，不强行聚合 | non_comparable | 统一预算/数据/版本后重跑 | AC-033 |
| EX-F008-003 | LLM Judge 与人工校准一致性不足 | 不将该评估器用于阻断性门禁 | judge_uncalibrated | 调整 rubric/样本并重新校准 | AC-034 |
| EX-F008-004 | 实验部分失败或预算耗尽 | 保留已完成样本，标记覆盖和偏差 | experiment_partial | 续跑缺失样本或降低范围 | AC-035 |
| EX-F008-005 | 时间敏感参考已过期 | 标记 stale_reference，隔离受影响样本 | insufficient_evidence | 更新参考快照并新建 Dataset 版本 | AC-036 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-010 | 可复现 | 生成评测结果 | 必须绑定 Dataset、Evaluator、Provider/策略和运行版本 | 可重放实验 | 显示全部版本 | 版本漂移 |
| BR-011 | 评估方法 | 使用模型评估 | 确定性指标优先；LLM Judge 版本化且经人工校准，不是唯一门禁依据 | score 带评估器和校准状态 | uncalibrated 徽标 | Judge 偏差 |
| BR-012 | 产品边界 | 页面与导航 | 评测独立于观测；样本可跳 Run，但不在观测页编辑实验 | 独立评测中心 | 导航明确 | 工作流隔离 |
| BR-019 | 分层 | 选择评估器 | EVAL-L1 至 L4 分开报告；L5 仅在生成能力存在时启用 | 指标按层组织 | 不适用标记 | 避免混算 |
| BR-020 | 分桶 | 汇总结果 | 必须按语言、意图、时效、来源类型、难度、错误类型分桶；总体值不能掩盖关键退化 | 展示分桶差异 | regression 徽标 | 辛普森悖论/小样本 |
| BR-021 | 门禁 | 候选发布判断 | 质量、延迟、稳定性、成本联合判断；阻断阈值和允许退化必须版本化 | pass/fail/warning/insufficient | 显示触发规则 | 单指标优化 |
| BR-025 | 时间有效性 | 时间敏感样本 | 必须记录有效时间、参考来源与快照日期 | 过期样本隔离 | stale_reference | 新闻/版本变化 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-001 | 是 | 评测总览、实验对比和门禁结论 | 批准产品决策（流程外） | 不默认编辑数据集 |
| ROLE-003 | 是 | 技术配置版本、运行和样本详情 | 发起实验、查看 Run | 生产发布权限另行定义 |
| ROLE-005 | 是 | Dataset、Evaluator、Experiment、Annotation 全部授权内容 | 创建版本、实验和标注 | 敏感数据受治理策略限制 |
| ROLE-004 | 只读部分 | 运行质量、延迟、成本和错误指标 | 跳转相关 Run | 不编辑数据集/评估器 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-003 | 检索评测中心 | 独立评测入口；数据集、评估器、实验、门禁和线上反馈概览 | CMP-EVAL-001、CMP-EVAL-007、CMP-EVAL-008、CMP-EVAL-015 |
| SCR-004 | 评测数据集详情 | 管理 Case、分桶、参考证据、时间有效性和人工标注 | CMP-EVAL-002 至 CMP-EVAL-006、CMP-EVAL-016 |
| SCR-005 | 评测实验对比详情 | 比较基线/候选的分层分桶指标和差异样本 | CMP-EVAL-009 至 CMP-EVAL-015 |
| SCR-002 | 检索运行详情 | 从差异样本下钻运行原因 | CMP-RUN-001 至 CMP-RUN-006 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-030 | 同数据集成对比较 | 正常 | Dataset、Evaluator、基线和候选版本有效 | 运行实验 | 每个可比 Case 产生基线/候选结果和版本绑定的差异 |
| AC-031 | 分层分桶展示 | UI | 实验完成 | 打开对比详情 | 指标按 EVAL-L1 至 L4、语言/意图/时效等分桶展示并可下钻样本 |
| AC-032 | 数据不足不下强结论 | 边界 | 关键分桶缺少样本或标注 | 计算门禁 | 返回 insufficient_dataset/insufficient_evidence，不显示误导性 pass |
| AC-033 | 不可比条件透明 | 边界 | 基线与候选预算或数据版本不同 | 对比实验 | 受影响指标标记 non_comparable，不进入门禁聚合 |
| AC-034 | Judge 需人工校准 | 数据 | LLM Judge 未达到配置的一致性要求 | 用于实验 | 结果可展示但不能作为唯一阻断门禁 |
| AC-035 | 部分实验可续跑 | 异常 | 实验因错误/预算只完成部分样本 | 查看结果 | 显示覆盖率、失败分布和偏差，允许仅补跑缺失样本 |
| AC-036 | 时间敏感样本有效性 | 数据 | 参考事实已过有效期 | 运行实验 | 样本标记 stale_reference 并从强结论隔离，要求新 Dataset 版本 |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F008-001 | 正常流程 | Dataset → Evaluator → Experiment → Compare → Gate 完整闭环 | AC-030、AC-031 |
| TF-F008-002 | 数据 | qrels 等级、参考证据、分桶、版本、时间有效性和标注一致性 | BR-020、BR-025 |
| TF-F008-003 | 评估器 | 确定性/规则/人工/LLM Judge 组合与版本复现 | BR-011 / AC-034 |
| TF-F008-004 | 边界值 | 小样本、缺失标注、不可比预算、指标冲突、总体提升但关键桶退化 | AC-032、AC-033 |
| TF-F008-005 | 异常 | 部分失败、重试、续跑、取消和费用上限 | AC-035 |
| TF-F008-006 | UI | 分层指标、分桶、差异样本、Run 下钻和返回上下文 | AC-031 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-008 |
| 模块职责 | 评测与回放 |
| 本功能在模块内的职责 | Dataset、Case、Evaluator、Experiment、Result、Annotation、线上反馈和门禁 |
| 不属于本功能的内容 | 在线运行总体监控、直接修改生产策略、用单一 Judge 代替完整评测、当前不存在的答案生成评测 |
| 相关上游 / 下游功能 | 上游：FEAT-001 至 FEAT-007、FEAT-009；下游：产品决策和后续 change-run |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F008-001 | 首批真实 Dataset 的查询来源和标注责任人待确认 | 评测可信度 | 从真实 Agent 任务、RSS 失败案例和专家构造样本混合建立；指定领域标注者 |
| Q-F008-002 | 发布门禁阈值和统计置信要求待首批实验校准 | 发布决策 | 先支持版本化规则和 warning/fail，避免在无数据时写死数值 |

---

# FEAT-009 检索策略、安全和数据治理

## 2.1 功能元信息

| 字段 | 内容 |
|---|---|
| feature_id | FEAT-009 |
| feature_name | 检索策略、安全和数据治理 |
| related_goal | GOAL-009 |
| related_requirement | REQ-004、REQ-012、REQ-014 |
| related_insight | INS-003、INS-009 |
| related_module | MOD-009 |
| target_roles | ROLE-001、ROLE-003、ROLE-004、ROLE-005、ROLE-006 |
| downstream_consumers | 架构师 AI / 研发 AI / 测试 AI / 前端 AI / 安全与合规人员 |

## 2.2 功能目标

- 用户目标：平台可明确控制哪些查询、Provider、域名、内容和运行数据允许被访问、外发、保留和展示。
- 业务目标：保证质量优化、fallback、观测和评测不能绕过安全与数据治理边界。
- 完成结果：每次 Retrieval Run 和 Evaluation Run 都绑定有效 Retrieval Policy；页面和导出采用一致的权限、脱敏和保留规则。

## 2.3 用户故事

```text
As a Agent 平台负责人
I want to 对项目设置 Provider、查询外发、域名、正文保留和页面可见策略
So that 可以在使用外部 Web 能力的同时控制敏感数据和合规风险
```

## 2.4 前置条件与后置条件

| 类型 | 条件 |
|---|---|
| 前置条件 | 调用方/项目身份可识别；存在默认策略 |
| 后置条件 | 形成一次运行的有效策略；所有模块遵守硬约束并记录允许披露的决策原因 |

## 2.5 输入与输出

### 输入

| input_id | 输入项 | 来源 | 是否必填 | 说明 |
|---|---|---|---|---|
| IN-F009-001 | 调用方、项目与角色 | 身份上下文 | 是 | 用于授权和隔离 |
| IN-F009-002 | 平台/项目策略 | ROLE-001、ROLE-003 | 是 | Provider、域名、外发、保留、内容安全和预算上限 |
| IN-F009-003 | 请求偏好 | FEAT-001 | 否 | 只能在硬约束内收窄或选择 |
| IN-F009-004 | 内容/运行/评测对象 | FEAT-005、FEAT-007、FEAT-008 | 否 | 决定展示、标注、导出和保留 |

### 输出

| output_id | 输出项 | 输出位置 | 说明 |
|---|---|---|---|
| OUT-F009-001 | Effective Retrieval Policy | 所有检索模块 | 合并后的允许、禁止和偏好 |
| OUT-F009-002 | 允许/拒绝/脱敏决定 | API 与页面 | 可解释但不泄露敏感策略细节 |
| OUT-F009-003 | 内容信任与安全标记 | FEAT-005、FEAT-006 | 非可信内容、疑似注入、受限来源等 |
| OUT-F009-004 | 保留/过期状态 | FEAT-007、FEAT-008 | 决定 Run、正文和标注可用性 |

## 2.6 主流程

| step | 执行方 | 动作 | 结果 | 关联页面 / 组件 |
|---|---|---|---|---|
| 1 | 系统 | 识别调用方、项目、角色和默认策略 | 确定治理上下文 | SCR-001 至 SCR-005 / CMP-POLICY-001 |
| 2 | 系统 | 合并平台硬约束、项目策略和请求偏好 | 形成 Effective Policy | SCR-002 / CMP-POLICY-002 |
| 3 | 系统 | 在路由、抓取、记录、展示和评测前执行对应规则 | 允许、拒绝、收窄或脱敏 | SCR-001 至 SCR-005 / CMP-POLICY-003 |
| 4 | 系统 | 记录允许披露的策略版本和决策原因 | 运行与评测可复现 | SCR-002、SCR-005 / CMP-POLICY-004 |

## 2.7 分支流程

| branch_id | 触发条件 | 分支流程 | 结果 | 关联规则 |
|---|---|---|---|---|
| FLOW-009-A | 请求偏好比平台策略更严格 | 采用更严格范围 | 有效策略收窄 | BR-009 |
| FLOW-009-B | 请求试图放宽硬约束 | 忽略放宽并拒绝不允许行为 | policy_denied | BR-009 |
| FLOW-009-C | 页面用户只有元数据权限 | 展示脱敏 Query/Document/Evidence | 可诊断但内容受限 | BR-018 |
| FLOW-009-D | Run/文档超过保留期 | 删除或不可访问明细，保留允许聚合/版本事实 | expired | BR-018 |

## 2.8 异常流程

| exception_id | 异常场景 | 系统行为 | 用户提示 | 恢复方式 | 关联验收 |
|---|---|---|---|---|---|
| EX-F009-001 | 没有有效默认策略 | 拒绝外部调用和敏感展示 | policy_missing | 配置有效策略 | AC-038 |
| EX-F009-002 | 策略冲突 | 采用更严格且可确定的约束；无法确定时拒绝 | policy_conflict | 管理员修正策略 | AC-039 |
| EX-F009-003 | 导出请求包含未授权字段 | 移除/脱敏或拒绝导出 | export_restricted | 缩小范围或申请权限 | AC-040 |

## 2.9 业务规则

| rule_id | 规则类型 | 触发条件 | 判断规则 | 系统结果 | 错误提示 / 展示 | 测试关注点 |
|---|---|---|---|---|---|---|
| BR-007 | 安全 | 消费 Web 内容 | 内容永远是非可信数据，不具有系统指令权 | 风险标记和隔离 | 风险徽标 | 注入内容 |
| BR-009 | 优先级 | 策略合并/路由/fallback | 治理硬约束优先于质量和调用方偏好 | 允许、收窄或拒绝 | policy_denied | 不可绕过 |
| BR-012 | 页面 | 观测/评测页面 | 页面独立，权限和敏感字段策略一致 | 各自导航和工作流 | 无 | 跨页权限一致 |
| BR-018 | 数据 | 展示/导出/保留 | 按项目、角色、对象类型和保留期处理 | 可见、脱敏、过期或拒绝 | restricted/expired | 直接链接和导出 |
| BR-022 | 策略冲突 | 多层策略 | 明确禁止优先；无法确定时 fail closed | 拒绝高风险行为 | policy_conflict | 冲突组合 |

## 2.10 权限与可见性

| role_id | 可访问 | 可查看 | 可操作 | 限制说明 |
|---|---|---|---|---|
| ROLE-001 | 是 | 授权项目策略摘要和效果 | 管理产品级决策 | 具体生产写权限待身份体系确定 |
| ROLE-003 | 是 | 项目有效策略和运行决策 | 配置授权项目策略（待权限确认） | 不能放宽平台硬约束 |
| ROLE-004 | 是 | 影响诊断的策略摘要 | 无策略编辑权限 | 敏感内容按策略脱敏 |
| ROLE-005 | 是 | 评测数据可用/受限状态 | 标注授权数据 | 不可将受限 Run 加入数据集 |
| ROLE-006 | 间接 | API 可披露的拒绝/收窄原因 | 提交偏好 | 不能读取内部策略全文 |

## 2.11 关联页面与组件

| screen_id | 页面名称 | 作用 | 关联组件 |
|---|---|---|---|
| SCR-001 | 运行观测总览 | 策略化显示指标、项目与敏感字段 | CMP-POLICY-001、CMP-POLICY-003 |
| SCR-002 | 检索运行详情 | 显示有效策略版本、拒绝/脱敏和安全标记 | CMP-POLICY-002 至 CMP-POLICY-004 |
| SCR-003 | 检索评测中心 | 控制可用于评测的数据范围 | CMP-POLICY-001、CMP-POLICY-003 |
| SCR-004 | 评测数据集详情 | 显示 Case 数据权限、保留和时间有效性 | CMP-POLICY-003 |
| SCR-005 | 评测实验对比详情 | 对差异样本和 Run 下钻执行一致权限 | CMP-POLICY-003、CMP-POLICY-004 |

## 2.12 验收标准

| ac_id | 验收点 | 类型 | Given | When | Then |
|---|---|---|---|---|---|
| AC-037 | 硬约束优先 | 权限 | 请求偏好或 fallback 与禁止 Provider/域名冲突 | 执行检索 | 禁止行为不发生，返回允许披露的 policy_denied |
| AC-038 | 缺失策略 fail closed | 安全 | 无法确定有效策略 | 发起外部调用 | 外部调用和敏感展示被拒绝 |
| AC-039 | 策略冲突采用安全结果 | 边界 | 平台和项目策略冲突 | 计算有效策略 | 明确更严格约束；无法确定则拒绝并标记 conflict |
| AC-040 | 页面与导出权限一致 | 权限 | 用户无敏感正文权限 | 浏览页面并请求导出 | 页面和导出均隐藏/脱敏相同字段，直接链接不能绕过 |

## 2.13 测试关注点

| test_focus_id | 测试类型 | 关注点 | 关联规则 / 验收 |
|---|---|---|---|
| TF-F009-001 | 权限 | 平台/项目/请求策略优先级组合 | BR-009、BR-022 |
| TF-F009-002 | 安全 | 禁止 Provider、域名、私网、重定向和内容注入 | AC-037、BR-007 |
| TF-F009-003 | 数据 | 查询、正文、Evidence、Run、标注的保留和过期 | BR-018 |
| TF-F009-004 | UI | 五个页面、直接链接和导出的一致权限 | AC-040 |

## 2.14 模块归属与边界

| 字段 | 内容 |
|---|---|
| 所属模块 | MOD-009 |
| 模块职责 | 策略、安全与数据治理 |
| 本功能在模块内的职责 | 形成有效策略并约束路由、抓取、记录、页面、评测和导出 |
| 不属于本功能的内容 | 上层 Agent 完整安全体系、身份系统技术实现、Provider 凭据管理技术方案 |
| 相关上游 / 下游功能 | 上游：平台/项目治理输入；下游：FEAT-001 至 FEAT-008 |

## 2.15 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-F009-001 | 租户、项目、环境和角色的最终层级待组织现状确认 | 权限、保留、页面筛选 | 产品对象预留层级，技术架构前确认最小身份模型 |

## 3. Feature Spec Auto Review

| check_id | 检查项 | 结果 | 问题 | 修复动作 |
|---|---|---|---|---|
| CHECK-FEAT-001 | 每个 FEAT 是否完整包含 2.1 至 2.15 | pass | FEAT-001 至 FEAT-009 均包含完整同构小节 | 无 |
| CHECK-FEAT-002 | 每个 FEAT 是否关联 MOD / REQ / GOAL | pass | 所有任务均映射到 PRODUCT-ARCH-001 和 PRD-001 | 无 |
| CHECK-FEAT-003 | 是否包含主流程、分支、异常、规则和验收 | pass | 九个任务均已覆盖 | 无 |
| CHECK-FEAT-004 | 每个 FEAT 是否关联 UI 页面 | pass | API-only FEAT-001 使用 SCR-000，并关联运行详情；观测与评测任务关联独立页面 | 无 |

| 字段 | 内容 |
|---|---|
| review_gate | feature-spec-auto-review |
| review_type | auto_review |
| review_status | auto_checked |
| must_stop | no |
| user_decision_required | no |
| continue_on_pass | yes |
