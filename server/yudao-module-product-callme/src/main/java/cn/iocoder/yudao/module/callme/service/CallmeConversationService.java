package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.module.callme.controller.app.conversation.vo.AppCallmeConversationRespVO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeMessageDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeNumberDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeConversationMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeMessageMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeNumberMapper;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

/** APP-facing list of shared voice/SMS conversations. */
@Service
@Validated
public class CallmeConversationService {

    @Resource
    private CallmeConversationMapper conversationMapper;
    @Resource
    private CallmeMessageMapper messageMapper;
    @Resource
    private CallmeContactService contactService;
    @Resource
    private CallmeNumberMapper numberMapper;

    public List<AppCallmeConversationRespVO> getConversationList(Long userId) {
        return conversationMapper.selectListByUserId(userId).stream()
                .map(conversation -> toResp(userId, conversation))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    /**
     * Returns the one active conversation for a user/contact pair, creating it
     * when needed. The generated unique key in SQL remains the final guard for
     * concurrent callers; a duplicate insert is re-read rather than surfaced.
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = DuplicateKeyException.class)
    public CallmeConversationDO getOrCreateActiveConversation(Long userId, CallmeAiContactDO contact,
                                                              String channel) {
        CallmeConversationDO conversation = conversationMapper.selectActiveForUpdate(
                userId, contact.getId());
        if (conversation == null) {
            conversation = conversationMapper.selectActiveByUserIdAndContactId(
                    userId, contact.getId());
        }
        if (conversation != null) {
            return conversation;
        }

        CallmeConversationDO created = new CallmeConversationDO();
        created.setAppId(contact.getAppId());
        created.setUserId(userId);
        created.setContactId(contact.getId());
        created.setLastChannel(channel);
        created.setStatus(0);
        created.setLastMessageTime(LocalDateTime.now());
        try {
            conversationMapper.insert(created);
            return created;
        } catch (DuplicateKeyException duplicate) {
            CallmeConversationDO winner = conversationMapper.selectActiveForUpdate(
                    userId, contact.getId());
            if (winner == null) {
                throw duplicate;
            }
            return winner;
        }
    }

    public void updateConversationLastMessage(CallmeConversationDO conversation) {
        conversationMapper.updateById(conversation);
    }

    private AppCallmeConversationRespVO toResp(Long userId, CallmeConversationDO conversation) {
        // Even though the conversation is user-scoped, validate the contact
        // ownership as well. This protects data if old rows were imported
        // without the expected foreign-key relationship.
        final CallmeAiContactDO contact = contactService.findOwnedContact(userId, conversation.getContactId());
        if (contact == null) {
            // A deleted contact no longer has a display summary. Do not expose a
            // stale conversation row or leak details from a foreign contact.
            return null;
        }

        AppCallmeConversationRespVO resp = new AppCallmeConversationRespVO();
        resp.setId(conversation.getId());
        resp.setContactId(contact.getId());
        resp.setContactDisplayName(contact.getDisplayName());
        resp.setContactAvatarUrl(contact.getAvatarUrl());
        if (contact.getNumberId() != null) {
            CallmeNumberDO number = numberMapper.selectById(contact.getNumberId());
            if (number != null) {
                resp.setContactNumber(number.getNumberCode());
            }
        }
        resp.setLastChannel(conversation.getLastChannel());
        resp.setUnreadCount(0); // TODO: add a read marker to callme_message.

        CallmeMessageDO message = messageMapper.selectLastByConversationId(conversation.getId());
        if (message != null) {
            resp.setLastMessageId(message.getId());
            resp.setLastMessage(message.getContent());
            resp.setLastMessageSenderType(message.getSenderType());
            resp.setLastMessageType(message.getMessageType());
            LocalDateTime fallbackTime = message.getSentAt();
            resp.setLastMessageTime(conversation.getLastMessageTime() == null
                    ? fallbackTime : conversation.getLastMessageTime());
        } else {
            resp.setLastMessageTime(conversation.getLastMessageTime());
        }
        return resp;
    }
}
