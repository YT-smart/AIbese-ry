package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("platform_wallet_ledger")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformWalletLedgerDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long accountId;
    private Long userId;
    /** 实际发生业务的应用，即使账户是租户共享钱包也必须记录。 */
    private Long appId;
    private Long changeAmount;
    private Long balanceAfter;
    private String bizType;
    private String bizId;
    private String idempotencyKey;
    private String remark;
}
