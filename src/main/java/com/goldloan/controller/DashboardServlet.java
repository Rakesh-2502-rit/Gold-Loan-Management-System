package com.goldloan.controller;

import com.goldloan.dao.DashboardDAO;
import com.goldloan.model.DashboardStats;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            DashboardStats stats = dashboardDAO.loadDashboardStats();
            request.setAttribute("stats", stats);

            // Serialize chart datasets cleanly for Chart.js
            List<String> statusLabels = new ArrayList<>(stats.getLoanStatusCounts().keySet());
            List<Integer> statusValues = new ArrayList<>(stats.getLoanStatusCounts().values());
            request.setAttribute("statusLabelsJson", gson.toJson(statusLabels));
            request.setAttribute("statusValuesJson", gson.toJson(statusValues));

            List<String> monthLabels = new ArrayList<>();
            List<String> monthAmounts = new ArrayList<>();
            for (DashboardStats.MonthlyCollection mc : stats.getMonthlyCollections()) {
                monthLabels.add(mc.getMonthLabel());
                monthAmounts.add(mc.getAmount().toPlainString());
            }
            request.setAttribute("monthLabelsJson", gson.toJson(monthLabels));
            request.setAttribute("monthAmountsJson", gson.toJson(monthAmounts));

            request.setAttribute("activeNav", "dashboard");
            request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Error loading dashboard metrics", e);
            request.setAttribute("errorMessage", "Failed to load dashboard statistics from database.");
            request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
        }
    }
}
