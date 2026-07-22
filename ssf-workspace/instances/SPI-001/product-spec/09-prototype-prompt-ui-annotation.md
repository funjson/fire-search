# 09 原型生成 Prompt 与 UI 标注说明

> 本文档把五个管理页面的产品规格转换为原型生成约束，并将关键 UI 元素绑定到功能、规则和验收标准。本文档不代表真实原型已经生成。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | PROTOTYPE-ANNOTATION-001 |
| instance_id | SPI-001 |
| version | v0.1 |
| base_ui_ia | UI-IA-001 |
| base_ui_spec | UI-SPEC-001 |
| base_product_architecture | PRODUCT-ARCH-001 v0.2 / APR-002 |
| generated_at | 2026-07-22 |
| review_gate | prototype-auto-review |
| review_status | auto_checked |

## 1. 原型生成总约束

| 约束项 | 内容 |
|---|---|
| 原型类型 | 高保真可点击 Web 管理工作台原型 |
| 端类型 | 桌面 Web，1280px 以上工作区优先 |
| 视觉风格 | 专业工程与数据产品；中性背景；高信息密度；状态颜色辅以文字和图标 |
| 设计关键词 | 可解释、可信任、可下钻、可比较、权限透明、数据密度高但层级清晰 |
| 组件风格 | 表格固定表头；图表带文本/表格替代；详情使用时间线、分栏和抽屉；危险/受限操作清晰标记 |
| 文案风格 | 使用明确中文名称并保留必要技术状态词；例如“部分成功（partial）”“观测数据不完整” |
| 导航约束 | 一级导航严格只有本规格相关的“运行观测”和“检索评测”；二者独立但支持 Run/Case/Experiment 互跳 |
| 权限约束 | 页面、直接链接、弹窗、原文查看和导出必须一致脱敏；显示受限原因，不用空白替代 |
| ID 使用 | SCR/CMP/FEAT/BR/AC 只作为 Frame、Layer、Annotation 或开发交付标记，不作为用户可见文案 |
| 禁止生成内容 | Provider/策略配置页、营销首页、通用搜索页、用户管理页、生产发布按钮、答案生成页、未定义指标或操作 |
| 输出要求 | 五个页面 Frame、主要状态 Variant、可点击跨页流程、组件 layer 保留 CMP ID、关键元素带 annotation |

## 2. 页面级原型 Prompt

# SCR-001 运行观测总览 Prompt

```text
请生成页面：SCR-001 运行观测总览。
页面目标：帮助平台工程师和 SRE 从总体运行量、状态、延迟、成本和错误趋势识别异常，并下钻到单次 Retrieval Run。
端类型：桌面 Web 管理工作台。
目标用户：ROLE-001、ROLE-003、ROLE-004、ROLE-005（受限）。
关联功能：FEAT-007、FEAT-009。

页面布局：
- 左侧一级导航，突出“运行观测”；“检索评测”为独立同级导航。
- 顶部固定项目、环境、时间范围、时区：CMP-OBS-001。
- 第一行不超过 8 个 KPI：CMP-OBS-002，分别显示请求量、success、partial/degraded、failed、P95、成本、fallback 等，状态不可合并。
- 中部两列：趋势图 CMP-OBS-003；阶段耗时/Provider 错误/Fetch 失败/停止原因分布 CMP-OBS-004。
- 下部筛选条 CMP-OBS-005 与高密度运行表 CMP-OBS-006。
- 存在采样、缺失或脱敏时显示 CMP-POLICY-001 数据覆盖说明。

交互要求：
- 所有图表和表格共享相同筛选上下文。
- 框选趋势时间或点击错误分布后联动过滤运行列表。
- 点击运行进入 SCR-002，返回后恢复筛选。
- 有权限时可将运行加入评测候选并进入 SCR-003。

状态要求：正常、加载、空态、部分数据、错误、无权限。
视觉要求：工程数据工作台；异常突出但不使用大面积红色；图表必须有数值和覆盖率说明。
不要生成：质量实验编辑、Provider 配置、策略编辑、虚构的总质量分数。
```

# SCR-002 检索运行详情 Prompt

