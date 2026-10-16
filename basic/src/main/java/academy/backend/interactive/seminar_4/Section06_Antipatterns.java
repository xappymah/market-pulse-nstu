package academy.backend.interactive.seminar_4;

//todo антипаттерны: catchthemall, exceptional zoo, susanin exception

import java.io.FileReader;
import java.io.IOException;

/// # Антипаттерны при работе с исключениями
/// ![](./doc-files/s06_intro.png)
public class Section06_Antipatterns {

    /// ## Антипаттерн 1: поймай их всех
    /// ![](./doc-files/s06_catchemall.png)
    ///
    /// Попытка поймать все исключения в один `catch`.
    ///
    static class CatchemAllAntipattern {
        public void someMethod() {
            try {
                // куча кода с разными исключениями
            } catch (Exception e) {
                // обработка
            }
        }

        /// ### Отдельный котёл для этих ребят
        public void anotherMethod() {
            try {
                // куча кода с разными исключениями
            } catch (Throwable e) {
                // а если ещё тут ничего не делать, то вообще прекрасно
            }
        }

        /// ### Почему плохо?
        ///
        /// - Если вы ловите все виды исключений в один `catch`,
        ///     то вы, скорее всего, не знаете, что с ними делать.
        /// - Противоречит философии checked-исключений.
        /// - Может прилететь что-то неожиданное, и вы получите UB.
        ///
        /// ### Как правильно?
        ///
        /// Отдельные блоки `catch` для конкретных типов исключений.
        private int discussion;
    }

    /// ## Антипаттерн 2: исключительный зоопарк
    /// ![](./doc-files/s06_zoo.png)
    ///
    /// Большое количество собственных исключений на каждый чих
    static class ExceptionalZooAntipattern {
        class MyException1 extends Exception {}
        class MyException2 extends Exception {}
        class MyException_ButLeft extends Exception {}
        class MyException_ButRight extends Exception {}
        class MyException_ButButInTheWhat extends Exception {}

        /// ### Почему плохо?
        ///
        /// - Приводит к дублированию логики - скорее всего исключения обрабатываются одинаково.
        /// - Много сущностей - сложнее понять.
        ///
        /// ### Как правильно?
        ///
        /// Следуйте **KISS**.
        ///
        /// Создавайте свои исключения для конкретных целей или унификации логики обработки исключений.
        private int discussion;
    }

    /// ## Антипаттерн 3: исключение со скрытыми причинами
    /// ![](./doc-files/s06_hiding_cause.png)
    ///
    /// Выброс исключения из `catch`, игнорируя оригинальное исключение
    static class SusaninException {

        public void hiding(String path) {
            try {
                var f = new FileReader(path);
                f.read();
                f.close();
            } catch (IOException e) {
                throw new IllegalArgumentException("Что-то не то с файлом");
            }
        }

        /// ### Почему плохо?
        ///
        /// - Потерян контекст оригинального исключения: сообщение, стэктрейс.
        /// - Новое исключение начинает свой путь от `throw` - вы не знаете, кто выкинул оригинал.
        ///
        /// ### Как правильно?
        ///
        /// **ВСЕГДА** передавайте оригинальное исключение в конструктор нового.
        private int discussion;
    }

}
