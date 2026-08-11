package cn.iocoder.yudao.module.platform.api.billing;

import cn.iocoder.yudao.module.platform.api.billing.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** 产品业务模块统一通过该接口计费，不允许直接更新 platform_wallet_account。 */
public interface PlatformBillingApi {
    PlatformUsageReserveRespDTO reserve(@Valid PlatformUsageReserveReqDTO reqDTO);
    void confirm(@Valid PlatformUsageConfirmReqDTO reqDTO);
    void cancel(@NotNull Long usageEventId, String reason);
}
