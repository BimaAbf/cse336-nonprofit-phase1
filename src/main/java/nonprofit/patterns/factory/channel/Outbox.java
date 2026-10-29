package nonprofit.patterns.factory.channel;

import java.util.ArrayList;
import java.util.List;

/** Where "sent" messages go: printed and remembered. */
public class Outbox {
    private List<String> lines = new ArrayList<String>();

    public void write(String line) {
        System.out.println(line);
        lines.add(line);
    }

    public List<String> lines() {
        return new ArrayList<String>(lines);
    }
}
