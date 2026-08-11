package cn.iocoder.yudao.module.platform.service;

import cn.hutool.core.util.IdUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.platform.controller.admin.wallet.vo.*;
import cn.iocoder.yudao.module.platform.controller.app.wallet.vo.AppPlatformWalletRespVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.*;
import cn.iocoder.yudao.module.platform.dal.mysql.*;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.platform.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.platform.enums.PlatformConstants.*;

@Service
public class PlatformWalletService {
    @Resource private PlatformWalletAccountMapper accountMapper;
    @Resource private PlatformWalletLedgerMapper ledgerMapper;
    @Resource private PlatformAppService appService;
    @Resource private MemberUserApi memberUserApi;

    @Transactional(rollbackFor = Exception.class)
    public PlatformWalletAccountDO getOrCreate(PlatformAppDO app, Long userId) {
        memberUserApi.validateUser(userId);
        return getOrCreateInternal(userId, appService.resolveScopeAppId(app));
    }

    public AppPlatformWalletRespVO getWallet(String appKey, Long userId) {
        PlatformAppDO app = appService.getEnabledByKey(appKey);
        PlatformWalletAccountDO account = getOrCreate(app, userId);
        AppPlatformWalletRespVO resp = new AppPlatformWalletRespVO();
        resp.setBalance(value(account.getBalance())); resp.setUnitName(app.getUnitName());
        resp.setTenantShared(Objects.equals(app.getWalletScope(), WALLET_SCOPE_TENANT));
        return resp;
    }

    @Transactional(rollbackFor = Exception.class)
    public PlatformWalletAccountDO credit(PlatformAppDO app, Long userId, long amount,
                                          String bizType, String bizId, String idempotencyKey, String remark) {
        if (amount <= 0) throw exception(WALLET_CHANGE_INVALID);
        return change(app, userId, amount, bizType, bizId, idempotencyKey, remark);
    }

    @Transactional(rollbackFor = Exception.class)
    public PlatformWalletAccountDO debit(PlatformAppDO app, Long userId, long amount,
                                         String bizType, String bizId, String idempotencyKey, String remark) {
        if (amount <= 0) throw exception(WALLET_CHANGE_INVALID);
        return change(app, userId, -amount, bizType, bizId, idempotencyKey, remark);
    }

    @Transactional(rollbackFor = Exception.class)
    public void adjust(PlatformWalletAdjustReqVO reqVO) {
        if (reqVO.getChangeAmount() == 0) throw exception(WALLET_CHANGE_INVALID);
        PlatformAppDO app = appService.validateApp(reqVO.getAppId());
        memberUserApi.validateUser(reqVO.getUserId());
        change(app, reqVO.getUserId(), reqVO.getChangeAmount(), "admin_adjust",
                IdUtil.getSnowflakeNextIdStr(), "admin:" + IdUtil.getSnowflakeNextIdStr(), reqVO.getRemark());
    }

    public PageResult<PlatformWalletAccountRespVO> getAccountPage(PlatformWalletAccountPageReqVO reqVO) {
        Long scopeAppId = null;
        if (reqVO.getAppId() != null) scopeAppId = appService.resolveScopeAppId(appService.validateApp(reqVO.getAppId()));
        PageResult<PlatformWalletAccountDO> page = accountMapper.selectPage(reqVO, scopeAppId);
        Map<Long, MemberUserRespDTO> users = memberUserApi.getUserMap(
                page.getList().stream().map(PlatformWalletAccountDO::getUserId).toList());
        Map<Long, String> appNames = appService.getAppNameMap(page.getList().stream()
                .map(PlatformWalletAccountDO::getScopeAppId).filter(id -> id != 0L).toList());
        List<PlatformWalletAccountRespVO> list = page.getList().stream().map(item -> {
            PlatformWalletAccountRespVO resp = new PlatformWalletAccountRespVO();
            resp.setId(item.getId()); resp.setUserId(item.getUserId()); resp.setScopeAppId(item.getScopeAppId());
            resp.setScopeName(item.getScopeAppId() == 0L ? "租户共享钱包" : appNames.get(item.getScopeAppId()));
            resp.setBalance(value(item.getBalance())); resp.setTotalGranted(value(item.getTotalGranted()));
            resp.setTotalUsed(value(item.getTotalUsed())); resp.setCreateTime(item.getCreateTime());
            MemberUserRespDTO user = users.get(item.getUserId());
            if (user != null) { resp.setNickname(user.getNickname()); resp.setMobile(user.getMobile()); }
            return resp;
        }).toList();
        return new PageResult<>(list, page.getTotal());
    }

