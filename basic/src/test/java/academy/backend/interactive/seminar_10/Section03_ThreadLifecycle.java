package academy.backend.interactive.seminar_10;

import org.junit.jupiter.api.Test;

/// # Жизненный цикл потока в Java
///
/// ![Жизненный цикл потока](./doc-files/s03_thread_lifecycle.png)
///
/// - Классический `Thread` связан с потоком ОС.
/// - Когда и на каком ядре он исполняется, решает планировщик (scheduler) ОС.
/// - Виртуальные потоки (Virtual Threads™) рассмотрим на другом семинаре.
///
/// ## Состояния
/// - `NEW` — создан, но не стартовал.
/// - `RUNNABLE` — готов или уже исполняется.
/// - `BLOCKED` — ждёт монитор для входа в synchronized.
/// - `WAITING` и `TIMED_WAITING` — ожидание других потоков с/без таймера.
/// - `TERMINATED` — работа завершена.
///
class Section03_ThreadLifecycle {

    /// NEW до start, RUNNABLE во время работы, TERMINATED после завершения и join.
    @Test
    void showNewRunnableAndTerminated() throws InterruptedException {
        Thread worker = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                // Удерживаем поток в работе до interrupt.
            }
        });
        IO.println("До start: " + worker.getState());

        worker.start();
        IO.println("Во время работы: " + worker.getState());

        worker.interrupt();
        worker.join();
        IO.println("После join: " + worker.getState());
    }

    /// Main удерживает монитор, поэтому worker находится в BLOCKED.
    @Test
    void showBlocked() throws InterruptedException {
        Object lock = new Object();
        Thread worker = new Thread(() -> {
            synchronized (lock) {
                IO.println("Worker вошёл в synchronized после освобождения монитора");
            }
        });

        IO.println("main хватает монитор до начала потока");
        synchronized (lock) {
            worker.start();
            Thread.sleep(2_000);
            IO.println("Ожидание монитора: " + worker.getState());
        }
        worker.join();
    }

    /// wait без таймаута переводит worker в WAITING до notifyAll.
    @Test
    void showWaiting() throws InterruptedException {
        Object monitor = new Object();
        Thread worker = new Thread(() -> {
            synchronized (monitor) {
                try {
                    monitor.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        worker.start();

        Thread.sleep(2_000);
        IO.println("Во время wait: " + worker.getState());
        synchronized (monitor) {
            monitor.notifyAll();
        }
        worker.join();
    }

    /// sleep переводит worker в TIMED_WAITING, interrupt завершает его досрочно.
    @Test
    void showTimedWaiting() throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                IO.println("Sleep прерван");
                Thread.currentThread().interrupt();
            }
        });
        worker.start();

        Thread.sleep(2_000);
        IO.println("Во время sleep: " + worker.getState());
        worker.interrupt();
        worker.join();
    }
}
