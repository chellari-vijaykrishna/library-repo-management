package com.practice.library.service;

import com.practice.library.model.Book;
import com.practice.library.model.IssueRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryStoreTest {
    private LibraryStore store;

    @BeforeEach
    void setUp() {
        store = new LibraryStore();
    }

    @Test
    void sampleCatalogueContainsAtLeastTwentyMaterials() {
        assertTrue(store.getBooks().size() >= 20);
    }

    @Test
    void canSearchBooksByTitle() {
        assertTrue(store.searchBooks("Effective Java", "").stream()
                .anyMatch(book -> book.getTitle().equals("Effective Java")));
    }

    @Test
    void canFilterByCategory() {
        assertFalse(store.searchBooks("", "DevOps").isEmpty());
        assertTrue(store.searchBooks("", "DevOps").stream()
                .allMatch(book -> book.getCategory().equals("DevOps")));
    }

    @Test
    void canAddAndFindBook() {
        Book added = store.addBook("Test Driven Java", "Test Author",
                "Java", "Book", "TEST-001", 2026);
        assertEquals("Test Driven Java", store.findBook(added.getId()).orElseThrow().getTitle());
    }

    @Test
    void issuingBookChangesAvailabilityAndReturnRestoresIt() {
        Book book = store.getBooks().get(0);
        int borrowerId = store.getBorrowers().get(0).getId();

        IssueRecord issue = store.issueBook(book.getId(), borrowerId, LocalDate.now().plusDays(7));
        assertFalse(book.isAvailable());
        assertEquals(1, store.getActiveIssueCount());

        assertTrue(store.returnBook(issue.getId()));
        assertTrue(book.isAvailable());
        assertEquals(0, store.getActiveIssueCount());
    }

    @Test
    void cannotIssueSameBookTwice() {
        Book book = store.getBooks().get(0);
        int borrowerId = store.getBorrowers().get(0).getId();
        store.issueBook(book.getId(), borrowerId, LocalDate.now().plusDays(7));

        assertThrows(IllegalStateException.class,
                () -> store.issueBook(book.getId(), borrowerId, LocalDate.now().plusDays(7)));
    }

    @Test
    void cannotDeleteAnIssuedBook() {
        Book book = store.getBooks().get(0);
        int borrowerId = store.getBorrowers().get(0).getId();
        store.issueBook(book.getId(), borrowerId, LocalDate.now().plusDays(7));

        assertFalse(store.deleteBook(book.getId()));
    }

    @Test
    void cannotReturnSameIssueTwice() {
        Book book = store.getBooks().get(0);
        int borrowerId = store.getBorrowers().get(0).getId();
        IssueRecord issue = store.issueBook(book.getId(), borrowerId, LocalDate.now().plusDays(7));

        assertTrue(store.returnBook(issue.getId()));
        assertFalse(store.returnBook(issue.getId()));
    }
}
