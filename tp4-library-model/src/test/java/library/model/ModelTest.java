package library.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Author author;
    private Book book;
    private Copy copy;
    private Member student;

    @BeforeEach
    void setUp() {
        author = new Author("First author");
        book = new Book("978-0-00-000001-1", "Software Engineering", 2016, author);
        copy = new Copy("C-001", book);
        student = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
    }

    @Test
    void bookAndAuthorKnowEachOther() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void addAuthorUpdatesBothEndsWithoutDuplicates() {
        Author second = new Author("Second author");
        book.addAuthor(second);
        book.addAuthor(second);
        assertEquals(2, book.getAuthors().size());
        assertEquals(1, second.getBooks().size());
        assertSame(book, second.getBooks().get(0));
    }

    @Test
    void bookRequiresAnAuthor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("978-0-00-000002-8", "No author", 2020, null));
    }

    @Test
    void newCopyIsAvailableAndKnownByItsBook() {
        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
        assertTrue(book.getCopies().contains(copy));
        assertSame(book, copy.getBook());
        assertEquals(1, book.availableCopies());
        assertNull(copy.getCurrentLoan());
    }

    @Test
    void borrowLinksLoanToMemberAndCopy() {
        Loan loan = student.borrow(copy, DAY);
        assertSame(student, loan.getMember());
        assertSame(copy, loan.getCopy());
        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy.getLoans().contains(loan));
        assertSame(loan, copy.getCurrentLoan());
        assertEquals(CopyStatus.BORROWED, copy.getStatus());
        assertFalse(copy.isAvailable());
        assertEquals(0, book.availableCopies());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
        assertNull(loan.getReturnDate());
    }

    @Test
    void studentCannotBorrowASixthCopy() {
        for (int i = 1; i <= 5; i++) {
            student.borrow(new Copy("S-" + i, book), DAY);
        }
        assertFalse(student.canBorrow());
        Copy sixth = new Copy("S-6", book);
        assertThrows(IllegalStateException.class, () -> student.borrow(sixth, DAY));
        assertTrue(sixth.isAvailable());
        assertEquals(5, student.getLoans().size());
    }

    @Test
    void teacherCanBorrowTenCopies() {
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "CS");
        for (int i = 1; i <= 10; i++) {
            teacher.borrow(new Copy("T-" + i, book), DAY);
        }
        assertEquals(10, teacher.getLoans().size());
        assertFalse(teacher.canBorrow());
        assertThrows(IllegalStateException.class,
                () -> teacher.borrow(new Copy("T-11", book), DAY));
    }

    @Test
    void copyCannotBeBorrowedTwice() {
        student.borrow(copy, DAY);
        Member other = new StudentMember("M-02", "Student 2", "s2@example.org", "M1");
        assertThrows(IllegalStateException.class, () -> other.borrow(copy, DAY));
        assertTrue(other.getLoans().isEmpty());
        assertEquals(1, copy.getLoans().size());
    }

    @Test
    void closingALoanMakesCopyAvailableAndKeepsHistory() {
        Loan loan = student.borrow(copy, DAY);
        loan.close(DAY.plusDays(3));
        assertTrue(copy.isAvailable());
        assertNull(copy.getCurrentLoan());
        assertEquals(DAY.plusDays(3), loan.getReturnDate());
        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy.getLoans().contains(loan));
        assertEquals(0, student.currentLoansCount());
        assertThrows(IllegalStateException.class, () -> loan.close(DAY.plusDays(4)));
        // a returned copy can be borrowed again
        Loan second = student.borrow(copy, DAY.plusDays(5));
        assertEquals(2, copy.getLoans().size());
        assertSame(second, copy.getCurrentLoan());
    }

    @Test
    void loanIsLateFromTheDayAfterDueDate() {
        Loan loan = student.borrow(copy, DAY);
        assertFalse(loan.isLate(DAY));
        assertFalse(loan.isLate(DAY.plusDays(14)));   // due date itself
        assertTrue(loan.isLate(DAY.plusDays(15)));    // day after
    }

    @Test
    void gettersReturnUnmodifiableViews() {
        student.borrow(copy, DAY);
        student.reserve(book, DAY);
        assertThrows(UnsupportedOperationException.class, () -> student.getLoans().clear());
        assertThrows(UnsupportedOperationException.class, () -> student.getReservations().clear());
        assertThrows(UnsupportedOperationException.class, () -> copy.getLoans().clear());
        assertThrows(UnsupportedOperationException.class, () -> book.getCopies().clear());
        assertThrows(UnsupportedOperationException.class, () -> book.getAuthors().clear());
        assertThrows(UnsupportedOperationException.class, () -> book.getReservations().clear());
        assertThrows(UnsupportedOperationException.class, () -> author.getBooks().clear());
    }

    @Test
    void reservationsAreKeptInOrder() {
        assertNull(book.firstReservation());
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "CS");
        Reservation r1 = teacher.reserve(book, DAY);
        Reservation r2 = student.reserve(book, DAY.plusDays(1));
        assertSame(r1, book.firstReservation());
        assertEquals(2, book.getReservations().size());
        assertSame(r1, book.getReservations().get(0));
        assertSame(r2, book.getReservations().get(1));
        assertTrue(student.getReservations().contains(r2));
        assertSame(book, r2.getBook());
        assertSame(student, r2.getMember());
    }

    @Test
    void onlyAnAvailableCopyCanBeMarkedLost() {
        copy.markLost();
        assertEquals(CopyStatus.LOST, copy.getStatus());
        assertFalse(copy.isAvailable());
        assertThrows(IllegalStateException.class, () -> copy.markLost());
        assertThrows(IllegalStateException.class, () -> student.borrow(copy, DAY));

        Copy borrowed = new Copy("C-002", book);
        student.borrow(borrowed, DAY);
        assertThrows(IllegalStateException.class, borrowed::markLost);
    }

    /** Part E.1: the situation of the object diagram. */
    @Test
    void objectDiagramSituation() {
        Author a2 = new Author("Second author");
        book.addAuthor(a2);                                   // book with two authors
        Copy c2 = new Copy("C-002", book);                    // two copies: copy (C-001) and c2
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "CS");

        Loan l1 = student.borrow(copy, DAY);
        Loan l2 = student.borrow(c2, DAY);
        Reservation r = teacher.reserve(book, DAY.plusDays(1));

        assertEquals(2, book.getAuthors().size());
        assertTrue(a2.getBooks().contains(book));
        assertEquals(2, book.getCopies().size());
        assertSame(book, copy.getBook());
        assertSame(book, c2.getBook());
        assertEquals(2, student.getLoans().size());
        assertSame(l1, copy.getCurrentLoan());
        assertSame(l2, c2.getCurrentLoan());
        assertSame(student, l1.getMember());
        assertSame(student, l2.getMember());
        assertEquals(0, book.availableCopies());
        assertSame(r, book.firstReservation());
        assertSame(teacher, r.getMember());
        assertEquals(DAY.plusDays(1), r.getDate());
        assertTrue(teacher.getLoans().isEmpty());
    }
}
