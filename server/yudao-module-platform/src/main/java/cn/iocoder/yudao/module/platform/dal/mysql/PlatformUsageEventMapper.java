package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.usage.vo.PlatformUsagePageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformUsageEventDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlatformUsageEventMapper extends BaseMapperX<PlatformUsageEventDO> {
    default PlatformUsageEventDO selectByAppIdAndUserIdAndKey(Long appId, Long userId, String key) {
        return selectOne(new LambdaQueryWrapperX<PlatformUsageEventDO>()
                .eq(PlatformUsageEventDO::getAppId, appId)
                .eq(PlatformUsageEventDO::getUserId, userId)
                .eq(PlatformUsageEventDO::getIdempotencyKey, key));
    }
    default PlatformUsageEventDO selectForUpdate(Long id) {
        return selectOne(new LambdaQueryWrapperX<PlatformUsageEventDO>()
                .eq(PlatformUsageEventDO::getId, id).last("FOR UPDATE"));
    }
    default PageResult<PlatformUsageEventDO> selectPage(PlatformUsagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformUsageEventDO>()
                .eqIfPresent(PlatformUsageEventDO::getAppId, reqVO.getAppId())
                .eqIfPresent(PlatformUsageEventDO::getUserId, reqVO.getUserId())
                .likeIfPresent(PlatformUsageEventDO::getSceneCode, reqVO.getSceneCode())
                .eqIfPresent(PlatformUsageEventDO::getStatus, reqVO.getStatus())
                .orderByDesc(PlatformUsageEventDO::getId));
    }
}
