package academy.backend.market_pulse.cli;

import academy.backend.market_pulse.exception.DuplicateTickerException;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import academy.backend.market_pulse.repository.InstrumentRepository;
import academy.backend.market_pulse.service.QuoteService;
import academy.backend.market_pulse.utils.Indexer;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

@Command(name = "movers", description = "Отображает топ или дно котировок по доходности")
public class MoversCommand implements Callable<Integer> {

    @CommandLine.Option(names = "--top", description = "Кол-во отображаемых котировок", required = true)
    private int displayCount;

    @CommandLine.Option(names = "--losers", description = "Показать худшие котировки")
    private boolean showLosers;

    private final QuoteService quoteService;

    public MoversCommand(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @Override
    public Integer call() {
        List<Optional<Quote>> quotes = quoteService.receiveAll();

        Comparator<Quote> changePercentComparator = Comparator.comparing(Quote::getChangePercent);

        quotes.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .sorted(showLosers ? changePercentComparator : changePercentComparator.reversed())
                .limit(displayCount)
                .forEach(System.out::println);

        return 0;
    }
}
