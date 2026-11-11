package academy.backend.market_pulse.client.impl;

import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.model.Quote;

import java.util.List;

public class HttpClientTInvestApiClient implements TInvestApiClient {

    public HttpClientTInvestApiClient(TInvestApiProperties properties) {
        // TODO: создать и сохранить настройки и HTTP-клиент
    }

    @Override
    public List<Quote> fetchQuotes() {
        // TODO: выполнить GET /v1/instruments и преобразовать JSON в Quote
        throw new UnsupportedOperationException("Реализуйте HttpClientTInvestApiClient");
    }
}
