package cn.iocoder.yudao.module.platform.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.*;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayOrderNotifyReqDTO;
import cn.iocoder.yudao.module.platform.controller.admin.order.vo.*;
import cn.iocoder.yudao.module.platform.service.PlatformOrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 套餐订单")
@RestController
@RequestMapping("/platform/order")
public class PlatformOrderController {
    @Resource private PlatformOrderService service;
    @GetMapping("/page") @PreAuthorize("@ss.hasPermission('platform:order:query')")
    public CommonResult<PageResult<PlatformOrderRespVO>> page(@Valid PlatformOrderPageReqVO reqVO) { return success(service.getPage(reqVO)); }
    @PostMapping("/update-paid") @PermitAll
    public CommonResult<Boolean> updatePaid(@Valid @RequestBody PayOrderNotifyReqDTO reqDTO) {
        service.fulfill(Long.valueOf(reqDTO.getMerchantOrderId()), reqDTO.getPayOrderId()); return success(true);
    }
}
