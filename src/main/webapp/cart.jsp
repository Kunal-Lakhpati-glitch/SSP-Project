<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shopping Cart - PharmaCare</title>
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
            <h1>Shopping Cart</h1>
            <c:if test="${not empty cartItems && cartItems.size() > 0}">
                <form action="${pageContext.request.contextPath}/cart" method="post" style="display: inline;">
                    <input type="hidden" name="action" value="clear">
                    <button type="submit" class="btn btn-danger btn-sm" onclick="return confirm('Clear all items from cart?')">Clear Cart</button>
                </form>
            </c:if>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:choose>
            <c:when test="${empty cartItems || cartItems.size() == 0}">
                <div class="empty-state">
                    <div class="empty-icon">🛒</div>
                    <h2>Your cart is empty</h2>
                    <p>Looks like you haven't added any medicines to your cart yet.</p>
                    <a href="${pageContext.request.contextPath}/medicines" class="btn btn-primary">Browse Medicines</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="cart-layout">
                    <div class="cart-items">
                        <c:forEach items="${cartItems}" var="item">
                            <div class="cart-item">
                                <div class="cart-item-image">
                                    <img src="${item.medicine.imageUrl}" alt="${item.medicine.name}"
                                         onerror="this.src='https://via.placeholder.com/100?text=Medicine'">
                                </div>
                                <div class="cart-item-details">
                                    <h3>${item.medicine.name}</h3>
                                    <p class="cart-item-category">${item.medicine.category}</p>
                                    <p class="cart-item-price">$${item.medicine.price} each</p>
                                    <c:if test="${item.medicine.requiresPrescription}">
                                        <span class="rx-badge">Rx Required</span>
                                    </c:if>
                                </div>
                                <div class="cart-item-quantity">
                                    <form action="${pageContext.request.contextPath}/cart" method="post" class="quantity-form">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="medicineId" value="${item.medicine.id}">
                                        <input type="number" name="quantity" value="${item.quantity}" 
                                               min="1" max="${item.medicine.stock}" 
                                               onchange="this.form.submit()">
                                    </form>
                                </div>
                                <div class="cart-item-subtotal">
                                    <fmt:formatNumber value="${item.subtotal}" pattern="$#,##0.00"/>
                                </div>
                                <div class="cart-item-actions">
                                    <form action="${pageContext.request.contextPath}/cart" method="post">
                                        <input type="hidden" name="action" value="remove">
                                        <input type="hidden" name="medicineId" value="${item.medicine.id}">
                                        <button type="submit" class="btn-remove">Remove</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <div class="cart-summary">
                        <h3>Order Summary</h3>
                        <div class="summary-row">
                            <span>Items (${cartCount})</span>
                            <span><fmt:formatNumber value="${cartTotal}" pattern="$#,##0.00"/></span>
                        </div>
                        <div class="summary-row">
                            <span>Shipping</span>
                            <span>Free</span>
                        </div>
                        <div class="summary-row total">
                            <span>Total</span>
                            <span><fmt:formatNumber value="${cartTotal}" pattern="$#,##0.00"/></span>
                        </div>
                        <a href="${pageContext.request.contextPath}/order" class="btn btn-primary btn-block">Proceed to Checkout</a>
                        <a href="${pageContext.request.contextPath}/medicines" class="btn btn-secondary btn-block">Continue Shopping</a>
                    </div>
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
