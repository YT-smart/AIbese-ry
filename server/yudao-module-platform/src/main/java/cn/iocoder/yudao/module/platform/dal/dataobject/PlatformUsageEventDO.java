package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("platform_usage_event")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformUsageEventDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long userId;
    private Long appId;
    private Long accountId;
    private String sceneCode;
    private String idempotencyKey;
    private Long costUnits;
    private Integer status;
    private Long aiModelId;
    private String provider;
    private String requestId;
    private Integer inputTokens;
    private Integer outputTokens;
    private String errorMessage;
    private String metadata;
}
