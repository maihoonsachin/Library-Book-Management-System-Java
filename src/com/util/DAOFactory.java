package com.util;

import com.dao.BookDAO;
import com.dao.IssueDAO;
import com.dao.UserDAO;
import jakarta.servlet.ServletContext;

public class DAOFactory {
    
    public static UserDAO getUserDAO(ServletContext context) {
        UserDAO dao = new UserDAO();
        if (context != null) {
            String realPath = context.getRealPath("/");
            dao.setUsersFilePath(realPath);
        }
        return dao;
    }
    
    public static BookDAO getBookDAO(ServletContext context) {
        BookDAO dao = new BookDAO();
        if (context != null) {
            String realPath = context.getRealPath("/");
            dao.setBooksFilePath(realPath);
        }
        return dao;
    }
    
    public static IssueDAO getIssueDAO(ServletContext context) {
        IssueDAO dao = new IssueDAO();
        if (context != null) {
            String realPath = context.getRealPath("/");
            dao.setIssuedFilePath(realPath);
        }
        return dao;
    }
}

