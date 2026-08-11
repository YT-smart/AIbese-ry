package cn.iocoder.yudao.module.callme.framework.voice;

import cn.iocoder.yudao.module.callme.framework.voice.config.CallmeVoiceProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CallmeVoiceClientTest {

    @Test
    void timeoutConfigurationIsFiniteAndClamped() {
        CallmeVoiceProperties properties = new CallmeVoiceProperties();
        properties.setConnectTimeoutMs(-10);
        properties.setReadTimeoutMs(999_999);

        assertEquals(1, properties.normalizedConnectTimeoutMs());
        assertEquals(60_000, properties.normalizedReadTimeoutMs());
    }

    @Test
    void missingBaseUrlDoesNotBreakBeanConstruction() {
        CallmeVoiceProperties properties = new CallmeVoiceProperties();
        CallmeVoiceClient client = new CallmeVoiceClient(properties, RestClient.builder());

        assertThrows(CallmeVoiceServiceException.class, () -> client.start(
                new CallmeVoiceClient.VoiceStartRequest("1", "2", "Alice", null, null)));
    }
}
