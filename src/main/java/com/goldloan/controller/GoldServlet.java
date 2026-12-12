package com.goldloan.controller;

import com.goldloan.dao.CustomerDAO;
import com.goldloan.dao.GoldDAO;
import com.goldloan.model.GoldDetail;
import com.goldloan.service.GoldValuationService;
import com.goldloan.util.ValidationUtil;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/gold")
public class GoldServlet extends HttpServlet {

    private final GoldDAO goldDAO = new GoldDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final GoldValuationService valuationService = new GoldValuationService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "gold");
        transferFlashMessages(request);

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "availableByCustomer" -> {
                    Integer customerId = ValidationUtil.parseInt(request.getParameter("customerId"));
                    response.setContentType("application/json;charset=UTF-8");
                    if (customerId == null) {
                        response.getWriter().write("[]");
                        return;
                    }
                    List<GoldDetail> items = goldDAO.findAvailableByCustomerId(customerId);
                    response.getWriter().write(gson.toJson(items));
                }
                case "new" -> {
                    request.setAttribute("customers", customerDAO.findAll(null));
                    request.setAttribute("selectedCustomerId", ValidationUtil.parseInt(request.getParameter("customerId")));
                    request.setAttribute("formMode", "create");
                    request.setAttribute("today", LocalDate.now().toString());
                    request.getRequestDispatcher("/gold/form.jsp").forward(request, response);
                }
                case "edit" -> {
                    Integer id = ValidationUtil.parseInt(request.getParameter("id"));
                    if (id == null) {
                        redirectWithFlash(request, response, "error", "Invalid gold item ID.");
                        return;
                    }
                    GoldDetail gold = goldDAO.findById(id);
                    if (gold == null) {
                        redirectWithFlash(request, response, "error", "Gold record not found.");
                        return;
                    }
                    if (!"AVAILABLE".equalsIgnoreCase(gold.getStatus())) {
                        redirectWithFlash(request, response, "error", "Only AVAILABLE gold items can be edited (current status: " + gold.getStatus() + ").");
                        return;
                    }
                    request.setAttribute("gold", gold);
                    request.setAttribute("customers", customerDAO.findAll(null));
                    request.setAttribute("formMode", "edit");
                    request.getRequestDispatcher("/gold/form.jsp").forward(request, response);
                }
                default -> {
                    String search = ValidationUtil.trimToNull(request.getParameter("search"));
                    String status = ValidationUtil.trimToNull(request.getParameter("status"));
                    Integer customerId = ValidationUtil.parseInt(request.getParameter("customerId"));
                    List<GoldDetail> goldList = goldDAO.findAll(search, status, customerId);
                    request.setAttribute("goldList", goldList);
                    request.setAttribute("searchQuery", search);
                    request.setAttribute("statusFilter", status != null ? status : "ALL");
                    request.getRequestDispatcher("/gold/list.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            getServletContext().log("Gold controller error", e);
            request.setAttribute("errorMessage", "Database error while loading gold pledge records.");
            request.getRequestDispatcher("/gold/list.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "gold");
        String action = request.getParameter("action");
        if (action == null) action = "";

        try {
            switch (action) {
                case "create" -> handleCreate(request, response);
                case "update" -> handleUpdate(request, response);
                case "delete" -> handleDelete(request, response);
                default -> redirectWithFlash(request, response, "error", "Unsupported gold operation.");
            }
        } catch (SQLException e) {
            getServletContext().log("Gold write error", e);
            redirectWithFlash(request, response, "error", "Database operation failed while saving gold details.");
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        GoldDetail g = new GoldDetail();
        String err = populateAndValidate(request, g, false);
        if (err != null) {
            request.setAttribute("errorMessage", err);
            request.setAttribute("gold", g);
            request.setAttribute("customers", customerDAO.findAll(null));
            request.setAttribute("formMode", "create");
            request.getRequestDispatcher("/gold/form.jsp").forward(request, response);
            return;
        }
        g.setStatus("AVAILABLE");
        goldDAO.insert(g);
        redirectWithFlash(request, response, "success",
            "Gold item " + g.getGoldCode() + " registered with estimated value ₹" + g.getEstimatedValue().toPlainString() + ".");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = ValidationUtil.parseInt(request.getParameter("goldId"));
        if (id == null) {
            redirectWithFlash(request, response, "error", "Invalid gold ID.");
            return;
        }
        GoldDetail existing = goldDAO.findById(id);
        if (existing == null) {
            redirectWithFlash(request, response, "error", "Gold item not found.");
            return;
        }
        if (!"AVAILABLE".equalsIgnoreCase(existing.getStatus())) {
            redirectWithFlash(request, response, "error", "Cannot edit gold item that is already pledged or released.");
            return;
        }
        String err = populateAndValidate(request, existing, true);
        if (err != null) {
            request.setAttribute("errorMessage", err);
            request.setAttribute("gold", existing);
            request.setAttribute("customers", customerDAO.findAll(null));
            request.setAttribute("formMode", "edit");
            request.getRequestDispatcher("/gold/form.jsp").forward(request, response);
            return;
        }
        goldDAO.update(existing);
        redirectWithFlash(request, response, "success",
            "Gold item " + existing.getGoldCode() + " updated (Estimated value: ₹" + existing.getEstimatedValue().toPlainString() + ").");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Integer id = ValidationUtil.parseInt(request.getParameter("goldId"));
        if (id == null) {
            redirectWithFlash(request, response, "error", "Invalid gold item ID.");
            return;
        }
        GoldDetail existing = goldDAO.findById(id);
        if (existing == null) {
            redirectWithFlash(request, response, "error", "Gold item not found.");
            return;
        }
        if (!"AVAILABLE".equalsIgnoreCase(existing.getStatus()) || goldDAO.isLinkedToLoan(id)) {
            redirectWithFlash(request, response, "error",
                "Cannot delete gold item " + existing.getGoldCode() + " because it is linked to loan history.");
            return;
        }
        goldDAO.delete(id);
        redirectWithFlash(request, response, "success", "Gold item " + existing.getGoldCode() + " deleted.");
    }

    private String populateAndValidate(HttpServletRequest request, GoldDetail g, boolean isEdit) throws SQLException {
        Integer customerId = isEdit ? g.getCustomerId() : ValidationUtil.parseInt(request.getParameter("customerId"));
        String itemType = ValidationUtil.trimToNull(request.getParameter("itemType"));
        String description = ValidationUtil.trimToNull(request.getParameter("description"));
        BigDecimal grossWeight = ValidationUtil.parseBigDecimal(request.getParameter("grossWeight"));
        BigDecimal netWeight = ValidationUtil.parseBigDecimal(request.getParameter("netWeight"));
        Integer purityCarats = ValidationUtil.parseInt(request.getParameter("purityCarats"));
        BigDecimal marketPrice = ValidationUtil.parseBigDecimal(request.getParameter("marketPricePerGram"));
        LocalDate pledgeDate = ValidationUtil.parseDate(request.getParameter("pledgeDate"));

        if (customerId != null) g.setCustomerId(customerId);
        g.setItemType(itemType);
        g.setDescription(description);
        g.setGrossWeight(grossWeight);
        g.setNetWeight(netWeight);
        if (purityCarats != null) g.setPurityCarats(purityCarats);
        g.setMarketPricePerGram(marketPrice);
        g.setPledgeDate(pledgeDate != null ? Date.valueOf(pledgeDate) : Date.valueOf(LocalDate.now()));

        if (customerId == null || customerDAO.findById(customerId) == null) {
            return "Please select a valid registered customer.";
        }
        if (itemType == null || itemType.length() < 2 || itemType.length() > 60) {
            return "Gold item type is required (2-60 characters).";
        }
        if (description == null || description.length() < 3 || description.length() > 255) {
            return "Gold description must be between 3 and 255 characters.";
        }
        if (grossWeight == null || grossWeight.compareTo(BigDecimal.ZERO) <= 0) {
            return "Gross weight must be greater than zero.";
        }
        if (netWeight == null || netWeight.compareTo(BigDecimal.ZERO) <= 0) {
            return "Net gold weight must be greater than zero.";
        }
        if (netWeight.compareTo(grossWeight) > 0) {
            return "Net gold weight cannot exceed gross weight.";
        }
        if (purityCarats == null || purityCarats < 1 || purityCarats > 24) {
            return "Purity in carats must be between 1K and 24K.";
        }
        if (marketPrice == null || marketPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return "Market price per gram must be greater than zero.";
        }

        BigDecimal purityPct = valuationService.getPurityPercentage(purityCarats);
        BigDecimal estimatedValue = valuationService.calculateEstimatedValue(netWeight, marketPrice, purityCarats);
        g.setPurityPercentage(purityPct);
        g.setEstimatedValue(estimatedValue);
        return null;
    }

    private void redirectWithFlash(HttpServletRequest request, HttpServletResponse response, String type, String msg)
            throws IOException {
        request.getSession().setAttribute("flash_" + type, msg);
        response.sendRedirect(request.getContextPath() + "/gold");
    }

    private void transferFlashMessages(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        Object s = session.getAttribute("flash_success");
        if (s != null) {
            request.setAttribute("successMessage", s);
            session.removeAttribute("flash_success");
        }
        Object e = session.getAttribute("flash_error");
        if (e != null) {
            request.setAttribute("errorMessage", e);
            session.removeAttribute("flash_error");
        }
    }
}
