package com.dao;

import com.models.Book;
import com.models.Books;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookDAO {
    private static final String BOOKS_XML_PATH = "WEB-INF/data/books.xml";
    private File booksFile;
    private String realPath;

    public BookDAO() {
        String path = getClass().getClassLoader().getResource("").getPath();
        if (path == null || path.isEmpty()) {
            path = System.getProperty("user.dir");
        }
        String basePath = path.replace("WEB-INF/classes", "");
        booksFile = new File(basePath, BOOKS_XML_PATH);
        booksFile.getParentFile().mkdirs();
    }

    public void setBooksFilePath(String realPath) {
        this.realPath = realPath;
        if (realPath != null) {
            booksFile = new File(realPath, BOOKS_XML_PATH);
            booksFile.getParentFile().mkdirs();
        }
    }

    public void addBook(Book book) {
        try {
            Books books = loadBooks();
            if (books.getBooks() == null) {
                books.setBooks(new ArrayList<>());
            }
            books.getBooks().add(book);
            saveBooks(books);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateBook(Book updatedBook) {
        try {
            Books books = loadBooks();
            if (books.getBooks() != null) {
                for (int i = 0; i < books.getBooks().size(); i++) {
                    if (books.getBooks().get(i).getId().equals(updatedBook.getId())) {
                        books.getBooks().set(i, updatedBook);
                        break;
                    }
                }
                saveBooks(books);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteBook(String bookId) {
        try {
            Books books = loadBooks();
            if (books.getBooks() != null) {
                books.setBooks(books.getBooks().stream()
                    .filter(book -> !book.getId().equals(bookId))
                    .collect(Collectors.toList()));
                saveBooks(books);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Book findBookById(String bookId) {
        try {
            Books books = loadBooks();
            if (books.getBooks() != null) {
                for (Book book : books.getBooks()) {
                    if (book.getId().equals(bookId)) {
                        return book;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Book> searchBooks(String query) {
        List<Book> results = new ArrayList<>();
        try {
            Books books = loadBooks();
            if (books.getBooks() != null && query != null && !query.trim().isEmpty()) {
                String lowerQuery = query.toLowerCase();
                for (Book book : books.getBooks()) {
                    if ((book.getTitle() != null && book.getTitle().toLowerCase().contains(lowerQuery)) ||
                        (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(lowerQuery))) {
                        results.add(book);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    public List<Book> getAllBooks() {
        try {
            Books books = loadBooks();
            return books.getBooks() != null ? books.getBooks() : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private Books loadBooks() throws JAXBException {
        if (!booksFile.exists()) {
            return new Books();
        }
        JAXBContext jaxbContext = JAXBContext.newInstance(Books.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        return (Books) unmarshaller.unmarshall(booksFile);
    }

    private void saveBooks(Books books) throws JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(Books.class);
        Marshaller marshaller = jaxbContext.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(books, booksFile);
    }
}

