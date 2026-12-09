package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Student;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IssueServiceTest extends ServiceTestSupport {
    @Test
    void borrowBook_setsDueDateFourteenDaysLaterAndDecreasesStock() {
        Book book = sampleBook(2);
        Student student = sampleStudent("asha");
        LocalDate issuedOn = LocalDate.of(2026, 1, 1);

        IssueRecord loan = issueService.borrowBook(student.getMemberId(), book.getId(), issuedOn);

        assertEquals(LocalDate.of(2026, 1, 15), loan.getDueDate());
        assertEquals(issuedOn, loan.getIssueDate());
        assertEquals(1, bookService.getBook(book.getId()).getAvailable());
    }

    @Test
    void borrowBook_rejectsWhenNoCopyIsAvailable() {
        Book book = sampleBook(1);
        Student first = sampleStudent("asha");
        Student second = memberService.register("Ravi Shah", "ravi@college.edu", null, "ravi", "secret1");
        issueService.borrowBook(first.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1));

        assertThrows(BookNotAvailableException.class,
                () -> issueService.borrowBook(second.getMemberId(), book.getId(), LocalDate.of(2026, 1, 2)));
        assertEquals(0, bookService.getBook(book.getId()).getAvailable());
    }

    @Test
    void borrowBook_rejectsSecondOpenLoanOfTheSameBook() {
        Book book = sampleBook(2);
        Student student = sampleStudent("asha");
        issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1));

        assertThrows(ValidationException.class,
                () -> issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 2)));
    }

    @Test
    void borrowBook_rejectsDeactivatedMember() {
        Book book = sampleBook(1);
        Student student = sampleStudent("asha");
        memberService.setActive(student.getMemberId(), false);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1)));
        assertTrue(exception.getMessage().contains("deactivated"));
        assertEquals(1, bookService.getBook(book.getId()).getAvailable());
    }

    @Test
    void returnBook_onTheDueDateChargesNothingAndRestoresTheCopy() {
        Book book = sampleBook(1);
        Student student = sampleStudent("asha");
        IssueRecord loan = issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1));

        IssueRecord returned = issueService.returnBook(loan.getId(), student.getMemberId(), LocalDate.of(2026, 1, 15));

        assertEquals(0.0, returned.getLateFee());
        assertFalse(returned.isOpen());
        assertEquals(1, bookService.getBook(book.getId()).getAvailable());
    }

    @Test
    void returnBook_lateReturnChargesFivePerDay() {
        Book book = sampleBook(1);
        Student student = sampleStudent("asha");
        IssueRecord loan = issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 1, 1));

        IssueRecord returned = issueService.returnBook(loan.getId(), student.getMemberId(), LocalDate.of(2026, 1, 18));

        assertEquals(3, returned.lateDays(returned.getReturnDate()));
        assertEquals(15.0, returned.getLateFee());
        assertEquals(LocalDate.of(2026, 1, 18), returned.getReturnDate());
    }
}
