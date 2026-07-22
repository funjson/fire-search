# 07 UI 信息架构与页面清单

> 本文档定义管理 Web 的页面树、页面职责、导航和状态。API 调用本身没有终端页面；管理 UI 仅覆盖用户已确认的运行观测与检索评测工作台。

## 0. 文档元信息

| 字段 | 内容 |
|---|---|
| document_id | UI-IA-001 |
| instance_id | SPI-001 |
| version | v0.1 |
| base_prd | PRD-001 |
| base_product_architecture | PRODUCT-ARCH-001 v0.2 / APR-002 |
| base_feature_spec | FEATURE-SPEC-001 |
| generated_at | 2026-07-22 |
| review_gate | ui-ia-auto-review |
| review_status | auto_checked |

## 1. UI 设计目标

- 支持的产品目标：GOAL-007 运行可观测、GOAL-008 质量可评测、GOAL-009 治理一致。
- 支持的核心任务：FEAT-007 运行观测与诊断、FEAT-008 评测体系与实验、FEAT-009 页面权限和数据治理。
- 主要用户角色：ROLE-001、ROLE-003、ROLE-004、ROLE-005。
- 体验原则：高信息密度、可解释、从汇总到证据逐级下钻、筛选上下文不丢失、状态和数据权限透明。
- 边界原则：运行观测与检索评测分别拥有独立一级导航；两者通过 Run、Evaluation Case、Experiment 关联互跳，但不合并页面职责。

## 2. 页面树 / 信息架构

```text
WEB ROOT
├── 运行观测（独立一级导航）
│   ├── SCR-001 运行观测总览
│   └── SCR-002 检索运行详情
└── 检索评测（独立一级导航）
    ├── SCR-003 检索评测中心
    ├── SCR-004 评测数据集详情
    └── SCR-005 评测实验对比详情
```

全局导航不新增首页、营销页、Provider 配置页或策略编辑页。若后续需要这些页面，必须从新增/变更 FEAT 推导。

## 3. 页面清单

| screen_id | 页面名称 | 页面目标 | 关联模块 | 关联功能 | 入口 | 出口 | 访问角色 | 页面状态 |
|---|---|---|---|---|---|---|---|---|
| SCR-001 | 运行观测总览 | 查看检索总体健康、延迟、状态、成本、Provider/fetch/Evidence 异常并筛选运行 | MOD-007、MOD-009 | FEAT-007、FEAT-009 | 一级导航“运行观测” | SCR-002、SCR-003 | ROLE-001、ROLE-003、ROLE-004、ROLE-005（受限） | 正常 / 空态 / 加载 / 错误 / 无权限 / 部分数据 |
| SCR-002 | 检索运行详情 | 查看单次 Retrieval Run 的阶段时间线、Query、Provider、Rank、Document、Evidence、Budget 和策略事实 | MOD-002 至 MOD-007、MOD-009 | FEAT-001 至 FEAT-007、FEAT-009 | SCR-001 运行列表/图表、SCR-005 差异样本、直接授权链接 | SCR-001、SCR-003、SCR-004、SCR-005、外部来源 URL | ROLE-001、ROLE-003、ROLE-004、ROLE-005 | 正常 / 加载 / 缺失观测 / 已过期 / 错误 / 无权限 / 脱敏 |
| SCR-003 | 检索评测中心 | 管理并概览 Dataset、Evaluator、Experiment、线上反馈和发布门禁 | MOD-008、MOD-009 | FEAT-008、FEAT-009 | 一级导航“检索评测”、SCR-001/SCR-002 加入评测 | SCR-004、SCR-005、SCR-002 | ROLE-001、ROLE-003、ROLE-005、ROLE-004（只读部分） | 正常 / 空态 / 加载 / 错误 / 无权限 / 部分实验 |
| SCR-004 | 评测数据集详情 | 查看和管理 Dataset 版本、Case、分桶、参考来源/qrels/Evidence、时间有效性和人工标注 | MOD-008、MOD-009 | FEAT-008、FEAT-009 | SCR-003 Dataset 列表、SCR-002 加入评测候选 | SCR-003、SCR-005、SCR-002 | ROLE-003、ROLE-005、ROLE-001（只读） | 正常 / 空态 / 加载 / 错误 / 无权限 / 标注不足 / 参考过期 |
| SCR-005 | 评测实验对比详情 | 比较基线与候选版本的分层/分桶指标、差异样本、成本延迟和门禁结论 | MOD-004、MOD-006 至 MOD-009 | FEAT-004、FEAT-006 至 FEAT-009 | SCR-003 Experiment 列表、SCR-004 数据集实验历史 | SCR-003、SCR-004、SCR-002 | ROLE-001、ROLE-003、ROLE-005、ROLE-004（只读运行指标） | 正常 / 运行中 / 部分完成 / 失败 / 不可比 / 数据不足 / 无权限 |

