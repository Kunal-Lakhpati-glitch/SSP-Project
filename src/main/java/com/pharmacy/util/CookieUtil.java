package com.pharmacy.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.UUID;

public class CookieUtil {
    public static final String SESSION_COOKIE_NAME = "PHARMACY_SESSION";
    public static final String REMEMBER_ME_COOKIE_NAME = "PHARMACY_REMEMBER";
    public static final int SESSION_MAX_AGE = 1800;
    public static final int REMEMBER_ME_MAX_AGE = 604800;

    public static String generateSessionId() {
        return UUID.randomUUID().toString();
    }

    public static void createSessionCookie(HttpServletResponse response, String sessionId) {
        Cookie cookie = new Cookie(SESSION_COOKIE_NAME, sessionId);
        cookie.setMaxAge(SESSION_MAX_AGE);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    public static void createRememberMeCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(REMEMBER_ME_COOKIE_NAME, token);
        cookie.setMaxAge(REMEMBER_ME_MAX_AGE);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    public static String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public static void deleteCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    public static void deleteSessionCookie(HttpServletResponse response) {
        deleteCookie(response, SESSION_COOKIE_NAME);
    }

    public static void deleteRememberMeCookie(HttpServletResponse response) {
        deleteCookie(response, REMEMBER_ME_COOKIE_NAME);
    }
}
