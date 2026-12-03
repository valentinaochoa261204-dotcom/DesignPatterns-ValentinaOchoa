package eventlogger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.UUID;

// Provides a console interface for the Event Logger system.
public class Main {

    // Runs the logging application and handles user input.
    public static void main(String[] args) throws IOException {

        EventLogger logger = EventLogger.getInstance();

        System.out.println("Event Logger | Singleton Pattern");

        try (Scanner input = new Scanner(System.in)) {

            // Displays the menu until the user exits.
            while (true) {

                displayMenu();

                if (!input.hasNextLine()) {
                    break;
                }

                String choice = input.nextLine().trim();

                try {

                    switch (choice) {

                        // Creates a new log entry.
                        case "1":
                            createLog(logger, input);
                            break;

                        // Displays the entire logging history.
                        case "2":
                            displayHistory(logger.getHistory());
                            break;

                        // Displays entries with a specific severity level.
                        case "3":
                            filterHistory(logger, input);
                            break;

                        // Changes the logging destination.
                        case "4":
                            setDestination(logger, input);
                            break;

                        // Saves the history into an archive file.
                        case "5":
                            archiveHistory(logger);
                            break;

                        // Flushes pending logging output.
                        case "6":
                            logger.flush();
                            System.out.println("Logs flushed");
                            break;

                        // Exits the application.
                        case "0":
                            logger.flush();
                            return;

                        // Handles invalid menu selections.
                        default:
                            System.out.println("Invalid choice");
                    }

                } catch (IllegalArgumentException | IOException ex) {

                    // Displays errors caused by invalid input
                    // or problems with file operations.
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }

        logger.flush();
    }

    // Displays the available menu options.
    private static void displayMenu() {

        System.out.println("\nEvent Logger Menu");
        System.out.println("1. Log message");
        System.out.println("2. History");
        System.out.println("3. Filter history");
        System.out.println("4. Set destination");
        System.out.println("5. Archive");
        System.out.println("6. Flush");
        System.out.println("0. Exit");

        System.out.print("Select an option: ");
    }

    // Asks the user to select a severity level.
    private static LogLevel selectLevel(Scanner input) {

        System.out.print("Level (DEBUG, INFO, ERROR): ");

        String level = input.nextLine().trim();
        level = level.toUpperCase(Locale.ROOT);

        return LogLevel.valueOf(level);
    }

    // Creates a new log entry using the user's input.
    private static void createLog(EventLogger logger, Scanner input)
            throws IOException {

        LogLevel level = selectLevel(input);

        System.out.print("Message: ");

        String message = input.nextLine();

        logger.log(level, message);
    }

    // Displays all the entries in the provided list.
    private static void displayHistory(List<LogEntry> history) {

        for (LogEntry entry : history) {
            System.out.println(entry);
        }
    }

    // Filters the logging history by the selected severity level.
    private static void filterHistory(EventLogger logger, Scanner input) {

        LogLevel level = selectLevel(input);

        List<LogEntry> filteredHistory = logger.getHistory(level);

        displayHistory(filteredHistory);
    }

    // Allows the user to select where log messages are saved.
    private static void setDestination(
            EventLogger logger, Scanner input) throws IOException {

        System.out.println("\nLogging Destinations");
        System.out.println("1. Console");
        System.out.println("2. File");
        System.out.println("3. Both");

        System.out.print("Select a destination: ");

        String choice = input.nextLine().trim();

        Path filePath = Path.of("logs/events.log");

        switch (choice) {

            // Displays messages in the console.
            case "1":
                logger.setOutputs(new ConsoleOutput());
                break;

            // Saves messages into a file.
            case "2":
                logger.setOutputs(new FileOutput(filePath));
                break;

            // Displays and saves messages at the same time.
            case "3":
                logger.setOutputs(
                        new ConsoleOutput(),
                        new FileOutput(filePath)
                );
                break;

            default:
                System.out.println("Invalid destination");
        }
    }

    // Saves the current history into a unique archive file.
    private static void archiveHistory(EventLogger logger)
            throws IOException {

        // Generates a unique name for the archive.
        String fileName = "archive-" + UUID.randomUUID() + ".log";

        Path destination = Path.of("logs", fileName);

        Path archive = logger.archiveLogs(destination);

        System.out.println("Archived: " + archive);
    }
}
