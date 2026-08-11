# AIbase 多产品开发使用手册

本文面向以后基于 AIbase 开发 AI 写作、AI 绘图、AI 客服、AI 知识库等产品的开发者。目标是：**每个新产品只开发自己的业务，账号、充值、钱包、支付、模型配置、权限和运营后台继续复用同一套地基。**

配套资料：

- [整体架构](ARCHITECTURE.md)
- [新产品接入清单](NEW_PRODUCT_CHECKLIST.md)
- [项目启动说明](../README.md)

---

## 1. 先理解四个核心概念

| 概念 | 代表什么 | 不代表什么 |
| --- | --- | --- |
| `tenant_id` | 一个运营主体、公司或客户组织 | 不是产品编号 |
| `app_id` / `app_key` | 一个具体产品，例如 AI 写作 | 不是登录用户 |
| `member_user` | 多个产品共享的用户主账号 | 不保存某个产品的业务数据 |
| `platform_app_user` | 用户和产品的关系、来源及活跃状态 | 不是另一套用户表 |

推荐的部署方式是：

```text
AI 写作前台 ─┐
AI 绘图前台 ─┼─> 一套 AIbase 后端 ─> 一套数据库
AI 客服前台 ─┘          │
                         └─> 一套统一运营后台
```

也就是说，通常是“一套后端管理多个产品”，而不是每做一个产品就复制整个项目。

如果以后某些产品需要独立扩容或独立部署，应把 `yudao-module-platform` 提升为独立平台服务，通过 HTTP/RPC 调用。不要让多个服务直接修改同一张钱包表，也不要复制出多套钱包逻辑。

---

## 2. 开发一个新产品的标准流程

以 `ai-writer` 为例，按以下顺序实施。

### 2.1 在管理后台登记产品

进入“AI 产品平台 → 应用管理”，创建产品：

| 配置 | 示例 | 规则 |
| --- | --- | --- |
| 产品名称 | AI 写作 | 可修改 |
| `app_key` | `ai-writer` | 小写、稳定，创建后不可修改 |
| 钱包范围 | 产品独立 | 创建后不可修改，默认推荐独立 |
| 计量单位 | 次 / 积分 | 展示用，含义要长期稳定 |
| `pay_app_key` | RuoYi Pay 应用标识 | 必须指向已配置渠道的支付应用 |

`app_key` 推荐格式：

```text
ai-writer
ai-image
ai-customer-service
```

不要使用环境名称或版本号，例如 `ai-writer-test-v2`。测试、预发和生产环境使用不同数据库，而不是靠修改 `app_key` 区分。

### 2.2 决定钱包模式

优先使用“产品独立钱包”。只有满足下列所有条件时才使用“租户共享钱包”：

- 明确希望用户在不同产品间通用余额；
- 所有产品对一个“积分”的价值定义一致；
- 财务、退款和活动规则能够跨产品统一；
- 能接受在 A 产品购买的余额被 B 产品消耗。

一旦产品产生订单、用户或流水，不要改变钱包模式。当前系统也会阻止修改。

### 2.3 配置支付

1. 在“支付管理 → 支付应用”创建支付应用并配置微信、支付宝等渠道。
2. 支付应用的业务结果回调配置为：

   ```text
   https://你的后端域名/admin-api/platform/order/update-paid
   ```

3. 服务端配置 RuoYi Pay 的公网渠道回调：

   ```powershell
   $env:AIBASE_PAY_ORDER_NOTIFY_URL='https://api.example.com/admin-api/pay/notify/order'
   $env:AIBASE_PAY_REFUND_NOTIFY_URL='https://api.example.com/admin-api/pay/notify/refund'
   ```

4. 把产品的 `pay_app_key` 设置为该支付应用的标识。

价格在数据库和接口中统一使用“分”，不要使用浮点元金额。支付成功只能以服务端回调或服务端同步查询为准，不能相信前端支付成功页。

### 2.4 创建套餐

