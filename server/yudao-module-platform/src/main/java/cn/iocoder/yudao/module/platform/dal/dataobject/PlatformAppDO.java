package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("platform_app")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformAppDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String appKey;
    private String name;
    private String payAppKey;
    private Integer walletScope;
    private String unitName;
    private Integer status;
    private String remark;
}
