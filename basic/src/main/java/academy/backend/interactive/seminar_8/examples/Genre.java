package academy.backend.interactive.seminar_8.examples;

public enum Genre {
    FABLE("Fable"),
    SCIENCE_FICTION("Science fiction"),
    HISTORY("History");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
