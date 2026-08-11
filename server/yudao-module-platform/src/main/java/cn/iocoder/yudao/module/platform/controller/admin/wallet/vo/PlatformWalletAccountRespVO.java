package cn.iocoder.yudao.module.platform.controller.admin.wallet.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlatformWalletAccountRespVO {
    private Long id;
    private Long userId;
    private String nickname;
    private String mobile;
    private Long scopeAppId;
    private String scopeName;
    private Long balance;
    private Long totalGranted;
    private Long totalUsed;
    private LocalDateTime createTime;
}
