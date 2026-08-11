# AIbase-ry

面向多个 AI 产品的统一后端与管理后台地基，基于 RuoYi-Vue-Pro 精简并新增 `yudao-module-platform`。

它不是一个具体 AI 产品，也不是每做一个产品就复制一套后台。推荐的使用方式是：一套 AIbase 部署管理多个产品；每个新产品只增加自己的业务模块和前台，公共的用户、支付、钱包、模型接入、权限和运营后台继续复用。

## 已经保留与新增的能力

- RuoYi 基础模块：系统、基础设施、会员、支付、AI 模型。
- AIbase 平台模块：应用、套餐、产品用户、钱包与流水、AI 用量、订单、订阅、模型路由。
- 统一管理端：Vue 3、Element Plus，保留中文界面和国内常用的微信/支付宝支付配置。
- 已裁剪：BPM、商城、CRM、ERP、IM、IoT、MES、公众号、报表、WMS 等与通用 AI 地基无关的模块。
- 动态菜单白名单：基础 SQL 即使带有已裁剪模块的菜单，前端也不会加载不存在的页面。

## 核心模型

| 概念 | 含义 | 示例 |
| --- | --- | --- |
| `tenant_id` | 客户、组织或运营主体 | A 公司 |
| `app_id` / `app_key` | 同一主体下的一个 AI 产品 | AI 写作、AI 医疗问答 |
| `member_user` | 多产品共享的用户主账号 | 同一个手机号用户 |
| `platform_app_user` | 用户与产品的归属及状态 | 用户进入过 AI 写作 |
| 钱包范围 | 产品独立或租户共享 | 各产品各自积分 / 全产品通用积分 |

不要把 `tenant_id` 当成产品编号。产品隔离统一使用 `app_id`；租户隔离继续由 RuoYi 的多租户框架负责。

更详细的设计见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

## 目录

```text
AIbase-ry/
├─ admin/                          # 统一运营后台
├─ server/                         # Spring Boot 后端
│  ├─ yudao-module-platform/       # AIbase 公共产品与计费层
│  └─ sql/mysql/aibase-platform.sql
├─ docs/
└─ scripts/verify.ps1
```

## 本地启动

### 1. 环境

- JDK 25
- Maven 3.9+
- MySQL 8.x
- Redis 6+
- Node.js 20.19+
- pnpm 8+

### 2. 初始化数据库

新建 UTF-8 数据库 `aibase_ry`，按以下顺序导入：

1. `server/sql/mysql/ruoyi-vue-pro.sql`
2. `server/sql/mysql/quartz.sql`
3. 你已获得授权的 RuoYi `member`、`pay`、`ai` 模块 SQL
4. `server/sql/mysql/aibase-platform.sql`

RuoYi 的部分业务模块 SQL 受其授权方式约束，官方仓库不会跟源码一起公开。本模板沿用你现有项目中的已授权模块源码，但不会伪造或重新分发这些 SQL；可以把你已有的对应 SQL 放进 `server/sql/mysql/authorized/` 再导入。

本地默认连接 `root/123456`，推荐使用环境变量覆盖：

```powershell
$env:AIBASE_DB_URL='jdbc:mysql://127.0.0.1:3306/aibase_ry?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true'
$env:AIBASE_DB_USERNAME='root'
$env:AIBASE_DB_PASSWORD='你的密码'
$env:AIBASE_REDIS_HOST='127.0.0.1'
```

### 3. 启动后端

```powershell
Set-Location server
mvn.cmd -pl yudao-server -am spring-boot:run
```

后端默认地址：`http://localhost:48080`。

### 4. 启动管理端

```powershell
Set-Location admin
corepack pnpm install --frozen-lockfile
corepack pnpm dev
```

管理端默认地址由 Vite 输出，接口指向 `http://localhost:48080/admin-api`。

## 第一次配置

1. 在“支付管理 → 支付应用”创建支付应用，配置支付渠道。
2. 支付应用的支付结果回调填写：`https://你的后端域名/admin-api/platform/order/update-paid`。
3. 在“AI 产品平台 → 应用管理”创建产品；`app_key` 和钱包范围创建后不可修改。
4. 把该产品的 `pay_app_key` 设为上一步的支付应用标识。
5. 创建套餐和模型路由；产品前台通过 `app_key` 获取目录、钱包和订单。

支付渠道回调到 RuoYi Pay 的公网地址由以下环境变量配置：

```powershell
$env:AIBASE_PAY_ORDER_NOTIFY_URL='https://api.example.com/admin-api/pay/notify/order'
$env:AIBASE_PAY_REFUND_NOTIFY_URL='https://api.example.com/admin-api/pay/notify/refund'
```

## 新产品怎样接入

产品业务代码不要直接更新 `platform_wallet_account`。调用 `PlatformBillingApi` 完成一次 AI 计费：

```java
var reserveReq = new PlatformUsageReserveReqDTO();
reserveReq.setAppKey("ai-writer");
reserveReq.setUserId(userId);
reserveReq.setSceneCode("article-generate");
reserveReq.setIdempotencyKey(requestId);
reserveReq.setCostUnits(1L);
var reserved = platformBillingApi.reserve(reserveReq);
try {
    var result = callModel();
    var confirmReq = new PlatformUsageConfirmReqDTO();
    confirmReq.setUsageEventId(reserved.getUsageEventId());
    confirmReq.setRequestId(result.requestId());
    confirmReq.setInputTokens(result.inputTokens());
    confirmReq.setOutputTokens(result.outputTokens());
    platformBillingApi.confirm(confirmReq);
} catch (Exception ex) {
    platformBillingApi.cancel(reserved.getUsageEventId(), ex.getMessage());
    throw ex;
}
```

`reserve`、`confirm`、`cancel` 都按业务键或状态实现幂等。模型调用失败必须 `cancel`，额度会自动退回并留下两条可审计流水。

完整开发规则和多产品注意事项见 [docs/PRODUCT_DEVELOPMENT_GUIDE.md](docs/PRODUCT_DEVELOPMENT_GUIDE.md)，上线前再逐项检查 [docs/NEW_PRODUCT_CHECKLIST.md](docs/NEW_PRODUCT_CHECKLIST.md)。

## 验证

```powershell
.\scripts\verify.ps1
```

该脚本会编译平台后端及其依赖，并执行前端生产构建。它不代替需要 MySQL、Redis 和支付渠道的集成测试。

## 当前边界

- 已实现购买、支付成功发放额度/订阅；退款后的权益回收需要按你的具体产品政策实现，模板没有做不安全的通用自动扣回。
- 当前形态适合“一套后端和数据库管理多个产品”。如果未来要让各产品独立部署，应把 `yudao-module-platform` 提升为独立平台服务，再通过 HTTP/RPC 接入，而不是复制钱包表。
- 生产环境必须更换数据库、Redis、JWT、加密和支付相关密钥，并关闭或限制 Swagger、Druid 等运维入口。
