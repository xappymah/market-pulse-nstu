package academy.backend.interactive.seminar_10;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Exchanger;
import java.util.concurrent.Phaser;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicReference;

/// # Готовые синхронизаторы
///
/// Мониторы и synchronized-блоки — базовый рабочий инструмент, но для типовых
/// сценариев он слишком тяжеловесен.
///
/// Готовые синхронизаторы решают те же задачи более явно и гибко.
class Section06_Synchronizers {

    /// ## `CountDownLatch`
    /// Одноразовый счётчик, который уменьшается через countDown, а await ждёт нуля.
    ///
    /// Пример использования: параллельная загрузка файлов перед сборкой общего отчёта.
    @Test
    void latchWaitsForAllTasks() throws InterruptedException {
        CountDownLatch completed = new CountDownLatch(2);
        Runnable slow = () -> work("slow", 2_000, completed);
        Runnable fast = () -> work("fast", 1_000, completed);

        new Thread(slow).start();
        new Thread(fast).start();
        IO.println("main: жду завершения обеих задач через await");
        completed.await();

        IO.println("main: обе задачи завершены, продолжаю работу");
    }

    private static void work(String name, long delay, CountDownLatch completed) {
        try {
            IO.println(name + ": начало работы");
            Thread.sleep(delay);
            IO.println(name + ": завершение через " + delay + " мс");
            completed.countDown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /// ## `Semaphore`
    /// Хранит ограниченное число разрешений, которые потоки получают и возвращают.
    ///
    /// Пример использования: ограничение количества одновременных запросов к API или ресурсу.
    @Test
    void semaphoreLimitsPermits() throws InterruptedException {
        Semaphore semaphore = new Semaphore(3);

        ThreadGroup g = new ThreadGroup("g");
        for (int i = 0; i < 10; i++) {
            final int idx = i;
            new Thread(g, () -> {
                try {
                    IO.println(idx + ": жду разрешение");
                    semaphore.acquire();
                    IO.println(idx + ": разрешение получено, работаю");
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    IO.println(idx + ": разрешение возвращено");
                    semaphore.release();
                }
            }).start();
        }

        while (g.activeCount() > 0) {
            Thread.sleep(500);
        }
        IO.println("main: все задачи использовали ресурс по очереди");
    }

    private static void usePermit(Semaphore semaphore, String name) {

    }

    /// ## `CyclicBarrier`
    /// Общая точка ожидания, которая выпускает участников, когда пришли все.
    ///
    /// Пример использования: переход нескольких потоков к следующему шагу вычислений.
    @Test
    void barrierReleasesAllParticipants() throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(3);
        Runnable slow = () -> waitAtBarrier(barrier, "slow", 2_000);
        Runnable fast = () -> waitAtBarrier(barrier, "fast", 1_000);

        new Thread(slow).start();
        new Thread(fast).start();
        IO.println("main: тоже жду на барьере");
        barrier.await();

        IO.println("Все три участника прошли барьер");
    }

    private static void waitAtBarrier(CyclicBarrier barrier, String name, long delay) {
        try {
            Thread.sleep(delay);
            IO.println(name + ": готов и жду остальных");
            barrier.await();
            IO.println(name + ": продолжаю после барьера");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /// И мириады других синхронизаторов: [Phaser], [Exchanger], [java.util.concurrent.locks.ReentrantReadWriteLock] итд
    private static final int OTHERS = 0;

}