在“套餐管理”创建充值型或订阅型套餐。套餐需要明确：

- 价格，单位为分；
- 发放额度；
- 订阅有效天数；
- 权益 JSON；
- 是否上架。

订单会保存套餐快照。套餐改价只影响新订单，不应回写历史订单。

### 2.5 创建模型路由

每个收费场景创建一个稳定的 `scene_code`：

```text
article-generate
article-polish
image-generate
knowledge-chat
```

模型路由配置主模型、降级模型、预扣额度、系统提示词。`scene_code` 在同一个产品内唯一，不同产品可以使用相同场景名。

代码不要写死模型主键。模型升级时只改管理后台路由，不改产品代码。

---

## 3. 新建产品后端模块

产品业务应放进独立模块，例如：

```text
server/yudao-module-product-writer/
├─ pom.xml
└─ src/main/java/cn/iocoder/yudao/module/product/writer/
   ├─ controller/
   │  ├─ admin/                 # 运营后台接口
   │  └─ app/                   # 用户端接口
   ├─ service/
   ├─ dal/
   │  ├─ dataobject/
   │  └─ mysql/
   ├─ enums/
   └─ job/                      # 必要的补偿或定时任务
```

模块名统一使用 `yudao-module-product-<name>`，不要把产品业务继续堆进 `yudao-module-platform`。平台模块只负责所有产品都通用的能力。

产品模块的 `pom.xml` 至少依赖平台模块：

```xml
<dependency>
    <groupId>cn.iocoder.boot</groupId>
    <artifactId>yudao-module-platform</artifactId>
    <version>${revision}</version>
</dependency>
```

然后完成两处装配：

1. 在 `server/pom.xml` 的 `<modules>` 中加入产品模块；
2. 在 `server/yudao-server/pom.xml` 中加入产品模块依赖。

如果产品需要 AI Client、会员等能力，可按需增加 `yudao-module-ai`、`yudao-module-member` 依赖。不要为了方便依赖无关模块。

### 3.1 产品配置不要散落在代码里

服务端为每个产品维护固定配置，例如：

```yaml
aibase:
  products:
    writer:
      app-key: ai-writer
```

产品专属接口应从服务端配置取得 `app_key`，不要允许客户端随意传入另一个 `app_key`，否则容易出现跨产品计费和数据访问问题。

公共的套餐、钱包、订单接口可以接收 `appKey`；产品自己的生成、任务、文件等接口应绑定自己的产品配置。

---

## 4. 数据库设计规则

### 4.1 强制字段

产品业务表使用自己的前缀，例如：

```text
writer_document
writer_generation_task
image_generation_task
```

属于产品的数据必须同时包含：

- `tenant_id`：租户隔离；
- `app_id`：产品隔离；
- `user_id`：如果数据属于会员用户；
- RuoYi 通用审计和逻辑删除字段。

Java DataObject 优先继承 `TenantBaseDO`。唯一索引必须把隔离字段放进去，例如：

```sql
UNIQUE KEY uk_tenant_app_request (tenant_id, app_id, request_key)
```

只写 `UNIQUE(request_key)` 会导致不同租户或不同产品互相冲突。

### 4.2 查询规则

- `tenant_id` 由 RuoYi 租户上下文处理；
- `app_id` 必须由产品服务主动限定；
- `user_id` 必须从登录态取得，不能相信前端传入；
- 管理端跨用户查询必须校验权限和产品范围；
- 不允许根据一个前端传入的主键直接返回记录，查询条件至少包含归属校验。

用户端的安全查询应等价于：

```sql
WHERE id = ?
  AND tenant_id = 当前租户
  AND app_id = 当前产品
  AND user_id = 当前登录用户
```

### 4.3 迁移规则

- 不要在项目投产后反复修改基础初始化 SQL；
- 新增 `server/sql/migrations/VyyyyMMdd_xxx.sql` 版本化迁移；
- 表结构变更和代码必须在同一个发布版本中；
- 生产执行前先备份，并在预发验证升级和回滚方案；
- 金额用整数分，额度用整数，时间统一使用框架约定的时区和字段类型。

