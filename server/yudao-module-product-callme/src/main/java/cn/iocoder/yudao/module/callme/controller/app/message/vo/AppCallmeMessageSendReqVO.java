package cn.iocoder.yudao.module.callme.controller.app.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "用户 APP - CallMe 发送短信请求")
@Data
public class AppCallmeMessageSendReqVO {

    @NotNull
    @Schema(description = "联系人编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long contactId;

    @NotBlank
    @Size(max = 128)
    @Schema(description = "客户端幂等编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String clientMessageId;

    @NotBlank
    @Schema(description = "通信渠道，目前固定为 sms", example = "sms", requiredMode = Schema.RequiredMode.REQUIRED)
    private String channel;

    @NotBlank
    @Schema(description = "消息类型，目前固定为 text", example = "text", requiredMode = Schema.RequiredMode.REQUIRED)
    private String messageType;

    @NotBlank
    @Size(max = 10000)
    @Schema(description = "消息正文", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;
}
