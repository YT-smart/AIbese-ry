package cn.iocoder.yudao.module.platform.controller.app.wallet;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.platform.controller.app.wallet.vo.AppPlatformWalletRespVO;
import cn.iocoder.yudao.module.platform.service.PlatformWalletService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@RestController
@RequestMapping("/platform/wallet")
public class AppPlatformWalletController {
    @Resource private PlatformWalletService service;
    @GetMapping("/get")
    public CommonResult<AppPlatformWalletRespVO> get(@RequestParam String appKey) { return success(service.getWallet(appKey, getLoginUserId())); }
}
