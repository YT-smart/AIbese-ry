package cn.iocoder.yudao.module.platform.controller.admin.appuser;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.platform.controller.admin.appuser.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformAppService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 产品用户")
@RestController
@RequestMapping("/platform/app-user")
public class PlatformAppUserController {
    @Resource private PlatformAppService service;
    @GetMapping("/page") @PreAuthorize("@ss.hasPermission('platform:app-user:query')")
    public CommonResult<PageResult<PlatformAppUserRespVO>> page(@Valid PlatformAppUserPageReqVO reqVO) { return success(service.getUserPage(reqVO)); }
}
