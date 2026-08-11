package cn.iocoder.yudao.module.platform.controller.admin.appuser.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PlatformAppUserRespVO {
    private Long id;
    private Long appId;
    private String appName;
    private Long userId;
    private String nickname;
    private String mobile;
    private String registerChannel;
    private LocalDateTime lastActiveTime;
    private Integer status;
    private LocalDateTime createTime;
}
