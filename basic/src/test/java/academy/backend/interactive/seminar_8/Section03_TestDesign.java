package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.DeliveryCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/// # Тест-дизайн: основы
///
/// ![](./doc-files/s03_testdesign.png)
///
/// **ВСЁ** протестировать невозможно.
///
/// Тест-дизайн - способ тестировать меньше без потери качества:
/// - не забыть то, что нужно проверить;
/// - проверить достаточно, чтобы быть уверенным в коде;
///
class Section03_TestDesign {

    private final DeliveryCalculator calculator = new DeliveryCalculator();

    /// ## BDD: Behavior Driven Development или Given-When-Then
    ///
    /// Распространённый подход для формирования требований и тестов на их основе:
    /// - **ДАНО** (Given) - условия;
    /// - **КОГДА** (When) - выполнение проверяемой операции с параметрами;
    /// - **ТОГДА** (Then) - ожидаемый результат;
    ///
    /// ![Схема Given — When — Then](./doc-files/s03_given_when_then.png)
    @Test
    void deliveryAtBoundaryIsFree() {
        // Given
        int amount = 1_000;

        // When
        int fee = calculator.deliveryFee(amount);

        // Then
        assertThat(fee).isZero();
    }

    /// ## Классы эквивалентности и граничные значения
    ///
    /// Эквивалентные данные дают эквивалентный результат - можно писать меньше проверок.
    ///
    /// ![Классы эквивалентности и граница](./doc-files/s03_equivalence_boundaries.png)
    @ParameterizedTest(name = "заказ {0} -> доставка {1}")
    @CsvSource({"999, 50", "1000, 0", "1001, 0"})
    void deliveryFeeDependsOnBoundary(int amount, int expectedFee) {
        assertThat(calculator.deliveryFee(amount)).isEqualTo(expectedFee);
    }

    /// ## Таблица решений
    ///
    /// Систематизация разных вариантов входных условий и ожидаемых результатов в виде таблиц.
    @ParameterizedTest(name = "сумма {0}, срочная={1} -> доставка {2}")
    @CsvSource({
            "999, false, 50",
            "999, true, 150",
            "1000, false, 0",
            "1000, true, 100"
    })
    void deliveryFeeFollowsDecisionTable(int amount, boolean express, int expectedFee) {
        assertThat(calculator.deliveryFee(amount, express)).isEqualTo(expectedFee);
    }

    /// ## Предугадывание ошибок
    ///
    /// Метод "научного тыка" на основе опыта.
    @Test
    void negativeAmountIsRejected() {
        assertThatThrownBy(() -> calculator.deliveryFee(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
