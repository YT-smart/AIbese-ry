package cn.iocoder.yudao.module.platform.controller.admin.order.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlatformOrderRespVO {
    private Long id;
    private String orderNo;
    private Long appId;
    private String appName;
    private Long userId;
    private Long planId;
    private String planName;
    private Long payOrderId;
    private Integer payAmount;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
}
