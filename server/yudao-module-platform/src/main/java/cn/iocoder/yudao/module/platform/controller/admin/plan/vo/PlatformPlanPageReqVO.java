package cn.iocoder.yudao.module.platform.controller.admin.plan.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 套餐分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformPlanPageReqVO extends PageParam {
    private Long appId;
    private String code;
    private String name;
    private Integer status;
}
