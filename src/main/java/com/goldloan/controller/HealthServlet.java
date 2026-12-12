package com.goldloan.controller;

import com.goldloan.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;

/**
 * Production health-check endpoint for cloud hosting platforms (Render / load balancers).
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        boolean dbUp = DBConnection.isHealthy();
        if (dbUp) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(
                "{\"status\":\"UP\",\"service\":\"gold-loan-management-system\",\"database\":\"CONNECTED\",\"timestamp\":\"" + Instant.now() + "\"}"
            );
        } else {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.getWriter().write(
                "{\"status\":\"DOWN\",\"service\":\"gold-loan-management-system\",\"database\":\"DISCONNECTED\",\"timestamp\":\"" + Instant.now() + "\"}"
            );
        }
    }
}
