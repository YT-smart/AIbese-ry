/**
 * 多 AI 产品共享的平台核心模块。
 *
 * <p>tenantId 表示客户/组织隔离，appId 表示同一租户下的产品隔离。业务模块应依赖本模块提供的
 * Billing API，不要直接修改钱包余额。</p>
 */
package cn.iocoder.yudao.module.platform;
