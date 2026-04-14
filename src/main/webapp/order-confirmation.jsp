<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Order Confirmation - PharmaCare</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/" class="nav-logo">PharmaCare</a>
            <div class="nav-links">
                <a href="${pageContext.request.contextPath}/medicines">Continue Shopping</a>
                <a href="${pageContext.request.contextPath}/order">My Orders</a>
                <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="confirmation-page">
            <div class="confirmation-icon">✓</div>
            <h1>Thank You for Your Order!</h1>
            <p class="confirmation-message">Your order has been placed successfully.</p>

            <div class="order-details-card">
                <h2>Order #${order.id}</h2>
                
                <div class="detail-section">
                    <h3>Order Status</h3>
                    <span class="status-badge status-${order.status}">${order.status}</span>
                </div>

                <div class="detail-section">
                    <h3>Shipping Address</h3>
                    <p>${order.shippingAddress}</p>
                </div>

                <div class="detail-section">
                    <h3>Contact Number</h3>
                    <p>${order.contactNumber}</p>
                </div>

                <div class="detail-section">
                    <h3>Order Items</h3>
                    <table class="items-table">
                        <thead>
                            <tr>
                                <th>Medicine</th>
                                <th>Quantity</th>
                                <th>Price</th>
                                <th>Subtotal</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${order.items}" var="item">
                                <tr>
                                    <td>${item.medicineName}</td>
                                    <td>${item.quantity}</td>
                                    <td><fmt:formatNumber value="${item.price}" pattern="$#,##0.00"/></td>
                                    <td><fmt:formatNumber value="${item.subtotal}" pattern="$#,##0.00"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                        <tfoot>
                            <tr>
                                <td colspan="3"><strong>Total</strong></td>
                                <td><strong><fmt:formatNumber value="${order.totalAmount}" pattern="$#,##0.00"/></strong></td>
                            </tr>
                        </tfoot>
                    </table>
                </div>

                <div class="detail-section">
                    <p class="order-date">
                        <fmt:formatDate value="${order.createdAt}" pattern="MMMM dd, yyyy 'at' hh:mm a"/>
                    </p>
                </div>
            </div>

            <div class="confirmation-actions">
                <a href="${pageContext.request.contextPath}/order" class="btn btn-primary">View All Orders</a>
                <a href="${pageContext.request.contextPath}/medicines" class="btn btn-secondary">Continue Shopping</a>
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
