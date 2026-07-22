# 08 Frontend Architecture

## 1. 前端门禁

| 字段 | 内容 |
|---|---|
| frontend_input_mode | blocked_by_missing_prototype_input |
| prototype_input_status | `02-screen-contracts.md`、`03-flow-contracts.md`、`06-ui-annotation-handoff.md` 均缺失 |
| user_decision | 接受受限架构草案并优先后端/API；未授权正式前端研发 |
| allowed_action | 可定义路由、组件/API 映射和 mock contract；不得启动正式 UI 实现 |
| follow_up | prototype-input 完成后执行 prototype-alignment-check，再把前端 handoff 改为 ready |

以下是架构合同，不宣称像素级原型一致性。

## 2. 建议技术栈（architecture_assumption）

React + TypeScript + Vite；TanStack Router/Query；轻量本地 UI state；OpenAPI 生成 typed client；图表库和 design system 在 prototype 对齐后决定。认证由企业 token/API gateway 适配，浏览器不保存 Provider secret。

## 3. 路由与页面映射

| route_id | 路径 | 页面 | 数据 API | 核心组件 | 追踪 |
|---|---|---|---|---|---|
| ROUTE-001 | `/observation` | SCR-001 运行观测总览 | API-010/011 | CMP-OBS-001..006、CMP-POLICY-001 | FLOW-UI-001、AC-025/027/029 |
| ROUTE-002 | `/observation/runs/:runId` | SCR-002 检索运行详情 | API-012/013/014 | CMP-RUN/QUERY/RANK/DOC/EVID/POLICY | FLOW-UI-001/002、AC-026/028/040 |
| ROUTE-003 | `/evaluation` | SCR-003 检索评测中心 | API-020/024/025/026 | CMP-EVAL-001/007/008/015/017/018 | FLOW-UI-002/003、AC-030/032 |
| ROUTE-004 | `/evaluation/datasets/:datasetId/versions/:versionId` | SCR-004 数据集详情 | API-022/023/029 | CMP-EVAL-002..006/016、CMP-POLICY-003 | AC-032/034/036/040 |
| ROUTE-005 | `/evaluation/experiments/:experimentId` | SCR-005 实验对比 | API-026/027/028/029 | CMP-EVAL-009..016 | FLOW-UI-003、AC-030..035 |

Observation 与 Evaluation 必须保留两个一级导航组，不能用一个“分析”页面合并。

## 4. 前端目录建议

```text
frontend/src/
  app/{router,auth,query-client,errors}
  api/{generated,adapters,mocks}
  features/observation/{pages,components,queries,state}
  features/run-detail/{pages,components,queries}
  features/evaluation/{datasets,experiments,evaluators,annotations}
  shared/{components,formatters,permissions,telemetry}
```

## 5. 页面数据策略

- URL query string 是 SCR-001/SCR-003 筛选和返回上下文事实源；切换页后可恢复。
- Server state 全部经 typed query keys；project/time/version 必须进入 key。
- Run detail 先请求 summary/timeline，再按 tab 懒加载 stages；restricted/expired 独立状态。
- Experiment running 状态轮询 API-026（带 ETag）；完成后停止并取 comparison。
- 图表和列表共享同一 normalized filter object，避免卡片与列表范围不一致。
- API 返回的 `data_coverage`、`redaction`、`comparability` 不得由前端自行推断。

## 6. 组件到 API 映射

| 组件组 | API | 状态要求 |
|---|---|---|
| CMP-OBS-001..005 | API-010 | loading/empty/partial/error；覆盖提示始终可见 |
| CMP-OBS-006 | API-011 | cursor pagination、sort、selection、restricted row |
| CMP-RUN-001..006 | API-012/013/014 | missing stage、expired、redacted、candidate duplicate |
| CMP-QUERY/RANK/DOC/EVID | API-012 stage views | source identity 稳定；原文定位受权限控制 |
| CMP-EVAL-017/007/018 | API-020/024/026 | fixed version 显示，不只显示名称 |
| CMP-EVAL-002..006/016 | API-022/023/029 | draft/frozen、stale、annotation conflict |
| CMP-EVAL-008..015 | API-025..028 | queued/running/partial/completed/non-comparable/insufficient |

## 7. 全局状态与错误

- `401` 触发认证恢复；`403` 显示 scope/field restricted，不隐藏为 404（除非安全策略要求）。
- `expired` 显示保留期和可用聚合，不伪造空数据。
- 空态明确区分“无 Run/Case”与“数据被采样/脱敏/尚未投影”。
- 离线不在首版产品范围；网络断开保留当前只读画面并禁止写动作。
- Mutation 使用 idempotency key，成功后精确 invalidate 相关 query。

## 8. 可访问性与响应式

- 桌面优先（管理型高密度页面）；最小支持 1280px，窄屏允许图表纵向堆叠但不隐藏状态/覆盖信息。
- 所有状态和回归不可只用颜色表达；表格、图表提供文本摘要和键盘导航。
- Timeline、矩阵和差异图必须有可访问表格替代。
- 原文引用高亮可键盘聚焦，并读出 locator/来源。

## 9. Prototype 对齐清单

正式前端前必须核对：路由/返回上下文、默认折叠层级、KPI 顺序、Dataset/Evaluator 是否拆页、图表类型、表格字段、权限/脱敏表现、空/部分/过期/不可比状态，以及 `FLOW-UI-001..003` 全流程。

