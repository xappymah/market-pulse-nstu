package academy.backend.interactive.seminar_11;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/// # Настройка `ThreadPoolExecutor`
///
/// ```java
/// new ThreadPoolExecutor(
///         2, 4,
///         30, TimeUnit.SECONDS,
///         new ArrayBlockingQueue<>(8),
///         threadFactory,
///         new ThreadPoolExecutor.AbortPolicy());
/// ```
///
/// - `corePoolSize = 2`, `maximumPoolSize = 4`.
/// - Очередь имеет 8 мест.
/// - Потоки сверх core завершаются после 30 секунд простоя.
/// - `ThreadFactory` задаёт имена и другие параметры потоков.
/// - `AbortPolicy` сообщает об отказе исключением.
///
/// ## Порядок приёма новой задачи
///
/// ![Порядок приёма задачи](./doc-files/s05_admission.png)
///
public class Section05_PoolConfiguration {

    /// ## Что растёт при перегрузке
    ///
    /// ![Рост пула при перегрузке](./doc-files/s05_growth.png)
    static class PoolGrowthDemo {
        static void main() throws Exception {
            showGrowth("fixed", (ThreadPoolExecutor) Executors.newFixedThreadPool(2));
            showGrowth("cached", (ThreadPoolExecutor) Executors.newCachedThreadPool());
            showGrowth("bounded", new ThreadPoolExecutor(
                    2, 4,
                    30, TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(4)));
        }

        private static void showGrowth(String name, ThreadPoolExecutor pool) throws Exception {
            var release = new CountDownLatch(1);
            IO.println("main: отправляю 8 задач в " + name);
            try (pool) {
                for (int i = 1; i <= 8; i++) {
                    int id = i;
                    pool.execute(() -> {
                        IO.println(name + ": задача №" + id + " стартовала в "
                                + Thread.currentThread().getName());
                        try {
                            release.await();
                            TimeUnit.SECONDS.sleep(1);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        IO.println(name + ": задача №" + id + " завершена");
                    });
                }
                IO.println(name + ": worker=" + pool.getPoolSize()
                        + ", очередь=" + pool.getQueue().size());
                release.countDown();
                IO.println("main: задачи отпущены, жду закрытие " + name);
            }
            IO.println("main: " + name + " закрыт");
        }
    }

    /// ## Неограниченная очередь не решает перегрузку
    ///
    /// Она лишь позволяет накапливать задачи: растут ожидание и расход памяти.
    ///
    /// ![Неограниченная очередь задач — всё нормально](./doc-files/s05_unbounded_queue_meme.png)
    static class UnboundedQueueDemo {
        static void main() throws Exception {
            try (var pool = Executors.newFixedThreadPool(2)) {
                for (int i = 1; i <= 20; i++) {
                    final int id = i;
                    final long submittedAt = System.currentTimeMillis();

                    pool.execute(() -> {
                        long startedAt = System.currentTimeMillis();
                        IO.println("№" + id + ": старт через " + (startedAt - submittedAt)
                                + " мс после отправки в " + Thread.currentThread().getName());
                        try {
                            TimeUnit.MILLISECONDS.sleep(400);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        IO.println("№" + id + ": завершена через "
                                + (System.currentTimeMillis() - submittedAt) + " мс после отправки");
                    });
                }
                IO.println("main: все 20 задач отправлены, жду выполнение очереди");
            }
            IO.println("main: очередь пуста, пул закрыт");
        }
    }

    /// ## Политики отказа
    ///
    /// | Политика | Последствие |
    /// |---|---|
    /// | `AbortPolicy` | `RejectedExecutionException`: отказ виден вызывающему коду |
    /// | `CallerRunsPolicy` | Задачу выполняет вызывающий поток, если пул не остановлен |
    /// | `DiscardPolicy` | Задача отбрасывается без уведомления |
    /// | `DiscardOldestPolicy` | Удаляет первую задачу из очереди и повторяет отправку новой |
    ///
    /// В каждом пуле один worker и одно место в очереди. Задача №1 выполняется,
    /// №2 ждёт, а судьба №3 зависит от выбранной политики.
    static class RejectionDemo {
        static void main() throws Exception {
            List<RejectedExecutionHandler> policies = List.of(
                    new ThreadPoolExecutor.AbortPolicy(),
                    new ThreadPoolExecutor.CallerRunsPolicy(),
                    new ThreadPoolExecutor.DiscardPolicy(),
                    new ThreadPoolExecutor.DiscardOldestPolicy());
            for (RejectedExecutionHandler policy : policies) {
                demonstrate(policy);
            }
        }

        private static void demonstrate(RejectedExecutionHandler policy) throws Exception {
            IO.println("\n=== " + policy.getClass().getSimpleName() + " ===");
            var started = new CountDownLatch(1);
            var release = new CountDownLatch(1);
            try (var pool = new ThreadPoolExecutor(
                    1, 1,
                    0, TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(1),
                    policy)) {
                pool.execute(waitingTask(1, started, release));
                started.await();
                pool.execute(waitingTask(2, new CountDownLatch(0), release));

                IO.println("main: отправляю задачу №3 в заполненный пул");
                try {
                    pool.execute(immediateTask(3));
                } catch (RejectedExecutionException e) {
                    IO.println("main: обработал отказ задачи №3: "
                            + e.getClass().getSimpleName());
                }
                IO.println("main: очередь после решения политики: " + pool.getQueue());

                release.countDown();
                IO.println("main: жду завершение принятых задач");
            }
            IO.println("main: пул закрыт");
        }

        private static Runnable waitingTask(int id, CountDownLatch started, CountDownLatch release) {
            return new Runnable() {
                @Override
                public void run() {
                    started.countDown();
                    IO.println("№" + id + ": стартовала в " + Thread.currentThread().getName());
                    try {
                        release.await();
                        TimeUnit.SECONDS.sleep(1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    IO.println("№" + id + ": завершена");
                }

                @Override
                public String toString() {
                    return "№" + id;
                }
            };
        }

        private static Runnable immediateTask(int id) {
            return new Runnable() {
                @Override
                public void run() {
                    IO.println("№" + id + ": выполняется в " + Thread.currentThread().getName());
                }

                @Override
                public String toString() {
                    return "№" + id;
                }
            };
        }
    }

    /// ## Готовые варианты исполнителей
    ///
    /// | Вариант | Поведение |
    /// |---|---|
    /// | `newFixedThreadPool(n)` | `n` worker; неограниченная очередь |
    /// | `newSingleThreadExecutor()` | Один worker; задачи выполняются по очереди |
    /// | `newCachedThreadPool()` | Переиспользует свободные потоки, при необходимости создаёт новые |
    /// | `ScheduledThreadPoolExecutor` | Отложенные и периодические задачи |
    /// | `ForkJoinPool` | Разбиение задач и work stealing |
    static class ExecutorVariants {
    }
}
