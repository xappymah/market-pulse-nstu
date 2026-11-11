package academy.backend.market_pulse.client;

import academy.backend.market_pulse.model.Quote;

import java.util.List;

/// Клиент к instruments-service: получает котировки и преобразует их в доменную модель.
public interface TInvestApiClient {

    List<Quote> fetchQuotes();
}
