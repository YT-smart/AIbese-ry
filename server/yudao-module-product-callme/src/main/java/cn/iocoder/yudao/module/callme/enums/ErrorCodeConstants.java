package cn.iocoder.yudao.module.callme.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * CallMe APP API error codes.
 *
 * <p>The same contact-not-found error is deliberately used for a missing or
 * foreign contact. This prevents callers from probing another user's contact
 * identifiers.</p>
 */
public interface ErrorCodeConstants {

    ErrorCode CONTACT_NOT_EXISTS = new ErrorCode(1_014_001_000, "CallMe 联系人不存在");
    ErrorCode CONTACT_DISABLED = new ErrorCode(1_014_001_001, "CallMe 联系人已停用");
    ErrorCode CONVERSATION_NOT_EXISTS = new ErrorCode(1_014_002_000, "CallMe 会话不存在");
    ErrorCode MESSAGE_NOT_EXISTS = new ErrorCode(1_014_003_000, "CallMe 消息不存在");
    ErrorCode MESSAGE_REQUEST_INVALID = new ErrorCode(1_014_003_001, "CallMe 消息参数不合法");
    ErrorCode CLIENT_MESSAGE_ID_REUSED = new ErrorCode(1_014_003_002, "客户端消息编号已用于其他联系人");
    ErrorCode CALL_NOT_EXISTS = new ErrorCode(1_014_004_000, "CallMe 通话不存在");
    ErrorCode CALL_STATUS_INVALID = new ErrorCode(1_014_004_001, "CallMe 通话状态不允许此操作");
    ErrorCode CALL_REASON_INVALID = new ErrorCode(1_014_004_002, "CallMe 通话结束原因不合法");
    ErrorCode CALL_START_FAILED = new ErrorCode(1_014_004_003, "CallMe 语音服务暂不可用");
}
