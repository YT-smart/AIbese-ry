package cn.iocoder.yudao.module.platform.controller.admin.route.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformModelRoutePageReqVO extends PageParam {
    private Long appId;
    private String sceneCode;
    private Integer status;
}
