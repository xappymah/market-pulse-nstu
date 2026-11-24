package academy.backend.interactive.seminar_10;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

/// # Создание и управление потоками - [Thread] и [Runnable]
///
/// ![](./doc-files/s02_thread_api.png)
class Section02_ThreadApi {

    /// - `Thread` - отвечает за поток (или "нить") исполнения.
    ///     - `Thread::start()` - запуск потока.
    ///     - `Thread::join()` - ожидание завершения другого потока.
    /// - `Runnable::run()` - что будет исполняться в потоке.
    @Test
    void runAndStartAreDifferent() throws InterruptedException {
        Runnable task = () -> {
            IO.println("run: START " + Thread.currentThread().getName());
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            IO.println("run: FINISH " + Thread.currentThread().getName());
        };

        IO.println("main: вызываем run без потока");
        task.run();

        Thread thread = new Thread(task);
        IO.println("main: стартуем поток");
        thread.start();

        IO.println("main: можем работать, пока поток выполняет задачу, а потом ждём на join()");

        thread.join();
        IO.println("main: join вернул управление");
    }

    /// Билдер - модно-молодёжный способ создания потоков
    @Test
    void platformBuilderCreatesNamedThread() throws InterruptedException {
        Thread thread = Thread.ofPlatform()
                .name("report-worker")
                .unstarted(() -> {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });

        thread.start();
        thread.join();
    }
}
