package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallHistoryRespVO;
import cn.iocoder.yudao.module.callme.controller.app.call.vo.AppCallmeCallStartRespVO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeCallDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeConversationDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeNumberDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeCallMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeNumberMapper;
import cn.iocoder.yudao.module.callme.enums.CallmeConstants;
import cn.iocoder.yudao.module.callme.framework.voice.CallmeVoiceClient;
import cn.iocoder.yudao.module.callme.framework.voice.CallmeVoiceServiceException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_CALL_FAILED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_REMOTE_HANGUP;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_TIMEOUT;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_REASON_USER_HANGUP;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_CONNECTED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_DIALING;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_ENDED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_FAILED;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CALL_STATUS_RINGING;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.CHANNEL_VOICE;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.NUMBER_OWNER_CONTACT;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.NUMBER_TYPE_CONTACT;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.STATUS_ENABLED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CALL_REASON_INVALID;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CALL_START_FAILED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CALL_STATUS_INVALID;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CALL_NOT_EXISTS;

/** APP-facing call lifecycle and history operations. */
@Slf4j
@Service
@Validated
public class CallmeCallService {

    private static final Set<String> CONTROLLED_REASONS = Set.of(
            CALL_REASON_USER_HANGUP,
            CALL_REASON_CALL_FAILED,
            CALL_REASON_TIMEOUT,
            CALL_REASON_REMOTE_HANGUP,
            CallmeConstants.CALL_REASON_VOICE_SERVICE_UNAVAILABLE,
            CallmeConstants.CALL_REASON_VOICE_SERVICE_NOT_CONFIGURED,
            CallmeConstants.CALL_REASON_VOICE_SERVICE_INVALID_RESPONSE);

    @Resource
    private CallmeCallMapper callMapper;
    @Resource
    private CallmeContactService contactService;
    @Resource
    private CallmeNumberMapper numberMapper;
    @Resource
    private CallmeConversationService conversationService;
    @Resource
    private CallmeVoiceClient voiceClient;

    /**
     * Creates the local call row before asking Voice to allocate a LiveKit
     * room/token. A Voice failure is converted to a controlled error while the
     * failed call row is intentionally retained for history.
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = cn.iocoder.yudao.framework.common.exception.ServiceException.class)
    public AppCallmeCallStartRespVO startCall(Long userId, Long contactId) {
        CallmeAiContactDO contact = contactService.validateOwnedActiveContact(userId, contactId);
        CallmeNumberDO calleeNumber = validateContactNumber(contact);
        CallmeNumberDO callerNumber = numberMapper.selectActiveUserNumber(userId);
        if (callerNumber == null || isBlank(callerNumber.getNumberCode())) {
            throw exception(CALL_START_FAILED);
        }

        LocalDateTime now = LocalDateTime.now();
        CallmeConversationDO conversation = conversationService.getOrCreateActiveConversation(
                userId, contact, CHANNEL_VOICE);
        conversation.setLastChannel(CHANNEL_VOICE);
        conversation.setLastMessageTime(now);
        conversationService.updateConversationLastMessage(conversation);

        CallmeCallDO call = new CallmeCallDO();
        call.setAppId(contact.getAppId());
        call.setConversationId(conversation.getId());
        call.setUserId(userId);
        call.setContactId(contact.getId());
        call.setCallerNumber(callerNumber.getNumberCode());
        call.setCalleeNumber(calleeNumber.getNumberCode());
        call.setStatus(CALL_STATUS_DIALING);
        call.setStartedAt(now);
        callMapper.insert(call);

        CallmeVoiceClient.VoiceStartRequest voiceRequest = new CallmeVoiceClient.VoiceStartRequest(
                String.valueOf(call.getId()), String.valueOf(contact.getId()), contact.getDisplayName(),
                contact.getSpeakingStyle(), null);
        try {
            CallmeVoiceClient.VoiceStartResponse voiceResponse = voiceClient.start(voiceRequest);
            call.setLivekitRoomName(voiceResponse.roomName());
            call.setStatus(CALL_STATUS_RINGING);
            callMapper.updateById(call);
            AppCallmeCallStartRespVO response = new AppCallmeCallStartRespVO();
            response.setCallId(call.getId());
            response.setRoomName(voiceResponse.roomName());
            response.setToken(voiceResponse.token());
            response.setLivekitUrl(voiceResponse.livekitUrl());
            return response;
        } catch (CallmeVoiceServiceException voiceException) {
            call.setStatus(CALL_STATUS_FAILED);
            call.setEndedAt(LocalDateTime.now());
            call.setHangupReason(voiceException.getReason().getCode());
            callMapper.updateById(call);
            log.warn("CallMe Voice start unavailable, callId={}, reason={}",
                    call.getId(), voiceException.getReason().getCode());
            throw exception(CALL_START_FAILED);
        }
    }

    /** Marks a user-owned dialing/ringing call as connected. */
    @Transactional(rollbackFor = Exception.class)
    public AppCallmeCallHistoryRespVO connectCall(Long userId, Long callId) {
        CallmeCallDO call = getOwnedCallForUpdate(userId, callId);
        if (Objects.equals(call.getStatus(), CALL_STATUS_CONNECTED)) {
            return toResp(userId, call);
        }
        if (!Objects.equals(call.getStatus(), CALL_STATUS_DIALING)
                && !Objects.equals(call.getStatus(), CALL_STATUS_RINGING)) {
            throw exception(CALL_STATUS_INVALID);
        }
        call.setStatus(CALL_STATUS_CONNECTED);
        if (call.getConnectedAt() == null) {
            call.setConnectedAt(LocalDateTime.now());
        }
        callMapper.updateById(call);
        return toResp(userId, call);
    }

