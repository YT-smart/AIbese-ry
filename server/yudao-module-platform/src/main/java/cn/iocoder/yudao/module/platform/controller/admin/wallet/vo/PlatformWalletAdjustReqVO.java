package cn.iocoder.yudao.module.platform.controller.admin.wallet.vo;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PlatformWalletAdjustReqVO {
    @NotNull
    private Long appId;
    @NotNull
    private Long userId;
    @NotNull
    private Long changeAmount;
    @NotBlank
    @Size(max = 200)
    private String remark;
}
