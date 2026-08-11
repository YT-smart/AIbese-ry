package cn.iocoder.yudao.module.callme.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** Call history record. Audio itself is intentionally not stored here. */
@TableName("callme_call")
@Data
@EqualsAndHashCode(callSuper = true)
public class CallmeCallDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long appId;
    private Long conversationId;
    private Long userId;
    private Long contactId;
    private String callerNumber;
    private String calleeNumber;
    private String livekitRoomName;
    private Integer status;
    private LocalDateTime startedAt;
    private LocalDateTime connectedAt;
    private LocalDateTime endedAt;
    private String hangupReason;
    private String transcriptSummary;
}
