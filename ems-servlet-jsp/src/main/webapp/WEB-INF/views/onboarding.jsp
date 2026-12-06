<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Transactional Onboarding - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/fragments/header"/>

<main class="container narrow">
    <div class="card">
        <h1>Department + Employee Onboarding (JDBC Transaction)</h1>
        <p class="subtitle">Saves a new Department and its first Employee inside a single commit/rollback transaction.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/onboarding" class="stack-form">
            <label for="deptName">New Department Name</label>
            <input id="deptName" name="deptName" type="text" required placeholder="e.g. Data Platform">

            <label for="empName">First Employee Name</label>
            <input id="empName" name="empName" type="text" required>

            <label for="empEmail">First Employee Email</label>
            <input id="empEmail" name="empEmail" type="email" required>

            <label for="empPhone">Phone</label>
            <input id="empPhone" name="empPhone" type="text">

            <label for="salary">Salary</label>
            <input id="salary" name="salary" type="number" step="0.01" min="0" required>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Save Atomically</button>
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/employees">Cancel</a>
            </div>
        </form>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
