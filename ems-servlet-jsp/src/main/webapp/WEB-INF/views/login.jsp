<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="auth-body">
<div class="auth-card" id="loginCard">
    <h1>Employee Management</h1>
    <p class="subtitle">Sign in to manage employees and departments</p>

    <c:if test="${param.loggedOut == 'true'}">
        <div class="alert alert-info">You have been logged out.</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login" class="stack-form">
        <label for="username">Username</label>
        <input id="username" name="username" type="text" required autofocus placeholder="admin or user">

        <label for="password">Password</label>
        <input id="password" name="password" type="password" required placeholder="Enter password">

        <button type="submit" class="btn btn-primary btn-block">Sign In</button>
    </form>
</div>
</body>
</html>