## 4. 导航与跳转关系

| nav_id | 来源页面 | 触发动作 | 目标页面 | 条件 | 关联功能 |
|---|---|---|---|---|---|
| NAV-001 | 全局导航 | 点击“运行观测” | SCR-001 | 有观测访问权限 | FEAT-007、FEAT-009 |
| NAV-002 | SCR-001 | 点击指标、趋势点或运行行 | SCR-002 | 选定 Retrieval Run；保留筛选上下文 | FEAT-007 |
| NAV-003 | SCR-002 | 点击“返回观测” | SCR-001 | 保留来源筛选和时间范围 | FEAT-007 |
| NAV-004 | 全局导航 | 点击“检索评测” | SCR-003 | 有评测访问权限 | FEAT-008、FEAT-009 |
| NAV-005 | SCR-003 | 点击 Dataset | SCR-004 | 有该 Dataset 版本权限 | FEAT-008 |
| NAV-006 | SCR-003 | 点击 Experiment | SCR-005 | 有 Experiment 权限 | FEAT-008 |
| NAV-007 | SCR-004 | 点击 Case 来源 Run | SCR-002 | Case 绑定且 Run 未过期/有权限 | FEAT-007、FEAT-008 |
| NAV-008 | SCR-004 | 点击某次实验 | SCR-005 | Dataset 被实验引用 | FEAT-008 |
| NAV-009 | SCR-005 | 点击退化/改善样本 | SCR-002 | 样本存在可访问基线或候选 Run | FEAT-007、FEAT-008 |
| NAV-010 | SCR-005 | 点击 Dataset 版本 | SCR-004 | 有 Dataset 权限 | FEAT-008 |
| NAV-011 | SCR-001 或 SCR-002 | 点击“加入评测候选” | SCR-003 | 有标注权限且 Run 可用于评测 | FEAT-007、FEAT-008、FEAT-009 |

## 5. 页面与功能映射

| screen_id | module_id | feature_id | 页面承担的功能职责 | 备注 |
|---|---|---|---|---|
| SCR-001 | MOD-007、MOD-009 | FEAT-007、FEAT-009 | 运行总体指标、趋势、筛选、异常分布、运行列表和策略化可见性 | 独立观测一级页面 |
| SCR-002 | MOD-002 至 MOD-007、MOD-009 | FEAT-001 至 FEAT-007、FEAT-009 | 单次检索全阶段下钻、错误诊断、Run 与评测候选关联 | 不编辑评测 Dataset/Experiment |
| SCR-003 | MOD-008、MOD-009 | FEAT-008、FEAT-009 | Dataset/Evaluator/Experiment/门禁/线上反馈概览和创建入口 | 独立评测一级页面 |
| SCR-004 | MOD-008、MOD-009 | FEAT-008、FEAT-009 | Dataset 版本、Case、分桶、参考证据、时间有效性和标注 | 不改变生产策略 |
| SCR-005 | MOD-004、MOD-006 至 MOD-009 | FEAT-004、FEAT-006 至 FEAT-009 | 实验版本、分层/分桶指标、差异样本、Run 下钻和门禁结论 | 不将不可比指标强行聚合 |

## 6. 页面状态要求

