package notifications;

import java.util.Scanner;

// Provides a console interface for the Notification System.
public class Main {

    // Runs the notification system and handles user input.
    public static void main(String[] args) {

        NotificationService service = new NotificationService();

        System.out.println("Notification System | Decorator Pattern");
        System.out.println(
                "SMS, Email and Slack delivery are simulated locally."
        );

        try (Scanner input = new Scanner(System.in)) {

            // Displays the menu until the user exits.
            while (true) {

                displayMenu(service);

                if (!input.hasNextLine()) {
                    return;
                }

                String choice = input.nextLine().trim();

                try {

                    switch (choice) {

                        // Enables a notification channel.
                        case "1":
                            System.out.print("Channel: ");

                            String enable = input.nextLine().trim();
                            service.enableChannel(enable);
                            break;

                        // Disables a notification channel.
                        case "2":
                            System.out.print("Channel: ");

                            String disable = input.nextLine().trim();
                            service.disableChannel(disable);
                            break;

                        // Sends a message through the enabled channels.
                        case "3":
                            System.out.print("Message: ");

                            String message = input.nextLine();
                            service.send(message);
                            break;

                        // Displays previously sent notifications.
                        case "4":
                            for (NotificationRecord record :
                                    service.getHistory()) {

                                System.out.println(record);
                            }
                            break;

                        // Exits the notification system.
                        case "0":
                            return;

                        // Handles invalid menu options.
                        default:
                            System.out.println("Invalid choice");
                    }

                } catch (IllegalArgumentException ex) {

                    // Displays errors caused by invalid user input.
                    System.out.println(ex.getMessage());
                }
            }
        }
    }

    // Displays the available channels, enabled channels,
    // and menu options.
    private static void displayMenu(NotificationService service) {

        System.out.println(
                "\nAvailable: " + service.getAvailableChannels()
        );

        System.out.println(
                "Enabled: Basic + " + service.getEnabledChannels()
        );

        System.out.println("1. Enable");
        System.out.println("2. Disable");
        System.out.println("3. Send alert");
        System.out.println("4. History");
        System.out.println("0. Exit");

        System.out.print("Select an option: ");
    }
}