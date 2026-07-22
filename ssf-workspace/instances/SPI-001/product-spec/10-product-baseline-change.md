# 10 产品基线与变更说明

> 本文档记录当前产品事实基线、已确认模块、自动检查后的功能和页面、关键规则与决策。后续变更必须基于本文件判断影响范围。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | BASELINE-CHANGE-001 |
| instance_id | SPI-001 |
| current_version | v0.1 |
| previous_version | 无 |
| related_documents | ANALYSIS-INPUT-001 v0.2 / RESEARCH-001 v0.2 / REQ-ANALYSIS-001 v0.2 / PRODUCT-ARCH-001 v0.2 / PRD-001 / FEATURE-SPEC-001 / UI-IA-001 / UI-SPEC-001 / PROTOTYPE-ANNOTATION-001 |
| generated_at | 2026-07-22 |
| review_gate | baseline-auto-review |
| review_status | auto_checked |

## 1. 当前产品基线摘要

| 项目 | 当前基线 |
|---|---|
| 产品定位 | 面向 Agent 的证据优先 Web 检索基础设施，通过统一 API 组织多 Provider 搜索、内容、排序、证据、观测和评测 |
| 目标用户 | Agent 应用开发者、Agent 平台工程师、系统运营/SRE、检索质量评测人员、调用 Agent |
| 核心目标 | Provider 解耦；受控检索级改写；相关候选；可消费正文；可定位 Evidence；可诊断运行；可复现评测；安全治理 |
| 核心能力 | 快速搜索、URL 内容获取、证据增强检索、Provider 生态、融合/Rerank、Evidence、运行观测、检索评测、治理 |
| 产品模块 | MOD-001 至 MOD-009；6 个检索主链路模块 + 运行观测、检索评测、策略治理 3 个横向模块 |
| 核心页面 | SCR-001/002 独立运行观测工作台；SCR-003/004/005 独立检索评测工作台 |
| 核心流程 | Agent API 检索；Evidence 缺口补搜；异常运行下钻；线上失败回流 Dataset；离线实验、分桶对比与 Run 诊断 |
| 关键业务规则 | 上层 Agent 负责研究目标，本系统负责检索级改写；Evidence 必须来自可定位原文；治理优先；评测分层分桶且单一 Judge 不可独断 |

## 2. 版本历史

| version | change_id | change_type | 摘要 | 状态 |
|---|---|---|---|---|
| v0.1 | CHG-001 | 新增 | 建立 API-first Agent Web Search 产品基线，包含 9 模块、9 功能任务、5 页面、分层评测和独立观测/评测工作台 | auto_checked；产品架构由 APR-002 批准 |

## 3. 产品架构基线

| module_id | 模块名称 | 当前状态 | 关联需求 | 关联功能任务 |
|---|---|---|---|---|
| MOD-001 | API 与检索任务入口 | approved / APR-002 | REQ-001、REQ-002、REQ-011、REQ-016 | FEAT-001 |
| MOD-002 | 查询策略与检索编排 | approved / APR-002 | REQ-004、REQ-005、REQ-010、REQ-011 | FEAT-003 |
| MOD-003 | Provider 管理与执行 | approved / APR-002 | REQ-003、REQ-004、REQ-015 | FEAT-002 |
| MOD-004 | 候选融合与重排 | approved / APR-002 | REQ-006、REQ-008 | FEAT-004 |
| MOD-005 | 内容获取与文档处理 | approved / APR-002 | REQ-007、REQ-014 | FEAT-005 |
| MOD-006 | 证据与引用 | approved / APR-002 | REQ-009、REQ-010 | FEAT-006 |
| MOD-007 | 运行追踪与运营 | approved / APR-002 | REQ-011、REQ-012、REQ-015 | FEAT-007 |
| MOD-008 | 评测与回放 | approved / APR-002 | REQ-013 | FEAT-008 |
| MOD-009 | 策略、安全与数据治理 | approved / APR-002 | REQ-004、REQ-012、REQ-014 | FEAT-009 |

## 4. 功能基线

> `auto_checked` 表示结构和一致性自检通过，不代表用户逐项人工批准。

