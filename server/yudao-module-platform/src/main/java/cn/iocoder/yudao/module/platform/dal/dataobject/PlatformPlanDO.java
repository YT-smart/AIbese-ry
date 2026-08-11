package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("platform_plan")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformPlanDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long appId;
    private String code;
    private String name;
    private String planType;
    private Long unitAmount;
    private Integer price;
    private Integer originalPrice;
    private Integer validDays;
    private String features;
    private Integer sort;
    private Integer status;
}
