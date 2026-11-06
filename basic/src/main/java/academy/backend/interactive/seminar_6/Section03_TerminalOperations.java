package academy.backend.interactive.seminar_6;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// # Основные **терминальные** операции
public class Section03_TerminalOperations {

    /// ## [Stream#forEach(Consumer)]
    ///
    /// Выполняет действие над каждым элементом.
    static class ForEachExample {
        /// ![](./doc-files/s03_foreach.png)
        static void main() {
            Stream.of("Java", "Stream", "API")
                    .forEach(System.out::println);
        }
    }

    /// ## [Stream#collect(Collector)]
    ///
    /// Собирает стрим во что-то - в коллекцию, в мапу, в строку  и т.д.
    static class CollectExample {
        static void main() {
            List<String> words = Stream.of("Java", "Stream", "API")
                    .collect(Collectors.toList());
            System.out.println(words);

            // краткая альтернатива для попсовых коллекций
            words = Stream.of("Java", "Stream", "API")
                    .toList();
            System.out.println(words);

            // сбор в строку
            String str = Stream.of("Java", "Stream", "API")
                    .collect(Collectors.joining());
            System.out.println(str);

            // группировка по длине
            Map<Integer, List<String>> wordsByLength = Stream.of("Java", "Stream", "API", "Code")
                    .collect(Collectors.groupingBy(
                            String::length,
                            TreeMap::new,
                            Collectors.toList()));
            System.out.println(wordsByLength);
        }
    }

    /// ## [Stream#reduce(Object, BinaryOperator)]
    ///
    /// "Сжатие" стрима: элементы схлопываются в один результат, применяя бинарную операцию.
    static class ReduceExample {
        /// ![](./doc-files/s03_reduce.png)
        static void main() {
            int sum = Stream.of(1, 2, 3, 4, 5)
                    .reduce(0, Integer::sum);
            System.out.println("Сумма: " + sum);

            // сбор в строку через конкатенацию - альтернатива collect(joining)
            String concat = Stream.of("1", "2", "3", "4", "5")
                    .reduce("", String::concat);
            System.out.println("Строка: " + concat);
        }
    }

    /// ## [Stream#findFirst()] и [Stream#findAny()]
    ///
    /// Находит первый или любой элемент. Обычно используется вместе с [Stream#filter(Predicate)].
    ///
    /// Обрывает обработку стрима, если есть что отдать.
    static class FindFirstAnyExample {
        /// ![](./doc-files/s03_findfirstfindany.png)
        static void main() {
            Stream.of("Java", "Stream", "API")
                    .findFirst()
                    .ifPresent(word -> System.out.println("Первый: " + word));

            Stream.of("Java", "Stream", "API")
                    .findAny()
                    .ifPresent(word -> System.out.println("Любой: " + word));
        }
    }

    /// ## [Stream#count()], [Stream#max(Comparator)] и [Stream#min(Comparator)]
    ///
    /// Возвращают количество элементов, максимальный/минимальный элемент.
    static class CountMaxMinExample {
        static void main() {
            List<Integer> numbers = List.of(4, 2, 8, 1, 6);

            long count = numbers.stream().count();
            System.out.println("Количество: " + count);

            numbers.stream()
                    .max(Comparator.naturalOrder())
                    .ifPresent(max -> System.out.println("Максимум: " + max));

            numbers.stream()
                    .min(Comparator.naturalOrder())
                    .ifPresent(min -> System.out.println("Минимум: " + min));
        }
    }

    /// ## [Stream#allMatch(Predicate)], [Stream#anyMatch(Predicate)] и [Stream#noneMatch(Predicate)]
    ///
    /// Проверяет, удовлетворяют ли условию элементы: все, хоть один, ни один.
    ///
    /// Обрывает обработку стрима, если ответ найден.
    static class AllAnyNoneMatchExample {
        static void main() {
            List<Integer> numbers = List.of(2, 4, 6, 8);

            boolean allEven = numbers.stream().allMatch(number -> number % 2 == 0);
            boolean anyGreaterThanSix = numbers.stream().anyMatch(number -> number > 6);
            boolean noneNegative = numbers.stream().noneMatch(number -> number < 0);

            System.out.println("Все чётные: " + allEven);
            System.out.println("Есть число больше шести: " + anyGreaterThanSix);
            System.out.println("Нет отрицательных: " + noneNegative);
        }
    }
}
