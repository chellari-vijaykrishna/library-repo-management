package com.practice.library.service;

import com.practice.library.model.Book;
import com.practice.library.model.Borrower;
import com.practice.library.model.IssueRecord;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class LibraryStore {
    private final List<Book> books = new ArrayList<>();
    private final List<Borrower> borrowers = new ArrayList<>();
    private final List<IssueRecord> issueRecords = new ArrayList<>();
    private int nextBookId = 1;
    private int nextBorrowerId = 1;
    private int nextIssueId = 1;

    public LibraryStore() { loadSampleData(); }

    private void loadSampleData() {
        addBook("Effective Java", "Joshua Bloch", "Java", "Book", "9780134685991", 2018);
        addBook("Java: The Complete Reference", "Herbert Schildt", "Java", "Book", "9781260440232", 2021);
        addBook("Head First Java", "Kathy Sierra", "Java", "Book", "9780596009205", 2005);
        addBook("Spring in Action", "Craig Walls", "Spring Boot", "Book", "9781617297571", 2022);
        addBook("Spring Boot Up & Running", "Mark Heckler", "Spring Boot", "Book", "9781492076988", 2021);
        addBook("Learning Python", "Mark Lutz", "Python", "Book", "9781449355739", 2013);
        addBook("Python Crash Course", "Eric Matthes", "Python", "Book", "9781718502703", 2023);
        addBook("Clean Code", "Robert C. Martin", "Software Engineering", "Book", "9780132350884", 2008);
        addBook("The Pragmatic Programmer", "David Thomas", "Software Engineering", "Book", "9780135957059", 2019);
        addBook("Design Patterns", "Erich Gamma et al.", "Software Engineering", "Book", "9780201633610", 1994);
        addBook("Database System Concepts", "Abraham Silberschatz", "Database", "Book", "9780078022159", 2019);
        addBook("SQL Queries for Mere Mortals", "John Viescas", "Database", "Book", "9780134858333", 2018);
        addBook("Linux Pocket Guide", "Daniel J. Barrett", "Linux", "Book", "9781491927571", 2021);
        addBook("The Linux Command Line", "William Shotts", "Linux", "Book", "9781593279523", 2019);
        addBook("Docker Deep Dive", "Nigel Poulton", "DevOps", "Book", "9781521822807", 2020);
        addBook("Kubernetes Up & Running", "Kelsey Hightower", "DevOps", "Book", "9781098110208", 2022);
        addBook("Jenkins: The Definitive Guide", "John Ferguson Smart", "DevOps", "Book", "9781449305352", 2011);
        addBook("Computer Networking", "James Kurose", "Networking", "Book", "9780136681557", 2021);
        addBook("Operating System Concepts", "Abraham Silberschatz", "Operating Systems", "Book", "9781119800361", 2021);
        addBook("Introduction to Algorithms", "Thomas H. Cormen", "Algorithms", "Book", "9780262046305", 2022);
        addBook("Tech Today - December", "Editorial Team", "Technology", "Magazine", "MAG-2026-12", 2026);
        addBook("Science Monthly - November", "Editorial Team", "Science", "Magazine", "MAG-2026-11", 2026);
        addBook("Journal of Computer Science", "Research Editorial Board", "Research", "Journal", "JRN-2026-01", 2026);
        addBook("Annual Library Report", "Library Committee", "Reference", "Reference Material", "REF-2026-01", 2026);

        addBorrower("Aarav Kumar", "aarav@example.com", "9876500001");
        addBorrower("Priya Sharma", "priya@example.com", "9876500002");
        addBorrower("Rahul Reddy", "rahul@example.com", "9876500003");
    }

    public synchronized Book addBook(String title, String author, String category,
                                      String materialType, String isbn, int year) {
        Book book = new Book(nextBookId++, title, author, category, materialType, isbn, year);
        books.add(book);
        return book;
    }

    public synchronized boolean updateBook(int id, String title, String author, String category,
                                           String materialType, String isbn, int year) {
        Optional<Book> match = findBook(id);
        if (match.isEmpty()) return false;
        Book b = match.get();
        b.setTitle(title); b.setAuthor(author); b.setCategory(category);
        b.setMaterialType(materialType); b.setIsbn(isbn); b.setPublishedYear(year);
        return true;
    }

    public synchronized boolean deleteBook(int id) {
        Optional<Book> book = findBook(id);
        if (book.isEmpty() || !book.get().isAvailable()) return false;
        return books.remove(book.get());
    }

    public synchronized Optional<Book> findBook(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst();
    }

    public synchronized List<Book> getBooks() {
        return books.stream().sorted(Comparator.comparing(Book::getId)).toList();
    }

    public synchronized List<Book> searchBooks(String query, String category) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String c = category == null ? "" : category.trim();
        return books.stream()
                .filter(b -> c.isEmpty() || b.getCategory().equalsIgnoreCase(c))
                .filter(b -> q.isEmpty()
                        || b.getTitle().toLowerCase(Locale.ROOT).contains(q)
                        || b.getAuthor().toLowerCase(Locale.ROOT).contains(q)
                        || b.getIsbn().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public synchronized Borrower addBorrower(String name, String email, String phone) {
        Borrower borrower = new Borrower(nextBorrowerId++, name, email, phone);
        borrowers.add(borrower);
        return borrower;
    }

    public synchronized List<Borrower> getBorrowers() { return List.copyOf(borrowers); }

    public synchronized Optional<Borrower> findBorrower(int id) {
        return borrowers.stream().filter(b -> b.getId() == id).findFirst();
    }

    public synchronized IssueRecord issueBook(int bookId, int borrowerId, LocalDate dueDate) {
        Book book = findBook(bookId).orElseThrow(() -> new IllegalArgumentException("Book not found."));
        findBorrower(borrowerId).orElseThrow(() -> new IllegalArgumentException("Borrower not found."));
        if (!book.isAvailable()) throw new IllegalStateException("This book is already issued.");
        if (dueDate == null || dueDate.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Due date must be today or a future date.");

        book.setAvailable(false);
        IssueRecord record = new IssueRecord(nextIssueId++, bookId, borrowerId,
                LocalDate.now(), dueDate);
        issueRecords.add(record);
        return record;
    }

    public synchronized boolean returnBook(int issueId) {
        Optional<IssueRecord> record = issueRecords.stream()
                .filter(r -> r.getId() == issueId && !r.isReturned()).findFirst();
        if (record.isEmpty()) return false;
        record.get().markReturned(LocalDate.now());
        findBook(record.get().getBookId()).ifPresent(b -> b.setAvailable(true));
        return true;
    }

    public synchronized List<IssueRecord> getIssueRecords() { return List.copyOf(issueRecords); }
    public synchronized long getAvailableCount() { return books.stream().filter(Book::isAvailable).count(); }
    public synchronized long getIssuedCount() { return books.size() - getAvailableCount(); }
    public synchronized long getActiveIssueCount() { return issueRecords.stream().filter(r -> !r.isReturned()).count(); }
    public synchronized List<String> getCategories() {
        return books.stream().map(Book::getCategory).distinct().sorted().toList();
    }
}
