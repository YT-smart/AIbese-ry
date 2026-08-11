package cn.iocoder.yudao.module.callme.controller.app.call.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - CallMe 通话记录")
@Data
public class AppCallmeCallHistoryRespVO {

    private Long id;
    private Long conversationId;
    private Long contactId;
    private String contactDisplayName;
    private String contactAvatarUrl;
    private String callerNumber;
    private String calleeNumber;
    private String livekitRoomName;
    private Integer status;
    private LocalDateTime startedAt;
    private LocalDateTime connectedAt;
    private LocalDateTime endedAt;
    private Long durationSeconds;
    private String hangupReason;
    private String transcriptSummary;
}
