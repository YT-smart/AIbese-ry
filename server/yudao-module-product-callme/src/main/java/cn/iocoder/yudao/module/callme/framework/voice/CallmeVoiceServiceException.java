package cn.iocoder.yudao.module.callme.framework.voice;

/** Internal exception carrying only a controlled failure category. */
public class CallmeVoiceServiceException extends RuntimeException {

    private final CallmeVoiceFailureReason reason;

    public CallmeVoiceServiceException(CallmeVoiceFailureReason reason) {
        super("CallMe Voice service request failed");
        this.reason = reason;
    }

    public CallmeVoiceFailureReason getReason() {
        return reason;
    }
}
