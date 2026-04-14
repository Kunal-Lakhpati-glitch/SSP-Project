<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Orders - PharmaCare</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/" class="nav-logo">PharmaCare</a>
            <div class="nav-links">
                <a href="${pageContext.request.contextPath}/">Home</a>
                <a href="${pageContext.request.contextPath}/medicines">Medicines</a>
                <a href="${pageContext.request.contextPath}/cart">Cart</a>
                <a href="${pageContext.request.contextPath}/order?action=list">My Orders</a>
                <c:if test="${sessionScope.userRole == 'admin'}">
                    <a href="${pageContext.request.contextPath}/admin">Admin Panel</a>
                </c:if>
                <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>My Orders</h1>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:choose>
            <c:when test="${empty orders}">
                <div class="empty-state">
                    <div class="empty-icon">📦</div>
                    <h2>No orders yet</h2>
                    <p>You haven't placed any orders yet.</p>
                    <a href="${pageContext.request.contextPath}/medicines" class="btn btn-primary">Start Shopping</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="orders-list">
                    <c:forEach items="${orders}" var="order">
                        <div class="order-card">
                            <div class="order-header">
                                <div class="order-info">
                                    <h3>Order #${order.id}</h3>
                                    <p class="order-date">
                                        <fmt:formatDate value="${order.createdAt}" pattern="MMMM dd, yyyy 'at' hh:mm a"/>
                                    </p>
                                </div>
                                <div class="order-status">
                                    <span class="status-badge status-${order.status}">${order.status}</span>
                                </div>
                            </div>

                            <div class="order-items-preview">
                                <c:forEach items="${order.items}" var="item" begin="0" end="2">
                                    <span class="item-preview">${item.medicineName} (x${item.quantity})</span>
                                </c:forEach>
                                <c:if test="${order.items.size() > 3}">
                                    <span class="more-items">+${order.items.size() - 3} more</span>
                                </c:if>
                            </div>

                            <div class="order-footer">
                                <div class="order-total">
                                    <span class="total-label">Total:</span>
                                    <span class="total-amount"><fmt:formatNumber value="${order.totalAmount}" pattern="$#,##0.00"/></span>
                                </div>
                                <button class="btn btn-secondary btn-sm" onclick="toggleOrderDetails(${order.id})">View Details</button>
                            </div>

                            <div class="order-details" id="order-details-${order.id}">
                                <h4>Order Details</h4>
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
                                </table>
                                <div class="shipping-info">
                                    <p><strong>Shipping Address:</strong> ${order.shippingAddress}</p>
                                    <p><strong>Contact:</strong> ${order.contactNumber}</p>
                                </div>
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

    <script>
        function toggleOrderDetails(orderId) {
            var details = document.getElementById('order-details-' + orderId);
            if (details.style.display === 'block') {
                details.style.display = 'none';
            } else {
                details.style.display = 'block';
            }
        }
    </script>
</body>
</html>
