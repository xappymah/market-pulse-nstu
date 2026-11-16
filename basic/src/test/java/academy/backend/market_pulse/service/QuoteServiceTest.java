package academy.backend.market_pulse.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Пишем вживую на семинаре")
class QuoteServiceTest {

    // Подключить MockitoExtension и замокать внешний QuoteSource через @Mock.
    @Test
    void repeatedRequestIsServedFromCache() {
        // TODO: два запроса AAA перед processAll -> один source.fetch("AAA"), в кеше есть котировка.
        // TODO: задать ответ через when(...).thenReturn(...), проверить через verify(..., times(1)).
    }

    @Test
    void tickerIsNormalizedBeforeCallingSource() {
        // TODO: запрос "aaa" приводит к source.fetch("AAA"), а cached("aaa") находит результат.
    }

    @Test
    void unknownTickerIsNotCached() {
        // TODO: Optional.empty() от источника -> cached("XXXX") пустой.
    }

    @Test
    void nothingIsRequestedUntilProcessAll() {
        // TODO: request("AAA") без processAll не вызывает источник вообще.
    }
}
