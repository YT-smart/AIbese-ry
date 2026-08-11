package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.app.vo.PlatformAppPageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformAppDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PlatformAppMapper extends BaseMapperX<PlatformAppDO> {
    default PageResult<PlatformAppDO> selectPage(PlatformAppPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformAppDO>()
                .likeIfPresent(PlatformAppDO::getAppKey, reqVO.getAppKey())
                .likeIfPresent(PlatformAppDO::getName, reqVO.getName())
                .eqIfPresent(PlatformAppDO::getStatus, reqVO.getStatus())
                .orderByDesc(PlatformAppDO::getId));
    }
    default PlatformAppDO selectByAppKey(String appKey) {
        return selectOne(PlatformAppDO::getAppKey, appKey);
    }
    default List<PlatformAppDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<PlatformAppDO>()
                .eq(PlatformAppDO::getStatus, 0).orderByAsc(PlatformAppDO::getId));
    }
}
