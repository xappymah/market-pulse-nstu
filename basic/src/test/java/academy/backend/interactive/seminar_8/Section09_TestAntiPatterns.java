package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.ArrayElements;
import academy.backend.interactive.seminar_8.examples.AsyncGreeting;
import academy.backend.interactive.seminar_8.examples.Book;
import academy.backend.interactive.seminar_8.examples.Library;
import academy.backend.interactive.seminar_8.examples.NotificationGateway;
import academy.backend.interactive.seminar_8.examples.SubscriptionService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # Антипаттерны тестов
///
/// ![](./doc-files/s09_antipatterns.png)
///
/// Хороший тест - это не тот, который работает, когда фича работает.
///
/// Хороший тест - это тот, который ломается, когда фича перестаёт работать.
///
class Section09_TestAntiPatterns {

    private static final Set<String> SHARED_STATE = new HashSet<>();

    /// ## 1. Нет проверок
    /// Метод выполняется, но результат не проверяется.
    @Disabled
    @Test
    void testWithoutAssertion() {
        new HashSet<String>().add("Effective Java");
    }

    /// Правильно: проверка связана с требованием и упадёт при нарушении поведения.
    @Test
    void assertionChecksRequiredBehavior() {
        Set<String> books = new HashSet<>();

        assertThat(books.add("Effective Java")).isTrue();
        assertThat(books).containsExactly("Effective Java");
    }

    /// ## 2. Тавтология
    /// Ожидание вычисляется тем же кодом, который проверяется.
    @Disabled
    @Test
    void tautology() {
        String value = "book".toUpperCase();
        assertThat(value).isEqualTo("book".toUpperCase());
    }

    /// Правильно: то же преобразование, но ожидание `"BOOK"` взято из требований.
    @Test
    void expectationComesFromRequirements() {
        String value = "book".toUpperCase();

        assertThat(value).isEqualTo("BOOK");
    }

    /// ## 3. Тест самого мока
    /// Проверяется не production-код, а поведение заглушки.
    @Disabled
    @Test
    void mockIsTestedInsteadOfRealCode() {
        Book book = mock(Book.class);
        when(book.title()).thenReturn("First");

        assertThat(book.title()).isEqualTo("First");
    }

    /// Правильно: вызывается настоящий метод доменного объекта.
    @Test
    void realBookBehaviorIsTested() {
        Book book = new Book("First", 120);

        assertThat(book.title()).isEqualTo("First");
    }

    /// ## 4. Высокое покрытие без краевых случаев
    /// Единственная строка `elementAt` выполняется, поэтому JaCoCo покажет 100%
    /// для `ArrayElements`, но выход за границы массива останется непроверенным.
    @Disabled
    @Test
    void fullCoverageDoesNotFindBugs() {
        ArrayElements elements = new ArrayElements();

        assertThat(elements.elementAt(new int[]{10, 20}, 0)).isEqualTo(10);
    }

    /// Правильно: помимо валидного сценария проверяем индексы за обеими границами массива.
    @ParameterizedTest(name = "индекс {0} выходит за границы")
    @ValueSource(ints = {-1, 2})
    void invalidIndexIsDetected(int index) {
        ArrayElements elements = new ArrayElements();

        assertThatThrownBy(() -> elements.elementAt(new int[]{10, 20}, index))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    /// ## 5. Как получить Flaky-тест
    /// Логика теста на ожиданиях по времени.
    @Disabled
    @Test
    void flaky() throws InterruptedException {
        CompletableFuture<String> greeting = new AsyncGreeting().greeting("reader");

        Thread.sleep(30);

        assertThat(greeting.isDone()).isTrue();
    }

    /// Правильно: ждать сайд-эффект или иной маркер для движения по тесту.
    @Test
    void waitForConcreteResult() throws Exception {
        CompletableFuture<String> greeting = new AsyncGreeting().greeting("reader");

        String result = greeting.get(1, TimeUnit.SECONDS);

        assertThat(result).isEqualTo("Hello, reader");
    }

    /// ## 6. Мок всего подряд
    /// Библиотека настоящая, но доменная книга заменена моком без необходимости.
    @Disabled
    @Test
    void domainObjectIsMocked() {
        Library library = new Library();
        Book book = mock(Book.class);

        library.add(book);

        assertThat(library.books()).containsExactly(book);
    }

    /// Правильно: та же настоящая библиотека, но книга создана обычным конструктором.
    @Test
    void realDomainObjectIsUsed() {
        Library library = new Library();
        Book book = new Book("First", 120);

        library.add(book);

        assertThat(library.books()).containsExactly(book);
    }

    /// ## 7. Зависимость между тестами
    /// Общее состояние влияет на результат.
    @Disabled
    @Test
    void dependentTest() {
        SHARED_STATE.add("Effective Java");

        assertThat(SHARED_STATE).hasSize(1);
    }

    /// Правильно: каждый тест самостоятельно готовит исходное состояние.
    @Test
    void everyTestCreatesItsOwnState() {
        Set<String> books = new HashSet<>();

        books.add("Clean Code");

        assertThat(books).containsExactly("Clean Code");
    }

    /// ## 8. Хрупкие `verify`
    /// Тест привязан к деталям вызовов, а не к результату.
    @Disabled
    @Test
    void brittleVerify() {
        NotificationGateway gateway = mock(NotificationGateway.class);
        when(gateway.send("reader@example.com", "Welcome!")).thenReturn(true);
        SubscriptionService service = new SubscriptionService(gateway);

        service.subscribe("reader@example.com");

        // Плохо: тест требует именно этот вызов, хотя результат подписки не проверен.
        verify(gateway).send("reader@example.com", "Welcome!");
    }

    /// Правильно: проверяется наблюдаемое поведение, а не конкретная реализация.
    @Test
    void behaviorIsCheckedInsteadOfImplementation() {
        NotificationGateway gateway = mock(NotificationGateway.class);
        when(gateway.send("reader@example.com", "Welcome!")).thenReturn(true);
        SubscriptionService service = new SubscriptionService(gateway);

        // Правильно: важно, что подписка создана, а не какой метод был вызван.
        assertThat(service.subscribe("reader@example.com")).isTrue();
        assertThat(service.isSubscribed("reader@example.com")).isTrue();
    }

    /// ## 9. Тест-гигант
    /// В одном методе смешаны разные проверяемые идеи.
    @Disabled
    @Test
    void giantTest() {
        Library library = new Library();
        Book book = new Book("First", 120);
        library.add(book);

        assertThat(book.title()).isEqualTo("First");
        assertThat(book.pages()).isEqualTo(120);
        assertThat(library.books()).hasSize(1);
    }

    /// Правильно: одна идея на тест, повторяющиеся входы оформляются параметризацией.
    @ParameterizedTest
    @ValueSource(strings = {"First", "Second"})
    void oneIdeaPerTest(String title) {
        assertThat(new Book(title, 120).title()).isEqualTo(title);
    }
}
