package academy.backend.market_pulse.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled("Самостоятельная работа")
class WatchListTest {

    @Test
    void newTickerIsAdded() {
        // TODO: первый add("AAA") возвращает true, contains("AAA") возвращает true.
    }

    // Объединить варианты регистра через @ParameterizedTest и @CsvSource.
    @Test
    void duplicateIgnoringCaseIsNotAdded() {
        // TODO: после add(first) повторный add(second) возвращает false, размер остаётся 1.
    }

    @Test
    void containsIgnoresCase() {
        // TODO: contains("AAA"), contains("aaa") и contains("AaA") находят один тикер.
    }

    @Test
    void unknownTickerIsNotContained() {
        // TODO: после add("AAA") вызов contains("BBB") возвращает false.
    }

    @Test
    void nullTickerIsRejected() {
        // TODO: add(null) приводит к NullPointerException.
    }

    @Disabled("Сначала обсудить ожидаемое поведение для пустого тикера")
    @Test
    void blankTickerShouldBeRejected() {
        // TODO: сформулировать, должна ли строка из пробелов вызывать IllegalArgumentException.
    }

    @Test
    void tickersAreNormalizedAndKeepInsertionOrder() {
        // TODO: после bbb, AAA, ccc метод tickers возвращает BBB, AAA, CCC в порядке добавления.
    }

    @Test
    void returnedViewCannotBeModified() {
        // TODO: попытка добавить тикер через tickers() вызывает UnsupportedOperationException.
    }

    @Test
    void emptyWatchListHasNoTickers() {
        // TODO: tickers() у нового WatchList пустой.
    }
}
