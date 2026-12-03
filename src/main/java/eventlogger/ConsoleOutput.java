package eventlogger;

// Displays log entries in the console.
public class ConsoleOutput implements LogOutput {

    // Prints the log entry to the console.
    @Override
    public void write(LogEntry entry) {
        System.out.println(entry);
    }

    // Flushes any pending console output.
    @Override
    public void flush() {
        System.out.flush();
    }
}