<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="topbar" id="appTopbar">
    <div class="brand">
        <span class="brand-title">EMS Portal</span>
        <span class="badge badge-muted">${departmentCount} Departments</span>
    </div>
    <nav class="nav-links" aria-label="Main Navigation">
        <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/employees">Employees</a>
        <c:if test="${sessionScope.loggedInRole == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/onboarding">Tx Onboarding</a>
        </c:if>
        <a href="${pageContext.request.contextPath}/lifecycle-demo">Lifecycle</a>
    </nav>
    <div class="user-box">
        <span class="badge badge-role">${sessionScope.loggedInUser} (${sessionScope.loggedInRole})</span>
        <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</header>
