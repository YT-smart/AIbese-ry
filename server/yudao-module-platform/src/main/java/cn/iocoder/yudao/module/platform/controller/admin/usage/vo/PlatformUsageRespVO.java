package cn.iocoder.yudao.module.platform.controller.admin.usage.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlatformUsageRespVO {
    private Long id;
    private Long userId;
    private Long appId;
    private String appName;
    private String sceneCode;
    private String idempotencyKey;
    private Long costUnits;
    private Integer status;
    private Long aiModelId;
    private String provider;
    private String requestId;
    private Integer inputTokens;
    private Integer outputTokens;
    private String errorMessage;
    private String metadata;
    private LocalDateTime createTime;
}
