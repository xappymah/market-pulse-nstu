package academy.backend.market_pulse.client.impl;

import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.model.Quote;

import java.util.List;

public class FeignTInvestApiClient implements TInvestApiClient {

    public FeignTInvestApiClient(TInvestApiProperties properties) {
        // TODO: описать Feign-интерфейс и создать клиент
    }

    @Override
    public List<Quote> fetchQuotes() {
        // TODO: получить ответ и преобразовать его в Quote
        throw new UnsupportedOperationException("Реализуйте FeignTInvestApiClient");
    }
}
