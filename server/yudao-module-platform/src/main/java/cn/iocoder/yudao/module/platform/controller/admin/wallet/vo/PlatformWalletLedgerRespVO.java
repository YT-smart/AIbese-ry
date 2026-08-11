package cn.iocoder.yudao.module.platform.controller.admin.wallet.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlatformWalletLedgerRespVO {
    private Long id;
    private Long accountId;
    private Long userId;
    private Long appId;
    private String appName;
    private Long changeAmount;
    private Long balanceAfter;
    private String bizType;
    private String bizId;
    private String idempotencyKey;
    private String remark;
    private LocalDateTime createTime;
}
