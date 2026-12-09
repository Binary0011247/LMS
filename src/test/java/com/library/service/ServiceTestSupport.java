package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.BookDaoImpl;
import com.library.dao.IssueDao;
import com.library.dao.IssueDaoImpl;
import com.library.dao.MemberDao;
import com.library.dao.MemberDaoImpl;
import com.library.dao.UserDao;
import com.library.dao.UserDaoImpl;
import com.library.model.Book;
import com.library.model.Student;
import org.junit.jupiter.api.BeforeEach;

abstract class ServiceTestSupport extends DatabaseTestBase {
    protected BookDao bookDao;
    protected MemberDao memberDao;
    protected UserDao userDao;
    protected IssueDao issueDao;
    protected BookService bookService;
    protected MemberService memberService;
    protected AuthService authService;
    protected IssueService issueService;
    protected ReportService reportService;

    @BeforeEach
    void wireServices() {
        bookDao = new BookDaoImpl();
        memberDao = new MemberDaoImpl();
        userDao = new UserDaoImpl();
        issueDao = new IssueDaoImpl();
        bookService = new BookService(bookDao, issueDao);
        memberService = new MemberService(memberDao, userDao);
        authService = new AuthService(userDao, memberDao);
        issueService = new IssueService(issueDao, bookDao, memberDao);
        reportService = new ReportService(issueDao);
    }

    protected Book sampleBook(int quantity) {
        return bookService.addBook("Clean Code", "Robert C. Martin", "9780132350884", "Software", quantity);
    }

    protected Student sampleStudent(String username) {
        return memberService.register(
                "Asha Rao",
                username + "@college.edu",
                "9876543210",
                username,
                "secret1");
    }
}
