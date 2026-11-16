package academy.backend.market_pulse.converter;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Пишем вживую на семинаре")
class InstrumentFilterConverterTest {

    // BY_PRICE: порог 5.0, операторы GE, EQ, LE, LS, GR.
    // Объединить в @ParameterizedTest с @CsvSource значения 4.9, 5.0 и 5.1.
    @Test
    void stockIsMatchedByDividendYield() {
        // TODO: проверить, что доходность акции сравнивается с порогом выбранным оператором.
    }

    // Использовать @EnumSource со всеми операторами.
    @Test
    void nonStockIsNeverMatched() {
        // TODO: проверить, что BY_PRICE для Etf всегда возвращает false.
    }

    @Test
    void typeIsMatchedIgnoringCase() {
        // TODO: BY_TYPE с "etf" пропускает Etf и не пропускает Stock.
    }

    @Test
    void tickerIsMatchedBySubstringIgnoringCase() {
        // TODO: BY_TICKER ищет подстроку без учёта регистра.
    }

    @Test
    void currencyIsMatchedExactly() {
        // TODO: BY_CURRENCY пропускает только инструмент с указанной валютой.
    }

    @Test
    void withoutFilterMatchesEverything() {
        // TODO: WITHOUT пропускает и Stock, и Etf.
    }
}
