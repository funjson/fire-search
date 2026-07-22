# ssf-workspace 实例索引

## 1. 索引元信息

| 字段 | 内容 |
|---|---|
| workspace_id | SSW-001 |
| created_at | 2026-07-22 |
| updated_at | 2026-07-22 |
| index_version | v0.6 |

## 2. 实例列表

| instance_id | 实例名称 | 产品 / 项目名称 | 任务类型 | 当前阶段 | 当前状态 | 阻塞 Review Gate | 最近运行模式 | 下一步建议动作 | 最近更新时间 | 摘要 | 路径 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| SPI-001 | Agent Web Search Infrastructure | Agent Web Search Infrastructure | 新系统 | backend-implementation | in_progress | 前端 prototype-input 门禁（不阻塞后端） | backend-run | SLICE-004 secure-fetch | 2026-07-22 | 架构已批准；SLICE-001..003 完成，Provider SPI、多源 RRF、预算和降级测试通过 | ssf-workspace/instances/SPI-001 |

## 3. 判断规则

- 当前实例是从零开始的新产品，不覆盖其他实例。
- Analysis 与 Product Architecture 两个人工评审点均已通过。
- 产品设计文档 01-10 已形成 v0.1 基线。
- 后续技术架构必须保留独立观测面和评测面，并使用分层、离线与在线闭环的评测体系。

## 4. 最近活动

| time | action | instance_id | 说明 |
|---|---|---|---|
| 2026-07-22 | full-run / analysis | SPI-001 | 创建实例并完成 Analysis 01-03，APR-001 通过 |
| 2026-07-22 | full-run / product-architecture | SPI-001 | 完成 9 模块产品架构，APR-002 带约束通过 |
| 2026-07-22 | full-run / design | SPI-001 | 完成 PRD、功能任务、独立观测与评测页面、交互规格和 v0.1 产品基线 |
| 2026-07-22 | architecture-run | SPI-001 | 完成并批准 API-first architecture-spec/00-15 |
| 2026-07-22 | backend-run | SPI-001 | 完成 SLICE-001..003；9 项测试通过，下一步安全 Fetch/Web Document |
