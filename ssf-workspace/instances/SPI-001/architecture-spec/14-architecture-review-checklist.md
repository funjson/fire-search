# 14 Architecture Review Checklist

```text
review_status: pass
input_gate:
  ssf_workspace_path: C:\Users\funjson\.codex\.chatgpt-projects\g-p-6a603c6ac06c81918d34251bdca14ef7\ssf-workspace
  spi_id: SPI-001
  target_instance: C:\Users\funjson\.codex\.chatgpt-projects\g-p-6a603c6ac06c81918d34251bdca14ef7\ssf-workspace\instances\SPI-001
  output_dir: C:\Users\funjson\.codex\.chatgpt-projects\g-p-6a603c6ac06c81918d34251bdca14ef7\ssf-workspace\instances\SPI-001\architecture-spec
  readiness_status: draft_allowed_with_risk
repair:
  mode: architecture-run
  repaired_items: none
  remaining_risks: technical assumptions and missing prototype input
frontend_gate:
  prototype_input_status: missing
  user_decision: accepted_restricted_backend_first_draft
  allowed_frontend_action: blocked
  required_follow_up: prototype-alignment-check
development_prompt:
  file: architecture-spec/15-development-agent-prompt.md
  new_window_ready: yes_for_review_no_for_unapproved_implementation
  contains_absolute_paths: yes
  default_sequence: backend_first
```

## 1. Blocking / Human Review Items

| issue_id | severity | 来源 | 内容 | 建议修复 |
|---|---|---|---|---|
| HR-ARCH-001 | resolved | architecture_assumption | Java 21/Spring Boot 3.x/Maven | APR-ARCH-001 接受 |
| HR-ARCH-002 | resolved | architecture_assumption | PostgreSQL/Redis/S3 与模块化单体+Workers | APR-ARCH-001 接受 |
| HR-ARCH-003 | follow_up | FEAT-002 | 首批 Provider 具体供应商未选择 | 用初始 Dataset 做 provider bake-off 后确定 |
| HR-ARCH-004 | resolved | Q-F009-001 | tenant/project/principal 最小模型 | APR-ARCH-001 接受 |
| HR-ARCH-005 | accepted_with_review | privacy | 默认保留策略已接受 | 生产部署前做合规复核 |
| HR-ARCH-006 | medium | prototype gate | 缺少 prototype-input/02/03/06 | 前端保持 blocked；后续生成并执行对齐检查 |

## 2. 自动检查

| check_id | result | evidence |
|---|---|---|
| CHECK-ARCH-000 | pass | 用户确认当前 workspace；前序明确目标 SPI-001，用户接受；路径记录于 00/14/15 |
| CHECK-ARCH-001 | pass_with_risk | product-spec/03-10 完整；prototype-input 缺失但用户明确接受受限后端优先草案 |
| CHECK-ARCH-002 | pass | 未新增产品功能；管理端 API 仅实现已批准 Provider/Policy 生命周期，标为受限管理面 |
| CHECK-ARCH-003 | pass | ADEC-001..010 与 HR-ARCH-001..006 集中列出 |
| CHECK-ARCH-004 | pass | 01 将 OBJ-001..018 映射到聚合、MOD、FEAT |
| CHECK-ARCH-005 | pass | 04 定义 DATA-001..051 的字段、关系、索引、TTL、隐私 |
| CHECK-ARCH-006 | pass | 05 定义 API-001..043 的方法、路径、权限、请求/响应、错误、分页、幂等和 mock |
| CHECK-ARCH-007 | pass_with_block | 08 完成 SCR/CMP/FLOW 到 route/API/state 映射；正式前端按门禁阻塞 |
| CHECK-ARCH-008 | pass | 09 以 8 个可验收用户价值闭环切片，不按技术层横切 |
| CHECK-ARCH-009 | pass | 10 包含必读、模块、顺序、migration、mock、验收、禁止事项 |
| CHECK-ARCH-010 | pass_with_block | 11 handoff 完整，但明确 blocked 和解锁条件 |
| CHECK-ARCH-011 | pass | 12 映射 AC-001..040，并含异常、安全、contract、UI 门禁 |
| CHECK-ARCH-012 | pass | 13 完成 REQ→MOD→FEAT→SCR/CMP→API→DATA→TEST→SLICE |
| CHECK-ARCH-013 | pass | 所有文件位于目标 SPI architecture-spec；handoff 无临时目录或错误 SPI 路径 |
| CHECK-ARCH-014 | pass | 真实 manifest 将记录架构包、gate、ACR、运行和下一步 |
| CHECK-ARCH-015 | pass | 缺失 prototype-input、用户决定、前端 blocked、后续 alignment 均在 00/08/11/14/15/manifest 记录 |
| CHECK-ARCH-016 | pass | 15 含绝对路径、首读顺序、阻塞判断、后端优先、前端门禁、验证和禁止事项 |

## 3. 结果

`architecture-auto-review = pass`，`architecture-human-review = approved / APR-ARCH-001`。后端可按实现切片推进；前端正式研发继续阻塞。

## 4. 建议评审决策

请确认或修改：

1. Java/Spring Boot/Maven 是否作为后端栈。
2. 模块化单体 + 独立 Worker 是否作为首版部署边界。
3. PostgreSQL + Redis + S3 compatible 是否接受。
4. `tenant -> project -> principal` 是否为最小身份模型。
5. 首批 Provider 选择原则和数据保留默认值。
