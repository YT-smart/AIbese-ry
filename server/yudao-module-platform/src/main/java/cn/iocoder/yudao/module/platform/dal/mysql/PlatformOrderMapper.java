package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.order.vo.PlatformOrderPageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformOrderDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PlatformOrderMapper extends BaseMapperX<PlatformOrderDO> {
    default PlatformOrderDO selectForUpdate(Long id) {
        return selectOne(new LambdaQueryWrapperX<PlatformOrderDO>()
                .eq(PlatformOrderDO::getId, id).last("FOR UPDATE"));
    }
    default PageResult<PlatformOrderDO> selectPage(PlatformOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformOrderDO>()
                .eqIfPresent(PlatformOrderDO::getAppId, reqVO.getAppId())
                .eqIfPresent(PlatformOrderDO::getUserId, reqVO.getUserId())
                .likeIfPresent(PlatformOrderDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(PlatformOrderDO::getStatus, reqVO.getStatus())
                .orderByDesc(PlatformOrderDO::getId));
    }
    default List<PlatformOrderDO> selectListByUserIdAndAppId(Long userId, Long appId) {
        return selectList(new LambdaQueryWrapperX<PlatformOrderDO>()
                .eq(PlatformOrderDO::getUserId, userId).eq(PlatformOrderDO::getAppId, appId)
                .orderByDesc(PlatformOrderDO::getId).last("LIMIT 50"));
    }
}
