package academy.backend.market_pulse.cli;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import academy.backend.market_pulse.converter.InstrumentFilterConverter;
import academy.backend.market_pulse.filter.*;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.repository.InstrumentRepository;
import academy.backend.market_pulse.utils.Indexer;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * @author Bogdan Kolganov
 */
@Command(name = "list", description = "Список инструментов")
public class ListCommand implements Callable<Integer> {
    public enum ListCommandFilter {
        WITHOUT, BY_TYPE, BY_TICKER, BY_CURRENCY, BY_PRICE
    }

    @Option(names = "--type", description = "Фильтр по типу инструмента (STOCK, BOND, ETF)")
    private String type;

    @Option(names = "--ticker", description = "Фильтр по тикеру")
    private String ticker;

    @Option(names = "--currency", description = "Фильтр по валюте (RUB, USD, EUR)")
    private Currency currency;

    @Option(names = "--price", description = "Фильтр по цене акции")
    private BigDecimal price;

    @Option(names = "--price-op", description = "Оператор, определяющий логику сравнения (GE - >=, EQ - ==, LE - <=, LS - <, GR - >)")
    private InstrumentFilterConverter.EqualsOperator price_op;

    private final InstrumentRepository repository;

    public ListCommand(InstrumentRepository repository) {
        this.repository = repository;
    }

    private Map.Entry<ListCommandFilter, List<Object>> getRule() {
        List<ListCommandFilter> rules = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (type != null) {
            rules.add(ListCommandFilter.BY_TYPE);
            params.add(type);
        }
        if (ticker != null) {
            rules.add(ListCommandFilter.BY_TICKER);
            params.add(ticker);
        }
        if (currency != null) {
            rules.add(ListCommandFilter.BY_CURRENCY);
            params.add(currency);
        }
        if (price != null || price_op != null) {
            if (price != null && price_op != null) {
                rules.add(ListCommandFilter.BY_PRICE);
                params.addAll(List.of(price, price_op));
            } else {
                throw new IllegalArgumentException("Для фильтра по цене нужно заполнить 2 параметра: price и price-op!");
            }
        }

        if (rules.isEmpty()) {
            rules.add(ListCommandFilter.WITHOUT);
        }
        if (rules.size() > 1) {
            throw new IllegalArgumentException("У команды должен быть 1 параметр!");
        }

        return new AbstractMap.SimpleEntry<>(rules.getFirst(), params);
    }

    @Override
    public Integer call() {
        try {
            var pair = getRule();
            var filter = InstrumentFilterConverter.convert(pair.getKey(), pair.getValue());

            List<Instrument> filtered = StreamSupport.stream(repository.spliterator(), false)
                    .filter(filter::matches)
                    .toList();

            if (!filtered.isEmpty()) {
                System.out.println("Список отфильтрованных инструментов:");

                Indexer<Instrument> indexer = new Indexer<>(1);
                filtered.stream()
                        .map(indexer::wrap)
                        .forEach(w -> System.out.println(w.getIdx() + ". " + w.getObj()));
            } else {
                System.out.println("Инструменты по заданному фильтру отсутствуют!");
            }

            return 0;
        } catch (IllegalArgumentException e) {
            System.err.println(e.toString());
            return 1;
        }
    }
}
