package academy.backend.interactive.seminar_11;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/// # Future: состояние и результат задачи
///
/// ![Future как карточка задачи](./doc-files/s03_future.png)
///
/// ## Основные операции
///
/// | Вызов | Что наблюдаем |
/// |---|---|
/// | `get()` | Результат; при ошибке задачи — `ExecutionException` |
/// | `get(timeout, unit)` | При таймауте — `TimeoutException`; задача продолжает работать |
/// | `cancel(true)` | Запрос отмены и прерывания |
/// | `get()` после отмены | `CancellationException` |
/// | `isDone()` | `true` при результате, ошибке или отмене |
public class Section03_Future {

    static class ResultAndErrorDemo {
        static void main() throws Exception {
            try (var pool = Executors.newSingleThreadExecutor()) {
                Future<String> ready = pool.submit(() -> {
                    IO.println("ready: старт в " + Thread.currentThread().getName());
                    TimeUnit.SECONDS.sleep(2);
                    IO.println("ready: финиш");
                    return "Заказ готов";
                });
                IO.println("main: жду результат первой задачи через get()");
                IO.println(ready.get());

                // - Исключение из `execute(Runnable)` выходит из `run()`: worker завершается,
                //   вызывается его `UncaughtExceptionHandler`.
                // - Исключение из `submit(Callable<T>)` сохраняется в `Future`;
                //   `get()` бросает `ExecutionException` с исходной причиной.
                Future<?> failed = pool.submit(() -> {
                    IO.println("failed: старт в " + Thread.currentThread().getName());
                    TimeUnit.SECONDS.sleep(2);
                    throw new IllegalStateException("Закончился ингредиент");
                });
                IO.println("main: жду вторую задачу, которая завершится ошибкой");
                try {
                    failed.get();
                } catch (ExecutionException e) {
                    IO.println("main: submit сохранил ошибку: " + e.getCause());
                }
                IO.println("main: жду закрытие пула");
            }
            IO.println("main: пул закрыт");
        }
    }

    /// ## Таймаут ожидания и отмена
    ///
    /// ![Отмена задачи](./doc-files/s03_cancel.png)
    ///
    /// - После `get(timeout, unit)` работа задачи не прекращается.
    static class TimeoutAndCancelDemo {
        static void main() throws Exception {
            var started = new CountDownLatch(1);
            var stopped = new CountDownLatch(1);

            try (var pool = Executors.newSingleThreadExecutor()) {
                Future<?> task = pool.submit(() -> {
                    started.countDown();
                    try {
                        while (true) {
                            IO.println("task: продолжает работать в " + Thread.currentThread().getName());
                            TimeUnit.SECONDS.sleep(2);
                        }
                    } catch (InterruptedException e) {
                        IO.println("task: получила interrupt и останавливается");
                        Thread.currentThread().interrupt();
                    } finally {
                        stopped.countDown();
                    }
                });

                started.await();
                IO.println("main: жду задачу не дольше трёх секунд");
                try {
                    task.get(3, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    IO.println("main: таймаут get, но задача отменена? " + task.isCancelled());
                }

                IO.println("main: запрашиваю отмену с interrupt");
                task.cancel(true);
                stopped.await();
                try {
                    task.get();
                } catch (CancellationException e) {
                    IO.println("main: после отмены результата нет: CancellationException");
                }
            }
        }
    }
}
