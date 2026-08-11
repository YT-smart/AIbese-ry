package cn.iocoder.yudao.module.callme.framework.voice;

import cn.iocoder.yudao.module.callme.framework.voice.config.CallmeVoiceProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Thin HTTP client for the independent Python Voice service.
 *
 * <p>This client only asks Voice to create/end a media call. Java does not
 * mint LiveKit tokens, create rooms, or handle media.</p>
 */
@Slf4j
@Component
public class CallmeVoiceClient {

    private final CallmeVoiceProperties properties;
    private final RestClient restClient;

    public CallmeVoiceClient(CallmeVoiceProperties properties) {
        this(properties, RestClient.builder());
    }

    CallmeVoiceClient(CallmeVoiceProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        // Keep construction safe when the optional Voice endpoint is not yet
        // configured. RestClient only needs a base URL when a request is sent;
        // ensureConfigured() below turns an omitted endpoint into a controlled
        // application error at call time.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.normalizedConnectTimeoutMs());
        requestFactory.setReadTimeout(properties.normalizedReadTimeoutMs());
        RestClient.Builder configured = builder.requestFactory(requestFactory);
        if (properties.isConfigured()) {
            configured = configured.baseUrl(properties.normalizedBaseUrl());
        }
        if (properties.getApiToken() != null && !properties.getApiToken().trim().isEmpty()) {
            configured = configured.defaultHeaders(headers ->
                    headers.setBearerAuth(properties.getApiToken().trim()));
        }
        this.restClient = configured.build();
    }

    public VoiceStartResponse start(VoiceStartRequest request) {
        ensureConfigured();
        try {
            VoiceStartResponse response = restClient.post()
                    .uri("/api/calls")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(VoiceStartResponse.class);
            if (response == null || response.callId() == null || response.roomName() == null
                    || response.roomName().isBlank() || response.token() == null || response.token().isBlank()
                    || response.livekitUrl() == null || response.livekitUrl().isBlank()) {
                throw new CallmeVoiceServiceException(CallmeVoiceFailureReason.INVALID_RESPONSE);
            }
            if (!request.callId().equals(response.callId())) {
                throw new CallmeVoiceServiceException(CallmeVoiceFailureReason.INVALID_RESPONSE);
            }
            return response;
        } catch (CallmeVoiceServiceException exception) {
            throw exception;
        } catch (RestClientException exception) {
            log.warn("CallMe Voice start request failed: {}", exception.getClass().getSimpleName());
            throw new CallmeVoiceServiceException(CallmeVoiceFailureReason.UNAVAILABLE);
        }
    }

    public void end(Long callId) {
        ensureConfigured();
        try {
            restClient.post()
                    .uri("/api/calls/{callId}/end", callId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            log.warn("CallMe Voice end request failed: {}", exception.getClass().getSimpleName());
            throw new CallmeVoiceServiceException(CallmeVoiceFailureReason.UNAVAILABLE);
        }
    }

    private void ensureConfigured() {
        if (!properties.isConfigured()) {
            throw new CallmeVoiceServiceException(CallmeVoiceFailureReason.NOT_CONFIGURED);
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record VoiceStartRequest(String callId, String contactId, String contactName,
                                    String prompt, String voice) {
    }

    public record VoiceStartResponse(String callId, String roomName, String token, String livekitUrl) {
    }
}
