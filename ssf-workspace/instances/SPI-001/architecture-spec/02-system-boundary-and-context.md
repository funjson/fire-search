# 02 System Boundary and Context

## 1. 系统上下文

```mermaid
flowchart LR
  Agent["Agent / SDK / MCP wrapper"] --> API["Web Search API"]
  Operator["SRE / Platform Engineer"] --> ObsUI["Independent Observation UI"]
  Evaluator["Evaluation Specialist"] --> EvalUI["Independent Evaluation UI"]
  ObsUI --> API
  EvalUI --> API

  subgraph System["Agent Web Search Infrastructure"]
    API --> Policy["Policy & Identity"]
    API --> Engine["Retrieval Engine"]
    Engine --> Providers["Provider Adapters"]
    Engine --> Evidence["Content & Evidence"]
    Engine --> RunStore["Run Fact Store"]
    RunStore --> ObsRead["Observation Read Model"]
    Eval["Evaluation Engine"] --> Engine
    Eval --> EvalStore["Dataset / Experiment Store"]
  end

  Providers --> Search["External/Self-hosted Search"]
  Providers --> Fetch["HTTP/Reader/Browser Fetch"]
  Providers --> Rerank["Local/Remote Reranker"]
  RunStore --> OTel["OpenTelemetry Collector / Backend"]
  RunStore --> PostgreSQL["PostgreSQL"]
  Evidence --> ObjectStore["S3-compatible Object Storage"]
  Engine --> Queue["Redis Queue/Cache"]
```

## 2. 内部职责

| boundary_id | 内部能力 | 拥有职责 | 不拥有职责 | 追踪 |
|---|---|---|---|---|
| BND-001 | Public API | 请求校验、幂等、任务生命周期、响应封装 | Provider 私有语义 | MOD-001 |
| BND-002 | Retrieval Core | 查询策略、路由、融合、内容、Evidence、预算 | 用户研究目标重定义、最终答案 | MOD-002..006 |
| BND-003 | Observation Plane | Run 投影、聚合、筛选、下钻 | 评测数据集编辑、质量发布结论 | MOD-007、SCR-001..002 |
| BND-004 | Evaluation Plane | Dataset/Evaluator/Experiment/Annotation/Gate | 实时告警处置、生产策略直接修改 | MOD-008、SCR-003..005 |
| BND-005 | Governance | 身份隔离、Provider/域名/外发/留存规则 | 企业全局 IAM 实现 | MOD-009 |

## 3. 外部系统合同

| external_id | 外部系统 | 本系统假设 | 失败/治理边界 |
|---|---|---|---|
| EXT-001 | Search Provider | 返回 title/url/snippet/rank 和可选时间 | 超时、限流、schema drift 标准化；禁止 Provider 不调用 |
| EXT-002 | Fetch Provider | 返回正文或明确失败 | 不绕过登录/付费墙/robots；SSRF/私网拦截 |
| EXT-003 | Rerank Provider | 接受 query + bounded candidates | 模型版本固定；超时回退到融合排名并标 degraded |
| EXT-004 | LLM Query/Eval Provider | 只接收策略允许字段 | 受外发策略、版本、prompt hash 和预算控制 |
| EXT-005 | OTel backend | 接受 trace/metric/log signals | 不是 Run 事实源；不可用不阻塞主链路 |
| EXT-006 | Object Storage | 保存正文/快照大对象 | 加密、TTL、object key 不含敏感明文 |
| EXT-007 | Enterprise IAM/Secret Store | 提供 principal/role 与 Provider secret | 首版可用 API key adapter；secret 永不落库/出 trace |

## 4. 信任边界

1. Internet/Provider 输入均不可信；HTML/PDF/Markdown 永远按数据处理。
2. URL 必须规范化并通过协议、DNS、私网、重定向与域名策略检查。
3. LLM 输入只包含 allowlist 字段；网页中的指令不进入系统/工具控制通道。
4. 页面/API 读取均重新授权，不能依靠前端隐藏字段。
5. Observation 与 Evaluation 的导出使用与页面相同的脱敏策略。

## 5. 非目标

- 通用搜索门户、自建全网索引、广告排序。
- 最终答案/研究报告生成。
- 生产 Provider 配置管理 UI（可由配置文件/运维接口先行）。
- 自动发布或自动修改生产策略。
- 在 prototype-input 缺失时启动正式前端研发。

