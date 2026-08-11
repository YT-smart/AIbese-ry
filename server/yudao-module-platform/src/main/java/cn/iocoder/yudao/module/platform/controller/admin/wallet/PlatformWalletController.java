package cn.iocoder.yudao.module.platform.controller.admin.wallet;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.platform.controller.admin.wallet.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformWalletService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 钱包与流水")
@RestController
@RequestMapping("/platform/wallet")
public class PlatformWalletController {
    @Resource private PlatformWalletService service;
    @GetMapping("/account-page") @PreAuthorize("@ss.hasPermission('platform:wallet:query')")
    public CommonResult<PageResult<PlatformWalletAccountRespVO>> accountPage(@Valid PlatformWalletAccountPageReqVO reqVO) {
        return success(service.getAccountPage(reqVO));
    }
    @GetMapping("/ledger-page") @PreAuthorize("@ss.hasPermission('platform:wallet:query')")
    public CommonResult<PageResult<PlatformWalletLedgerRespVO>> ledgerPage(@Valid PlatformWalletLedgerPageReqVO reqVO) {
        return success(service.getLedgerPage(reqVO));
    }
    @PutMapping("/adjust") @PreAuthorize("@ss.hasPermission('platform:wallet:adjust')")
    public CommonResult<Boolean> adjust(@Valid @RequestBody PlatformWalletAdjustReqVO reqVO) { service.adjust(reqVO); return success(true); }
}
