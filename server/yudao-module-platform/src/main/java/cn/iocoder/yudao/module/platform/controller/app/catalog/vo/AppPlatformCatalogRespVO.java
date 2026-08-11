package cn.iocoder.yudao.module.platform.controller.app.catalog.vo;

import lombok.Data;
import java.util.List;

@Data
public class AppPlatformCatalogRespVO {
    private Long appId;
    private String appKey;
    private String appName;
    private String unitName;
    private List<AppPlatformPlanRespVO> plans;
}
