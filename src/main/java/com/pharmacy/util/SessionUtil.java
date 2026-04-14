package com.pharmacy.util;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

public class SessionUtil {
    private static final String USER_SESSION_KEY = "userId";
    private static final String USERNAME_SESSION_KEY = "username";
    private static final String USER_ROLE_KEY = "userRole";

    private static Map<String, HttpSession> activeSessions = new HashMap<>();

    public static void setUserSession(HttpSession session, int userId, String username, String role) {
        session.setAttribute(USER_SESSION_KEY, userId);
        session.setAttribute(USERNAME_SESSION_KEY, username);
        session.setAttribute(USER_ROLE_KEY, role);
        activeSessions.put(session.getId(), session);
    }

    public static int getUserId(HttpSession session) {
        Integer userId = (Integer) session.getAttribute(USER_SESSION_KEY);
        return userId != null ? userId : -1;
    }

    public static String getUsername(HttpSession session) {
        return (String) session.getAttribute(USERNAME_SESSION_KEY);
    }

    public static String getUserRole(HttpSession session) {
        return (String) session.getAttribute(USER_ROLE_KEY);
    }

    public static boolean isAdmin(HttpSession session) {
        return "admin".equals(getUserRole(session));
    }

    public static boolean isLoggedIn(HttpSession session) {
        return getUserId(session) > 0;
    }

    public static void invalidateSession(HttpSession session) {
        if (session != null) {
            activeSessions.remove(session.getId());
            session.invalidate();
        }
    }

    public static HttpSession getSessionById(String sessionId) {
        return activeSessions.get(sessionId);
    }
}
