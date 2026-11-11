package academy.backend.interactive.seminar_7;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/// # Ввод/вывод - от потоков от чтецов
///
/// ![](./doc-files/s03_bytes_characters.png)
///
/// ## `InputStream` и `OutputStream`
///
/// Потоки байтов ничего не знают о смысле данных. Работают с сырыми данными.
///
/// ## `Reader` и `Writer`
///
/// Предназначены для работы с текстом и только с текстом.
///
public class Section03_StreamsAndReaders {

    static class InputOutputStreamDemo {
        private static final int PIXELS_OFFSET = 54;

        static void main() throws IOException {
            Path recolored = Files.createTempFile("smiley-recolored-", ".bmp");
            try (InputStream input = openResource("smiley.bmp");
                 OutputStream output = Files.newOutputStream(recolored)) {
                output.write(input.readNBytes(PIXELS_OFFSET));

                int nextByte;
                while ((nextByte = input.read()) != -1) {
                    output.write(255 - nextByte);
                }
            }
            System.out.println("Перекрашенные пиксели записаны в: " + recolored.toUri());
        }
    }

    static class ReaderWriterDemo {
        static void main() throws IOException {
            System.out.println("InputStream: печатаем каждый байт как символ");
            try (InputStream input = openResource("emoji.txt")) {
                int nextByte;
                while ((nextByte = input.read()) != -1) {
                    System.out.print((char) nextByte);
                }
            }

            System.out.println("\n\nReader: декодируем UTF-8, Writer: собираем символы");
            try (Reader reader = new InputStreamReader(openResource("emoji.txt"), StandardCharsets.UTF_8);
                 Writer writer = new StringWriter()) {
                reader.transferTo(writer);
                System.out.println(writer);
            }
        }
    }

    private static InputStream openResource(String name) {
        InputStream input = Section03_StreamsAndReaders.class.getResourceAsStream(name);
        if (input == null) {
            throw new IllegalArgumentException("Ресурс не найден: " + name);
        }
        return input;
    }
}
