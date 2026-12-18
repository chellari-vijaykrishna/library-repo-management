package com.practice.library.model;

import java.time.LocalDate;

public class IssueRecord {
    private final int id;
    private final int bookId;
    private final int borrowerId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public IssueRecord(int id, int bookId, int borrowerId,
                       LocalDate issueDate, LocalDate dueDate) {
        this.id = id;
        this.bookId = bookId;
        this.borrowerId = borrowerId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getBorrowerId() { return borrowerId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return returnDate != null; }
    public void markReturned(LocalDate date) { this.returnDate = date; }
}
