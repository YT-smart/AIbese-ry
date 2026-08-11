package cn.iocoder.yudao.module.platform.controller.app.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.platform.controller.app.order.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformOrderService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@RestController
@RequestMapping("/platform/order")
public class AppPlatformOrderController {
    @Resource private PlatformOrderService service;
    @PostMapping("/create")
    public CommonResult<AppPlatformOrderCreateRespVO> create(@Valid @RequestBody AppPlatformOrderCreateReqVO reqVO) {
        return success(service.create(getLoginUserId(), reqVO, getClientIP()));
    }
    @PostMapping("/sync")
    public CommonResult<AppPlatformOrderRespVO> sync(@RequestParam Long orderId) { return success(service.sync(getLoginUserId(), orderId)); }
    @GetMapping("/list")
    public CommonResult<List<AppPlatformOrderRespVO>> list(@RequestParam String appKey) { return success(service.getUserList(getLoginUserId(), appKey)); }
}
