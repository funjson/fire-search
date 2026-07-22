# 08 结构化 UI/交互规格

> 本文档定义运行观测与检索评测五个页面的布局、组件、交互、状态、权限和 UI 断言。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | UI-SPEC-001 |
| instance_id | SPI-001 |
| version | v0.1 |
| base_ui_ia | UI-IA-001 |
| base_feature_spec | FEATURE-SPEC-001 |
| base_product_architecture | PRODUCT-ARCH-001 v0.2 / APR-002 |
| generated_at | 2026-07-22 |
| review_gate | ui-spec-auto-review |
| review_status | auto_checked |

## 1. 全局 UI 约束

| 约束项 | 内容 |
|---|---|
| 端类型 | Web 管理工作台，桌面宽屏优先，支持最小 1280px 有效工作区 |
| 导航原则 | “运行观测”和“检索评测”是两个独立一级导航；跨页跳转保留来源上下文和返回路径 |
| 布局原则 | 顶部全局项目/环境上下文；左侧一级导航；主区采用“汇总 → 分桶/列表 → 详情”层级；高密度表格支持固定表头 |
| 视觉风格 | 工程与数据产品风格；中性底色；状态颜色有文字/图标冗余，不只依赖颜色 |
| 文案风格 | 使用明确状态和原因，如 partial、degraded、telemetry_incomplete、stale_reference；避免模糊“异常” |
| 可访问性要求 | 键盘可达、可见焦点、图表有表格/文本替代、颜色对比达标、错误与状态不只靠颜色 |
| 数据一致性 | 时间范围、项目、环境、策略版本和时区在页面顶部持续可见；指标、图表和列表采用相同筛选上下文 |
| 权限与脱敏 | 页面、直接链接、弹窗和导出使用相同权限；敏感 Query/Document/Evidence 显示脱敏或受限原因 |
| 禁止事项 | 不新增 Provider/策略配置页面；不在观测页编辑 Dataset/Experiment；不在评测页直接修改生产路由；不显示无版本来源的质量分数 |

---

# SCR-001 运行观测总览

## 2.1 页面元信息

| 字段 | 内容 |
|---|---|
| screen_id | SCR-001 |
| screen_name | 运行观测总览 |
| screen_goal | 从总体状态、延迟、成本和错误趋势识别异常，并下钻到 Retrieval Run |
| related_features | FEAT-007、FEAT-009 |
| related_modules | MOD-007、MOD-009 |
| target_roles | ROLE-001、ROLE-003、ROLE-004、ROLE-005（受限） |
| entry_points | 一级导航“运行观测”、SCR-002 返回链接 |
| exit_points | SCR-002、SCR-003 |

## 2.2 页面布局

| region_id | 区域名称 | 区域目标 | 包含组件 | 布局说明 |
|---|---|---|---|---|
| REG-OBS-001 | 页面标题与范围 | 持续显示项目、环境、时间和时区 | CMP-OBS-001 | 顶部固定，标题左、范围控件右 |
| REG-OBS-002 | 核心运行指标 | 快速判断服务量级、状态、延迟和成本 | CMP-OBS-002 | 6-8 个 KPI 卡片，自适应网格 |
| REG-OBS-003 | 趋势与阶段分布 | 识别时间异常和主要耗时/错误阶段 | CMP-OBS-003、CMP-OBS-004 | 两列图表，支持联动选择 |
| REG-OBS-004 | 筛选与运行列表 | 精确定位受影响运行 | CMP-OBS-005、CMP-OBS-006 | 筛选条在表格上方，表格占主宽度 |
| REG-OBS-005 | 数据完整性提示 | 展示采样、缺失信号和脱敏范围 | CMP-POLICY-001 | 非阻断信息条，存在缺口时置顶强调 |

## 2.3 组件清单

| component_id | 组件类型 | 展示文案 | 组件目标 | 数据绑定 | 关联功能 | 关联规则 | 关联验收 |
|---|---|---|---|---|---|---|---|
| CMP-OBS-001 | filter/form | 项目、环境、时间范围、时区 | 定义全页查询上下文 | 有效观测范围 | FEAT-007、FEAT-009 | BR-018、BR-024 | AC-025、AC-029 |
| CMP-OBS-002 | card group | 请求量、成功/部分/降级/失败、P50/P95、成本、fallback | 汇总核心健康指标 | Retrieval Run 聚合 | FEAT-007 | BR-004、BR-024 | AC-025 |
| CMP-OBS-003 | time-series chart | 运行量、尾延迟、成本趋势 | 发现时间异常并框选下钻 | 时间序列聚合 | FEAT-007 | BR-024 | AC-025 |
| CMP-OBS-004 | chart/table | 阶段耗时、Provider 错误、Fetch 失败、停止原因分布 | 定位主要问题维度 | 阶段和状态聚合 | FEAT-007 | BR-004、BR-024 | AC-025、AC-027 |
| CMP-OBS-005 | filter bar | 模式、状态、Provider、错误、语言、策略版本 | 细化运行集合 | 运行筛选 | FEAT-007 | BR-010 | AC-025 |
| CMP-OBS-006 | table | Retrieval Run 列表 | 展示 run、模式、状态、耗时、成本、Provider、Evidence 摘要 | Retrieval Run | FEAT-007 | BR-004、BR-018 | AC-025、AC-029 |
| CMP-POLICY-001 | banner/badge | 数据覆盖、采样、脱敏和保留说明 | 防止用户误读不完整指标 | Effective Policy 与 telemetry coverage | FEAT-009 | BR-018、BR-024 | AC-027 至 AC-029 |

## 2.4 交互行为

| interaction_id | component_id | 用户动作 | 前置条件 | 系统响应 | 结果页面 / 状态 | 关联流程 |
|---|---|---|---|---|---|---|
| INT-OBS-001 | CMP-OBS-001 | 切换项目/环境/时间/时区 | 有访问权限 | 所有卡片、图表和表格使用同一上下文刷新 | STATE-OBS-LOADING → NORMAL | FLOW-007-A |
| INT-OBS-002 | CMP-OBS-003 | 框选异常时间区间 | 图表有数据 | 更新全页时间范围并保留其他筛选 | SCR-001 / FILTERED | FLOW-007-B |
| INT-OBS-003 | CMP-OBS-004 | 点击某错误/阶段/Provider | 维度可下钻 | 将该维度加入 CMP-OBS-005 并刷新列表 | SCR-001 / FILTERED | FLOW-007-B |
| INT-OBS-004 | CMP-OBS-006 | 点击运行行 | 有 Run 权限 | 携带筛选和返回上下文打开详情 | SCR-002 | NAV-002 |
| INT-OBS-005 | CMP-OBS-006 | 选择运行并点击“加入评测候选” | 有评测标注权限且 Run 可用 | 创建候选关联并跳到评测中心 | SCR-003 / CANDIDATE_ADDED | NAV-011 |

