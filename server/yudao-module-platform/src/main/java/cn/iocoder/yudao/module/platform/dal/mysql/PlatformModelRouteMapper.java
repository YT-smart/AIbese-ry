package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.route.vo.PlatformModelRoutePageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformModelRouteDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlatformModelRouteMapper extends BaseMapperX<PlatformModelRouteDO> {
    default PlatformModelRouteDO selectByAppIdAndSceneCode(Long appId, String sceneCode) {
        return selectOne(new LambdaQueryWrapperX<PlatformModelRouteDO>()
                .eq(PlatformModelRouteDO::getAppId, appId)
                .eq(PlatformModelRouteDO::getSceneCode, sceneCode));
    }
    default PageResult<PlatformModelRouteDO> selectPage(PlatformModelRoutePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformModelRouteDO>()
                .eqIfPresent(PlatformModelRouteDO::getAppId, reqVO.getAppId())
                .likeIfPresent(PlatformModelRouteDO::getSceneCode, reqVO.getSceneCode())
                .eqIfPresent(PlatformModelRouteDO::getStatus, reqVO.getStatus())
                .orderByDesc(PlatformModelRouteDO::getId));
    }
}
