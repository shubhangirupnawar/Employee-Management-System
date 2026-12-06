<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dashboard - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/fragments/header"/>

<main class="container">
    <div class="page-header">
        <h1>Dashboard &amp; Salary Analytics</h1>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/employees">Manage Employees</a>
    </div>

    <c:if test="${param.raiseApplied == 'true'}">
        <div class="alert alert-success">Department salary raise applied via Stored Procedure.</div>
    </c:if>

    <section class="stats-grid" id="overallStats">
        <div class="card stat-card">
            <span class="stat-label">Total Employees (COUNT)</span>
            <strong class="stat-value">${overallStats.employeeCount}</strong>
        </div>
        <div class="card stat-card">
            <span class="stat-label">Highest Salary (MAX)</span>
            <strong class="stat-value">${overallStats.maxSalary}</strong>
        </div>
        <div class="card stat-card">
            <span class="stat-label">Lowest Salary (MIN)</span>
            <strong class="stat-value">${overallStats.minSalary}</strong>
        </div>
        <div class="card stat-card">
            <span class="stat-label">Average Salary (AVG)</span>
            <strong class="stat-value">${overallStats.avgSalary}</strong>
        </div>
    </section>

    <section class="card">
        <h2>Department Breakdown (CallableStatement: <code>sp_dept_salary_stats</code>)</h2>
        <table class="data-table" id="deptStatsTable">
            <thead>
            <tr>
                <th>Department</th>
                <th>Employees</th>
                <th>Max Salary</th>
                <th>Min Salary</th>
                <th>Avg Salary</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="ds" items="${deptStatsList}">
                <tr>
                    <td>${ds.departmentName}</td>
                    <td>${ds.employeeCount}</td>
                    <td>${ds.maxSalary}</td>
                    <td>${ds.minSalary}</td>
                    <td>${ds.avgSalary}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>

    <c:if test="${sessionScope.loggedInRole == 'ADMIN'}">
        <section class="card">
            <h2>Apply Department Raise (Stored Procedure: <code>sp_give_dept_raise</code>)</h2>
            <form method="post" action="${pageContext.request.contextPath}/reports/raise" class="inline-form">
                <select name="deptId" required>
                    <c:forEach var="dept" items="${departments}">
                        <option value="${dept.id}">${dept.name}</option>
                    </c:forEach>
                </select>
                <input name="percent" type="number" step="0.5" min="0.5" max="50" value="5" required>
                <button type="submit" class="btn btn-primary">Apply Raise (%)</button>
            </form>
        </section>
    </c:if>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</body>
</html>