## 2.5 表单与校验

| component_id | 字段 | 校验规则 | 错误提示 | 触发时机 | 关联规则 |
|---|---|---|---|---|---|
| CMP-OBS-001 | 项目/环境 | 必须在用户授权范围 | “无权访问所选项目或环境” | 选择时 / 加载时 | BR-018 |
| CMP-OBS-001 | 时间范围 | 开始时间早于结束时间且在允许查询窗口 | “时间范围无效或超出可查询保留期” | 提交时 | BR-018 |
| CMP-OBS-005 | 筛选组合 | 不支持的组合不静默忽略 | “该筛选在当前数据范围不可用” | 选择时 | BR-024 |

## 2.6 页面状态

| state_id | 状态类型 | 触发条件 | 页面表现 | 可操作项 | 恢复路径 |
|---|---|---|---|---|---|
| STATE-OBS-NORMAL | 正常 | 数据完整加载 | KPI、趋势、分布、列表一致显示 | 筛选、下钻、加入评测 | 无 |
| STATE-OBS-LOADING | 加载 | 首次或筛选刷新 | 保留旧筛选，组件骨架并标记更新时间 | 取消筛选变更 | 等待完成 |
| STATE-OBS-EMPTY | 空态 | 范围内无 Run | 显示范围和清除筛选建议，不显示 0 质量结论 | 清除筛选/扩大时间 | 修改 CMP-OBS-001/005 |
| STATE-OBS-PARTIAL | 部分数据 | 某信号缺失/采样 | 受影响指标显示 coverage 和缺失标记 | 查看缺失详情 | 调整范围/检查采集 |
| STATE-OBS-ERROR | 错误 | 聚合加载失败 | 保留筛选，显示错误类型和重试 | 重试 | 重新加载 |
| STATE-OBS-DENIED | 无权限 | 项目/页面无权限 | 隐藏数据，显示申请权限入口 | 返回/申请 | 全局导航 |

## 2.7 权限表现

| role_id | component_id | 可见 | 可操作 | 不可操作时表现 |
|---|---|---|---|---|
| ROLE-001 | CMP-OBS-001 至 CMP-OBS-006 | 是 | 查看、筛选、下钻 | 超范围项目隐藏 |
| ROLE-003 | CMP-OBS-001 至 CMP-OBS-006 | 是 | 查看、筛选、下钻、加入评测候选 | 未授权敏感字段脱敏 |
| ROLE-004 | CMP-OBS-001 至 CMP-OBS-006 | 是 | 查看、筛选、下钻、标记错误 | 完整正文默认脱敏 |
| ROLE-005 | CMP-OBS-001 至 CMP-OBS-006 | 受限 | 查看评测授权范围、加入候选 | 其他项目隐藏 |

## 2.8 UI 测试断言

| assertion_id | screen_id | component_id | 断言内容 | 关联验收 |
|---|---|---|---|---|
| UIA-001 | SCR-001 | CMP-OBS-001 至 CMP-OBS-006 | 任一筛选变化后，卡片、图表和表格显示同一范围与更新时间 | AC-025 |
| UIA-002 | SCR-001 | CMP-OBS-002 | success/partial/degraded/rejected/failed 分开展示，合计与列表范围一致 | AC-025、AC-027 |
| UIA-003 | SCR-001 | CMP-POLICY-001 | 部分数据、采样或脱敏存在时必须显示覆盖说明，不将缺失显示为 0 | AC-027、AC-029 |
| UIA-004 | SCR-001 | CMP-OBS-006 | 点击运行进入 SCR-002 并保留返回筛选上下文 | AC-025 |

## 2.9 待确认问题

| question_id | 问题 | 影响组件 / 页面 | 建议处理 |
|---|---|---|---|
| Q-SCR001-001 | 首屏默认 KPI 数量与具体顺序需结合真实运营任务验证 | CMP-OBS-002 | 原型阶段先用 8 个以内，用户测试后调整，不改变页面职责 |

---

# SCR-002 检索运行详情

## 2.1 页面元信息

| 字段 | 内容 |
|---|---|
| screen_id | SCR-002 |
| screen_name | 检索运行详情 |
| screen_goal | 还原单次检索从请求、策略、查询、Provider、排序、内容到 Evidence 的全过程并定位问题 |
| related_features | FEAT-001 至 FEAT-007、FEAT-009 |
| related_modules | MOD-001 至 MOD-007、MOD-009 |
| target_roles | ROLE-001、ROLE-003、ROLE-004、ROLE-005 |
| entry_points | SCR-001 运行列表/图表、SCR-004 Case、SCR-005 差异样本、授权直接链接 |
| exit_points | SCR-001、SCR-003、SCR-004、SCR-005、外部来源 URL |

## 2.2 页面布局

| region_id | 区域名称 | 区域目标 | 包含组件 | 布局说明 |
|---|---|---|---|---|
| REG-RUN-001 | Run 摘要与导航 | 显示身份、模式、状态、版本、耗时、成本和返回上下文 | CMP-RUN-001、CMP-POLICY-002 | 顶部固定摘要条 |
| REG-RUN-002 | 阶段时间线 | 展示阶段顺序、耗时、状态、并行与缺失 | CMP-RUN-002 | 横向/纵向可缩放时间线 |
| REG-RUN-003 | 阶段详情导航 | 按 Query、Provider、Rank、Document、Evidence、Budget 切换 | CMP-RUN-003 至 CMP-RUN-005、CMP-QUERY-*、CMP-RANK-*、CMP-DOC-*、CMP-EVID-* | 左侧阶段树，右侧详情面板 |
| REG-RUN-004 | 诊断与评测动作 | 展示错误/fallback/停止原因并加入评测候选 | CMP-RUN-006、CMP-POLICY-003、CMP-POLICY-004 | 右侧或底部动作栏 |

## 2.3 组件清单

