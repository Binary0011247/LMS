# Library Management System

A console application for a college library. An admin manages the catalogue and student accounts. Students search the catalogue, borrow books, and return them. The app stores a due date 14 days out and calculates a late fee when a book comes back late.

This is a single-user desktop-style program. It keeps all data in one SQLite file, so there is no database server to install.

## Features

- Admin and student login. Passwords are stored as SHA-256 hashes, never as plain text.
- Admin can add, update, delete, and search books (title, author, ISBN, category, quantity).
- Admin can register students and activate or deactivate their accounts.
- Students can search, borrow, and return books.
- A loan is due 14 days after the issue date. The late fee is 5.00 per overdue day. Returning on the due date costs nothing.
- Reports: books currently on loan, overdue loans, and one member's borrowing history.
- Input checks with clear error messages (duplicate ISBN, no copies left, deactivated account, and so on).
- On the first run the app creates the tables and a default admin account.

## Tech stack

- Java 17 (language level)
- Maven
- JDBC with SQLite (`library.db` in the working directory)
- JUnit 5 for service-layer tests

## Project layout

```text
src/main/java/com/library
├── Main.java                 starts the app and wires the layers
├── ui/ConsoleApp.java        menus
├── service/                  business rules (login, books, loans, reports)
├── dao/                      JDBC interfaces and implementations
├── model/                    Book, Member, IssueRecord, User / Admin / Student
├── util/                     database startup, passwords, validation, transactions
└── exception/                custom exceptions
src/main/resources/schema.sql
src/test/java/com/library/service
```

`User` is the shared login type. `Admin` and `Student` extend it. DAO interfaces hide the SQL from the services. Borrow and return run in one database transaction so the copy count and the loan row stay in sync.

## Setup and run

You need JDK 17 or newer and Maven.

```bash
mvn clean install
mvn exec:java
```

`mvn clean install` compiles the project and runs the tests. `mvn exec:java` starts the menu.

Default admin account (created once, when no admin exists yet):

```text
username: admin
password: admin123
```

Register a student from the admin menu, log out, then use student login. The database file `library.db` appears in the directory where you launched Maven. Delete that file if you want a fresh library.

## Sample console output

This session was run on 10 December 2026, so the due date is 24 December 2026 (14 days later). Typed input is shown after each prompt.

```text
===== Library Management System =====
Loans are due in 14 days. Late fee is 5.00 per day.
Default admin login: admin / admin123

1. Admin login
2. Student login
0. Exit
Choose an option: 1
Username: admin
Password: admin123
Welcome, admin (Administrator).

--- Admin ---
1. Add book
...
Choose an option: 1
--- Add a book ---
Title: Clean Code
Author: Robert C. Martin
ISBN: 978-0132350884
Category: Software
Quantity: 2
Book added. Id: 1, ISBN 9780132350884, copies: 2

Choose an option: 5
--- Register a student ---
Full name: Asha Rao
Email: asha@college.edu
Phone (optional): 9876543210
Username: asha
Password: secret1
Student registered. Member id: 1, username: asha

Choose an option: 0
Logged out.

Choose an option: 2
Username: asha
Password: secret1
Welcome, Asha Rao (asha).

--- Student ---
Choose an option: 2
Search text (leave blank to list all):
ID    Title                        Author               ISBN           Category            Qty Available
1     Clean Code                   Robert C. Martin     9780132350884  Software              2         2
Book id to borrow: 1
Borrowed "Clean Code". Due on 2026-12-24. Loan id: 1

Choose an option: 3
ID    Book                     Member           Issued       Due          Returned          Fee Status
1     Clean Code               Asha Rao         2026-12-10   2026-12-24   -                0.00 On loan
Loan id to return: 1
Returned "Clean Code". Late fee: 0.00
```

A return after the due date prints the overdue days and the fee. For example, a book due on 15 January and returned on 18 January costs 15.00 (3 days × 5.00). That rule is covered by the unit tests.

## Tests

```bash
mvn test
```

Eighteen JUnit 5 tests exercise the service layer against a temporary SQLite file (the console is not involved). They cover adding and searching books, duplicate ISBNs, stock rules, the 14-day due date, on-time and late returns, login, deactivated accounts, and the overdue report.

## Future improvements

- Salted password hashes (BCrypt) instead of a single SHA-256 digest
- A way for a student to change their password, and masked password entry
- Reservations when every copy is out
- Due-date reminders
- Fines recorded as payments, not only calculated at return
- Exporting reports to CSV
- A web interface, if the console demo needs to grow into a multi-user system
