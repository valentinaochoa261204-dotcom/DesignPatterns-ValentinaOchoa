package checks;

import textformatter.*;
import eventlogger.*;
import notifications.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

// Dependency-free checks, also exposed as individual JUnit tests by ProjectTest.
public class ProjectChecks {
    @FunctionalInterface public interface Check { void run() throws Exception; }
    public record TestCase(String name, Check check) { }

    public static List<TestCase> cases() {
        return List.of(
                new TestCase("Plain text removes formatting", ProjectChecks::plain),
                new TestCase("HTML renders structured text", ProjectChecks::html),
                new TestCase("HTML escapes literal markup", ProjectChecks::escape),
                new TestCase("Markdown source and rendered preview", ProjectChecks::markdown),
                new TestCase("Strategy switching", ProjectChecks::switching),
                new TestCase("Export all formats and UTF-8", ProjectChecks::saving),
                new TestCase("Custom strategy without editor changes", ProjectChecks::customFormat),
                new TestCase("Invalid formatter rejected", ProjectChecks::invalidFormat),
                new TestCase("Empty document", ProjectChecks::empty),
                new TestCase("Logger singleton identity", ProjectChecks::singleton),
                new TestCase("Logger severity, timestamps and history", ProjectChecks::history),
                new TestCase("Logger console destination", ProjectChecks::console),
                new TestCase("Logger file append and dynamic destinations", ProjectChecks::file),
                new TestCase("Logger archive and flush", ProjectChecks::archive),
                new TestCase("Logger custom output and failed destination", ProjectChecks::customOutput),
                new TestCase("Thread safety: 800 messages, no loss or corruption", ProjectChecks::threads),
                new TestCase("Basic notification", ProjectChecks::basic),
                new TestCase("Individual notification channels", ProjectChecks::individual),
                new TestCase("Combined notification decorators", ProjectChecks::combined),
                new TestCase("Enable, disable and history snapshot", ProjectChecks::preferences),
                new TestCase("Custom notification decorator", ProjectChecks::customChannel),
                new TestCase("Independent user preferences", ProjectChecks::users),
                new TestCase("Invalid notification input", ProjectChecks::invalidNotification)
        );
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }
    private static void rejects(Check action) throws Exception {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected IllegalArgumentException");
    }
    private static void temp(CheckWithPath action) throws Exception {
        Path dir = Files.createTempDirectory("patterns-check-");
        try { action.run(dir); }
        finally {
            try (var files = Files.walk(dir)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(file);
            }
        }
    }
    @FunctionalInterface private interface CheckWithPath { void run(Path path) throws Exception; }
    private static final String SAMPLE = "# Title\n**bold** and *italic*\n- item\n- second";

