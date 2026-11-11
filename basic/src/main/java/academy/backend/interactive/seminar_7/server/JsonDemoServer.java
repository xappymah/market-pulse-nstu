package academy.backend.interactive.seminar_7.server;

import com.github.tomakehurst.wiremock.WireMockServer;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/// HTTP-сервер с одним JSON-ответом и сценариями сетевых сбоев.
public final class JsonDemoServer implements AutoCloseable {

    public static final String HELLO_PATH = "/demo/hello";
    public static final String SCENARIO_HEADER = "X-Mock-Scenario";

    private static final String HELLO_JSON = "{\"message\":\"Привет, Java!\",\"number\":42}";

    private final WireMockServer server = new WireMockServer(wireMockConfig().dynamicPort());

    public JsonDemoServer() {
        server.start();
        server.stubFor(get(urlEqualTo(HELLO_PATH))
                .withHeader(SCENARIO_HEADER, equalTo("error"))
                .atPriority(1)
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"message\":\"Сервис недоступен\"}")));
        server.stubFor(get(urlEqualTo(HELLO_PATH))
                .withHeader(SCENARIO_HEADER, equalTo("timeout"))
                .atPriority(1)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(HELLO_JSON)
                        .withFixedDelay(1_500)));
        server.stubFor(get(urlEqualTo(HELLO_PATH))
                .atPriority(10)
                .willReturn(okJson(HELLO_JSON)));
    }

    public String baseUrl() {
        return server.baseUrl();
    }

    @Override
    public void close() {
        server.stop();
    }
}
