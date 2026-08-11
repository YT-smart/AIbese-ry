package cn.iocoder.yudao.module.platform.controller.admin.wallet.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformWalletAccountPageReqVO extends PageParam {
    private Long appId;
    private Long userId;
}
