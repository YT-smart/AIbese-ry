package cn.iocoder.yudao.module.platform.controller.app.order.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppPlatformOrderCreateReqVO {
    @NotBlank
    private String appKey;
    @NotNull
    private Long planId;
}
