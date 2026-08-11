package cn.iocoder.yudao.module.platform.controller.admin.usage;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.platform.controller.admin.usage.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformUsageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 用量事件")
@RestController
@RequestMapping("/platform/usage")
public class PlatformUsageController {
    @Resource private PlatformUsageService service;
    @GetMapping("/page") @PreAuthorize("@ss.hasPermission('platform:usage:query')")
    public CommonResult<PageResult<PlatformUsageRespVO>> page(@Valid PlatformUsagePageReqVO reqVO) { return success(service.getPage(reqVO)); }
}
