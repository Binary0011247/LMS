package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.IssueDao;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.util.Transactions;
import com.library.util.Validators;

import java.util.List;

public class BookService {
    private final BookDao bookDao;
    private final IssueDao issueDao;

    public BookService(BookDao bookDao, IssueDao issueDao) {
        this.bookDao = bookDao;
        this.issueDao = issueDao;
    }

    public Book addBook(String title, String author, String isbn, String category, int quantity) {
        String cleanTitle = Validators.requiredText(title, "Title");
        String cleanAuthor = Validators.requiredText(author, "Author");
        String cleanIsbn = Validators.isbn(isbn);
        String cleanCategory = Validators.requiredText(category, "Category");
        int cleanQuantity = Validators.positive(quantity, "Quantity");

        return Transactions.write(connection -> {
            if (bookDao.findByIsbn(connection, cleanIsbn).isPresent()) {
                throw new ValidationException("A book with ISBN " + cleanIsbn + " already exists.");
            }
            Book toSave = new Book(0, cleanTitle, cleanAuthor, cleanIsbn, cleanCategory, cleanQuantity, cleanQuantity);
            long id = bookDao.insert(connection, toSave);
            return bookDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Saved book could not be reloaded."));
        });
    }

    public Book updateBook(long id, String title, String author, String isbn, String category, int quantity) {
        String cleanTitle = Validators.requiredText(title, "Title");
        String cleanAuthor = Validators.requiredText(author, "Author");
        String cleanIsbn = Validators.isbn(isbn);
        String cleanCategory = Validators.requiredText(category, "Category");
        int cleanQuantity = Validators.positive(quantity, "Quantity");

        return Transactions.write(connection -> {
            Book current = bookDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Book not found."));
            bookDao.findByIsbn(connection, cleanIsbn).ifPresent(other -> {
                if (other.getId() != id) {
                    throw new ValidationException("A book with ISBN " + cleanIsbn + " already exists.");
                }
            });
            int onLoan = current.getQuantity() - current.getAvailable();
            int available = cleanQuantity - onLoan;
            if (available < 0) {
                throw new ValidationException(
                        "Quantity cannot be less than the " + onLoan + " copy(ies) currently on loan.");
            }
            Book updated = new Book(id, cleanTitle, cleanAuthor, cleanIsbn, cleanCategory, cleanQuantity, available);
            bookDao.update(connection, updated);
            return updated;
        });
    }

    public void deleteBook(long id) {
        Transactions.write(connection -> {
            Book book = bookDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Book not found."));
            int openLoans = issueDao.countOpenByBook(connection, id);
            if (openLoans > 0) {
                throw new ValidationException("Cannot delete \"" + book.getTitle()
                        + "\" while " + openLoans + " copy(ies) are still on loan.");
            }
            if (issueDao.countByBook(connection, id) > 0) {
                throw new ValidationException("Cannot delete \"" + book.getTitle()
                        + "\" because returned loans are still on record.");
            }
            bookDao.deleteById(connection, id);
            return null;
        });
    }

    public Book getBook(long id) {
        return Transactions.read(connection -> bookDao.findById(connection, id)
                .orElseThrow(() -> new NotFoundException("Book not found.")));
    }

    public List<Book> search(String query) {
        return Transactions.read(connection -> {
            if (query == null || query.isBlank()) {
                return bookDao.findAll(connection);
            }
            return bookDao.search(connection, query.trim());
        });
    }
}
