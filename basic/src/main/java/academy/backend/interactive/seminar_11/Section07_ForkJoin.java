package academy.backend.interactive.seminar_11;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.TimeUnit;

/// # ForkJoinPool
///
/// Разбиваем вычисление на независимые подзадачи и объединяем результаты.
///
/// - `RecursiveTask<V>` возвращает результат вычисления.
/// - `RecursiveAction` выполняет действие без результата.
/// - Оба класса наследуют `ForkJoinTask`; код подзадачи пишем в `compute()`.
/// - `ForkJoinPool.invoke(task)` выполняет задачу и ждёт её результат.
///
/// ## Work stealing
///
/// У каждого worker есть собственная deque подзадач.
/// Свою работу worker обычно берёт в порядке LIFO, а при простое крадёт задачу
/// с противоположного конца чужой deque. Начатую работу другой worker не забирает.
///
/// ![Work stealing](./doc-files/s07_work_stealing.png)
public class Section07_ForkJoin {

    /// ## Рекурсивно-параллельное суммирование
    ///
    /// ![](./doc-files/s07_sample.png)
    ///
    /// 1. Небольшой диапазон обрабатываем обычным циклом.
    /// 2. Большой делим на независимые части.
    /// 3. Вызываем `fork()` для одной части, `compute()` для другой и объединяем через `join()`.

    static class KitchenDemo {
        static void main() {
            int[] portions = {2, 1, 3, 2, 4, 1, 2, 1};
            try (var pool = new ForkJoinPool(2)) {
                IO.println("main: запускаю общую задачу и жду результат через invoke()");
                long total = pool.invoke(new PortionsTask(portions, 0, portions.length, 2));
                IO.println("main: всего порций: " + total);
            }
        }
    }

    static final class PortionsTask extends RecursiveTask<Long> {
        private final int[] portions;
        private final int from;
        private final int to;
        private final int threshold;

        PortionsTask(int[] portions, int from, int to, int threshold) {
            this.portions = portions;
            this.from = from;
            this.to = to;
            this.threshold = threshold;
        }

        @Override
        protected Long compute() {
            String worker = Thread.currentThread().getName();
            IO.println(worker + ": получил диапазон [" + from + "; " + to + ")");

            if (to - from <= threshold) {
                // === СЧИТАЮ САМ ===
                IO.println(worker + ": считает [" + from + "; " + to + ") без разбиения");
                try {
                    TimeUnit.SECONDS.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                long sum = 0;
                for (int i = from; i < to; i++) {
                    sum += portions[i];
                }
                IO.println(worker + ": диапазон [" + from + "; " + to + ") дал " + sum);
                return sum;
            } else {
                // === ДЕЛИМ ПОПОЛАМ ===
                int middle = (from + to) / 2;

                // -- В ДРУГОЙ ПОТОК --
                var left = new PortionsTask(portions, from, middle, threshold);
                IO.println(worker + ": делит [" + from + "; " + to + ") на [" + from + "; "
                        + middle + ") и [" + middle + "; " + to + ")");
                left.fork();
                IO.println(worker + ": отправил левую часть через fork(), сам считает правую");

                // -- РЕКУРСИВНО САМИ --
                var right = new PortionsTask(portions, middle, to, threshold);
                long rightSum = right.compute();
                IO.println(worker + ": правая часть готова, ждёт левую через join()");

                // -- РЕЗУЛЬТАТ ДРУГОГО ПОТОКА --
                long leftSum = left.join();
                IO.println(worker + ": объединяет " + leftSum + " + " + rightSum);

                return leftSum + rightSum;
            }
        }
    }

}
