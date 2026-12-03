package notifications;

import java.time.Instant;
import java.util.List;

// Stores information about a sent notification,
// including its timestamp, message, and channels used.
public record NotificationRecord(
        Instant timestamp,
        String message,
        List<String> channels) {

    // Creates a copy of the channels to prevent changes
    // to previously saved notification records.
    public NotificationRecord {
        channels = List.copyOf(channels);
    }
}