package academy.backend.market_pulse.cli;

import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import academy.backend.market_pulse.service.QuoteService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

@Command(name = "stats", description = "Получить информацию по котировкам")
public class StatsCommand implements Callable<Integer> {

    private final QuoteService quoteService;

    public StatsCommand(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @Override
    public Integer call() {
        List<Optional<Quote>> quotes = quoteService.receiveAll();

        Map<String, Long> quotesByType = quotes.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(Quote::getInstrument)
                .distinct()
                .collect(Collectors.groupingBy(
                        Instrument::getType,
                        Collectors.counting()
                ));
        quotesByType.entrySet().stream()
                .forEach((e) -> System.out.println("Инструмент: " + e.getKey() + ", кол-во: " + e.getValue()));

        double avg = quotes.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(Quote::getChangePercent)
                .collect(Collectors.averagingDouble(BigDecimal::doubleValue));

        System.out.println("Средняя доходность: " + avg);

        return 0;
    }
}