package com.library.ui;

import com.library.exception.LibraryException;
import com.library.model.Admin;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.LibraryRules;
import com.library.model.Member;
import com.library.model.Student;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.MemberService;
import com.library.service.ReportService;
import com.library.util.InputUtil;

import java.time.LocalDate;
import java.util.List;

public final class ConsoleApp {
    private final AuthService authService;
    private final BookService bookService;
    private final MemberService memberService;
    private final IssueService issueService;
    private final ReportService reportService;

    public ConsoleApp(
            AuthService authService,
            BookService bookService,
            MemberService memberService,
            IssueService issueService,
            ReportService reportService) {
        this.authService = authService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.issueService = issueService;
        this.reportService = reportService;
    }

    public void run() {
        System.out.println("===== Library Management System =====");
        System.out.printf(
                "Loans are due in %d days. Late fee is %.2f per day.%n",
                LibraryRules.LOAN_PERIOD_DAYS,
                LibraryRules.LATE_FEE_PER_DAY);
        System.out.println("Default admin login: admin / admin123");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Admin login");
            System.out.println("2. Student login");
            System.out.println("0. Exit");
            switch (InputUtil.readChoice("Choose an option: ")) {
                case 1 -> loginAsAdmin();
                case 2 -> loginAsStudent();
                case 0 -> running = false;
                default -> System.out.println("Please choose a valid option.");
            }
        }
        System.out.println("Goodbye.");
    }

    private void loginAsAdmin() {
        attempt(() -> {
            User user = promptLogin();
            if (!(user instanceof Admin admin)) {
                System.out.println("That account is a student. Use student login.");
                return;
            }
            System.out.println("Welcome, " + admin.getUsername() + " (" + admin.displayLabel() + ").");
            adminMenu();
        });
    }

    private void loginAsStudent() {
        attempt(() -> {
            User user = promptLogin();
            if (!(user instanceof Student student)) {
                System.out.println("That account is an admin. Use admin login.");
                return;
            }
            Member member = memberService.getMember(student.getMemberId());
            System.out.println("Welcome, " + member.getName() + " (" + student.getUsername() + ").");
            studentMenu(student);
        });
    }

    private User promptLogin() {
        String username = InputUtil.readLine("Username: ");
        String password = InputUtil.readLine("Password: ");
        return authService.login(username, password);
    }

    private void adminMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- Admin ---");
            System.out.println("1. Add book");
            System.out.println("2. Update book");
            System.out.println("3. Delete book");
            System.out.println("4. Search books");
            System.out.println("5. Register student");
            System.out.println("6. List students");
            System.out.println("7. Update student");
            System.out.println("8. Activate or deactivate student");
            System.out.println("9. Reports");
            System.out.println("0. Log out");
            switch (InputUtil.readChoice("Choose an option: ")) {
                case 1 -> addBook();
                case 2 -> updateBook();
                case 3 -> deleteBook();
                case 4 -> searchBooks();
                case 5 -> registerStudent();
                case 6 -> listStudents();
                case 7 -> updateStudent();
                case 8 -> changeStudentStatus();
                case 9 -> reportsMenu();
                case 0 -> running = false;
                default -> System.out.println("Please choose a valid option.");
            }
        }
        System.out.println("Logged out.");
    }

    private void studentMenu(Student student) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- Student ---");
            System.out.println("1. Search books");
            System.out.println("2. Borrow a book");
            System.out.println("3. Return a book");
            System.out.println("4. My borrowing history");
            System.out.println("0. Log out");
            switch (InputUtil.readChoice("Choose an option: ")) {
                case 1 -> searchBooks();
                case 2 -> borrowBook(student);
                case 3 -> returnBook(student);
                case 4 -> showHistory(student.getMemberId());
                case 0 -> running = false;
                default -> System.out.println("Please choose a valid option.");
            }
        }
        System.out.println("Logged out.");
    }

    private void addBook() {
        System.out.println("--- Add a book ---");
        String title = InputUtil.readLine("Title: ");
        String author = InputUtil.readLine("Author: ");
        String isbn = InputUtil.readLine("ISBN: ");
        String category = InputUtil.readLine("Category: ");
        Integer quantity = readRequiredInt("Quantity: ");
        if (quantity == null) {
            return;
        }
        int copies = quantity;
        attempt(() -> {
            Book saved = bookService.addBook(title, author, isbn, category, copies);
            System.out.printf(
                    "Book added. Id: %d, ISBN %s, copies: %d%n",
                    saved.getId(),
                    saved.getIsbn(),
                    saved.getQuantity());
        });
    }

    private void updateBook() {
        printBooks(bookService.search(""));
        Long id = readId("Book id to update: ");
        if (id == null) {
            return;
        }
        attempt(() -> {
            Book current = bookService.getBook(id);
            String title = orKeep(InputUtil.readLine("Title [" + current.getTitle() + "]: "), current.getTitle());
            String author = orKeep(InputUtil.readLine("Author [" + current.getAuthor() + "]: "), current.getAuthor());
            String isbn = orKeep(InputUtil.readLine("ISBN [" + current.getIsbn() + "]: "), current.getIsbn());
            String category = orKeep(InputUtil.readLine("Category [" + current.getCategory() + "]: "), current.getCategory());
            Integer quantity = readOptionalInt("Quantity [" + current.getQuantity() + "]: ", current.getQuantity());
            if (quantity == null) {
                return;
            }
            Book updated = bookService.updateBook(id, title, author, isbn, category, quantity);
            System.out.printf(
                    "Updated \"%s\". Quantity %d, available %d.%n",
                    updated.getTitle(),
                    updated.getQuantity(),
                    updated.getAvailable());
        });
    }

    private void deleteBook() {
        printBooks(bookService.search(""));
        Long id = readId("Book id to delete: ");
        if (id == null) {
            return;
        }
        String confirmation = InputUtil.readLine("Type DELETE to confirm: ");
        if (!"DELETE".equals(confirmation)) {
            System.out.println("Delete cancelled.");
            return;
        }
        attempt(() -> {
            bookService.deleteBook(id);
            System.out.println("Book deleted.");
        });
    }

    private void searchBooks() {
        String query = InputUtil.readLine("Search text (leave blank to list all): ");
        printBooks(bookService.search(query));
    }

    private void registerStudent() {
        System.out.println("--- Register a student ---");
        String name = InputUtil.readLine("Full name: ");
        String email = InputUtil.readLine("Email: ");
        String phone = InputUtil.readLine("Phone (optional): ");
        String username = InputUtil.readLine("Username: ");
        String password = InputUtil.readLine("Password: ");
        attempt(() -> {
            Student student = memberService.register(name, email, phone, username, password);
            System.out.printf(
                    "Student registered. Member id: %d, username: %s%n",
                    student.getMemberId(),
                    student.getUsername());
        });
    }

    private void listStudents() {
        printMembers(memberService.listAll());
    }

    private void updateStudent() {
        printMembers(memberService.listAll());
        Long id = readId("Member id to update: ");
        if (id == null) {
            return;
        }
        attempt(() -> {
            Member current = memberService.getMember(id);
            String name = orKeep(InputUtil.readLine("Name [" + current.getName() + "]: "), current.getName());
            String email = orKeep(InputUtil.readLine("Email [" + current.getEmail() + "]: "), current.getEmail());
            String currentPhone = current.getPhone() == null ? "" : current.getPhone();
            String phone = orKeep(InputUtil.readLine("Phone [" + currentPhone + "]: "), currentPhone);
            Member updated = memberService.update(id, name, email, phone);
            System.out.println("Updated member " + updated.getName() + ".");
        });
    }

    private void changeStudentStatus() {
        printMembers(memberService.listAll());
        Long id = readId("Member id: ");
        if (id == null) {
            return;
        }
        String choice = InputUtil.readLine("Type ACTIVE or INACTIVE: ");
        if (choice == null || (!"ACTIVE".equalsIgnoreCase(choice) && !"INACTIVE".equalsIgnoreCase(choice))) {
            System.out.println("Enter ACTIVE or INACTIVE.");
            return;
        }
        boolean active = "ACTIVE".equalsIgnoreCase(choice);
        attempt(() -> {
            Member updated = memberService.setActive(id, active);
            System.out.println(updated.getName() + " is now " + (updated.isActive() ? "active" : "inactive") + ".");
        });
    }

    private void reportsMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("--- Reports ---");
            System.out.println("1. Currently issued books");
            System.out.println("2. Overdue books");
            System.out.println("3. Member borrowing history");
            System.out.println("0. Back");
            switch (InputUtil.readChoice("Choose an option: ")) {
                case 1 -> printIssues(reportService.currentlyIssued());
                case 2 -> printIssues(reportService.overdueBooks());
                case 3 -> {
                    printMembers(memberService.listAll());
                    Long id = readId("Member id: ");
                    if (id != null) {
                        showHistory(id);
                    }
                }
                case 0 -> running = false;
                default -> System.out.println("Please choose a valid option.");
            }
        }
    }

    private void borrowBook(Student student) {
        String query = InputUtil.readLine("Search text (leave blank to list all): ");
        printBooks(bookService.search(query));
        Long bookId = readId("Book id to borrow: ");
        if (bookId == null) {
            return;
        }
        attempt(() -> {
            IssueRecord issue = issueService.borrowBook(student.getMemberId(), bookId);
            System.out.printf(
                    "Borrowed \"%s\". Due on %s. Loan id: %d%n",
                    issue.getBookTitle(),
                    issue.getDueDate(),
                    issue.getId());
        });
    }

    private void returnBook(Student student) {
        List<IssueRecord> openLoans = issueService.openLoansForMember(student.getMemberId());
        if (openLoans.isEmpty()) {
            System.out.println("You have no books to return.");
            return;
        }
        printIssues(openLoans);
        Long issueId = readId("Loan id to return: ");
        if (issueId == null) {
            return;
        }
        attempt(() -> {
            IssueRecord returned = issueService.returnBook(issueId, student.getMemberId());
            long lateDays = returned.lateDays(returned.getReturnDate());
            if (lateDays == 0) {
                System.out.printf("Returned \"%s\". Late fee: 0.00%n", returned.getBookTitle());
            } else {
                System.out.printf(
                        "Returned \"%s\". Overdue by %d day(s). Late fee: %.2f%n",
                        returned.getBookTitle(),
                        lateDays,
                        returned.getLateFee());
            }
        });
    }

    private void showHistory(long memberId) {
        attempt(() -> {
            memberService.getMember(memberId);
            List<IssueRecord> history = reportService.memberHistory(memberId);
            printIssues(history);
        });
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        System.out.printf("%-5s %-28s %-20s %-14s %-14s %8s %9s%n",
                "ID", "Title", "Author", "ISBN", "Category", "Qty", "Available");
        for (Book book : books) {
            System.out.printf("%-5d %-28s %-20s %-14s %-14s %8d %9d%n",
                    book.getId(),
                    clip(book.getTitle(), 28),
                    clip(book.getAuthor(), 20),
                    book.getIsbn(),
                    clip(book.getCategory(), 14),
                    book.getQuantity(),
                    book.getAvailable());
        }
    }

    private void printMembers(List<Member> members) {
        if (members.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        System.out.printf("%-5s %-22s %-16s %-26s %-14s %-8s%n",
                "ID", "Name", "Username", "Email", "Phone", "Status");
        for (Member member : members) {
            System.out.printf("%-5d %-22s %-16s %-26s %-14s %-8s%n",
                    member.getId(),
                    clip(member.getName(), 22),
                    clip(member.getUsername() == null ? "-" : member.getUsername(), 16),
                    clip(member.getEmail(), 26),
                    clip(member.getPhone() == null ? "-" : member.getPhone(), 14),
                    member.isActive() ? "Active" : "Inactive");
        }
    }

    private void printIssues(List<IssueRecord> issues) {
        if (issues.isEmpty()) {
            System.out.println("No records.");
            return;
        }
        LocalDate today = LocalDate.now();
        long overdue = issues.stream().filter(issue -> issue.isOverdue(today)).count();
        System.out.printf("%-5s %-24s %-16s %-12s %-12s %-12s %8s %-9s%n",
                "ID", "Book", "Member", "Issued", "Due", "Returned", "Fee", "Status");
        for (IssueRecord issue : issues) {
            String status;
            if (!issue.isOpen()) {
                status = "Returned";
            } else if (issue.isOverdue(today)) {
                status = "OVERDUE";
            } else {
                status = "On loan";
            }
            System.out.printf("%-5d %-24s %-16s %-12s %-12s %-12s %8.2f %-9s%n",
                    issue.getId(),
                    clip(issue.getBookTitle(), 24),
                    clip(issue.getMemberName(), 16),
                    issue.getIssueDate(),
                    issue.getDueDate(),
                    issue.getReturnDate() == null ? "-" : issue.getReturnDate().toString(),
                    issue.getLateFee(),
                    status);
        }
        System.out.printf("Late fees on this list: %.2f. Overdue right now: %d.%n",
                reportService.totalLateFees(issues),
                overdue);
    }

    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (LibraryException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private Long readId(String prompt) {
        String raw = InputUtil.readLine(prompt);
        if (raw == null || raw.isBlank()) {
            System.out.println("An id is required.");
            return null;
        }
        try {
            long id = Long.parseLong(raw);
            if (id <= 0) {
                System.out.println("Enter an id greater than 0.");
                return null;
            }
            return id;
        } catch (NumberFormatException exception) {
            System.out.println("Enter a numeric id.");
            return null;
        }
    }

    private Integer readRequiredInt(String prompt) {
        String raw = InputUtil.readLine(prompt);
        if (raw == null) {
            return null;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException exception) {
            System.out.println("Enter a whole number.");
            return null;
        }
    }

    private Integer readOptionalInt(String prompt, int current) {
        String raw = InputUtil.readLine(prompt);
        if (raw == null || raw.isBlank()) {
            return current;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException exception) {
            System.out.println("Enter a whole number.");
            return null;
        }
    }

    private String orKeep(String entered, String current) {
        if (entered == null || entered.isBlank()) {
            return current;
        }
        return entered;
    }

    private String clip(String value, int max) {
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max - 3) + "...";
    }
}
