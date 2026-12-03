package eventlogger;

import java.time.Instant;
import java.util.Objects;

// Stores the timestamp, severity level, and message of a log entry.
public record LogEntry(
        Instant timestamp,
        LogLevel level,
        String message) {

    // Makes sure none of the log entry values are null.
    public LogEntry {
        Objects.requireNonNull(timestamp);
        Objects.requireNonNull(level);
        Objects.requireNonNull(message);
    }

    // Returns the log entry in a readable format.
    @Override
    public String toString() {

        // Prevents line breaks from separating a single log entry.
        String formattedMessage = message.replace("\r", "\\r");
        formattedMessage = formattedMessage.replace("\n", "\\n");

        return "[" + timestamp + "] [" + level + "] "
                + formattedMessage;
    }
}