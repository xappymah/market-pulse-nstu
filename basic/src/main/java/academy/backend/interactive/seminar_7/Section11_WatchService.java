package academy.backend.interactive.seminar_7;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;

/// # Пример крутых штук - WatchService
///
/// ![](./doc-files/s11_watch_service.png)
///
/// `WatchService` следит за **каталогом** и получает события от операционной системы.
///
public class Section11_WatchService {

    static class FileChangeDemo {
        static void main() throws IOException, InterruptedException {
            Path directory = Files.createTempDirectory("watch-service-");
            Path file = directory.resolve("notes.txt");
            Files.writeString(file, "version=1");

            try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
                directory.register(watcher, StandardWatchEventKinds.ENTRY_MODIFY);
                System.out.println("Измените файл и сохраните его: " + file.toUri());

                WatchKey key = watcher.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    System.out.println("Событие: " + event.kind().name() + ", файл: " + event.context());
                }
                key.reset();
            }
        }
    }
}
