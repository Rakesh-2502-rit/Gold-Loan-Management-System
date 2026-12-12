package com.goldloan.controller;

import com.goldloan.dao.CustomerDAO;
import com.goldloan.dao.LoanDAO;
import com.goldloan.dao.RepaymentDAO;
import com.goldloan.model.Customer;
import com.goldloan.model.Loan;
import com.goldloan.model.Repayment;
import com.goldloan.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final LoanDAO loanDAO = new LoanDAO();
    private final RepaymentDAO repaymentDAO = new RepaymentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "reports");

        String type = ValidationUtil.trimToNull(request.getParameter("type"));
        if (type == null) type = "active_loans";

        String search = ValidationUtil.trimToNull(request.getParameter("search"));
        LocalDate fromLocal = ValidationUtil.parseDate(request.getParameter("fromDate"));
        LocalDate toLocal = ValidationUtil.parseDate(request.getParameter("toDate"));

        if ("daily_collection".equals(type) && fromLocal == null && toLocal == null) {
            fromLocal = LocalDate.now();
            toLocal = LocalDate.now();
        }

        Date from = fromLocal != null ? Date.valueOf(fromLocal) : null;
        Date to = toLocal != null ? Date.valueOf(toLocal) : null;
        boolean exportCsv = "csv".equalsIgnoreCase(request.getParameter("export"));

        request.setAttribute("reportType", type);
        request.setAttribute("searchQuery", search);
        request.setAttribute("fromDate", fromLocal != null ? fromLocal.toString() : "");
        request.setAttribute("toDate", toLocal != null ? toLocal.toString() : "");

        try {
            switch (type) {
                case "customers" -> {
                    List<Customer> rows = customerDAO.findByDateRange(from, to, search);
                    if (exportCsv) {
                        exportCustomersCsv(response, rows);
                        return;
                    }
                    request.setAttribute("customerRows", rows);
                    request.setAttribute("reportTitle", "Customer Directory Report");
                }
                case "closed_loans" -> {
                    List<Loan> rows = loanDAO.findAll(search, "CLOSED", from, to);
                    if (exportCsv) {
                        exportLoansCsv(response, "closed_loans_report.csv", rows);
                        return;
                    }
                    request.setAttribute("loanRows", rows);
                    request.setAttribute("reportTitle", "Closed Gold Loans Report");
                }
                case "pending_loans" -> {
                    List<Loan> rows = loanDAO.findAll(search, "PENDING", from, to);
                    if (exportCsv) {
                        exportLoansCsv(response, "pending_loans_report.csv", rows);
                        return;
                    }
                    request.setAttribute("loanRows", rows);
                    request.setAttribute("reportTitle", "Pending Loan Applications Report");
                }
                case "repayments", "daily_collection" -> {
                    List<Repayment> rows = repaymentDAO.findAll(search, from, to);
                    if (exportCsv) {
                        exportRepaymentsCsv(response, type + "_report.csv", rows);
                        return;
                    }
                    BigDecimal totalCollected = BigDecimal.ZERO;
                    for (Repayment r : rows) {
                        totalCollected = totalCollected.add(r.getAmountPaid());
                    }
                    request.setAttribute("repaymentRows", rows);
                    request.setAttribute("totalCollected", totalCollected);
                    request.setAttribute("reportTitle",
                        "daily_collection".equals(type) ? "Daily Collection Report" : "Repayment History Report");
                }
                case "outstanding" -> {
                    List<Loan> rows = loanDAO.findOutstandingLoans(search, from, to);
                    if (exportCsv) {
                        exportLoansCsv(response, "outstanding_balance_report.csv", rows);
                        return;
                    }
                    BigDecimal totalOutstanding = BigDecimal.ZERO;
                    for (Loan l : rows) {
                        totalOutstanding = totalOutstanding.add(l.getOutstandingBalance());
                    }
                    request.setAttribute("loanRows", rows);
                    request.setAttribute("totalOutstanding", totalOutstanding);
                    request.setAttribute("reportTitle", "Outstanding Loan Balance Report");
                }
                default -> {
                    List<Loan> rows = loanDAO.findAll(search, "ACTIVE", from, to);
                    if (exportCsv) {
                        exportLoansCsv(response, "active_loans_report.csv", rows);
                        return;
                    }
                    request.setAttribute("reportType", "active_loans");
                    request.setAttribute("loanRows", rows);
                    request.setAttribute("reportTitle", "Active Gold Loans Report");
                }
            }
            request.getRequestDispatcher("/reports/index.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Report generation error", e);
            request.setAttribute("errorMessage", "Database error while generating report.");
            request.getRequestDispatcher("/reports/index.jsp").forward(request, response);
        }
    }

    private void exportCustomersCsv(HttpServletResponse response, List<Customer> rows) throws IOException {
        setupCsvHeaders(response, "customers_report.csv");
        try (PrintWriter out = response.getWriter()) {
            out.println("Customer Code,Full Name,Gender,DOB,Phone,Email,ID Proof Type,ID Proof Ref,Registration Date");
            for (Customer c : rows) {
                out.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                    ValidationUtil.csvEscape(c.getCustomerCode()),
                    ValidationUtil.csvEscape(c.getFullName()),
                    ValidationUtil.csvEscape(c.getGender()),
                    ValidationUtil.csvEscape(String.valueOf(c.getDateOfBirth())),
                    ValidationUtil.csvEscape(c.getPhone()),
                    ValidationUtil.csvEscape(c.getEmail() != null ? c.getEmail() : ""),
                    ValidationUtil.csvEscape(c.getIdProofType()),
                    ValidationUtil.csvEscape(c.getIdProofRef()),
                    ValidationUtil.csvEscape(String.valueOf(c.getRegistrationDate())));
            }
        }
    }

    private void exportLoansCsv(HttpServletResponse response, String filename, List<Loan> rows) throws IOException {
        setupCsvHeaders(response, filename);
        try (PrintWriter out = response.getWriter()) {
            out.println("Loan Number,Customer Code,Customer Name,Gold Value,Principal,Interest Rate %,Duration Months,Interest Amount,Total Payable,Amount Paid,Outstanding Balance,Status,Application Date,Due Date");
            for (Loan l : rows) {
                out.printf("%s,%s,%s,%s,%s,%s,%d,%s,%s,%s,%s,%s,%s,%s%n",
                    ValidationUtil.csvEscape(l.getLoanNumber()),
                    ValidationUtil.csvEscape(l.getCustomerCode()),
                    ValidationUtil.csvEscape(l.getCustomerName()),
                    l.getTotalGoldValue().toPlainString(),
                    l.getPrincipalAmount().toPlainString(),
                    l.getInterestRate().toPlainString(),
                    l.getDurationMonths(),
                    l.getInterestAmount().toPlainString(),
                    l.getTotalPayable().toPlainString(),
                    l.getAmountPaid().toPlainString(),
                    l.getOutstandingBalance().toPlainString(),
                    ValidationUtil.csvEscape(l.getStatus()),
                    ValidationUtil.csvEscape(String.valueOf(l.getApplicationDate())),
                    ValidationUtil.csvEscape(l.getDueDate() != null ? l.getDueDate().toString() : ""));
            }
        }
    }

    private void exportRepaymentsCsv(HttpServletResponse response, String filename, List<Repayment> rows) throws IOException {
        setupCsvHeaders(response, filename);
        try (PrintWriter out = response.getWriter()) {
            out.println("Transaction ID,Loan Number,Customer Code,Customer Name,Amount Paid,Balance Before,Balance After,Payment Mode,Payment Date,Reference Note");
            for (Repayment r : rows) {
                out.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                    ValidationUtil.csvEscape(r.getTransactionId()),
                    ValidationUtil.csvEscape(r.getLoanNumber()),
                    ValidationUtil.csvEscape(r.getCustomerCode()),
                    ValidationUtil.csvEscape(r.getCustomerName()),
                    r.getAmountPaid().toPlainString(),
                    r.getBalanceBefore().toPlainString(),
                    r.getBalanceAfter().toPlainString(),
                    ValidationUtil.csvEscape(r.getPaymentMode()),
                    ValidationUtil.csvEscape(String.valueOf(r.getPaymentDate())),
                    ValidationUtil.csvEscape(r.getReferenceNote() != null ? r.getReferenceNote() : ""));
            }
        }
    }

    private void setupCsvHeaders(HttpServletResponse response, String filename) {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
    }
}
