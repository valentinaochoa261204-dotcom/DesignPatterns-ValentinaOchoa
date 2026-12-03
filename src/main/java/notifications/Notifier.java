package notifications;

import java.util.List;

// Defines the common behavior for all notification types.
public interface Notifier {

    // Sends a notification and returns the channels used.
    List<String> send(String message);
}