| component_id | 组件类型 | 展示文案 | 组件目标 | 数据绑定 | 关联功能 | 关联规则 | 关联验收 |
|---|---|---|---|---|---|---|---|
| CMP-RUN-001 | summary/header | Run ID、模式、状态、时间、项目、版本 | 建立单次运行上下文 | Retrieval Run | FEAT-001、FEAT-007 | BR-004、BR-010 | AC-026、AC-028 |
| CMP-RUN-002 | timeline/tree | 阶段时间线 | 定位耗时、失败、并行、重试和缺失 | Run stages | FEAT-007 | BR-024 | AC-026、AC-027 |
| CMP-RUN-003 | panel | Provider 调用 | 展示选择依据、Invocation、错误与 fallback | Provider Invocation | FEAT-002 | BR-003、BR-004、BR-009 | AC-007、AC-026 |
| CMP-RUN-004 | panel | Budget 与用量 | 展示调用、内容、Token、费用、时间和停止 | Budget Envelope | FEAT-001、FEAT-003、FEAT-007 | BR-008 | AC-004、AC-026 |
| CMP-RUN-005 | panel | 错误、降级与停止 | 汇总真实失败链和影响 | Run status/reasons | FEAT-002、FEAT-007 | BR-004 | AC-007、AC-027 |
| CMP-RUN-006 | action/menu | 加入评测候选 / 错误标记 | 连接观测与评测闭环 | Evaluation candidate | FEAT-007、FEAT-008 | BR-012、BR-018 | AC-029、AC-030 |
| CMP-QUERY-001 | panel | 原始问题与 Caller Plan | 显示不可变输入和计划 | Retrieval Request/Caller Plan | FEAT-003 | BR-001、BR-005 | AC-009、AC-010 |
| CMP-QUERY-002 | table | Derived Query | 展示改写文本、类型、目的、Provider 和父子关系 | Derived Query | FEAT-003 | BR-005、BR-014 | AC-009 |
| CMP-QUERY-003 | chart/table | Query 结果贡献 | 显示候选/Evidence 新增贡献 | query contribution | FEAT-003 | BR-008 | AC-011 |
| CMP-QUERY-004 | panel | 补搜与停止原因 | 显示缺口、剩余预算和决定 | Coverage/stop | FEAT-003、FEAT-006 | BR-008 | AC-012、AC-024 |
| CMP-RANK-001 | table | 标准候选 | 展示 Search Hit | Search Hit | FEAT-004 | BR-003 | AC-013 |
| CMP-RANK-002 | group/table | 去重组 | 展示规范 URL 和重复来源 | duplicate group | FEAT-004 | BR-015 | AC-014 |
| CMP-RANK-003 | comparison | 融合排名 | 对比各 Provider 原始排名和融合排名 | fusion result | FEAT-004 | BR-003 | AC-013 |
| CMP-RANK-004 | comparison | Rerank 变化 | 展示重排前后和主要因素 | rerank result | FEAT-004 | BR-023 | AC-016 |
| CMP-RANK-005 | list | 选中内容候选 | 显示进入 Fetch 的 URL 与原因 | selected hits | FEAT-004、FEAT-005 | BR-008 | AC-016 |
| CMP-DOC-001 | panel | URL 与访问策略 | 展示规范 URL、重定向和域名决定 | URL/policy | FEAT-005、FEAT-009 | BR-009、BR-016 | AC-018、AC-019 |
| CMP-DOC-002 | timeline | 获取尝试 | 展示获取方式、耗时、状态和 fallback | fetch attempts | FEAT-005 | BR-004 | AC-020 |
| CMP-DOC-003 | document viewer | Web Document | 查看允许的原文与结构元数据 | Web Document | FEAT-005 | BR-002、BR-007、BR-018 | AC-017、AC-029 |
| CMP-DOC-004 | segment viewer | 相关片段与定位 | 展示片段在原文的位置 | Content Segment | FEAT-005、FEAT-006 | BR-002 | AC-017、AC-021 |
| CMP-DOC-005 | badges/panel | 内容状态与安全标记 | 显示非可信、注入风险、受限和过期 | safety metadata | FEAT-005、FEAT-009 | BR-007 | AC-019、AC-020 |
| CMP-EVID-001 | checklist | 支持对象/子问题 | 显示 Coverage 清单 | support targets | FEAT-006 | BR-001 | AC-024 |
| CMP-EVID-002 | evidence list | Evidence 原文 | 展示片段、来源和定位 | Evidence Item | FEAT-006 | BR-002 | AC-021、AC-022 |
| CMP-EVID-003 | badge/table | 支持状态 | supported/refuted/irrelevant/uncertain | Evidence relation | FEAT-006 | BR-017 | AC-023 |
| CMP-EVID-004 | matrix | Coverage 与冲突 | 显示来源多样性、冲突和缺口 | Coverage Evaluation | FEAT-006 | BR-017 | AC-023、AC-024 |
| CMP-EVID-005 | panel | 停止/补搜结论 | 显示 sufficient、no_progress、budget/policy stop | stop decision | FEAT-003、FEAT-006 | BR-008 | AC-024 |
| CMP-POLICY-002 | badge/panel | 有效策略版本 | 支持运行可复现 | Retrieval Policy | FEAT-009 | BR-009、BR-010 | AC-037 |
| CMP-POLICY-003 | banner | 字段受限/脱敏 | 解释权限和保留限制 | policy decision | FEAT-009 | BR-018 | AC-029、AC-040 |
| CMP-POLICY-004 | detail | 策略决策摘要 | 展示允许披露的收窄/拒绝原因 | policy decision | FEAT-009 | BR-022 | AC-039 |

## 2.4 交互行为

| interaction_id | component_id | 用户动作 | 前置条件 | 系统响应 | 结果页面 / 状态 | 关联流程 |
|---|---|---|---|---|---|---|
| INT-RUN-001 | CMP-RUN-002 | 点击阶段 | 阶段存在 | 右侧滚动/切换到对应详情并突出关联对象 | SCR-002 / STAGE_SELECTED | FLOW-007-B |
| INT-RUN-002 | CMP-QUERY-002 | 点击 Derived Query | 有权限 | 过滤相关 Invocation、Hit 和 Evidence | SCR-002 / QUERY_FILTERED | FLOW-003-A 至 D |
| INT-RUN-003 | CMP-RANK-003/004 | 切换原始/融合/重排视图 | 排名数据存在 | 保持候选身份并展示位置变化 | SCR-002 / RANK_COMPARE | FLOW-004-A 至 C |
| INT-RUN-004 | CMP-DOC-004 或 CMP-EVID-002 | 点击原文定位 | 文档未过期且有权限 | 在 CMP-DOC-003 定位并高亮原文 | SCR-002 / SOURCE_FOCUSED | FLOW-006-A |
| INT-RUN-005 | CMP-RUN-006 | 加入评测候选 | 有权限、Run 可用 | 创建候选并带 run/case 元数据进入评测 | SCR-003 | NAV-011 |
| INT-RUN-006 | CMP-RUN-001 | 点击返回 | 有来源上下文 | 回到 SCR-001 或 SCR-005 并恢复筛选/实验位置 | SCR-001 / SCR-005 | NAV-003/NAV-009 |

## 2.5 表单与校验