    /**
     * Ends a user-owned call. The database transition is committed even if the
     * best-effort Voice end request is unavailable.
     */
    @Transactional(rollbackFor = Exception.class)
    public AppCallmeCallHistoryRespVO endCall(Long userId, Long callId, String requestedReason) {
        CallmeCallDO call = getOwnedCallForUpdate(userId, callId);
        if (Objects.equals(call.getStatus(), CALL_STATUS_ENDED)
                || Objects.equals(call.getStatus(), CALL_STATUS_FAILED)) {
            return toResp(userId, call);
        }
        if (!isActiveStatus(call.getStatus())) {
            throw exception(CALL_STATUS_INVALID);
        }
        String reason = normalizeReason(requestedReason, CALL_REASON_USER_HANGUP);
        call.setStatus(CALL_STATUS_ENDED);
        call.setEndedAt(call.getEndedAt() == null ? LocalDateTime.now() : call.getEndedAt());
        call.setHangupReason(reason);
        callMapper.updateById(call);
        try {
            voiceClient.end(call.getId());
        } catch (RuntimeException voiceException) {
            // The local lifecycle is authoritative for the APP. Keep the
            // controlled reason in logs only and do not overwrite history.
            String voiceReason = voiceException instanceof CallmeVoiceServiceException serviceException
                    ? serviceException.getReason().getCode()
                    : CallmeConstants.CALL_REASON_VOICE_SERVICE_UNAVAILABLE;
            log.warn("CallMe Voice end unavailable, callId={}, reason={}",
                    call.getId(), voiceReason);
        }
        return toResp(userId, call);
    }

    /** Marks an active user-owned call as failed with a controlled reason. */
    @Transactional(rollbackFor = Exception.class)
    public AppCallmeCallHistoryRespVO failCall(Long userId, Long callId, String requestedReason) {
        CallmeCallDO call = getOwnedCallForUpdate(userId, callId);
        if (Objects.equals(call.getStatus(), CALL_STATUS_FAILED)
                || Objects.equals(call.getStatus(), CALL_STATUS_ENDED)) {
            return toResp(userId, call);
        }
        if (!isActiveStatus(call.getStatus())) {
            throw exception(CALL_STATUS_INVALID);
        }
        call.setStatus(CALL_STATUS_FAILED);
        call.setEndedAt(call.getEndedAt() == null ? LocalDateTime.now() : call.getEndedAt());
        call.setHangupReason(normalizeReason(requestedReason, CALL_REASON_CALL_FAILED));
        callMapper.updateById(call);
        return toResp(userId, call);
    }

