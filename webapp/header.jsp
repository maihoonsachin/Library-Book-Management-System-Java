<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<header style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; box-shadow: 0 2px 5px rgba(0,0,0,0.1);">
    <div style="display: flex; justify-content: space-between; align-items: center; max-width: 1200px; margin: 0 auto;">
        <h1 style="margin: 0;">Library Management System</h1>
        <div style="display: flex; align-items: center; gap: 20px;">
            <span>Welcome, <c:out value="${sessionScope.user.username}"/> (<c:out value="${sessionScope.user.role}"/>)</span>
            <a href="logout" style="color: white; text-decoration: none; padding: 8px 15px; background: rgba(255,255,255,0.2); border-radius: 5px; transition: background 0.3s;">Logout</a>
        </div>
    </div>
</header>

