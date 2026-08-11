package cn.iocoder.yudao.module.platform.controller.admin.app.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Schema(description = "管理后台 - 平台应用新增/修改 Request VO")
@Data
public class PlatformAppSaveReqVO {
    private Long id;
    @NotBlank(message = "应用标识不能为空")
    @Pattern(regexp = "^[a-z][a-z0-9_-]{2,63}$", message = "应用标识只能使用小写字母、数字、中划线和下划线")
    private String appKey;
    @NotBlank(message = "应用名称不能为空")
    @Size(max = 128)
    private String name;
    @Size(max = 64)
    private String payAppKey;
    @NotNull(message = "钱包范围不能为空")
    @Min(1)
    @Max(2)
    private Integer walletScope;
    @NotBlank(message = "计费单位名称不能为空")
    @Size(max = 32)
    private String unitName;
    @NotNull(message = "状态不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
    @Size(max = 500)
    private String remark;
}
