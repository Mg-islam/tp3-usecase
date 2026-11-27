package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Copy {
    private final String inventoryNumber;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;
    private final List<Loan> loans = new ArrayList<>();

    /** The book is mandatory (multiplicity 1); the copy registers itself in the book. */
    public Copy(String inventoryNumber, Book book) {
        if (book == null) {
            throw new IllegalArgumentException("A copy belongs to a book");
        }
        this.inventoryNumber = inventoryNumber;
        this.book = book;
        book.addCopy(this);
    }

    public String getInventoryNumber() { return inventoryNumber; }
    public Book getBook() { return book; }
    public CopyStatus getStatus() { return status; }
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    /** The loan in progress (not yet returned), or null. */
    public Loan getCurrentLoan() {
        for (Loan l : loans) {
            if (l.getReturnDate() == null) {
                return l;
            }
        }
        return null;
    }

    /** Only an available copy can be declared lost. */
    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException("Only an available copy can be marked lost");
        }
        status = CopyStatus.LOST;
    }

    void setStatus(CopyStatus status) {
        this.status = status;
    }

    void addLoan(Loan loan) {
        loans.add(loan);
    }
}
