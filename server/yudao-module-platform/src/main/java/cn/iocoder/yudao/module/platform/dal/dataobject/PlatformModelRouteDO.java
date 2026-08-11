package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("platform_model_route")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformModelRouteDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long appId;
    private String sceneCode;
    private Long primaryModelId;
    private String fallbackModelIds;
    private Long unitCost;
    private String systemPrompt;
    private Integer status;
    private String remark;
}
