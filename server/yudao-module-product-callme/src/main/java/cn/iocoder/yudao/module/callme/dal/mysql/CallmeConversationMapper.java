package cn.iocoder.yudao.module.callme.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CallmeConversationMapper extends BaseMapperX<CallmeConversationDO> {

    default CallmeConversationDO selectActiveByUserIdAndContactId(Long userId, Long contactId) {
        return selectOne(new LambdaQueryWrapperX<CallmeConversationDO>()
                .eq(CallmeConversationDO::getUserId, userId)
                .eq(CallmeConversationDO::getContactId, contactId)
                .eq(CallmeConversationDO::getStatus, 0)
                .orderByDesc(CallmeConversationDO::getId)
                .last("LIMIT 1"));
    }

    /** Locks an existing active conversation while a message is being sent. */
    default CallmeConversationDO selectActiveForUpdate(Long userId, Long contactId) {
        return selectOne(new LambdaQueryWrapperX<CallmeConversationDO>()
                .eq(CallmeConversationDO::getUserId, userId)
                .eq(CallmeConversationDO::getContactId, contactId)
                .eq(CallmeConversationDO::getStatus, 0)
                .orderByDesc(CallmeConversationDO::getId)
                .last("LIMIT 1 FOR UPDATE"));
    }

    default List<CallmeConversationDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<CallmeConversationDO>()
                .eq(CallmeConversationDO::getUserId, userId)
                .orderByDesc(CallmeConversationDO::getLastMessageTime)
                .orderByDesc(CallmeConversationDO::getId));
    }
}
