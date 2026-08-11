package cn.iocoder.yudao.module.platform.api.billing.dto;

import lombok.Data;

@Data
public class PlatformUsageReserveRespDTO {
    private Long usageEventId;
    private Long balanceAfter;
    private boolean duplicate;
}
