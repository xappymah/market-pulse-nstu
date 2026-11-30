package academy.backend.interactive.seminar_11;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/// # ScheduledExecutorService
///
/// ![Цикл while true и sleep или ScheduledExecutorService](./doc-files/s06_scheduler_meme.png)
///
/// [Источник шаблона: Memegen / Drake](https://api.memegen.link/templates/drake)
///
/// ## Разовый и периодический запуск
///
/// | Метод | Когда запускается | Что возвращает |
/// |---|---|---|
/// | `schedule(...)` | Один раз после задержки | `ScheduledFuture<?>` или `ScheduledFuture<V>` |
/// | `scheduleAtFixedRate(...)` | В плановые моменты `start + n × period` | `ScheduledFuture<?>` |
/// | `scheduleWithFixedDelay(...)` | После завершения предыдущего вызова и паузы | `ScheduledFuture<?>` |
///
/// Между запусками worker может выполнять другие задачи.
public class Section06_ScheduledExecutor {

    static class OneShotDemo {
        static void main() throws Exception {
            try (var scheduler = Executors.newSingleThreadScheduledExecutor()) {
                long start = System.currentTimeMillis();
                IO.println("main: планирую один запуск через две секунды");
                ScheduledFuture<String> result = scheduler.schedule(() -> {
                    IO.println("task: отложенный запуск через "
                            + (System.currentTimeMillis() - start) + " мс в "
                            + Thread.currentThread().getName());
                    return "Готово";
                }, 2, TimeUnit.SECONDS);
                IO.println("main: жду результат через get()");
                IO.println("main: " + result.get());
            }
        }
    }

    /// ## Fixed rate и fixed delay
    ///
    /// ![Fixed rate и fixed delay](./doc-files/s06_fixed_rate_delay.png)
    static class RateAndDelayDemo {
        static void main() throws Exception {
            compare(false);
            compare(true);
        }

        private static void compare(boolean fixedRate) throws Exception {
            var finished = new CountDownLatch(3);

            try (var scheduler = Executors.newSingleThreadScheduledExecutor()) {
                long start = System.currentTimeMillis();
                String mode = fixedRate ? "fixed rate" : "fixed delay";

                Runnable task = () -> {
                    long startedAt = System.currentTimeMillis() - start;
                    IO.println(mode + ": старт на " + startedAt + " мс в "+ Thread.currentThread().getName());
                    try {
                        TimeUnit.MILLISECONDS.sleep(150);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        IO.println(mode + ": финиш через " + (System.currentTimeMillis() - start) + " мс");
                        finished.countDown();
                    }
                };

                // У периодической задачи `get()` ждёт не очередной запуск,
                // а завершение самого `ScheduledFuture`: отмены или ошибки.
                // Пока повторы продолжаются, `get()` не возвращается.
                ScheduledFuture<?> job = fixedRate
                        ? scheduler.scheduleAtFixedRate(task, 0, 200, TimeUnit.MILLISECONDS)
                        : scheduler.scheduleWithFixedDelay(task, 0, 200, TimeUnit.MILLISECONDS);

                IO.println("main: " + mode + " запущен, жду три выполнения");
                finished.await();
                job.cancel(false);
                IO.println("main: " + mode + " отменён после трёх выполнений");
            }
        }
    }

    /// ## Ошибка периодической задачи
    ///
    /// ![Ошибка периодической задачи](./doc-files/s06_failure.png)
    ///
    /// Если исключение вышло из `run()`, scheduler больше не запустит это задание.
    /// Причину можно получить через `ScheduledFuture.get()`.
    /// Если ожидаемая ошибка обработана внутри `run()` и метод завершился нормально,
    /// следующая попытка произойдёт по расписанию.
    ///
    static class PeriodicFailureDemo {
        static void main() throws Exception {
            var attempts = new AtomicInteger();
            try (var scheduler = Executors.newSingleThreadScheduledExecutor()) {
                ScheduledFuture<?> job = scheduler.scheduleWithFixedDelay(() -> {
                    int attempt = attempts.incrementAndGet();
                    IO.println("task: запуск №" + attempt + " в " + Thread.currentThread().getName());
                    try {
                        TimeUnit.SECONDS.sleep(2);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    if (attempt == 2) {
                        throw new IllegalStateException("Источник недоступен");
                    }
                    IO.println("task: запуск №" + attempt + " завершился нормально");
                }, 0, 1, TimeUnit.SECONDS);

                IO.println("main: get() ждёт завершение периодического задания, а не первый запуск");
                try {
                    job.get();
                } catch (ExecutionException e) {
                    IO.println("main: повторы прекращены: " + e.getCause());
                }
            }
        }
    }
}
