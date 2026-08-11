package cn.iocoder.yudao.module.platform.controller.admin.appuser.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformAppUserPageReqVO extends PageParam {
    private Long appId;
    private Long userId;
    private Integer status;
}
