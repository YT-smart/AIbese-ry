package cn.iocoder.yudao.module.platform.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.platform.controller.admin.plan.vo.*;
import cn.iocoder.yudao.module.platform.controller.app.catalog.vo.AppPlatformPlanRespVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.*;
import cn.iocoder.yudao.module.platform.dal.mysql.PlatformPlanMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.platform.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.platform.enums.PlatformConstants.ENABLED;

@Service
@Validated
public class PlatformPlanService {
    @Resource private PlatformPlanMapper planMapper;
    @Resource private PlatformAppService appService;

    public PageResult<PlatformPlanRespVO> getPage(PlatformPlanPageReqVO reqVO) {
        PageResult<PlatformPlanDO> page = planMapper.selectPage(reqVO);
        Map<Long, String> names = appService.getAppNameMap(page.getList().stream().map(PlatformPlanDO::getAppId).toList());
        return new PageResult<>(page.getList().stream().map(item -> toResp(item, names.get(item.getAppId()))).toList(), page.getTotal());
    }

    public PlatformPlanRespVO get(Long id) {
        PlatformPlanDO plan = validatePlan(id);
        return toResp(plan, appService.validateApp(plan.getAppId()).getName());
    }

    public PlatformPlanDO validatePlan(Long id) {
        PlatformPlanDO plan = planMapper.selectById(id);
        if (plan == null) throw exception(PLAN_NOT_EXISTS);
        return plan;
    }

    public PlatformPlanDO validateEnabledPlan(Long id, Long appId) {
        PlatformPlanDO plan = validatePlan(id);
        if (!Objects.equals(plan.getAppId(), appId) || !Objects.equals(plan.getStatus(), ENABLED)) {
            throw exception(PLAN_NOT_EXISTS);
        }
        return plan;
    }

    public List<AppPlatformPlanRespVO> getEnabledList(Long appId) {
        return planMapper.selectEnabledList(appId).stream().map(this::toAppResp).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(PlatformPlanSaveReqVO reqVO) {
        appService.validateApp(reqVO.getAppId());
        validateUnique(null, reqVO.getAppId(), reqVO.getCode());
        PlatformPlanDO plan = new PlatformPlanDO();
        apply(plan, reqVO); planMapper.insert(plan); return plan.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(PlatformPlanSaveReqVO reqVO) {
        validatePlan(reqVO.getId()); appService.validateApp(reqVO.getAppId());
        validateUnique(reqVO.getId(), reqVO.getAppId(), reqVO.getCode());
        PlatformPlanDO plan = new PlatformPlanDO(); plan.setId(reqVO.getId()); apply(plan, reqVO); planMapper.updateById(plan);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) { validatePlan(id); planMapper.deleteById(id); }

    private void validateUnique(Long id, Long appId, String code) {
        PlatformPlanDO exists = planMapper.selectByAppIdAndCode(appId, code);
        if (exists != null && !Objects.equals(exists.getId(), id)) throw exception(PLAN_CODE_EXISTS);
    }

    private void apply(PlatformPlanDO plan, PlatformPlanSaveReqVO reqVO) {
        plan.setAppId(reqVO.getAppId()); plan.setCode(reqVO.getCode()); plan.setName(reqVO.getName());
        plan.setPlanType(reqVO.getPlanType()); plan.setUnitAmount(reqVO.getUnitAmount()); plan.setPrice(reqVO.getPrice());
        plan.setOriginalPrice(reqVO.getOriginalPrice()); plan.setValidDays(reqVO.getValidDays());
        plan.setFeatures(JsonUtils.toJsonString(reqVO.getFeatures() == null ? List.of() : reqVO.getFeatures()));
        plan.setSort(reqVO.getSort()); plan.setStatus(reqVO.getStatus());
    }

    private PlatformPlanRespVO toResp(PlatformPlanDO plan, String appName) {
        PlatformPlanRespVO resp = new PlatformPlanRespVO();
        resp.setId(plan.getId()); resp.setAppId(plan.getAppId()); resp.setAppName(appName); resp.setCode(plan.getCode());
        resp.setName(plan.getName()); resp.setPlanType(plan.getPlanType()); resp.setUnitAmount(plan.getUnitAmount());
        resp.setPrice(plan.getPrice()); resp.setOriginalPrice(plan.getOriginalPrice()); resp.setValidDays(plan.getValidDays());
        resp.setFeatures(parseFeatures(plan.getFeatures())); resp.setSort(plan.getSort()); resp.setStatus(plan.getStatus());
        resp.setCreateTime(plan.getCreateTime()); return resp;
    }

    private AppPlatformPlanRespVO toAppResp(PlatformPlanDO plan) {
        AppPlatformPlanRespVO resp = new AppPlatformPlanRespVO();
        resp.setId(plan.getId()); resp.setCode(plan.getCode()); resp.setName(plan.getName());
        resp.setPlanType(plan.getPlanType()); resp.setUnitAmount(plan.getUnitAmount()); resp.setPrice(plan.getPrice());
        resp.setOriginalPrice(plan.getOriginalPrice()); resp.setValidDays(plan.getValidDays());
        resp.setFeatures(parseFeatures(plan.getFeatures())); return resp;
    }

    private List<String> parseFeatures(String json) {
        List<String> values = JsonUtils.parseArray(json, String.class);
        return values == null ? List.of() : values;
    }
}
