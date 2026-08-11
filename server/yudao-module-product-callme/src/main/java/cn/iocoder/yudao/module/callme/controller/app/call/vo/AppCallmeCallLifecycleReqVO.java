package cn.iocoder.yudao.module.callme.controller.app.call.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "用户 APP - CallMe 通话生命周期请求")
@Data
public class AppCallmeCallLifecycleReqVO {

    @Size(max = 64)
    @Schema(description = "受控结束原因，例如 user_hangup、call_failed")
    private String hangupReason;
}
