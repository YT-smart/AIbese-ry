package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.module.callme.controller.app.message.vo.AppCallmeMessageRespVO;
import cn.iocoder.yudao.module.callme.controller.app.message.vo.AppCallmeMessageSendReqVO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeMessageDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeMessageMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CallmeMessageServiceTest {

    @Mock
    private CallmeContactService contactService;
    @Mock
    private CallmeConversationService conversationService;
    @Mock
    private CallmeMessageMapper messageMapper;
    @InjectMocks
    private CallmeMessageService service;

    @Test
    void getMessageListRejectsForeignContact() {
        when(contactService.validateOwnedContact(7L, 99L)).thenThrow(new IllegalStateException("foreign"));

        assertThrows(RuntimeException.class, () -> service.getMessageList(7L, 99L));
        verifyNoInteractions(messageMapper);
    }

    @Test
    void sendMessageReusesActiveConversationAndMarksSmsChannel() {
        CallmeAiContactDO contact = contact(99L);
        CallmeConversationDO conversation = conversation(123L);
        when(contactService.validateOwnedContact(7L, 99L)).thenReturn(contact);
        when(messageMapper.selectByUserIdAndClientMessageId(7L, "m-1")).thenReturn(null);
        when(conversationService.getOrCreateActiveConversation(7L, contact, "sms"))
                .thenReturn(conversation);

        AppCallmeMessageRespVO response = service.sendMessage(7L, request(99L, "m-1", "hello"));

        assertEquals("hello", response.getContent());
        assertEquals(123L, response.getConversationId());
        verify(conversationService).getOrCreateActiveConversation(7L, contact, "sms");
        verify(conversationService).updateConversationLastMessage(conversation);
        ArgumentCaptor<CallmeMessageDO> captor = ArgumentCaptor.forClass(CallmeMessageDO.class);
        verify(messageMapper).insert(captor.capture());
        assertEquals("user", captor.getValue().getSenderType());
        assertEquals("sms", captor.getValue().getChannel());
        assertEquals("text", captor.getValue().getMessageType());
    }

    @Test
    void sendMessageIsIdempotentForSameUserAndClientId() {
        CallmeAiContactDO contact = contact(99L);
        CallmeMessageDO existing = new CallmeMessageDO();
        existing.setId(8L);
        existing.setContactId(99L);
        existing.setConversationId(123L);
        existing.setContent("already sent");
        when(contactService.validateOwnedContact(7L, 99L)).thenReturn(contact);
        when(messageMapper.selectByUserIdAndClientMessageId(7L, "m-1")).thenReturn(existing);

        AppCallmeMessageRespVO response = service.sendMessage(7L, request(99L, "m-1", "retry"));

        assertEquals(8L, response.getId());
        assertEquals("already sent", response.getContent());
        verifyNoInteractions(conversationService);
        verify(messageMapper, never()).insert(any());
    }

    @Test
    void sendMessageRejectsDisabledContact() {
        CallmeAiContactDO contact = contact(99L);
        contact.setStatus(1);
        when(contactService.validateOwnedContact(7L, 99L)).thenReturn(contact);

        assertThrows(RuntimeException.class, () -> service.sendMessage(7L, request(99L, "m-1", "blocked")));
        verifyNoInteractions(messageMapper, conversationService);
    }

    @Test
    void messageListDelegatesToContactScopedAscendingMapperQuery() {
        when(contactService.validateOwnedContact(7L, 99L)).thenReturn(contact(99L));
        CallmeMessageDO first = new CallmeMessageDO();
        first.setId(1L);
        first.setContent("first");
        CallmeMessageDO second = new CallmeMessageDO();
        second.setId(2L);
        second.setContent("second");
        when(messageMapper.selectListByUserIdAndContactId(7L, 99L)).thenReturn(List.of(first, second));

        List<AppCallmeMessageRespVO> result = service.getMessageList(7L, 99L);

        assertEquals(List.of(1L, 2L), result.stream().map(AppCallmeMessageRespVO::getId).toList());
        verify(messageMapper).selectListByUserIdAndContactId(7L, 99L);
    }

    private CallmeAiContactDO contact(Long id) {
        CallmeAiContactDO contact = new CallmeAiContactDO();
        contact.setId(id);
        contact.setAppId(1L);
        contact.setOwnerUserId(7L);
        return contact;
    }

    private CallmeConversationDO conversation(Long id) {
        CallmeConversationDO conversation = new CallmeConversationDO();
        conversation.setId(id);
        conversation.setUserId(7L);
        conversation.setContactId(99L);
        conversation.setStatus(0);
        return conversation;
    }

    private AppCallmeMessageSendReqVO request(Long contactId, String clientId, String content) {
        AppCallmeMessageSendReqVO req = new AppCallmeMessageSendReqVO();
        req.setContactId(contactId);
        req.setClientMessageId(clientId);
        req.setChannel("sms");
        req.setMessageType("text");
        req.setContent(content);
        return req;
    }
}
