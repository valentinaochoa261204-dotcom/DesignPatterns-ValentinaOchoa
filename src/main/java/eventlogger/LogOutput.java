package eventlogger;

import java.io.IOException;

// Defines the common behavior for logging destinations.
public interface LogOutput {

    // Writes a log entry to the selected destination.
    void write(LogEntry entry) throws IOException;

    // Flushes any pending output when necessary.
    default void flush() throws IOException {
    }
}