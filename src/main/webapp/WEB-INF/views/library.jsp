<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.practice.library.model.Book,com.practice.library.model.Borrower,com.practice.library.model.IssueRecord" %>
<%@ page import="java.util.List,java.time.LocalDate" %>
<%
    String flash = (String) session.getAttribute("flash");
    String error = (String) session.getAttribute("error");
    session.removeAttribute("flash");
    session.removeAttribute("error");
    List<Book> books = (List<Book>) request.getAttribute("books");
    List<Book> allBooks = (List<Book>) request.getAttribute("allBooks");
    List<Borrower> borrowers = (List<Borrower>) request.getAttribute("borrowers");
    List<IssueRecord> issues = (List<IssueRecord>) request.getAttribute("issues");
    List<String> categories = (List<String>) request.getAttribute("categories");
    String context = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Central Library | Management Portal</title>
    <link rel="stylesheet" href="<%= context %>/assets/style.css">
</head>
<body>
<header class="topbar">
    <div><div class="eyebrow">KNOWLEDGE • COMMUNITY • DISCOVERY</div><h1>Central Library</h1></div>
    <div class="location">📍 12 Knowledge Park, Madhapur, Hyderabad, Telangana 500081<br>
        <span>Mon–Sat: 9:00 AM – 8:00 PM · +91 40 4000 2026</span></div>
