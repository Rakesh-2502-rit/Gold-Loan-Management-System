package com.goldloan.controller;

import com.goldloan.dao.LoanDAO;
import com.goldloan.dao.RepaymentDAO;
import com.goldloan.model.Admin;
import com.goldloan.model.Loan;
import com.goldloan.model.Repayment;
import com.goldloan.service.RepaymentService;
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
import java.util.List;
import java.util.UUID;

@WebServlet("/repayments")
public class RepaymentServlet extends HttpServlet {

    private static final String NONCE_ATTR = "repaymentSubmissionNonce";

    private final LoanDAO loanDAO = new LoanDAO();
    private final RepaymentDAO repaymentDAO = new RepaymentDAO();
    private final RepaymentService repaymentService = new RepaymentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "repayments");
        transferFlashMessages(request);

        String action = request.getParameter("action");
        try {
            if ("receipt".equals(action)) {
                Integer repaymentId = ValidationUtil.parseInt(request.getParameter("id"));
                if (repaymentId == null) {
                    redirectWithFlash(request, response, "error", "Invalid repayment receipt ID.");
                    return;
                }
                Repayment repayment = repaymentDAO.findById(repaymentId);
                if (repayment == null) {
                    redirectWithFlash(request, response, "error", "Repayment transaction not found.");
                    return;
                }
                Loan loan = loanDAO.findById(repayment.getLoanId());
                request.setAttribute("repayment", repayment);
                request.setAttribute("loan", loan);
                request.getRequestDispatcher("/repayments/receipt.jsp").forward(request, response);
                return;
            }

            String loanQuery = ValidationUtil.trimToNull(request.getParameter("loanQuery"));
            if (loanQuery != null) {
                Loan foundLoan = loanDAO.findByLoanNumberOrId(loanQuery);
                if (foundLoan == null) {
                    request.setAttribute("lookupError", "No loan found matching \"" + loanQuery + "\". Try Loan Number (e.g., GL-2026-0001) or Loan ID.");
                } else {
                    request.setAttribute("selectedLoan", foundLoan);
                    request.setAttribute("loanRepayments", repaymentDAO.findByLoanId(foundLoan.getLoanId()));
                }
                request.setAttribute("loanQuery", loanQuery);
            }

            // Generate single-use submission token to prevent duplicate transactions on double-submit
            String nonce = UUID.randomUUID().toString();
            request.getSession().setAttribute(NONCE_ATTR, nonce);
            request.setAttribute("repaymentNonce", nonce);

            String historySearch = ValidationUtil.trimToNull(request.getParameter("search"));
            LocalDate fromLocal = ValidationUtil.parseDate(request.getParameter("fromDate"));
            LocalDate toLocal = ValidationUtil.parseDate(request.getParameter("toDate"));
            Date from = fromLocal != null ? Date.valueOf(fromLocal) : null;
            Date to = toLocal != null ? Date.valueOf(toLocal) : null;

            List<Repayment> history = repaymentDAO.findAll(historySearch, from, to);
            request.setAttribute("repayments", history);
            request.setAttribute("activeLoans", loanDAO.findAll(null, "ACTIVE", null, null));
            request.setAttribute("searchQuery", historySearch);
            request.setAttribute("fromDate", request.getParameter("fromDate"));
            request.setAttribute("toDate", request.getParameter("toDate"));

            request.getRequestDispatcher("/repayments/index.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Repayment controller error", e);
            request.setAttribute("errorMessage", "Database error while loading repayments.");
            request.getRequestDispatcher("/repayments/index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "repayments");
        HttpSession session = request.getSession();

        // Duplicate transaction submission protection
        String expectedNonce = (String) session.getAttribute(NONCE_ATTR);
        String providedNonce = request.getParameter("repaymentNonce");
        if (expectedNonce == null || !expectedNonce.equals(providedNonce)) {
            redirectWithFlash(request, response, "error",
                "Duplicate or expired payment submission blocked. Please verify repayment history before retrying.");
            return;
        }
        session.removeAttribute(NONCE_ATTR);

        Integer loanId = ValidationUtil.parseInt(request.getParameter("loanId"));
        String loanQuery = ValidationUtil.trimToNull(request.getParameter("loanQuery"));
        BigDecimal amountPaid = ValidationUtil.parseBigDecimal(request.getParameter("amountPaid"));
        String paymentMode = ValidationUtil.trimToNull(request.getParameter("paymentMode"));
        String referenceNote = ValidationUtil.trimToNull(request.getParameter("referenceNote"));
        Admin admin = (Admin) session.getAttribute("loggedInAdmin");

        if (loanId == null) {
            redirectWithFlash(request, response, "error", "Please select a valid loan account.");
            return;
        }

        try {
            Repayment saved = repaymentService.recordRepayment(loanId, amountPaid, paymentMode, referenceNote, admin.getAdminId());
            String msg = "Repayment " + saved.getTransactionId() + " recorded for ₹" + saved.getAmountPaid().toPlainString() + ".";
            if (saved.getBalanceAfter().compareTo(BigDecimal.ZERO) == 0) {
                msg += " Loan is now CLOSED and pledged gold has been marked RELEASED.";
            }
            session.setAttribute("flash_success", msg);
            session.setAttribute("flash_receipt_id", saved.getRepaymentId());
            String redirectTarget = request.getContextPath() + "/repayments?loanQuery=" +
                java.net.URLEncoder.encode(loanQuery != null ? loanQuery : String.valueOf(loanId), java.nio.charset.StandardCharsets.UTF_8);
            response.sendRedirect(redirectTarget);
        } catch (IllegalArgumentException e) {
            session.setAttribute("flash_error", e.getMessage());
            String redirectTarget = request.getContextPath() + "/repayments?loanQuery=" +
                java.net.URLEncoder.encode(loanQuery != null ? loanQuery : String.valueOf(loanId), java.nio.charset.StandardCharsets.UTF_8);
            response.sendRedirect(redirectTarget);
        } catch (SQLException e) {
            getServletContext().log("Repayment write error", e);
            redirectWithFlash(request, response, "error", "Database transaction failed while recording repayment.");
        }
    }

    private void redirectWithFlash(HttpServletRequest request, HttpServletResponse response, String type, String msg)
            throws IOException {
        request.getSession().setAttribute("flash_" + type, msg);
        response.sendRedirect(request.getContextPath() + "/repayments");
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
        Object r = session.getAttribute("flash_receipt_id");
        if (r != null) {
            request.setAttribute("newReceiptId", r);
            session.removeAttribute("flash_receipt_id");
        }
    }
}
