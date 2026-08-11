package cn.iocoder.yudao.module.callme.controller.app.contact.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - CallMe AI 联系人响应")
@Data
public class AppCallmeContactRespVO {

    @Schema(description = "联系人编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
    @Schema(description = "显示名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String displayName;
    @Schema(description = "头像地址")
    private String avatarUrl;
    @Schema(description = "简介")
    private String description;
    @Schema(description = "6 位 CallMe 号码", example = "900001")
    private String number;
    @Schema(description = "唯一绑定设备编号")
    private Long deviceId;
    @Schema(description = "设备名称")
    private String deviceName;
    @Schema(description = "Agent 类型", example = "Codex")
    private String agentType;
    @Schema(description = "设备状态：0 离线，1 在线")
    private Integer deviceStatus;
    @Schema(description = "最近心跳时间")
    private LocalDateTime lastHeartbeatTime;
}
