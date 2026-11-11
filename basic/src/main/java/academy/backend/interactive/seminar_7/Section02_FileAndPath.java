package academy.backend.interactive.seminar_7;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/// # Основы работы с файлами - ДО и ПОСЛЕ
///
/// ![](./doc-files/s02_file_path.png)
///
/// # Что такое "Файл"?
///
/// ## [File] - эпоха до Java 7, Java IO
/// - `File` — исторический API из Java 1.0.
/// - Несёт ответственность за ВСЁ, даже несуществующие файлы.
///
/// ## [Path] - начиная с Java 7, Java NIO 2
/// - `Path` — современное представление пути
/// - Файловая система отделена от путей, операции вынесены в [Files].
///
public class Section02_FileAndPath {

    static class LegacyFileDemo {
        static void main() throws Exception {
            // new File - это ещё не создание файла
            File directory = new File(Section02_FileAndPath.class.getResource("file-tree").toURI());
            File source = new File(directory, "notes.txt");

            // File отвечает за свой путь, за свой размер, своё существование, самоопределение и обязан платить ипотеку
            System.out.println("Файл: " + source.getAbsolutePath());
            System.out.println("Существует: " + source.exists() + ", это файл: " + source.isFile());
            System.out.println("Размер: " + source.length() + " байт");

            // Для копирования через File API пришлось бы побайтово читать исходный файл
            // и записывать прочитанные байты в новый файл.

            System.out.println("Дерево каталогов:");
            printTree(directory);
        }

        private static void printTree(File file) {
            System.out.println(file.getName());
            File[] children = file.listFiles();
            if (children == null) {
                return;
            }
            for (File child : children) {
                // УРА! РЕКУРСИЯ!
                printTree(child);
            }
        }
    }

    static class PathDemo {
        static void main() throws Exception {
            // Path - это путь.
            Path directory = Path.of(Section02_FileAndPath.class.getResource("file-tree").toURI());
            Path source = directory.resolve("notes.txt");
            Path copy = directory.resolve("notes-copy.txt");

            // У пути нет цели, есть только путь.
            System.out.println("Path: " + source.toAbsolutePath());
            System.out.println("Имя: " + source.getFileName() + ", родитель: " + source.getParent());

            // Для всего остального есть Files.
            System.out.println("Существует: " + Files.exists(source)
                    + ", это файл: " + Files.isRegularFile(source));
            System.out.println("Размер: " + Files.size(source) + " байт");

            Files.copy(source, copy);

            System.out.println("Дерево каталогов:");
            try (Stream<Path> paths = Files.walk(directory)) {
                paths.forEach(System.out::println);
            }
            Files.delete(copy);
        }
    }
}
