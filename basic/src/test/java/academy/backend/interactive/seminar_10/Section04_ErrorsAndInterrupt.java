package academy.backend.interactive.seminar_10;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// # Исключения и interrupt'ы
///
class Section04_ErrorsAndInterrupt {

    /// ## Исключения
    /// ![Обработка необработанного исключения](./doc-files/s04_uncaught_exception.png)
    ///
    /// - Необработанное исключение завершает поток.
    /// - `UncaughtExceptionHandler` сообщает об ошибке, но не возвращает выполнение к месту падения и не перебрасывает исключение в `join()`.
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3})
    void exceptionHandling(int level) throws InterruptedException {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();

        // Установка обработчика по умолчанию для всех потоков
        if (level >= 1) {
            Thread.setDefaultUncaughtExceptionHandler((worker, error) -> {
                IO.println("Обработчик: DEFAULT, " + worker.getName() + ", " + error.getMessage());
            });
        }

        // Установка обработчика для группы потоков
        final ThreadGroup group;
        if (level >= 2) {
            group = new ThreadGroup("report-workers") {
                @Override
                public void uncaughtException(Thread worker, Throwable error) {
                    IO.println("Обработчик: GROUP, " + worker.getName() + ", " + error.getMessage());
                }
            };
        } else {
            group = new ThreadGroup("no-report-workers");
        }

        Thread thread = new Thread(group, () -> {
            throw new IllegalStateException("Task failed");
        });

        if (level >= 3) {
            // Установка обработчика для потока
            thread.setUncaughtExceptionHandler((worker, error) ->
                    IO.println("Обработчик: THREAD, " + worker.getName() + ", " + error.getMessage()));
        }

        try {
            thread.start();
            thread.join();
            IO.println("Поток жив после handler: " + thread.isAlive());
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(previous);
        }
    }

    /// ## Interrupt - не исключение, но может прилететь
    ///
    /// ![Кооперативная отмена](./doc-files/s04_interrupt.png)
    ///
    /// - `interrupt()` — **просьба** завершить работу, а не принудительная остановка.
    /// - Код проверяет флаг или обрабатывает `InterruptedException`.
    /// - `Thread.interrupted()` очищает флаг текущего потока, `isInterrupted()` — нет.
    private static final int SECTION_INTERRUPT = 0;

    /// Цикл сам проверяет флаг: interrupt не завершает поток принудительно.
    @Test
    void interruptedLoopExitsCooperatively() throws InterruptedException {
        Thread worker = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                // Работаем, пока нас не попросили завершиться.
            }
            IO.println("Цикл завершён после interrupt");
        });
        worker.start();

        Thread.sleep(2_000);
        IO.println("main: отправляем interrupt после паузы");
        worker.interrupt();
        worker.join();

        IO.println("Поток жив после join: " + worker.isAlive());
    }

    /// InterruptedException тоже сообщает об отмене; на границе восстанавливаем флаг.
    @Test
    void interruptedSleepFinishesEarly() throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                IO.println("Sleep прерван через InterruptedException");

                // Кто-то может следить за флагом, а InterruptedException его снимает - поднимаем сами.
                IO.println("Флаг isInterrupted:" + Thread.currentThread().isInterrupted());
                Thread.currentThread().interrupt();
                IO.println("Флаг isInterrupted:" + Thread.currentThread().isInterrupted());
            }
        });
        worker.start();

        Thread.sleep(2_000);
        IO.println("main: отправляем interrupt после паузы");
        worker.interrupt();
        worker.join();

        IO.println("Поток жив после прерывания sleep: " + worker.isAlive());
    }
}
