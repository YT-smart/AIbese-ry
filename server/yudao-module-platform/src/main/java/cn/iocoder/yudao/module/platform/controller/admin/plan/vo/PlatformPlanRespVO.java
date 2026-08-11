package cn.iocoder.yudao.module.platform.controller.admin.plan.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PlatformPlanRespVO {
    private Long id;
    private Long appId;
    private String appName;
    private String code;
    private String name;
    private String planType;
    private Long unitAmount;
    private Integer price;
    private Integer originalPrice;
    private Integer validDays;
    private List<String> features;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
}
