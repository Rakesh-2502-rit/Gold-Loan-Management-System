package com.goldloan.controller;

import com.goldloan.model.Admin;
import com.goldloan.service.AuthService;
import com.goldloan.util.CsrfUtil;
import com.goldloan.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        if (session.getAttribute("loggedInAdmin") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        CsrfUtil.ensureToken(session);

        String err = request.getParameter("error");
        if ("unauthorized".equals(err)) {
            request.setAttribute("errorMessage", "Please sign in to access the Gold Loan Management portal.");
        } else if ("logout".equals(request.getParameter("status"))) {
            request.setAttribute("successMessage", "You have been securely logged out.");
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            request.setAttribute("errorMessage", "Security token expired. Please try signing in again.");
            CsrfUtil.ensureToken(request.getSession(true));
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        String username = ValidationUtil.trimToNull(request.getParameter("username"));
        String password = request.getParameter("password");

        if (username == null || password == null || password.isEmpty()) {
            request.setAttribute("errorMessage", "Username and password are required.");
            request.setAttribute("enteredUsername", username);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        try {
            Admin admin = authService.authenticate(username, password);
            if (admin == null) {
                request.setAttribute("errorMessage", "Invalid username or password. Please verify your credentials.");
                request.setAttribute("enteredUsername", username);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            // Prevent session fixation
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setMaxInactiveInterval(30 * 60); // 30 minutes
            admin.setPasswordHash(null); // Never keep password hash in session
            newSession.setAttribute("loggedInAdmin", admin);
            CsrfUtil.rotateToken(newSession);

            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            getServletContext().log("Database error during authentication", e);
            request.setAttribute("errorMessage", "Unable to connect to authentication database. Please check database configuration.");
            request.setAttribute("enteredUsername", username);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
