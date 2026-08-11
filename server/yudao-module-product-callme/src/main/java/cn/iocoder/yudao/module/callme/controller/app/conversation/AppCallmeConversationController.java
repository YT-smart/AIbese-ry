package cn.iocoder.yudao.module.callme.controller.app.conversation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.callme.controller.app.conversation.vo.AppCallmeConversationRespVO;
import cn.iocoder.yudao.module.callme.service.CallmeConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - CallMe 会话")
@RestController
@RequestMapping("/callme/conversation")
public class AppCallmeConversationController {

    @Resource
    private CallmeConversationService conversationService;

    @GetMapping("/list")
    @Operation(summary = "获得当前用户的 CallMe 会话列表")
    public CommonResult<List<AppCallmeConversationRespVO>> getConversationList() {
        return success(conversationService.getConversationList(getLoginUserId()));
    }
}
