<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Employees - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>
<body data-context-path="${pageContext.request.contextPath}" data-role="${sessionScope.loggedInRole}">
<jsp:include page="/fragments/header"/>

<main class="container">
    <div class="page-header">
        <h1>Employees</h1>
        <div class="actions">
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/employees/export">Export CSV</a>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/employees/new">+ Add Employee</a>
        </div>
    </div>

    <c:if test="${param.saved == 'true'}">
        <div class="alert alert-success">Employee saved successfully.</div>
    </c:if>
    <c:if test="${param.deleted == 'true'}">
        <div class="alert alert-info">Employee deleted.</div>
    </c:if>
    <c:if test="${param.onboarded == 'true'}">
        <div class="alert alert-success">New department and employee onboarded atomically.</div>
    </c:if>
    <c:if test="${not empty param.imported}">
        <div class="alert alert-success">Imported ${param.imported} new employee(s) from CSV.</div>
    </c:if>

    <section class="card toolbar">
        <div class="search-box">
            <input type="text" id="searchInput" value="${query}" placeholder="Search by name, email, or department...">
            <button type="button" id="searchBtn" class="btn btn-primary">Search</button>
        </div>

        <c:if test="${sessionScope.loggedInRole == 'ADMIN'}">
            <form method="post" action="${pageContext.request.contextPath}/employees/import"
                  enctype="multipart/form-data" class="inline-form">
                <input type="file" name="csvFile" accept=".csv" required>
                <button type="submit" class="btn btn-outline">Import CSV</button>
            </form>
        </c:if>
    </section>

    <section class="card">
        <table class="data-table" id="employeeTable">
            <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Department</th>
                <th>Salary</th>
                <th>Bonus (10%)</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody id="employeeTableBody">
            <c:forEach var="emp" items="${employees}">
                <tr>
                    <td>${emp.id}</td>
                    <td>${emp.name}</td>
                    <td>${emp.email}</td>
                    <td>${emp.phone}</td>
                    <td>${emp.departmentName}</td>
                    <td>${emp.salary}</td>
                    <td>${emp.annualBonus}</td>
                    <td><span class="badge">${emp.status}</span></td>
                    <td class="row-actions">
                        <a class="btn btn-sm btn-outline"
                           href="${pageContext.request.contextPath}/employees/edit?id=${emp.id}">Edit</a>
                        <c:if test="${sessionScope.loggedInRole == 'ADMIN'}">
                            <form method="post" action="${pageContext.request.contextPath}/employees/delete"
                                  class="inline-delete-form"
                                  onsubmit="return confirm('Delete this employee?');">
                                <input type="hidden" name="id" value="${emp.id}">
                                <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <div class="pagination" id="paginationControls"
             data-current-page="${currentPage}" data-total-pages="${totalPages}">
            <span>Page <strong id="pageNumLabel">${currentPage}</strong> of <strong id="totalPagesLabel">${totalPages}</strong> (<span id="totalCountLabel">${totalCount}</span> records)</span>
            <div class="page-buttons">
                <button type="button" id="prevPageBtn" class="btn btn-sm btn-outline">Previous</button>
                <button type="button" id="nextPageBtn" class="btn btn-sm btn-outline">Next</button>
            </div>
        </div>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/employees.js"></script>
</body>
</html>
