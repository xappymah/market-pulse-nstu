package academy.backend.interactive.seminar_7;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/// # Java NIO: буферы и файловые каналы
///
/// ![](./doc-files/s10_nio.png)
///
/// ## Зачем нужен `Buffer`
/// - Массив только хранит элементы, а `Buffer` дополнительно отслеживает позицию чтения или записи, границу данных `limit` и ёмкость `capacity`.
/// - Методы `flip()` и `clear()` переключают буфер между записью и чтением.
/// - Каналы используют состояние буфера, чтобы передавать данные порциями.
///
/// ## Зачем нужен `FileChannel`
/// - `FileChannel` читает и пишет файл через `ByteBuffer`, позволяет менять позицию и не требует загружать файл целиком.
/// - Для большого файла размер используемой памяти ограничен размером буфера, а не размером файла.
/// - Поддерживает многопоточное использование, независимые части файла можно читать из разных потоков.
/// - `MappedByteBuffer` отображает файл в адресное пространство процесса, страницами управляет ОС.
///
public class Section10_Nio {

    static class FileChannelDemo {
        static void main() throws IOException {
            Path path = Files.createTempFile("nio-channel-", ".txt");

            try (FileChannel channel = FileChannel.open(path,
                    StandardOpenOption.READ, StandardOpenOption.WRITE)) {
                ByteBuffer buffer = ByteBuffer.allocate(64);
                buffer.put("hello, NIO".getBytes(StandardCharsets.UTF_8));
                buffer.flip();
                channel.write(buffer);

                channel.position(0);
                buffer.clear();
                int bytesRead = channel.read(buffer);
                buffer.flip();
                byte[] readBack = new byte[bytesRead];
                buffer.get(readBack);
                System.out.println(new String(readBack, StandardCharsets.UTF_8));
            }
            Files.deleteIfExists(path);
        }
    }

    /// Изменяем несколько байтов файла через отображение в память и сбрасываем их на диск.
    static class MappedByteBufferDemo {
        static void main() throws IOException {
            Path path = Files.createTempFile("nio-mapped-", ".txt");
            Files.writeString(path, "state=NONE", StandardCharsets.UTF_8);

            try (FileChannel channel = FileChannel.open(path,
                    StandardOpenOption.READ, StandardOpenOption.WRITE)) {
                MappedByteBuffer buffer = channel.map(
                        FileChannel.MapMode.READ_WRITE, 0, Files.size(path));
                buffer.put(6, "OKAY".getBytes(StandardCharsets.UTF_8), 0, 4);
                buffer.force();
            }
            System.out.println(Files.readString(path, StandardCharsets.UTF_8));
            // Windows не даёт удалить файл, пока его отображение ещё удерживается JVM.
            path.toFile().deleteOnExit();
        }
    }
}
