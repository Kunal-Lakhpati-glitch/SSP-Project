<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${medicine.name} - PharmaCare</title>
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
                <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="breadcrumb">
            <a href="${pageContext.request.contextPath}/medicines">Medicines</a> / ${medicine.category} / ${medicine.name}
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <div class="product-detail">
            <div class="product-image">
                <img src="${medicine.imageUrl}" alt="${medicine.name}"
                     onerror="this.src='https://via.placeholder.com/300?text=Medicine'">
                <c:if test="${medicine.requiresPrescription}">
                    <span class="rx-badge-large">Prescription Required</span>
                </c:if>
            </div>

            <div class="product-info">
                <h1>${medicine.name}</h1>
                <p class="product-category">${medicine.category}</p>
                <p class="product-manufacturer">by ${medicine.manufacturer}</p>

                <div class="product-price">$${medicine.price}</div>

                <div class="product-stock">
                    <c:choose>
                        <c:when test="${medicine.stock > 10}">
                            <span class="in-stock">In Stock (${medicine.stock} available)</span>
                        </c:when>
                        <c:when test="${medicine.stock > 0}">
                            <span class="low-stock">Only ${medicine.stock} left!</span>
                        </c:when>
                        <c:otherwise>
                            <span class="out-of-stock">Out of Stock</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <p class="product-description">${medicine.description}</p>

                <c:if test="${medicine.stock > 0}">
                    <form action="${pageContext.request.contextPath}/medicines" method="post" class="add-to-cart-form">
                        <input type="hidden" name="action" value="addToCart">
                        <input type="hidden" name="medicineId" value="${medicine.id}">
                        
                        <div class="quantity-selector">
                            <label>Quantity:</label>
                            <input type="number" name="quantity" value="1" min="1" max="${medicine.stock}">
                        </div>

                        <button type="submit" class="btn btn-primary btn-lg">Add to Cart</button>
                    </form>
                </c:if>

                <c:if test="${medicine.requiresPrescription}">
                    <div class="prescription-notice">
                        <strong>Note:</strong> This medicine requires a valid prescription. 
                        Please have your prescription ready for delivery verification.
                    </div>
                </c:if>
            </div>
        </div>

        <div class="product-specs">
            <h2>Product Details</h2>
            <table class="specs-table">
                <tr>
                    <td><strong>Category</strong></td>
                    <td>${medicine.category}</td>
                </tr>
                <tr>
                    <td><strong>Manufacturer</strong></td>
                    <td>${medicine.manufacturer}</td>
                </tr>
                <tr>
                    <td><strong>Requires Prescription</strong></td>
                    <td>${medicine.requiresPrescription ? 'Yes' : 'No'}</td>
                </tr>
                <tr>
                    <td><strong>Stock Available</strong></td>
                    <td>${medicine.stock} units</td>
                </tr>
            </table>
        </div>
    </div>

    <footer class="footer">
        <div class="container">
            <p>&copy; 2026 PharmaCare. All rights reserved.</p>
        </div>
    </footer>
</body>
</html>
