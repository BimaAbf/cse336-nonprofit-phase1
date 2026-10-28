package nonprofit.patterns.observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Delivers events to the observers subscribed to their type ("*" = all types). */
// PATTERN: Observer | ROLE: Subject (also a Singleton)
public class EventBus {
    private static EventBus instance = new EventBus();
    private Map<String, List<Observer>> observers = new HashMap<String, List<Observer>>();

    public static EventBus getInstance() {
        return instance;
    }

    public void subscribe(String type, Observer o) {
        if (!observers.containsKey(type)) {
            observers.put(type, new ArrayList<Observer>());
        }
        observers.get(type).add(o);
    }
}
