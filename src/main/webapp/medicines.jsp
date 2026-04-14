<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Medicines - PharmaCare</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/" class="nav-logo">PharmaCare</a>
            <div class="nav-links">
                <a href="${pageContext.request.contextPath}/">Home</a>
                <a href="${pageContext.request.contextPath}/medicines">Medicines</a>
                <a href="${pageContext.request.contextPath}/cart">
                    Cart 
                    <c:if test="${not empty cartCount && cartCount > 0}">
                        <span class="cart-badge">${cartCount}</span>
                    </c:if>
                </a>
                <a href="${pageContext.request.contextPath}/order">My Orders</a>
                <c:if test="${sessionScope.userRole == 'admin'}">
                    <a href="${pageContext.request.contextPath}/admin">Admin Panel</a>
                </c:if>
                <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>Our Medicines</h1>
            
            <div class="search-filter">
                <form action="${pageContext.request.contextPath}/medicines" method="post" class="search-form">
                    <input type="hidden" name="action" value="search">
                    <input type="text" name="keyword" placeholder="Search medicines..." 
                           value="${searchKeyword}" class="search-input">
                    <button type="submit" class="btn btn-secondary">Search</button>
                </form>

                <form action="${pageContext.request.contextPath}/medicines" method="post" class="filter-form">
                    <input type="hidden" name="action" value="filter">
                    <select name="category" class="filter-select" onchange="this.form.submit()">
                        <option value="all">All Categories</option>
                        <c:forEach items="${categories}" var="cat">
                            <option value="${cat}" ${selectedCategory == cat ? 'selected' : ''}>${cat}</option>
                        </c:forEach>
                    </select>
                </form>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:choose>
            <c:when test="${empty medicines}">
                <div class="empty-state">
                    <p>No medicines found.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="medicine-grid">
                    <c:forEach items="${medicines}" var="medicine">
                        <div class="medicine-card">
                            <div class="medicine-image">
                                <img src="${medicine.imageUrl}" alt="${medicine.name}" 
                                     onerror="this.src='https://via.placeholder.com/150?text=Medicine'">
                                <c:if test="${medicine.requiresPrescription}">
                                    <span class="rx-badge">Rx</span>
                                </c:if>
                            </div>
                            <div class="medicine-info">
                                <h3>${medicine.name}</h3>
                                <p class="medicine-category">${medicine.category}</p>
                                <p class="medicine-desc">${medicine.description}</p>
                                <div class="medicine-price">$${medicine.price}</div>
                                <div class="medicine-stock">
                                    <c:choose>
                                        <c:when test="${medicine.stock > 0}">
                                            <span class="in-stock">In Stock (${medicine.stock})</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="out-of-stock">Out of Stock</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <c:if test="${medicine.stock > 0}">
                                    <form action="${pageContext.request.contextPath}/medicines" method="post">
                                        <input type="hidden" name="action" value="addToCart">
                                        <input type="hidden" name="medicineId" value="${medicine.id}">
                                        <input type="hidden" name="quantity" value="1">
                                        <button type="submit" class="btn btn-primary btn-sm">Add to Cart</button>
                                    </form>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/medicines?action=detail&id=${medicine.id}" 
                                   class="btn btn-secondary btn-sm">View Details</a>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <footer class="footer">
        <div class="container">
            <p>&copy; 2026 PharmaCare. All rights reserved.</p>
        </div>
    </footer>
</body>
</html>
