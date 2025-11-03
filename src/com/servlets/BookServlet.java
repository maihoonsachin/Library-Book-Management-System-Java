package com.servlets;

import com.dao.BookDAO;
import com.models.Book;
import com.util.DAOFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/book")
public class BookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        BookDAO bookDAO = DAOFactory.getBookDAO(getServletContext());

        if ("add".equals(action)) {
            String id = request.getParameter("id");
            String title = request.getParameter("title");
            String author = request.getParameter("author");
            String isbn = request.getParameter("isbn");
            String category = request.getParameter("category");

            if (id != null && title != null && author != null) {
                Book book = new Book(id, title, author, isbn, category, "Available");
                bookDAO.addBook(book);
                request.setAttribute("success", "Book added successfully");
            } else {
                request.setAttribute("error", "Book ID, title, and author are required");
            }
            
            List<Book> books = bookDAO.getAllBooks();
            request.setAttribute("books", books);
            request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);

        } else if ("delete".equals(action)) {
            String bookId = request.getParameter("bookId");
            if (bookId != null) {
                bookDAO.deleteBook(bookId);
                request.setAttribute("success", "Book deleted successfully");
            }
            
            List<Book> books = bookDAO.getAllBooks();
            request.setAttribute("books", books);
            request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);

        } else if ("search".equals(action)) {
            String query = request.getParameter("query");
            List<Book> searchResults;
            
            if (query != null && !query.trim().isEmpty()) {
                searchResults = bookDAO.searchBooks(query);
            } else {
                searchResults = bookDAO.getAllBooks();
            }
            
            request.setAttribute("books", searchResults);
            request.getRequestDispatcher("librarian_dashboard.jsp").forward(request, response);

        } else {
            response.sendRedirect("librarian_dashboard.jsp");
        }
    }
}