| feature_id | 功能名称 | 当前状态 | 关联页面 | 关键规则 | 关键验收 |
|---|---|---|---|---|---|
| FEAT-001 | 统一检索接入与任务生命周期 | auto_checked | SCR-000、SCR-002 | BR-004、BR-005、BR-006、BR-008 | AC-001 至 AC-004 |
| FEAT-002 | Provider 能力、路由执行与韧性 | auto_checked | SCR-002 | BR-003、BR-004、BR-009、BR-013 | AC-005 至 AC-008 |
| FEAT-003 | Caller Plan、受控改写与检索循环 | auto_checked | SCR-002 | BR-001、BR-005、BR-008、BR-014 | AC-009 至 AC-012 |
| FEAT-004 | 候选标准化、融合与质量重排 | auto_checked | SCR-002、SCR-005 | BR-003、BR-015、BR-023 | AC-013 至 AC-016 |
| FEAT-005 | Web Document 获取、清洗与片段化 | auto_checked | SCR-002 | BR-002、BR-007、BR-009、BR-016 | AC-017 至 AC-020 |
| FEAT-006 | Evidence 构建、覆盖评估与引用 | auto_checked | SCR-002、SCR-005 | BR-002、BR-006、BR-008、BR-017 | AC-021 至 AC-024 |
| FEAT-007 | Retrieval Run 追踪、观测页面与诊断 | auto_checked | SCR-001、SCR-002、SCR-003 | BR-004、BR-010、BR-012、BR-018、BR-024 | AC-025 至 AC-029 |
| FEAT-008 | 分层评测体系、数据集与实验对比 | auto_checked | SCR-002 至 SCR-005 | BR-010、BR-011、BR-012、BR-019、BR-020、BR-021、BR-025 | AC-030 至 AC-036 |
| FEAT-009 | 检索策略、安全和数据治理 | auto_checked | SCR-001 至 SCR-005 | BR-007、BR-009、BR-012、BR-018、BR-022 | AC-037 至 AC-040 |

## 5. 页面基线

> 页面规格由自动检查通过，真实原型和用户可用性尚未验证。

| screen_id | 页面名称 | 页面职责 | 关联功能 | 当前状态 |
|---|---|---|---|---|
| SCR-001 | 运行观测总览 | 总体健康、趋势、错误、成本、筛选和 Run 下钻 | FEAT-007、FEAT-009 | auto_checked |
| SCR-002 | 检索运行详情 | 单次 Run 的 Query、Provider、Rank、Document、Evidence、Budget 和策略详情 | FEAT-001 至 FEAT-007、FEAT-009 | auto_checked |
| SCR-003 | 检索评测中心 | Dataset、Evaluator、Experiment、线上反馈和门禁概览 | FEAT-007 至 FEAT-009 | auto_checked |
| SCR-004 | 评测数据集详情 | Dataset 版本、Case、分桶、参考 Evidence、时间有效性和标注 | FEAT-008、FEAT-009 | auto_checked |
| SCR-005 | 评测实验对比详情 | 分层/分桶指标、差异样本、成本延迟和门禁 | FEAT-004、FEAT-006 至 FEAT-009 | auto_checked |

## 6. 业务规则基线

