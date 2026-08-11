package cn.iocoder.yudao.module.platform.api.billing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

@Data
public class PlatformUsageConfirmReqDTO {
    @NotNull
    private Long usageEventId;
    private Long aiModelId;
    private String provider;
    private String requestId;
    private Integer inputTokens;
    private Integer outputTokens;
    private Map<String, Object> metadata;
}
