package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.TextAnalyzer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/// # Покрытие кода
///
/// ![](./doc-files/s08_coverage.png)
///
/// Покрытие кода тестами - это *хоть какая-то оценка*, насколько хорошо тестируется код.
///
/// JaCoCo показывает, какие строки и ветки выполнились во время тестов.
/// - генерирует удобные html-отчёты;
/// - отчёты интегрируется с Idea и Gitlab;
///
/// **ВАЖНО**:
/// - Покрытие помогает искать непроверенный код и риски, а не гнаться за процентом.
/// - Тест без проверок тоже даёт покрытие, поэтому число не гарантирует осмысленность проверок.
///
/// Иными словами: покрытие кода ещё не говорит о его надёжности, но **непокрытый код гарантировано не надёжен**.
///
class Section08_Coverage {

    private final TextAnalyzer analyzer = new TextAnalyzer();

    /// Этот тест проходит основную ветку `countWords`: текст не пустой, слова разделены пробелами.
    /// В отчёте выполненные строки и ветки будут отмечены зелёным.
    @Test
    void wordsAreCounted() {
        assertThat(analyzer.countWords("one two three")).isEqualTo(3);
    }

    /// Параметры проходят ветку пустого текста, включая `null` и пробельные строки.
    /// Метод `acronym` тесты не вызывают, поэтому он останется красным в отчёте,
    /// хотя все запущенные тесты будут зелёными.
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void emptyTextHasNoWords(String text) {
        assertThat(analyzer.countWords(text)).isZero();
    }
}
