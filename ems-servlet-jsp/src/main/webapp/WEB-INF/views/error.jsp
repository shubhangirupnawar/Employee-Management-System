<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Error - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<main class="container narrow">
    <div class="card">
        <h1><c:out value="${empty errorTitle ? 'Request Error' : errorTitle}"/></h1>
        <p><c:out value="${empty errorMessage ? (empty pageContext.exception ? 'An unexpected error occurred.' : pageContext.exception.message) : errorMessage}"/></p>
        <c:if test="${not empty requestScope['jakarta.servlet.error.status_code']}">
            <p class="subtitle">HTTP ${requestScope['jakarta.servlet.error.status_code']} — ${requestScope['jakarta.servlet.error.request_uri']}</p>
        </c:if>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/dashboard">Return to Dashboard</a>
    </div>
</main>
</body>
</html>
