package nonprofit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import nonprofit.patterns.singleton.classes.Configuration;

/**
 * Command-line launcher: the only class that writes to the console (App and the other classes
 * stay free of print statements).
 * Usage: java -cp out\classes nonprofit.Main [--reset] [port]
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        Configuration config = Configuration.getInstance();
        Path dataDir = config.dataDir();
        List<String> arguments = List.of(args);
        if (arguments.contains("--reset")) {
            Files.deleteIfExists(dataDir.resolve("nonprofit.dat"));
            Files.deleteIfExists(dataDir.resolve("outbox.txt"));
        }
        App app = new App(dataDir);
        if (app.store.donors().count() == 0) {
            SampleData.load(app.store);
            System.out.println("Fictitious sample data loaded into " + app.store.file().toAbsolutePath());
        }
        int port = arguments.stream().filter(a -> a.matches("\\d+")).findFirst().map(Integer::parseInt)
                .orElse(Integer.parseInt(config.get("server.port", "8080")));
        app.start(port);
        System.out.println("Admin pages: http://127.0.0.1:" + port + "   (Ctrl+C to stop)");
        System.out.println("Sign in with one of the sample accounts listed in README.md.");
    }
}
