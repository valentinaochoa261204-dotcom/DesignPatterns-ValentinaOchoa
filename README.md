# Design Patterns Assignment

This project consists of three different systems developed in Java to better understand how design patterns work and how they can make code more organized, reusable, and easier to modify.

## Text Formatter – Strategy Pattern

Allows the user to write, format, and save documents in Plain Text, HTML, or Markdown. A graphical user interface was also implemented using Java Swing, allowing users to switch between formats and preview their documents in real time.

## Event Logger – Singleton Pattern

Uses a single logger instance to keep track of different events throughout the application. It supports different severity levels, timestamps, logging history, console and file output, and archiving. Thread safety was also implemented to allow multiple threads to log messages without interfering with each other.

## Notification System – Decorator Pattern

Allows users to customize how they receive notifications by enabling or disabling SMS, Email, and Slack channels. Multiple channels can be combined, and a history of notifications is kept. The notifications are simulated through the console.

## Extra Credit

Both extra-credit features were implemented: the graphical interface for the Text Formatter and thread safety for the Event Logger.