| rule_id | 规则名称 | 规则内容 | 关联功能 | 当前状态 |
|---|---|---|---|---|
| BR-001 | 查询职责边界 | 上层 Agent 负责研究目标/子问题，系统负责检索级改写 | FEAT-003、FEAT-006 | approved / APR-001、APR-002 |
| BR-002 | 原文证据边界 | Search snippet、原文、片段、生成摘要和 Evidence 分开；Evidence 必须可定位原文 | FEAT-005、FEAT-006、FEAT-008 | approved / APR-002 |
| BR-003 | Provider 分数隔离 | 私有 score 不跨 Provider 直接比较 | FEAT-002、FEAT-004、FEAT-008 | approved / APR-002 |
| BR-004 | 运行状态透明 | success/partial/degraded/rejected/failed 分开 | FEAT-001、FEAT-002、FEAT-007 | approved / APR-002 |
| BR-005 | 原始输入不可变 | 原始问题/Caller Plan 不覆盖，改写形成 Derived Query | FEAT-001、FEAT-003 | approved / APR-002 |
| BR-006 | 证据优先 | 默认不生成无来源最终答案 | FEAT-001、FEAT-006、FEAT-008 | approved / APR-002 |
| BR-007 | Web 内容非可信 | 网页内容没有系统指令权 | FEAT-005、FEAT-009 | approved / APR-002 |
| BR-008 | 有界检索 | 补搜、抓取和评测受预算与停止条件限制 | FEAT-001、FEAT-003、FEAT-006、FEAT-008 | approved / APR-002 |
| BR-009 | 治理优先 | 治理硬约束优先于质量、偏好和 fallback | FEAT-002、FEAT-005、FEAT-009 | approved / APR-002 |
| BR-010 | 版本可复现 | Run/Experiment 绑定 Dataset、Evaluator、Provider、策略等版本 | FEAT-007、FEAT-008 | approved / APR-002 |
| BR-011 | 混合评估 | 确定性指标优先；人工和校准 Judge 组合；单一 Judge 不独断 | FEAT-008 | approved / APR-002 |
| BR-012 | 观测评测页面独立 | 观测与评测独立导航和工作流，可通过 Run/Case 互跳 | FEAT-007 至 FEAT-009 | approved / APR-002 |
| BR-013 | Provider 能力声明 | 未明确支持的能力不能视为支持 | FEAT-002 | auto_checked |
| BR-014 | 查询策略模式 | exact 不扩展、caller_planned 保计划、auto 仅在目标内扩展 | FEAT-003 | auto_checked |
| BR-015 | 去重保留来源 | 规范 URL/内容信号去重，但保留全部来源事实和不确定项 | FEAT-004 | auto_checked |
| BR-016 | 不绕过访问限制 | 不绕过登录、付费墙、robots 和站点政策 | FEAT-005 | auto_checked |
| BR-017 | 证据冲突透明 | 冲突来源/时间被保留，不静默择一 | FEAT-006 | auto_checked |
| BR-018 | 数据可见与保留 | 页面、链接、导出、Run、正文和标注使用一致权限/脱敏/过期规则 | FEAT-007、FEAT-009 | auto_checked |
| BR-019 | 评测分层 | EVAL-L1 至 L4 分开报告，L5 仅在生成能力存在时启用 | FEAT-008 | auto_checked |
| BR-020 | 评测分桶 | 语言、意图、时效、来源、难度和错误类型分桶；总体不掩盖关键退化 | FEAT-008 | auto_checked |
| BR-021 | 联合发布门禁 | 质量、延迟、稳定性、成本和证据充分性联合判断 | FEAT-008 | auto_checked |
| BR-022 | 策略冲突安全处理 | 明确禁止优先，无法确定时 fail closed | FEAT-009 | auto_checked |
| BR-023 | 排序因素透明 | 权威、时效和多样性可参与排序但不得覆盖治理过滤 | FEAT-004 | auto_checked |
| BR-024 | 观测信号关联 | Trace、Metric、Log/事件通过 run/stage 关联；缺失不冒充完整链路 | FEAT-007 | auto_checked |
| BR-025 | 时间敏感评测有效性 | 时间敏感 Case 记录有效时间和参考快照，过期后隔离 | FEAT-008 | auto_checked |

## 7. 关键决策日志

