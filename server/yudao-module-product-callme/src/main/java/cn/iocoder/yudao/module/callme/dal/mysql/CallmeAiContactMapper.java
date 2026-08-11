package cn.iocoder.yudao.module.callme.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CallmeAiContactMapper extends BaseMapperX<CallmeAiContactDO> {

    default CallmeAiContactDO selectByIdAndOwnerUserId(Long id, Long ownerUserId) {
        return selectOne(new LambdaQueryWrapperX<CallmeAiContactDO>()
                .eq(CallmeAiContactDO::getId, id)
                .eq(CallmeAiContactDO::getOwnerUserId, ownerUserId));
    }

    default List<CallmeAiContactDO> selectListByOwnerUserId(Long ownerUserId) {
        return selectList(new LambdaQueryWrapperX<CallmeAiContactDO>()
                .eq(CallmeAiContactDO::getOwnerUserId, ownerUserId)
                .orderByDesc(CallmeAiContactDO::getId));
    }
}
