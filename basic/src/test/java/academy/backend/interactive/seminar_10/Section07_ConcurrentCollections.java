package academy.backend.interactive.seminar_10;

import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;

/// # Потокобезопасные коллекции
///
/// Thread-safe операция не делает атомарной произвольную цепочку действий.
/// Обход synchronized-обёртки требует внешней синхронизации на самой обёртке.
class Section07_ConcurrentCollections {

    void concurrentAdd(Collection col) throws InterruptedException{
        int threads = 10;
        int addsPerThread = 10_000;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < addsPerThread; i++) {
                        col.add(i);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        startLatch.countDown();
        doneLatch.await();

        IO.println("ожидалось " + (threads * addsPerThread)
                + ", фактически " + col.size());
    }

    /// `ArrayList` не рассчитан на одновременные изменения: десять потоков
    /// добавляют по 10000 элементов, но итоговый размер может быть меньше ожидаемого.
    @Test
    void arrayListLosesUpdateDuringRace() throws InterruptedException {
        concurrentAdd(new ArrayList<>());
    }

    /// ## `Vector`
    /// Был до ArrayList - сразу потокобезопасный.
    /// TODO-ASK: почему тогда Legacy?
    @Test
    void vectorIsLegacy() throws InterruptedException {
        concurrentAdd(new Vector<>());
    }

    /// ## `CopyOnWriteArrayList`
    /// Потокобезопасный ArrayList, создающий копии массива при изменениях.
    /// TODO-ASK: зачем?
    @Test
    void copyOnWriteArrayListIsCostlyButFine() throws InterruptedException {
        concurrentAdd(new CopyOnWriteArrayList<>());
    }

    /// ## `BlockingQueue`
    /// Десять producer одновременно добавляют по 10000 элементов.
    /// Потокобезопасная очередь сохраняет все элементы, в отличие от ArrayList.
    @Test
    void blockingQueueKeepsAllConcurrentAdds() throws InterruptedException {
        concurrentAdd(new LinkedBlockingQueue<>());
    }

    void concurrentPut(Map<String, Integer> counters) throws InterruptedException {
        counters.put("counter", 0);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch completed = new CountDownLatch(2);
        Runnable increment = () -> {
            try {
                start.await();
                for (int i = 0; i < 10_000; i++) {
                    counters.compute("counter", (key, current) -> current + 1);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                completed.countDown();
            }
        };

        new Thread(increment).start();
        new Thread(increment).start();
        start.countDown();
        completed.await();

        IO.println("ожидали counter=20000, получили " + counters.get("counter"));
    }

    /// `HashMap` не потокобезопасна: тот же код compute при конкурентных изменениях
    /// может потерять часть инкрементов.
    @Test
    void hashMapLosesIncrementDuringRace() throws InterruptedException {
        concurrentPut(new HashMap<>());
    }

    /// ## `ConcurrentHashMap`
    /// Тот же compute, что и в примере с HashMap, но потокобезопасная реализация
    /// сохраняет оба набора инкрементов.
    @Test
    void concurrentMapComputesValue() throws InterruptedException {
        concurrentPut(new ConcurrentHashMap<>());
    }

    /// ## `CopyOnWriteArrayList`
    /// Читающий поток обходит снимок, а пишущий добавляет элемент отдельно:
    /// обход не мешает изменению списка.
    @Test
    void iteratorKeepsSnapshot() throws InterruptedException {
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>(List.of("first"));
        CountDownLatch iteratorCreated = new CountDownLatch(1);
        AtomicReference<Iterator<String>> iteratorRef = new AtomicReference<>();
        Thread reader = new Thread(() -> {
            iteratorRef.set(list.iterator());
            iteratorCreated.countDown();
            iteratorRef.get().forEachRemaining(value -> IO.println("Из снимка: " + value));
        });
        Thread writer = new Thread(() -> {
            try {
                iteratorCreated.await();
                list.add("second");
                IO.println("writer: добавил second");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        reader.start();
        writer.start();
        reader.join();
        writer.join();
        IO.println("Сам список теперь: " + list);
    }

    /// ## `ConcurrentLinkedQueue`
    /// Producer добавляет элементы через offer, consumer забирает через poll.
    /// Пустая очередь не заставляет poll ждать: возвращается null.
    @Test
    void linkedQueueDoesNotWait() throws InterruptedException {
        ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
        Thread producer = new Thread(() -> {
            queue.offer("message");
            IO.println("producer: добавил message");
        });
        Thread consumer = new Thread(() -> {
            IO.println("consumer: poll = " + queue.poll());
        });

        consumer.start();
        producer.start();
        producer.join();
        consumer.join();
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