---

## 5. 用户与登录怎么复用

所有产品共用 `member_user`，不要再创建 `writer_user`、`image_user` 之类的账号表。产品自己的偏好、档案和业务属性可以建立扩展表，通过 `user_id` 关联。

用户第一次进入产品时可记录产品关系：

```java
PlatformAppDO app = platformAppService.getEnabledByKey("ai-writer");
platformAppService.touchUser(app.getId(), userId, "web");
```

下单和计费也会建立 `platform_app_user` 关系。`touchUser` 不要每个请求都调用；适合在首次进入、登录后或低频活跃事件调用，框架内部虽然做了五分钟节流，业务层仍应避免无意义写入。

需要特别区分：

- **共享用户库**：相同手机号是同一个 `member_user`；
- **单点登录**：用户在 A 网站登录后，打开 B 网站是否免登录。

当前共享用户库并不自动实现跨顶级域名单点登录。不同域名的前端通常各自保存 Token，用户可能要分别登录。如果确实需要 SSO，应后续增加统一认证中心或 OAuth/OIDC，不要用 URL 参数传递访问令牌。

每个前台请求应携带正确的租户上下文。若所有自营产品都属于同一运营主体，可以由网关按域名映射固定 `tenant-id`；不要让客户端自由切换到其他租户。

---

## 6. 一次 AI 调用的正确计费顺序

必须遵循：**查路由 → 预扣 → 调模型 → 确认；失败则取消并退回。**

下面是产品 Service 的参考骨架。`aiClient.call(...)` 是示意代码，需要替换成项目实际 AI Client：

```java
@Service
public class WriterGenerateService {

    private static final String APP_KEY = "ai-writer";
    private static final String SCENE_CODE = "article-generate";

    @Resource
    private PlatformAppService platformAppService;
    @Resource
    private PlatformModelRouteService platformModelRouteService;
    @Resource
    private PlatformBillingApi platformBillingApi;
    @Resource
    private WriterAiClient aiClient;

    public WriterResult generate(Long userId, String businessRequestId, String prompt) {
        PlatformAppDO app = platformAppService.getEnabledByKey(APP_KEY);
        PlatformModelRouteDO route = platformModelRouteService.getEnabled(
                app.getId(), SCENE_CODE);

        PlatformUsageReserveReqDTO reserveReq = new PlatformUsageReserveReqDTO();
        reserveReq.setAppKey(APP_KEY);
        reserveReq.setUserId(userId);
        reserveReq.setSceneCode(SCENE_CODE);
        reserveReq.setIdempotencyKey(businessRequestId);
        reserveReq.setCostUnits(route.getUnitCost());
        PlatformUsageReserveRespDTO reserved = platformBillingApi.reserve(reserveReq);

        try {
            WriterAiResult result = aiClient.call(
                    route.getPrimaryModelId(), route.getSystemPrompt(), prompt);

            PlatformUsageConfirmReqDTO confirmReq = new PlatformUsageConfirmReqDTO();
            confirmReq.setUsageEventId(reserved.getUsageEventId());
            confirmReq.setAiModelId(route.getPrimaryModelId());
            confirmReq.setProvider(result.getProvider());
            confirmReq.setRequestId(result.getRequestId());
            confirmReq.setInputTokens(result.getInputTokens());
            confirmReq.setOutputTokens(result.getOutputTokens());
            confirmReq.setMetadata(Map.of("writerTaskId", result.getTaskId()));
            platformBillingApi.confirm(confirmReq);
            return result.getData();
        } catch (Exception ex) {
            String reason = ex.getMessage() == null ? ex.getClass().getSimpleName()
                    : ex.getMessage().substring(0, Math.min(ex.getMessage().length(), 450));
            platformBillingApi.cancel(reserved.getUsageEventId(), reason);
            throw ex;
        }
    }
}
```

