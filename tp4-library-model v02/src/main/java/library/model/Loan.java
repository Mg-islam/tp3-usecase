package library.model;

import java.time.LocalDate;

public class Loan {
    public static final int LOAN_DAYS = 14;

    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;          // [0..1]
    private final Member member;
    private final Copy copy;

    /** Package visibility: only Member.borrow(...) creates loans (after its checks). */
    Loan(Member member, Copy copy, LocalDate loanDate) {
        this.member = member;
        this.copy = copy;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(LOAN_DAYS);
        member.addLoan(this);              // both ends of each association
        copy.addLoan(this);
        copy.setStatus(CopyStatus.BORROWED);
    }

    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public Member getMember() { return member; }
    public Copy getCopy() { return copy; }

    /** Returns the copy: it becomes available again; the loan stays in the history. */
    public void close(LocalDate date) {
        if (returnDate != null) {
            throw new IllegalStateException("Loan already closed");
        }
        if (date.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date before loan date");
        }
        returnDate = date;
        copy.setStatus(CopyStatus.AVAILABLE);
    }

    /** Late from the day after the due date. If already returned, compares the return date. */
    public boolean isLate(LocalDate today) {
        LocalDate reference = (returnDate != null) ? returnDate : today;
        return reference.isAfter(dueDate);
    }
}
