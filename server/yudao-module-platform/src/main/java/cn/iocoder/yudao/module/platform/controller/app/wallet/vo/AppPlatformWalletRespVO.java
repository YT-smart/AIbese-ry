package cn.iocoder.yudao.module.platform.controller.app.wallet.vo;

import lombok.Data;

@Data
public class AppPlatformWalletRespVO {
    private Long balance;
    private String unitName;
    private boolean tenantShared;
}