### 6.1 幂等键规则

`businessRequestId` 必须是产品业务请求的稳定唯一值：

- 同一次业务请求重试时保持不变；
- 用户重新发起一次新生成时使用新值；
- 长度不超过 128；
- 由服务端生成或严格验证；
- 不要使用当前时间拼接后在每次重试重新生成。

正确示例：`writer-task:982734`。错误示例：每次请求都生成的新 UUID。

`reserve`、`confirm`、`cancel` 已按幂等键或状态处理。产品代码不允许直接修改：

- `platform_wallet_account`
- `platform_wallet_ledger`
- `platform_usage_event`
- `platform_order`
- `platform_subscription`

### 6.2 事务边界

不要给“预扣 + 外部模型 HTTP 调用 + 确认”整个方法加一个长数据库事务。外部模型可能耗时几十秒，长事务会占连接、持有锁并放大故障。

平台的预扣、确认、取消各自完成本地事务。产品业务任务应先落库，再执行模型调用，最后更新任务状态。

### 6.3 必须补偿的异常场景

如果进程在预扣成功后直接崩溃，普通 `catch` 不会执行，使用事件会停留在待确认状态。高并发或正式收费前，应增加定时补偿任务：

1. 扫描超过合理超时时间仍为待确认的事件；
2. 根据产品任务状态和供应商请求号判断是否实际成功；
3. 成功则确认，明确失败则取消；
4. 无法判断的进入人工对账，不能盲目退款或重复扣款。

当前地基还没有通用的自动超时补偿，因为不同模型的超时和异步回调语义不同，这部分需要每个产品给出策略。

---

## 7. 产品前台使用公共接口

产品前台可以直接复用以下接口：

| 能力 | 请求 |
| --- | --- |
| 获取产品和上架套餐 | `GET /app-api/platform/catalog/get?appKey=ai-writer` |
| 获取当前用户钱包 | `GET /app-api/platform/wallet/get?appKey=ai-writer` |
| 创建套餐订单 | `POST /app-api/platform/order/create` |
| 支付后主动同步 | `POST /app-api/platform/order/sync?orderId=...` |
| 当前用户订单列表 | `GET /app-api/platform/order/list?appKey=ai-writer` |

创建订单的请求体：

```json
{
  "appKey": "ai-writer",
  "planId": 1001
}
```

通用接口的边界：

- 套餐目录允许未登录访问；
- 钱包、创建订单、同步和订单列表必须登录；
- 服务端从登录态取得 `userId`；
- 支付回跳后调用 `sync` 只是兜底，最终仍以服务端支付状态为准；
- 前端提交订单后应禁用按钮并防抖。

当前创建订单接口还没有接收客户端幂等键。连续双击可能产生多个待支付订单，虽然不会把未支付订单发放成余额，但会造成无效订单。产品前端必须防重复提交；后续可为平台订单增加 `client_request_id` 唯一约束。

产品业务 API 统一放在：

```text
/app-api/writer/...
/admin-api/writer/...
```

不要让用户端直接调用 `/admin-api`。

---

## 8. 扩展统一管理后台

平台通用的应用、套餐、用户、钱包、流水、用量、订单、订阅、模型路由继续使用现有页面。

产品特有页面按以下目录放置：

```text
admin/src/views/product/writer/
admin/src/api/product/writer/
```

权限标识统一使用：

```text
product:writer:document:query
product:writer:document:update
product:writer:task:retry
```

每个产品建议有自己的一级菜单或二级菜单。新增动态路由页面后，要同步检查 `admin/src/utils/routerHelper.ts` 的页面白名单，否则数据库有菜单但前端可能不会加载页面。

### 8.1 菜单权限不等于数据权限

隐藏菜单只能控制“能否看到入口”，接口权限只能控制“能否调用接口”，它们并不会自动限制运营人员只能查看某个 `app_id`。

当前平台管理页面默认是租户内的统一运营视角。如果不同产品由不同团队运营，必须额外实现以下方案之一：

