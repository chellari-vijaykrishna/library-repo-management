package com.practice.library.web;

import com.practice.library.model.Book;
import com.practice.library.model.Borrower;
import com.practice.library.model.IssueRecord;
import com.practice.library.service.LibraryStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/library")
public class LibraryServlet extends HttpServlet {
    private LibraryStore store;

    @Override
    public void init() {
        store = new LibraryStore();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String q = request.getParameter("q");
        String category = request.getParameter("category");

        request.setAttribute("books", store.searchBooks(q, category));
        request.setAttribute("allBooks", store.getBooks());
        request.setAttribute("borrowers", store.getBorrowers());
        request.setAttribute("issues", store.getIssueRecords());
        request.setAttribute("categories", store.getCategories());
        request.setAttribute("totalBooks", store.getBooks().size());
        request.setAttribute("availableBooks", store.getAvailableCount());
        request.setAttribute("issuedBooks", store.getIssuedCount());
        request.setAttribute("borrowerCount", store.getBorrowers().size());
        request.setAttribute("query", q == null ? "" : q);
        request.setAttribute("selectedCategory", category == null ? "" : category);
        request.setAttribute("today", LocalDate.now());
        request.getRequestDispatcher("/WEB-INF/views/library.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "addBook" -> store.addBook(required(request, "title"), required(request, "author"),
                        required(request, "category"), required(request, "materialType"),
                        required(request, "isbn"), Integer.parseInt(required(request, "year")));
                case "updateBook" -> {
                    boolean updated = store.updateBook(Integer.parseInt(required(request, "id")),
                            required(request, "title"), required(request, "author"),
                            required(request, "category"), required(request, "materialType"),
                            required(request, "isbn"), Integer.parseInt(required(request, "year")));
                    if (!updated) throw new IllegalArgumentException("Book not found.");
                }
                case "deleteBook" -> {
                    boolean deleted = store.deleteBook(Integer.parseInt(required(request, "id")));
                    if (!deleted) throw new IllegalStateException("Book not found or currently issued.");
                }
                case "addBorrower" -> store.addBorrower(required(request, "name"),
                        required(request, "email"), required(request, "phone"));
                case "issueBook" -> store.issueBook(Integer.parseInt(required(request, "bookId")),
                        Integer.parseInt(required(request, "borrowerId")),
                        LocalDate.parse(required(request, "dueDate")));
                case "returnBook" -> {
                    boolean returned = store.returnBook(Integer.parseInt(required(request, "issueId")));
                    if (!returned) throw new IllegalStateException("Issue record not found or already returned.");
                }
                default -> throw new IllegalArgumentException("Unknown action.");
            }
            request.getSession().setAttribute("flash", "Action completed successfully.");
        } catch (RuntimeException ex) {
            request.getSession().setAttribute("error", ex.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/library");
    }

    private String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required.");
        return value.trim();
    }
}
