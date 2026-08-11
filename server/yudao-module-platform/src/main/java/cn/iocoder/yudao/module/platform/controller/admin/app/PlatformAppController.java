package cn.iocoder.yudao.module.platform.controller.admin.app;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.platform.controller.admin.app.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformAppService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 平台应用")
@RestController
@RequestMapping("/platform/app")
@Validated
public class PlatformAppController {
    @Resource private PlatformAppService service;
    @GetMapping("/page") @PreAuthorize("@ss.hasPermission('platform:app:query')")
    public CommonResult<PageResult<PlatformAppRespVO>> page(@Valid PlatformAppPageReqVO reqVO) { return success(service.getPage(reqVO)); }
    @GetMapping("/list") @PreAuthorize("@ss.hasPermission('platform:app:query')")
    public CommonResult<List<PlatformAppRespVO>> list() { return success(service.getEnabledList()); }
    @GetMapping("/get") @PreAuthorize("@ss.hasPermission('platform:app:query')")
    public CommonResult<PlatformAppRespVO> get(@RequestParam Long id) { return success(service.get(id)); }
    @PostMapping("/create") @PreAuthorize("@ss.hasPermission('platform:app:create')")
    public CommonResult<Long> create(@Valid @RequestBody PlatformAppSaveReqVO reqVO) { return success(service.create(reqVO)); }
    @PutMapping("/update") @PreAuthorize("@ss.hasPermission('platform:app:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody PlatformAppSaveReqVO reqVO) { service.update(reqVO); return success(true); }
    @DeleteMapping("/delete") @PreAuthorize("@ss.hasPermission('platform:app:delete')")
    public CommonResult<Boolean> delete(@RequestParam Long id) { service.delete(id); return success(true); }
}
