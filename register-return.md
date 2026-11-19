# UC-07 – Register a return

| Field | Content |
|---|---|
| **Goal** | Record the return of a borrowed copy and close the loan |
| **Primary actor** | Librarian |
| **Secondary actors** | Mail server |
| **Preconditions** | The librarian is authenticated; the copy is currently on loan |
| **Postconditions (success)** | The loan is closed; the copy is available (or kept aside if reserved) |
| **Trigger** | A member brings back a copy |

## Main scenario
1. The librarian scans the returned copy.
2. The system identifies the open loan and displays the member and the due date.
3. The system closes the loan and records the return date.
4. The system marks the copy as available.
5. The system confirms the return.

## Extensions (alternative scenarios)
- **2a. Copy not on loan / unknown copy**: the system displays an error; the use case ends.
- **3a. Late return** (extension point *late return*): the system triggers the use case
  *Suspend the member*; then the scenario resumes at step 4.
- **4a. The book is reserved by another member**: the system marks the copy as
  "kept aside" instead of available, and notifies the member who reserved it
  via the Mail server.
- **4b. Mail server unavailable**: the notification is queued and resent later.

## Extension points
- *late return*: condition {returned late} → Suspend the member

## Business rules
- The suspension duration depends on the number of days of delay.
