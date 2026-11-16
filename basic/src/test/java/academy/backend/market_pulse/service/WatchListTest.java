package academy.backend.market_pulse.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WatchListTest {

    @Nested
    @DisplayName("add / contains")
    class AddAndContains {

        @Test
        void newTickerIsAdded() {
            WatchList watchList = new WatchList();

            assertThat(watchList.add("AAA")).isTrue();
            assertThat(watchList.contains("AAA")).isTrue();
        }

        @ParameterizedTest(name = "повтор [{1}] после [{0}] не создаёт дубликат")
        @CsvSource({"AAA, AAA", "AAA, aaa", "aaa, AAA", "AaA, aAa"})
        void duplicateIgnoringCaseIsNotAdded(String first, String second) {
            WatchList watchList = new WatchList();
            watchList.add(first);

            assertThat(watchList.add(second)).isFalse();
            assertThat(watchList.tickers()).hasSize(1);
        }

        @ParameterizedTest
        @CsvSource({"AAA", "aaa", "AaA"})
        void containsIgnoresCase(String query) {
            WatchList watchList = new WatchList();
            watchList.add("AAA");

            assertThat(watchList.contains(query)).isTrue();
        }

        @Test
        void unknownTickerIsNotContained() {
            WatchList watchList = new WatchList();
            watchList.add("AAA");

            assertThat(watchList.contains("BBB")).isFalse();
        }

        @Test
        void nullTickerIsRejected() {
            WatchList watchList = new WatchList();

            assertThatThrownBy(() -> watchList.add(null)).isInstanceOf(NullPointerException.class);
        }

        @Disabled("Обнаруженный пробел требований: пустой тикер пока принимается")
        @Test
        void blankTickerShouldBeRejected() {
            WatchList watchList = new WatchList();

            assertThatThrownBy(() -> watchList.add("  ")).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("tickers")
    class Tickers {

        @Test
        void tickersAreNormalizedAndKeepInsertionOrder() {
            WatchList watchList = new WatchList();
            watchList.add("bbb");
            watchList.add("AAA");
            watchList.add("ccc");

            assertThat(watchList.tickers()).containsExactly("BBB", "AAA", "CCC");
        }

        @Test
        void returnedViewCannotBeModified() {
            WatchList watchList = new WatchList();
            watchList.add("AAA");

            assertThatThrownBy(() -> watchList.tickers().add("BBB"))
                    .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void emptyWatchListHasNoTickers() {
            assertThat(new WatchList().tickers()).isEmpty();
        }
    }
}
