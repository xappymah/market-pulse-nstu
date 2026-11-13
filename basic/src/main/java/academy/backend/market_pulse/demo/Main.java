package academy.backend.market_pulse.demo;

import academy.backend.market_pulse.cli.*;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.*;
import academy.backend.market_pulse.repository.InstrumentRepository;
import academy.backend.market_pulse.service.FakeQuoteSource;
import academy.backend.market_pulse.service.QuoteService;
import academy.backend.market_pulse.service.QuoteSource;
import academy.backend.market_pulse.service.WatchList;
import picocli.CommandLine;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Scanner;

/**
 * Точка входа CLI. Команды регистрируются вручную через {@code addSubcommand}, а не через
 * атрибут {@code subcommands} аннотации {@code @Command}: у команд нет конструктора без
 * аргументов, picocli не смог бы создать их самостоятельно по одному классу — каждой нужен уже
 * готовый {@code repository}.
 */
public class Main {

    @Deprecated // только для тестирования, пока мы не изобрели тестирование
    private static void fillRepository(InstrumentRepository repository) {
        Stock sber = new Stock("SBER", "Сбербанк", Currency.RUB,
                "Financials", new BigDecimal("6.5"));
        Bond ofz = new Bond("SU26238RMFS4", "ОФЗ-26238", Currency.RUB,
                new BigDecimal("7.1"), 2035);
        Etf tmos = new Etf("TMOS", "Тинькофф iMOEX", Currency.RUB, "MOEX");

        repository.add(sber);
        repository.add(ofz);
        repository.add(tmos);
    }

    public static void main(String[] args) {
        InstrumentRepository repository = new InstrumentRepository();
        fillRepository(repository);

        WatchList wl = new WatchList();
        QuoteService qs = new QuoteService(new FakeQuoteSource(sampleQuotes()));

        CommandLine cli = new CommandLine(new MarketPulseCli())
                .addSubcommand(new SearchCommand(repository))
                .addSubcommand(new AddCommand(repository))
                .addSubcommand(new ListCommand(repository))
                .addSubcommand(new WatchCommand(wl))
                .addSubcommand(new QuoteCommand(qs))
                .addSubcommand(new StatsCommand(qs))
                .addSubcommand(new CompareCommand(qs))
                .addSubcommand(new MoversCommand(qs))
        ;

        Scanner sc = new Scanner(System.in);
        for (;;) {
            int exitCode = cli.execute(sc.nextLine().split(" "));
//            System.exit(exitCode);
        }
    }

    private static Map<String, Quote> sampleQuotes() {
        Instrument sber = InstrumentFactories.create("STOCK", "SBER", "Сбербанк", Currency.RUB);
        Instrument gazp = InstrumentFactories.create("STOCK", "GAZP", "Газпром", Currency.RUB);
        Instrument vtb = InstrumentFactories.create("STOCK", "VTB", "ВТБ", Currency.RUB);
        return Map.of(
                "SBER", new Quote(sber, new BigDecimal("250.00"), new BigDecimal("1.20")),
                "GAZP", new Quote(gazp, new BigDecimal("120.50"), new BigDecimal("-0.80")),
                "VTB", new Quote(vtb,   new BigDecimal("180.77"), new BigDecimal("2.01"))
        );
    }
}
