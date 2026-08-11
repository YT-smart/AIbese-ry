package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("platform_wallet_account")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformWalletAccountDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long userId;
    /** 0 表示租户共享钱包，其它值表示应用独立钱包。 */
    private Long scopeAppId;
    private Long balance;
    private Long totalGranted;
    private Long totalUsed;
    private Integer version;
}
