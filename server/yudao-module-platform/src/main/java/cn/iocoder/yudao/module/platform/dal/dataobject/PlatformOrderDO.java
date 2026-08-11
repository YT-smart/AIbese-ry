package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("platform_order")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformOrderDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String orderNo;
    private Long appId;
    private Long userId;
    private Long planId;
    private String planSnapshot;
    private Long payOrderId;
    private Integer payAmount;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDateTime closeTime;
}
