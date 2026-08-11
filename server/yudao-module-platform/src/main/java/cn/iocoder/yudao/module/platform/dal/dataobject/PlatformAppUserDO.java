package cn.iocoder.yudao.module.platform.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("platform_app_user")
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformAppUserDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long appId;
    private Long userId;
    private String registerChannel;
    private LocalDateTime lastActiveTime;
    private Integer status;
}
