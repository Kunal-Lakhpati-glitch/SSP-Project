package com.pharmacy.servlet;

import com.pharmacy.dao.CartDAO;
import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.dao.OrderDAO;
import com.pharmacy.model.CartItem;
import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;
import com.pharmacy.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session)) {
            session.setAttribute("redirectUrl", request.getRequestURI());
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            if ("confirmation".equals(action)) {
                showConfirmation(request, response);
            } else if ("list".equals(action)) {
                listOrders(request, response);
            } else {
                showCheckoutForm(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            try {
                listOrders(request, response);
            } catch (Exception ex) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            if ("checkout".equals(action)) {
                processCheckout(request, response);
            } else {
                listOrders(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            try {
                showCheckoutForm(request, response);
            } catch (Exception ex) {
                e.printStackTrace();
            }
        }
    }

    private void listOrders(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int userId = SessionUtil.getUserId(request.getSession(false));
        List<Order> orders = orderDAO.findByUserId(userId);

        request.setAttribute("orders", orders);
        request.getRequestDispatcher("/orders.jsp").forward(request, response);
    }

    private void processCheckout(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String shippingAddress = request.getParameter("shippingAddress");
        String contactNumber = request.getParameter("contactNumber");

        if (StringUtils.isBlank(shippingAddress) || StringUtils.isBlank(contactNumber)) {
            request.setAttribute("error", "Shipping address and contact number are required");
            showCheckoutForm(request, response);
            return;
        }

        int userId = SessionUtil.getUserId(request.getSession(false));
        List<CartItem> cartItems = cartDAO.getCartItems(userId);

        if (cartItems.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (cartItem.getMedicine() != null) {
                if (cartItem.getMedicine().getStock() < cartItem.getQuantity()) {
                    request.setAttribute("error", "Not enough stock for " + cartItem.getMedicine().getName());
                    showCheckoutForm(request, response);
                    return;
                }

                OrderItem orderItem = new OrderItem();
                orderItem.setMedicineId(cartItem.getMedicine().getId());
                orderItem.setMedicineName(cartItem.getMedicine().getName());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(cartItem.getMedicine().getPrice());
                orderItems.add(orderItem);

                totalAmount = totalAmount.add(cartItem.getSubtotal());
            }
        }

        Order order = new Order(userId, totalAmount, shippingAddress, contactNumber);
        int orderId = orderDAO.createOrder(order, orderItems);

        for (CartItem cartItem : cartItems) {
            medicineDAO.reduceStock(cartItem.getMedicine().getId(), cartItem.getQuantity());
        }
        cartDAO.clearCart(userId);

        response.sendRedirect(request.getContextPath() + "/order?action=confirmation&id=" + orderId);
    }

    private void showCheckoutForm(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int userId = SessionUtil.getUserId(request.getSession(false));
        List<CartItem> cartItems = cartDAO.getCartItems(userId);

        if (cartItems.isEmpty()) {
            List<Order> orders = orderDAO.findByUserId(userId);
            request.setAttribute("orders", orders);
            request.getRequestDispatcher("/orders.jsp").forward(request, response);
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            if (item.getMedicine() != null) {
                total = total.add(item.getSubtotal());
            }
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", total);
        request.getRequestDispatcher("/checkout.jsp").forward(request, response);
    }

    private void showConfirmation(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String orderIdParam = request.getParameter("id");

        if (StringUtils.isBlank(orderIdParam) || !StringUtils.isNumeric(orderIdParam)) {
            response.sendRedirect(request.getContextPath() + "/order");
            return;
        }

        int userId = SessionUtil.getUserId(request.getSession(false));
        int orderId = Integer.parseInt(orderIdParam);
        Order order = orderDAO.findById(orderId);

        if (order == null || order.getUserId() != userId) {
            response.sendRedirect(request.getContextPath() + "/order");
            return;
        }

        request.setAttribute("order", order);
        request.getRequestDispatcher("/order-confirmation.jsp").forward(request, response);
    }
}
