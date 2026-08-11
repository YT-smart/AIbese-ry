package cn.iocoder.yudao.module.callme.framework.voice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Runtime configuration for the independent Voice service. */
@Data
@Component
@ConfigurationProperties(prefix = "callme.voice")
public class CallmeVoiceProperties {

    private static final int DEFAULT_CONNECT_TIMEOUT_MS = 5_000;
    private static final int DEFAULT_READ_TIMEOUT_MS = 15_000;
    private static final int MAX_TIMEOUT_MS = 60_000;

    /** Empty by default so a deployment must explicitly opt into Voice. */
    private String baseUrl;

    /** Optional deployment-injected bearer token; never checked into source. */
    private String apiToken;

    /** Connection timeout; values are clamped to a finite safe upper bound. */
    private Integer connectTimeoutMs = DEFAULT_CONNECT_TIMEOUT_MS;

    /** Read timeout; values are clamped to a finite safe upper bound. */
    private Integer readTimeoutMs = DEFAULT_READ_TIMEOUT_MS;

    public boolean isConfigured() {
        return baseUrl != null && !baseUrl.trim().isEmpty();
    }

    public String normalizedBaseUrl() {
        return baseUrl == null ? "" : baseUrl.trim().replaceAll("/+$", "");
    }

    public int normalizedConnectTimeoutMs() {
        return bounded(connectTimeoutMs, DEFAULT_CONNECT_TIMEOUT_MS);
    }

    public int normalizedReadTimeoutMs() {
        return bounded(readTimeoutMs, DEFAULT_READ_TIMEOUT_MS);
    }

    private int bounded(Integer value, int defaultValue) {
        int configured = value == null ? defaultValue : value;
        return Math.min(MAX_TIMEOUT_MS, Math.max(1, configured));
    }
}