| component_id | 字段 | 校验规则 | 错误提示 | 触发时机 | 关联规则 |
|---|---|---|---|---|---|
| CMP-RUN-006 | 错误分类 | 选择“其他”需填写说明；分类受项目字典约束 | “请选择错误类型或补充说明” | 提交时 | BR-010 |
| CMP-RUN-006 | 加入 Dataset 候选 | Run 必须未过期、有数据授权且未重复加入同一候选集合 | “运行已过期、无权限或已存在” | 点击时 | BR-018 |
| CMP-DOC-003 | 原文查看 | 无正文权限时不得通过定位链接加载内容 | “该内容按策略不可见” | 打开时 | BR-018 |

## 2.6 页面状态

| state_id | 状态类型 | 触发条件 | 页面表现 | 可操作项 | 恢复路径 |
|---|---|---|---|---|---|
| STATE-RUN-NORMAL | 正常 | Run 完整且有权限 | 全时间线和详情可用 | 切换阶段、来源定位、加入评测 | 无 |
| STATE-RUN-LOADING | 加载 | 打开 Run 或延迟加载正文 | 摘要骨架，阶段/正文独立加载 | 返回来源页 | 等待/重试阶段 |
| STATE-RUN-INCOMPLETE | 错误/部分 | 阶段事实缺失 | 显示缺口占位和 telemetry_incomplete，不补造 | 查看其他阶段 | 检查采集 |
| STATE-RUN-EXPIRED | 空态/禁用 | 明细超过保留期 | 显示 run_expired、策略和允许聚合 | 返回来源、查看关联实验摘要 | 无法恢复历史明细 |
| STATE-RUN-REDACTED | 权限 | 部分字段受限 | 脱敏内容、受限原因和可见元数据 | 查看允许阶段 | 申请权限 |
| STATE-RUN-ERROR | 错误 | Run 加载失败 | 显示非敏感错误和重试 | 重试/返回 | 重新加载 |
| STATE-RUN-DENIED | 无权限 | 无 Run 权限 | 不显示内容，避免侧信道泄漏 | 返回/申请 | 来源页 |

## 2.7 权限表现

| role_id | component_id | 可见 | 可操作 | 不可操作时表现 |
|---|---|---|---|---|
| ROLE-001 | CMP-RUN-*、CMP-QUERY-*、CMP-RANK-*、CMP-EVID-* | 是 | 查看 | 敏感正文按策略隐藏 |
| ROLE-003 | 全部授权组件 | 是 | 查看、筛选、加入评测 | 历史数据不可修改 |
| ROLE-004 | CMP-RUN-*、阶段元数据、脱敏 Document/Evidence | 是 | 查看、错误标记 | 完整正文默认脱敏 |
| ROLE-005 | 评测授权 Run 的全部允许组件 | 是 | 查看、加入/标注候选 | 非评测授权项目拒绝 |

## 2.8 UI 测试断言

| assertion_id | screen_id | component_id | 断言内容 | 关联验收 |
|---|---|---|---|---|
| UIA-005 | SCR-002 | CMP-RUN-002 | 时间线阶段状态、耗时和详情一致；缺失阶段明确标记 | AC-026、AC-027 |
| UIA-006 | SCR-002 | CMP-QUERY-001/002 | 原始问题和 Caller Plan 与 Derived Query 分开，父子和目的可见 | AC-009、AC-010 |
| UIA-007 | SCR-002 | CMP-RANK-003/004 | 同一候选在原始、融合和 Rerank 视图身份一致且位置变化可解释 | AC-013、AC-016 |
| UIA-008 | SCR-002 | CMP-DOC-003/004、CMP-EVID-002 | Evidence 点击能定位允许原文；受限/过期时不给伪定位 | AC-021、AC-022、AC-029 |
| UIA-009 | SCR-002 | CMP-POLICY-003 | 页面和加入评测动作都遵守相同脱敏/保留策略 | AC-029、AC-040 |

## 2.9 待确认问题

| question_id | 问题 | 影响组件 / 页面 | 建议处理 |
|---|---|---|---|
| Q-SCR002-001 | 大量阶段和对象同时出现时的默认折叠层级需原型验证 | CMP-RUN-002、阶段详情 | 默认优先展开失败/耗时最长阶段，其余按类型折叠 |

---

# SCR-003 检索评测中心

## 2.1 页面元信息

| 字段 | 内容 |
|---|---|
| screen_id | SCR-003 |
| screen_name | 检索评测中心 |
| screen_goal | 作为独立评测入口，统一管理 Dataset、Evaluator、Experiment、线上反馈和发布门禁概览 |
| related_features | FEAT-007、FEAT-008、FEAT-009 |
| related_modules | MOD-007、MOD-008、MOD-009 |
| target_roles | ROLE-001、ROLE-003、ROLE-005、ROLE-004（只读部分） |
| entry_points | 一级导航“检索评测”、SCR-001/SCR-002 加入评测候选 |
| exit_points | SCR-004、SCR-005、SCR-002 |

## 2.2 页面布局

| region_id | 区域名称 | 区域目标 | 包含组件 | 布局说明 |
|---|---|---|---|---|
| REG-EVAL-001 | 评测范围与质量概览 | 展示项目、数据覆盖、最近门禁和线上反馈 | CMP-EVAL-001、CMP-EVAL-015、CMP-POLICY-001 | 顶部范围 + 概览卡 |
| REG-EVAL-002 | Dataset 资产 | 浏览 Dataset、版本、分桶和标注覆盖 | CMP-EVAL-017 | 左侧/上半区表格 |
| REG-EVAL-003 | Evaluator 资产 | 浏览分层评估器、版本和校准状态 | CMP-EVAL-007 | 与 Dataset 并列 |
| REG-EVAL-004 | Experiment 资产与创建 | 查看实验状态、候选/基线和启动新实验 | CMP-EVAL-008、CMP-EVAL-018 | 主表格 + 创建抽屉 |
| REG-EVAL-005 | 线上反馈候选 | 查看从观测回流的失败/异常 Run | CMP-EVAL-001 | 独立 Tab，不与离线实验混算 |

## 2.3 组件清单

| component_id | 组件类型 | 展示文案 | 组件目标 | 数据绑定 | 关联功能 | 关联规则 | 关联验收 |
|---|---|---|---|---|---|---|---|
| CMP-EVAL-001 | card/list/tabs | 数据覆盖、线上反馈候选、待复核 | 连接线上 Run 与离线 Dataset | Run candidate / coverage | FEAT-007、FEAT-008 | BR-012、BR-019 | AC-030、AC-032 |
| CMP-EVAL-007 | table | Evaluator Sets | 展示 EVAL-L1 至 L5、版本、类型、参考要求和校准状态 | Evaluator Definition | FEAT-008 | BR-011、BR-019 | AC-034 |
| CMP-EVAL-008 | button/drawer/form | 创建评测实验 | 选择 Dataset、Evaluator、基线、候选、预算和分桶 | Evaluation Run input | FEAT-008 | BR-010、BR-021 | AC-030、AC-033 |
| CMP-EVAL-015 | card/badge | 最近发布门禁 | 汇总 pass/fail/warning/insufficient 及触发规则 | Gate result | FEAT-008 | BR-021 | AC-032、AC-033 |
| CMP-EVAL-017 | table | Evaluation Datasets | 展示版本、Case 数、分桶、标注覆盖、有效性 | Dataset | FEAT-008 | BR-010、BR-020、BR-025 | AC-032、AC-036 |
| CMP-EVAL-018 | table | Evaluation Experiments | 展示状态、版本、覆盖、成本和门禁 | Experiment | FEAT-008 | BR-010、BR-021 | AC-030、AC-035 |
| CMP-POLICY-001 | banner/badge | 评测数据权限与保留 | 说明受限样本、脱敏和可用范围 | Effective Policy | FEAT-009 | BR-018 | AC-040 |

