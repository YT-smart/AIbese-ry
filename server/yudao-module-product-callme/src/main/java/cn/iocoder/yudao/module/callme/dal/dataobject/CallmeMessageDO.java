package cn.iocoder.yudao.module.callme.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** A message in the shared CallMe conversation. */
@TableName("callme_message")
@Data
@EqualsAndHashCode(callSuper = true)
public class CallmeMessageDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long appId;
    private Long conversationId;
    private Long contactId;
    private Long userId;
    private String channel;
    private String senderType;
    private String messageType;
    private String clientMessageId;
    private String content;
    private String metadata;
    private Integer deliveryStatus;
    private LocalDateTime sentAt;
}
