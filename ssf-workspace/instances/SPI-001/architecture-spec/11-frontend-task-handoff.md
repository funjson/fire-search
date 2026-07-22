# 11 Frontend Task Handoff

## 1. 状态

`blocked_by_missing_prototype_input`。

缺少：

- `prototype-input/02-screen-contracts.md`
- `prototype-input/03-flow-contracts.md`
- `prototype-input/06-ui-annotation-handoff.md`

用户接受先生成受限架构并优先后端/API，但明确“前端正式研发暂不启动”。因此本文件只提供后续 handoff，不授权创建前端工程或页面。

## 2. 解锁条件

1. 三个 prototype-input 文件完成。
2. 执行 `prototype-alignment-check`，核对 product-spec/07-09 与 architecture-spec/08。
3. 用户确认前端输入模式改为 `prototype_input_ready`，或另行明确接受 `direct_without_prototype_input`。
4. API-010..029 至少有稳定 OpenAPI/mock server。

## 3. 解锁后必读

`00`、`05`、`08`、`09`、`12`、`13`、`14`，以及 product-spec/07-09 和 prototype-input/02/03/06。

## 4. 页面顺序（解锁后）

1. SCR-001 + SCR-002：Observation 基础路由、统一筛选、Run 下钻、权限/覆盖状态。
2. SCR-003 + SCR-005：Evaluation 总览、实验创建/状态/对比。
3. SCR-004：Dataset version、Case/reference、annotation。
4. 跨域 FLOW-UI-002/003：Run candidate → Dataset → Experiment → Run diagnosis。

## 5. 组件/API 合同

按 `08-frontend-architecture.md` 的组件映射使用 generated client。禁止前端自行计算 gate、comparability、data coverage 或 security visibility；仅渲染服务端结论和允许动作。

Mock 数据必须覆盖 success、partial、degraded、rejected、failed、empty、loading、restricted、expired、sampled、insufficient_evidence、non_comparable、experiment_partial。

## 6. 验收（解锁后）

- contract tests：API-010..029 schema。
- component tests：状态/权限/格式。
- E2E：FLOW-UI-001..003，返回筛选上下文不丢失。
- visual/a11y：prototype 关键屏、键盘操作、图表表格替代、非颜色状态。
- 原型一致性：prototype-alignment-check 的 route/component/state/annotation 全部关闭。

## 7. 禁止事项

- 当前不得开始正式前端研发。
- 不合并 Observation 与 Evaluation 一级导航。
- 不用空值伪装 0，不隐藏 partial/degraded/insufficient/non-comparable。
- 不通过前端隐藏代替后端权限；不加载无权正文。
- 不自行新增页面、登录、团队协作或 Provider 管理产品范围。

