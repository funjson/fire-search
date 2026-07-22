# 13 Traceability Matrix

## 1. 主追踪矩阵

| REQ | MOD | FEAT | SCR/CMP | API | DATA | TEST | SLICE |
|---|---|---|---|---|---|---|---|
| REQ-001/002/016 | MOD-001 | FEAT-001 | SCR-000、CMP-RUN-001 | API-001..008 | DATA-010/011/022 | T-001/002 | SLICE-001/002/004/005 |
| REQ-003/015 | MOD-003 | FEAT-002 | SCR-002、CMP-RUN-003/005 | API-030..033 + core | DATA-005/015/017 | T-005..008 | SLICE-002/003 |
| REQ-004/005/010/011 | MOD-002 | FEAT-003 | SCR-002、CMP-QUERY-001..004、CMP-RUN-004 | API-001/005/007 | DATA-012..014/021 | T-004/009..012/024 | SLICE-001/002/003/005 |
| REQ-006/008 | MOD-004 | FEAT-004 | SCR-002、CMP-RANK-001..005 | API-001/012 | DATA-016/017 | T-013..017 | SLICE-002/003 |
| REQ-007/014 | MOD-005 | FEAT-005 | SCR-002、CMP-DOC-001..005 | API-003/004/012 | DATA-018/019 | T-018..021 | SLICE-004 |
| REQ-009/010 | MOD-006 | FEAT-006 | SCR-002、CMP-EVID-001..005 | API-005/006/012 | DATA-020/021 | T-022..024 | SLICE-005 |
| REQ-011/012/015 | MOD-007 | FEAT-007 | SCR-001/002、CMP-OBS/RUN | API-010..014 | DATA-022/030..032 | T-025..029 | SLICE-006/008 |
| REQ-013 | MOD-008 | FEAT-008 | SCR-003..005、CMP-EVAL-001..018 | API-020..029 | DATA-040..051 | T-030..036 | SLICE-007/008 |
| REQ-004/012/014 | MOD-009 | FEAT-009 | CMP-POLICY-001..004 / SCR-001..005 | API-040..043 + all reads | DATA-001..004 | T-003/037..040 | SLICE-001/004/006/008 |

## 2. API 无孤儿检查

| API 范围 | 产品来源 | 数据/模块 | 测试 | 结论 |
|---|---|---|---|---|
| API-001..008 | FEAT-001/003/005/006 | SVC-001/003/006/007；DATA-010..021 | T-001..024 | traced |
| API-010..014 | FEAT-007/008/009 | SVC-008；DATA-030..032 | T-025..029/040 | traced |
| API-020..029 | FEAT-008/009 | SVC-009；DATA-040..051 | T-030..036/040 | traced |
| API-030..033 | FEAT-002 | SVC-004；DATA-005/015 | T-005..008 | traced |
| API-040..043 | FEAT-009 | SVC-002；DATA-004 | T-003/037..039 | traced |

## 3. 数据无孤儿检查

DATA-001..005 由 Identity/Policy/Provider 使用；DATA-010..023 由 Retrieval/Run 使用；DATA-030..032 仅作 Observation 投影；DATA-040..051 仅作 Evaluation 事实。每组均由至少一个 API/Job/Test/Slice 消费，不存在无产品来源表。

## 4. 页面与流程追踪

| 流程 | 页面 | API | 数据 | 测试 | 状态 |
|---|---|---|---|---|---|
| FLOW-UI-001 运行异常下钻 | SCR-001→002 | API-010..013 | DATA-030..032/022 | T-025..029 | architecture_ready, frontend_blocked |
| FLOW-UI-002 线上失败回流 | SCR-001/002→003/004 | API-014/020..023/029 | DATA-030/040..043/049 | T-029/030/040 | architecture_ready, frontend_blocked |
| FLOW-UI-003 实验与失败诊断 | SCR-003/004/005→002 | API-020..029/012 | DATA-040..051/030 | T-030..036/040 | architecture_ready, frontend_blocked |

## 5. 规则覆盖

- BR-001/005/014：Derived Query/Caller Plan，T-009..012。
- BR-002/007/016/017：Document/Evidence/safety，T-018..024。
- BR-003/015/023：fusion/rerank，T-013..017。
- BR-004/008/013/024：状态/预算/Provider/观测完整性，T-004..008/025..029。
- BR-009/018/022：治理/权限/保留，T-003/037..040。
- BR-010..012/019..021/025：评测版本、方法、分层、分桶、门禁、时效，T-030..036。

