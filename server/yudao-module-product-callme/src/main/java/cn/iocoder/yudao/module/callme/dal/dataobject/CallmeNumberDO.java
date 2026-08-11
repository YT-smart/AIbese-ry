package cn.iocoder.yudao.module.callme.dal.dataobject;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** CallMe 6 位内部号码。 */
@TableName("callme_number")
@Data
@EqualsAndHashCode(callSuper = true)
public class CallmeNumberDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long appId;
    private String numberCode;
    private Integer numberType;
    private Integer status;
    private Integer assignedOwnerType;
    private Long assignedOwnerId;
}
