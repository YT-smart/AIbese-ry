package cn.iocoder.yudao.module.platform.api.billing.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PlatformUsageReserveReqDTO {
    @NotBlank
    private String appKey;
    @NotNull
    private Long userId;
    @NotBlank
    private String sceneCode;
    @NotBlank
    @Size(max = 128)
    private String idempotencyKey;
    @NotNull
    @Positive
    private Long costUnits;
}
