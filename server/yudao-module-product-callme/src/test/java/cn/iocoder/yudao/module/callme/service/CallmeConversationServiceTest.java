package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeConversationMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeMessageMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeNumberMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CallmeConversationServiceTest {

    @Mock
    private CallmeConversationMapper conversationMapper;
    @Mock
    private CallmeMessageMapper messageMapper;
    @Mock
    private CallmeContactService contactService;
    @Mock
    private CallmeNumberMapper numberMapper;
    @InjectMocks
    private CallmeConversationService service;

    @Test
    void createsConversationWithRequestedChannel() {
        CallmeAiContactDO contact = contact(99L);
        when(conversationMapper.selectActiveForUpdate(7L, 99L)).thenReturn(null);
        when(conversationMapper.selectActiveByUserIdAndContactId(7L, 99L)).thenReturn(null);

        CallmeConversationDO result = service.getOrCreateActiveConversation(7L, contact, "voice");

        ArgumentCaptor<CallmeConversationDO> captor = ArgumentCaptor.forClass(CallmeConversationDO.class);
        verify(conversationMapper).insert(captor.capture());
        assertEquals("voice", captor.getValue().getLastChannel());
        assertEquals(7L, result.getUserId());
        assertEquals(99L, result.getContactId());
    }

    @Test
    void duplicateActiveConversationReturnsWinner() {
        CallmeAiContactDO contact = contact(99L);
        CallmeConversationDO winner = new CallmeConversationDO();
        winner.setId(123L);
        when(conversationMapper.selectActiveForUpdate(7L, 99L)).thenReturn(null, winner);
        when(conversationMapper.selectActiveByUserIdAndContactId(7L, 99L)).thenReturn(null);
        doThrow(new DuplicateKeyException("active conversation race"))
                .when(conversationMapper).insert(any(CallmeConversationDO.class));

        CallmeConversationDO result = service.getOrCreateActiveConversation(7L, contact, "sms");

        assertEquals(123L, result.getId());
        verify(conversationMapper).selectActiveForUpdate(7L, 99L);
    }

    private CallmeAiContactDO contact(Long id) {
        CallmeAiContactDO contact = new CallmeAiContactDO();
        contact.setId(id);
        contact.setAppId(1L);
        return contact;
    }
}
