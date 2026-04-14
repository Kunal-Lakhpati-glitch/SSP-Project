package com.pharmacy.servlet;

import com.pharmacy.dao.CartDAO;
import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.model.CartItem;
import com.pharmacy.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class CartServlet extends HttpServlet {
    private final CartDAO cartDAO = new CartDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session)) {
            session.setAttribute("redirectUrl", request.getRequestURI());
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            showCart(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Error loading cart: " + e.getMessage());
            try {
                request.getRequestDispatcher("/cart.jsp").forward(request, response);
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
            switch (action) {
                case "update":
                    updateQuantity(request, response);
                    break;
                case "remove":
                    removeItem(request, response);
                    break;
                case "clear":
                    clearCart(request, response);
                    break;
                default:
                    showCart(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            try {
                showCart(request, response);
            } catch (Exception ex) {
                e.printStackTrace();
            }
        }
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int userId = SessionUtil.getUserId(request.getSession(false));
        List<CartItem> cartItems = cartDAO.getCartItems(userId);
        
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            if (item.getMedicine() != null) {
                total = total.add(item.getSubtotal());
            }
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", total);
        request.setAttribute("cartCount", cartItems.size());
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    private void updateQuantity(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String medicineIdParam = request.getParameter("medicineId");
        String quantityParam = request.getParameter("quantity");

        if (StringUtils.isBlank(medicineIdParam) || !StringUtils.isNumeric(medicineIdParam) ||
            StringUtils.isBlank(quantityParam) || !StringUtils.isNumeric(quantityParam)) {
            showCart(request, response);
            return;
        }

        int medicineId = Integer.parseInt(medicineIdParam);
        int quantity = Integer.parseInt(quantityParam);

        if (quantity < 1) {
            removeItem(request, response);
            return;
        }

        int userId = SessionUtil.getUserId(request.getSession(false));
        
        CartItem cartItem = cartDAO.getCartItem(userId, medicineId);
        if (cartItem != null && cartItem.getMedicine() != null) {
            if (quantity > cartItem.getMedicine().getStock()) {
                request.setAttribute("error", "Not enough stock available");
                showCart(request, response);
                return;
            }
        }

        cartDAO.updateQuantity(userId, medicineId, quantity);
        showCart(request, response);
    }

    private void removeItem(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String medicineIdParam = request.getParameter("medicineId");

        if (StringUtils.isBlank(medicineIdParam) || !StringUtils.isNumeric(medicineIdParam)) {
            showCart(request, response);
            return;
        }

        int medicineId = Integer.parseInt(medicineIdParam);
        int userId = SessionUtil.getUserId(request.getSession(false));

        cartDAO.removeFromCart(userId, medicineId);
        showCart(request, response);
    }

    private void clearCart(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int userId = SessionUtil.getUserId(request.getSession(false));
        cartDAO.clearCart(userId);
        showCart(request, response);
    }
}
