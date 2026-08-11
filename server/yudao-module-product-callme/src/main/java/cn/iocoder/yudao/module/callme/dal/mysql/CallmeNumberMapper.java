package cn.iocoder.yudao.module.callme.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeNumberDO;
import org.apache.ibatis.annotations.Mapper;

import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.NUMBER_OWNER_USER;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.NUMBER_TYPE_USER;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.STATUS_ENABLED;

@Mapper
public interface CallmeNumberMapper extends BaseMapperX<CallmeNumberDO> {

    default CallmeNumberDO selectByNumberCode(String numberCode) {
        return selectOne(CallmeNumberDO::getNumberCode, numberCode);
    }

    default CallmeNumberDO selectActiveUserNumber(Long userId) {
        return selectList(new LambdaQueryWrapperX<CallmeNumberDO>()
                .eq(CallmeNumberDO::getNumberType, NUMBER_TYPE_USER)
                .eq(CallmeNumberDO::getAssignedOwnerType, NUMBER_OWNER_USER)
                .eq(CallmeNumberDO::getAssignedOwnerId, userId)
                .eq(CallmeNumberDO::getStatus, STATUS_ENABLED)
                .orderByAsc(CallmeNumberDO::getId))
                .stream().findFirst().orElse(null);
    }
}
