package cn.iocoder.yudao.module.callme.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** A shared voice/SMS conversation for one user and one CallMe contact. */
@TableName("callme_conversation")
@Data
@EqualsAndHashCode(callSuper = true)
public class CallmeConversationDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long appId;
    private Long userId;
    private Long contactId;
    private String agentThreadId;
    private String lastChannel;
    private Integer status;
    private LocalDateTime lastMessageTime;
}
