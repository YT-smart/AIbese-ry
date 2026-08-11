package cn.iocoder.yudao.module.platform.controller.app.catalog;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.platform.controller.app.catalog.vo.AppPlatformCatalogRespVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformAppDO;
import cn.iocoder.yudao.module.platform.service.*;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@RequestMapping("/platform/catalog")
public class AppPlatformCatalogController {
    @Resource private PlatformAppService appService;
    @Resource private PlatformPlanService planService;
    @GetMapping("/get") @PermitAll
    public CommonResult<AppPlatformCatalogRespVO> get(@RequestParam String appKey) {
        PlatformAppDO app = appService.getEnabledByKey(appKey);
        AppPlatformCatalogRespVO resp = new AppPlatformCatalogRespVO();
        resp.setAppId(app.getId()); resp.setAppKey(app.getAppKey()); resp.setAppName(app.getName());
        resp.setUnitName(app.getUnitName()); resp.setPlans(planService.getEnabledList(app.getId())); return success(resp);
    }
}
