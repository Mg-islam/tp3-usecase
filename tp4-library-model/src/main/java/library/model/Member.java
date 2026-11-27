package library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Member {
    private final String memberNumber;
    private final String name;
    private final String email;
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    protected Member(String memberNumber, String name, String email) {
        this.memberNumber = memberNumber;
        this.name = name;
        this.email = email;
    }

    public abstract int maxLoans();

    public String getMemberNumber() { return memberNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }
    public List<Reservation> getReservations() { return Collections.unmodifiableList(reservations); }

    /** Number of loans in progress. */
    public int currentLoansCount() {
        int n = 0;
        for (Loan l : loans) {
            if (l.getReturnDate() == null) {
                n++;
            }
        }
        return n;
    }

    public boolean canBorrow() {
        return currentLoansCount() < maxLoans();
    }

    /** The only way to create a Loan. */
    public Loan borrow(Copy copy, LocalDate date) {
        if (copy == null || date == null) {
            throw new IllegalArgumentException("copy and date are required");
        }
        if (!canBorrow()) {
            throw new IllegalStateException("Loan limit reached (" + maxLoans() + ")");
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy " + copy.getInventoryNumber() + " is not available");
        }
        return new Loan(this, copy, date);
    }

    /** The only way to create a Reservation. */
    public Reservation reserve(Book book, LocalDate date) {
        if (book == null || date == null) {
            throw new IllegalArgumentException("book and date are required");
        }
        return new Reservation(this, book, date);
    }

    void addLoan(Loan loan) {
        loans.add(loan);
    }

    void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }
}
