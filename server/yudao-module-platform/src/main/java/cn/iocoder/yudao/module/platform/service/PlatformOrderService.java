package cn.iocoder.yudao.module.platform.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.pay.api.order.PayOrderApi;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderCreateReqDTO;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderRespDTO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.module.platform.controller.admin.order.vo.*;
import cn.iocoder.yudao.module.platform.controller.app.order.vo.*;
import cn.iocoder.yudao.module.platform.dal.dataobject.*;
import cn.iocoder.yudao.module.platform.dal.mysql.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.platform.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.platform.enums.PlatformConstants.*;

@Service
public class PlatformOrderService {
    @Resource private PlatformOrderMapper orderMapper;
    @Resource private PlatformSubscriptionMapper subscriptionMapper;
    @Resource private PlatformAppService appService;
    @Resource private PlatformPlanService planService;
    @Resource private PlatformWalletService walletService;
    @Resource private PayOrderApi payOrderApi;
    @Resource private MemberUserApi memberUserApi;

    @Transactional(rollbackFor = Exception.class)
    public AppPlatformOrderCreateRespVO create(Long userId, AppPlatformOrderCreateReqVO reqVO, String userIp) {
        memberUserApi.validateUser(userId);
        PlatformAppDO app = appService.getEnabledByKey(reqVO.getAppKey());
        PlatformPlanDO plan = planService.validateEnabledPlan(reqVO.getPlanId(), app.getId());
        if (StrUtil.isBlank(app.getPayAppKey())) throw exception(PAY_APP_NOT_CONFIGURED);
        appService.touchUser(app.getId(), userId, "order");

        PlatformOrderDO order = new PlatformOrderDO();
        order.setOrderNo("AI" + IdUtil.getSnowflakeNextIdStr()); order.setAppId(app.getId()); order.setUserId(userId);
        order.setPlanId(plan.getId()); order.setPlanSnapshot(JsonUtils.toJsonString(plan));
        order.setPayAmount(plan.getPrice()); order.setStatus(ORDER_WAITING); orderMapper.insert(order);

        PayOrderCreateReqDTO payReq = new PayOrderCreateReqDTO();
        payReq.setAppKey(app.getPayAppKey()); payReq.setUserIp(StrUtil.blankToDefault(userIp, "127.0.0.1"));
        payReq.setUserId(userId); payReq.setUserType(UserTypeEnum.MEMBER.getValue());
        payReq.setMerchantOrderId(String.valueOf(order.getId()));
        payReq.setSubject(StrUtil.maxLength(plan.getName(), PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH));
        payReq.setBody(StrUtil.maxLength("AI 产品套餐：" + plan.getName(), 128));
        payReq.setPrice(plan.getPrice()); payReq.setExpireTime(LocalDateTime.now().plusMinutes(30));
        Long payOrderId = payOrderApi.createOrder(payReq);
        order.setPayOrderId(payOrderId); orderMapper.updateById(order);

        AppPlatformOrderCreateRespVO resp = new AppPlatformOrderCreateRespVO();
        resp.setOrderId(order.getId()); resp.setOrderNo(order.getOrderNo()); resp.setPayOrderId(payOrderId);
        resp.setPayAmount(order.getPayAmount()); return resp;
    }

