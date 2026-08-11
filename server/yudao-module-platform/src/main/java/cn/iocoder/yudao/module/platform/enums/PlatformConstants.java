package cn.iocoder.yudao.module.platform.enums;

public interface PlatformConstants {

    int ENABLED = 0;
    int DISABLED = 1;

    int WALLET_SCOPE_APP = 1;
    int WALLET_SCOPE_TENANT = 2;
    long TENANT_SHARED_SCOPE_APP_ID = 0L;

    int ORDER_WAITING = 0;
    int ORDER_PAID = 10;
    int ORDER_CLOSED = 20;
    int ORDER_REFUNDED = 30;

    int USAGE_PENDING = 0;
    int USAGE_CONFIRMED = 10;
    int USAGE_CANCELLED = 20;

    int SUBSCRIPTION_ACTIVE = 0;
    int SUBSCRIPTION_EXPIRED = 10;
    int SUBSCRIPTION_CANCELLED = 20;
}
