# 新 AI 产品接入清单

详细设计、代码示例和多产品规则见 [AIbase 多产品开发使用手册](PRODUCT_DEVELOPMENT_GUIDE.md)。

## 产品登记

- [ ] 在“应用管理”创建稳定且全小写的 `app_key`，例如 `ai-writer`。
- [ ] 选择钱包范围：默认产品独立；只有明确要通用积分时才选择租户共享。
- [ ] 配置展示单位，例如“次”“积分”“Token 包”。
- [ ] 关联已配置回调地址和渠道的 `pay_app_key`。

## 后端业务模块

- [ ] 新建 `yudao-module-product-<name>`，依赖 `yudao-module-platform`。
- [ ] 在根 `pom.xml` 和 `yudao-server/pom.xml` 注册模块。
- [ ] 产品表同时包含 `tenant_id`；属于某产品的数据还必须包含 `app_id`。
- [ ] 进入产品时调用平台的用户触达逻辑，或通过下单/计费自动建立 `platform_app_user`。
- [ ] 所有 AI 收费场景使用 `PlatformBillingApi.reserve/confirm/cancel`。
- [ ] 为每次用户请求生成可复用的幂等键；HTTP 重试时不更换。
- [ ] 模型异常、超时和业务取消路径都调用 `cancel`。
- [ ] 不在产品模块直接更新平台钱包、流水、订单和订阅表。

## 套餐与模型

- [ ] 创建充值型或订阅型套餐；价格统一以“分”存储。
- [ ] 检查套餐额度、有效天数和权益 JSON 快照。
- [ ] 为每个收费场景创建 `scene_code` 和模型路由。
- [ ] 配置主模型、降级模型、预扣额度和系统提示词。
- [ ] 在灰度环境验证供应商限流、超时和降级路径。

## 前台接入

- [ ] 登录统一使用会员体系，服务端从登录态获取 `userId`，不要信任前端传入用户编号。
- [ ] 使用 `/app-api/platform/catalog/get?appKey=...` 获取产品与套餐。
- [ ] 使用 `/app-api/platform/wallet/get?appKey=...` 获取余额。
- [ ] 使用 `/app-api/platform/order/create` 创建套餐订单。
- [ ] 支付后调用 `/app-api/platform/order/sync` 兜底同步，再刷新钱包和订阅状态。
- [ ] 不把第三方支付成功页面当作最终发放依据。

## 管理端

- [ ] 通用运营能力直接复用现有平台页面。
- [ ] 产品特有页面放在 `admin/src/views/product/<name>/`。
- [ ] API 放在 `admin/src/api/product/<name>/`。
- [ ] 菜单通过 SQL 或系统菜单配置，并使用独立权限前缀 `product:<name>:...`。
- [ ] 如需加入动态路由，扩展 `admin/src/utils/routerHelper.ts` 的页面白名单。

## 上线前

- [ ] 使用生产数据库与 Redis，不使用模板默认密码。
- [ ] 配置 HTTPS 公网支付渠道回调与支付应用业务回调。
- [ ] 核对微信/支付宝商户号、证书、API v3 密钥和应用标识。
- [ ] 对下单、重复回调、重复请求、模型超时、余额不足做集成测试。
- [ ] 定期对账 `platform_wallet_account.balance` 与 `platform_wallet_ledger`。
- [ ] 配置用量、支付回调失败、余额异常和模型错误率告警。
- [ ] 明确退款与已消费权益回收政策后再开放退款入口。
