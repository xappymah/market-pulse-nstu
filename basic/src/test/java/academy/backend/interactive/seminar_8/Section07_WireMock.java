package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.GreetingClient;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/// # WireMock
///
/// ![](./doc-files/s07_wiremock.png)
///
/// WireMock - возможность создавать моки для http-сервисов.
///
class Section07_WireMock {

    private static final String PATH = "/api/greeting";

    /// `@RegisterExtension` подключает WireMock к JUnit.
    /// Динамический порт не даёт параллельным тестам мешать друг другу.
    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    /// `stubFor` задаёт ответ сервера, а `verify` проверяет путь, заголовки
    /// и число HTTP-запросов, которые действительно ушли в сеть.
    @Test
    void clientParsesResponseAndSendsAcceptHeader() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"message\":\"Hello!\"}")));

        String greeting = client().fetchGreeting();

        assertThat(greeting).isEqualTo("Hello!");
        wireMock.verify(1, getRequestedFor(urlEqualTo(PATH))
                .withHeader("Accept", equalTo("application/json")));
    }

    /// Можно даже симулировать технические проблемы на сервере.
    @Nested
    class ErrorScenarios {

        /// Ошибка сервера: `withStatus(500)`.
        @Test
        void serverErrorBecomesException() {
            wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(500)));

            assertThatThrownBy(() -> client().fetchGreeting())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("500");
        }

        /// Нечитаемый ответ: `withBody("not a json")`.
        @Test
        void malformedJsonBecomesException() {
            wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse()
                    .withStatus(200)
                    .withBody("not a json")));

            assertThatThrownBy(() -> client().fetchGreeting())
                    .isInstanceOf(IllegalStateException.class);
        }

        /// Таймаут: `withFixedDelay(1500)` превышает таймаут клиента.
        @Test
        void delayedResponseBecomesTimeoutException() {
            wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse()
                    .withStatus(200)
                    .withBody("{\"message\":\"Hello!\"}")
                    .withFixedDelay(1_500)));
            GreetingClient client = new GreetingClient(
                    "http://localhost:" + wireMock.getPort(), Duration.ofMillis(100));

            assertThatThrownBy(client::fetchGreeting)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Request failed");
        }

        /// Обрыв соединения: `withFault(Fault.CONNECTION_RESET_BY_PEER)`.
        @Test
        void brokenConnectionBecomesException() {
            wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse()
                    .withFault(Fault.CONNECTION_RESET_BY_PEER)));

            assertThatThrownBy(() -> client().fetchGreeting())
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    private static GreetingClient client() {
        return new GreetingClient("http://localhost:" + wireMock.getPort());
    }
}
