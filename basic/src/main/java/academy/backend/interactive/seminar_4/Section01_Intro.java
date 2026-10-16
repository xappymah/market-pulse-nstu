package academy.backend.interactive.seminar_4;

import academy.backend.market_pulse.demo.Main;

/// # Shit happens или, итак, исключения.
/// ![Интро](./doc-files/s01_intro.png)
///
/// # План семинара
///
/// - **Теория**
///     - способы обработки ошибок;
///     - иерархия исключений в Java;
///     - checked и unchecked исключения;
/// - **Практика**
///     - добавим свои исключения в проект;
///     - выполним их обработку;
public class Section01_Intro {

    /// # Сначала, давайте что-нибудь сломаем!
    ///
    /// ![картинка](./doc-files/s01_lets_break_add_command.png)
    ///
    /// ---
    /// Не хочу переключать классы, поэтому запущусь отсюда ![смарт](./doc-files/smart.png)
    public static void main(String... args) {
        Main.main(args);
    }

    /// # Какие виды ошибок встретились?
    public static int question;
}