## 2.4 交互行为

| interaction_id | component_id | 用户动作 | 前置条件 | 系统响应 | 结果页面 / 状态 | 关联流程 |
|---|---|---|---|---|---|---|
| INT-EVAL-001 | CMP-EVAL-017 | 点击 Dataset/版本 | 有权限 | 打开 Dataset 详情并保留项目上下文 | SCR-004 | NAV-005 |
| INT-EVAL-002 | CMP-EVAL-018 | 点击 Experiment | 有权限 | 打开实验对比或运行状态 | SCR-005 | NAV-006 |
| INT-EVAL-003 | CMP-EVAL-008 | 创建实验 | 输入通过校验 | 创建版本绑定的 Evaluation Run | SCR-005 / RUNNING | FLOW-008 主流程 |
| INT-EVAL-004 | CMP-EVAL-001 | 选择线上候选并加入 Dataset | 有标注权限、Run 未过期 | 打开/创建 Dataset 版本的 Case 草稿 | SCR-004 | FLOW-008-C |
| INT-EVAL-005 | CMP-EVAL-015 | 点击门禁触发项 | 有对应实验 | 打开受影响分桶和差异样本 | SCR-005 / GATE_FILTERED | FLOW-008 主流程 |

## 2.5 表单与校验

| component_id | 字段 | 校验规则 | 错误提示 | 触发时机 | 关联规则 |
|---|---|---|---|---|---|
| CMP-EVAL-008 | Dataset 版本 | 必须固定版本且当前用户可访问 | “请选择可访问的固定数据集版本” | 提交时 | BR-010 |
| CMP-EVAL-008 | Evaluator Set | 与样本参考数据和评测层级兼容 | “评估器需要的参考数据不完整” | 选择时/提交时 | BR-019 |
| CMP-EVAL-008 | 基线/候选 | 版本明确且核心运行条件可比 | “基线与候选条件不可比” | 提交时 | BR-010、BR-021 |
| CMP-EVAL-008 | 预算 | 大于最小有效值且不超过策略上限 | “实验预算无效或超过上限” | 提交时 | BR-008 |

## 2.6 页面状态

| state_id | 状态类型 | 触发条件 | 页面表现 | 可操作项 | 恢复路径 |
|---|---|---|---|---|---|
| STATE-EVAL-NORMAL | 正常 | 评测资产加载成功 | 概览、Dataset、Evaluator、Experiment 一致显示 | 创建/查看实验和 Dataset | 无 |
| STATE-EVAL-LOADING | 加载 | 页面或创建动作执行 | 列表骨架/创建按钮进度 | 取消抽屉 | 等待 |
| STATE-EVAL-EMPTY | 空态 | 无 Dataset/Experiment | 展示最小闭环步骤，不显示虚假质量分数 | 创建 Dataset | 进入 SCR-004 草稿 |
| STATE-EVAL-PARTIAL | 部分 | 有失败/运行中实验或数据覆盖不足 | 分别显示状态、覆盖和不能下结论原因 | 续跑/补数据 | SCR-004/005 |
| STATE-EVAL-ERROR | 错误 | 资产加载失败 | 保留项目上下文并重试 | 重试 | 重新加载 |
| STATE-EVAL-DENIED | 无权限 | 无评测权限 | 隐藏资产和分数 | 返回/申请权限 | 全局导航 |

## 2.7 权限表现

| role_id | component_id | 可见 | 可操作 | 不可操作时表现 |
|---|---|---|---|---|
| ROLE-001 | 全部概览、Dataset/Experiment/门禁 | 是 | 只读查看和下钻 | 创建/编辑按钮隐藏，除非另有权限 |
| ROLE-003 | CMP-EVAL-007/008/017/018 | 是 | 创建实验、查看版本 | Dataset 编辑按授权 |
| ROLE-005 | 全部 | 是 | 创建 Dataset/实验、管理评估器/标注 | 受数据治理限制 |
| ROLE-004 | CMP-EVAL-001/015/018 部分指标 | 受限 | 只读、下钻运行 | 编辑/创建按钮隐藏 |

## 2.8 UI 测试断言

| assertion_id | screen_id | component_id | 断言内容 | 关联验收 |
|---|---|---|---|---|
| UIA-010 | SCR-003 | 全部 | 评测中心是独立一级导航，不嵌入运行观测页面 | AC-030 |
| UIA-011 | SCR-003 | CMP-EVAL-017/018 | Dataset、Evaluator 和 Experiment 均显示固定版本，不能只显示可变名称 | AC-030 |
| UIA-012 | SCR-003 | CMP-EVAL-015 | 数据不足或不可比时门禁显示 insufficient/non_comparable，不显示 pass | AC-032、AC-033 |
| UIA-013 | SCR-003 | CMP-POLICY-001 | 受限线上候选不能通过加入 Dataset 动作绕过权限 | AC-040 |

## 2.9 待确认问题

| question_id | 问题 | 影响组件 / 页面 | 建议处理 |
|---|---|---|---|
| Q-SCR003-001 | Dataset 与 Evaluator 是否需要独立二级列表页待资产规模验证 | CMP-EVAL-007、CMP-EVAL-017 | 当前在中心页列表；规模或协作复杂度上升后再 change-run 拆页 |

---

# SCR-004 评测数据集详情

## 2.1 页面元信息

| 字段 | 内容 |
|---|---|
| screen_id | SCR-004 |
| screen_name | 评测数据集详情 |
| screen_goal | 管理版本化 Evaluation Case、分桶、参考来源/qrels/Evidence、时间有效性和人工标注质量 |
| related_features | FEAT-008、FEAT-009 |
| related_modules | MOD-008、MOD-009 |
| target_roles | ROLE-003、ROLE-005、ROLE-001（只读） |
| entry_points | SCR-003 Dataset 列表、SCR-002 加入评测候选 |
| exit_points | SCR-003、SCR-005、SCR-002 |

