package academy.backend.interactive.seminar_11;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/// # Executor Framework
///
/// Пишем код задачи, а создание потоков и запуск поручаем исполнителю.
///
/// ![Основные компоненты](./doc-files/s02_components.png)
public class Section02_ExecutorFramework {


    /// ## `Runnable` и `Callable`
    /// - `Runnable.run()` не возвращает значение и не объявляет checked exceptions.
    /// - `Callable<T>.call()` возвращает `T` и допускает checked exceptions.
    ///
    /// ## `execute` и `submit`
    ///
    /// - `execute(Runnable)` передаёт действие и не возвращает объект результата.
    /// - `submit(Callable<T>)` возвращает `Future<T>`, через который получаем результат или отменяем задачу.
    static class SubmitDemo {
        static void main() throws Exception {
            try (var pool = Executors.newFixedThreadPool(2)) {
                pool.execute(() -> cook("execute: заказ", 5));

                Future<String> receipt = pool.submit(() -> cook("submit: заказ", 3));
                IO.println("main: задачи отправлены, жду только результат submit");
                IO.println("main: " + receipt.get());
                IO.println("main: результат submit получен, жду execute при закрытии пула");
            }
            IO.println("main: обе задачи завершены");
        }

        private static String cook(String name, long seconds) {
            IO.println(name + ": старт в " + Thread.currentThread().getName());
            try {
                TimeUnit.SECONDS.sleep(seconds);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            IO.println(name + ": финиш в " + Thread.currentThread().getName());
            return name + " готов";
        }
    }

    /// ## Несколько задач
    ///
    /// - `invokeAll(jobs)` ждёт все задачи и возвращает список `Future`.
    /// - `invokeAll(jobs, timeout, unit)` ограничивает ожидание и отменяет незавершённые задачи.
    /// - `invokeAny(jobs)` возвращает один успешный результат и отменяет остальные незавершённые задачи.
    /// - `invokeAny(jobs, timeout, unit)` при истечении времени бросает `TimeoutException`.
    static class BatchDemo {
        static void main() throws Exception {
            List<Callable<String>> jobs = List.of(
                    job("салат", 3),
                    job("десерт", 2));

            try (var pool = Executors.newFixedThreadPool(2)) {
                IO.println("main: invokeAll отправил две задачи и ждёт обе");
                for (Future<String> result : pool.invokeAll(jobs)) {
                    IO.println("main: invokeAll получил " + result.get());
                }

                IO.println("main: invokeAny отправил задачи повторно и ждёт первый успех");
                IO.println("main: invokeAny вернул " + pool.invokeAny(jobs));
                IO.println("main: жду остановку остальных задач при закрытии пула");
            }
            IO.println("main: пул закрыт");
        }

        private static Callable<String> job(String dish, long delaySeconds) {
            return () -> {
                IO.println(dish + ": начали готовить в " + Thread.currentThread().getName());
                TimeUnit.SECONDS.sleep(delaySeconds);
                IO.println(dish + ": готово в " + Thread.currentThread().getName());
                return dish;
            };
        }
    }
}
