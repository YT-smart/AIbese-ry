package cn.iocoder.yudao.module.platform.controller.admin.route;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.platform.controller.admin.route.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformModelRouteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 模型路由")
@RestController
@RequestMapping("/platform/model-route")
@Validated
public class PlatformModelRouteController {
    @Resource private PlatformModelRouteService service;
    @GetMapping("/page") @PreAuthorize("@ss.hasPermission('platform:model-route:query')")
    public CommonResult<PageResult<PlatformModelRouteRespVO>> page(@Valid PlatformModelRoutePageReqVO reqVO) { return success(service.getPage(reqVO)); }
    @GetMapping("/get") @PreAuthorize("@ss.hasPermission('platform:model-route:query')")
    public CommonResult<PlatformModelRouteRespVO> get(@RequestParam Long id) { return success(service.get(id)); }
    @PostMapping("/create") @PreAuthorize("@ss.hasPermission('platform:model-route:create')")
    public CommonResult<Long> create(@Valid @RequestBody PlatformModelRouteSaveReqVO reqVO) { return success(service.create(reqVO)); }
    @PutMapping("/update") @PreAuthorize("@ss.hasPermission('platform:model-route:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody PlatformModelRouteSaveReqVO reqVO) { service.update(reqVO); return success(true); }
    @DeleteMapping("/delete") @PreAuthorize("@ss.hasPermission('platform:model-route:delete')")
    public CommonResult<Boolean> delete(@RequestParam Long id) { service.delete(id); return success(true); }
}
