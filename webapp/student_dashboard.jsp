<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // Authentication check
    com.models.User user = (com.models.User) session.getAttribute("user");
    if (user == null || !"Student".equals(user.getRole())) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    // Load student's issued books
    com.dao.IssueDAO issueDAO = com.util.DAOFactory.getIssueDAO(application);
    com.dao.BookDAO bookDAO = com.util.DAOFactory.getBookDAO(application);
    java.util.List<com.models.IssueRecord> issueRecords = issueDAO.findBooksByStudent(user.getUserId());
    
    // Get book details for each issue record
    java.util.List<java.util.Map<String, Object>> myBooks = new java.util.ArrayList<>();
    for (com.models.IssueRecord record : issueRecords) {
        com.models.Book book = bookDAO.findBookById(record.getBookId());
        if (book != null) {
            java.util.Map<String, Object> bookInfo = new java.util.HashMap<>();
            bookInfo.put("book", book);
            bookInfo.put("record", record);
            myBooks.add(bookInfo);
        }
    }
    request.setAttribute("myBooks", myBooks);
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Dashboard</title>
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
        .welcome {
            font-size: 18px;
            color: #555;
            margin-bottom: 20px;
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
        .returned {
            color: #999;
            font-style: italic;
        }
        .overdue {
            color: #f44336;
            font-weight: bold;
        }
    </style>
</head>
<body>
    <jsp:include page="header.jsp"/>
    
    <div class="container">
        <div class="section">
            <div class="welcome">
                Welcome, <strong>${sessionScope.user.username}</strong>!
            </div>
        </div>

        <div class="section">
            <h2>My Issued Books</h2>
            <table>
                <thead>
                    <tr>
                        <th>Book ID</th>
                        <th>Title</th>
                        <th>Author</th>
                        <th>Issue Date</th>
                        <th>Due Date</th>
                        <th>Return Date</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty myBooks}">
                            <tr>
                                <td colspan="7" style="text-align: center;">No books issued</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="item" items="${myBooks}">
                                <c:set var="book" value="${item.book}"/>
                                <c:set var="record" value="${item.record}"/>
                                <tr class="${not empty record.returnDate ? 'returned' : ''}">
                                    <td>${book.id}</td>
                                    <td>${book.title}</td>
                                    <td>${book.author}</td>
                                    <td>${record.issueDate}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${empty record.returnDate}">
                                                <c:set var="dueDate" value="${record.dueDate}"/>
                                                <c:if test="${dueDate lt today}">
                                                    <span class="overdue">${record.dueDate} (Overdue)</span>
                                                </c:if>
                                                <c:if test="${dueDate ge today}">
                                                    ${record.dueDate}
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>
                                                ${record.dueDate}
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>${empty record.returnDate ? 'Not returned' : record.returnDate}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty record.returnDate}">
                                                <span style="color: #4caf50;">Returned</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color: #2196f3;">Issued</span>
                                            </c:otherwise>
                                        </c:choose>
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

