package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.Book;
import academy.backend.interactive.seminar_8.examples.Genre;
import academy.backend.interactive.seminar_8.examples.Library;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # JUnit 5
///
/// ![](./doc-files/s04_junit5.png)
///
/// JUnit - стандартный фреймворк для запуска и управления тестами.
///
@DisplayName("JUnit 5: структура и жизненный цикл")
class Section04_JUnit5 {

    private static int completedTests;

    private Library library;

    /// `@BeforeAll` выполняется один раз до всех тестов класса.
    @BeforeAll
    static void beforeAll() {
        completedTests = 0;
    }

    /// `@BeforeEach` выполняется перед каждым тестом.
    /// JUnit создаёт новый экземпляр класса на тест, поэтому состояние не переиспользуется.
    @BeforeEach
    void setUp() {
        library = new Library();
    }

    /// `@AfterEach` выполняется после каждого теста, даже если он упал.
    @AfterEach
    void tearDown() {
        completedTests++;
        library = null;
    }

    /// `@AfterAll` выполняется один раз после всех тестов класса.
    @AfterAll
    static void afterAll() {
        System.out.println("Завершено тестовых запусков: " + completedTests);
    }

    /// Базовые assertions: `assertDoesNotThrow` проверяет отсутствие исключения,
    /// а `assertTrue` — выполнение условия.
    @Test
    void validBookCanBeAdded() {
        Book book = new Book("The Little Prince", 96);

        assertDoesNotThrow(() -> library.add(book));
        assertTrue(library.books().contains(book));
    }

    /// `assertEquals` сравнивает фактическое значение с ожидаемым.
    @Test
    void librarySizeIsChecked() {
        library.add(new Book("The Little Prince", 96));

        assertEquals(1, library.books().size());
    }

    /// `@ParameterizedTest` заменяет копии теста таблицей значений.
    /// `@ValueSource` задаёт строки, `name` делает отчёт читаемым, `@Tag` помечает группу тестов.
    @Tag("fast")
    @ParameterizedTest(name = "пробельное название [{0}] отклоняется")
    @ValueSource(strings = {" ", "   ", "\t"})
    void blankTitleIsRejected(String title) {
        assertThrows(IllegalArgumentException.class, () -> new Book(title, 96));
    }

    /// `@CsvSource` передаёт несколько значений в каждый запуск одного теста.
    @ParameterizedTest(name = "книга {0} содержит {1} страниц")
    @CsvSource({
            "The Little Prince, 96",
            "Clean Code, 464"
    })
    void bookKeepsItsFields(String title, int pages) {
        Book book = new Book(title, pages);

        assertEquals(title, book.title());
        assertEquals(pages, book.pages());
    }

    /// `@EnumSource` запускает тест для каждой константы перечисления.
    @ParameterizedTest
    @EnumSource(Genre.class)
    void genreHasReadableName(Genre genre) {
        assertFalse(genre.displayName().isBlank());
    }

    /// `@Nested` группирует сценарии по контексту, `@DisplayName` задаёт название группы.
    @Nested
    @DisplayName("Неверные входы")
    class InvalidInput {

        /// `@NullAndEmptySource` добавляет `null` и пустую строку к параметрам теста.
        @ParameterizedTest
        @NullAndEmptySource
        void nullOrEmptyTitleIsRejected(String title) {
            assertThrows(IllegalArgumentException.class, () -> new Book(title, 96));
        }
    }

    /// `@Disabled` временно отключает тест; причина помогает не потерять контекст.
    @Disabled("Пример временного отключения с обязательной причиной")
    @Test
    void futureScenario() {
    }
}
