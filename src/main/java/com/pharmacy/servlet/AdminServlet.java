package com.pharmacy.servlet;

import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.dao.OrderDAO;
import com.pharmacy.dao.UserDAO;
import com.pharmacy.model.Medicine;
import com.pharmacy.model.Order;
import com.pharmacy.model.User;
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

public class AdminServlet extends HttpServlet {
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session) || !SessionUtil.isAdmin(session)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");

        try {
            switch (action != null ? action : "dashboard") {
                case "dashboard":
                    showDashboard(request, response);
                    break;
                case "medicines":
                    listMedicines(request, response);
                    break;
                case "orders":
                    listOrders(request, response);
                    break;
                case "users":
                    listUsers(request, response);
                    break;
                case "editMedicine":
                    showEditMedicineForm(request, response);
                    break;
                case "newMedicine":
                    showNewMedicineForm(request, response);
                    break;
                default:
                    showDashboard(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            try {
                showDashboard(request, response);
            } catch (Exception ex) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session) || !SessionUtil.isAdmin(session)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");

        try {
            switch (action != null ? action : "") {
                case "addMedicine":
                    addMedicine(request, response);
                    break;
                case "updateMedicine":
                    updateMedicine(request, response);
                    break;
                case "deleteMedicine":
                    deleteMedicine(request, response);
                    break;
                case "updateOrderStatus":
                    updateOrderStatus(request, response);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/admin");
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            try {
                showDashboard(request, response);
            } catch (Exception ex) {
                e.printStackTrace();
            }
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int totalOrders = orderDAO.getTotalOrdersCount();
        BigDecimal totalRevenue = orderDAO.getTotalRevenue();
        List<Order> recentOrders = orderDAO.findAll();
        if (recentOrders.size() > 10) {
            recentOrders = recentOrders.subList(0, 10);
        }

        request.setAttribute("totalOrders", totalOrders);
        request.setAttribute("totalRevenue", totalRevenue);
        request.setAttribute("recentOrders", recentOrders);
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

    private void listMedicines(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Medicine> medicines = medicineDAO.findAll();
        request.setAttribute("medicines", medicines);
        request.getRequestDispatcher("/admin/medicines.jsp").forward(request, response);
    }

    private void listOrders(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Order> orders = orderDAO.findAll();
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("/admin/orders.jsp").forward(request, response);
    }

    private void listUsers(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<User> users = userDAO.findAll();
        request.setAttribute("users", users);
        request.getRequestDispatcher("/admin/users.jsp").forward(request, response);
    }

    private void showNewMedicineForm(HttpServletRequest request, HttpServletResponse response) throws Exception {
        request.getRequestDispatcher("/admin/medicine-form.jsp").forward(request, response);
    }

    private void showEditMedicineForm(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String idParam = request.getParameter("id");

        if (StringUtils.isBlank(idParam) || !StringUtils.isNumeric(idParam)) {
            response.sendRedirect(request.getContextPath() + "/admin?action=medicines");
            return;
        }

        int medicineId = Integer.parseInt(idParam);
        Medicine medicine = medicineDAO.findById(medicineId);

        if (medicine == null) {
            response.sendRedirect(request.getContextPath() + "/admin?action=medicines");
            return;
        }

        request.setAttribute("medicine", medicine);
        request.getRequestDispatcher("/admin/medicine-form.jsp").forward(request, response);
    }

    private void addMedicine(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Medicine medicine = extractMedicineFromRequest(request);
        
        if (medicineDAO.addMedicine(medicine)) {
            response.sendRedirect(request.getContextPath() + "/admin?action=medicines&success=Medicine added successfully");
        } else {
            request.setAttribute("error", "Failed to add medicine");
            request.setAttribute("medicine", medicine);
            request.getRequestDispatcher("/admin/medicine-form.jsp").forward(request, response);
        }
    }

    private void updateMedicine(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String idParam = request.getParameter("id");

        if (StringUtils.isBlank(idParam) || !StringUtils.isNumeric(idParam)) {
            response.sendRedirect(request.getContextPath() + "/admin?action=medicines");
            return;
        }

        Medicine medicine = extractMedicineFromRequest(request);
        medicine.setId(Integer.parseInt(idParam));

        if (medicineDAO.updateMedicine(medicine)) {
            response.sendRedirect(request.getContextPath() + "/admin?action=medicines&success=Medicine updated successfully");
        } else {
            request.setAttribute("error", "Failed to update medicine");
            request.setAttribute("medicine", medicine);
            request.getRequestDispatcher("/admin/medicine-form.jsp").forward(request, response);
        }
    }

    private void deleteMedicine(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String idParam = request.getParameter("id");

        if (StringUtils.isBlank(idParam) || !StringUtils.isNumeric(idParam)) {
            response.sendRedirect(request.getContextPath() + "/admin?action=medicines");
            return;
        }

        int medicineId = Integer.parseInt(idParam);
        medicineDAO.deleteMedicine(medicineId);
        response.sendRedirect(request.getContextPath() + "/admin?action=medicines&success=Medicine deleted successfully");
    }

    private void updateOrderStatus(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String orderIdParam = request.getParameter("orderId");
        String status = request.getParameter("status");

        if (StringUtils.isBlank(orderIdParam) || !StringUtils.isNumeric(orderIdParam) || StringUtils.isBlank(status)) {
            response.sendRedirect(request.getContextPath() + "/admin?action=orders");
            return;
        }

        int orderId = Integer.parseInt(orderIdParam);
        orderDAO.updateStatus(orderId, status);
        response.sendRedirect(request.getContextPath() + "/admin?action=orders&success=Order status updated");
    }

    private Medicine extractMedicineFromRequest(HttpServletRequest request) {
        Medicine medicine = new Medicine();
        medicine.setName(request.getParameter("name"));
        medicine.setDescription(request.getParameter("description"));
        
        String priceStr = request.getParameter("price");
        if (StringUtils.isNotBlank(priceStr)) {
            medicine.setPrice(new BigDecimal(priceStr));
        }
        
        String stockStr = request.getParameter("stock");
        if (StringUtils.isNotBlank(stockStr)) {
            medicine.setStock(Integer.parseInt(stockStr));
        }
        
        medicine.setCategory(request.getParameter("category"));
        medicine.setImageUrl(request.getParameter("imageUrl"));
        medicine.setManufacturer(request.getParameter("manufacturer"));
        
        String requiresPrescription = request.getParameter("requiresPrescription");
        medicine.setRequiresPrescription("on".equals(requiresPrescription) || "true".equals(requiresPrescription));
        
        return medicine;
    }
}
