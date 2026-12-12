package com.goldloan.controller;

import com.goldloan.dao.CustomerDAO;
import com.goldloan.dao.LoanDAO;
import com.goldloan.dao.RepaymentDAO;
import com.goldloan.model.Admin;
import com.goldloan.model.Loan;
import com.goldloan.service.LoanService;
import com.goldloan.util.AppConfig;
import com.goldloan.util.ValidationUtil;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/loans")
public class LoanServlet extends HttpServlet {

    private final LoanDAO loanDAO = new LoanDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RepaymentDAO repaymentDAO = new RepaymentDAO();
    private final LoanService loanService = new LoanService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "loans");
        transferFlashMessages(request);

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "new" -> {
                    request.setAttribute("customers", customerDAO.findAll(null));
                    request.setAttribute("ltvPercentage", AppConfig.getDefaultLtvPercentage());
                    request.setAttribute("defaultInterestRate", AppConfig.getDefaultInterestRate());
                    request.setAttribute("selectedCustomerId", ValidationUtil.parseInt(request.getParameter("customerId")));
                    request.getRequestDispatcher("/loans/apply.jsp").forward(request, response);
                }
                case "view" -> {
                    Integer id = ValidationUtil.parseInt(request.getParameter("id"));
                    if (id == null) {
                        redirectWithFlash(request, response, "error", "Invalid loan ID.");
                        return;
                    }
                    Loan loan = loanDAO.findById(id);
                    if (loan == null) {
                        redirectWithFlash(request, response, "error", "Loan application not found.");
                        return;
                    }
                    request.setAttribute("loan", loan);
                    request.setAttribute("repayments", repaymentDAO.findByLoanId(id));
                    request.getRequestDispatcher("/loans/view.jsp").forward(request, response);
                }
                case "receipt" -> {
                    Integer id = ValidationUtil.parseInt(request.getParameter("id"));
                    if (id == null) {
                        redirectWithFlash(request, response, "error", "Invalid loan ID.");
                        return;
                    }
                    Loan loan = loanDAO.findById(id);
                    if (loan == null) {
                        redirectWithFlash(request, response, "error", "Loan record not found.");
                        return;
                    }
                    request.setAttribute("loan", loan);
                    request.getRequestDispatcher("/loans/receipt.jsp").forward(request, response);
                }
                default -> {
                    String search = ValidationUtil.trimToNull(request.getParameter("search"));
                    String status = ValidationUtil.trimToNull(request.getParameter("status"));
                    LocalDate fromLocal = ValidationUtil.parseDate(request.getParameter("fromDate"));
                    LocalDate toLocal = ValidationUtil.parseDate(request.getParameter("toDate"));
                    Date from = fromLocal != null ? Date.valueOf(fromLocal) : null;
                    Date to = toLocal != null ? Date.valueOf(toLocal) : null;

                    List<Loan> loans = loanDAO.findAll(search, status, from, to);
                    request.setAttribute("loans", loans);
                    request.setAttribute("searchQuery", search);
                    request.setAttribute("statusFilter", status != null ? status : "ALL");
                    request.setAttribute("fromDate", request.getParameter("fromDate"));
                    request.setAttribute("toDate", request.getParameter("toDate"));
                    request.setAttribute("ltvPercentage", AppConfig.getDefaultLtvPercentage());
                    request.getRequestDispatcher("/loans/list.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            getServletContext().log("Loan controller error", e);
            request.setAttribute("errorMessage", "Database error while loading loan records.");
            request.getRequestDispatcher("/loans/list.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "loans");
        String action = request.getParameter("action");
        if (action == null) action = "";

        Admin admin = (Admin) request.getSession().getAttribute("loggedInAdmin");
        int adminId = admin.getAdminId();

        try {
            switch (action) {
                case "create" -> handleCreate(request, response);
                case "approve" -> handleApprove(request, response, adminId, true);
                case "sanctionOnly" -> handleApprove(request, response, adminId, false);
                case "disburse" -> handleDisburse(request, response, adminId);
                case "reject" -> handleReject(request, response, adminId);
                default -> redirectWithFlash(request, response, "error", "Unsupported loan action.");
            }
        } catch (IllegalArgumentException e) {
            if ("create".equals(action)) {
                try {
                    request.setAttribute("errorMessage", e.getMessage());
                    request.setAttribute("customers", customerDAO.findAll(null));
                    request.setAttribute("ltvPercentage", AppConfig.getDefaultLtvPercentage());
                    request.setAttribute("defaultInterestRate", AppConfig.getDefaultInterestRate());
                    request.setAttribute("selectedCustomerId", ValidationUtil.parseInt(request.getParameter("customerId")));
                    request.getRequestDispatcher("/loans/apply.jsp").forward(request, response);
                    return;
                } catch (SQLException ignored) {
                }
            }
            Integer loanId = ValidationUtil.parseInt(request.getParameter("loanId"));
            request.getSession().setAttribute("flash_error", e.getMessage());
            if (loanId != null) {
                response.sendRedirect(request.getContextPath() + "/loans?action=view&id=" + loanId);
            } else {
                response.sendRedirect(request.getContextPath() + "/loans");
            }
        } catch (SQLException e) {
            getServletContext().log("Loan write error", e);
            redirectWithFlash(request, response, "error", "Database error while processing loan request.");
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Integer customerId = ValidationUtil.parseInt(request.getParameter("customerId"));
        String[] goldIdParams = request.getParameterValues("goldIds");
        BigDecimal principal = ValidationUtil.parseBigDecimal(request.getParameter("principalAmount"));
        BigDecimal interestRate = ValidationUtil.parseBigDecimal(request.getParameter("interestRate"));
        Integer durationMonths = ValidationUtil.parseInt(request.getParameter("durationMonths"));
        String remarks = ValidationUtil.trimToNull(request.getParameter("remarks"));

        if (customerId == null) {
            throw new IllegalArgumentException("Please select a customer.");
        }
        List<Integer> goldIds = new ArrayList<>();
        if (goldIdParams != null) {
            for (String raw : goldIdParams) {
                Integer gid = ValidationUtil.parseInt(raw);
                if (gid != null) goldIds.add(gid);
            }
        }
        if (durationMonths == null) {
            throw new IllegalArgumentException("Please enter a valid loan duration in months.");
        }

        Loan created = loanService.createLoanApplication(customerId, goldIds, principal, interestRate, durationMonths, remarks);
        request.getSession().setAttribute("flash_success",
            "Loan application " + created.getLoanNumber() + " submitted for ₹" + created.getPrincipalAmount().toPlainString() + " (Status: PENDING).");
        response.sendRedirect(request.getContextPath() + "/loans?action=view&id=" + created.getLoanId());
    }

    private void handleApprove(HttpServletRequest request, HttpServletResponse response, int adminId, boolean activate)
            throws SQLException, IOException {
        Integer loanId = ValidationUtil.parseInt(request.getParameter("loanId"));
        if (loanId == null) {
            redirectWithFlash(request, response, "error", "Invalid loan ID.");
            return;
        }
        String remarks = ValidationUtil.trimToNull(request.getParameter("remarks"));
        loanService.approveLoan(loanId, adminId, activate, remarks);
        request.getSession().setAttribute("flash_success",
            activate ? "Loan approved and disbursed (Status: ACTIVE)." : "Loan sanctioned (Status: APPROVED). Ready for disbursement.");
        response.sendRedirect(request.getContextPath() + "/loans?action=view&id=" + loanId);
    }

    private void handleDisburse(HttpServletRequest request, HttpServletResponse response, int adminId)
            throws SQLException, IOException {
        Integer loanId = ValidationUtil.parseInt(request.getParameter("loanId"));
        if (loanId == null) {
            redirectWithFlash(request, response, "error", "Invalid loan ID.");
            return;
        }
        loanService.disburseApprovedLoan(loanId, adminId);
        request.getSession().setAttribute("flash_success", "Loan disbursed successfully (Status: ACTIVE).");
        response.sendRedirect(request.getContextPath() + "/loans?action=view&id=" + loanId);
    }

    private void handleReject(HttpServletRequest request, HttpServletResponse response, int adminId)
            throws SQLException, IOException {
        Integer loanId = ValidationUtil.parseInt(request.getParameter("loanId"));
        if (loanId == null) {
            redirectWithFlash(request, response, "error", "Invalid loan ID.");
            return;
        }
        String remarks = ValidationUtil.trimToNull(request.getParameter("remarks"));
        loanService.rejectLoan(loanId, adminId, remarks);
        request.getSession().setAttribute("flash_success", "Loan application rejected and pledged gold items returned to AVAILABLE status.");
        response.sendRedirect(request.getContextPath() + "/loans?action=view&id=" + loanId);
    }

    private void redirectWithFlash(HttpServletRequest request, HttpServletResponse response, String type, String msg)
            throws IOException {
        request.getSession().setAttribute("flash_" + type, msg);
        response.sendRedirect(request.getContextPath() + "/loans");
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
