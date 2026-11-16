package academy.backend.market_pulse.client.impl;

import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.exception.TInvestApiException;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpClientErrorsTest {

    private static final String PATH = "/v1/instruments";

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @ParameterizedTest(name = "статус {0} -> TInvestApiException")
    @ValueSource(ints = {400, 401, 404, 429, 500, 502, 503})
    void unexpectedStatusIsReportedAsApiException(int status) {
        wireMock.stubFor(get(urlEqualTo(PATH))
                .willReturn(aResponse().withStatus(status).withBody("{}")));

        assertThatThrownBy(() -> client(Duration.ofSeconds(2)).fetchQuotes())
                .isInstanceOf(TInvestApiException.class)
                .hasMessageContaining(String.valueOf(status));
    }

    @ParameterizedTest(name = "нечитаемое тело [{0}] -> TInvestApiException")
    @ValueSource(strings = {"", "not a json", "{", "[{\"ticker\": }]", "{\"ticker\": \"AAA\"}"})
    void malformedBodyIsReportedAsApiException(String body) {
        wireMock.stubFor(get(urlEqualTo(PATH))
                .willReturn(aResponse().withStatus(200).withBody(body)));

        assertThatThrownBy(() -> client(Duration.ofSeconds(2)).fetchQuotes())
                .isInstanceOf(TInvestApiException.class);
    }

    @Test
    void responseSlowerThanTimeoutIsReportedAsApiException() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse()
                .withStatus(200)
                .withBody("[]")
                .withFixedDelay(1_500)));

        assertThatThrownBy(() -> client(Duration.ofMillis(300)).fetchQuotes())
                .isInstanceOf(TInvestApiException.class);
    }

    @Test
    void brokenConnectionIsReportedAsApiException() {
        wireMock.stubFor(get(urlEqualTo(PATH))
                .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        assertThatThrownBy(() -> client(Duration.ofSeconds(2)).fetchQuotes())
                .isInstanceOf(TInvestApiException.class);
    }

    private static HttpClientTInvestApiClient client(Duration requestTimeout) {
        return new HttpClientTInvestApiClient(new TInvestApiProperties(
                "http://localhost:" + wireMock.getPort(), Duration.ofSeconds(1), requestTimeout));
    }
}
