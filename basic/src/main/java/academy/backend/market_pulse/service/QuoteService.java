package academy.backend.market_pulse.service;

import academy.backend.market_pulse.model.Quote;

import java.util.*;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

/**
 * Обработка пользовательских запросов котировок. Запросы копятся в очереди {@link Queue} и
 * обрабатываются по порядку поступления (FIFO); полученные котировки складываются в кеш {@link Map},
 * чтобы повторный запрос не ходил к источнику снова. Разделение «положить запрос» и «обработать» —
 * заготовка под асинхронную обработку (см. «План семинара.md», семинар 5, этап 4).
 */
public class QuoteService {

    private final QuoteSource source;
    private final Queue<String> pending = new ArrayDeque<>();
    private final Map<String, Quote> cache = new ConcurrentHashMap<>();

    public QuoteService(QuoteSource source) {
        this.source = source;
    }

    public void request(String ticker) {
        pending.offer(ticker.toUpperCase());
    }

    public void processAll() {
        CyclicBarrier barrier = new CyclicBarrier(pending.size() + 1);
        Semaphore sema = new Semaphore(4);
        while (!pending.isEmpty()) {
            String ticker = pending.poll();
            if (cache.containsKey(ticker)) {
                continue;
            }

            new Thread(() -> {
                try {
                    sema.acquire();
                    source.fetch(ticker).ifPresent(quote -> cache.put(ticker, quote));
                    sema.release();
                    barrier.await();
                } catch (InterruptedException | BrokenBarrierException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
        IO.println("Ждём");
        try {
            barrier.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Quote> cached(String ticker) {
        return Optional.ofNullable(cache.get(ticker.toUpperCase()));
    }

    public List<Optional<Quote>> receiveAll() {
        List<String> tickers = source.listTickers();
        tickers.forEach(this::request);
        processAll();
        return tickers.stream()
                .map(this::cached)
                .toList();
    }
}