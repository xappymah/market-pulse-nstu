package academy.backend.interactive.seminar_10;

import academy.backend.market_pulse.cli.MarketPulseCli;
import academy.backend.market_pulse.cli.StatsCommand;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import academy.backend.market_pulse.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/// # Live-кодинг: ParallelQuoteService
///
/// Что будет, если `QuoteSource` начнёт отдавать данные с задержками?
///
public class Section08_LiveCoding {

    private Map<String, Quote> quoteSourceData;

    private Quote makeQuote(String ticker, String name, String price, String change) {
        Instrument instr = InstrumentFactories.create("STOCK", ticker, name, Currency.RUB);
        return new Quote(instr, new BigDecimal(price), new BigDecimal(change));
    }

    @BeforeEach
    private void setupQuoteSourceData() {
        quoteSourceData = new ConcurrentHashMap<>();
        for (int i = 0; i < 100; i++) {
            String ticker = "TICK_" + i;
            quoteSourceData.put(ticker, makeQuote(ticker, "Name " + i, Integer.toString(i*10), Integer.toString(i)));
        }
    }

    @Test
    void referenceDemo() {
        QuoteSource src = new FakeQuoteSource(quoteSourceData);
        QuoteService qs = new QuoteService(src);

        CommandLine cli = new CommandLine(new MarketPulseCli())
                .addSubcommand(new StatsCommand(qs));

        cli.execute("stats");
    }

    @Test
    void delayedDemo() {
        QuoteSource src = new DelayedFakeQuoteSource(quoteSourceData);
        QuoteService qs = new QuoteService(src);

        CommandLine cli = new CommandLine(new MarketPulseCli())
                .addSubcommand(new StatsCommand(qs));

        cli.execute("stats");
    }

    @Test
    void increasingDelayDemo() {
        QuoteSource src = new IncreasingDelayedFakeQuoteSource(quoteSourceData);
        QuoteService qs = new QuoteService(src);

        CommandLine cli = new CommandLine(new MarketPulseCli())
                .addSubcommand(new StatsCommand(qs));

        cli.execute("stats");
    }
}
