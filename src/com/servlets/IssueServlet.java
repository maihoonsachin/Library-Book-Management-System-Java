package com.servlets;

import com.dao.BookDAO;
import com.dao.IssueDAO;
import com.models.Book;
import com.models.IssueRecord;
import com.util.DAOFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@WebServlet("/issue")
public class IssueServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentId = request.getParameter("studentId");
        String bookId = request.getParameter("bookId");

        if (studentId == null || bookId == null) {
            request.setAttribute("error", "Student ID and Book ID are required");
            BookDAO bookDAO = DAOFactory.getBookDAO(getServletContext());
            List<Book> books = bookDAO.getAllBooks();
            request.setAttribute("books", books);
            request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);
            return;
        }

        BookDAO bookDAO = DAOFactory.getBookDAO(getServletContext());
        IssueDAO issueDAO = DAOFactory.getIssueDAO(getServletContext());

        Book book = bookDAO.findBookById(bookId);
        if (book == null) {
            request.setAttribute("error", "Book not found");
        } else if (!"Available".equals(book.getStatus())) {
            request.setAttribute("error", "Book is not available");
        } else {
            // Update book status
            book.setStatus("Issued");
            bookDAO.updateBook(book);

            // Create issue record
            String recordId = UUID.randomUUID().toString();
            LocalDate today = LocalDate.now();
            LocalDate dueDate = today.plusDays(14);

            IssueRecord record = new IssueRecord(recordId, bookId, studentId, 
                    today.toString(), dueDate.toString(), null);
            issueDAO.issueBook(record);

            request.setAttribute("success", "Book issued successfully");
        }

        List<Book> books = bookDAO.getAllBooks();
        request.setAttribute("books", books);
        request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);
    }
}

