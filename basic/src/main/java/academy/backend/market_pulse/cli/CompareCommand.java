package academy.backend.market_pulse.cli;

import academy.backend.market_pulse.model.Quote;
import academy.backend.market_pulse.service.QuoteService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

@Command(name = "compare", description = "Сравнение котировок")
public class CompareCommand implements Callable<Integer> {

    @Parameters(arity = "1..*", description = "Тикеры инструментов")
    private List<String> tickers;

    private final QuoteService quoteService;

    public CompareCommand(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @Override
    public Integer call() {
        tickers.forEach(quoteService::request);
        quoteService.processAll();
        tickers.stream()
                .map(quoteService::cached)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(Quote::getChangePercent).reversed())
                .forEach(
                        System.out::println
                );
        return 0;
    }
}