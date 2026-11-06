package academy.backend.interactive.seminar_6;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/// # Основные **промежуточные** операции
public class Section02_Operations {

    /// ## [Stream#filter(Predicate)]
    ///
    /// Проверяет каждый элемент типа `T` на соответствие предикату
    static class FilterExample {
        /// ![](./doc-files/s02_filter.png)
        static void main() {
            Stream.of("Java", "", "Stream", "  ", "API")
                    .filter(Predicate.not(String::isBlank))
                    .forEach(System.out::println);
        }
    }

    /// ## [Stream#map(Function)]
    ///
    /// Преобразует элемент `T` в `R` с помощью переданной функции, порождая стрим из `R`.
    ///
    static class MapExample {
        /// ![](./doc-files/s02_map.png)
        static void main() {
            Function<String, Integer> toLength = String::length;
            Stream.of("Java", "Stream", "API")
                    .map(toLength)
                    .forEach(System.out::println);
        }
    }

    /// ## [Stream#peek(Consumer)]
    ///
    /// Выполняет операцию над элементом, **но не меняет его**.
    ///
    /// Обычно, используется для логгирования.
    ///
    static class PeekExample {
        /// ![](./doc-files/s02_peek.png)
        static void main() {
            Consumer<String> log = word -> System.out.println("До map: " + word);
            Stream.of("Java", "Stream", "API")
                    .peek(log)
                    .map(String::toUpperCase)
                    .forEach(word -> System.out.println("После map: " + word));
        }
    }

    /// ## [Stream#distinct()]
    ///
    /// Удаляет дубликаты, оставляя в стриме только уникальные элементы.
    ///
    static class DistinctExample {
        static void main() {
            Stream.of("Java", "Java", "Stream", "API", "Stream")
                    .distinct()
                    .forEach(System.out::println);
        }
    }

    /// ## [Stream#skip(long)()] и [Stream#limit(long)]
    ///
    /// `skip` пропускает указанное кол-во элементов, а `limit` - ограничивает на указанное кол-во элменетов.
    ///
    static class SkipLimitExample {
        static void main() {
            Stream.of(1, 2, 3, 4, 5, 6, 7, 8, 9)
                    .skip(2)
                    .limit(4)
                    .forEach(System.out::println);
        }
    }

    /// ## [Stream#flatMap(Function)]
    ///
    /// Разворачивает коллекции, делая из стрима коллекций стрим элементов.
    ///
    static class FlatMapExample {
        /// ![](./doc-files/s02_flatmap.png)
        static void main() {
            Stream.of(
                            List.of("Java", "Stream"),
                            List.of("API"),
                            List.of("без", "вложенности")
                    )
                    .flatMap(List::stream)
                    .forEach(System.out::println);
        }
    }
}
