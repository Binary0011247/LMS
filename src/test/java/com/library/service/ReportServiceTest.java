package com.library.service;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Student;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportServiceTest extends ServiceTestSupport {
    @Test
    void overdueReport_listsOnlyOpenLoansPastTheDueDate() {
        Book book = bookService.addBook("Dune", "Frank Herbert", "9780441172719", "Fiction", 2);
        Student student = sampleStudent("asha");
        IssueRecord oldLoan = issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1));
        Book second = sampleBook(1);
        IssueRecord currentLoan = issueService.borrowBook(
                student.getMemberId(), second.getId(), LocalDate.of(2026, 6, 1));

        List<IssueRecord> overdue = reportService.overdueBooks(LocalDate.of(2026, 6, 2));
        List<IssueRecord> open = reportService.currentlyIssued();

        assertEquals(1, overdue.size());
        assertEquals(oldLoan.getId(), overdue.get(0).getId());
        assertEquals(2, open.size());
        assertTrue(open.stream().anyMatch(issue -> issue.getId() == currentLoan.getId()));
    }

    @Test
    void memberHistory_includesTheFeeAfterReturn() {
        Book book = sampleBook(1);
        Student student = sampleStudent("asha");
        IssueRecord loan = issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1));
        issueService.returnBook(loan.getId(), student.getMemberId(), LocalDate.of(2026, 1, 18));

        List<IssueRecord> history = reportService.memberHistory(student.getMemberId());

        assertEquals(1, history.size());
        assertEquals(15.0, history.get(0).getLateFee());
        assertEquals(15.0, reportService.totalLateFees(history));
        assertTrue(reportService.overdueBooks(LocalDate.of(2026, 2, 1)).isEmpty());
    }
}
