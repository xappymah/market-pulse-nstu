package academy.backend.interactive.seminar_8.examples;

public record Book(String title, int pages) {

    public Book {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        if (pages <= 0) {
            throw new IllegalArgumentException("Pages must be positive");
        }
    }
}