    public List<AppCallmeCallHistoryRespVO> getCallHistory(Long userId) {
        return callMapper.selectListByUserId(userId).stream()
                .sorted((left, right) -> {
                    if (left.getStartedAt() == null && right.getStartedAt() != null) return 1;
                    if (left.getStartedAt() != null && right.getStartedAt() == null) return -1;
                    if (left.getStartedAt() != null) {
                        int byTime = right.getStartedAt().compareTo(left.getStartedAt());
                        if (byTime != 0) return byTime;
                    }
                    if (left.getId() == null) return right.getId() == null ? 0 : 1;
                    if (right.getId() == null) return -1;
                    return Long.compare(right.getId(), left.getId());
                })
                .map(call -> toResp(userId, call))
                .toList();
    }

    /** Package-visible for source-level tests and history mapping. */
    AppCallmeCallHistoryRespVO toResp(Long userId, CallmeCallDO call) {
        AppCallmeCallHistoryRespVO resp = new AppCallmeCallHistoryRespVO();
        resp.setId(call.getId());
        resp.setConversationId(call.getConversationId());
        resp.setContactId(call.getContactId());
        resp.setCallerNumber(call.getCallerNumber());
        resp.setCalleeNumber(call.getCalleeNumber());
        resp.setLivekitRoomName(call.getLivekitRoomName());
        resp.setStatus(call.getStatus());
        resp.setStartedAt(call.getStartedAt());
        resp.setConnectedAt(call.getConnectedAt());
        resp.setEndedAt(call.getEndedAt());
        resp.setDurationSeconds(durationSeconds(call));
        resp.setHangupReason(call.getHangupReason());
        resp.setTranscriptSummary(call.getTranscriptSummary());
        CallmeAiContactDO contact = contactService.findOwnedContact(userId, call.getContactId());
        if (contact != null) {
            resp.setContactDisplayName(contact.getDisplayName());
            resp.setContactAvatarUrl(contact.getAvatarUrl());
        }
        return resp;
    }

    private CallmeCallDO getOwnedCallForUpdate(Long userId, Long callId) {
        CallmeCallDO call = callMapper.selectByIdAndUserIdForUpdate(callId, userId);
        if (call == null) {
            throw exception(CALL_NOT_EXISTS);
        }
        return call;
    }

    private CallmeNumberDO validateContactNumber(CallmeAiContactDO contact) {
        if (contact.getNumberId() == null) {
            throw exception(CALL_START_FAILED);
        }
        CallmeNumberDO number = numberMapper.selectById(contact.getNumberId());
        if (number == null || !Objects.equals(number.getStatus(), STATUS_ENABLED)
                || !Objects.equals(number.getNumberType(), NUMBER_TYPE_CONTACT)
                || !Objects.equals(number.getAssignedOwnerType(), NUMBER_OWNER_CONTACT)
                || !Objects.equals(number.getAssignedOwnerId(), contact.getId())
                || isBlank(number.getNumberCode())) {
            throw exception(CALL_START_FAILED);
        }
        return number;
    }

    private boolean isActiveStatus(Integer status) {
        return Objects.equals(status, CALL_STATUS_DIALING)
                || Objects.equals(status, CALL_STATUS_RINGING)
                || Objects.equals(status, CALL_STATUS_CONNECTED);
    }

    private String normalizeReason(String requestedReason, String defaultReason) {
        if (requestedReason == null || requestedReason.trim().isEmpty()) {
            return defaultReason;
        }
        String normalized = requestedReason.trim();
        if (!CONTROLLED_REASONS.contains(normalized)) {
            throw exception(CALL_REASON_INVALID);
        }
        return normalized;
    }

    private Long durationSeconds(CallmeCallDO call) {
        if (call.getConnectedAt() == null || call.getEndedAt() == null) {
            return null;
        }
        long seconds = Duration.between(call.getConnectedAt(), call.getEndedAt()).getSeconds();
        return seconds < 0 ? null : seconds;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
