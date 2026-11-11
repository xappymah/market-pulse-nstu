package academy.backend.interactive.seminar_7;

import academy.backend.interactive.seminar_7.Section06_HttpClients.DemoClientException;
import academy.backend.interactive.seminar_7.Section06_HttpClients.JdkJsonClient;
import academy.backend.interactive.seminar_7.server.JsonDemoServer;

import java.time.Duration;

/// # А если сервер не отвечает?
///
/// Сеть ненадёжна: запрос может не дойти, ответ — не вернуться вовремя,
/// сервер может ответить 4xx/5xx или прислать повреждённые данные.
///
/// # Что с этим обычно делают, основные паттерны:
/// - **Timeout** — не ждать ответ вечно, разумное ожидание.
/// - **Retry** — повторить идемпотентную операцию, например `GET`, или повторить в случае очевидной ошибки.
/// - **Circuit Breaker** — после серии сбоев временно не обращаться к сервису.
/// - **Fallback** — вернуть осмысленную замену, например последние данные из кеша.
public class Section09_NetworkFailures {

    static class FailureDemo {
        static void main() {
            try (JsonDemoServer server = new JsonDemoServer()) {
                showFailure(server, "error", Duration.ofSeconds(2));
                showFailure(server, "timeout", Duration.ofMillis(300));
            }
        }

        private static void showFailure(JsonDemoServer server, String scenario, Duration timeout) {
            System.out.println("\nСценарий: " + scenario);
            try {
                new JdkJsonClient(server.baseUrl(), timeout, scenario).fetch();
            } catch (DemoClientException e) {
                System.out.println(e.getMessage());
                if (e.getCause() != null) {
                    System.out.println("Причина: " + e.getCause().getClass().getSimpleName());
                }
            }
        }
    }
}
