package cn.iocoder.yudao.module.platform.controller.admin.order.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformOrderPageReqVO extends PageParam {
    private Long appId;
    private Long userId;
    private String orderNo;
    private Integer status;
}
