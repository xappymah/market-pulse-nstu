package academy.backend.interactive.seminar_8.examples;

public interface NotificationGateway {

    boolean send(String email, String message);
}
