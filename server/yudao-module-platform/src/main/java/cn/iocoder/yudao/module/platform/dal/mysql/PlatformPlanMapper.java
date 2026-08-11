package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.plan.vo.PlatformPlanPageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformPlanDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PlatformPlanMapper extends BaseMapperX<PlatformPlanDO> {
    default PageResult<PlatformPlanDO> selectPage(PlatformPlanPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformPlanDO>()
                .eqIfPresent(PlatformPlanDO::getAppId, reqVO.getAppId())
                .likeIfPresent(PlatformPlanDO::getCode, reqVO.getCode())
                .likeIfPresent(PlatformPlanDO::getName, reqVO.getName())
                .eqIfPresent(PlatformPlanDO::getStatus, reqVO.getStatus())
                .orderByAsc(PlatformPlanDO::getSort).orderByDesc(PlatformPlanDO::getId));
    }
    default PlatformPlanDO selectByAppIdAndCode(Long appId, String code) {
        return selectOne(new LambdaQueryWrapperX<PlatformPlanDO>()
                .eq(PlatformPlanDO::getAppId, appId).eq(PlatformPlanDO::getCode, code));
    }
    default List<PlatformPlanDO> selectEnabledList(Long appId) {
        return selectList(new LambdaQueryWrapperX<PlatformPlanDO>()
                .eq(PlatformPlanDO::getAppId, appId).eq(PlatformPlanDO::getStatus, 0)
                .orderByAsc(PlatformPlanDO::getSort).orderByAsc(PlatformPlanDO::getId));
    }
    default Long selectCountByAppId(Long appId) {
        return selectCount(PlatformPlanDO::getAppId, appId);
    }
}
