package cn.iocoder.yudao.module.platform.controller.app.catalog.vo;

import lombok.Data;
import java.util.List;

@Data
public class AppPlatformPlanRespVO {
    private Long id;
    private String code;
    private String name;
    private String planType;
    private Long unitAmount;
    private Integer price;
    private Integer originalPrice;
    private Integer validDays;
    private List<String> features;
}
