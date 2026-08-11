package cn.iocoder.yudao.module.callme.controller.app.call;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallHistoryRespVO;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallLifecycleReqVO;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallStartReqVO;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallStartRespVO;
import cn.iocoder.yudao.module.callme.service.CallmeCallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - CallMe 通话")
@RestController
@RequestMapping("/callme/call")
public class AppCallmeCallController {

    @Resource
    private CallmeCallService callService;

    @PostMapping("/start")
    @Operation(summary = "鍒涘缓 CallMe 璇煶閫氳瘽")
    public CommonResult<AppCallmeCallStartRespVO> start(
            @Valid @RequestBody AppCallmeCallStartReqVO reqVO) {
        return success(callService.startCall(getLoginUserId(), reqVO.getContactId()));
    }

    @PostMapping("/{id}/connected")
    @Operation(summary = "鏍囪 CallMe 閫氳瘽宸茶繛鎺?")
    public CommonResult<AppCallmeCallHistoryRespVO> connected(@PathVariable("id") Long id) {
        return success(callService.connectCall(getLoginUserId(), id));
    }

    @PostMapping("/{id}/end")
    @Operation(summary = "缁撴潫 CallMe 閫氳瘽")
    public CommonResult<AppCallmeCallHistoryRespVO> end(
            @PathVariable("id") Long id,
            @Valid @RequestBody(required = false) AppCallmeCallLifecycleReqVO reqVO) {
        return success(callService.endCall(getLoginUserId(), id,
                reqVO == null ? null : reqVO.getHangupReason()));
    }

    @PostMapping("/{id}/fail")
    @Operation(summary = "鏍囪 CallMe 閫氳瘽澶辫触")
    public CommonResult<AppCallmeCallHistoryRespVO> fail(
            @PathVariable("id") Long id,
            @Valid @RequestBody(required = false) AppCallmeCallLifecycleReqVO reqVO) {
        return success(callService.failCall(getLoginUserId(), id,
                reqVO == null ? null : reqVO.getHangupReason()));
    }

    @GetMapping("/history")
    @Operation(summary = "获得当前用户的 CallMe 通话记录")
    public CommonResult<List<AppCallmeCallHistoryRespVO>> getHistory() {
        return success(callService.getCallHistory(getLoginUserId()));
    }
}
