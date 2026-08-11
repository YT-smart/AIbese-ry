package cn.iocoder.yudao.module.callme.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** 运行 Agent 的唯一设备终端。 */
@TableName("callme_device")
@Data
@EqualsAndHashCode(callSuper = true)
public class CallmeDeviceDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long appId;
    private Long ownerUserId;
    private String name;
    private String deviceType;
    private String agentType;
    private Integer status;
    private LocalDateTime lastHeartbeatTime;
    private Integer credentialVersion;
}
