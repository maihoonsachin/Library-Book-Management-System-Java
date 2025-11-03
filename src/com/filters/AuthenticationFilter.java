package com.filters;

import com.models.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        
        // Allow access to login page, CSS, JS, images, and other static resources
        if (path.startsWith("/login") || 
            path.startsWith("/css/") || 
            path.startsWith("/js/") || 
            path.startsWith("/images/") ||
            path.startsWith("/assets/") ||
            path.equals("/") ||
            path.endsWith(".css") ||
            path.endsWith(".js") ||
            path.endsWith(".jpg") ||
            path.endsWith(".png") ||
            path.endsWith(".gif") ||
            path.endsWith(".ico")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        User user = null;
        
        if (session != null) {
            user = (User) session.getAttribute("user");
        }

        if (user == null) {
            // User not logged in, redirect to login
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.jsp");
            return;
        }

        // Role-based access control
        String role = user.getRole();
        if (path.startsWith("/librarian_dashboard") || path.startsWith("/book") || 
            path.startsWith("/issue") || path.startsWith("/return")) {
            if (!"Librarian".equals(role)) {
                // Student trying to access librarian-only pages
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/student_dashboard.jsp");
                return;
            }
        }

        if (path.startsWith("/student_dashboard")) {
            if (!"Student".equals(role)) {
                // Librarian trying to access student-only pages
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/librarian_dashboard.jsp");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}

