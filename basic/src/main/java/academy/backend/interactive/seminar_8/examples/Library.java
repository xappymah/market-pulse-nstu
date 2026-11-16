package academy.backend.interactive.seminar_8.examples;

import java.util.ArrayList;
import java.util.List;

public class Library {

    private final List<Book> books = new ArrayList<>();

    public void add(Book book) {
        if (books.contains(book)) {
            throw new IllegalArgumentException("Duplicate book: " + book.title());
        }
        books.add(book);
    }

    public List<Book> books() {
        return List.copyOf(books);
    }
}
