package cn.iocoder.yudao.module.platform.controller.app.order.vo;

import lombok.Data;

@Data
public class AppPlatformOrderCreateRespVO {
    private Long orderId;
    private String orderNo;
    private Long payOrderId;
    private Integer payAmount;
}
