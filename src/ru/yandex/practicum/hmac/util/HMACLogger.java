package ru.yandex.practicum.hmac.util;

import java.io.IOException;
import java.util.logging.*;

public final class HMACLogger {

    private static final String LOG_FILE_NAME = "hmac.log";
    private static boolean initialized = false;

    private HMACLogger() {
    }

    private static void init() {
        if (initialized) {
            return;
        }

        try {
            Logger rootLogger = Logger.getLogger("");
            rootLogger.setUseParentHandlers(false);
            rootLogger.setLevel(Level.INFO);

            for (Handler handler : rootLogger.getHandlers()) {
                rootLogger.removeHandler(handler);
            }

            FileHandler fileHandler = new FileHandler(LOG_FILE_NAME, true);
            fileHandler.setFormatter(new SimpleFormatter());

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new SimpleFormatter());

            rootLogger.addHandler(fileHandler);
            rootLogger.addHandler(consoleHandler);

            initialized = true;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize logger", e);
        }
    }

    public static Logger getLogger(Class<?> clazz) {
        init();
        return Logger.getLogger(clazz.getName());
    }
}
