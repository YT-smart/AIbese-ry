package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformSubscriptionDO;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDateTime;

@Mapper
public interface PlatformSubscriptionMapper extends BaseMapperX<PlatformSubscriptionDO> {
    default PlatformSubscriptionDO selectActive(Long appId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<PlatformSubscriptionDO>()
                .eq(PlatformSubscriptionDO::getAppId, appId)
                .eq(PlatformSubscriptionDO::getUserId, userId)
                .eq(PlatformSubscriptionDO::getStatus, 0)
                .gt(PlatformSubscriptionDO::getEndTime, LocalDateTime.now())
                .orderByDesc(PlatformSubscriptionDO::getEndTime).last("LIMIT 1"));
    }
}
