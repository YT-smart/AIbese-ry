package cn.iocoder.yudao.module.platform.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.platform.controller.admin.route.vo.*;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformModelRouteDO;
import cn.iocoder.yudao.module.platform.dal.mysql.PlatformModelRouteMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.platform.enums.ErrorCodeConstants.*;

@Service
public class PlatformModelRouteService {
    @Resource private PlatformModelRouteMapper routeMapper;
    @Resource private PlatformAppService appService;

    public PageResult<PlatformModelRouteRespVO> getPage(PlatformModelRoutePageReqVO reqVO) {
        PageResult<PlatformModelRouteDO> page = routeMapper.selectPage(reqVO);
        Map<Long, String> names = appService.getAppNameMap(page.getList().stream().map(PlatformModelRouteDO::getAppId).toList());
        return new PageResult<>(page.getList().stream().map(item -> toResp(item, names.get(item.getAppId()))).toList(), page.getTotal());
    }
    public PlatformModelRouteRespVO get(Long id) {
        PlatformModelRouteDO route = validate(id);
        return toResp(route, appService.validateApp(route.getAppId()).getName());
    }
    public PlatformModelRouteDO getEnabled(Long appId, String sceneCode) {
        PlatformModelRouteDO route = routeMapper.selectByAppIdAndSceneCode(appId, sceneCode);
        if (route == null || !Objects.equals(route.getStatus(), 0)) throw exception(MODEL_ROUTE_NOT_EXISTS);
        return route;
    }
    @Transactional(rollbackFor = Exception.class)
    public Long create(PlatformModelRouteSaveReqVO reqVO) {
        appService.validateApp(reqVO.getAppId()); validateUnique(null, reqVO.getAppId(), reqVO.getSceneCode());
        PlatformModelRouteDO route = new PlatformModelRouteDO(); apply(route, reqVO); routeMapper.insert(route); return route.getId();
    }
    @Transactional(rollbackFor = Exception.class)
    public void update(PlatformModelRouteSaveReqVO reqVO) {
        validate(reqVO.getId()); appService.validateApp(reqVO.getAppId());
        validateUnique(reqVO.getId(), reqVO.getAppId(), reqVO.getSceneCode());
        PlatformModelRouteDO route = new PlatformModelRouteDO(); route.setId(reqVO.getId()); apply(route, reqVO); routeMapper.updateById(route);
    }
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) { validate(id); routeMapper.deleteById(id); }

    private PlatformModelRouteDO validate(Long id) {
        PlatformModelRouteDO route = routeMapper.selectById(id);
        if (route == null) throw exception(MODEL_ROUTE_NOT_EXISTS); return route;
    }
    private void validateUnique(Long id, Long appId, String sceneCode) {
        PlatformModelRouteDO exists = routeMapper.selectByAppIdAndSceneCode(appId, sceneCode);
        if (exists != null && !Objects.equals(exists.getId(), id)) throw exception(MODEL_ROUTE_EXISTS);
    }
    private void apply(PlatformModelRouteDO route, PlatformModelRouteSaveReqVO reqVO) {
        route.setAppId(reqVO.getAppId()); route.setSceneCode(reqVO.getSceneCode()); route.setPrimaryModelId(reqVO.getPrimaryModelId());
        route.setFallbackModelIds(JsonUtils.toJsonString(reqVO.getFallbackModelIds() == null ? List.of() : reqVO.getFallbackModelIds()));
        route.setUnitCost(reqVO.getUnitCost()); route.setSystemPrompt(reqVO.getSystemPrompt());
        route.setStatus(reqVO.getStatus()); route.setRemark(reqVO.getRemark());
    }
    private PlatformModelRouteRespVO toResp(PlatformModelRouteDO route, String appName) {
        PlatformModelRouteRespVO resp = new PlatformModelRouteRespVO();
        resp.setId(route.getId()); resp.setAppId(route.getAppId()); resp.setAppName(appName); resp.setSceneCode(route.getSceneCode());
        resp.setPrimaryModelId(route.getPrimaryModelId());
        List<Long> fallback = JsonUtils.parseArray(route.getFallbackModelIds(), Long.class);
        resp.setFallbackModelIds(fallback == null ? List.of() : fallback); resp.setUnitCost(route.getUnitCost());
        resp.setSystemPrompt(route.getSystemPrompt()); resp.setStatus(route.getStatus()); resp.setRemark(route.getRemark());
        resp.setCreateTime(route.getCreateTime()); return resp;
    }
}