```text
请生成页面：SCR-002 检索运行详情。
页面目标：还原单次检索从请求、策略、Query、Provider、Rank、Document 到 Evidence 的全过程并定位问题。
端类型：桌面 Web。
目标用户：ROLE-001、ROLE-003、ROLE-004、ROLE-005。
关联功能：FEAT-001 至 FEAT-007、FEAT-009。

页面布局：
- 顶部固定 Run 摘要 CMP-RUN-001：状态、模式、时间、版本、耗时、成本、项目和返回来源。
- 下方阶段时间线 CMP-RUN-002，显示并行、重试、耗时、错误和缺失阶段。
- 主区左侧阶段树，右侧详情：Provider CMP-RUN-003、预算 CMP-RUN-004、错误 CMP-RUN-005；Query CMP-QUERY-001 至 004；Rank CMP-RANK-001 至 005；Document CMP-DOC-001 至 005；Evidence CMP-EVID-001 至 005。
- 策略版本与脱敏说明：CMP-POLICY-002 至 004。
- 动作区：CMP-RUN-006 加入评测候选/错误标记。

交互要求：
- 点击阶段定位详情；点击 Derived Query 过滤其 Invocation、Hit 和 Evidence。
- 原始、融合、Rerank 排名可切换，保持候选身份一致。
- 点击 Evidence 定位 Web Document 原文；无权限或过期时显示明确受限状态。
- 从 SCR-005 进入时返回原实验和样本位置；从 SCR-001 进入时返回原筛选。

状态要求：正常、加载、观测不完整、已过期、脱敏、错误、无权限。
视觉要求：时间线与对象关系优先；失败阶段自动展开；原文区域使用安全边界提示。
不要生成：修改历史 Run、编辑生产策略、把 Search snippet 或模型摘要标为 Evidence。
```

# SCR-003 检索评测中心 Prompt

```text
请生成页面：SCR-003 检索评测中心。
页面目标：作为独立评测一级入口，管理 Dataset、Evaluator、Experiment、线上反馈候选和发布门禁概览。
端类型：桌面 Web。
目标用户：ROLE-001、ROLE-003、ROLE-005、ROLE-004（只读部分）。
关联功能：FEAT-007、FEAT-008、FEAT-009。

页面布局：
- 左侧一级导航突出“检索评测”，与“运行观测”同级而非子页。
- 顶部显示项目范围、数据权限和最近门禁 CMP-EVAL-015。
- Dataset 列表 CMP-EVAL-017：版本、Case、分桶、标注覆盖、有效性。
- Evaluator Set 列表 CMP-EVAL-007：EVAL-L1 至 L5、类型、版本、参考要求、Judge 校准状态。
- Experiment 列表 CMP-EVAL-018 与创建实验抽屉 CMP-EVAL-008。
- 线上反馈候选/待复核区 CMP-EVAL-001，可从 Run 加入 Dataset 草稿。

交互要求：
- 点击 Dataset 进入 SCR-004；点击 Experiment/门禁触发项进入 SCR-005。
- 创建实验必须选择固定 Dataset、Evaluator、基线、候选和预算版本。
- 数据不足、不可比或 Judge 未校准时不可显示误导性通过。

状态要求：正常、加载、空态、部分实验、错误、无权限。
视觉要求：资产管理与实验工作流清晰；门禁卡同时展示状态和触发规则。
不要生成：单一“AI 评分”、直接修改生产路由、把线上无参考指标与离线有参考分数混算。
```

# SCR-004 评测数据集详情 Prompt

```text
请生成页面：SCR-004 评测数据集详情。
页面目标：管理版本化 Evaluation Case、语言/意图/时效/难度分桶、qrels、参考 Evidence、来源快照和人工标注。
端类型：桌面 Web。
目标用户：ROLE-003、ROLE-005、ROLE-001（只读）。
关联功能：FEAT-008、FEAT-009。

页面布局：
- 顶部 Dataset 身份与版本选择 CMP-EVAL-002，历史版本只读。
- 覆盖矩阵 CMP-EVAL-003 和质量报告 CMP-EVAL-006，突出标注不足、重复/泄漏风险和 stale_reference。
- 主表 CMP-EVAL-004 展示 Case、分桶、参考状态、来源 Run 和标注状态。
- 右侧详情 CMP-EVAL-005 显示 query、qrels、参考 Evidence、来源快照和有效时间。
- 标注抽屉 CMP-EVAL-016，记录等级相关性、Evidence 支持、错误分类、标注者和复核状态。

交互要求：
- 点击分桶过滤 Case；点击来源 Run 进入 SCR-002 并能返回。
- supported/refuted 标注必须关联可定位原文。
- 时间敏感 Case 必须显示有效时间和快照日期，过期后需要新版本。

状态要求：正常、加载、空态、标注不足、参考过期、错误、无权限。
视觉要求：版本和数据质量持续可见；过期/不足不只用颜色。
不要生成：覆盖历史版本、无证据的支持标注、将受限 Run 加入 Dataset。
```

