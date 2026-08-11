package cn.iocoder.yudao.module.platform.controller.admin.plan;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.platform.controller.admin.plan.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformPlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 产品套餐")
@RestController
@RequestMapping("/platform/plan")
@Validated
public class PlatformPlanController {
    @Resource private PlatformPlanService service;
    @GetMapping("/page") @PreAuthorize("@ss.hasPermission('platform:plan:query')")
    public CommonResult<PageResult<PlatformPlanRespVO>> page(@Valid PlatformPlanPageReqVO reqVO) { return success(service.getPage(reqVO)); }
    @GetMapping("/get") @PreAuthorize("@ss.hasPermission('platform:plan:query')")
    public CommonResult<PlatformPlanRespVO> get(@RequestParam Long id) { return success(service.get(id)); }
    @PostMapping("/create") @PreAuthorize("@ss.hasPermission('platform:plan:create')")
    public CommonResult<Long> create(@Valid @RequestBody PlatformPlanSaveReqVO reqVO) { return success(service.create(reqVO)); }
    @PutMapping("/update") @PreAuthorize("@ss.hasPermission('platform:plan:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody PlatformPlanSaveReqVO reqVO) { service.update(reqVO); return success(true); }
    @DeleteMapping("/delete") @PreAuthorize("@ss.hasPermission('platform:plan:delete')")
    public CommonResult<Boolean> delete(@RequestParam Long id) { service.delete(id); return success(true); }
}
