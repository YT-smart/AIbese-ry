package cn.iocoder.yudao.module.platform.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {

    ErrorCode APP_NOT_EXISTS = new ErrorCode(1_013_001_000, "应用不存在");
    ErrorCode APP_DISABLED = new ErrorCode(1_013_001_001, "应用已停用");
    ErrorCode APP_KEY_EXISTS = new ErrorCode(1_013_001_002, "应用标识已存在");
    ErrorCode APP_HAS_DEPENDENCIES = new ErrorCode(1_013_001_003, "应用已有套餐或业务数据，不能删除");
    ErrorCode APP_KEY_IMMUTABLE = new ErrorCode(1_013_001_004, "应用标识创建后不能修改");
    ErrorCode APP_WALLET_SCOPE_IMMUTABLE = new ErrorCode(1_013_001_005, "钱包范围创建后不能修改");
    ErrorCode PLAN_NOT_EXISTS = new ErrorCode(1_013_002_000, "套餐不存在或已下架");
    ErrorCode PLAN_CODE_EXISTS = new ErrorCode(1_013_002_001, "同一应用下套餐编码已存在");
    ErrorCode WALLET_NOT_ENOUGH = new ErrorCode(1_013_003_000, "可用额度不足");
    ErrorCode WALLET_CHANGE_INVALID = new ErrorCode(1_013_003_001, "额度变更值必须大于零");
    ErrorCode WALLET_BALANCE_INVALID = new ErrorCode(1_013_003_002, "额度调整后不能小于零");
    ErrorCode USAGE_NOT_EXISTS = new ErrorCode(1_013_004_000, "用量事件不存在");
    ErrorCode USAGE_STATUS_INVALID = new ErrorCode(1_013_004_001, "用量事件状态不允许当前操作");
    ErrorCode MODEL_ROUTE_NOT_EXISTS = new ErrorCode(1_013_005_000, "模型路由不存在");
    ErrorCode MODEL_ROUTE_EXISTS = new ErrorCode(1_013_005_001, "同一应用下场景编码已存在");
    ErrorCode PAY_APP_NOT_CONFIGURED = new ErrorCode(1_013_006_000, "应用尚未配置支付应用");
    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(1_013_006_001, "平台订单不存在");
    ErrorCode ORDER_PAY_INVALID = new ErrorCode(1_013_006_002, "支付订单校验失败");
}