- 给后台用户绑定可管理的 `app_id` 列表，并在所有管理查询中强制过滤；
- 或把需要强隔离的运营团队放到不同租户；
- 或拆分独立平台服务和数据库。

仅仅给不同角色配置不同菜单，不足以实现产品数据隔离。

---

## 9. 多产品接入的强制规则

### 规则 1：租户和产品不能混用

`tenant_id` 隔离公司/组织，`app_id` 隔离产品。不要为了新增一个产品而新增租户，除非它确实属于独立运营主体或需要强数据隔离。

### 规则 2：一个账号主表

所有产品共用 `member_user`。产品差异数据放扩展表，不复制手机号、密码、三方账号体系。

### 规则 3：产品数据必须带 `app_id`

即使当前只有一个产品也要带。否则接入第二个产品时，历史数据无法可靠归属。

### 规则 4：默认独立钱包

共享钱包是商业规则，不是技术捷径。没有明确统一积分协议时，选择产品独立钱包。

### 规则 5：余额只通过平台计费 API 改变

产品模块禁止直接写余额、流水和用量表。充值发放走订单履约，AI 消耗走 `PlatformBillingApi`。

### 规则 6：支付回调必须幂等

微信、支付宝和平台内部通知都可能重复。重复回调只能返回同一个结果，不能重复发放额度或订阅。

### 规则 7：退款先定义政策再写代码

需要明确已消费额度如何处理、订阅按比例还是全额、余额不足能否退款、跨产品共享钱包如何追溯。当前模板不会自动回收已发权益。

### 规则 8：模型由路由配置选择

业务只使用 `scene_code`，不要把供应商、模型 ID、系统提示词和单次成本散落在 Controller 中。

### 规则 9：密钥不进入产品业务表

模型供应商 Key、支付证书、JWT 和数据库密码使用框架配置、环境变量或密钥管理服务。禁止写进 Git、前端包、日志和普通业务表。

### 规则 10：共享后端不代表无限耦合

每个产品有自己的模块、表前缀、API 前缀、权限前缀和前端目录。通用能力才上移到平台模块。

---

## 10. 多产品上线时的特别注意事项

### 10.1 域名、Token 与跨域

- 明确配置允许的前台域名，不要在带凭证请求时使用任意来源 CORS；
- 不同顶级域名不能自然共享浏览器 Token；
- 不通过 URL、日志或埋点传递 Token；
- 网关根据可信域名绑定租户和产品上下文；
- 管理后台和用户前台使用不同权限体系与 API 前缀。

### 10.2 资源和限流

一个热门产品可能拖慢其他产品。至少按 `tenant_id + app_id + user_id + scene_code` 做：

- 请求频率限制；
- 并发任务限制；
- 单用户和单产品配额；
- 模型供应商限流与熔断；
- 队列积压告警。

不要只设置全局限流，否则某个产品会耗尽所有产品额度。

### 10.3 日志、指标和对账

关键日志至少包含：

```text
tenant_id, app_id, user_id, scene_code,
business_request_id, usage_event_id, provider_request_id
```

监控和报表必须能按产品拆分。生产环境至少建立：

- 支付成功但权益未发放告警；
- 待确认用量超时告警；
- 钱包余额与不可变流水对账；
- 订单金额与支付平台账单对账；
- 模型失败率、延迟、Token 和供应商成本报表；
- 负余额、重复业务号和异常退款告警。

### 10.4 运营人员隔离

如果所有产品都是同一团队运营，统一后台最省事。如果不同团队、代理商或客户会登录后台，必须在上线前完成产品级数据权限；否则有权限的运营人员可能看到同一租户内其他产品的数据。

---

## 11. 测试清单

每新增一个产品至少验证：

### 用户和隔离

- 同一手机号在两个产品中对应同一个 `member_user`；
- A 产品无法读取 B 产品业务记录；
- A 租户无法读取 B 租户数据；
- 前端伪造 `userId`、`appId`、`tenant-id` 时被拒绝；
- 产品运营角色看不到无权管理产品的数据。