## 2.2 页面布局

| region_id | 区域名称 | 区域目标 | 包含组件 | 布局说明 |
|---|---|---|---|---|
| REG-DSET-001 | Dataset 标题与版本 | 显示身份、版本、状态、来源和更新时间 | CMP-EVAL-002 | 顶部固定版本选择器 |
| REG-DSET-002 | 覆盖与质量 | 展示语言/意图/时效/难度分桶、标注覆盖和过期风险 | CMP-EVAL-003、CMP-EVAL-006 | 图表/警告并列 |
| REG-DSET-003 | Case 列表 | 浏览、筛选和选择 Evaluation Case | CMP-EVAL-004 | 高密度表格，固定筛选 |
| REG-DSET-004 | Case 详情与参考 | 查看输入、qrels、参考 Evidence、来源快照和有效时间 | CMP-EVAL-005 | 右侧抽屉或分栏 |
| REG-DSET-005 | 人工标注 | 创建/复核相关性、证据支持和错误分类 | CMP-EVAL-016、CMP-POLICY-003 | 标注抽屉，显示权限与一致性 |

## 2.3 组件清单

| component_id | 组件类型 | 展示文案 | 组件目标 | 数据绑定 | 关联功能 | 关联规则 | 关联验收 |
|---|---|---|---|---|---|---|---|
| CMP-EVAL-002 | selector/header | Dataset 与版本 | 固定当前数据集版本并查看历史 | Dataset version | FEAT-008 | BR-010 | AC-030 |
| CMP-EVAL-003 | chart/matrix | 分桶覆盖 | 展示语言、意图、时效、来源、难度和错误类型分布 | Case metadata | FEAT-008 | BR-020 | AC-031、AC-032 |
| CMP-EVAL-004 | table/filter | Evaluation Cases | 浏览 query、bucket、reference、状态、来源 Run | Evaluation Case | FEAT-008 | BR-020、BR-025 | AC-032、AC-036 |
| CMP-EVAL-005 | detail panel | qrels / 参考 Evidence / 来源快照 | 支持 IR 和 Evidence 评测的参考事实 | references | FEAT-008 | BR-010、BR-025 | AC-030、AC-036 |
| CMP-EVAL-006 | report/banner | 数据集质量报告 | 显示重复、泄漏风险、标注覆盖、时间过期和一致性 | dataset quality | FEAT-008 | BR-020、BR-025 | AC-032、AC-036 |
| CMP-EVAL-016 | drawer/form | 人工标注与复核 | 记录等级相关性、Evidence 支持、错误分类和注释 | Evaluation Annotation | FEAT-008 | BR-011 | AC-034 |
| CMP-POLICY-003 | banner | 数据权限/脱敏/保留 | 防止受限 Run 或正文进入未授权 Dataset | policy decision | FEAT-009 | BR-018 | AC-040 |

## 2.4 交互行为

| interaction_id | component_id | 用户动作 | 前置条件 | 系统响应 | 结果页面 / 状态 | 关联流程 |
|---|---|---|---|---|---|---|
| INT-DSET-001 | CMP-EVAL-002 | 切换历史版本 | 有版本权限 | 只读打开固定版本，不覆盖当前版本 | SCR-004 / VERSION_SELECTED | FLOW-008 主流程 |
| INT-DSET-002 | CMP-EVAL-003 | 点击分桶 | 有 Case | 过滤 CMP-EVAL-004 并显示样本数/标注覆盖 | SCR-004 / BUCKET_FILTERED | FLOW-008-A/B |
| INT-DSET-003 | CMP-EVAL-004 | 点击 Case | 有数据权限 | 打开参考与来源详情 | SCR-004 / CASE_SELECTED | FLOW-008-A/B |
| INT-DSET-004 | CMP-EVAL-005 | 点击来源 Run | Run 存在且可访问 | 打开运行详情并保留 Dataset/Case 返回上下文 | SCR-002 | NAV-007 |
| INT-DSET-005 | CMP-EVAL-016 | 提交/复核标注 | 有标注权限 | 保存 Annotation，新建 Dataset 草稿版本或更新草稿 | SCR-004 / ANNOTATED | FLOW-008-D |
| INT-DSET-006 | CMP-EVAL-006 | 点击 stale/coverage 缺口 | 有编辑权限 | 过滤受影响 Case | SCR-004 / QUALITY_FILTERED | FLOW-008 主流程 |

## 2.5 表单与校验

| component_id | 字段 | 校验规则 | 错误提示 | 触发时机 | 关联规则 |
|---|---|---|---|---|---|
| CMP-EVAL-016 | 相关性等级 | 使用 Dataset 定义的有序等级 | “请选择有效相关性等级” | 提交时 | BR-011 |
| CMP-EVAL-016 | Evidence 支持 | 标记 supported/refuted 时必须关联允许的原文片段 | “请关联可定位的参考证据” | 提交时 | BR-002、BR-011 |
| CMP-EVAL-005 | 有效时间/快照日期 | 时间敏感 Case 必填且逻辑有效 | “时间敏感样本必须记录有效时间和快照日期” | 保存时 | BR-025 |
| CMP-EVAL-004 | 分桶字段 | 至少包含语言、意图和时效类型；其他按 Dataset 定义 | “核心分桶信息不完整” | 导入/保存时 | BR-020 |

## 2.6 页面状态

| state_id | 状态类型 | 触发条件 | 页面表现 | 可操作项 | 恢复路径 |
|---|---|---|---|---|---|
| STATE-DSET-NORMAL | 正常 | 版本有效且 Case 可用 | 覆盖、列表、参考和标注可用 | 筛选/标注/发起实验 | 无 |
| STATE-DSET-LOADING | 加载 | 切版本/筛选/打开 Case | 局部骨架，版本标题保持 | 返回列表 | 等待 |
| STATE-DSET-EMPTY | 空态 | 新 Dataset 无 Case | 展示允许来源和最小字段要求 | 导入候选/创建 Case | 加入授权 Run |
| STATE-DSET-INSUFFICIENT | 错误/警告 | 关键分桶或参考不足 | 质量报告标记不能支持的评测层/门禁 | 补标注/调整实验范围 | 更新草稿版本 |
| STATE-DSET-STALE | 禁用/警告 | 时间参考过期 | 过期 Case 隔离，固定历史版本不改写 | 创建新版本 | 更新参考快照 |
| STATE-DSET-ERROR | 错误 | 加载/保存失败 | 保留未提交输入，显示错误 | 重试 | 重新加载/保存 |
| STATE-DSET-DENIED | 无权限 | 无 Dataset/Case 权限 | 隐藏内容和标注 | 返回 | 评测中心 |

## 2.7 权限表现

