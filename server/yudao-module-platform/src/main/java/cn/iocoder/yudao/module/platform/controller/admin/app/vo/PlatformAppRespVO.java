package cn.iocoder.yudao.module.platform.controller.admin.app.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 平台应用 Response VO")
@Data
public class PlatformAppRespVO {
    private Long id;
    private String appKey;
    private String name;
    private String payAppKey;
    private Integer walletScope;
    private String unitName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
