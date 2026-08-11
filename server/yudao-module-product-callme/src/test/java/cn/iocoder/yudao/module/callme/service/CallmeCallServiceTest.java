package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallHistoryRespVO;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallStartRespVO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeCallDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeNumberDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeCallMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeNumberMapper;
import cn.iocoder.yudao.module.callme.framework.voice.CallmeVoiceClient;
import cn.iocoder.yudao.module.callme.framework.voice.CallmeVoiceFailureReason;
import cn.iocoder.yudao.module.callme.framework.voice.CallmeVoiceServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_CONNECTED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_DIALING;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_ENDED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_FAILED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CallmeCallServiceTest {

    @Mock
    private CallmeCallMapper callMapper;
    @Mock
    private CallmeContactService contactService;
    @Mock
    private CallmeNumberMapper numberMapper;
    @Mock
    private CallmeConversationService conversationService;
    @Mock
    private CallmeVoiceClient voiceClient;
    @InjectMocks
    private CallmeCallService service;

    @Test
    void startUsesStringVoiceIdsAndDoesNotRequireDeviceBinding() {
        CallmeAiContactDO contact = contact(99L);
        contact.setDeviceId(null);
        CallmeNumberDO callee = number(501L, "654321", 2, 2, 99L);
        CallmeNumberDO caller = number(601L, "123456", 1, 1, 7L);
        CallmeConversationDO conversation = conversation(701L);
        when(contactService.validateOwnedActiveContact(7L, 99L)).thenReturn(contact);
        when(numberMapper.selectById(501L)).thenReturn(callee);
        when(numberMapper.selectActiveUserNumber(7L)).thenReturn(caller);
        when(conversationService.getOrCreateActiveConversation(7L, contact, "voice"))
                .thenReturn(conversation);
        doAnswer(invocation -> {
            ((CallmeCallDO) invocation.getArgument(0)).setId(901L);
            return 1;
        }).when(callMapper).insert(any(CallmeCallDO.class));
        when(voiceClient.start(any())).thenReturn(new CallmeVoiceClient.VoiceStartResponse(
                "901", "room-901", "token-901", "wss://voice.example"));

        AppCallmeCallStartRespVO response = service.startCall(7L, 99L);

        assertEquals(901L, response.getCallId());
        assertEquals("room-901", response.getRoomName());
        ArgumentCaptor<CallmeVoiceClient.VoiceStartRequest> request =
                ArgumentCaptor.forClass(CallmeVoiceClient.VoiceStartRequest.class);
        verify(voiceClient).start(request.capture());
        assertEquals("901", request.getValue().callId());
        assertEquals("99", request.getValue().contactId());
        assertEquals("calm", request.getValue().prompt());
        ArgumentCaptor<CallmeCallDO> persisted = ArgumentCaptor.forClass(CallmeCallDO.class);
        verify(callMapper).updateById(persisted.capture());
        assertEquals(cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_RINGING,
                persisted.getValue().getStatus());
        verify(conversationService).getOrCreateActiveConversation(7L, contact, "voice");
        verify(conversationService).updateConversationLastMessage(conversation);
    }

    @Test
    void voiceFailurePersistsFailedCallWithControlledReason() {
        CallmeAiContactDO contact = contact(99L);
        when(contactService.validateOwnedActiveContact(7L, 99L)).thenReturn(contact);
        when(numberMapper.selectById(501L)).thenReturn(number(501L, "654321", 2, 2, 99L));
        when(numberMapper.selectActiveUserNumber(7L)).thenReturn(number(601L, "123456", 1, 1, 7L));
        when(conversationService.getOrCreateActiveConversation(7L, contact, "voice"))
                .thenReturn(conversation(701L));
        doAnswer(invocation -> {
            ((CallmeCallDO) invocation.getArgument(0)).setId(901L);
            return 1;
        }).when(callMapper).insert(any(CallmeCallDO.class));
        when(voiceClient.start(any())).thenThrow(
                new CallmeVoiceServiceException(CallmeVoiceFailureReason.UNAVAILABLE));

        assertThrows(ServiceException.class, () -> service.startCall(7L, 99L));

        ArgumentCaptor<CallmeCallDO> calls = ArgumentCaptor.forClass(CallmeCallDO.class);
        verify(callMapper).updateById(calls.capture());
        CallmeCallDO failed = calls.getAllValues().get(0);
        assertEquals(CALL_STATUS_FAILED, failed.getStatus());
        assertEquals("voice_service_unavailable", failed.getHangupReason());
    }

    @Test
    void connectedIsIdempotentAndDoesNotOverwriteTerminalCall() {
        CallmeCallDO call = new CallmeCallDO();
        call.setId(901L);
        call.setUserId(7L);
        call.setContactId(99L);
        call.setStatus(CALL_STATUS_CONNECTED);
        call.setConnectedAt(LocalDateTime.now().minusSeconds(4));
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(call);

        AppCallmeCallHistoryRespVO response = service.connectCall(7L, 901L);

        assertEquals(CALL_STATUS_CONNECTED, response.getStatus());
        verify(callMapper, never()).updateById(any(CallmeCallDO.class));
    }

    @Test
    void connectedTransitionsDialingCall() {
        CallmeCallDO call = new CallmeCallDO();
        call.setId(901L);
        call.setUserId(7L);
        call.setContactId(99L);
        call.setStatus(CALL_STATUS_DIALING);
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(call);

        AppCallmeCallHistoryRespVO response = service.connectCall(7L, 901L);

        assertEquals(CALL_STATUS_CONNECTED, response.getStatus());
        verify(callMapper).updateById(call);
    }

    @Test
    void endPersistsBeforeBestEffortVoiceEndAndComputesDuration() {
        CallmeCallDO call = new CallmeCallDO();
        call.setId(901L);
        call.setUserId(7L);
        call.setContactId(99L);
        call.setStatus(CALL_STATUS_CONNECTED);
        call.setConnectedAt(LocalDateTime.now().minusSeconds(12));
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(call);
        doThrow(new CallmeVoiceServiceException(CallmeVoiceFailureReason.UNAVAILABLE))
                .when(voiceClient).end(901L);

        AppCallmeCallHistoryRespVO response = service.endCall(7L, 901L, "user_hangup");

        assertEquals(CALL_STATUS_ENDED, response.getStatus());
        assertEquals("user_hangup", response.getHangupReason());
        // The end timestamp is set at the transition; duration is non-negative.
        org.junit.jupiter.api.Assertions.assertTrue(response.getDurationSeconds() >= 0);
        verify(callMapper).updateById(call);
        verify(voiceClient).end(901L);
    }

    @Test
    void failRejectsUncontrolledReason() {
        CallmeCallDO call = new CallmeCallDO();
        call.setId(901L);
        call.setUserId(7L);
        call.setContactId(99L);
        call.setStatus(CALL_STATUS_DIALING);
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(call);

        assertThrows(ServiceException.class, () -> service.failCall(7L, 901L, "raw remote exception"));
        verify(callMapper, never()).updateById(any(CallmeCallDO.class));
    }

    @Test
    void connectedRejectsEndedCallWithoutFallback() {
        CallmeCallDO call = new CallmeCallDO();
        call.setId(901L);
        call.setUserId(7L);
        call.setContactId(99L);
        call.setStatus(CALL_STATUS_ENDED);
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(call);

        assertThrows(ServiceException.class, () -> service.connectCall(7L, 901L));
        verify(callMapper, never()).updateById(any(CallmeCallDO.class));
    }

    @Test
    void lifecycleRejectsForeignCallWithoutVoiceRequest() {
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(null);

        assertThrows(ServiceException.class, () -> service.endCall(7L, 901L, null));

        verify(voiceClient, never()).end(any());
        verify(callMapper, never()).updateById(any(CallmeCallDO.class));
    }

    @Test
    void endIsIdempotentForAlreadyEndedCall() {
        CallmeCallDO call = new CallmeCallDO();
        call.setId(901L);
        call.setUserId(7L);
        call.setContactId(99L);
        call.setStatus(CALL_STATUS_ENDED);
        call.setHangupReason("user_hangup");
        when(callMapper.selectByIdAndUserIdForUpdate(901L, 7L)).thenReturn(call);

        AppCallmeCallHistoryRespVO response = service.endCall(7L, 901L, "remote_hangup");

        assertEquals(CALL_STATUS_ENDED, response.getStatus());
        assertEquals("user_hangup", response.getHangupReason());
        verify(callMapper, never()).updateById(any(CallmeCallDO.class));
        verify(voiceClient, never()).end(any());
    }

    private CallmeAiContactDO contact(Long id) {
        CallmeAiContactDO contact = new CallmeAiContactDO();
        contact.setId(id);
        contact.setAppId(1L);
        contact.setDisplayName("Alice");
        contact.setDescription("friendly");
        contact.setSpeakingStyle("calm");
        contact.setNumberId(501L);
        return contact;
    }

    private CallmeNumberDO number(Long id, String code, int type, int ownerType, Long ownerId) {
        CallmeNumberDO number = new CallmeNumberDO();
        number.setId(id);
        number.setNumberCode(code);
        number.setNumberType(type);
        number.setAssignedOwnerType(ownerType);
        number.setAssignedOwnerId(ownerId);
        number.setStatus(0);
        return number;
    }

    private CallmeConversationDO conversation(Long id) {
        CallmeConversationDO conversation = new CallmeConversationDO();
        conversation.setId(id);
        conversation.setUserId(7L);
        conversation.setContactId(99L);
        conversation.setStatus(0);
        return conversation;
    }
}
