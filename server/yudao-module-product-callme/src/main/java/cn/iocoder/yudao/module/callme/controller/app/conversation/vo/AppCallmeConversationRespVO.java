package cn.iocoder.yudao.module.callme.controller.app.conversation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - CallMe 会话摘要")
@Data
public class AppCallmeConversationRespVO {

    @Schema(description = "会话编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
    @Schema(description = "联系人编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long contactId;
    @Schema(description = "联系人显示名称")
    private String contactDisplayName;
    @Schema(description = "联系人头像")
    private String contactAvatarUrl;
    @Schema(description = "联系人 CallMe 号码")
    private String contactNumber;
    @Schema(description = "最近消息编号")
    private Long lastMessageId;
    @Schema(description = "最近消息正文")
    private String lastMessage;
    @Schema(description = "最近消息发送方")
    private String lastMessageSenderType;
    @Schema(description = "最近消息类型")
    private String lastMessageType;
    @Schema(description = "最近消息时间")
    private LocalDateTime lastMessageTime;
    @Schema(description = "最近使用的通信渠道")
    private String lastChannel;
    /** TODO: callme_message currently has no read marker; return a stable zero. */
    @Schema(description = "未读数（当前版本暂未支持已读标记，固定为 0）")
    private Integer unreadCount;
}
