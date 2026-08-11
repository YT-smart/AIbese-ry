package cn.iocoder.yudao.module.callme.controller.app.call.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 APP - CallMe 发起通话请求")
@Data
public class AppCallmeCallStartReqVO {

    @NotNull
    @Schema(description = "AI 联系人编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long contactId;
}
