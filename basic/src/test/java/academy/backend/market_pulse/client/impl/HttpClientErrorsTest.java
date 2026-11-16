package academy.backend.market_pulse.client.impl;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Самостоятельная работа")
class HttpClientErrorsTest {

    // Поднять WireMock на динамическом порту и создать клиента с таймаутом из теста.
    // Статусы объединить через @ParameterizedTest и @ValueSource.
    @Test
    void unexpectedStatusIsReportedAsApiException() {
        // TODO: статусы 400, 401, 404, 429, 500, 502, 503 -> TInvestApiException с кодом статуса.
    }

    // Нечитаемые тела объединить через @ParameterizedTest и @ValueSource.
    @Test
    void malformedBodyIsReportedAsApiException() {
        // TODO: пустое тело, не JSON, оборванный JSON и объект вместо массива -> TInvestApiException.
    }

    @Test
    void responseSlowerThanTimeoutIsReportedAsApiException() {
        // TODO: ответ с задержкой 1500 мс и таймаутом клиента 300 мс -> TInvestApiException.
    }

    @Test
    void brokenConnectionIsReportedAsApiException() {
        // TODO: Fault.CONNECTION_RESET_BY_PEER -> TInvestApiException.
    }
}
