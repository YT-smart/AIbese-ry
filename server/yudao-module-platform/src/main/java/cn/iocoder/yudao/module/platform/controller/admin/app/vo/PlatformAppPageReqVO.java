package cn.iocoder.yudao.module.platform.controller.admin.app.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 平台应用分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformAppPageReqVO extends PageParam {
    @Schema(description = "应用标识")
    private String appKey;
    @Schema(description = "应用名称")
    private String name;
    @Schema(description = "状态")
    private Integer status;
}