# SCR-005 评测实验对比详情 Prompt

```text
请生成页面：SCR-005 评测实验对比详情。
页面目标：比较基线和候选的分层/分桶指标、差异样本、延迟成本和门禁，并下钻 Retrieval Run。
端类型：桌面 Web。
目标用户：ROLE-001、ROLE-003、ROLE-005、ROLE-004（只读部分）。
关联功能：FEAT-004、FEAT-006 至 FEAT-009。

页面布局：
- 顶部实验摘要 CMP-EVAL-019：Dataset、Evaluator、基线/候选、预算、覆盖、费用和状态。
- 门禁结论 CMP-EVAL-015：pass/fail/warning/insufficient/non_comparable 和触发规则。
- 分层 Tab：EVAL-L1 检索指标 CMP-EVAL-009/010；EVAL-L2 内容/证据 CMP-EVAL-011；EVAL-L3/L4 循环与运行质量 CMP-EVAL-012。
- 分桶热力图/表 CMP-EVAL-013：语言、意图、时效、来源、难度、错误类型，必须显示样本量和覆盖。
- 差异样本表 CMP-EVAL-014：改善、退化、无变化、不可比、需复核，支持打开基线/候选 Run。
- 人工复核抽屉 CMP-EVAL-016。

交互要求：
- 切换评测层级不丢失分桶/样本筛选。
- 点击退化分桶过滤差异样本；点击 Run 进入 SCR-002 并返回原位置。
- partial 实验只允许续跑缺失样本。
- 未校准 Judge 可展示但不能单独形成阻断门禁。

状态要求：运行中、正常、部分完成、失败、不可比、数据不足、无权限。
视觉要求：不设计单一总分仪表盘；质量、延迟、稳定性和成本并列；关键桶退化必须醒目。
不要生成：生产发布按钮、手动把 insufficient 改成 pass、无版本的指标、当前不存在的答案/报告评分。
```

## 3. 流程级原型 Prompt

### FLOW-UI-001 运行异常下钻

```text
生成可点击流程：SCR-001 → SCR-002 → SCR-001。
用户在 SCR-001 选择项目/时间，点击延迟或错误分布，再点击某条 Run。
SCR-002 自动定位失败或耗时最长阶段。
返回 SCR-001 时恢复时间、项目和所有筛选。
覆盖正常 Run、telemetry_incomplete、run_expired 和无正文权限四种路径。
```

### FLOW-UI-002 线上失败回流评测

```text
生成可点击流程：SCR-001 或 SCR-002 → SCR-003 → SCR-004。
有权限用户选择异常 Run，点击“加入评测候选”。
SCR-003 显示候选来源和权限状态；选择 Dataset 草稿后进入 SCR-004。
在 SCR-004 补充分桶、参考 Evidence、时间有效性和人工标注。
无权限或 Run 已过期时禁止加入，并显示原因。
```

### FLOW-UI-003 评测实验与失败样本诊断

```text
生成可点击流程：SCR-003 → SCR-005 → SCR-002 → SCR-005 → SCR-004。
在 SCR-003 创建实验并打开 SCR-005。
SCR-005 展示 EVAL-L1 至 L4、分桶和门禁；点击退化样本打开候选 Run 的 SCR-002。
返回 SCR-005 后保留层级、分桶和样本位置。
点击 Dataset 版本进入 SCR-004 查看参考和标注。
覆盖 normal、partial、non_comparable、insufficient_dataset 四种实验状态。
```

## 4. UI 标注总表

