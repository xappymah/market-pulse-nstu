package academy.backend.interactive.seminar_7;

import academy.backend.interactive.seminar_7.helpers.ImagePixels;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;

/// # Форматы данных
///
/// ![](./doc-files/s04_formats.png)
///
/// Объект - это данные. Хранить и передавать их можно по-разному.
///
/// ## JSON: JavaScript Object Notation
///
/// Стандарт де-факто (к сожалению) для сериализации данных.
///
/// ```json
/// {
///   "title": "The Little Prince",
///   "author": { "name": "Antoine de Saint-Exupery" },
///   "tags": ["fable", "philosophy"]
/// }
/// ```
///
/// ## YAML: Yet Another Markup Language
///
/// Стандарт де-факто (к счастью) для конфигураций.
///
/// ```yaml
/// title: The Little Prince
/// author:
///   name: Antoine de Saint-Exupery
/// tags:
///   - fable
///   - philosophy
/// ```
///
/// JSON и YAML читает и пишет Jackson через одинаковый API `ObjectMapper`.
///
/// ## Бинарные форматы
///
/// Гораздо компактнее, но сложнее в обслуживании.
///
/// Например, вот структура PNG: после сигнатуры PNG состоит из чанков.
///
/// | Элемент | Содержимое |
/// |---------|------------|
/// | Байты 0..7 | Сигнатура PNG |
/// | Длина чанка, 4 байта | Размер данных |
/// | Тип чанка, 4 байта | Например, `IHDR`, `IDAT` или `IEND` |
/// | Данные чанка | Параметры изображения или сжатые пиксели |
/// | CRC, 4 байта | Контрольная сумма типа и данных |
///
/// `IHDR` содержит ширину, высоту, глубину цвета и параметры кодирования.
/// В `IDAT` пиксели сжаты zlib; перед каждой строкой находится байт фильтра.
/// `IEND` отмечает конец файла.
///

public class Section04_Formats {

    static class JsonAndYamlDemo {
        static void main() throws IOException {
            BookDto book = new BookDto(
                    "The Little Prince",
                    new AuthorDto("Antoine de Saint-Exupery"),
                    List.of("fable", "philosophy"));

            ObjectMapper json = new ObjectMapper();
            ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
            Path directory = Files.createTempDirectory("formats-");
            Path jsonPath = directory.resolve("book.json");
            Path yamlPath = directory.resolve("book.yaml");

            json.writeValue(jsonPath.toFile(), book);
            yaml.writeValue(yamlPath.toFile(), book);
            System.out.println("JSON-файл: " + jsonPath.toUri());
            System.out.println("YAML-файл: " + yamlPath.toUri());

            BookDto fromJson = json.readValue(jsonPath.toFile(), BookDto.class);
            BookDto fromYaml = yaml.readValue(yamlPath.toFile(), BookDto.class);
            System.out.println("Из JSON: " + fromJson);
            System.out.println("Из YAML: " + fromYaml);
        }
    }

    static class BinaryDemo {
        private static final int WIDTH = 100;
        private static final int HEIGHT = 100;
        private static final byte[] SIGNATURE = {
                (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'
        };

        static void main() throws IOException {
            int[] pixels = ImagePixels.create(WIDTH, HEIGHT);
            byte[] rawPixels = rawPixels(pixels);
            byte[] compressedPixels = compress(rawPixels);
            Path path = Files.createTempFile("image-", ".png");

            try (DataOutputStream output = new DataOutputStream(Files.newOutputStream(path))) {
                output.write(SIGNATURE);
                writeChunk(output, "IHDR", imageHeader());
                writeChunk(output, "IDAT", compressedPixels);
                writeChunk(output, "IEND", new byte[0]);
            }
            System.out.println("PNG записан: " + path.toUri());
        }

        private static byte[] imageHeader() throws IOException {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream output = new DataOutputStream(bytes);
            output.writeInt(WIDTH);
            output.writeInt(HEIGHT);
            output.writeByte(8);
            output.writeByte(2);
            output.writeByte(0);
            output.writeByte(0);
            output.writeByte(0);
            return bytes.toByteArray();
        }

        private static byte[] rawPixels(int[] pixels) throws IOException {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream output = new DataOutputStream(bytes);
            for (int y = 0; y < HEIGHT; y++) {
                output.writeByte(0);
                for (int x = 0; x < WIDTH; x++) {
                    int color = pixels[y * WIDTH + x];
                    output.writeByte((color >> 16) & 0xFF);
                    output.writeByte((color >> 8) & 0xFF);
                    output.writeByte(color & 0xFF);
                }
            }
            return bytes.toByteArray();
        }

        private static byte[] compress(byte[] rawPixels) throws IOException {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DeflaterOutputStream output = new DeflaterOutputStream(bytes)) {
                output.write(rawPixels);
            }
            return bytes.toByteArray();
        }

        private static void writeChunk(DataOutputStream output, String type, byte[] data) throws IOException {
            byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
            output.writeInt(data.length);
            output.write(typeBytes);
            output.write(data);

            CRC32 crc = new CRC32();
            crc.update(typeBytes);
            crc.update(data);
            output.writeInt((int) crc.getValue());
        }
    }

    public static class BookDto {
        public String title;
        public AuthorDto author;
        public List<String> tags;

        public BookDto() {
        }

        BookDto(String title, AuthorDto author, List<String> tags) {
            this.title = title;
            this.author = author;
            this.tags = tags;
        }

        @Override
        public String toString() {
            return title + ", " + author + ", теги=" + tags;
        }
    }

    public static class AuthorDto {
        public String name;

        public AuthorDto() {
        }

        AuthorDto(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
