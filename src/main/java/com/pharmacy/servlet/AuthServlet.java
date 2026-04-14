package com.pharmacy.servlet;

import com.pharmacy.dao.RememberMeDAO;
import com.pharmacy.dao.UserDAO;
import com.pharmacy.model.User;
import com.pharmacy.util.CookieUtil;
import com.pharmacy.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.sql.SQLException;

public class AuthServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final RememberMeDAO rememberMeDAO = new RememberMeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        switch (action) {
            case "logout":
                handleLogout(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try {
            switch (action) {
                case "login":
                    handleLogin(request, response);
                    break;
                case "register":
                    handleRegister(request, response);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/");
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
            forwardToJSP(request, response, action);
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, SQLException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("rememberMe");

        if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            request.setAttribute("error", "Username and password are required");
            forwardToJSP(request, response, "login");
            return;
        }

        User user = userDAO.authenticate(username, password);

        if (user == null) {
            request.setAttribute("error", "Invalid username or password");
            forwardToJSP(request, response, "login");
            return;
        }

        HttpSession session = request.getSession(true);
        SessionUtil.setUserSession(session, user.getId(), user.getUsername(), user.getRole());
        CookieUtil.createSessionCookie(response, session.getId());

        if ("on".equals(rememberMe)) {
            String token = rememberMeDAO.createToken(user.getId());
            CookieUtil.createRememberMeCookie(response, token);
        }

        if (user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/admin");
        } else {
            String redirectUrl = (String) session.getAttribute("redirectUrl");
            session.removeAttribute("redirectUrl");
            if (redirectUrl != null) {
                response.sendRedirect(redirectUrl);
            } else {
                response.sendRedirect(request.getContextPath() + "/medicines");
            }
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, SQLException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (StringUtils.isBlank(username) || StringUtils.isBlank(email) || 
            StringUtils.isBlank(password) || StringUtils.isBlank(confirmPassword)) {
            request.setAttribute("error", "All fields are required");
            forwardToJSP(request, response, "register");
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match");
            forwardToJSP(request, response, "register");
            return;
        }

        if (password.length() < 6) {
            request.setAttribute("error", "Password must be at least 6 characters");
            forwardToJSP(request, response, "register");
            return;
        }

        if (!isValidEmail(email)) {
            request.setAttribute("error", "Invalid email format");
            forwardToJSP(request, response, "register");
            return;
        }

        User user = new User(username.trim(), email.trim().toLowerCase(), password);
        
        if (!userDAO.register(user)) {
            request.setAttribute("error", "Username or email already exists");
            forwardToJSP(request, response, "register");
            return;
        }

        request.setAttribute("success", "Registration successful! Please login.");
        forwardToJSP(request, response, "login");
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        
        if (session != null) {
            String rememberMeToken = CookieUtil.getCookieValue(request, CookieUtil.REMEMBER_ME_COOKIE_NAME);
            if (rememberMeToken != null) {
                try {
                    rememberMeDAO.deleteToken(rememberMeToken);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            
            SessionUtil.invalidateSession(session);
        }
        
        CookieUtil.deleteSessionCookie(response);
        CookieUtil.deleteRememberMeCookie(response);
        
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }

    public void checkRememberMe(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        String rememberMeToken = CookieUtil.getCookieValue(request, CookieUtil.REMEMBER_ME_COOKIE_NAME);
        
        if (rememberMeToken != null) {
            User user = rememberMeDAO.validateToken(rememberMeToken);
            
            if (user != null) {
                HttpSession session = request.getSession(true);
                SessionUtil.setUserSession(session, user.getId(), user.getUsername(), user.getRole());
                CookieUtil.createSessionCookie(response, session.getId());
                response.sendRedirect(request.getContextPath() + "/medicines");
                return;
            }
            
            CookieUtil.deleteRememberMeCookie(response);
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private void forwardToJSP(HttpServletRequest request, HttpServletResponse response, String action) throws ServletException, IOException {
        String jspPage;
        switch (action) {
            case "login":
                jspPage = "/login.jsp";
                break;
            case "register":
                jspPage = "/register.jsp";
                break;
            default:
                jspPage = "/index.jsp";
        }
        request.getRequestDispatcher(jspPage).forward(request, response);
    }
}