### 钱包和计费

- 余额充足时预扣、确认和流水正确；
- 余额不足时模型不会被调用；
- 模型超时、异常、用户取消时额度退回；
- 相同幂等键并发调用不会重复扣款；
- 新幂等键会产生新调用；
- 产品独立钱包不会互相消费；
- 共享钱包模式符合商业预期。

### 支付和订单

- 微信/支付宝沙箱或小额真实支付成功；
- 重复支付回调不会重复发放；
- 支付回调先到、前端同步先到两种顺序都正确；
- 双击下单不会影响体验或错误发放；
- 改价后旧订单仍保留原快照；
- 退款按已确认政策执行。

### 故障恢复

- 服务在预扣后重启，待确认事件能被发现和处理；
- 模型供应商超时、限流和返回格式异常有明确结果；
- Redis、MySQL 短暂不可用时不会造成重复扣款；
- 补偿任务重复执行仍然幂等。

---

## 12. 推荐的日常开发纪律

1. 先登记产品、套餐和模型路由，再写业务代码。
2. 新需求先判断是“所有产品通用”还是“某产品特有”。
3. 通用能力进入 `yudao-module-platform`，特有能力进入产品模块。
4. Controller 只做参数、登录态和返回值处理，业务规则放 Service。
5. 所有外部回调、重试任务和扣费操作首先设计幂等键。
6. 代码评审必须检查 `tenant_id`、`app_id`、`user_id` 三层归属。
7. 数据库变更使用版本化迁移，不手工只改生产库。
8. 每次发布运行：

   ```powershell
   .\scripts\verify.ps1
   ```

9. 支付、退款和模型计费改动必须做集成测试，不能只依赖单元测试。
10. 任何需要绕过平台直接改余额的需求都应暂停并重新设计。

---

## 13. 常见问题

### 每个产品可以有自己完全不同的前端吗？

可以。产品用户端可以是 Vue、React、小程序或 App，只要统一调用同一套会员、平台和产品业务 API。统一管理后台仍然是 `admin`。

### 可以共享用户但不共享余额吗？

可以，而且这是默认推荐方式。同一个 `member_user` 在不同 `app_id` 下拥有独立钱包。

### 一个产品可以使用多个模型吗？

可以。按场景配置不同 `scene_code`，每个路由配置主模型和降级模型。具体业务可根据路由执行降级，但每次最终使用的模型和供应商请求号要写回用量事件。

### 每做一个产品要复制整个 AIbase 吗？

通常不要。应在同一个代码库新增产品模块和产品前台。只有合规、客户私有化、独立团队发布或容量隔离确有要求时，才考虑独立部署。

### 多产品能否独立发布？

当前是模块化单体，后端一起构建发布，前端产品可以独立发布。如果后端也必须独立发布，应先把平台边界改成稳定的 HTTP/RPC API，再拆服务。

### 什么时候应该使用不同租户？

不同公司、客户私有数据、独立后台管理员或法律合规要求强隔离时使用不同租户。仅仅是产品名称不同，使用不同 `app_id` 即可。

---

## 14. 新产品的最小交付定义

一个产品达到可上线状态，至少应具备：

- 已登记的稳定 `app_key`；
- 独立产品业务模块和表；
- 登录用户、租户、产品三层隔离；
- 套餐、支付应用和服务端回调；
- 每个收费场景的模型路由；
- `reserve/confirm/cancel` 完整闭环；
- 重复请求和重复回调幂等；
- 预扣后进程崩溃的补偿方案；
- 产品级日志、指标、对账和告警；
- 管理端菜单、接口权限以及必要的数据权限；
- 支付、计费、隔离和故障恢复测试通过。

完成上述内容后，新产品开发的主要工作就会收敛为：**产品业务表、产品业务 API、用户前台和少量特有运营页面**，公共地基不再重复开发。
