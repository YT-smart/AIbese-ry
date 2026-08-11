package cn.iocoder.yudao.module.callme.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI 联系人。MVP 中 numberId 与 deviceId 都是一对一唯一绑定。
 */
@TableName("callme_ai_contact")
@Data
@EqualsAndHashCode(callSuper = true)
public class CallmeAiContactDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long appId;
    private Long ownerUserId;
    private Long numberId;
    private Long deviceId;
    private String displayName;
    private String avatarUrl;
    private String description;
    private String speakingStyle;
    private Integer status;
}
