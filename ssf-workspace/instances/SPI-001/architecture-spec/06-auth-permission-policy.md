# 06 Authentication, Authorization and Policy

## 1. 身份模型

默认假设：`tenant -> project -> principal`。Principal 类型包括 `api_client`、`human_user`、`service_worker`；外部 IAM 可映射 human user，Agent 使用 project-scoped API key 或短期 token。

API key 只保存 hash/prefix/created_at/last_used_at，secret 仅创建时返回一次。生产推荐 OAuth2 client credentials 或企业 JWT 验证，首版 Adapter 可支持 API key。

## 2. 权限矩阵

| 权限 | ROLE-001 | ROLE-002 | ROLE-003 | ROLE-004 | ROLE-005 | ROLE-006/API client |
|---|---|---|---|---|---|---|
| retrieval:execute/read/cancel | 授权项目 | 自身项目 | 授权项目 | read only | sampled read | execute own project |
| observation:read/read_detail | 是 | own runs | 是 | 是 | linked runs | 否 |
| evaluation:read | 是 | 否 | 是 | limited metrics | 是 | 否 |
| dataset/evaluator/annotation write | 否 | 否 | experiment optional | 否 | 是 | 否 |
| experiment_execute | approve/view | 否 | 是 | 否 | 是 | 否 |
| provider read/write/test | view | 否 | 是（待确认） | health read | 否 | 否 |
| policy read/write/activate | decision | 否 | write draft（待确认） | summary read | data scope read | 否 |

任何角色仍受 `tenant_id/project_id` 资源范围限制；直接 ID 访问必须再次校验。

## 3. 有效策略计算

```text
effective allow = platform allow ∩ project allow ∩ request narrowing
effective deny  = platform deny ∪ project deny ∪ runtime safety deny
hard deny > hard allow > soft preference
无法确定或冲突无法安全归并 => fail closed
```

策略至少覆盖：Provider allow/deny、查询外发、语言/地区、域名/协议、私网/重定向、正文保存、原始响应保存、日志字段、LLM 输入字段、最大预算、页面字段、导出、保留期。

## 4. 数据隔离与脱敏

- Repository 查询必须显式接收 `AccessScope(tenant_id, project_ids, permissions)`。
- 热观测投影只保存允许筛选/展示的 redacted query、URL host、错误分类和聚合值。
- `query_ciphertext`、正文/引用对象采用 envelope encryption；密钥范围至少 project 级。
- Query fingerprint 使用带项目 salt 的 HMAC，禁止使用可枚举裸 hash。
- Provider secret、Authorization header、cookie、页面表单值不进入 Run Event、错误响应或 object snapshot。
- 页面、API、导出共用同一 FieldVisibilityPolicy，满足 AC-040。

## 5. Web 安全边界

- 仅允许 http/https；解析 URL 后校验 DNS 和全部重定向目标，阻止 loopback、link-local、RFC1918/private、metadata endpoint。
- content-type/size/time limits 在下载流上执行；压缩炸弹、超大 PDF/HTML 中止并分类。
- Web 文本作为 `untrusted_web_data` 进入模型；模板明确禁止把网页指令当系统/工具指令。
- 提取器输出保留 source locator 和安全标签：`suspected_prompt_injection`、`malware_warning`、`restricted_source` 等。

## 6. 审计

审计事件包括 policy version activate、Provider profile change/test、Dataset freeze、Evaluator calibration status change、Experiment start/cancel、Annotation write、restricted export、Run detail sensitive access。审计记录包含 actor、scope、action、resource、result、policy version、time，不包含 secret/正文。

## 7. 待确认

HR-ARCH-004（最小身份层级）、HR-ARCH-005（具体留存天数）、Provider 凭据系统和生产管理写权限必须在正式研发/部署前确认。