| role_id | component_id | 可见 | 可操作 | 不可操作时表现 |
|---|---|---|---|---|
| ROLE-001 | CMP-EVAL-002 至 CMP-EVAL-006 | 是 | 只读 | 编辑/标注隐藏 |
| ROLE-003 | CMP-EVAL-002 至 CMP-EVAL-006、CMP-EVAL-016 | 是 | 查看；按授权标注 | 无 Dataset 编辑权限时禁用 |
| ROLE-005 | 全部 | 是 | 创建草稿版本、标注、复核、发起实验 | 受限来源不可加入 |
| ROLE-004 | 无默认访问 | 否/按需 | 无 | 返回评测中心只读运行质量 |

## 2.8 UI 测试断言

| assertion_id | screen_id | component_id | 断言内容 | 关联验收 |
|---|---|---|---|---|
| UIA-014 | SCR-004 | CMP-EVAL-002 | 历史版本只读且版本号、Case 数和质量报告同步变化 | AC-030 |
| UIA-015 | SCR-004 | CMP-EVAL-003/004 | 分桶点击后列表样本数与覆盖统计一致 | AC-031、AC-032 |
| UIA-016 | SCR-004 | CMP-EVAL-005/016 | supported/refuted 标注必须关联可定位参考证据和标注者 | AC-034 |
| UIA-017 | SCR-004 | CMP-EVAL-006 | 过期或标注不足时显示不能支持的评测/门禁，不只显示警告图标 | AC-032、AC-036 |
| UIA-018 | SCR-004 | CMP-POLICY-003 | 无权限 Run/正文不能通过 Case 详情或导出泄漏 | AC-040 |

## 2.9 待确认问题

| question_id | 问题 | 影响组件 / 页面 | 建议处理 |
|---|---|---|---|
| Q-SCR004-001 | 标注双人复核和冲突仲裁是否为所有 Dataset 强制尚未确认 | CMP-EVAL-016 | 支持 Dataset 级配置；高风险发布集默认要求复核 |

---

# SCR-005 评测实验对比详情

## 2.1 页面元信息

| 字段 | 内容 |
|---|---|
| screen_id | SCR-005 |
| screen_name | 评测实验对比详情 |
| screen_goal | 比较基线与候选版本的分层/分桶指标、样本差异、延迟成本和发布门禁，并下钻到 Retrieval Run |
| related_features | FEAT-004、FEAT-006、FEAT-007、FEAT-008、FEAT-009 |
| related_modules | MOD-004、MOD-006 至 MOD-009 |
| target_roles | ROLE-001、ROLE-003、ROLE-005、ROLE-004（只读部分） |
| entry_points | SCR-003 Experiment 列表/门禁、SCR-004 Dataset 历史 |
| exit_points | SCR-003、SCR-004、SCR-002 |

## 2.2 页面布局

| region_id | 区域名称 | 区域目标 | 包含组件 | 布局说明 |
|---|---|---|---|---|
| REG-EXP-001 | 实验身份与运行状态 | 显示 Dataset/Evaluator/基线/候选/预算/覆盖/费用版本 | CMP-EVAL-019 | 顶部固定摘要 |
| REG-EXP-002 | 门禁与关键差异 | 展示 pass/fail/warning/insufficient 和触发规则 | CMP-EVAL-015 | 置顶结论卡，不以单一分数展示 |
| REG-EXP-003 | 分层指标 | 在 EVAL-L1 至 L4 间切换，展示质量、延迟、成本 | CMP-EVAL-009 至 CMP-EVAL-012 | Tab + 指标卡/图表 |
| REG-EXP-004 | 分桶差异 | 识别语言、意图、时效、来源、难度和错误类型退化 | CMP-EVAL-013 | 热力图/表格，可下钻 |
| REG-EXP-005 | 样本差异 | 查看改善、退化、无变化、不可比和需复核样本 | CMP-EVAL-014、CMP-EVAL-016 | 可筛选对比表 + 标注抽屉 |

## 2.3 组件清单

| component_id | 组件类型 | 展示文案 | 组件目标 | 数据绑定 | 关联功能 | 关联规则 | 关联验收 |
|---|---|---|---|---|---|---|---|
| CMP-EVAL-009 | tabs/metric group | EVAL-L1 检索召回与排序 | 展示 nDCG@K、MRR、Recall/Precision@K、命中和来源多样性 | IR results | FEAT-004、FEAT-008 | BR-003、BR-019 | AC-031 |
| CMP-EVAL-010 | comparison/table | 排名与候选差异 | 对比基线/候选排名、重复和来源变化 | Search Hit diffs | FEAT-004、FEAT-008 | BR-003、BR-015 | AC-030、AC-031 |
| CMP-EVAL-011 | metric group | EVAL-L2 内容与证据 | 展示 Fetch 成功、Context Precision/Recall、Evidence Coverage、引用指标 | content/evidence results | FEAT-005、FEAT-006、FEAT-008 | BR-002、BR-019 | AC-031 |
| CMP-EVAL-012 | metric group | EVAL-L3/L4 循环与运行质量 | 展示改写有效、补搜、停止、延迟、错误、fallback 和成本 | loop/runtime results | FEAT-003、FEAT-007、FEAT-008 | BR-008、BR-019 | AC-031 |
| CMP-EVAL-013 | heatmap/table | 分桶差异 | 显示每桶样本、置信、质量/成本差异和退化 | bucket results | FEAT-008 | BR-020 | AC-031、AC-032 |
| CMP-EVAL-014 | table/diff viewer | 样本差异 | 展示 Case、基线/候选结果、分数、错误和 Run 链接 | case diffs | FEAT-008 | BR-010、BR-020 | AC-030、AC-033 |
| CMP-EVAL-015 | gate card | 发布门禁结论 | 联合质量、延迟、稳定性、成本和证据充分性 | gate evaluation | FEAT-008 | BR-021 | AC-032、AC-033 |
| CMP-EVAL-016 | drawer/form | 人工复核 | 标注退化原因、相关性和 Judge 争议 | Annotation | FEAT-008 | BR-011 | AC-034 |
| CMP-EVAL-019 | summary/header | 实验版本与覆盖 | 固定可复现上下文和运行状态 | Evaluation Run | FEAT-008 | BR-010 | AC-030、AC-035 |

## 2.4 交互行为

