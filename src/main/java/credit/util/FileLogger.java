
package credit.util;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileLogger {
    private static final Path LOG_DIR = Paths.get("logs");
    private static final Path LOG_FILE = LOG_DIR.resolve("app.log");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm:ss");

    static {
        try {
            if (!Files.exists(LOG_DIR)) Files.createDirectories(LOG_DIR);
            if (!Files.exists(LOG_FILE)) Files.createFile(LOG_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void write(String level, String logger, String msg, Throwable t) {
        String ts = TS.format(LocalDateTime.now());
        String line = ts + " [" + level + "] (" + logger + ") - " + msg + System.lineSeparator();
        try {
            Files.writeString(LOG_FILE, line, StandardOpenOption.APPEND);
            if (t != null) {
                StringBuilder sb = new StringBuilder();
                sb.append(t.toString()).append(System.lineSeparator());
                for (StackTraceElement el : t.getStackTrace()) {
                    sb.append("    at ").append(el.toString()).append(System.lineSeparator());
                }
                Files.writeString(LOG_FILE, sb.toString(), StandardOpenOption.APPEND);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void info(String logger, String msg) { write("INFO", logger, msg, null); }
    public static void warn(String logger, String msg) { write("WARN", logger, msg, null); }
    public static void error(String logger, String msg, Throwable t) {
        write("ERROR", logger, msg, t);
        EmailLogger.sendCriticalLog(logger, msg);
    }
}
