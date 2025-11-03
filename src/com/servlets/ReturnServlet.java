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
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/return")
public class ReturnServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final double FINE_PER_DAY = 1.0;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String bookId = request.getParameter("bookId");

        if (bookId == null) {
            request.setAttribute("error", "Book ID is required");
            BookDAO bookDAO = DAOFactory.getBookDAO(getServletContext());
            List<Book> books = bookDAO.getAllBooks();
            request.setAttribute("books", books);
            request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);
            return;
        }

        BookDAO bookDAO = DAOFactory.getBookDAO(getServletContext());
        IssueDAO issueDAO = DAOFactory.getIssueDAO(getServletContext());

        IssueRecord record = issueDAO.findActiveIssueByBookId(bookId);
        if (record == null) {
            request.setAttribute("error", "No active issue record found for this book");
        } else {
            // Update book status to Available
            Book book = bookDAO.findBookById(bookId);
            if (book != null) {
                book.setStatus("Available");
                bookDAO.updateBook(book);
            }

            // Calculate fine if overdue
            LocalDate today = LocalDate.now();
            LocalDate dueDate = LocalDate.parse(record.getDueDate(), DATE_FORMATTER);
            double fine = 0.0;
            
            if (today.isAfter(dueDate)) {
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, today);
                fine = daysOverdue * FINE_PER_DAY;
                request.setAttribute("fine", String.format("Book is overdue by %d days. Fine: $%.2f", 
                        daysOverdue, fine));
            }

            // Update issue record with return date
            issueDAO.returnBook(record.getRecordId());

            request.setAttribute("success", "Book returned successfully" + 
                    (fine > 0 ? ". " + request.getAttribute("fine") : ""));
        }

        List<Book> books = bookDAO.getAllBooks();
        request.setAttribute("books", books);
        request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);
    }
}

