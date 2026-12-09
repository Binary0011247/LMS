package com.library.service;

import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.model.Student;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookServiceTest extends ServiceTestSupport {
    @Test
    void addBook_setsAvailableEqualToQuantity() {
        Book saved = sampleBook(3);

        assertTrue(saved.getId() > 0);
        assertEquals("9780132350884", saved.getIsbn());
        assertEquals(3, saved.getQuantity());
        assertEquals(3, saved.getAvailable());
    }

    @Test
    void addBook_rejectsBlankTitle() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> bookService.addBook("  ", "Author", "9780132350884", "Software", 1));
        assertEquals("Title is required.", exception.getMessage());
    }

    @Test
    void addBook_rejectsDuplicateIsbnIgnoringHyphens() {
        sampleBook(1);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> bookService.addBook("Other", "Someone", "978-0132350884", "Software", 1));
        assertTrue(exception.getMessage().contains("9780132350884"));
    }

    @Test
    void search_matchesTitleIgnoringCase() {
        sampleBook(1);
        bookService.addBook("Dune", "Frank Herbert", "9780441172719", "Fiction", 2);

        List<Book> found = bookService.search("cLeAn");

        assertEquals(1, found.size());
        assertEquals("Clean Code", found.get(0).getTitle());
    }

    @Test
    void updateBook_rejectsQuantityBelowCopiesOnLoan() {
        Book book = bookService.addBook("Dune", "Frank Herbert", "9780441172719", "Fiction", 4);
        Student first = sampleStudent("asha");
        Student second = memberService.register("Ravi Shah", "ravi@college.edu", "9876500000", "ravi", "secret1");
        issueService.borrowBook(first.getMemberId(), book.getId(), LocalDate.of(2026, 3, 1));
        issueService.borrowBook(second.getMemberId(), book.getId(), LocalDate.of(2026, 3, 1));

        assertThrows(ValidationException.class,
                () -> bookService.updateBook(book.getId(), "Dune", "Frank Herbert", "9780441172719", "Fiction", 1));

        Book updated = bookService.updateBook(book.getId(), "Dune", "Frank Herbert", "9780441172719", "Sci-Fi", 3);
        assertEquals(3, updated.getQuantity());
        assertEquals(1, updated.getAvailable());
        assertEquals("Sci-Fi", updated.getCategory());
    }

    @Test
    void deleteBook_removesBookThatWasNeverBorrowed() {
        Book book = sampleBook(1);

        bookService.deleteBook(book.getId());

        assertTrue(bookService.search("").isEmpty());
    }

    @Test
    void deleteBook_rejectsWhenCopyIsOut() {
        Book book = sampleBook(1);
        Student student = sampleStudent("asha");
        issueService.borrowBook(student.getMemberId(), book.getId(), LocalDate.of(2026, 3, 1));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> bookService.deleteBook(book.getId()));
        assertTrue(exception.getMessage().contains("on loan"));
    }
}
