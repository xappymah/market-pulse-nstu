package academy.backend.market_pulse.config;

import java.time.Duration;

public class TInvestApiProperties {

    private final String baseUrl;
    private final Duration connectTimeout;
    private final Duration requestTimeout;

    public TInvestApiProperties(String baseUrl, Duration connectTimeout, Duration requestTimeout) {
        this.baseUrl = baseUrl;
        this.connectTimeout = connectTimeout;
        this.requestTimeout = requestTimeout;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public Duration getRequestTimeout() {
        return requestTimeout;
    }
}