| screen_id | 状态类型 | 触发条件 | 展示要求 | 用户可执行动作 |
|---|---|---|---|---|
| SCR-001 | 正常 | 当前范围有运行数据 | KPI、趋势、分布和列表时间/筛选一致 | 调整筛选、下钻 Run、进入评测 |
| SCR-001 | 空态 | 范围内无运行 | 说明时间/项目范围并提供清除筛选 | 修改范围 |
| SCR-001 | 部分数据 | 某些信号/Provider 指标不完整 | 指标标记覆盖率和缺失，不显示虚假 0 | 查看缺失详情 |
| SCR-001 | 错误/无权限 | 汇总加载失败或无项目权限 | 区分系统错误和无权限 | 重试或申请权限 |
| SCR-002 | 正常 | Run 事实完整 | 时间线与对象详情可展开 | 下钻、跳来源、加入评测 |
| SCR-002 | 缺失观测 | 某阶段事实缺失 | 时间线显示缺口与 telemetry_incomplete | 返回总览、报告问题 |
| SCR-002 | 已过期/脱敏 | 超出保留期或字段受限 | 显示策略、可用聚合和脱敏原因 | 查看允许信息 |
| SCR-002 | 错误/无权限 | Run 不存在或无权限 | 不泄露存在性之外的信息 | 返回来源页 |
| SCR-003 | 正常 | 有 Dataset/Evaluator/Experiment | 概览卡和列表数据一致 | 创建/查看实验和 Dataset |
| SCR-003 | 空态 | 尚无评测资产 | 解释最小评测闭环，不虚构默认分数 | 创建 Dataset |
| SCR-003 | 部分实验 | 有运行中/失败/不完整实验 | 分开显示状态和覆盖 | 续跑/查看详情 |
| SCR-003 | 错误/无权限 | 资产加载失败或无权限 | 明确错误类型 | 重试/申请权限 |
| SCR-004 | 正常 | Dataset 有有效版本和 Case | 显示分桶、标注覆盖、有效性和列表 | 筛选、标注、发起实验 |
| SCR-004 | 标注不足 | 关键分桶缺少 qrels/参考 Evidence | 显示缺口和不能支持的门禁 | 补标注/缩小范围 |
| SCR-004 | 参考过期 | 时间敏感 Case 超过有效时间 | stale_reference 标记并隔离 | 新建版本/更新参考 |
| SCR-004 | 空态/错误/无权限 | 无 Case、加载失败或无权限 | 分开呈现 | 导入授权候选/重试 |
| SCR-005 | 运行中 | Experiment 未完成 | 显示覆盖、费用和阶段，不给最终门禁 | 取消/等待 |
| SCR-005 | 正常 | 可比实验完成 | 分层/分桶指标、差异样本和门禁 | 下钻 Case/Run |
| SCR-005 | 部分完成/失败 | 部分样本失败或预算耗尽 | 显示覆盖、偏差和续跑范围 | 仅续跑缺失样本 |
| SCR-005 | 不可比/数据不足 | 版本条件不同或关键桶不足 | 标记 non_comparable/insufficient，不显示误导 pass | 修正设置并重跑 |
| SCR-005 | 无权限 | 无实验或样本权限 | 脱敏/拒绝访问 | 返回评测中心 |

## 7. 待确认问题

| question_id | 问题 | 影响页面 | 建议处理 |
|---|---|---|---|
| Q-UIIA-001 | 是否需要单独的 Provider/策略配置页面尚未形成需求 | 当前五个页面之外 | 当前不新增；先通过 API/配置管理，未来以 change-run 评审 |
| Q-UIIA-002 | 页面采用单项目还是跨项目默认视角待身份模型确认 | SCR-001、SCR-003 | 默认要求先选择授权项目，跨项目视角仅 ROLE-001 可用 |

## 8. UI IA Auto Review

| check_id | 检查项 | 结果 | 问题 | 修复动作 |
|---|---|---|---|---|
| CHECK-UIIA-001 | 页面是否来自功能任务 | pass | 五个页面均来自 FEAT-007/FEAT-008，并受 FEAT-009 约束 | 无 |
| CHECK-UIIA-002 | 页面是否关联产品模块 | pass | SCR-001/002 归 MOD-007，SCR-003/004/005 归 MOD-008，并映射相关模块 | 无 |
| CHECK-UIIA-003 | 是否覆盖导航和主要页面状态 | pass | 独立一级导航、互跳、正常/空/加载/错误/权限/部分数据均覆盖 | 无 |

| 字段 | 内容 |
|---|---|
| review_gate | ui-ia-auto-review |
| review_type | auto_review |
| review_status | auto_checked |
| must_stop | no |
| user_decision_required | no |
| continue_on_pass | yes |

