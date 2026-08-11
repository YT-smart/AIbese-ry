package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.appuser.vo.PlatformAppUserPageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformAppUserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlatformAppUserMapper extends BaseMapperX<PlatformAppUserDO> {
    default PlatformAppUserDO selectByAppIdAndUserId(Long appId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<PlatformAppUserDO>()
                .eq(PlatformAppUserDO::getAppId, appId).eq(PlatformAppUserDO::getUserId, userId));
    }
    default PlatformAppUserDO selectForUpdate(Long appId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<PlatformAppUserDO>()
                .eq(PlatformAppUserDO::getAppId, appId)
                .eq(PlatformAppUserDO::getUserId, userId)
                .last("FOR UPDATE"));
    }
    default PageResult<PlatformAppUserDO> selectPage(PlatformAppUserPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformAppUserDO>()
                .eqIfPresent(PlatformAppUserDO::getAppId, reqVO.getAppId())
                .eqIfPresent(PlatformAppUserDO::getUserId, reqVO.getUserId())
                .eqIfPresent(PlatformAppUserDO::getStatus, reqVO.getStatus())
                .orderByDesc(PlatformAppUserDO::getLastActiveTime));
    }
    default Long selectCountByAppId(Long appId) {
        return selectCount(PlatformAppUserDO::getAppId, appId);
    }
}
