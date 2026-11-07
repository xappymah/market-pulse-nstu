package academy.backend.interactive.seminar_6;

import academy.backend.market_pulse.cli.CompareCommand;
import academy.backend.market_pulse.cli.ListCommand;
import academy.backend.market_pulse.cli.MarketPulseCli;
import academy.backend.market_pulse.cli.StatsCommand;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import academy.backend.market_pulse.repository.InstrumentRepository;
import academy.backend.market_pulse.service.FakeQuoteSource;
import academy.backend.market_pulse.service.QuoteService;
import academy.backend.market_pulse.service.QuoteSource;
import picocli.CommandLine;

import java.math.BigDecimal;
import java.util.Map;

/// # Время приключений! Live Demo
///
/// Новые команды:
/// - `stats` - сводка по каталогу котировок;
///     - сколько инструментов каждого типа и валюты;
///     - средняя доходность в процентах;
///     - суммарная цена по котировкам;
/// - `compare A B C` - сравнение процентных доходностей;
///     - отсортированный вывод котировок от самой доходной;
public class Section05_SeminaristDemo {

    /// ## Реализация команд `stats` и `compare`
    static class NewCommandsDemo {
        static void main() {
            InstrumentRepository repository = new InstrumentRepository();
            QuoteSource quoteSource = new FakeQuoteSource(sampleQuotes());
            QuoteService quoteService = new QuoteService(quoteSource);

            CommandLine cli = new CommandLine(new MarketPulseCli())
                    .addSubcommand(new ListCommand(repository))
                    .addSubcommand(new StatsCommand(quoteService))
                    .addSubcommand(new CompareCommand(quoteService));
            // TODO: добавить StatsCommand(quoteService)
            // TODO: добавить CompareCommand(quoteService)

            cli.execute("stats");
            cli.execute("compare", "SBER", "APPL", "OFZ");
        }

        private static Map<String, Quote> sampleQuotes() {
            Instrument sber = InstrumentFactories.create("STOCK", "SBER", "Сбербанк", Currency.RUB);
            Instrument gazp = InstrumentFactories.create("STOCK", "GAZP", "Газпром", Currency.RUB);
            Instrument apl = InstrumentFactories.create("STOCK", "APPL", "Яблоки", Currency.USD);
            Instrument ofz = InstrumentFactories.create("BOND", "OFZ", "ОФЗ", Currency.RUB);
            return Map.of(
                    "SBER", new Quote(sber, new BigDecimal("250.00"), new BigDecimal("1.20")),
                    "GAZP", new Quote(gazp, new BigDecimal("120.50"), new BigDecimal("-0.80")),
                    "APPL", new Quote(apl,  new BigDecimal("180.77"), new BigDecimal("2.01")),
                    "OFZ",  new Quote(ofz,  new BigDecimal("50.77"), new BigDecimal("0.03"))
            );
        }
    }

}