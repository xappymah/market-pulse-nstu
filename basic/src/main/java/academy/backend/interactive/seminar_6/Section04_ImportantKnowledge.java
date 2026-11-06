package academy.backend.interactive.seminar_6;

import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/// # Что важно знать
///
/// ![](./doc-files/s04_intro.png)
public class Section04_ImportantKnowledge {

    /// ## Элементы проходят конвейер по одному
    ///
    /// Каждый элемент проходит всю цепочку операций до конца,
    /// прежде чем обработка перейдёт к следующему элементу.
    static class ElementByElementExample {
        static void main() {
            Stream.of(1, 2, 3, 4)
                    .filter(number -> {
                        System.out.println("filter: " + number);
                        return number % 2 == 0;
                    })
                    .map(number -> {
                        System.out.println("map: " + number);
                        return number * 10;
                    })
                    .forEach(number -> System.out.println("forEach: " + number));
        }
    }

    /// ## Ленивость
    ///
    /// Пока не вызвана терминальная операция, элементы стрима не обрабатываются.
    static class LazyExample {
        static void main() {
            Stream<String> stream = Stream.of("Java", "Stream", "API")
                    .map(word -> {
                        System.out.println("map: " + word);
                        return word.toUpperCase();
                    });

            System.out.println("Терминальной операции ещё не было — map не выполнялся");

            stream.forEach(word -> System.out.println("forEach: " + word));
        }
    }

    /// ## Стримы для примитивов
    ///
    /// `IntStream` и `LongStream` работают с примитивами без упаковки
    /// в `Integer` и `Long`, поэтому избегают лишнего боксинга.
    static class PrimitiveStreamsExample {
        static void main() {
            Stream<Integer> boxedNumbers = Stream.of(1, 2, 3, 4);
            int boxedSum = boxedNumbers.reduce(0, Integer::sum);

            int intSum = IntStream.of(1, 2, 3, 4).sum();
            long longSum = LongStream.of(1, 2, 3, 4).sum();

            System.out.println("Stream<Integer>: " + boxedSum);
            System.out.println("IntStream: " + intSum);
            System.out.println("LongStream: " + longSum);
        }
    }

    /// ## Стрим нельзя переиспользовать
    ///
    /// После терминальной операции стрим считается использованным.
    /// Повторный вызов операции приведёт к `IllegalStateException`.
    static class SingleUseExample {
        static void main() {
            Stream<String> stream = Stream.of("Java", "Stream", "API");
            stream.forEach(System.out::println);

            try {
                stream.forEach(System.out::println);
            } catch (IllegalStateException e) {
                System.out.println("Повторное использование: " + e.getMessage());
            }
        }
    }
}
