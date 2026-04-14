package com.pharmacy.servlet;

import com.pharmacy.dao.CartDAO;
import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.model.CartItem;
import com.pharmacy.model.Medicine;
import com.pharmacy.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.List;

public class MedicineServlet extends HttpServlet {
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final CartDAO cartDAO = new CartDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session)) {
            if (session != null) {
                session.setAttribute("redirectUrl", request.getRequestURI());
            }
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            if ("detail".equals(action)) {
                showMedicineDetail(request, response);
            } else {
                listMedicines(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error loading medicines: " + e.getMessage());
            try {
                listMedicines(request, response);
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
            if ("addToCart".equals(action)) {
                addToCart(request, response);
            } else if ("search".equals(action)) {
                searchMedicines(request, response);
            } else if ("filter".equals(action)) {
                filterByCategory(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/medicines");
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            try {
                listMedicines(request, response);
            } catch (Exception ex) {
                e.printStackTrace();
            }
        }
    }

    private void listMedicines(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Medicine> medicines = medicineDAO.findAll();
        List<String> categories = medicineDAO.findAllCategories();
        int userId = SessionUtil.getUserId(request.getSession(false));
        int cartCount = cartDAO.getCartItemCount(userId);

        request.setAttribute("medicines", medicines);
        request.setAttribute("categories", categories);
        request.setAttribute("cartCount", cartCount);
        request.getRequestDispatcher("/medicines.jsp").forward(request, response);
    }

    private void showMedicineDetail(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String idParam = request.getParameter("id");
        
        if (StringUtils.isBlank(idParam) || !StringUtils.isNumeric(idParam)) {
            response.sendRedirect(request.getContextPath() + "/medicines");
            return;
        }

        int medicineId = Integer.parseInt(idParam);
        Medicine medicine = medicineDAO.findById(medicineId);

        if (medicine == null) {
            response.sendRedirect(request.getContextPath() + "/medicines");
            return;
        }

        int userId = SessionUtil.getUserId(request.getSession(false));
        int cartCount = cartDAO.getCartItemCount(userId);

        request.setAttribute("medicine", medicine);
        request.setAttribute("cartCount", cartCount);
        request.getRequestDispatcher("/medicine-detail.jsp").forward(request, response);
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String medicineIdParam = request.getParameter("medicineId");
        String quantityParam = request.getParameter("quantity");

        if (StringUtils.isBlank(medicineIdParam) || !StringUtils.isNumeric(medicineIdParam)) {
            response.sendRedirect(request.getContextPath() + "/medicines");
            return;
        }

        int medicineId = Integer.parseInt(medicineIdParam);
        int quantity = 1;
        
        if (StringUtils.isNotBlank(quantityParam) && StringUtils.isNumeric(quantityParam)) {
            quantity = Integer.parseInt(quantityParam);
        }

        if (quantity < 1) {
            quantity = 1;
        }

        int userId = SessionUtil.getUserId(request.getSession(false));
        
        Medicine medicine = medicineDAO.findById(medicineId);
        if (medicine == null) {
            response.sendRedirect(request.getContextPath() + "/medicines");
            return;
        }

        if (medicine.getStock() < quantity) {
            request.setAttribute("error", "Not enough stock available");
            request.setAttribute("medicine", medicine);
            request.getRequestDispatcher("/medicine-detail.jsp").forward(request, response);
            return;
        }

        cartDAO.addToCart(userId, medicineId, quantity);
        
        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private void searchMedicines(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String keyword = request.getParameter("keyword");
        List<Medicine> medicines;
        List<String> categories = medicineDAO.findAllCategories();
        int userId = SessionUtil.getUserId(request.getSession(false));
        int cartCount = cartDAO.getCartItemCount(userId);

        if (StringUtils.isNotBlank(keyword)) {
            medicines = medicineDAO.search(keyword);
        } else {
            medicines = medicineDAO.findAll();
        }

        request.setAttribute("medicines", medicines);
        request.setAttribute("categories", categories);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("cartCount", cartCount);
        request.getRequestDispatcher("/medicines.jsp").forward(request, response);
    }

    private void filterByCategory(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String category = request.getParameter("category");
        List<Medicine> medicines;
        List<String> categories = medicineDAO.findAllCategories();
        int userId = SessionUtil.getUserId(request.getSession(false));
        int cartCount = cartDAO.getCartItemCount(userId);

        if (StringUtils.isNotBlank(category) && !"all".equalsIgnoreCase(category)) {
            medicines = medicineDAO.findByCategory(category);
        } else {
            medicines = medicineDAO.findAll();
        }

        request.setAttribute("medicines", medicines);
        request.setAttribute("categories", categories);
        request.setAttribute("selectedCategory", category);
        request.setAttribute("cartCount", cartCount);
        request.getRequestDispatcher("/medicines.jsp").forward(request, response);
    }
}
