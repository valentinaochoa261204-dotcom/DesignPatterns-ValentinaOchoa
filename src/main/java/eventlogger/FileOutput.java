package eventlogger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

// Handles writing log entries to a file.
public class FileOutput implements LogOutput {

    // Stores the location of the log file.
    private final Path path;

    // Initializes the file output using an absolute path.
    public FileOutput(Path path) {

        Objects.requireNonNull(path);

        this.path = path.toAbsolutePath();
    }

    // Writes a log entry to the file without deleting previous entries.
    @Override
    public void write(LogEntry entry) throws IOException {

        // Creates the necessary directories if they do not exist.
        Files.createDirectories(path.getParent());

        // Converts the log entry into a line of text.
        String message = entry.toString() + System.lineSeparator();

        // Creates the file or appends the message to an existing file.
        Files.writeString(
                path,
                message,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }
}