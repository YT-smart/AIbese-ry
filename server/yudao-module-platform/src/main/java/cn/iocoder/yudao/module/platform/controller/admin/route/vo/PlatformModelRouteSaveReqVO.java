package cn.iocoder.yudao.module.platform.controller.admin.route.vo;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class PlatformModelRouteSaveReqVO {
    private Long id;
    @NotNull
    private Long appId;
    @NotBlank
    @Pattern(regexp = "^[a-z][a-z0-9_.-]{1,63}$", message = "场景编码格式不正确")
    private String sceneCode;
    @NotNull
    private Long primaryModelId;
    private List<Long> fallbackModelIds;
    @NotNull
    @PositiveOrZero
    private Long unitCost;
    @Size(max = 10000)
    private String systemPrompt;
    @NotNull
    @Min(0)
    @Max(1)
    private Integer status;
    @Size(max = 500)
    private String remark;
}