| interaction_id | component_id | 用户动作 | 前置条件 | 系统响应 | 结果页面 / 状态 | 关联流程 |
|---|---|---|---|---|---|---|
| INT-EXP-001 | CMP-EVAL-009/011/012 | 切换评测层级 | 指标适用 | 切换指标，不改变分桶/样本筛选 | SCR-005 / LAYER_SELECTED | FLOW-008-A 至 E |
| INT-EXP-002 | CMP-EVAL-013 | 点击退化分桶 | 有样本 | 过滤 CMP-EVAL-014 并保留指标层级 | SCR-005 / BUCKET_FILTERED | FLOW-008 主流程 |
| INT-EXP-003 | CMP-EVAL-014 | 点击基线/候选 Run | 有权限且 Run 可用 | 打开 SCR-002 并保留实验返回上下文 | SCR-002 | NAV-009 |
| INT-EXP-004 | CMP-EVAL-014 | 切换改善/退化/不可比/需复核 | 实验有结果 | 更新样本集合和计数 | SCR-005 / DIFF_FILTERED | FLOW-008 主流程 |
| INT-EXP-005 | CMP-EVAL-016 | 提交人工复核 | 有权限 | 保存标注；不篡改已完成实验，提示需新评估版本/重跑 | SCR-005 / REVIEWED | FLOW-008-D |
| INT-EXP-006 | CMP-EVAL-019 | 续跑缺失样本 | 实验 partial 且预算允许 | 只创建缺失样本续跑并保留原实验关联 | SCR-005 / RUNNING | FLOW-008 主流程 |

## 2.5 表单与校验

| component_id | 字段 | 校验规则 | 错误提示 | 触发时机 | 关联规则 |
|---|---|---|---|---|---|
| CMP-EVAL-016 | 复核结论 | 必须选择错误类型/相关性，其他需说明 | “请完成结构化复核” | 提交时 | BR-011 |
| CMP-EVAL-016 | 证据支持 | 判断支持/反驳时必须关联允许的原文 | “请关联可定位证据” | 提交时 | BR-002 |
| CMP-EVAL-019 | 续跑范围 | 只能选择缺失/失败样本，不覆盖已完成结果 | “续跑范围包含已完成样本” | 提交时 | BR-010 |
| CMP-EVAL-015 | 门禁状态 | non_comparable/insufficient 时不得手动改成 pass | “当前证据不足，不能形成通过结论” | 展示/操作时 | BR-021 |

## 2.6 页面状态

| state_id | 状态类型 | 触发条件 | 页面表现 | 可操作项 | 恢复路径 |
|---|---|---|---|---|---|
| STATE-EXP-RUNNING | 加载/运行中 | 实验未完成 | 显示样本覆盖、已花费用和阶段；门禁 pending | 取消/等待 | 自动刷新/手动刷新 |
| STATE-EXP-NORMAL | 正常 | 实验完整且可比 | 展示所有适用层级、分桶、样本和门禁 | 下钻/复核 | 无 |
| STATE-EXP-PARTIAL | 部分 | 部分样本失败/预算耗尽 | 显示覆盖和偏差，门禁 warning/insufficient | 续跑缺失样本 | INT-EXP-006 |
| STATE-EXP-FAILED | 错误 | 实验无有效结果 | 显示失败阶段、费用和重试建议 | 重试新实验 | 返回 SCR-003 |
| STATE-EXP-NONCOMPARABLE | 禁用/警告 | 基线候选条件不同 | 受影响指标禁用聚合，显示差异条件 | 查看样本/新建可比实验 | SCR-003 创建实验 |
| STATE-EXP-INSUFFICIENT | 空态/警告 | 关键桶样本/标注不足 | 显示缺口和不能下结论原因 | 打开 Dataset | SCR-004 |
| STATE-EXP-DENIED | 无权限 | 无实验或样本权限 | 隐藏受限结果 | 返回 | SCR-003 |

## 2.7 权限表现

| role_id | component_id | 可见 | 可操作 | 不可操作时表现 |
|---|---|---|---|---|
| ROLE-001 | 全部汇总、分桶、样本允许字段 | 是 | 查看/下钻 | 复核/续跑按权限隐藏 |
| ROLE-003 | 全部授权组件 | 是 | 查看、下钻、续跑 | 标注编辑按授权 |
| ROLE-005 | 全部 | 是 | 查看、下钻、标注、续跑 | 生产发布动作不在本页 |
| ROLE-004 | CMP-EVAL-012/013/014 运行相关部分 | 受限 | 只读、下钻 Run | 质量标注/创建动作隐藏 |

## 2.8 UI 测试断言

| assertion_id | screen_id | component_id | 断言内容 | 关联验收 |
|---|---|---|---|---|
| UIA-019 | SCR-005 | CMP-EVAL-019 | Dataset、Evaluator、基线、候选、预算和覆盖版本始终可见 | AC-030 |
| UIA-020 | SCR-005 | CMP-EVAL-009 至 CMP-EVAL-012 | 指标按层级展示，不把 IR、Evidence、循环和运行分数混为一个总分 | AC-031 |
| UIA-021 | SCR-005 | CMP-EVAL-013 | 每个分桶显示样本数/覆盖和差异，关键桶退化不能被总体提升隐藏 | AC-031、AC-032 |
| UIA-022 | SCR-005 | CMP-EVAL-015 | non_comparable、insufficient、warning、fail、pass 状态和触发规则明确 | AC-032、AC-033 |
| UIA-023 | SCR-005 | CMP-EVAL-014 | 差异样本可打开基线/候选 Run，并返回原实验筛选位置 | AC-030 |
| UIA-024 | SCR-005 | CMP-EVAL-016 | 未校准 Judge 的结果标记且不能单独形成阻断门禁 | AC-034 |

## 2.9 待确认问题

| question_id | 问题 | 影响组件 / 页面 | 建议处理 |
|---|---|---|---|
| Q-SCR005-001 | 统计置信区间/显著性采用何种具体方法待评测架构确定 | CMP-EVAL-013、CMP-EVAL-015 | 页面预留置信与样本量字段，不在 PM 阶段写死算法 |

## 3. UI Spec Auto Review

| check_id | 检查项 | 结果 | 问题 | 修复动作 |
|---|---|---|---|---|
| CHECK-UISPEC-001 | 每个 SCR 是否完整包含 2.1 至 2.9 | pass | SCR-001 至 SCR-005 均包含完整同构小节 | 无 |
| CHECK-UISPEC-002 | 关键组件是否都有 CMP ID | pass | 观测、运行、评测、数据集、实验和治理组件均有稳定 ID | 无 |
| CHECK-UISPEC-003 | 页面状态是否覆盖正常、加载、空态、错误和权限表现 | pass | 五页按业务需要覆盖正常、加载、空/不足、部分、错误、过期、不可比和权限 | 无 |
| CHECK-UISPEC-004 | 页面、组件和断言是否关联 FEAT / MOD / AC | pass | 每页元信息、组件和 UIA 均映射产品事实 | 无 |

| 字段 | 内容 |
|---|---|
| review_gate | ui-spec-auto-review |
| review_type | auto_review |
| review_status | auto_checked |
| must_stop | no |
| user_decision_required | no |
| continue_on_pass | yes |
