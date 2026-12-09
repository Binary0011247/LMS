package com.library;

import com.library.dao.BookDao;
import com.library.dao.BookDaoImpl;
import com.library.dao.IssueDao;
import com.library.dao.IssueDaoImpl;
import com.library.dao.MemberDao;
import com.library.dao.MemberDaoImpl;
import com.library.dao.UserDao;
import com.library.dao.UserDaoImpl;
import com.library.exception.LibraryException;
import com.library.service.AuthService;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.MemberService;
import com.library.service.ReportService;
import com.library.ui.ConsoleApp;
import com.library.util.DatabaseManager;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            DatabaseManager.initialize();
            BookDao bookDao = new BookDaoImpl();
            MemberDao memberDao = new MemberDaoImpl();
            UserDao userDao = new UserDaoImpl();
            IssueDao issueDao = new IssueDaoImpl();

            ConsoleApp app = new ConsoleApp(
                    new AuthService(userDao, memberDao),
                    new BookService(bookDao, issueDao),
                    new MemberService(memberDao, userDao),
                    new IssueService(issueDao, bookDao, memberDao),
                    new ReportService(issueDao));
            app.run();
        } catch (LibraryException exception) {
            System.err.println("Startup failed: " + exception.getMessage());
        }
    }
}
