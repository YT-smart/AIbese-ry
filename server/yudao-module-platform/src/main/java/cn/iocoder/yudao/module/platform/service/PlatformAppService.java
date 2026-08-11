package cn.iocoder.yudao.module.platform.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.platform.controller.admin.app.vo.*;
import cn.iocoder.yudao.module.platform.controller.admin.appuser.vo.*;
import cn.iocoder.yudao.module.platform.dal.dataobject.*;
import cn.iocoder.yudao.module.platform.dal.mysql.*;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.platform.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.platform.enums.PlatformConstants.*;

@Service
@Validated
public class PlatformAppService {

    @Resource private PlatformAppMapper appMapper;
    @Resource private PlatformPlanMapper planMapper;
    @Resource private PlatformAppUserMapper appUserMapper;
    @Resource private MemberUserApi memberUserApi;

    public PageResult<PlatformAppRespVO> getPage(PlatformAppPageReqVO reqVO) {
        PageResult<PlatformAppDO> page = appMapper.selectPage(reqVO);
        return new PageResult<>(page.getList().stream().map(this::toResp).toList(), page.getTotal());
    }

    public List<PlatformAppRespVO> getEnabledList() {
        return appMapper.selectEnabledList().stream().map(this::toResp).toList();
    }

    public PlatformAppRespVO get(Long id) {
        return toResp(validateApp(id));
    }

    public PlatformAppDO validateApp(Long id) {
        PlatformAppDO app = appMapper.selectById(id);
        if (app == null) throw exception(APP_NOT_EXISTS);
        return app;
    }

    public PlatformAppDO getEnabledByKey(String appKey) {
        PlatformAppDO app = appMapper.selectByAppKey(appKey);
        if (app == null) throw exception(APP_NOT_EXISTS);
        if (!Objects.equals(app.getStatus(), ENABLED)) throw exception(APP_DISABLED);
        return app;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(PlatformAppSaveReqVO reqVO) {
        validateUnique(null, reqVO.getAppKey());
        PlatformAppDO app = new PlatformAppDO();
        apply(app, reqVO);
        appMapper.insert(app);
        return app.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(PlatformAppSaveReqVO reqVO) {
        PlatformAppDO current = validateApp(reqVO.getId());
        if (!Objects.equals(current.getAppKey(), reqVO.getAppKey())) {
            throw exception(APP_KEY_IMMUTABLE);
        }
        if (!Objects.equals(current.getWalletScope(), reqVO.getWalletScope())) {
            throw exception(APP_WALLET_SCOPE_IMMUTABLE);
        }
        validateUnique(reqVO.getId(), reqVO.getAppKey());
        PlatformAppDO app = new PlatformAppDO();
        app.setId(reqVO.getId());
        apply(app, reqVO);
        appMapper.updateById(app);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateApp(id);
        if (planMapper.selectCountByAppId(id) > 0 || appUserMapper.selectCountByAppId(id) > 0) {
            throw exception(APP_HAS_DEPENDENCIES);
        }
        appMapper.deleteById(id);
    }

    /** 记录用户属于哪个产品；高频心跳应由业务层限流，不要在每个请求都调用。 */
    @Transactional(rollbackFor = Exception.class)
    public void touchUser(Long appId, Long userId, String channel) {
        PlatformAppUserDO appUser = appUserMapper.selectByAppIdAndUserId(appId, userId);
        LocalDateTime now = LocalDateTime.now();
        if (appUser == null) {
            memberUserApi.validateUser(userId);
            appUser = new PlatformAppUserDO();
            appUser.setAppId(appId);
            appUser.setUserId(userId);
            appUser.setRegisterChannel(channel);
            appUser.setLastActiveTime(now);
            appUser.setStatus(ENABLED);
            try {
                appUserMapper.insert(appUser);
            } catch (DuplicateKeyException ignored) {
                appUser = appUserMapper.selectByAppIdAndUserId(appId, userId);
            }
        }
        if (appUser != null && (appUser.getLastActiveTime() == null
                || appUser.getLastActiveTime().isBefore(now.minusMinutes(5)))) {
            PlatformAppUserDO update = new PlatformAppUserDO();
            update.setId(appUser.getId());
            update.setLastActiveTime(now);
            appUserMapper.updateById(update);
        }
    }

    public PageResult<PlatformAppUserRespVO> getUserPage(PlatformAppUserPageReqVO reqVO) {
        PageResult<PlatformAppUserDO> page = appUserMapper.selectPage(reqVO);
        Map<Long, MemberUserRespDTO> users = memberUserApi.getUserMap(
                page.getList().stream().map(PlatformAppUserDO::getUserId).toList());
        Map<Long, String> appNames = getAppNameMap(page.getList().stream().map(PlatformAppUserDO::getAppId).toList());
        List<PlatformAppUserRespVO> list = page.getList().stream().map(item -> {
            PlatformAppUserRespVO resp = new PlatformAppUserRespVO();
            resp.setId(item.getId()); resp.setAppId(item.getAppId()); resp.setAppName(appNames.get(item.getAppId()));
            resp.setUserId(item.getUserId()); resp.setRegisterChannel(item.getRegisterChannel());
            resp.setLastActiveTime(item.getLastActiveTime()); resp.setStatus(item.getStatus());
            resp.setCreateTime(item.getCreateTime());
            MemberUserRespDTO user = users.get(item.getUserId());
            if (user != null) { resp.setNickname(user.getNickname()); resp.setMobile(user.getMobile()); }
            return resp;
        }).toList();
        return new PageResult<>(list, page.getTotal());
    }

    /** 串行化同一产品用户的权益发放，避免两个订单并发创建重复订阅。 */
    public void lockAppUser(Long appId, Long userId) {
        appUserMapper.selectForUpdate(appId, userId);
    }

    public Map<Long, String> getAppNameMap(Collection<Long> ids) {
        Map<Long, String> result = new HashMap<>();
        if (ids == null) return result;
        ids.stream().filter(Objects::nonNull).distinct().forEach(id -> {
            PlatformAppDO app = appMapper.selectById(id);
            if (app != null) result.put(id, app.getName());
        });
        return result;
    }

    public long resolveScopeAppId(PlatformAppDO app) {
        return Objects.equals(app.getWalletScope(), WALLET_SCOPE_TENANT)
                ? TENANT_SHARED_SCOPE_APP_ID : app.getId();
    }

    private void validateUnique(Long id, String appKey) {
        PlatformAppDO exists = appMapper.selectByAppKey(appKey);
        if (exists != null && !Objects.equals(exists.getId(), id)) throw exception(APP_KEY_EXISTS);
    }

    private void apply(PlatformAppDO app, PlatformAppSaveReqVO reqVO) {
        app.setAppKey(reqVO.getAppKey()); app.setName(reqVO.getName()); app.setPayAppKey(reqVO.getPayAppKey());
        app.setWalletScope(reqVO.getWalletScope()); app.setUnitName(reqVO.getUnitName());
        app.setStatus(reqVO.getStatus()); app.setRemark(reqVO.getRemark());
    }

    private PlatformAppRespVO toResp(PlatformAppDO app) {
        PlatformAppRespVO resp = new PlatformAppRespVO();
        resp.setId(app.getId()); resp.setAppKey(app.getAppKey()); resp.setName(app.getName());
        resp.setPayAppKey(app.getPayAppKey()); resp.setWalletScope(app.getWalletScope());
        resp.setUnitName(app.getUnitName()); resp.setStatus(app.getStatus()); resp.setRemark(app.getRemark());
        resp.setCreateTime(app.getCreateTime());
        return resp;
    }
}
