package cn.iocoder.yudao.module.platform.controller.app.order.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppPlatformOrderRespVO {
    private Long id;
    private String orderNo;
    private String planName;
    private Long payOrderId;
    private Integer payAmount;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
}