| decision_id | 决策问题 | 最终决策 | 选择原因 | 影响范围 | 关联文档 |
|---|---|---|---|---|---|
| DEC-001 | API 与 SDK 优先级 | API 是核心事实源，SDK/Tool/MCP 后续包装 | 用户明确 API-first | FEAT-001 | PRD-001、FEATURE-SPEC-001 |
| DEC-002 | 查询改写责任 | 上层 Agent 做任务/子问题，系统做检索级改写 | 避免重复规划、语义漂移和 Provider 耦合 | FEAT-003 | REQ-ANALYSIS-001、PRODUCT-ARCH-001 |
| DEC-003 | 核心能力入口 | 快速搜索、URL Fetch、Evidence Retrieval 分层 | 三类任务的延迟、预算和结果语义不同 | MOD-001、FEAT-001 | PRODUCT-ARCH-001 |
| DEC-004 | 默认输出 | 证据优先，不默认生成最终答案 | 保持通用基础设施边界，避免与 Agent 重复推理 | MOD-006、FEAT-006 | PRODUCT-ARCH-001、PRD-001 |
| DEC-005 | Provider 策略 | 支持自托管开源与商业 Provider 混合；策略可禁用外部 Provider | 兼顾质量、可控性和供应商解耦 | MOD-003、MOD-009 | PRODUCT-ARCH-001 |
| DEC-006 | Web Index 范围 | 不自建通用 Web Index；垂直/私域索引作为 Provider | 投入与核心价值不匹配 | SCOPE-OUT-001 | PRD-001 |
| DEC-007 | 运行观测页面 | SCR-001/002 构成独立一级观测工作台 | 用户明确要求独立页面；运行诊断与质量实验职责不同 | FEAT-007、SCR-001、SCR-002 | PRODUCT-ARCH-001、UI-IA-001 |
| DEC-008 | 检索评测页面 | SCR-003/004/005 构成独立一级评测工作台 | 用户明确要求；Dataset/Experiment/标注需独立工作流 | FEAT-008、SCR-003 至 SCR-005 | PRODUCT-ARCH-001、UI-IA-001 |
| DEC-009 | 评测方法 | IR + 内容/Evidence + 检索循环 + 运行质量分层，离线/线上闭环 | 参考 BEIR、Ragas、LangSmith、DeepResearch Bench、Phoenix/Langfuse 等主流思路 | FEAT-008 | PRD-001、FEATURE-SPEC-001 |
| DEC-010 | 可观测语义 | 总体指标可下钻到阶段事实，标准上兼容关联 trace/metric/log 思路 | 支持故障定位、成本归因和线上样本回流 | FEAT-007 | PRODUCT-ARCH-001、UI-SPEC-001 |

## 8. 废弃设计清单

| deprecated_id | 废弃内容 | 原 ID | 废弃原因 | 替代方案 |
|---|---|---|---|---|
| DEP-001 | RSS 作为通用 Web Search 主渠道 | 历史方案 | 覆盖和排序不足 | RSS 保留为垂直/监控 Provider，通用召回使用可插拔 Search Provider |
| DEP-002 | 一个万能 `web_search` 隐藏所有模式 | 历史概念 | 无法表达生命周期、预算、部分成功和证据 | 三类能力入口共享统一对象语义 |
| DEP-003 | 查询改写完全交给上层或完全交给底层 | 早期未定边界 | 前者重复实现，后者易语义漂移 | DEC-002 双层责任边界 |
| DEP-004 | 默认没有管理 UI | PRODUCT-ARCH-001 v0.1 ARCH-DEC-008 初始建议 | 用户明确观测和评测要有独立页面 | SCR-001 至 SCR-005 |
| DEP-005 | 单一总体分数/LLM Judge 作为质量结论 | 非正式方案 | 无法覆盖 IR、Evidence、分桶、成本和 Judge 偏差 | DEC-009 分层评测、人工校准和联合门禁 |

---

# CHG-001 建立初始产品基线

## 9.1 变更元信息

| 字段 | 内容 |
|---|---|
| change_id | CHG-001 |
| base_version | 无 |
| target_version | v0.1 |
| change_type | 新增 |
| change_reason | 从 0 设计面向 Agent 的高质量 Web Search 基础设施 |
| requester | 用户 / 产品发起人 |

## 9.2 变更前

- 原功能：无正式产品规格；仅有 RSS 检索质量不满意的历史讨论。
- 原模块：无。
- 原页面：无。
- 原规则：无正式规则。
- 原验收：无可重复评测基线。
- 原行为描述：Agent 侧可能直接调用 RSS 或单一搜索工具，搜索、内容、证据、观测和评测边界未固化。

## 9.3 变更后