    public AppPlatformOrderRespVO sync(Long userId, Long orderId) {
        PlatformOrderDO order = validateOwnedOrder(userId, orderId);
        if (!Objects.equals(order.getStatus(), ORDER_PAID) && order.getPayOrderId() != null) {
            PayOrderRespDTO payOrder = payOrderApi.getOrder(order.getPayOrderId());
            if (payOrder != null && PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
                fulfill(orderId, payOrder.getId()); order = validateOwnedOrder(userId, orderId);
            }
        }
        return toAppResp(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void fulfill(Long orderId, Long payOrderId) {
        PlatformOrderDO order = orderMapper.selectForUpdate(orderId);
        if (order == null) throw exception(ORDER_NOT_EXISTS);
        if (Objects.equals(order.getStatus(), ORDER_PAID)) return;
        PayOrderRespDTO payOrder = payOrderApi.getOrder(payOrderId);
        if (payOrder == null || !PayOrderStatusEnum.isSuccess(payOrder.getStatus())
                || !Objects.equals(payOrder.getMerchantOrderId(), String.valueOf(order.getId()))
                || !Objects.equals(payOrder.getPrice(), order.getPayAmount())
                || !Objects.equals(payOrder.getId(), order.getPayOrderId())) {
            throw exception(ORDER_PAY_INVALID);
        }
        PlatformPlanDO snapshot = JsonUtils.parseObject(order.getPlanSnapshot(), PlatformPlanDO.class);
        if (snapshot == null) throw exception(PLAN_NOT_EXISTS);
        PlatformAppDO app = appService.validateApp(order.getAppId());
        if (value(snapshot.getUnitAmount()) > 0) {
            walletService.credit(app, order.getUserId(), snapshot.getUnitAmount(), "plan_grant", String.valueOf(order.getId()),
                    "order:" + order.getId() + ":grant", "购买套餐：" + snapshot.getName());
        }
        if ("subscription".equals(snapshot.getPlanType())) grantSubscription(order, snapshot);
        order.setStatus(ORDER_PAID);
        order.setPayTime(payOrder.getSuccessTime() == null ? LocalDateTime.now() : payOrder.getSuccessTime());
        orderMapper.updateById(order);
    }

    private void grantSubscription(PlatformOrderDO order, PlatformPlanDO plan) {
        appService.lockAppUser(order.getAppId(), order.getUserId());
        int days = plan.getValidDays() == null || plan.getValidDays() <= 0 ? 30 : plan.getValidDays();
        PlatformSubscriptionDO subscription = subscriptionMapper.selectActive(order.getAppId(), order.getUserId());
        LocalDateTime now = LocalDateTime.now();
        if (subscription == null) {
            subscription = new PlatformSubscriptionDO(); subscription.setAppId(order.getAppId());
            subscription.setUserId(order.getUserId()); subscription.setPlanId(plan.getId());
            subscription.setSourceOrderId(order.getId()); subscription.setStartTime(now); subscription.setEndTime(now.plusDays(days));
            subscription.setStatus(SUBSCRIPTION_ACTIVE); subscription.setFeatureSnapshot(plan.getFeatures()); subscriptionMapper.insert(subscription);
        } else {
            subscription.setPlanId(plan.getId()); subscription.setSourceOrderId(order.getId());
            LocalDateTime base = subscription.getEndTime().isAfter(now) ? subscription.getEndTime() : now;
            subscription.setEndTime(base.plusDays(days)); subscription.setFeatureSnapshot(plan.getFeatures()); subscriptionMapper.updateById(subscription);
        }
    }

    public PageResult<PlatformOrderRespVO> getPage(PlatformOrderPageReqVO reqVO) {
        PageResult<PlatformOrderDO> page = orderMapper.selectPage(reqVO);
        Map<Long, String> names = appService.getAppNameMap(page.getList().stream().map(PlatformOrderDO::getAppId).toList());
        return new PageResult<>(page.getList().stream().map(item -> toAdminResp(item, names.get(item.getAppId()))).toList(), page.getTotal());
    }

    public List<AppPlatformOrderRespVO> getUserList(Long userId, String appKey) {
        PlatformAppDO app = appService.getEnabledByKey(appKey);
        return orderMapper.selectListByUserIdAndAppId(userId, app.getId()).stream().map(this::toAppResp).toList();
    }

    private PlatformOrderDO validateOwnedOrder(Long userId, Long orderId) {
        PlatformOrderDO order = orderMapper.selectById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) throw exception(ORDER_NOT_EXISTS);
        return order;
    }

    private PlatformOrderRespVO toAdminResp(PlatformOrderDO order, String appName) {
        PlatformOrderRespVO resp = new PlatformOrderRespVO();
        resp.setId(order.getId()); resp.setOrderNo(order.getOrderNo()); resp.setAppId(order.getAppId()); resp.setAppName(appName);
        resp.setUserId(order.getUserId()); resp.setPlanId(order.getPlanId()); resp.setPlanName(snapshotName(order));
        resp.setPayOrderId(order.getPayOrderId()); resp.setPayAmount(order.getPayAmount()); resp.setStatus(order.getStatus());
        resp.setPayTime(order.getPayTime()); resp.setCreateTime(order.getCreateTime()); return resp;
    }

    private AppPlatformOrderRespVO toAppResp(PlatformOrderDO order) {
        AppPlatformOrderRespVO resp = new AppPlatformOrderRespVO();
        resp.setId(order.getId()); resp.setOrderNo(order.getOrderNo()); resp.setPlanName(snapshotName(order));
        resp.setPayOrderId(order.getPayOrderId()); resp.setPayAmount(order.getPayAmount()); resp.setStatus(order.getStatus());
        resp.setPayTime(order.getPayTime()); resp.setCreateTime(order.getCreateTime()); return resp;
    }

    private String snapshotName(PlatformOrderDO order) {
        PlatformPlanDO plan = JsonUtils.parseObject(order.getPlanSnapshot(), PlatformPlanDO.class);
        return plan == null ? null : plan.getName();
    }
    private long value(Long value) { return value == null ? 0 : value; }
}
