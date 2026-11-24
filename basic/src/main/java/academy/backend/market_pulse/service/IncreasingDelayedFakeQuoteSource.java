package academy.backend.market_pulse.service;

import academy.backend.market_pulse.model.Quote;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Заглушка внешнего источника котировок с искусственной задержкой, которая растёт от количества одновременных запросов.
 */
public class IncreasingDelayedFakeQuoteSource implements QuoteSource {
    private final AtomicInteger simultaneousFetchCounter = new AtomicInteger(0);
    private final Map<String, Quote> data;

    public IncreasingDelayedFakeQuoteSource(Map<String, Quote> data) {
        this.data = data;
    }

    @Override
    public Optional<Quote> fetch(String ticker) {
        try {
            int c = simultaneousFetchCounter.incrementAndGet();
            long delay = c < 5 ? 100L : c * 100L;
            System.out.println("-- Запрошена котировка:" + ticker + ", задержка: " + delay);
            Thread.sleep(delay);
            simultaneousFetchCounter.decrementAndGet();
        } catch (InterruptedException e) {
        }
        return Optional.ofNullable(data.get(ticker.toUpperCase()));
    }

    @Override
    public List<String> listTickers() {
        return data.keySet().stream().toList();
    }
}