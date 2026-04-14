<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Checkout - PharmaCare</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/" class="nav-logo">PharmaCare</a>
            <div class="nav-links">
                <a href="${pageContext.request.contextPath}/cart">Back to Cart</a>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>Checkout</h1>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <div class="checkout-layout">
            <div class="checkout-form-section">
                <h2>Shipping Information</h2>
                <form action="${pageContext.request.contextPath}/order" method="post" class="checkout-form">
                    <input type="hidden" name="action" value="checkout">

                    <div class="form-group">
                        <label for="shippingAddress">Shipping Address *</label>
                        <textarea id="shippingAddress" name="shippingAddress" rows="4" required
                                  placeholder="Enter your full shipping address"></textarea>
                    </div>

                    <div class="form-group">
                        <label for="contactNumber">Contact Number *</label>
                        <input type="tel" id="contactNumber" name="contactNumber" required
                               placeholder="Enter your contact number">
                    </div>

                    <button type="submit" class="btn btn-primary btn-lg btn-block">Place Order</button>
                </form>
            </div>

            <div class="order-summary-section">
                <h2>Order Summary</h2>
                <div class="order-items-list">
                    <c:forEach items="${cartItems}" var="item">
                        <div class="order-item">
                            <div class="order-item-info">
                                <span class="order-item-name">${item.medicine.name}</span>
                                <span class="order-item-qty">x${item.quantity}</span>
                            </div>
                            <span class="order-item-price"><fmt:formatNumber value="${item.subtotal}" pattern="$#,##0.00"/></span>
                        </div>
                    </c:forEach>
                </div>
                <div class="order-totals">
                    <div class="total-row">
                        <span>Subtotal</span>
                        <span><fmt:formatNumber value="${cartTotal}" pattern="$#,##0.00"/></span>
                    </div>
                    <div class="total-row">
                        <span>Shipping</span>
                        <span>Free</span>
                    </div>
                    <div class="total-row grand-total">
                        <span>Total</span>
                        <span><fmt:formatNumber value="${cartTotal}" pattern="$#,##0.00"/></span>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <footer class="footer">
        <div class="container">
            <p>&copy; 2026 PharmaCare. All rights reserved.</p>
        </div>
    </footer>
</body>
</html>
