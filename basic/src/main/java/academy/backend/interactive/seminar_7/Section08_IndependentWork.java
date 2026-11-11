package academy.backend.interactive.seminar_7;

import academy.backend.interactive.seminar_7.server.QuoteDemoServer;
import academy.backend.market_pulse.cli.MarketPulseCli;
import academy.backend.market_pulse.cli.UpdateCommand;
import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.client.impl.FeignTInvestApiClient;
import academy.backend.market_pulse.client.impl.OkHttpTInvestApiClient;
import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.config.TInvestClientConfig;
import picocli.CommandLine;

import java.time.Duration;

/// # Самостоятельная работа
///
/// ![](./doc-files/s08_independent_work.png)
///
/// Реализовать [academy.backend.market_pulse.client.impl.FeignTInvestApiClient]
/// **или** [academy.backend.market_pulse.client.impl.OkHttpTInvestApiClient].
///
/// - Выполнить `GET /v1/instruments` с заголовком `Accept: application/json`.
/// - Разобрать ответ в `InstrumentQuoteDto` и преобразовать его в `Quote`.
/// - Переиспользовать HTTP-клиент между вызовами.
/// - При сетевой ошибке или статусе не 200 бросить `TInvestApiException`.
///
/// После запуска выбранной демонстрации команда `update` должна напечатать три котировки.
public class Section08_IndependentWork {

    static class FeignIndependentWorkDemo {
        static void main() {
            try (QuoteDemoServer server = new QuoteDemoServer()) {
                Class<? extends TInvestApiClient> clientClass = OkHttpTInvestApiClient.class;
//                Class<? extends TInvestApiClient> clientClass = FeignTInvestApiClient.class;

                TInvestApiProperties properties = new TInvestApiProperties(
                        server.baseUrl(), Duration.ofSeconds(1), Duration.ofSeconds(2));
                TInvestClientConfig config = new TInvestClientConfig(
                        properties, clientClass);
                TInvestApiClient client = config.createClient();
                CommandLine cli = new CommandLine(new MarketPulseCli())
                        .addSubcommand(new UpdateCommand(client));

                cli.execute("update");
            }
        }
    }
}
