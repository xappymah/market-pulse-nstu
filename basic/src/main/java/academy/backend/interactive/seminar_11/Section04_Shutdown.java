package academy.backend.interactive.seminar_11;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/// # Завершение работы исполнителя
///
/// | Метод | Новые задачи | Уже принятые задачи | Ждёт? |
/// |---|---|---|---|
/// | `shutdown()` | Отклоняются | Активные и ожидающие выполняются | Нет |
/// | `shutdownNow()` | Отклоняются | Активным запрашивается interrupt; ожидающие возвращаются списком | Нет |
/// | `awaitTermination(...)` | Приём не меняется | Сам не останавливает задачи | Да, до остановки или таймаута |
/// | `close()` | Отклоняются | Сначала как `shutdown`; при interrupt ожидания — `shutdownNow` | Да, без таймаута |
///
/// `close()` и `AutoCloseable` появились у `ExecutorService` в Java 19.
/// В `ThreadPoolExecutor` метод `shutdownNow()` извлекает ожидающие задачи,
/// но не отменяет автоматически связанные с ними `Future`.
public class Section04_Shutdown {

    static class GracefulShutdownDemo {
        static void main() throws Exception {
            var release = new CountDownLatch(1);

            try (var pool = Executors.newSingleThreadExecutor()) {
                Future<String> active = pool.submit(() -> {
                    IO.println("active: старт в " + Thread.currentThread().getName());
                    release.await();
                    TimeUnit.SECONDS.sleep(2);
                    IO.println("active: финиш");
                    return "Активная задача завершена";
                });
                Future<String> queued = pool.submit(() -> {
                    IO.println("queued: наконец стартовала в " + Thread.currentThread().getName());
                    TimeUnit.SECONDS.sleep(1);
                    IO.println("queued: финиш");
                    return "Задача из очереди тоже выполнена";
                });

                pool.shutdown();
                IO.println("main: shutdown вернул управление; terminated=" + pool.isTerminated());
                try {
                    pool.submit(() -> "Новая задача");
                } catch (RejectedExecutionException e) {
                    IO.println("main: после shutdown новая задача отклонена");
                }

                release.countDown();
                IO.println("main: жду active через get()");
                IO.println(active.get());
                IO.println("main: жду queued через get()");
                IO.println(queued.get());
                IO.println("main: awaitTermination="
                        + pool.awaitTermination(1, TimeUnit.SECONDS));
            }
        }
    }

    /// ## Java 17 и Java 19+
    ///
    /// ```java
    /// // Java 17
    /// var pool = Executors.newFixedThreadPool(2);
    /// try {
    ///     pool.submit(task);
    /// } finally {
    ///     pool.shutdown();
    /// }
    /// pool.awaitTermination(1, TimeUnit.MINUTES);
    ///
    /// // Java 19+
    /// try (var pool = Executors.newFixedThreadPool(2)) {
    ///     pool.submit(task);
    /// }
    /// ```
    ///
    /// При выходе из try-with-resources `close()` ждёт завершения принятых задач.
    static class ShutdownNowDemo {
        static void main() throws Exception {
            var started = new CountDownLatch(1);

            try (var pool = Executors.newSingleThreadExecutor()) {
                Future<?> active = pool.submit(() -> {
                    started.countDown();
                    IO.println("active: начала долгую работу в " + Thread.currentThread().getName());
                    try {
                        TimeUnit.SECONDS.sleep(30);
                        IO.println("active: этот финиш не должен быть напечатан");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        IO.println("active: получила interrupt и останавливается");
                    }
                });
                started.await();

                Future<String> queued = pool.submit(() -> {
                    IO.println("queued: этот старт не должен быть напечатан");
                    TimeUnit.SECONDS.sleep(1);
                    return "Не должна выполниться";
                });
                IO.println("main: активная задача работает, вторая ждёт в очереди");
                TimeUnit.SECONDS.sleep(2);

                List<Runnable> notStarted = pool.shutdownNow();
                queued.cancel(false);
                IO.println("main: shutdownNow извлёк из очереди задач: " + notStarted.size());

                IO.println("main: жду реакцию активной задачи через get()");
                active.get();
                IO.println("main: Future извлечённой задачи отменён вручную: "
                        + queued.isCancelled());
                IO.println("main: awaitTermination="
                        + pool.awaitTermination(1, TimeUnit.SECONDS));
            }
        }
    }
}
