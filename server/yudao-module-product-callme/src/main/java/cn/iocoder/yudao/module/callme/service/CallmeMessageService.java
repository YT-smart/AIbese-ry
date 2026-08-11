package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.module.callme.controller.app.message.vo.AppCallmeMessageRespVO;
import cn.iocoder.yudao.module.callme.controller.app.message.vo.AppCallmeMessageSendReqVO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeMessageDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeMessageMapper;
import cn.iocoder.yudao.module.callme.enums.CallmeConstants;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.STATUS_ENABLED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CONTACT_DISABLED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CLIENT_MESSAGE_ID_REUSED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.MESSAGE_REQUEST_INVALID;

/** APP-facing message operations for the shared CallMe conversation. */
@Service
@Validated
public class CallmeMessageService {

    @Resource
    private CallmeContactService contactService;
    @Resource
    private CallmeConversationService conversationService;
    @Resource
    private CallmeMessageMapper messageMapper;

    public List<AppCallmeMessageRespVO> getMessageList(Long userId, Long contactId) {
        // Validate before querying messages so a foreign contact cannot be used
        // as a side channel to discover conversation data.
        contactService.validateOwnedContact(userId, contactId);
        return messageMapper.selectListByUserIdAndContactId(userId, contactId).stream()
                .sorted((left, right) -> {
                    if (left.getId() == null) return right.getId() == null ? 0 : 1;
                    if (right.getId() == null) return -1;
                    return Long.compare(left.getId(), right.getId());
                })
                .map(this::toResp)
                .toList();
    }

    /**
     * Sends a local SMS message and returns the persisted message immediately.
     * The idempotency key is scoped by user id by the database unique index.
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = DuplicateKeyException.class)
    public AppCallmeMessageRespVO sendMessage(Long userId, AppCallmeMessageSendReqVO reqVO) {
        CallmeAiContactDO contact = contactService.validateOwnedContact(userId, reqVO.getContactId());
        if (contact.getStatus() != null && !Objects.equals(contact.getStatus(), STATUS_ENABLED)) {
            throw ServiceExceptionUtil.exception(CONTACT_DISABLED);
        }
        if (!CallmeConstants.CHANNEL_SMS.equals(reqVO.getChannel())
                || !CallmeConstants.MESSAGE_TYPE_TEXT.equals(reqVO.getMessageType())) {
            throw ServiceExceptionUtil.exception(MESSAGE_REQUEST_INVALID);
        }

        CallmeMessageDO existing = messageMapper.selectByUserIdAndClientMessageId(
                userId, reqVO.getClientMessageId());
        if (existing != null) {
            if (!reqVO.getContactId().equals(existing.getContactId())) {
                throw ServiceExceptionUtil.exception(CLIENT_MESSAGE_ID_REUSED);
            }
            return toResp(existing);
        }

        LocalDateTime now = LocalDateTime.now();
        CallmeConversationDO conversation = conversationService.getOrCreateActiveConversation(
                userId, contact, CallmeConstants.CHANNEL_SMS);

        CallmeMessageDO message = new CallmeMessageDO();
        message.setAppId(contact.getAppId());
        message.setConversationId(conversation.getId());
        message.setContactId(contact.getId());
        message.setUserId(userId);
        message.setChannel(CallmeConstants.CHANNEL_SMS);
        message.setSenderType(CallmeConstants.SENDER_USER);
        message.setMessageType(CallmeConstants.MESSAGE_TYPE_TEXT);
        message.setClientMessageId(reqVO.getClientMessageId());
        message.setContent(reqVO.getContent());
        message.setDeliveryStatus(CallmeConstants.DELIVERY_PENDING);
        message.setSentAt(now);
        try {
            messageMapper.insert(message);
        } catch (DuplicateKeyException duplicate) {
            // The user retried concurrently with the same idempotency key.
            // DuplicateKeyException is excluded from rollback above so the
            // existing row can be read in this transaction and returned.
            CallmeMessageDO duplicateMessage = messageMapper.selectByUserIdAndClientMessageId(
                    userId, reqVO.getClientMessageId());
            if (duplicateMessage == null) {
                throw duplicate;
            }
            if (!reqVO.getContactId().equals(duplicateMessage.getContactId())) {
                throw ServiceExceptionUtil.exception(CLIENT_MESSAGE_ID_REUSED);
            }
            return toResp(duplicateMessage);
        }

        conversation.setLastChannel(CallmeConstants.CHANNEL_SMS);
        conversation.setLastMessageTime(now);
        conversationService.updateConversationLastMessage(conversation);
        return toResp(message);
    }

    public AppCallmeMessageRespVO toResp(CallmeMessageDO message) {
        AppCallmeMessageRespVO resp = new AppCallmeMessageRespVO();
        resp.setId(message.getId());
        resp.setConversationId(message.getConversationId());
        resp.setContactId(message.getContactId());
        resp.setChannel(message.getChannel());
        resp.setSenderType(message.getSenderType());
        resp.setMessageType(message.getMessageType());
        resp.setClientMessageId(message.getClientMessageId());
        resp.setContent(message.getContent());
        resp.setMetadata(message.getMetadata());
        resp.setDeliveryStatus(message.getDeliveryStatus());
        resp.setSentAt(message.getSentAt());
        return resp;
    }
}
