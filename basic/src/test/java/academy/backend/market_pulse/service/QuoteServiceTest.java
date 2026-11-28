package academy.backend.market_pulse.service;

import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Etf;
import academy.backend.market_pulse.model.Quote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private QuoteSource source;

    private QuoteService service;
    private Quote quote;

    @BeforeEach
    void setUp() {
        service = new QuoteService(source);
        quote = new Quote(new Etf("AAA", "Example", Currency.USD, "Index"),
                new BigDecimal("10.00"), new BigDecimal("1.20"));
    }

    @Test
    void repeatedRequestIsServedFromCache() {
        when(source.fetch("AAA")).thenReturn(Optional.of(quote));

        service.request("AAA");
        service.request("AAA");
        service.processAll();

        assertThat(service.cached("AAA")).contains(quote);
        verify(source, times(1)).fetch("AAA");
    }

    @Test
    void tickerIsNormalizedBeforeCallingSource() {
        when(source.fetch("AAA")).thenReturn(Optional.of(quote));

        service.request("aaa");
        service.processAll();

        assertThat(service.cached("aaa")).contains(quote);
        verify(source).fetch("AAA");
    }

    @Test
    void unknownTickerIsNotCached() {
        when(source.fetch("XXXX")).thenReturn(Optional.empty());

        service.request("XXXX");
        service.processAll();

        assertThat(service.cached("XXXX")).isEmpty();
    }

    @Test
    void nothingIsRequestedUntilProcessAll() {
        service.request("AAA");

        verifyNoInteractions(source);
    }
}
