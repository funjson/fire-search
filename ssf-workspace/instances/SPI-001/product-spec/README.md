# product-spec 目录说明

本目录保存 `SPI-001` 的产品分析、产品设计事实与 v0.1 产品基线。

已完成：

1. `01-analysis-input.md`
2. `02-research-insight.md`
3. `03-requirement-analysis.md`
4. `04-product-architecture.md`
5. `05-prd.md`
6. `06-feature-task-spec.md`
7. `07-ui-ia-screen-inventory.md`
8. `08-structured-ui-interaction-spec.md`
9. `09-prototype-prompt-ui-annotation.md`
10. `10-product-baseline-change.md`

Analysis 已通过 `APR-001`，产品架构已按 `APR-002` 的约束完成并获准继续。其余文档均已完成对应自动审查；当前不存在阻塞 Review Gate。

关键基线约束：

- API-first，SDK 后置。
- 上层 Agent 负责研究目标和语义任务拆解，系统负责检索级查询改写与低召回补搜。
- 观测与评测是相互关联但独立的一级产品域，并拥有独立页面。
- 评测体系覆盖检索、内容/证据、研究循环、运行质量及可选最终答案五层。
