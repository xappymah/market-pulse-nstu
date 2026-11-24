package academy.backend.interactive.seminar_10;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// # Зачем нужна синхронизация
///
/// ![](./doc-files/s05_intro.png)
///
/// ## Пример ситуации
///
/// ![Гонка данных](./doc-files/s05_race_1.png)
/// ![Последствия гонки](./doc-files/s05_race_2.png)
///
/// - синхронизация - единственный способ организовать работу потоков, использующих общий ресурс;
/// - синхронизация - главный источник головной боли в работе с потоками.
///
/// # Мониторы
///
/// Монитор — механизм взаимного исключения и ожидания у каждого объекта Java.
///
/// ## Принципы
/// - у каждого Java-объекта есть монитор;
/// - поток может взять монитор или вернуть его объекту;
/// - в моменте владеть монитором может **только один** поток;
/// - поток может владеть несколькими мониторами;
///
/// ## Подробнее
///
/// ![Работа монитора](./doc-files/s05_monitor.png)
///
/// - `synchronized` захватывает монитор на время связанной операции - Owner;
/// - другие потоки ждут в Entry Set;
/// - `wait()` переводит поток в Wait Set и освобождает монитор;
/// - `notify()` позволяет прекратить ожидание.
///
class Section05_Monitors {

    private static abstract class Counter {
        int value;

        abstract void increment();
    }

    private static class UnsynchronizedCounter extends Counter {
        /// Без synchronized операция `value++` состоит из чтения, изменения и записи.
        /// Потоки перезаписывают обновления друг друга, поэтому итог меньше ожидаемого.
        @Override
        void increment() {
            value++;
        }
    }

    private static class SynchronizedCounter extends Counter {
        /// synchronized делает весь increment атомарным: каждый поток получает монитор
        /// на чтение, изменение и запись, поэтому обновления не теряются.
        @Override
        synchronized void increment() {
            value++;
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void unsyncVSsync(boolean sync) throws InterruptedException {
        Counter counter = sync ? new SynchronizedCounter() : new UnsynchronizedCounter();

        Runnable increment = () -> {
            for (int i = 0; i < 100_000; i++) {
                counter.increment();
            }
        };
        Thread first = new Thread(increment);
        Thread second = new Thread(increment);
        first.start();
        second.start();
        first.join();
        second.join();

        IO.println("Без synchronized: ожидали 200000, получили " + counter.value);
    }


    /// wait() - ждёт оповещения, а notifyAll() будит всех ожидающих.
    @Test
    void waiterReceivesMessageAfterNotify() throws InterruptedException {
        final Object lock = new Object(); // Общий объект-монитор

        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                try {
                    IO.println("1. Поток-1: Захватил монитор и начинаю работу");
                    IO.println("2. Поток-1: Вызываю wait() -> останавливаюсь и отдаю монитор");

                    lock.wait(); // Поток засыпает здесь и отпускает lock

                    IO.println("6. Поток-1: Проснулся после notify(), снова владею монитором и завершаюсь");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        Thread notifier = new Thread(() -> {
            synchronized (lock) {
                IO.println("3. Поток-2: Захватил монитор, пока Поток-1 спит");
                IO.println("4. Поток-2: Вызываю notify() -> бужу Поток-1 (но отдам монитор только при выходе из блока)");

                lock.notifyAll(); // Сигнал всем ожидающим монитора. TODO-ASK: а что будет, если не вызвать notifyAll?
                IO.println("5. Поток-2: Завершаю работу");
            }
        });

        waiter.start();
        Thread.sleep(500);
        notifier.start();
    }


    /// ## Deadlock
    /// Перемудрили с синхронизацией и попали в вечное ожидание друг друга.
    @Test
    void deadlockBetweenTwoMonitors() throws InterruptedException {
        Object lockA = new Object();
        Object lockB = new Object();

        Thread thread1 = new Thread(() -> {
            synchronized (lockA) {
                IO.println("Поток-1: захватил lockA");
                try {
                    Thread.sleep(100); // Даём Потоку-2 время захватить lockB
                } catch (InterruptedException e) {
                }

                IO.println("Поток-1: пытаюсь захватить lockB...");
                synchronized (lockB) {
                    IO.println("Поток-1: захватил lockB (сюда никогда не дойдём)");
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            synchronized (lockB) {
                IO.println("Поток-2: захватил lockB");
                try {
                    Thread.sleep(100); // Даём Потоку-1 время захватить lockA
                } catch (InterruptedException e) {
                }

                IO.println("Поток-2: пытаюсь захватить lockA...");
                synchronized (lockA) {
                    IO.println("Поток-2: захватил lockA (сюда никогда не дойдём)");
                }
            }
        });

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();
    }

    static volatile boolean lockAInUse = false;
    static volatile boolean lockBInUse = false;

    /// ## Livelock
    /// Потоки не заблокированы: оба удерживают свои мониторы, проверяют занятость
    /// другого и активно повторяют попытку, но работа не продвигается.
    @Test
    void livelockBetweenTwoMonitors() throws InterruptedException {
        Object lockA = new Object();
        Object lockB = new Object();

        Thread thread1 = new Thread(() -> {
            while (true) {
                synchronized (lockA) {
                    lockAInUse = true; // 1. Заняли внешний lockA
                    System.out.println("Поток-1: внутри lockA, проверяю lockB...");
                    try {
                        Thread.sleep(100);        // Даём Потоку-2 зайти в свой внешний lockB
                    } catch (InterruptedException e) {
                    }

                    // 2. Проверяем флаг ДО входа во вложенный synchronized, чтобы не повиснуть в Deadlock
                    if (!lockBInUse) {
                        synchronized (lockB) {
                            System.out.println("Поток-1: зашёл в оба! Готово.");
                            break;
                        }
                    }

                    // 3. lockB занят -> выходим из lockA и пробуем заново
                    System.out.println("Поток-1: lockB занят, выхожу из lockA...");
                    lockAInUse = false;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
            }
            lockAInUse = false;
        });

        Thread thread2 = new Thread(() -> {
            while (true) {
                synchronized (lockB) {
                    lockBInUse = true; // 1. Заняли внешний lockB
                    System.out.println("Поток-2: внутри lockB, проверяю lockA...");
                    try {
                        Thread.sleep(100);        // Даём Потоку-1 зайти в свой внешний lockA
                    } catch (InterruptedException e) {
                    }

                    // 2. Проверяем флаг ДО входа во вложенный synchronized
                    if (!lockAInUse) {
                        synchronized (lockA) {
                            System.out.println("Поток-2: зашёл в оба! Готово.");
                            break;
                        }
                    }

                    // 3. lockA занят -> выходим из lockB и пробуем заново
                    System.out.println("Поток-2: lockA занят, выхожу из lockB...");
                    lockBInUse = false;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
            }
            lockBInUse = false;
        });

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();
    }
}
