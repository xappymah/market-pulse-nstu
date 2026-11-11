package academy.backend.interactive.seminar_7;

import academy.backend.interactive.seminar_7.server.JsonDemoServer;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Feign;
import feign.Headers;
import feign.Request;
import feign.RequestLine;
import feign.jackson.JacksonDecoder;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/// # Три способа написать HTTP-клиента (из тысяч)
///
/// Сервер возвращает JSON: `{"message":"Привет, Java!","number":42}`.
/// Отправим запрос и преобразуем ответ в `DemoResponse`.
///
/// - `HttpClient` — стандартная библиотека, запрос и разбор ответа описываем вручную.
/// - Feign — декларативный интерфейс, реализацию генерирует библиотека.
/// - OkHttp — ручной запрос плюс контроль таймаутов, перехватчиков и пула соединений.
///
/// Во всех случаях HTTP-клиент создаётся один раз и переиспользуется.
public class Section06_HttpClients {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    record DemoResponse(String message, int number) {
    }

    interface JsonClient {
        DemoResponse fetch();
    }

    static class DemoClientException extends RuntimeException {
        DemoClientException(String message) {
            super(message);
        }

        DemoClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /// ## HttpClient: императивный клиент из JDK
    static class JdkJsonClient implements JsonClient {
        private final HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(1))
                .build();
        private final String baseUrl;
        private final Duration requestTimeout;
        private final String scenario;

        JdkJsonClient(String baseUrl, Duration requestTimeout) {
            this(baseUrl, requestTimeout, null);
        }

        JdkJsonClient(String baseUrl, Duration requestTimeout, String scenario) {
            this.baseUrl = baseUrl;
            this.requestTimeout = requestTimeout;
            this.scenario = scenario;
        }

        @Override
        public DemoResponse fetch() {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + JsonDemoServer.HELLO_PATH))
                    .timeout(requestTimeout)
                    .header("Accept", "application/json")
                    .GET();
            if (scenario != null) {
                requestBuilder.header(JsonDemoServer.SCENARIO_HEADER, scenario);
            }

            try {
                HttpResponse<String> response = client.send(
                        requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) {
                    throw new DemoClientException("Неожиданный HTTP-статус: " + response.statusCode());
                }
                return OBJECT_MAPPER.readValue(response.body(), DemoResponse.class);
            } catch (IOException e) {
                throw new DemoClientException("Сетевой запрос не выполнен: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new DemoClientException("Сетевой запрос прерван", e);
            }
        }
    }

    /// ## Feign: описываем контракт, а не процесс отправки запроса
    static class FeignJsonClient implements JsonClient {
        private interface DemoApi {
            @RequestLine("GET " + JsonDemoServer.HELLO_PATH)
            @Headers("Accept: application/json")
            DemoResponse fetch();
        }

        private final DemoApi api;

        FeignJsonClient(String baseUrl, Duration requestTimeout) {
            this.api = Feign.builder()
                    .decoder(new JacksonDecoder(OBJECT_MAPPER))
                    .options(new Request.Options(
                            1, TimeUnit.SECONDS,
                            requestTimeout.toMillis(), TimeUnit.MILLISECONDS,
                            true))
                    .target(DemoApi.class, baseUrl);
        }

        @Override
        public DemoResponse fetch() {
            return api.fetch();
        }
    }

    /// ## OkHttp: собираем запрос сами и обязательно закрываем ответ
    static class OkHttpJsonClient implements JsonClient {
        private final OkHttpClient client;
        private final String baseUrl;

        OkHttpJsonClient(String baseUrl, Duration requestTimeout) {
            this.baseUrl = baseUrl;
            this.client = new OkHttpClient.Builder()
                    .connectTimeout(1, TimeUnit.SECONDS)
                    .readTimeout(requestTimeout.toMillis(), TimeUnit.MILLISECONDS)
                    .build();
        }

        @Override
        public DemoResponse fetch() {
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(baseUrl + JsonDemoServer.HELLO_PATH)
                    .header("Accept", "application/json")
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new DemoClientException("Неожиданный HTTP-статус: " + response.code());
                }
                ResponseBody body = response.body();
                if (body == null) {
                    throw new DemoClientException("Сервер вернул пустое тело");
                }
                return OBJECT_MAPPER.readValue(body.string(), DemoResponse.class);
            } catch (IOException e) {
                throw new DemoClientException("OkHttp не получил ответ: " + e.getMessage(), e);
            }
        }
    }

    static class AllClientsDemo {
        static void main() {
            try (JsonDemoServer server = new JsonDemoServer()) {
                Duration timeout = Duration.ofSeconds(2);
                List<JsonClient> clients = List.of(
                        new JdkJsonClient(server.baseUrl(), timeout),
                        new FeignJsonClient(server.baseUrl(), timeout),
                        new OkHttpJsonClient(server.baseUrl(), timeout));

                for (JsonClient client : clients) {
                    System.out.println(client.getClass().getSimpleName() + ": " + client.fetch());
                }
            }
        }
    }
}
