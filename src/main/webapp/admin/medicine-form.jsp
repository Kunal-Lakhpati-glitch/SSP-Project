<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty medicine ? 'Add' : 'Edit'} Medicine - PharmaCare Admin</title>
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
            <h1>${empty medicine ? 'Add New' : 'Edit'} Medicine</h1>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/admin" method="post" class="admin-form">
            <input type="hidden" name="action" value="${empty medicine ? 'addMedicine' : 'updateMedicine'}">
            <c:if test="${not empty medicine}">
                <input type="hidden" name="id" value="${medicine.id}">
            </c:if>

            <div class="form-group">
                <label for="name">Medicine Name *</label>
                <input type="text" id="name" name="name" value="${medicine.name}" required>
            </div>

            <div class="form-group">
                <label for="description">Description</label>
                <textarea id="description" name="description" rows="4">${medicine.description}</textarea>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="price">Price *</label>
                    <input type="number" id="price" name="price" step="0.01" min="0" 
                           value="${medicine.price}" required>
                </div>

                <div class="form-group">
                    <label for="stock">Stock *</label>
                    <input type="number" id="stock" name="stock" min="0" 
                           value="${medicine.stock}" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="category">Category</label>
                    <select id="category" name="category">
                        <option value="">Select Category</option>
                        <option value="Analgesics" ${medicine.category == 'Analgesics' ? 'selected' : ''}>Analgesics</option>
                        <option value="Antibiotics" ${medicine.category == 'Antibiotics' ? 'selected' : ''}>Antibiotics</option>
                        <option value="Vitamins" ${medicine.category == 'Vitamins' ? 'selected' : ''}>Vitamins</option>
                        <option value="Allergy" ${medicine.category == 'Allergy' ? 'selected' : ''}>Allergy</option>
                        <option value="Digestive Health" ${medicine.category == 'Digestive Health' ? 'selected' : ''}>Digestive Health</option>
                        <option value="Cardiovascular" ${medicine.category == 'Cardiovascular' ? 'selected' : ''}>Cardiovascular</option>
                        <option value="Diabetes" ${medicine.category == 'Diabetes' ? 'selected' : ''}>Diabetes</option>
                        <option value="Other" ${medicine.category == 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="manufacturer">Manufacturer</label>
                    <input type="text" id="manufacturer" name="manufacturer" value="${medicine.manufacturer}">
                </div>
            </div>

            <div class="form-group">
                <label for="imageUrl">Image URL</label>
                <input type="url" id="imageUrl" name="imageUrl" value="${medicine.imageUrl}" 
                       placeholder="https://example.com/image.jpg">
            </div>

            <div class="form-group checkbox-group">
                <label>
                    <input type="checkbox" name="requiresPrescription" 
                           ${medicine.requiresPrescription ? 'checked' : ''}>
                    Requires Prescription
                </label>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    ${empty medicine ? 'Add Medicine' : 'Update Medicine'}
                </button>
                <a href="${pageContext.request.contextPath}/admin?action=medicines" class="btn btn-secondary">Cancel</a>
            </div>
        </form>
    </div>

    <footer class="footer">
        <div class="container">
            <p>&copy; 2026 PharmaCare. All rights reserved.</p>
        </div>
    </footer>
</body>
</html>
