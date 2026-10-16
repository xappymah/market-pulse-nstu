package academy.backend.interactive.seminar_4;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

/// # Типы исключений
///
/// ![Иерархия](./doc-files/s03_hierarchy.png)
public class Section03_TypesOfExceptions {

    /// ## Checked-исключения
    ///
    /// Проверка в момент компиляции, что все в курсе о выбрасываемых исключениях.
    ///
    /// Гарантия, что исключение не забудут обработать.
    static class CheckedSample {

        private static void checkedException(int t) throws IOException, SQLException {
            if (t > 0) {
                throw new IOException("Hello!");
            } else {
                throw new SQLException("Что хочу, то и бросаю");
            }
        }

        public static void main(String... args) throws Exception {
            checkedException(args.length);
        }
    }

    /// ## Unchecked-исключения
    ///
    /// Compile-time проверки отсутствуют.
    ///
    /// Runtime-исключения могут вылететь в любом месте, поэтому их нет смысла явно размечать.
    static class UncheckedSample {

        private static void uncheckedException(int t) {
            if (t > 0) {
                throw new NullPointerException("Hello!");
            } else {
                System.out.println(10 / t);
            }
        }

        public static void main(String... args) {
            uncheckedException(args.length);
        }
    }

    /// ## Error - совсем всё плохо
    ///
    /// Error - тоже являются unchecked, но отделены от Exception'ов.
    ///
    /// Error выбрасывается в случае серьёзных проблем, которые приложение, *обычно*, не в состоянии обработать.
    static class SOEExample {
        public static void main(String... args) {
            recursive();
        }

        private static void recursive() {
            recursive();
        }
    }

    static class OOMExample {
        public static void main(String... args) {
            var bigBadBlob = new ArrayList<int[]>();
            while (true) {
                bigBadBlob.add(new int[1000000000]);
            }
        }
    }


}
