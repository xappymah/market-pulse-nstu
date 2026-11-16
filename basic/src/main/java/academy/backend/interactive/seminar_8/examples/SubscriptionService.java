package academy.backend.interactive.seminar_8.examples;

import java.util.HashSet;
import java.util.Set;

public class SubscriptionService {

    private final NotificationGateway gateway;
    private final Set<String> subscribers = new HashSet<>();

    public SubscriptionService(NotificationGateway gateway) {
        this.gateway = gateway;
    }

    public boolean subscribe(String email) {
        String normalized = email.toLowerCase();
        if (subscribers.contains(normalized) || !gateway.send(normalized, "Welcome!")) {
            return false;
        }
        subscribers.add(normalized);
        return true;
    }

    public boolean isSubscribed(String email) {
        return subscribers.contains(email.toLowerCase());
    }
}
