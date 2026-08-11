# 架构说明

## 设计目标

AIbase 把以后每个 AI 产品都会重复开发的部分收敛为平台层：账号、产品归属、套餐、钱包、订单、支付、用量、模型路由和管理权限。产品模块只负责自己的业务数据、提示词编排和用户体验。

```mermaid
flowchart LR
    A["AI 产品前台 A"] --> P["AIbase 公共平台层"]
    B["AI 产品前台 B"] --> P
    C["AI 产品业务模块"] --> API["PlatformBillingApi"]
    API --> P
    O["统一运营后台"] --> P
    P --> U["会员与产品用户"]
    P --> W["钱包、流水与用量"]
    P --> PAY["RuoYi Pay"]
    P --> M["RuoYi AI 模型"]
```

## 模块边界

### `yudao-module-platform`

平台层拥有以下表：

- `platform_app`：产品注册表和稳定的 `app_key`。
- `platform_plan`：充值或订阅套餐。
- `platform_app_user`：共享会员账号与某个产品之间的关系。
- `platform_wallet_account`：当前余额与累计统计。
- `platform_wallet_ledger`：只追加、不回写的资金/额度流水。
- `platform_usage_event`：一次 AI 业务调用的生命周期和 Token 数据。
- `platform_model_route`：产品 + 场景到模型的路由规则。
- `platform_order`：套餐业务订单及下单时快照。
- `platform_subscription`：用户当前订阅权益。

### 产品业务模块

建议命名 `yudao-module-product-<产品名>`，可以拥有自己的会话、文档、作品、任务等表，但不得：

- 自建另一套 `member_user`；
- 直接增减钱包余额；
- 以模型调用成功回调之外的方式改写用量状态；
- 把第三方支付回调当作业务订单已支付，而不通过 RuoYi Pay 校验。

## 隔离规则

`tenant_id` 和 `app_id` 是两个正交维度：

- `tenant_id`：谁在运营，沿用 RuoYi 多租户拦截器自动注入。
- `app_id`：运营主体下的哪个产品，业务查询必须显式携带或从 `app_key` 解析。

所有平台表都带 `tenant_id`。产品相关唯一索引同时包含租户和产品，避免不同租户或不同产品相互占用业务键。

## 用户与钱包

用户主账号由 `member_user` 统一维护。用户第一次进入某产品或创建订单/产生用量时，平台幂等写入 `platform_app_user`。

每个产品可选择：

- `wallet_scope = 1`：产品独立钱包，`scope_app_id = app_id`。
- `wallet_scope = 2`：租户共享钱包，`scope_app_id = 0`。

钱包余额是可变的物化结果，流水才是审计事实。任何额度变动必须在同一数据库事务内锁定账户、更新余额并插入唯一幂等流水。

## AI 用量状态机

```mermaid
stateDiagram-v2
    [*] --> Pending: reserve / 立即扣减额度
    Pending --> Confirmed: confirm / 记录模型与 Token
    Pending --> Cancelled: cancel / 原额退回
    Confirmed --> Confirmed: 重复 confirm
    Cancelled --> Cancelled: 重复 cancel
```

为什么先扣后调：模型调用可能耗时且并发，先锁定/扣减额度可以避免并发透支。失败退款会生成独立 `usage_refund` 流水，因此账本可以完整解释余额。

调用方生成的 `idempotency_key` 应对应“一次用户业务请求”，重试时保持不变。不要用随机重试次数拼接新键。

## 支付与权益发放

```mermaid
sequenceDiagram
    participant App as 产品前台
    participant Platform as AIbase 平台
    participant Pay as RuoYi Pay
    App->>Platform: 创建套餐订单
    Platform->>Pay: 创建支付单
    Pay-->>App: 支付参数/支付单号
    Pay->>Platform: 业务支付结果回调
    Platform->>Pay: 再查询并校验支付单
    Platform->>Platform: 锁业务订单并幂等发放额度/订阅
    App->>Platform: sync 兜底同步订单
```

平台在发放前校验支付状态、商户订单号、金额和支付单编号。订单保存套餐 JSON 快照，后续修改套餐不会改变已下单权益。

退款未做通用自动回收，因为额度可能已经使用，订阅也可能已经部分履约。产品应先定义退款政策，再在平台层增加审核、可退额度计算和 RuoYi PayRefundApi 对接。

## 模型路由

`platform_model_route` 使用 `(app_id, scene_code)` 唯一定位一个场景：

- `primary_model_id` 指向 RuoYi AI 模型；
- `fallback_model_ids` 保存降级顺序；
- `unit_cost` 是该场景默认预扣额度；
- `system_prompt` 保存平台级场景提示词。

建议产品代码只认识 `scene_code`，不要把供应商模型名写死在业务代码中。真正调用模型时把使用的模型、供应商、请求号和 Token 数写回 `confirm`。

## 并发与幂等不变量

1. 钱包账户 `(tenant_id, user_id, scope_app_id)` 唯一。
2. 钱包流水 `idempotency_key` 在租户内唯一。
3. 用量事件 `(tenant_id, app_id, user_id, idempotency_key)` 唯一。
4. 余额不允许变为负数。
5. 已支付订单重复回调不重复发放。
6. 已确认的用量不能取消，已取消的用量不能确认。
7. 删除采用逻辑删除，生成列保证活动业务键仍然唯一且允许历史记录保留。

## 未来演进

当单体足够用时，优先增加产品业务模块，不要过早拆服务。当以下情况出现时再拆出平台服务：

- 产品分别部署、发布节奏完全独立；
- 钱包或订单吞吐成为独立瓶颈；
- 多语言或多地区数据合规要求必须物理隔离；
- 团队已经具备分布式事务、消息幂等和可观测性能力。

拆分时仍保持 `PlatformBillingApi` 的语义，把本地实现替换为 HTTP/RPC 客户端即可。

