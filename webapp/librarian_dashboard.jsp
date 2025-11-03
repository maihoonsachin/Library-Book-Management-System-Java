<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // Authentication check
    com.models.User user = (com.models.User) session.getAttribute("user");
    if (user == null || !"Librarian".equals(user.getRole())) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    // Initialize DAOs and load books if not already set
    if (request.getAttribute("books") == null) {
        com.dao.BookDAO bookDAO = com.util.DAOFactory.getBookDAO(application);
        java.util.List<com.models.Book> books = bookDAO.getAllBooks();
        request.setAttribute("books", books);
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Librarian Dashboard</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #f5f5f5;
        }
        .container {
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
        }
        .section {
            background: white;
            padding: 20px;
            margin-bottom: 20px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        .section h2 {
            color: #667eea;
            margin-bottom: 15px;
            border-bottom: 2px solid #667eea;
            padding-bottom: 10px;
        }
        .form-group {
            margin-bottom: 15px;
        }
        label {
            display: block;
            margin-bottom: 5px;
            color: #555;
            font-weight: 500;
        }
        input[type="text"], input[type="date"], select {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        button {
            padding: 10px 20px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            margin-right: 10px;
        }
        button:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(0,0,0,0.2);
        }
        .search-form {
            display: flex;
            gap: 10px;
        }
        .search-form input {
            flex: 1;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background: #667eea;
            color: white;
        }
        tr:hover {
            background: #f5f5f5;
        }
        .status-available {
            color: #4caf50;
            font-weight: bold;
        }
        .status-issued {
            color: #f44336;
            font-weight: bold;
        }
        .message {
            padding: 10px;
            border-radius: 5px;
            margin-bottom: 15px;
        }
        .success {
            background: #e8f5e9;
            color: #2e7d32;
            border: 1px solid #4caf50;
        }
        .error {
            background: #ffebee;
            color: #c62828;
            border: 1px solid #f44336;
        }
        .form-row {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 15px;
        }
        .form-inline {
            display: flex;
            gap: 10px;
        }
        .form-inline input {
            flex: 1;
        }
    </style>
</head>
<body>
    <jsp:include page="header.jsp"/>
    
    <div class="container">
        <c:if test="${not empty success}">
            <div class="message success">${success}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="message error">${error}</div>
        </c:if>

        <!-- Search Books -->
        <div class="section">
            <h2>Search Books</h2>
            <form method="post" action="book" class="search-form">
                <input type="hidden" name="action" value="search">
                <input type="text" name="query" placeholder="Search by title or author...">
                <button type="submit">Search</button>
                <button type="button" onclick="window.location.href='librarian_dashboard.jsp'">Show All</button>
            </form>
        </div>

        <!-- Add Book -->
        <div class="section">
            <h2>Add New Book</h2>
            <form method="post" action="book">
                <input type="hidden" name="action" value="add">
                <div class="form-row">
                    <div class="form-group">
                        <label for="id">Book ID:</label>
                        <input type="text" id="id" name="id" required>
                    </div>
                    <div class="form-group">
                        <label for="isbn">ISBN:</label>
                        <input type="text" id="isbn" name="isbn">
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="title">Title:</label>
                        <input type="text" id="title" name="title" required>
                    </div>
                    <div class="form-group">
                        <label for="author">Author:</label>
                        <input type="text" id="author" name="author" required>
                    </div>
                </div>
                <div class="form-group">
                    <label for="category">Category:</label>
                    <input type="text" id="category" name="category">
                </div>
                <button type="submit">Add Book</button>
            </form>
        </div>

        <!-- Issue Book -->
        <div class="section">
            <h2>Issue Book</h2>
            <form method="post" action="issue" class="form-inline">
                <input type="text" name="studentId" placeholder="Student ID" required>
                <input type="text" name="bookId" placeholder="Book ID" required>
                <button type="submit">Issue Book</button>
            </form>
        </div>

        <!-- Return Book -->
        <div class="section">
            <h2>Return Book</h2>
            <form method="post" action="return" class="form-inline">
                <input type="text" name="bookId" placeholder="Book ID" required>
                <button type="submit">Return Book</button>
            </form>
        </div>

        <!-- All Books Table -->
        <div class="section">
            <h2>All Books</h2>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Title</th>
                        <th>Author</th>
                        <th>ISBN</th>
                        <th>Category</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty books}">
                            <tr>
                                <td colspan="7" style="text-align: center;">No books found</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="book" items="${books}">
                                <tr>
                                    <td>${book.id}</td>
                                    <td>${book.title}</td>
                                    <td>${book.author}</td>
                                    <td>${book.isbn}</td>
                                    <td>${book.category}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${book.status eq 'Available'}">
                                                <span class="status-available">${book.status}</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status-issued">${book.status}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <form method="post" action="book" style="display: inline;">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="bookId" value="${book.id}">
                                            <button type="submit" onclick="return confirm('Are you sure you want to delete this book?')" style="padding: 5px 10px; background: #f44336; font-size: 12px;">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

    <jsp:include page="footer.jsp"/>
</body>
</html>

