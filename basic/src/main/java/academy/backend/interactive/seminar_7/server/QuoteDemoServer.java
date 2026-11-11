package academy.backend.interactive.seminar_7.server;

import com.github.tomakehurst.wiremock.WireMockServer;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/// HTTP-сервер, который возвращает список котировок.
public final class QuoteDemoServer implements AutoCloseable {

    public static final String INSTRUMENTS_PATH = "/v1/instruments";

    private static final String QUOTES_JSON = """
            [
              {"ticker":"SBER","name":"Сбербанк","type":"STOCK","currency":"RUB","price":250.00,"changePercent":1.20},
              {"ticker":"FXUS","name":"FinEx USA","type":"ETF","currency":"USD","price":6.85,"changePercent":0.90},
              {"ticker":"OFZ26233","name":"ОФЗ 26233","type":"BOND","currency":"RUB","price":780.00,"changePercent":-0.15}
            ]
            """;

    private final WireMockServer server = new WireMockServer(wireMockConfig().dynamicPort());

    public QuoteDemoServer() {
        server.start();
        server.stubFor(get(urlEqualTo(INSTRUMENTS_PATH)).willReturn(okJson(QUOTES_JSON)));
    }

    public String baseUrl() {
        return server.baseUrl();
    }

    @Override
    public void close() {
        server.stop();
    }
}