| annotation_id | screen_id | component_id | feature_id | rule_id | ac_id | 标注说明 | 实现注意 | 测试断言 |
|---|---|---|---|---|---|---|---|---|
| ANN-001 | SCR-001 | CMP-OBS-001 | FEAT-007 | BR-024 | AC-025 | 全页唯一筛选上下文 | 图表/列表共享查询条件和更新时间 | UIA-001 |
| ANN-002 | SCR-001 | CMP-OBS-002 | FEAT-007 | BR-004 | AC-025 | 五类终态分开统计 | 缺失数据不能显示为 0 | UIA-002、UIA-003 |
| ANN-003 | SCR-001 | CMP-OBS-006 | FEAT-007 | BR-018 | AC-029 | 运行列表权限化展示 | 直接链接与导出同权限 | UIA-004 |
| ANN-004 | SCR-002 | CMP-RUN-002 | FEAT-007 | BR-024 | AC-026 | 阶段时间线 | 缺失阶段明确占位 | UIA-005 |
| ANN-005 | SCR-002 | CMP-QUERY-001 | FEAT-003 | BR-001 | AC-009 | 原始问题/Caller Plan | 不与 Derived Query 合并 | UIA-006 |
| ANN-006 | SCR-002 | CMP-QUERY-002 | FEAT-003 | BR-005 | AC-009 | 派生查询表 | 显示父子、目的、类型、Provider | UIA-006 |
| ANN-007 | SCR-002 | CMP-RANK-003 | FEAT-004 | BR-003 | AC-013 | 融合排名 | 不跨 Provider 直接展示混合私有分数 | UIA-007 |
| ANN-008 | SCR-002 | CMP-DOC-003 | FEAT-005 | BR-007 | AC-029 | Web Document 原文 | 非可信内容边界、权限脱敏 | UIA-008、UIA-009 |
| ANN-009 | SCR-002 | CMP-EVID-002 | FEAT-006 | BR-002 | AC-021 | Evidence 原文 | 点击定位原文；生成摘要不可作为证据 | UIA-008 |
| ANN-010 | SCR-002 | CMP-EVID-004 | FEAT-006 | BR-017 | AC-023 | Coverage/冲突矩阵 | 冲突不静默消解 | UIA-008 |
| ANN-011 | SCR-003 | CMP-EVAL-017 | FEAT-008 | BR-010 | AC-030 | Dataset 列表 | 必须显示固定版本和有效性 | UIA-011 |
| ANN-012 | SCR-003 | CMP-EVAL-007 | FEAT-008 | BR-011 | AC-034 | Evaluator 列表 | 显示类型、版本和 Judge 校准状态 | UIA-011、UIA-012 |
| ANN-013 | SCR-003 | CMP-EVAL-015 | FEAT-008 | BR-021 | AC-032 | 门禁结论 | 数据不足/不可比不能显示 pass | UIA-012 |
| ANN-014 | SCR-004 | CMP-EVAL-003 | FEAT-008 | BR-020 | AC-031 | 分桶覆盖 | 每桶显示样本数和标注覆盖 | UIA-015 |
| ANN-015 | SCR-004 | CMP-EVAL-005 | FEAT-008 | BR-025 | AC-036 | 参考证据与时间 | 时间敏感样本显示有效期/快照 | UIA-016、UIA-017 |
| ANN-016 | SCR-004 | CMP-EVAL-016 | FEAT-008 | BR-011 | AC-034 | 人工标注 | 支持判断需定位证据和标注者 | UIA-016 |
| ANN-017 | SCR-005 | CMP-EVAL-009 | FEAT-008 | BR-019 | AC-031 | IR 指标层 | nDCG/MRR/Recall/Precision 不混入证据层 | UIA-020 |
| ANN-018 | SCR-005 | CMP-EVAL-011 | FEAT-008 | BR-019 | AC-031 | 内容/证据指标层 | 与 L1/L3/L4 分开 | UIA-020 |
| ANN-019 | SCR-005 | CMP-EVAL-013 | FEAT-008 | BR-020 | AC-032 | 分桶差异 | 总体提升不能掩盖关键桶退化 | UIA-021 |
| ANN-020 | SCR-005 | CMP-EVAL-014 | FEAT-008 | BR-010 | AC-030 | 差异样本 | 基线/候选 Run 可下钻且可返回 | UIA-023 |
| ANN-021 | SCR-005 | CMP-EVAL-015 | FEAT-008 | BR-021 | AC-033 | 联合门禁 | 显示质量、延迟、成本和触发规则 | UIA-022 |

