# 09 Implementation Slices

实现按可验证价值闭环切分；每个切片同时包含领域、API、数据和测试，不按“先建全部表/再写全部接口”横切。

## 推荐顺序

`SLICE-001 → 002 → 003 → 004 → 005 → 006 → 007 → 008 → prototype alignment → frontend slices`

## SLICE-001 可治理的 Retrieval Run 骨架

- 目标：合法请求创建可追踪 Run；非法/策略拒绝不触发外部调用。
- 包含：FEAT-001/009；API-001/003/005/007/008 最小状态；DATA-001..004/010..014/022/023。
- 后端：身份 scope、有效策略、请求快照、幂等、预算账本、Run 状态机、Outbox。
- 前端：无。
- 测试：AC-002/003/004/037/038/039；contract + DB integration。
- 完成：fake executor 可将 Run 从 accepted 推到 success/rejected/partial，事件可回放。

## SLICE-002 单 Provider 快速搜索闭环

- 目标：`POST /search` 返回标准 Search Hit，不泄漏 Provider 契约。
- 包含：FEAT-002/003/004；PORT-SEARCH；DATA-005/012/013/015..017；API-001/030..032。
- 后端：exact/auto 最小 deterministic rewrite、一个 Search Adapter、canonical URL、去重、单列表排序、标准错误。
- 测试：AC-001/005/006/008/011/012/015；Provider fixture/contract。
- 完成：可替换 fake 与真实 adapter，公共响应不变。

## SLICE-003 多源融合、fallback 与预算闭环

- 目标：多 Provider 并行召回、RRF、受控 fallback 和降级状态真实可见。
- 包含：FEAT-002/004/007；DATA-014..017/022；API-001/007/012。
- 后端：capability routing、deadline、reservation、RRF、rerank port/fallback、invocation chain。
- 测试：AC-007/013..017/026/027；超时、限流、异构 score、不越权 fallback。
- 完成：首选失败后候选仍可用且返回 degraded，Run 能解释全过程。

## SLICE-004 URL Fetch 与 Web Document 闭环

- 目标：已知 URL 安全转换为可定位文档或明确失败。
- 包含：FEAT-005/009；API-003/004；DATA-018/019；PORT-FETCH。
- 后端：SSRF guard、redirect recheck、HTTP fetch、extract/chunk、object store、失败分类、安全标签。
- 测试：AC-018..021/037；私网、重定向、超大内容、动态失败、过期对象。
- 完成：Fetch 结果区分原文/元数据/失败并能定位 chunk。

## SLICE-005 Evidence Retrieval 闭环

- 目标：问题 → 搜索 → 文档 → Evidence/Coverage → 预算内补搜。
- 包含：FEAT-003/006；API-005/006；DATA-020/021；PORT-QUERY/PORT-EVALUATOR 可先规则 stub。
- 后端：support targets、evidence selector、locator、coverage/conflict、no-progress/budget stop。
- 测试：AC-022..024、BR-001/002/006/008。
- 完成：返回 evidence、未覆盖项和停止原因，不生成最终答案。

## SLICE-006 独立观测后端闭环

- 目标：从总体指标下钻单 Run，缺失/采样/脱敏透明。
- 包含：FEAT-007；API-010..014；DATA-030..032；JOB-003/004。
- 后端：projection、time buckets、filters、run timeline/stage views、evaluation candidate command。
- 前端：正式实现阻塞；只提供 OpenAPI mocks。
- 测试：AC-025..029/040；projection replay、late event、scope、coverage。
- 完成：API 能完成 `FLOW-UI-001/002` 的数据链路。

## SLICE-007 独立离线评测闭环

- 目标：Dataset version + Evaluator version + baseline/candidate → paired comparison/gate。
- 包含：FEAT-008；API-020..029；DATA-040..051；JOB-005..007。
- 后端：Dataset freeze/import、deterministic L1/L2/L4 evaluators、paired run、bucket metrics、comparability、gate。
- 测试：AC-030..036；相同样本成对、过期 reference、小样本、部分续跑、不可比条件。
- 完成：评测 API 完成 `FLOW-UI-003`，L5 返回 not_applicable。

## SLICE-008 线上反馈与发布质量闭环

- 目标：线上异常 Run → Dataset candidate/annotation → 新版本实验 → 门禁结论。
- 包含：FEAT-007/008/009；API-014/021/023/029；审计与权限。
- 后端：candidate dedupe、restricted checks、annotation workflow、gate decision audit。
- 测试：AC-029/030/032/034/040；禁止受限数据绕过。
- 完成：Observation/Evaluation 两域仍独立，但可用不可变 ID 串联。

## 前端后续切片（当前 blocked）

- UI-SLICE-A：SCR-001/002 Observation 路由与 `FLOW-UI-001/002`。
- UI-SLICE-B：SCR-003/004/005 Evaluation 路由与 `FLOW-UI-003`。
- 前置：prototype-input/02/03/06 ready + prototype-alignment-check pass；否则不得启动。

