package cn.iocoder.yudao.module.platform.controller.admin.usage.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformUsagePageReqVO extends PageParam {
    private Long appId;
    private Long userId;
    private String sceneCode;
    private Integer status;
}
