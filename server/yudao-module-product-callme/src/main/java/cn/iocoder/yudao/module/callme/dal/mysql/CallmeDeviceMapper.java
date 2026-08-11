package cn.iocoder.yudao.module.callme.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeDeviceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CallmeDeviceMapper extends BaseMapperX<CallmeDeviceDO> {

    default List<CallmeDeviceDO> selectListByOwnerUserId(Long ownerUserId) {
        return selectList(new LambdaQueryWrapperX<CallmeDeviceDO>()
                .eq(CallmeDeviceDO::getOwnerUserId, ownerUserId)
                .orderByDesc(CallmeDeviceDO::getId));
    }
}
