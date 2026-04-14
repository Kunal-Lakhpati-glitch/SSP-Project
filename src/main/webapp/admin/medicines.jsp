<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Medicines - PharmaCare Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar admin-navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/admin" class="nav-logo">PharmaCare Admin</a>
            <div class="nav-links">
                <a href="${pageContext.request.contextPath}/admin">Dashboard</a>
                <a href="${pageContext.request.contextPath}/admin?action=medicines">Medicines</a>
                <a href="${pageContext.request.contextPath}/admin?action=orders">Orders</a>
                <a href="${pageContext.request.contextPath}/admin?action=users">Users</a>
                <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
            </div>
        </div>
    </nav>

    <div class="admin-container">
        <div class="page-header">
            <h1>Manage Medicines</h1>
            <a href="${pageContext.request.contextPath}/admin?action=newMedicine" class="btn btn-primary">Add New Medicine</a>
        </div>

        <c:if test="${not empty param.success}">
            <div class="alert alert-success">${param.success}</div>
        </c:if>

        <table class="admin-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Stock</th>
                    <th>Rx</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${medicines}" var="medicine">
                    <tr>
                        <td>${medicine.id}</td>
                        <td>${medicine.name}</td>
                        <td>${medicine.category}</td>
                        <td>$${medicine.price}</td>
                        <td>${medicine.stock}</td>
                        <td>${medicine.requiresPrescription ? 'Yes' : 'No'}</td>
                        <td>
                            <a href="${pageContext.request.contextPath}/admin?action=editMedicine&id=${medicine.id}" 
                               class="btn btn-sm btn-secondary">Edit</a>
                            <form action="${pageContext.request.contextPath}/admin" method="post" style="display: inline;">
                                <input type="hidden" name="action" value="deleteMedicine">
                                <input type="hidden" name="id" value="${medicine.id}">
                                <button type="submit" class="btn btn-sm btn-danger" 
                                        onclick="return confirm('Delete this medicine?')">Delete</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <footer class="footer">
        <div class="container">
            <p>&copy; 2026 PharmaCare. All rights reserved.</p>
        </div>
    </footer>
</body>
</html>
