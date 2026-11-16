package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.Book;
import academy.backend.interactive.seminar_8.examples.Library;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/// # AssertJ
///
/// ![](./doc-files/s05_assertj.png)
///
/// AssertJ - мощный фреймворк для проверок в тестах.
///
/// Использует fluent-стиль: сначала фактическое значение, затем ожидания.
///
class Section05_AssertJ {

    /// `containsExactly` проверяет элементы и порядок,
    /// а `containsExactlyInAnyOrder` — только элементы.
    @Test
    void collectionOrderCanBeChecked() {
        assertThat(List.of("alpha", "beta", "gamma"))
                .containsExactly("alpha", "beta", "gamma");
        assertThat(List.of("alpha", "beta", "gamma"))
                .containsExactlyInAnyOrder("gamma", "alpha", "beta");
    }

    /// `extracting` извлекает поле объектов, а `filteredOn` оставляет подходящие элементы.
    @Test
    void propertiesCanBeExtractedAndFiltered() {
        List<Book> books = List.of(new Book("First", 120), new Book("Second", 300));

        assertThat(books)
                .extracting(Book::title)
                .containsExactly("First", "Second");

        assertThat(books)
                .filteredOn(book -> book.pages() > 200)
                .extracting(Book::title)
                .containsExactly("Second");
    }

    /// `assertThatThrownBy` проверяет тип исключения и важную часть сообщения.
    @Test
    @DisplayName("Исключение: проверяем тип и важную часть сообщения")
    void duplicateIsRejected() {
        Library library = new Library();
        Book book = new Book("The Little Prince", 96);
        library.add(book);

        assertThatThrownBy(() -> library.add(book))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("The Little Prince");
    }

    /// `SoftAssertions` выполняет все проверки и показывает каждую ошибку, а не только первую.
    @Test
    void softAssertionsSupportSeveralChecks() {
        Book book = new Book("The Little Prince", 96);

        SoftAssertions.assertSoftly(soft -> {
            soft.assertThat(book.title()).isEqualTo("The Little Prince");
            soft.assertThat(book.pages()).isPositive();
        });
    }

    /// При включении этого примера в выводе будут сразу две ошибки:
    /// и неверное название, и неверное число страниц.
    @Disabled("Намеренно падающий пример агрегации ошибок")
    @Test
    void softAssertionsShowAllFailures() {
        Book book = new Book("The Little Prince", 96);

        SoftAssertions.assertSoftly(soft -> {
            soft.assertThat(book.title()).isEqualTo("Wrong title");
            soft.assertThat(book.pages()).isZero();
        });
    }
}
