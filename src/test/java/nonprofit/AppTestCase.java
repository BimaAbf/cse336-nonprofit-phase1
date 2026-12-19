package nonprofit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import junit.framework.TestCase;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.singleton.classes.Configuration;

/** Every test gets a fresh application with its own temporary data folder and sample data. */
public abstract class AppTestCase extends TestCase {

    protected Path dataDir;
    protected App app;

    @Override
    protected void setUp() throws Exception {
        Configuration.getInstance().reload();
        // fast password hashing in tests only (the real default is 600,000 PBKDF2 iterations)
        Configuration.getInstance().set("security.pbkdf2.iterations", "1000");
        dataDir = Files.createTempDirectory("nonprofit-test");
        app = new App(dataDir);
        SampleData.load(app.store);
    }

    @Override
    protected void tearDown() throws Exception {
        Configuration.getInstance().reload();
        deleteRecursively(dataDir);
    }

    protected long lookupId(LookupTable table, String code) {
        return app.store.lookupByCode(table, code).getId();
    }

    /**
     * Best-effort removal of the temporary folder. On Windows a file handle can be released a
     * moment late, so retry a few times; a leftover temp folder must not fail a test.
     */
    private static void deleteRecursively(Path folder) throws InterruptedException {
        for (int attempt = 0; attempt < 5 && Files.exists(folder); attempt++) {
            try (Stream<Path> paths = Files.walk(folder)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            } catch (IOException e) {
                Thread.sleep(100);
            }
        }
    }
}
