# TP 4 – From Class Diagrams to Java

## Contents
- `diagrams/library-model.puml` – Part A, domain model (Figure 1)
- `diagrams/library-design.puml` – Part B.3, design class diagram
- `diagrams/object-diagram.puml` – Part E.2, object diagram
- `src/main/java/library/model` – Part C
- `src/test/java/library/model/ModelTest.java` – Parts D and E.1

Run: `mvn test`. Export PNGs: `plantuml -tpng diagrams/*.puml`
(or the PlantUML extension of the IDE).

## Part B.1 – Navigability

| Association | Direction(s) | Needed by |
|---|---|---|
| Member – Loan | bidirectional | `Member.borrow` / `canBorrow` count the member's loans in progress (Member → Loan); `Loan.getMember()` tells who has a loan, e.g. to send a reminder when it is late (Loan → Member) |
| Loan – Copy | bidirectional | *Register a return*: from a copy, `Copy.getCurrentLoan()` finds the loan in progress (Copy → Loan); `Loan.close` makes its copy available again (Loan → Copy) |
| Copy – Book | bidirectional | `Book.availableCopies()` counts over the copies (Book → Copy); a copy knows its book to display the title, and for a reservation (Copy → Book) |
| Book – Author | bidirectional | imposed by the statement: authors of a book, books of an author |
| Member – Reservation | bidirectional | a member lists his reservations (Member → Reservation); `Reservation.getMember()` tells who to notify (Reservation → Member) |
| Reservation – Book | bidirectional | `Book.firstReservation()` (Book → Reservation); notify the right book/member when a copy comes back (Reservation → Book) |

## Part B.2 – Operations

| Scenario | Operation | Class |
|---|---|---|
| Borrow a copy | `borrow(Copy, LocalDate) : Loan`, `canBorrow() : boolean`, `maxLoans() : int`, `currentLoansCount() : int` | Member (+ subclasses for `maxLoans`) |
| | `isAvailable() : boolean` | Copy |
| Return a copy | `getCurrentLoan() : Loan`, then `close(LocalDate)` | Copy, Loan |
| Reserve a book | `reserve(Book, LocalDate) : Reservation` | Member |
| First reservation | `firstReservation() : Reservation` | Book |
| Count available copies | `availableCopies() : int` | Book |

## Questions

**(a) Why is the constructor of `Loan` not public?**
Creating a loan involves rules that belong to `Member.borrow`: the member is below
his limit and the copy is available. With a public constructor any class could build a
`Loan` bypassing these checks, e.g. a sixth loan for a student, or a second loan of a
copy already borrowed. It could also create a loan that is not registered in the member
and in the copy, leaving the object graph inconsistent (a loan which its copy ignores).

**(b) Multiplicity 1..* of the authors.**
The `Book` constructor takes a first author and rejects `null`, so a book never exists
without author, and `Author.addBook` is package-private so nothing else can change the
association. The getter is unmodifiable, so authors cannot be removed from outside
(there is no `removeAuthor`). The multiplicities that constructors cannot guarantee
are the `1..*` on the *Author* side: an author created with `new Author(..)` has zero books
until a `Book` is built with him (the model says an author writes at least one book).
It can be checked by an invariant method (`assert`/OCL
`context Author inv: self.books->size() >= 1`), or by a validation step before saving
(a check called at the end of the creation of the data) or by creating authors only through the book.

**(c) Why unmodifiable views?**
If a getter returned the internal list, a caller could do `member.getLoans().add(x)` or
`remove`, changing one end of a bidirectional association without the other end, and
bypassing every check (limits, availability, dates). With an unmodifiable view the
class keeps control of its collections (encapsulation): only the methods that maintain
the invariants (`borrow`, `reserve`, `addAuthor`, ...) can change them. A copy of the list would also
work, but the view is cheap and always up to date.

**(d) `isLate() : Boolean` in Figure 1 and `isLate(LocalDate today)` in the code.**
Being late depends on the current date, which an object does not store. The class
diagram of Figure 1 is a *domain model*: it states that the concept exists and hides
the parameters. The design diagram refines it: the date is passed as a parameter, which
also makes the method testable (no call to `LocalDate.now()`). The diagram is not wrong,
it is at another level of detail; the design class diagram (`library-design.puml`) has
`isLate(today : LocalDate) : boolean`.

**(e) A student becomes a teacher.**
The object `StudentMember` cannot change its class: the program would have to create a
`TeacherMember` and copy name, e-mail, loans and reservations, and the old
object (and every reference to it) becomes obsolete; the member number identity is lost
if not handled. Generalization is static and single (a member cannot be both).
Another design (Table 4.4, *replace inheritance by delegation / role object*): keep a
single concrete class `Member` and a `MemberCategory` (or `MemberType`)
with `maxLoans()`, implemented by `StudentCategory` (5) and `TeacherCategory` (10) (State/Strategy pattern).
`Member` has an attribute `category : MemberCategory`, and a promotion is just
`member.setCategory(new TeacherCategory(dept))`. The loans and reservations stay attached.

**(f) Bidirectional associations.**
All of them are bidirectional in this design (Member–Loan, Loan–Copy, Copy–Book, Book–Author,
Member–Reservation, Reservation–Book). A bidirectional association costs: two
references to keep consistent (each creation/removal must update both ends,
as `Loan`'s constructor and `Book.addAuthor` do); more code and more tests;
package-visible methods that break encapsulation a little; stronger coupling between the
two classes (they cannot be reused or compiled separately); risk of
inconsistency if someone forgets one end; more memory; and difficulties for
serialization/`equals`/`toString` (infinite recursion on cycles). That is why we make an
association unidirectional when only one direction is needed.
