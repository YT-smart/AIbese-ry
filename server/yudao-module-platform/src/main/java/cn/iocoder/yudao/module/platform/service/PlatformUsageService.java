package cn.iocoder.yudao.module.platform.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.platform.api.billing.dto.*;
import cn.iocoder.yudao.module.platform.controller.admin.usage.vo.*;
import cn.iocoder.yudao.module.platform.dal.dataobject.*;
import cn.iocoder.yudao.module.platform.dal.mysql.PlatformUsageEventMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.platform.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.platform.enums.PlatformConstants.*;

@Service
public class PlatformUsageService {
    @Resource private PlatformUsageEventMapper usageMapper;
    @Resource private PlatformAppService appService;
    @Resource private PlatformWalletService walletService;

    @Transactional(rollbackFor = Exception.class)
    public PlatformUsageReserveRespDTO reserve(PlatformUsageReserveReqDTO reqDTO) {
        PlatformAppDO app = appService.getEnabledByKey(reqDTO.getAppKey());
        PlatformUsageEventDO existing = usageMapper.selectByAppIdAndUserIdAndKey(
                app.getId(), reqDTO.getUserId(), reqDTO.getIdempotencyKey());
        if (existing != null) {
            PlatformUsageReserveRespDTO resp = new PlatformUsageReserveRespDTO();
            resp.setUsageEventId(existing.getId());
            PlatformWalletAccountDO account = walletService.getOrCreate(app, reqDTO.getUserId());
            resp.setBalanceAfter(account.getBalance()); resp.setDuplicate(true); return resp;
        }

        appService.touchUser(app.getId(), reqDTO.getUserId(), "api");
        PlatformWalletAccountDO account = walletService.debit(app, reqDTO.getUserId(), reqDTO.getCostUnits(),
                "usage_reserve", reqDTO.getIdempotencyKey(),
                "usage:" + app.getId() + ":" + reqDTO.getUserId() + ":" + reqDTO.getIdempotencyKey() + ":reserve",
                "AI 用量预扣：" + reqDTO.getSceneCode());
        // debit 会用账户行锁串行化同一业务键。拿到锁后再查一次，可让真正并发的重试
        // 直接返回首个请求已创建的事件，而不是在唯一索引处抛 DuplicateKeyException。
        existing = usageMapper.selectByAppIdAndUserIdAndKey(
                app.getId(), reqDTO.getUserId(), reqDTO.getIdempotencyKey());
        if (existing != null) {
            PlatformUsageReserveRespDTO resp = new PlatformUsageReserveRespDTO();
            resp.setUsageEventId(existing.getId());
            resp.setBalanceAfter(account.getBalance());
            resp.setDuplicate(true);
            return resp;
        }
        PlatformUsageEventDO event = new PlatformUsageEventDO();
        event.setUserId(reqDTO.getUserId()); event.setAppId(app.getId()); event.setAccountId(account.getId());
        event.setSceneCode(reqDTO.getSceneCode()); event.setIdempotencyKey(reqDTO.getIdempotencyKey());
        event.setCostUnits(reqDTO.getCostUnits()); event.setStatus(USAGE_PENDING); usageMapper.insert(event);

        PlatformUsageReserveRespDTO resp = new PlatformUsageReserveRespDTO();
        resp.setUsageEventId(event.getId()); resp.setBalanceAfter(account.getBalance()); resp.setDuplicate(false); return resp;
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(PlatformUsageConfirmReqDTO reqDTO) {
        PlatformUsageEventDO event = usageMapper.selectForUpdate(reqDTO.getUsageEventId());
        if (event == null) throw exception(USAGE_NOT_EXISTS);
        if (Objects.equals(event.getStatus(), USAGE_CONFIRMED)) return;
        if (!Objects.equals(event.getStatus(), USAGE_PENDING)) throw exception(USAGE_STATUS_INVALID);
        event.setStatus(USAGE_CONFIRMED); event.setAiModelId(reqDTO.getAiModelId()); event.setProvider(reqDTO.getProvider());
        event.setRequestId(reqDTO.getRequestId()); event.setInputTokens(reqDTO.getInputTokens());
        event.setOutputTokens(reqDTO.getOutputTokens()); event.setMetadata(JsonUtils.toJsonString(reqDTO.getMetadata()));
        usageMapper.updateById(event);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long usageEventId, String reason) {
        PlatformUsageEventDO event = usageMapper.selectForUpdate(usageEventId);
        if (event == null) throw exception(USAGE_NOT_EXISTS);
        if (Objects.equals(event.getStatus(), USAGE_CANCELLED)) return;
        if (!Objects.equals(event.getStatus(), USAGE_PENDING)) throw exception(USAGE_STATUS_INVALID);
        PlatformAppDO app = appService.validateApp(event.getAppId());
        walletService.credit(app, event.getUserId(), event.getCostUnits(), "usage_refund", String.valueOf(event.getId()),
                "usage:" + event.getId() + ":refund", reason == null ? "AI 调用失败退回" : reason);
        event.setStatus(USAGE_CANCELLED); event.setErrorMessage(reason); usageMapper.updateById(event);
    }

    public PageResult<PlatformUsageRespVO> getPage(PlatformUsagePageReqVO reqVO) {
        PageResult<PlatformUsageEventDO> page = usageMapper.selectPage(reqVO);
        Map<Long, String> names = appService.getAppNameMap(page.getList().stream().map(PlatformUsageEventDO::getAppId).toList());
        List<PlatformUsageRespVO> list = page.getList().stream().map(item -> {
            PlatformUsageRespVO resp = new PlatformUsageRespVO();
            resp.setId(item.getId()); resp.setUserId(item.getUserId()); resp.setAppId(item.getAppId());
            resp.setAppName(names.get(item.getAppId())); resp.setSceneCode(item.getSceneCode());
            resp.setIdempotencyKey(item.getIdempotencyKey()); resp.setCostUnits(item.getCostUnits()); resp.setStatus(item.getStatus());
            resp.setAiModelId(item.getAiModelId()); resp.setProvider(item.getProvider()); resp.setRequestId(item.getRequestId());
            resp.setInputTokens(item.getInputTokens()); resp.setOutputTokens(item.getOutputTokens());
            resp.setErrorMessage(item.getErrorMessage()); resp.setMetadata(item.getMetadata()); resp.setCreateTime(item.getCreateTime()); return resp;
        }).toList();
        return new PageResult<>(list, page.getTotal());
    }
}