## 5. 组件级标注说明

# CMP-RUN-002 阶段时间线

| 字段 | 内容 |
|---|---|
| component_id | CMP-RUN-002 |
| 所属页面 | SCR-002 |
| 组件类型 | 可展开时间线 / 阶段树 |
| 业务含义 | 还原 Query、Provider、Rank、Document、Evidence 与 Budget 的实际运行顺序和状态 |
| 数据来源 | OBJ-011 Retrieval Run 及关联阶段事实 |
| 展示规则 | 失败和最长耗时阶段优先突出；并行/重试清晰；缺失阶段显示 telemetry_incomplete |
| 交互规则 | 点击阶段过滤右侧关联对象；返回上下文不丢失 |
| 状态规则 | normal / incomplete / expired / redacted |
| 关联业务规则 | BR-004、BR-024 |
| 关联验收标准 | AC-026、AC-027 |
| 测试断言 | UIA-005 |

# CMP-EVAL-015 发布门禁结论

| 字段 | 内容 |
|---|---|
| component_id | CMP-EVAL-015 |
| 所属页面 | SCR-003、SCR-005 |
| 组件类型 | 结论卡 + 触发规则列表 |
| 业务含义 | 联合质量、延迟、稳定性、成本、数据充分性形成可解释评测结论 |
| 数据来源 | OBJ-016 Evaluation Result 与版本化 Gate Rule |
| 展示规则 | pass / fail / warning / insufficient_evidence / non_comparable；展示触发分桶和规则 |
| 交互规则 | 点击规则下钻对应分桶和差异样本 |
| 状态规则 | running 时 pending；不足/不可比时禁止显示 pass |
| 关联业务规则 | BR-020、BR-021 |
| 关联验收标准 | AC-032、AC-033 |
| 测试断言 | UIA-012、UIA-022 |

# CMP-EVAL-016 人工标注与复核

| 字段 | 内容 |
|---|---|
| component_id | CMP-EVAL-016 |
| 所属页面 | SCR-004、SCR-005 |
| 组件类型 | 标注抽屉 / 表单 |
| 业务含义 | 对相关性、Evidence 支持、错误类型和 Judge 争议进行结构化人工标注 |
| 数据来源 | OBJ-014 Evaluation Case、OBJ-018 Evaluation Annotation |
| 展示规则 | 显示 Case、候选、参考、原文、现有标注和一致性状态 |
| 交互规则 | supported/refuted 必须关联可定位证据；保存进入草稿版本或复核记录 |
| 状态规则 | editable / read_only / conflict / restricted |
| 关联业务规则 | BR-002、BR-011、BR-018 |
| 关联验收标准 | AC-034、AC-040 |
| 测试断言 | UIA-016、UIA-018、UIA-024 |

## 6. 原型与规格一致性检查

| check_id | 检查项 | 通过标准 | 结果 |
|---|---|---|---|
| CHECK-PROT-001 | 页面是否全部来自 UI 页面清单 | 只有 SCR-001 至 SCR-005 | pass |
| CHECK-PROT-002 | 组件是否全部有 component_id | 关键可见、交互、状态和数据组件均有 CMP ID | pass |
| CHECK-PROT-003 | 原型是否生成了无关功能 | 禁止新增 Provider 配置、策略编辑、发布和答案生成 | pass（Prompt 约束已覆盖） |
| CHECK-PROT-004 | 状态是否覆盖 | 五页按规格覆盖默认/加载/空或不足/错误/权限及业务特殊状态 | pass |
| CHECK-PROT-005 | 交互是否与 UI 规格一致 | 三条主流程和跨页返回上下文完整 | pass |

## 7. 待确认问题

| question_id | 问题 | 影响页面 / 组件 | 建议处理 |
|---|---|---|---|
| Q-PROT-001 | 尚未生成真实原型，视觉密度和交互层级未经过用户测试 | SCR-001 至 SCR-005 | 后续如需原型，运行 prototype-run 并保留真实原型检查为 pending，完成可用性测试后再调整 |

| 字段 | 内容 |
|---|---|
| review_gate | prototype-auto-review |
| review_type | auto_review |
| review_status | auto_checked |
| must_stop | no |
| user_decision_required | no |
| continue_on_pass | yes |

