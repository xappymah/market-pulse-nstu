package academy.backend.market_pulse.client.impl;

import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.config.TInvestApiProperties;
import academy.backend.market_pulse.dto.InstrumentQuoteDto;
import academy.backend.market_pulse.exception.TInvestApiException;
import academy.backend.market_pulse.factory.InstrumentFactories;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Instrument;
import academy.backend.market_pulse.model.Quote;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Feign;
import feign.FeignException;
import feign.Headers;
import feign.Request;
import feign.RequestLine;
import feign.jackson.JacksonDecoder;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class FeignTInvestApiClient implements TInvestApiClient {

    private interface InstrumentsServiceApi {
        @RequestLine("GET /v1/instruments")
        @Headers("Accept: application/json")
        List<InstrumentQuoteDto> fetchInstruments();
    }

    private final InstrumentsServiceApi api;

    public FeignTInvestApiClient(TInvestApiProperties properties) {
        this.api = Feign.builder()
                .decoder(new JacksonDecoder(new ObjectMapper()))
                .options(new Request.Options(
                        properties.getConnectTimeout().toMillis(), TimeUnit.MILLISECONDS,
                        properties.getRequestTimeout().toMillis(), TimeUnit.MILLISECONDS,
                        true))
                .target(InstrumentsServiceApi.class, properties.getBaseUrl());
    }

    @Override
    public List<Quote> fetchQuotes() {
        try {
            return api.fetchInstruments().stream().map(this::toQuote).toList();
        } catch (FeignException e) {
            throw new TInvestApiException("instruments-service вернул ошибку: " + e.status(), e);
        }
    }

    private Quote toQuote(InstrumentQuoteDto dto) {
        Instrument instrument = InstrumentFactories.create(
                dto.getType(), dto.getTicker(), dto.getName(), Currency.valueOf(dto.getCurrency()));
        return new Quote(instrument, dto.getPrice(), dto.getChangePercent());
    }
}
