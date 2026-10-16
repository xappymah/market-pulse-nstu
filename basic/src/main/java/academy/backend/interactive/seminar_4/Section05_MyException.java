package academy.backend.interactive.seminar_4;

import java.io.IOException;

/// # Создание исключений
/// ![Выбор](./doc-files/s05_choice.png)
///
/// ## Достаточно наследования от [Exception] или [RuntimeException]
public class Section05_MyException extends RuntimeException {

    /// ## Желательно иметь хотя бы один, а лучше - несколько конструкторов
    public Section05_MyException() {
    }

    public Section05_MyException(Exception cause) {
        super(cause);
    }

    public enum Code {
        NO_SIGNAL, I_AM_TEAPOT, THERE_IS_NO_SPOON
    }

    /// ## Это обычный класс - можно иметь произвольные поля...
    private Code code;

    public Section05_MyException(Code code, Exception e) {
        super(code.name() + ", произошло исключение", e);
        this.code = code;
    }

    /// ## ... а также произвольные методы.
    public Code getCode() {
        return code;
    }

    /// ## Своё исключение можно использовать, как любое другое без ограничений
    static class TryMyException {
        public static void main(String... args) {
            try {
                System.out.println(args[1]);
            } catch (Exception e) {
                throw new Section05_MyException(Code.I_AM_TEAPOT, e);
            }
        }
    }
}
