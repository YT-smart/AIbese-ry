package cn.iocoder.yudao.module.callme.framework.voice;

import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_VOICE_SERVICE_INVALID_RESPONSE;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_VOICE_SERVICE_NOT_CONFIGURED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_VOICE_SERVICE_UNAVAILABLE;

/** Controlled persistence reasons for failures talking to the Voice service. */
public enum CallmeVoiceFailureReason {

    NOT_CONFIGURED(CALL_REASON_VOICE_SERVICE_NOT_CONFIGURED),
    UNAVAILABLE(CALL_REASON_VOICE_SERVICE_UNAVAILABLE),
    INVALID_RESPONSE(CALL_REASON_VOICE_SERVICE_INVALID_RESPONSE);

    private final String code;

    CallmeVoiceFailureReason(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