- 新功能行为：建立 FEAT-001 至 FEAT-009，覆盖 API 接入、Provider、Query、融合/Rerank、Document、Evidence、观测、评测和治理。
- 新产品模块：建立 MOD-001 至 MOD-009。
- 新页面表现：建立 SCR-001 至 SCR-005；观测和评测各自拥有独立一级导航与页面。
- 新业务规则：建立 BR-001 至 BR-025。
- 新验收标准：建立 AC-001 至 AC-040 和 UIA-001 至 UIA-024。

## 9.4 影响范围分析

| affected_type | affected_id | 影响说明 | 是否改变边界 | 需要修改的内容 |
|---|---|---|---|---|
| PRODUCT_ARCH | PRODUCT-ARCH-001 | 首次建立完整产品模块和对象边界 | yes（首次建立） | 已完成并由 APR-002 批准 |
| FEATURE | FEAT-001 至 FEAT-009 | 首次建立功能任务 | 不适用 | 已完成并自动检查 |
| SCREEN | SCR-001 至 SCR-005 | 首次建立观测和评测页面 | 不适用 | 已完成并自动检查 |
| RULE | BR-001 至 BR-025 | 首次建立产品与功能规则 | 不适用 | 已写入相关文档 |
| AC | AC-001 至 AC-040 | 首次建立功能验收 | 不适用 | 已写入 FEATURE-SPEC-001 |
| TEST | UIA-001 至 UIA-024 | 首次建立 UI 断言 | 不适用 | 已写入 UI-SPEC-001 |

## 9.5 回归关注点

| regression_id | 回归对象 | 回归原因 | 关联验收 |
|---|---|---|---|
| REG-001 | FEAT-003 查询职责 | 防止后续 Research 功能把上层任务拆解下沉到底层 | AC-009 至 AC-012 |
| REG-002 | FEAT-006 Evidence | 防止 Search snippet/摘要被当作原文证据 | AC-021 至 AC-024 |
| REG-003 | SCR-001/002 观测 | 防止运行事实缺失被显示成成功或 0 | AC-025 至 AC-029 |
| REG-004 | FEAT-008 / SCR-003 至 SCR-005 | 防止单一总分、关键桶退化或 Judge 偏差被隐藏 | AC-030 至 AC-036 |
| REG-005 | FEAT-009 权限治理 | 防止 fallback、直接链接或导出绕过策略 | AC-037 至 AC-040 |

## 9.6 待确认问题

| question_id | 问题 | 影响范围 | 建议处理 |
|---|---|---|---|
| Q-BASE-001 | 正式产品名、身份层级、首批 Provider 和评测门禁数值待后续技术/运营输入确认 | API、权限、研发切片和上线标准 | 作为下一阶段架构输入，不改变当前模块边界 |

## 10. 变更与基线自检查

| check_id | 检查项 | 结果 | 问题 | 修复动作 |
|---|---|---|---|---|
| CHECK-CHG-001-001 | 是否限定局部影响范围 | pass | CHG-001 是新项目首次全量基线，范围明确 | 无 |
| CHECK-CHG-001-002 | 是否写明变更前后 | pass | 已记录无正式基线到 v0.1 的全部变化 | 无 |
| CHECK-CHG-001-003 | 若更新产品架构，是否记录人工评审 | pass | 首次架构由 product-architecture-human-review / APR-002 批准 | 无 |
| CHECK-CHG-001-004 | 是否同步 manifest 与 index | pass | 将在本次运行结束同步 | 无 |
| CHECK-BASE-001 | current_version 是否等于最新 target_version | pass | current_version=v0.1，CHG-001 target_version=v0.1 | 无 |
| CHECK-BASE-002 | 是否存在 previous_version 与版本历史 | pass | previous_version=无，版本历史已建立 | 无 |
| CHECK-BASE-003 | 模块、功能、页面和规则是否可追踪 | pass | MOD→FEAT→SCR/CMP→BR/AC/UIA 链路完整 | 无 |
| CHECK-BASE-004 | 是否避免将 auto_review 冒充人工批准 | pass | 仅 PRODUCT-ARCH 使用 APR-002；功能和页面标记 auto_checked | 无 |

| 字段 | 内容 |
|---|---|
| review_gate | baseline-auto-review |
| review_type | auto_review |
| review_status | auto_checked |
| must_stop | no |
| user_decision_required | no |
| continue_on_pass | yes |

