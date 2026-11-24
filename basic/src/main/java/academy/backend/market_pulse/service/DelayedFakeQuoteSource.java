package academy.backend.market_pulse.service;

import academy.backend.market_pulse.model.Quote;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.random.RandomGenerator;

/**
 * Заглушка внешнего источника котировок с искусственной задержкой.
 */
public class DelayedFakeQuoteSource implements QuoteSource {
    private final Map<String, Quote> data;

    public DelayedFakeQuoteSource(Map<String, Quote> data) {
        this.data = data;
    }

    @Override
    public Optional<Quote> fetch(String ticker) {
        System.out.println("-- Запрошена котировка:" + ticker);
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
        }
        return Optional.ofNullable(data.get(ticker.toUpperCase()));
    }

    @Override
    public List<String> listTickers() {
        return data.keySet().stream().toList();
    }
}