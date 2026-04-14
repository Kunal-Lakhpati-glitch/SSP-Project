<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pharmacy Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/" class="nav-logo">PharmaCare</a>
            <div class="nav-links">
                <a href="${pageContext.request.contextPath}/medicines">Medicines</a>
                <a href="${pageContext.request.contextPath}/cart">Cart</a>
                <c:choose>
                    <c:when test="${not empty sessionScope.userId}">
                        <a href="${pageContext.request.contextPath}/order">My Orders</a>
                        <c:if test="${sessionScope.userRole == 'admin'}">
                            <a href="${pageContext.request.contextPath}/admin">Admin Panel</a>
                        </c:if>
                        <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login.jsp">Login</a>
                        <a href="${pageContext.request.contextPath}/register.jsp">Register</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </nav>

    <header class="hero">
        <div class="hero-content">
            <h1>Welcome to PharmaCare</h1>
            <p>Your trusted online pharmacy for quality medicines and healthcare products</p>
            <c:choose>
                <c:when test="${empty sessionScope.userId}">
                    <a href="${pageContext.request.contextPath}/register.jsp" class="btn btn-primary">Get Started</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/medicines" class="btn btn-primary">Browse Medicines</a>
                </c:otherwise>
            </c:choose>
        </div>
    </header>

    <section class="features">
        <div class="container">
            <div class="feature-grid">
                <div class="feature-card">
                    <div class="feature-icon">💊</div>
                    <h3>Quality Medicines</h3>
                    <p>Wide range of genuine and quality-checked medicines</p>
                </div>
                <div class="feature-card">
                    <div class="feature-icon">🚚</div>
                    <h3>Fast Delivery</h3>
                    <p>Quick and reliable delivery to your doorstep</p>
                </div>
                <div class="feature-card">
                    <div class="feature-icon">🔒</div>
                    <h3>Secure Payments</h3>
                    <p>Safe and secure payment options</p>
                </div>
                <div class="feature-card">
                    <div class="feature-icon">👨‍⚕️</div>
                    <h3>Expert Advice</h3>
                    <p>Professional consultation available</p>
                </div>
            </div>
        </div>
    </section>

    <section class="categories">
        <div class="container">
            <h2>Shop by Category</h2>
            <div class="category-grid">
                <a href="${pageContext.request.contextPath}/medicines?action=filter&category=Analgesics" class="category-card">
                    <h3>Analgesics</h3>
                    <p>Pain Relief</p>
                </a>
                <a href="${pageContext.request.contextPath}/medicines?action=filter&category=Antibiotics" class="category-card">
                    <h3>Antibiotics</h3>
                    <p>Anti-bacterial</p>
                </a>
                <a href="${pageContext.request.contextPath}/medicines?action=filter&category=Vitamins" class="category-card">
                    <h3>Vitamins</h3>
                    <p>Supplements</p>
                </a>
                <a href="${pageContext.request.contextPath}/medicines?action=filter&category=Allergy" class="category-card">
                    <h3>Allergy</h3>
                    <p>Antihistamines</p>
                </a>
                <a href="${pageContext.request.contextPath}/medicines?action=filter&category=Digestive Health" class="category-card">
                    <h3>Digestive Health</h3>
                    <p>Stomach Care</p>
                </a>
                <a href="${pageContext.request.contextPath}/medicines?action=filter&category=Cardiovascular" class="category-card">
                    <h3>Cardiovascular</h3>
                    <p>Heart Health</p>
                </a>
            </div>
        </div>
    </section>

    <footer class="footer">
        <div class="container">
            <p>&copy; 2026 PharmaCare. All rights reserved.</p>
        </div>
    </footer>
</body>
</html>
