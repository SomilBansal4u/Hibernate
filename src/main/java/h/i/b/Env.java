package h.i.b;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal dotenv loader, in the spirit of node's dotenv package.
 *
 * <p>Reads {@code KEY=value} pairs from a {@code .env} file in the working
 * directory. Blank lines, {@code #} comments and an {@code export } prefix are
 * ignored; values may be wrapped in single or double quotes. A real environment
 * variable always wins over the file, so CI and production can override the
 * local .env without editing it.
 */
public final class Env {

    private static final Map<String, String> FILE_VALUES = parse(Path.of(".env"));

    private Env() {
    }

    static Map<String, String> parse(Path file) {
        Map<String, String> values = new HashMap<>();
        if (!Files.isRegularFile(file)) {
            return values;
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file.toAbsolutePath(), e);
        }

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).trim();
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            values.put(key, clean(line.substring(eq + 1).trim()));
        }
        return values;
    }

    /** Strips wrapping quotes, or a trailing " # comment" on an unquoted value. */
    private static String clean(String value) {
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        int comment = value.indexOf(" #");
        return comment >= 0 ? value.substring(0, comment).trim() : value;
    }

    /** Environment variable if present, otherwise the .env entry, otherwise null. */
    public static String get(String key) {
        String fromEnvironment = System.getenv(key);
        return fromEnvironment != null ? fromEnvironment : FILE_VALUES.get(key);
    }

    /** Same as {@link #get}, but fails fast with a readable message. */
    public static String require(String key) {
        String value = get(key);
        if (value == null) {
            throw new IllegalStateException(
                    key + " is not set. Copy .env.example to .env in the project root "
                            + "and fill it in, or export " + key + " as an environment variable.");
        }
        return value;
    }
}
