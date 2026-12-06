<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${employee.id > 0 ? 'Edit' : 'Add'} Employee - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/fragments/header"/>

<main class="container narrow">
    <div class="card">
        <h1>${employee.id > 0 ? 'Edit Employee' : 'Add New Employee'}</h1>

        <c:if test="${not empty formError}">
            <div class="alert alert-danger">${formError}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/employees/save" class="stack-form">
            <input type="hidden" name="id" value="${employee.id}">

            <label for="name">Full Name</label>
            <input id="name" name="name" type="text" value="${employee.name}" required>

            <label for="email">Email</label>
            <input id="email" name="email" type="email" value="${employee.email}" required>

            <label for="phone">Phone</label>
            <input id="phone" name="phone" type="text" value="${employee.phone}">

            <label for="salary">Salary</label>
            <input id="salary" name="salary" type="number" step="0.01" min="0" value="${employee.salary}" required>

            <label for="deptId">Department</label>
            <select id="deptId" name="deptId" required>
                <option value="">-- Select Department --</option>
                <c:forEach var="dept" items="${departments}">
                    <option value="${dept.id}" ${dept.id == employee.deptId ? 'selected' : ''}>${dept.name}</option>
                </c:forEach>
            </select>

            <label for="status">Status</label>
            <select id="status" name="status">
                <option value="ACTIVE" ${employee.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                <option value="INACTIVE" ${employee.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
            </select>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Save Employee</button>
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/employees">Cancel</a>
            </div>
        </form>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
