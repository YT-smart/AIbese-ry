package cn.iocoder.yudao.module.callme.controller.app.message;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.callme.controller.app.message.vo.AppCallmeMessageRespVO;
import cn.iocoder.yudao.module.callme.controller.app.message.vo.AppCallmeMessageSendReqVO;
import cn.iocoder.yudao.module.callme.service.CallmeMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - CallMe 消息")
@RestController
@RequestMapping("/callme/message")
public class AppCallmeMessageController {

    @Resource
    private CallmeMessageService messageService;

    @GetMapping("/list")
    @Operation(summary = "获得当前用户指定联系人的 CallMe 消息")
    public CommonResult<List<AppCallmeMessageRespVO>> getMessageList(@RequestParam("contactId") Long contactId) {
        return success(messageService.getMessageList(getLoginUserId(), contactId));
    }

    @PostMapping("/send")
    @Operation(summary = "发送 CallMe 短信")
    public CommonResult<AppCallmeMessageRespVO> sendMessage(
            @Valid @RequestBody AppCallmeMessageSendReqVO reqVO) {
        return success(messageService.sendMessage(getLoginUserId(), reqVO));
    }
}
