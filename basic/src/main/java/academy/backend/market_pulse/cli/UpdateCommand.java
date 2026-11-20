package academy.backend.market_pulse.cli;

import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.config.TInvestClientConfig;
import academy.backend.market_pulse.exception.TInvestApiException;
import academy.backend.market_pulse.model.Quote;
import picocli.CommandLine.Command;

import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "update", description = "Получить актуальные котировки из instruments-service")
public class UpdateCommand implements Callable<Integer> {

    private final TInvestApiClient client;

    public UpdateCommand(TInvestApiClient client) {
        this.client = client;
    }

    @Override
    public Integer call() {
        try {
            List<Quote> quotes = client.fetchQuotes();
            quotes.forEach(System.out::println);
            System.out.println("Обновлено котировок: " + quotes.size());
            return 0;
        } catch (TInvestApiException e) {
            System.out.println("Не удалось обновить котировки: " + e.getMessage());
            return 1;
        }
    }
}
