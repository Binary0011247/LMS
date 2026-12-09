package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.IssueDao;
import com.library.dao.MemberDao;
import com.library.exception.BookNotAvailableException;
import com.library.exception.LibraryException;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.LibraryRules;
import com.library.model.Member;
import com.library.util.Transactions;

import java.time.LocalDate;
import java.util.List;

public class IssueService {
    private final IssueDao issueDao;
    private final BookDao bookDao;
    private final MemberDao memberDao;

    public IssueService(IssueDao issueDao, BookDao bookDao, MemberDao memberDao) {
        this.issueDao = issueDao;
        this.bookDao = bookDao;
        this.memberDao = memberDao;
    }

    public IssueRecord borrowBook(long memberId, long bookId) {
        return borrowBook(memberId, bookId, LocalDate.now());
    }

    public IssueRecord borrowBook(long memberId, long bookId, LocalDate issueDate) {
        if (issueDate == null) {
            throw new ValidationException("Issue date is required.");
        }
        return Transactions.write(connection -> {
            Member member = memberDao.findById(connection, memberId)
                    .orElseThrow(() -> new NotFoundException("Student member not found."));
            if (!member.isActive()) {
                throw new ValidationException("This student account is deactivated and cannot borrow books.");
            }
            Book book = bookDao.findById(connection, bookId)
                    .orElseThrow(() -> new NotFoundException("Book not found."));
            if (issueDao.hasOpenIssue(connection, memberId, bookId)) {
                throw new ValidationException("You already have an open loan for \"" + book.getTitle() + "\".");
            }
            if (!bookDao.decrementAvailable(connection, bookId)) {
                throw new BookNotAvailableException(
                        "No copies of \"" + book.getTitle() + "\" are available right now.");
            }
            LocalDate dueDate = issueDate.plusDays(LibraryRules.LOAN_PERIOD_DAYS);
            long issueId = issueDao.insert(connection, bookId, memberId, issueDate, dueDate);
            return issueDao.findById(connection, issueId)
                    .orElseThrow(() -> new LibraryException("Loan was saved but could not be reloaded."));
        });
    }

    public IssueRecord returnBook(long issueId, long memberId) {
        return returnBook(issueId, memberId, LocalDate.now());
    }

    public IssueRecord returnBook(long issueId, long memberId, LocalDate returnDate) {
        if (returnDate == null) {
            throw new ValidationException("Return date is required.");
        }
        return Transactions.write(connection -> {
            IssueRecord issue = issueDao.findById(connection, issueId)
                    .orElseThrow(() -> new NotFoundException("Loan record not found."));
            if (issue.getMemberId() != memberId) {
                throw new ValidationException("That loan belongs to a different member.");
            }
            if (!issue.isOpen()) {
                throw new ValidationException("This book has already been returned.");
            }
            if (returnDate.isBefore(issue.getIssueDate())) {
                throw new ValidationException("Return date cannot be before the issue date.");
            }
            double fee = issue.lateFeeFor(returnDate);
            issueDao.markReturned(connection, issueId, returnDate, fee);
            if (!bookDao.incrementAvailable(connection, issue.getBookId())) {
                throw new LibraryException("Could not restore the book copy after return.");
            }
            return issueDao.findById(connection, issueId)
                    .orElseThrow(() -> new LibraryException("Return was saved but could not be reloaded."));
        });
    }

    public List<IssueRecord> openLoansForMember(long memberId) {
        return Transactions.read(connection -> issueDao.findOpenByMember(connection, memberId));
    }
}
