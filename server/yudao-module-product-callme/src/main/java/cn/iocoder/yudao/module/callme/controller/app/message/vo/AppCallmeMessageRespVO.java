package cn.iocoder.yudao.module.callme.controller.app.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - CallMe 消息")
@Data
public class AppCallmeMessageRespVO {

    private Long id;
    private Long conversationId;
    private Long contactId;
    private String channel;
    private String senderType;
    private String messageType;
    private String clientMessageId;
    private String content;
    /** JSON metadata is kept as JSON text so callers do not lose unknown fields. */
    private String metadata;
    private Integer deliveryStatus;
    private LocalDateTime sentAt;
}
