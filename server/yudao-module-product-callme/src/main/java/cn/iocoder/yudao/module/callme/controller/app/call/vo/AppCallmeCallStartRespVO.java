package cn.iocoder.yudao.module.callme.controller.app.call.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 APP - CallMe 通话启动响应")
@Data
public class AppCallmeCallStartRespVO {

    @Schema(description = "CallMe 通话编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long callId;
    @Schema(description = "LiveKit 房间名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roomName;
    @Schema(description = "LiveKit 访问令牌", requiredMode = Schema.RequiredMode.REQUIRED)
    private String token;
    @Schema(description = "LiveKit 服务地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String livekitUrl;
}
