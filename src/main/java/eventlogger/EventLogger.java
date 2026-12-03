package eventlogger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Provides a centralized and thread-safe logging system
// using the Singleton design pattern.
public final class EventLogger {

    // Stores the single instance of the EventLogger.
    private static final EventLogger INSTANCE = new EventLogger();

    // Stores all the log entries created during execution.
    private final List<LogEntry> history = new ArrayList<>();

    // Stores the selected logging destinations.
    private List<LogOutput> outputs = List.of(new ConsoleOutput());

    // Prevents other classes from creating additional logger instances.
    private EventLogger() {
    }

    // Returns the single shared instance of the logger.
    public static EventLogger getInstance() {
        return INSTANCE;
    }

    // Changes the destinations where log messages are sent.
    public synchronized void setOutputs(LogOutput... destinations)
            throws IOException {

        List<LogOutput> newOutputs = List.of(destinations);

        // Makes sure at least one destination is selected.
        if (newOutputs.isEmpty()) {
            throw new IllegalArgumentException(
                    "Choose at least one output"
            );
        }

        // Flushes the current outputs before replacing them.
        flush();

        outputs = newOutputs;
    }

    // Creates a log entry, stores it in history,
    // and sends it to the selected output destinations.
    public synchronized void log(LogLevel level, String message)
            throws IOException {

        // Creates a log entry using the current timestamp.
        LogEntry entry = new LogEntry(
                Instant.now(),
                level,
                message
        );

        // Adds the entry to the logging history.
        history.add(entry);

        IOException failure = null;

        // Sends the log entry to every configured destination.
        for (LogOutput output : outputs) {

            try {
                output.write(entry);

            } catch (IOException ex) {

                // Stores the first error without stopping the other outputs.
                if (failure == null) {
                    failure = ex;
                } else {
                    failure.addSuppressed(ex);
                }
            }
        }

        // Reports any errors after attempting all destinations.
        if (failure != null) {
            throw failure;
        }
    }

    // Records a message with the DEBUG severity level.
    public void debug(String message) throws IOException {
        log(LogLevel.DEBUG, message);
    }

    // Records a message with the INFO severity level.
    public void info(String message) throws IOException {
        log(LogLevel.INFO, message);
    }

    // Records a message with the ERROR severity level.
    public void error(String message) throws IOException {
        log(LogLevel.ERROR, message);
    }

    // Returns an unmodifiable copy of the entire logging history.
    public synchronized List<LogEntry> getHistory() {
        return List.copyOf(history);
    }

    // Returns only the log entries with the selected severity level.
    public synchronized List<LogEntry> getHistory(LogLevel level) {

        Objects.requireNonNull(level);

        List<LogEntry> filteredHistory = new ArrayList<>();

        // Checks each entry for the requested severity level.
        for (LogEntry entry : history) {

            if (entry.level() == level) {
                filteredHistory.add(entry);
            }
        }

        return List.copyOf(filteredHistory);
    }

    // Flushes any pending data from the logging destinations.
    public synchronized void flush() throws IOException {

        for (LogOutput output : outputs) {
            output.flush();
        }
    }

    // Saves the current logging history into a separate archive file.
    public synchronized Path archiveLogs(Path destination)
            throws IOException {

        // Flushes the outputs before creating the archive.
        flush();

        Path path = destination.toAbsolutePath();

        // Creates the necessary directories.
        Files.createDirectories(path.getParent());

        List<String> lines = new ArrayList<>();

        // Converts each log entry into a line of text.
        for (LogEntry entry : history) {
            lines.add(entry.toString());
        }

        // Saves the history without overwriting an existing archive.
        return Files.write(
                path,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW
        );
    }
}
