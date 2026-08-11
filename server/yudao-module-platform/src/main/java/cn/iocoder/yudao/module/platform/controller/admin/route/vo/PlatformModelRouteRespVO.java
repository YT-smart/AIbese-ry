package cn.iocoder.yudao.module.platform.controller.admin.route.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PlatformModelRouteRespVO {
    private Long id;
    private Long appId;
    private String appName;
    private String sceneCode;
    private Long primaryModelId;
    private List<Long> fallbackModelIds;
    private Long unitCost;
    private String systemPrompt;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
