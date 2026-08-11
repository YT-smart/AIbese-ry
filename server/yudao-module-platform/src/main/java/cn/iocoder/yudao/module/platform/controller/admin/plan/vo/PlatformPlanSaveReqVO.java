package cn.iocoder.yudao.module.platform.controller.admin.plan.vo;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class PlatformPlanSaveReqVO {
    private Long id;
    @NotNull(message = "应用不能为空")
    private Long appId;
    @NotBlank(message = "套餐编码不能为空")
    @Pattern(regexp = "^[A-Z0-9_-]{2,64}$", message = "套餐编码只能使用大写字母、数字、中划线和下划线")
    private String code;
    @NotBlank(message = "套餐名称不能为空")
    @Size(max = 128)
    private String name;
    @NotBlank(message = "套餐类型不能为空")
    @Pattern(regexp = "^(topup|subscription)$", message = "套餐类型必须是 topup 或 subscription")
    private String planType;
    @NotNull(message = "赠送额度不能为空")
    @PositiveOrZero
    private Long unitAmount;
    @NotNull(message = "售价不能为空")
    @PositiveOrZero
    private Integer price;
    @PositiveOrZero
    private Integer originalPrice;
    @PositiveOrZero
    private Integer validDays;
    private List<String> features;
    @NotNull
    private Integer sort;
    @NotNull
    @Min(0)
    @Max(1)
    private Integer status;
}