    public PageResult<PlatformWalletLedgerRespVO> getLedgerPage(PlatformWalletLedgerPageReqVO reqVO) {
        PageResult<PlatformWalletLedgerDO> page = ledgerMapper.selectPage(reqVO);
        Map<Long, String> names = appService.getAppNameMap(page.getList().stream().map(PlatformWalletLedgerDO::getAppId).toList());
        List<PlatformWalletLedgerRespVO> list = page.getList().stream().map(item -> {
            PlatformWalletLedgerRespVO resp = new PlatformWalletLedgerRespVO();
            resp.setId(item.getId()); resp.setAccountId(item.getAccountId()); resp.setUserId(item.getUserId());
            resp.setAppId(item.getAppId()); resp.setAppName(names.get(item.getAppId())); resp.setChangeAmount(item.getChangeAmount());
            resp.setBalanceAfter(item.getBalanceAfter()); resp.setBizType(item.getBizType()); resp.setBizId(item.getBizId());
            resp.setIdempotencyKey(item.getIdempotencyKey()); resp.setRemark(item.getRemark()); resp.setCreateTime(item.getCreateTime());
            return resp;
        }).toList();
        return new PageResult<>(list, page.getTotal());
    }

    private PlatformWalletAccountDO change(PlatformAppDO app, Long userId, long delta, String bizType,
                                           String bizId, String idempotencyKey, String remark) {
        PlatformWalletLedgerDO duplicate = ledgerMapper.selectByIdempotencyKey(idempotencyKey);
        if (duplicate != null) return accountMapper.selectById(duplicate.getAccountId());

        long scopeAppId = appService.resolveScopeAppId(app);
        getOrCreateInternal(userId, scopeAppId);
        PlatformWalletAccountDO account = accountMapper.selectForUpdate(userId, scopeAppId);
        // 首次查询只用于快速返回；账户锁后的二次查询负责并发幂等。
        // 同一个业务键的并发请求会在账户锁上排队，后到者不能重复扣款或发放。
        duplicate = ledgerMapper.selectByIdempotencyKey(idempotencyKey);
        if (duplicate != null) return accountMapper.selectById(duplicate.getAccountId());
        long current = value(account.getBalance());
        long next = current + delta;
        if (next < 0) throw exception(WALLET_NOT_ENOUGH);

        account.setBalance(next);
        account.setVersion(intValue(account.getVersion()) + 1);
        if (delta > 0 && ("plan_grant".equals(bizType) || "admin_adjust".equals(bizType))) {
            account.setTotalGranted(value(account.getTotalGranted()) + delta);
        } else if (delta < 0 && "usage_reserve".equals(bizType)) {
            account.setTotalUsed(value(account.getTotalUsed()) - delta);
        } else if (delta > 0 && "usage_refund".equals(bizType)) {
            account.setTotalUsed(Math.max(0, value(account.getTotalUsed()) - delta));
        }
        accountMapper.updateById(account);

        PlatformWalletLedgerDO ledger = new PlatformWalletLedgerDO();
        ledger.setAccountId(account.getId()); ledger.setUserId(userId); ledger.setAppId(app.getId());
        ledger.setChangeAmount(delta); ledger.setBalanceAfter(next); ledger.setBizType(bizType); ledger.setBizId(bizId);
        ledger.setIdempotencyKey(idempotencyKey); ledger.setRemark(remark); ledgerMapper.insert(ledger);
        return account;
    }

    private PlatformWalletAccountDO getOrCreateInternal(Long userId, long scopeAppId) {
        PlatformWalletAccountDO account = accountMapper.selectByUserIdAndScopeAppId(userId, scopeAppId);
        if (account != null) return account;
        account = new PlatformWalletAccountDO(); account.setUserId(userId); account.setScopeAppId(scopeAppId);
        account.setBalance(0L); account.setTotalGranted(0L); account.setTotalUsed(0L); account.setVersion(0);
        try {
            accountMapper.insert(account);
            return account;
        } catch (DuplicateKeyException ignored) {
            return accountMapper.selectByUserIdAndScopeAppId(userId, scopeAppId);
        }
    }

    private long value(Long value) { return value == null ? 0L : value; }
    private int intValue(Integer value) { return value == null ? 0 : value; }
}
