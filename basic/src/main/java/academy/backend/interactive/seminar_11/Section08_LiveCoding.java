package academy.backend.interactive.seminar_11;

import academy.backend.market_pulse.cli.MarketPulseCli;
import academy.backend.market_pulse.cli.QuoteCommand;
import academy.backend.market_pulse.cli.StatsCommand;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import academy.backend.market_pulse.service.IncreasingDelayedFakeQuoteSource;
import academy.backend.market_pulse.service.QuoteService;
import academy.backend.market_pulse.service.QuoteSource;
import picocli.CommandLine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/// # Live-кодинг: параллельный `QuoteService`
///
/// ![](./doc-files/s08_livecoding.png)
///
/// Продолжаем сценарий семинара 10 с источником котировок, который отвечает с задержкой.
/// - Сохраним контракт `receiveAll()`, но не будем множить потоки.
/// - Сделаем асинхронное получение.
///
public class Section08_LiveCoding {

    private static Map<String, Quote> quoteSourceData;

    private static Quote makeQuote(String ticker, String name, String price, String change) {
        Instrument instr = InstrumentFactories.create("STOCK", ticker, name, Currency.RUB);
        return new Quote(instr, new BigDecimal(price), new BigDecimal(change));
    }

    static  {
        quoteSourceData = new ConcurrentHashMap<>();
        for (int i = 0; i < 100; i++) {
            String ticker = "TICK_" + i;
            quoteSourceData.put(ticker, makeQuote(ticker, "Name " + i, Integer.toString(i*10), Integer.toString(i)));
        }
    }

    static class IncreasingDelayProblem {
        static void main() {
            QuoteSource src = new IncreasingDelayedFakeQuoteSource(quoteSourceData);
            QuoteService qs = new QuoteService(src);

            CommandLine cli = new CommandLine(new MarketPulseCli())
                    .addSubcommand(new StatsCommand(qs));

            cli.execute("stats");
        }
    }

    static class IncreasingDelayProblemTwo {
        static void main() {
            QuoteSource src = new IncreasingDelayedFakeQuoteSource(quoteSourceData);
            QuoteService qs = new QuoteService(src);

            CommandLine cli = new CommandLine(new MarketPulseCli())
                    .addSubcommand(new QuoteCommand(qs));

            ArrayList<String> command = new ArrayList<>();
            command.add("quote");
            command.addAll(quoteSourceData.keySet());

            cli.execute(command.toArray(new String[0]));
        }
    }

}
