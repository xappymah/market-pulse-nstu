package academy.backend.interactive.seminar_8;

import academy.backend.interactive.seminar_8.examples.NotificationGateway;
import academy.backend.interactive.seminar_8.examples.RecordingNotificationGateway;
import academy.backend.interactive.seminar_8.examples.SubscriptionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # Mockito
///
/// ![](./doc-files/s06_mockito.png)
///
/// Мок - это фейковый объект/сущность, чьё поведение можно определить в тесте
/// без необходимости использовать настоящую реализацию.
///
@ExtendWith(MockitoExtension.class)
class Section06_Mockito {

    /// `MockitoExtension` подключает Mockito к JUnit, а `@Mock` создаёт заглушку.
    @Mock
    private NotificationGateway gateway;

    /// `when(...).thenReturn(...)` задаёт ответ внешней зависимости.
    /// `verify(...).someMethod(...)` позволяет убедится, что метод был вызван.
    @Test
    void acceptedNotificationCreatesSubscription() {
        when(gateway.send("reader@example.com", "Welcome!"))
                .thenReturn(true);
        SubscriptionService service = new SubscriptionService(gateway);

        boolean subscribed = service.subscribe("reader@example.com");

        assertThat(subscribed)
                .isTrue();
        assertThat(service.isSubscribed("reader@example.com"))
                .isTrue();

        verify(gateway)
                .send("reader@example.com", "Welcome!");
    }

    /// Возможные аргументы в `when` и `verify` можно задавать более гибко.
    /// `ArgumentCaptor` забирает фактически переданный аргумент для отдельной проверки.
    @Test
    void emailIsNormalizedBeforeSending() {
        when(gateway.send(any(), eq("Welcome!")))
                .thenReturn(true);
        SubscriptionService service = new SubscriptionService(gateway);

        service.subscribe("READER@example.com");

        ArgumentCaptor<String> email = ArgumentCaptor.forClass(String.class);
        verify(gateway)
                .send(email.capture(), eq("Welcome!"));

        assertThat(email.getValue()).isEqualTo("reader@example.com");
    }

    /// `times(1)` проверяет число вызовов. Здесь взаимодействие — само требование:
    /// повторная подписка не должна снова отправлять письмо.
    @Test
    void duplicateSubscriptionIsNotSentAgain() {
        when(gateway.send("reader@example.com", "Welcome!"))
                .thenReturn(true);
        SubscriptionService service = new SubscriptionService(gateway);

        service.subscribe("reader@example.com");
        boolean second = service.subscribe("READER@example.com");

        assertThat(second).isFalse();
        verify(gateway, times(1))
                .send("reader@example.com", "Welcome!");
    }

    /// `thenThrow` моделирует ошибку внешней зависимости.
    @Test
    void gatewayExceptionIsPropagated() {
        when(gateway.send("reader@example.com", "Welcome!"))
                .thenThrow(new IllegalStateException("Mail service unavailable"));
        SubscriptionService service = new SubscriptionService(gateway);

        assertThatThrownBy(() -> service.subscribe("reader@example.com"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("unavailable");
    }

    /// `verifyNoInteractions` убеждается, что зависимость вообще не вызывали.
    @Test
    void readingStateDoesNotCallGateway() {
        SubscriptionService service = new SubscriptionService(gateway);

        service.isSubscribed("reader@example.com");

        verifyNoInteractions(gateway);
    }

    /// `@Spy` оборачивает настоящий объект: методы выполняются по-настоящему,
    /// но вызовы можно проверять через `verify`.
    @Spy
    private RecordingNotificationGateway recordingGateway = new RecordingNotificationGateway();

    /// Spy выполняет настоящий метод: письмо сохраняется в списке,
    /// а `verify` подтверждает вызов того же метода.
    @Test
    void spyUsesRealObjectAndVerifiesInteraction() {
        SubscriptionService service = new SubscriptionService(recordingGateway);

        service.subscribe("reader@example.com");

        assertThat(recordingGateway.messages())
                .containsExactly("reader@example.com: Welcome!");
        verify(recordingGateway)
                .send("reader@example.com", "Welcome!");
    }

    /// Мок — не серебряная пуля. Он ведёт себя только так, как мы задали,
    /// и не доказывает поведение реальной зависимости.
    /// Лишние `verify` привязывают тест к реализации, поэтому проверять взаимодействие
    /// стоит только тогда, когда оно само является частью требований.
    void mockIsNotSilverBullet() {
    }
}
