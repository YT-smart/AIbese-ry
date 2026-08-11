package cn.iocoder.yudao.module.callme.controller.app.contact;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.callme.controller.app.contact.vo.AppCallmeContactRespVO;
import cn.iocoder.yudao.module.callme.service.CallmeContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - CallMe AI 联系人")
@RestController
@RequestMapping("/callme/contact")
public class AppCallmeContactController {

    @Resource
    private CallmeContactService contactService;

    @GetMapping("/list")
    @Operation(summary = "获得当前用户的 AI 联系人")
    public CommonResult<List<AppCallmeContactRespVO>> getContactList() {
        return success(contactService.getContactList(getLoginUserId()));
    }

    @GetMapping("/get")
    @Operation(summary = "获得当前用户的 CallMe 联系人")
    public CommonResult<AppCallmeContactRespVO> getContact(@RequestParam("id") Long id) {
        return success(contactService.getContact(getLoginUserId(), id));
    }
}
