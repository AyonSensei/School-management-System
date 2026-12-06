import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Shared local storage for the browser, console and password-reset launchers. */
final class SchoolFiles {
    static final Path DATA = Path.of("data", "school.dat");

    private SchoolFiles() {}

    static void prepare() throws IOException {
        Files.createDirectories(DATA.getParent());
        Path legacy = Path.of("school.dat");
        if (Files.exists(legacy) && !Files.exists(DATA)) {
            Files.move(legacy, DATA);
        }
    }
}
