package cn.iocoder.yudao.module.callme.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeCallDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CallmeCallMapper extends BaseMapperX<CallmeCallDO> {

    default List<CallmeCallDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<CallmeCallDO>()
                .eq(CallmeCallDO::getUserId, userId)
                .orderByDesc(CallmeCallDO::getStartedAt)
                .orderByDesc(CallmeCallDO::getId));
    }

    default CallmeCallDO selectByIdAndUserId(Long id, Long userId) {
        return selectOne(new LambdaQueryWrapperX<CallmeCallDO>()
                .eq(CallmeCallDO::getId, id)
                .eq(CallmeCallDO::getUserId, userId));
    }

    /** Locks an owned call row while applying a lifecycle transition. */
    default CallmeCallDO selectByIdAndUserIdForUpdate(Long id, Long userId) {
        return selectOne(new LambdaQueryWrapperX<CallmeCallDO>()
                .eq(CallmeCallDO::getId, id)
                .eq(CallmeCallDO::getUserId, userId)
                .last("FOR UPDATE"));
    }
}
