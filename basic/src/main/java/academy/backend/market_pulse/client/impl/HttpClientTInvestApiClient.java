package academy.backend.market_pulse.client.impl;

import academy.backend.interactive.seminar_7.Section06_HttpClients;
import academy.backend.interactive.seminar_7.server.JsonDemoServer;
import academy.backend.interactive.seminar_7.server.QuoteDemoServer;
import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.dto.InstrumentQuoteDto;
import academy.backend.market_pulse.exception.TInvestApiException;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class HttpClientTInvestApiClient implements TInvestApiClient {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final HttpClient client;
    private final String baseUrl;
    private final Duration requestTimeout;

    public HttpClientTInvestApiClient(TInvestApiProperties properties) {
        client = HttpClient.newBuilder()
                .connectTimeout(properties.getConnectTimeout())
                .build();

        baseUrl = properties.getBaseUrl();
        requestTimeout = properties.getRequestTimeout();
    }

    @Override
    public List<Quote> fetchQuotes() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + QuoteDemoServer.INSTRUMENTS_PATH))
                .timeout(requestTimeout)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new TInvestApiException("Неожиданный HTTP-статус: " + response.statusCode());
            }

            var listOfQuotes = OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, InstrumentQuoteDto.class);
            List<InstrumentQuoteDto> listDto = OBJECT_MAPPER.readValue(response.body(), listOfQuotes);
            return listDto.stream()
                    .map(this::toQuote)
                    .toList();
        } catch (IOException e) {
            throw new TInvestApiException("Сетевой запрос не выполнен: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TInvestApiException("Сетевой запрос прерван", e);
        }
    }

    public Quote toQuote(InstrumentQuoteDto dto) {
        Instrument instr = InstrumentFactories.create(
                dto.getType(), dto.getTicker(), dto.getName(), Currency.valueOf(dto.getCurrency())
        );

        return new Quote(
                instr, dto.getPrice(), dto.getChangePercent()
        );
    }
}