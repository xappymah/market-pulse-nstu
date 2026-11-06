package academy.backend.interactive.seminar_6;


import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

/// # Stream API
/// ![](./doc-files/s01_intro.png)
///
/// # План
/// - Stream API - зачем нужен и как работает;
/// - Spliterator и параллельные стримы;
/// - Улучшим проект
///     - Новые команды - stats, compare, mover;
///     - Зарефачим код через стримы;
///
public class Section01_Intro {

    /// # Что такое Stream API?
    ///
    /// Stream API - декларативный движок, принесённый в Java 8 вместе с ФП
    /// ![](./doc-files/s01_meme.png)
    ///
    /// Ключевая концепция: последовательная (конвеерная) обработка элементов
    /// ![](./doc-files/s01_conveyor.png)
    ///
    /// Сначала промежуточные операции:
    /// - отфильтруй - `filter`;
    /// - преобразуй - `map`;
    /// - отсортируй - `sort`;
    ///
    /// а в конце - терминальная:
    /// - собери - `collect`;
    /// - выполни для каждого - `forEach`;
    ///
    static class StreamApiShowOff {

        /// Плюсы
        /// - Декларативность
        /// - Читаемость
        /// - Компактность
        /// - Ленивость
        /// - Параллелизм (из коробки)
        static void main() {
            Stream.of(" Stream ", "API", "", "Java", "stream", "  ", "conveyor", "API")
                    .filter(Predicate.not(String::isBlank))
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .flatMap(word -> Stream.of(word, word + "!"))
                    .distinct()
                    .sorted()
                    .skip(1)
                    .limit(8)
                    .peek(System.out::println)
                    .map(String::length)
                    .filter(length -> length > 2)
                    .forEach(length -> System.out.println("Длина: " + length));

        }

        static void withoutStreamApi() {
            List<String> words = List.of(" Stream ", "API", "", "Java", "stream", "  ", "conveyor", "API");
            Set<String> distinctWords = new LinkedHashSet<>();

            for (String word : words) {
                if (word.isBlank()) {
                    continue;
                }
                String normalized = word.trim().toLowerCase();
                distinctWords.add(normalized);
                distinctWords.add(normalized + "!");
            }

            List<String> sortedWords = new ArrayList<>(distinctWords);
            sortedWords.sort(null);

            int skip = 1;
            int limit = 8;
            int end = Math.min(skip + limit, sortedWords.size());
            for (int i = skip; i < end; i++) {
                String word = sortedWords.get(i);
                System.out.println(word);
                int length = word.length();
                if (length > 2) {
                    System.out.println("Длина: " + length);
                }
            }
        }
    }
}
