package academy.backend.interactive.seminar_7;

import academy.backend.interactive.seminar_7.server.QuoteDemoServer;
import academy.backend.market_pulse.cli.MarketPulseCli;
import academy.backend.market_pulse.cli.UpdateCommand;
import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.client.impl.HttpClientTInvestApiClient;
import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.config.TInvestClientConfig;
import picocli.CommandLine;

import java.time.Duration;

/// # Давайте программировать!
///
/// ![](./doc-files/s07_live_coding.png)
///
/// ## Live-кодинг
/// Реализуем [academy.backend.market_pulse.client.impl.HttpClientTInvestApiClient]:
/// получим JSON с котировками через `java.net.http.HttpClient` и вернём объекты `Quote`.
///
public class Section07_HttpClientLiveCoding {

    static class LiveCodingDemo {
        static void main() {
            try (QuoteDemoServer server = new QuoteDemoServer()) {

                // кровавый энтерпрайз-момэнт
                TInvestApiProperties properties = new TInvestApiProperties(
                        server.baseUrl(), Duration.ofSeconds(1), Duration.ofSeconds(2));
                TInvestClientConfig config = new TInvestClientConfig(
                        properties, HttpClientTInvestApiClient.class);
                TInvestApiClient client = config.createClient();

                CommandLine cli = new CommandLine(new MarketPulseCli())
                        .addSubcommand(new UpdateCommand(client));

                cli.execute("update");
            }
        }
    }
}