    private static void plain() {
        equal("Title\nbold and italic\n- item\n- second", new PlainTextFormatter().format(SAMPLE));
        equal("Hello World", new PlainTextFormatter().format("Hello World"));
    }
    private static void html() {
        String result = new HTMLFormatter().format(SAMPLE);
        for (String tag : List.of("<h1>Title</h1>", "<strong>bold</strong>", "<em>italic</em>", "<ul>", "<li>item</li>", "</ul>", "</html>"))
            check(result.contains(tag), "Missing " + tag);
    }
    private static void escape() {
        String result = new HTMLFormatter().format("<script> & \"text\"");
        check(result.contains("&lt;script&gt; &amp; &quot;text&quot;"), "Not escaped");
        check(!result.contains("<script>"), "Raw HTML leaked");
    }
    private static void markdown() {
        MarkdownFormatter strategy = new MarkdownFormatter();
        equal(SAMPLE, strategy.format(SAMPLE));
        check(strategy.renderPreview(SAMPLE).contains("<strong>bold</strong>"), "No visual markup");
    }
    private static void switching() {
        DocumentEditor editor = new DocumentEditor(new PlainTextFormatter());
        equal("Title\nbold and italic\n- item\n- second", editor.preview(SAMPLE));
        editor.setFormatter(new HTMLFormatter());
        check(editor.preview(SAMPLE).contains("<h1>Title</h1>"), "Wrong strategy");
        editor.setFormatter(new MarkdownFormatter());
        equal(SAMPLE, editor.preview(SAMPLE));
    }
    private static void saving() throws Exception {
        temp(dir -> {
            for (TextFormatter strategy : List.of(new PlainTextFormatter(), new HTMLFormatter(), new MarkdownFormatter())) {
                DocumentEditor editor = new DocumentEditor(strategy);
                String text = SAMPLE + "\nCafé";
                Path result = editor.saveDocument(text, dir.resolve("document.old"));
                equal("document" + strategy.getExtension(), result.getFileName().toString());
                equal(strategy.format(text), Files.readString(result));
                equal(result, editor.outputPath(result));
            }
        });
    }
    private static void customFormat() {
        DocumentEditor editor = new DocumentEditor(new TextFormatter() {
            public String format(String text) { return text.toUpperCase(Locale.ROOT); }
            public String getExtension() { return ".upper"; }
            public String getName() { return "Uppercase"; }
        });
        equal("HELLO", editor.preview("hello"));
        equal(Path.of("test.upper"), editor.outputPath(Path.of("test")));
    }
    private static void invalidFormat() throws Exception { rejects(() -> new DocumentEditor(null)); }
    private static void empty() {
        equal("", new PlainTextFormatter().format(""));
        equal("", new MarkdownFormatter().format(""));
        check(new HTMLFormatter().format("").contains("</body>"), "Empty HTML invalid");
    }
    private static EventLogger logger() throws IOException {
        EventLogger logger = EventLogger.getInstance();
        logger.setOutputs(entry -> { });
        return logger;
    }
    private static void singleton() { check(EventLogger.getInstance() == EventLogger.getInstance(), "Not singleton"); }
    private static void history() throws Exception {
        EventLogger logger = logger();
        int before = logger.getHistory().size();
        int errors = logger.getHistory(LogLevel.ERROR).size();
        logger.debug("debug"); logger.info("info"); logger.error("error\nline");
        List<LogEntry> all = logger.getHistory();
        equal(before + 3, all.size());
        equal(errors + 1, logger.getHistory(LogLevel.ERROR).size());
        LogEntry last = all.get(all.size() - 1);
        check(last.timestamp() != null && last.toString().contains("[ERROR] error\\nline"), "Invalid log format");
        try { all.clear(); throw new AssertionError("Mutable history"); } catch (UnsupportedOperationException expected) { }
    }
    private static void console() throws Exception {
        EventLogger logger = logger();
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));
            logger.setOutputs(new ConsoleOutput());
            logger.info("console check");
            check(bytes.toString(StandardCharsets.UTF_8).contains("[INFO] console check"), "Missing console output");
        } finally { System.setOut(original); logger(); }
    }
    private static void file() throws Exception {
        temp(dir -> {
            EventLogger logger = logger();
            Path file = dir.resolve("nested/events.log");
            List<LogEntry> extra = new ArrayList<>();
            try {
                logger.setOutputs(new FileOutput(file), extra::add);
                logger.info("one"); logger.error("two");
                logger.setOutputs(extra::add);
                logger.info("three");
                equal(2, Files.readAllLines(file).size());
                check(Files.readString(file).contains("[ERROR] two"), "File content missing");
                equal(3, extra.size());
            } finally { logger(); }
        });
    }
    private static void archive() throws Exception {
        temp(dir -> {
            EventLogger logger = logger();
            AtomicBoolean flushed = new AtomicBoolean();
            try {
                logger.setOutputs(new LogOutput() {
                    public void write(LogEntry entry) { }
                    public void flush() { flushed.set(true); }
                });
                logger.info("archive me");
                Path archive = logger.archiveLogs(dir.resolve("archive.log"));
                check(flushed.get(), "Output not flushed");
                equal(logger.getHistory().size(), Files.readAllLines(archive).size());
                check(Files.readString(archive).contains("archive me"), "Archive missing message");
            } finally { logger(); }
        });
    }
    private static void customOutput() throws Exception {
        EventLogger logger = logger();
        List<LogEntry> received = new ArrayList<>();
        try {
            logger.setOutputs(entry -> { throw new IOException("test failure"); }, received::add);
            try { logger.info("kept despite output error"); throw new AssertionError("Failure hidden"); }
            catch (IOException expected) { equal("test failure", expected.getMessage()); }
            equal(1, received.size());
            check(logger.getHistory().contains(received.get(0)), "History lost");
        } finally { logger(); }
    }
    private static void threads() throws Exception {
        temp(dir -> {
            EventLogger logger = logger();
            int initial = logger.getHistory().size();
            Path file = dir.resolve("threads.log");
            logger.setOutputs(new FileOutput(file));
            ExecutorService pool = Executors.newFixedThreadPool(8);
            try {
                List<Future<?>> futures = new ArrayList<>();
                for (int t = 0; t < 8; t++) {
                    int thread = t;
                    futures.add(pool.submit(() -> {
                        for (int i = 0; i < 100; i++) logger.info("worker-" + thread + "-" + i);
                        return null;
                    }));
                }
                for (Future<?> future : futures) future.get(20, TimeUnit.SECONDS);
                List<LogEntry> all = logger.getHistory();
                List<LogEntry> batch = all.subList(initial, all.size());
                equal(800, batch.size());
                equal(800, new HashSet<>(batch.stream().map(LogEntry::message).toList()).size());
                equal(batch.stream().map(LogEntry::toString).toList(), Files.readAllLines(file));
                Set<String> expected = new HashSet<>();
                for (int t = 0; t < 8; t++) for (int i = 0; i < 100; i++) expected.add("worker-" + t + "-" + i);
                equal(expected, new HashSet<>(batch.stream().map(LogEntry::message).toList()));
            } finally { pool.shutdownNow(); pool.awaitTermination(20, TimeUnit.SECONDS); logger(); }
        });
    }
    private static void basic() {
        List<String> output = new ArrayList<>();
        NotificationService service = new NotificationService(output::add);
        equal(List.of("Basic"), service.send("Hello").channels());
        equal(List.of("[Basic] Hello"), output);
    }
    private static void individual() {
        for (String channel : List.of("SMS", "Email", "Slack")) {
            List<String> output = new ArrayList<>();
            NotificationService service = new NotificationService(output::add);
            service.enableChannel(channel);
            equal(List.of("Basic", channel), service.send("Alert").channels());
            equal(List.of("[Basic] Alert", "[" + channel + " - simulated] Alert"), output);
        }
    }
    private static void combined() {
        List<String> output = new ArrayList<>();
        Notifier chain = new SlackDecorator(new EmailDecorator(new SMSDecorator(new BasicNotifier(output::add), output::add), output::add), output::add);
        equal(List.of("Basic", "SMS", "Email", "Slack"), chain.send("Alert"));
        equal(4, output.size());
    }
    private static void preferences() {
        NotificationService service = new NotificationService(s -> { });
        service.enableChannel("SMS"); service.enableChannel("Email"); service.enableChannel("SMS");
        NotificationRecord first = service.send("first");
        service.disableChannel("SMS"); service.enableChannel("Slack");
        NotificationRecord second = service.send("second");
        equal(List.of("Basic", "SMS", "Email"), first.channels());
        equal(List.of("Basic", "Email", "Slack"), second.channels());
        equal(List.of(first, second), service.getHistory());
        check(first.timestamp() != null, "Missing timestamp");
    }
    private static void customChannel() {
        List<String> output = new ArrayList<>();
        NotificationService service = new NotificationService(output::add);
        service.registerChannel("Push", wrapped -> new NotificationDecorator(wrapped) {
            protected String channelName() { return "Push"; }
            protected void deliver(String message) { output.add("Push: " + message); }
        });
        service.enableChannel("Push");
        equal(List.of("Basic", "Push"), service.send("Custom").channels());
        equal("Push: Custom", output.get(1));
    }
    private static void users() {
        NotificationService a = new NotificationService(s -> { });
        NotificationService b = new NotificationService(s -> { });
        a.enableChannel("SMS");
        equal(List.of("Basic"), b.send("B").channels());
        equal(List.of("Basic", "SMS"), a.send("A").channels());
        equal(1, b.getHistory().size());
    }
    private static void invalidNotification() throws Exception {
        NotificationService service = new NotificationService(s -> { });
        rejects(() -> service.enableChannel("unknown"));
        rejects(() -> service.send("  "));
        rejects(() -> service.registerChannel("SMS", n -> n));
    }

    public static void main(String[] args) throws Exception {
        int passed = 0;
        for (TestCase test : cases()) {
            test.check().run();
            System.out.println("PASS: " + test.name());
            passed++;
        }
        System.out.println(passed + "/" + cases().size() + " checks passed.");
    }
}
