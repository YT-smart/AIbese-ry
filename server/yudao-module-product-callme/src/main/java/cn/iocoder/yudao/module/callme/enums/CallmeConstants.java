package cn.iocoder.yudao.module.callme.enums;

/**
 * CallMe 第一版稳定约束。
 */
public final class CallmeConstants {

    public static final String APP_KEY = "callme";

    public static final int NUMBER_LENGTH = 6;
    public static final int NUMBER_MIN = 100_000;
    public static final int NUMBER_MAX = 999_999;

    public static final String CHANNEL_VOICE = "voice";
    public static final String CHANNEL_SMS = "sms";
    public static final String CHANNEL_SYSTEM = "system";

    public static final String SENDER_USER = "user";
    public static final String SENDER_AGENT = "agent";
    public static final String SENDER_SYSTEM = "system";

    public static final String MESSAGE_TYPE_TEXT = "text";

    /** Message has been accepted locally and is awaiting device delivery. */
    public static final int DELIVERY_PENDING = 0;

    public static final int STATUS_ENABLED = 0;
    public static final int STATUS_DISABLED = 1;

    public static final int NUMBER_TYPE_USER = 1;
    public static final int NUMBER_TYPE_CONTACT = 2;
    public static final int NUMBER_OWNER_USER = 1;
    public static final int NUMBER_OWNER_CONTACT = 2;

    /** Call lifecycle values persisted by the callme_call.status column. */
    public static final int CALL_STATUS_DIALING = 0;
    public static final int CALL_STATUS_RINGING = 10;
    public static final int CALL_STATUS_CONNECTED = 20;
    public static final int CALL_STATUS_ENDED = 30;
    public static final int CALL_STATUS_FAILED = 40;

    public static final String CALL_REASON_USER_HANGUP = "user_hangup";
    public static final String CALL_REASON_CALL_FAILED = "call_failed";
    public static final String CALL_REASON_TIMEOUT = "timeout";
    public static final String CALL_REASON_REMOTE_HANGUP = "remote_hangup";
    public static final String CALL_REASON_VOICE_SERVICE_UNAVAILABLE = "voice_service_unavailable";
    public static final String CALL_REASON_VOICE_SERVICE_NOT_CONFIGURED = "voice_service_not_configured";
    public static final String CALL_REASON_VOICE_SERVICE_INVALID_RESPONSE = "voice_service_invalid_response";

    private CallmeConstants() {
    }
}
