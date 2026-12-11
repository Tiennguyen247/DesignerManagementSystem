package ui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class EventHandlerCatalog {
    private static final Map<String, Runnable> HANDLERS = new LinkedHashMap<>();

    private EventHandlerCatalog() {
    }

    public static void register(String eventCode, Runnable handler) {
        if (eventCode != null && handler != null) {
            HANDLERS.put(eventCode, handler);
        }
    }

    public static Runnable getHandler(String eventCode) {
        return HANDLERS.get(eventCode);
    }

    public static void dispatch(String eventCode) {
        Runnable handler = HANDLERS.get(eventCode);
        if (handler != null) {
            handler.run();
        }
    }

    public static Map<String, Runnable> getAllHandlers() {
        return Collections.unmodifiableMap(HANDLERS);
    }
}
