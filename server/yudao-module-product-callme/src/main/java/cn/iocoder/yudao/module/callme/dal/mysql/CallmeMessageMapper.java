package cn.iocoder.yudao.module.callme.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeMessageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CallmeMessageMapper extends BaseMapperX<CallmeMessageDO> {

    default CallmeMessageDO selectByUserIdAndClientMessageId(Long userId, String clientMessageId) {
        return selectOne(new LambdaQueryWrapperX<CallmeMessageDO>()
                .eq(CallmeMessageDO::getUserId, userId)
                .eq(CallmeMessageDO::getClientMessageId, clientMessageId));
    }

    default List<CallmeMessageDO> selectListByUserIdAndContactId(Long userId, Long contactId) {
        return selectList(new LambdaQueryWrapperX<CallmeMessageDO>()
                .eq(CallmeMessageDO::getUserId, userId)
                .eq(CallmeMessageDO::getContactId, contactId)
                .orderByAsc(CallmeMessageDO::getId));
    }

    default List<CallmeMessageDO> selectListByConversationId(Long conversationId) {
        return selectList(new LambdaQueryWrapperX<CallmeMessageDO>()
                .eq(CallmeMessageDO::getConversationId, conversationId)
                .orderByAsc(CallmeMessageDO::getId));
    }

    default CallmeMessageDO selectLastByConversationId(Long conversationId) {
        return selectOne(new LambdaQueryWrapperX<CallmeMessageDO>()
                .eq(CallmeMessageDO::getConversationId, conversationId)
                .orderByDesc(CallmeMessageDO::getId)
                .last("LIMIT 1"));
    }
}
