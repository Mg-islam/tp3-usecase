package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Book {
    private final String isbn;
    private final String title;
    private final int year;
    private final List<Author> authors = new ArrayList<>();
    private final List<Copy> copies = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    /** A book has at least one author (multiplicity 1..*): the first one is mandatory. */
    public Book(String isbn, String title, int year, Author firstAuthor) {
        if (firstAuthor == null) {
            throw new IllegalArgumentException("A book needs at least one author");
        }
        this.isbn = isbn;
        this.title = title;
        this.year = year;
        addAuthor(firstAuthor);
    }

    /** Updates both ends of the association. */
    public void addAuthor(Author author) {
        if (author == null) {
            throw new IllegalArgumentException("author is null");
        }
        if (!authors.contains(author)) {
            authors.add(author);
            author.addBook(this);
        }
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public int getYear() { return year; }

    public List<Author> getAuthors() { return Collections.unmodifiableList(authors); }
    public List<Copy> getCopies() { return Collections.unmodifiableList(copies); }
    public List<Reservation> getReservations() { return Collections.unmodifiableList(reservations); }

    /** Number of copies whose status is AVAILABLE. */
    public int availableCopies() {
        int n = 0;
        for (Copy c : copies) {
            if (c.isAvailable()) {
                n++;
            }
        }
        return n;
    }

    /** The oldest reservation (reservations are kept in order), or null if there is none. */
    public Reservation firstReservation() {
        return reservations.isEmpty() ? null : reservations.get(0);
    }

    void addCopy(Copy copy) {
        copies.add(copy);
    }

    void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }
}