</header>
<main class="container">
    <% if (flash != null) { %><div class="notice success"><%= flash %></div><% } %>
    <% if (error != null) { %><div class="notice error"><%= error %></div><% } %>

    <section class="intro">
        <div><p class="eyebrow">LIBRARY OVERVIEW</p><h2>Your knowledge hub</h2>
            <p>Browse books, magazines, journals and reference materials. Manage borrowing from one place.</p></div>
        <div class="open-pill">● Library information</div>
    </section>

    <section class="stats">
        <div class="stat"><span>Total materials</span><strong><%= request.getAttribute("totalBooks") %></strong></div>
        <div class="stat"><span>Available</span><strong><%= request.getAttribute("availableBooks") %></strong></div>
        <div class="stat"><span>Currently issued</span><strong><%= request.getAttribute("issuedBooks") %></strong></div>
        <div class="stat"><span>Registered borrowers</span><strong><%= request.getAttribute("borrowerCount") %></strong></div>
    </section>

    <section class="panel">
        <div class="section-head"><div><p class="eyebrow">COLLECTION</p><h2>Library materials</h2></div>
            <span class="muted"><%= books.size() %> result(s)</span></div>
        <form class="filters" method="get" action="<%= context %>/library">
            <input name="q" placeholder="Search title, author or ISBN..." value="<%= request.getAttribute("query") %>">
            <select name="category"><option value="">All categories</option>
                <% for (String c : categories) { %>
                    <option value="<%= c %>" <%= c.equals(request.getAttribute("selectedCategory")) ? "selected" : "" %>><%= c %></option>
                <% } %>
            </select><button>Search</button><a class="button secondary" href="<%= context %>/library">Clear</a>
        </form>
        <div class="table-wrap"><table><thead><tr><th>Material</th><th>Author / Creator</th><th>Category</th><th>Type</th><th>Year</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
            <% for (Book b : books) { %>
                <tr><td><strong><%= b.getTitle() %></strong><small>ISBN: <%= b.getIsbn() %> · ID: <%= b.getId() %></small></td>
                    <td><%= b.getAuthor() %></td><td><span class="tag"><%= b.getCategory() %></span></td>
                    <td><%= b.getMaterialType() %></td><td><%= b.getPublishedYear() %></td>
                    <td><span class="status <%= b.isAvailable() ? "available" : "issued" %>"><%= b.isAvailable() ? "Available" : "Issued" %></span></td>
                    <td><div class="actions">
                        <button type="button" class="small secondary" onclick="editBook(<%= b.getId() %>,'<%= js(b.getTitle()) %>','<%= js(b.getAuthor()) %>','<%= js(b.getCategory()) %>','<%= js(b.getMaterialType()) %>','<%= js(b.getIsbn()) %>',<%= b.getPublishedYear() %>)">Edit</button>
                        <form method="post" action="<%= context %>/library" onsubmit="return confirm('Delete this material?')">
                            <input type="hidden" name="action" value="deleteBook"><input type="hidden" name="id" value="<%= b.getId() %>">
                            <button class="small danger" <%= b.isAvailable() ? "" : "disabled" %>>Delete</button>
                        </form>
                    </div></td></tr>
            <% } %>
            <% if (books.isEmpty()) { %><tr><td colspan="7" class="empty">No materials match your search.</td></tr><% } %>
            </tbody></table></div>
    </section>

    <section class="two-col">
        <div class="panel">
            <p class="eyebrow">CATALOGUE MANAGEMENT</p><h2 id="bookFormTitle">Add a material</h2>
            <form method="post" action="<%= context %>/library" class="form-grid" id="bookForm">
                <input type="hidden" name="action" value="addBook" id="bookAction">
                <input type="hidden" name="id" id="bookId">
                <label>Title<input name="title" id="title" required></label>
                <label>Author / Creator<input name="author" id="author" required></label>
                <label>Category<input name="category" id="category" placeholder="e.g. Java, DevOps" required></label>
                <label>Material type<select name="materialType" id="materialType"><option>Book</option><option>Magazine</option><option>Journal</option><option>Reference Material</option><option>Newspaper</option><option>DVD / Media</option></select></label>
                <label>ISBN / Reference code<input name="isbn" id="isbn" required></label>
                <label>Published year<input type="number" name="year" id="year" min="1000" max="2100" value="2026" required></label>
                <div class="form-actions"><button id="saveBook">Save material</button><button type="button" class="secondary" onclick="resetBookForm()">Clear</button></div>
            </form>
        </div>
        <div class="panel">
            <p class="eyebrow">MEMBER SERVICES</p><h2>Register a borrower</h2>
            <form method="post" action="<%= context %>/library" class="form-grid">
                <input type="hidden" name="action" value="addBorrower">
                <label>Full name<input name="name" required></label>
                <label>Email address<input type="email" name="email" required></label>
                <label>Phone number<input name="phone" required></label>
                <div class="form-actions"><button>Register borrower</button></div>
            </form>
            <h3 class="subheading">Registered borrowers</h3>
            <div class="borrower-list">
                <% for (Borrower br : borrowers) { %><div><strong><%= br.getName() %></strong><small><%= br.getEmail() %> · <%= br.getPhone() %></small></div><% } %>
            </div>
        </div>
    </section>

    <section class="two-col">
        <div class="panel">
            <p class="eyebrow">CIRCULATION DESK</p><h2>Issue a material</h2>
            <form method="post" action="<%= context %>/library" class="form-grid">
                <input type="hidden" name="action" value="issueBook">
                <label>Available material<select name="bookId" required>
                    <% for (Book b : allBooks) if (b.isAvailable()) { %><option value="<%= b.getId() %>"><%= b.getTitle() %> (ID <%= b.getId() %>)</option><% } %>
                </select></label>
                <label>Borrower<select name="borrowerId" required>
                    <% for (Borrower br : borrowers) { %><option value="<%= br.getId() %>"><%= br.getName() %></option><% } %>
                </select></label>
                <label>Due date<input type="date" name="dueDate" min="<%= LocalDate.now() %>" value="<%= LocalDate.now().plusDays(14) %>" required></label>
                <div class="form-actions"><button <%= borrowers.isEmpty() ? "disabled" : "" %>>Issue material</button></div>
            </form>
        </div>
        <div class="panel">
            <p class="eyebrow">CIRCULATION HISTORY</p><h2>Issued materials</h2>
            <div class="issue-list">
                <% boolean anyActive = false; for (IssueRecord ir : issues) if (!ir.isReturned()) {
                    anyActive = true;
                    Book ib = allBooks.stream().filter(x -> x.getId() == ir.getBookId()).findFirst().orElse(null);
                    Borrower borrower = borrowers.stream().filter(x -> x.getId() == ir.getBorrowerId()).findFirst().orElse(null);
                %>
                    <div class="issue-item"><div><strong><%= ib == null ? "Unknown material" : ib.getTitle() %></strong>
                        <small>Borrower: <%= borrower == null ? "Unknown" : borrower.getName() %> · Due: <%= ir.getDueDate() %></small></div>
                        <form method="post" action="<%= context %>/library"><input type="hidden" name="action" value="returnBook"><input type="hidden" name="issueId" value="<%= ir.getId() %>"><button class="small">Return</button></form></div>
                <% } if (!anyActive) { %><p class="muted">No materials are currently issued.</p><% } %>
            </div>
        </div>
    </section>
    <footer>Central Library · Practice project · Data is stored in memory only</footer>
</main>
<script>
function editBook(id,title,author,category,type,isbn,year) {
    document.getElementById('bookFormTitle').textContent='Edit material #' + id;
    document.getElementById('bookAction').value='updateBook';
    document.getElementById('bookId').value=id;
    document.getElementById('title').value=title;
    document.getElementById('author').value=author;
    document.getElementById('category').value=category;
    document.getElementById('materialType').value=type;
    document.getElementById('isbn').value=isbn;
    document.getElementById('year').value=year;
    document.getElementById('saveBook').textContent='Update material';
    document.getElementById('bookForm').scrollIntoView({behavior:'smooth'});
}
function resetBookForm() {
    document.getElementById('bookForm').reset();
    document.getElementById('bookAction').value='addBook';
    document.getElementById('bookId').value='';
    document.getElementById('bookFormTitle').textContent='Add a material';
    document.getElementById('saveBook').textContent='Save material';
}
</script>
</body></html>
<%!
    private String js(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("'", "\\'").replace("\r", " ").replace("\n", " ");
    }
%>
