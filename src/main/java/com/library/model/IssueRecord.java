package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class IssueRecord {
    private final long id;
    private final long bookId;
    private final long memberId;
    private final String bookTitle;
    private final String memberName;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;
    private final double lateFee;

    public IssueRecord(
            long id,
            long bookId,
            long memberId,
            String bookTitle,
            String memberName,
            LocalDate issueDate,
            LocalDate dueDate,
            LocalDate returnDate,
            double lateFee) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.lateFee = lateFee;
    }

    public boolean isOpen() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isOpen() && dueDate.isBefore(today);
    }

    public long lateDays(LocalDate actualReturn) {
        return Math.max(ChronoUnit.DAYS.between(dueDate, actualReturn), 0);
    }

    public double lateFeeFor(LocalDate actualReturn) {
        return lateDays(actualReturn) * LibraryRules.LATE_FEE_PER_DAY;
    }

    public long getId() {
        return id;
    }

    public long getBookId() {
        return bookId;
    }

    public long getMemberId() {
        return memberId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getLateFee() {
        return lateFee;
    }
}
