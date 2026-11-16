package academy.backend.interactive.seminar_8.examples;

import java.util.ArrayList;
import java.util.List;

public class RecordingNotificationGateway implements NotificationGateway {

    private final List<String> messages = new ArrayList<>();

    @Override
    public boolean send(String email, String message) {
        messages.add(email + ": " + message);
        return true;
    }

    public List<String> messages() {
        return List.copyOf(messages);
    }
}
