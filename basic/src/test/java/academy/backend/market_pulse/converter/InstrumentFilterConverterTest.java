package academy.backend.market_pulse.converter;

import academy.backend.market_pulse.cli.ListCommand.ListCommandFilter;
import academy.backend.market_pulse.converter.InstrumentFilterConverter.EqualsOperator;
import academy.backend.market_pulse.filter.InstrumentFilter;
import academy.backend.market_pulse.model.Currency;
import academy.backend.market_pulse.model.Etf;
import academy.backend.market_pulse.model.Stock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InstrumentFilterConverterTest {

    private static final BigDecimal THRESHOLD = new BigDecimal("5.0");

    @DisplayName("BY_PRICE: классы эквивалентности и значения на границе")
    @ParameterizedTest(name = "{0}, доходность {1} -> {2}")
    @CsvSource({
            "GE, 4.9, false", "GE, 5.0, true", "GE, 5.1, true",
            "EQ, 4.9, false", "EQ, 5.0, true", "EQ, 5.1, false",
            "LE, 4.9, true", "LE, 5.0, true", "LE, 5.1, false",
            "LS, 4.9, true", "LS, 5.0, false", "LS, 5.1, false",
            "GR, 4.9, false", "GR, 5.0, false", "GR, 5.1, true"
    })
    void stockIsMatchedByDividendYield(EqualsOperator operator, String dividendYield, boolean expected) {
        InstrumentFilter filter = priceFilter(operator);

        assertThat(filter.matches(stock(dividendYield))).isEqualTo(expected);
    }

    @DisplayName("BY_PRICE: не акция не проходит ни при каком операторе")
    @ParameterizedTest
    @EnumSource(EqualsOperator.class)
    void nonStockIsNeverMatched(EqualsOperator operator) {
        InstrumentFilter filter = priceFilter(operator);
        Etf etf = new Etf("AAA", "Example", Currency.USD, "Index");

        assertThat(filter.matches(etf)).isFalse();
    }

    @Test
    void typeIsMatchedIgnoringCase() {
        InstrumentFilter filter = InstrumentFilterConverter.convert(
                ListCommandFilter.BY_TYPE, List.of("etf"));

        assertThat(filter.matches(new Etf("AAA", "Example", Currency.USD, "Index"))).isTrue();
        assertThat(filter.matches(stock("5.0"))).isFalse();
    }

    @Test
    void tickerIsMatchedBySubstringIgnoringCase() {
        InstrumentFilter filter = InstrumentFilterConverter.convert(
                ListCommandFilter.BY_TICKER, List.of("aa"));

        assertThat(filter.matches(stock("5.0"))).isTrue();
        assertThat(filter.matches(new Etf("BBB", "Example", Currency.USD, "Index"))).isFalse();
    }

    @Test
    void currencyIsMatchedExactly() {
        InstrumentFilter filter = InstrumentFilterConverter.convert(
                ListCommandFilter.BY_CURRENCY, List.of(Currency.USD));

        assertThat(filter.matches(stock("5.0"))).isTrue();
        assertThat(filter.matches(new Etf("BBB", "Example", Currency.RUB, "Index"))).isFalse();
    }

    @Test
    void withoutFilterMatchesEverything() {
        InstrumentFilter filter = InstrumentFilterConverter.convert(
                ListCommandFilter.WITHOUT, List.of());

        assertThat(filter.matches(stock("5.0"))).isTrue();
        assertThat(filter.matches(new Etf("BBB", "Example", Currency.RUB, "Index"))).isTrue();
    }

    private static InstrumentFilter priceFilter(EqualsOperator operator) {
        return InstrumentFilterConverter.convert(
                ListCommandFilter.BY_PRICE, List.of(THRESHOLD, operator));
    }

    private static Stock stock(String dividendYield) {
        return new Stock("AAA", "Example", Currency.USD, "Example", new BigDecimal(dividendYield));
    }
}
