package academy.backend.interactive.seminar_8.examples;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class AsyncGreeting {

    public CompletableFuture<String> greeting(String name) {
        long delay = ThreadLocalRandom.current().nextLong(20, 100);
        return CompletableFuture.supplyAsync(() -> "Hello, " + name,
                CompletableFuture.delayedExecutor(delay, TimeUnit.MILLISECONDS));
    }
}
