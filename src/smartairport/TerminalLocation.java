package smartairport;

/**
 * A named location in the terminal map.
 */
public class TerminalLocation {

    final String name;

    public TerminalLocation(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Location name required");
        }
        this.name = name;
    }

    public String toString() {
        return name;
    }
}
