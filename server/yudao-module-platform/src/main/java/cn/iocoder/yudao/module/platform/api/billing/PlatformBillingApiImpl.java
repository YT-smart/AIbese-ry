package cn.iocoder.yudao.module.platform.api.billing;

import cn.iocoder.yudao.module.platform.api.billing.dto.*;
import cn.iocoder.yudao.module.platform.service.PlatformUsageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class PlatformBillingApiImpl implements PlatformBillingApi {
    @Resource private PlatformUsageService usageService;
    @Override public PlatformUsageReserveRespDTO reserve(PlatformUsageReserveReqDTO reqDTO) { return usageService.reserve(reqDTO); }
    @Override public void confirm(PlatformUsageConfirmReqDTO reqDTO) { usageService.confirm(reqDTO); }
    @Override public void cancel(Long usageEventId, String reason) { usageService.cancel(usageEventId, reason); }
}
