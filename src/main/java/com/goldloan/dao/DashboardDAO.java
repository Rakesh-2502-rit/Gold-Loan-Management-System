package com.goldloan.dao;

import com.goldloan.model.Customer;
import com.goldloan.model.DashboardStats;
import com.goldloan.model.Repayment;
import com.goldloan.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {

    public DashboardStats loadDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Total customers
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM customers");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalCustomers(rs.getInt(1));
                }
            }

            // 2. Loan counts & financial aggregates
            String loanAggSql =
                "SELECT " +
                "  COUNT(*) AS total_loans, " +
                "  SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END) AS active_loans, " +
                "  SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_loans, " +
                "  SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) AS approved_loans, " +
                "  SUM(CASE WHEN status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected_loans, " +
                "  SUM(CASE WHEN status = 'CLOSED' THEN 1 ELSE 0 END) AS closed_loans, " +
                "  COALESCE(SUM(CASE WHEN status IN ('APPROVED', 'ACTIVE', 'CLOSED') THEN principal_amount ELSE 0 END), 0.00) AS total_loan_amount, " +
                "  COALESCE(SUM(CASE WHEN status IN ('APPROVED', 'ACTIVE') THEN outstanding_balance ELSE 0 END), 0.00) AS total_outstanding " +
                "FROM loans";
            try (PreparedStatement ps = conn.prepareStatement(loanAggSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalLoans(rs.getInt("total_loans"));
                    stats.setActiveLoans(rs.getInt("active_loans"));
                    stats.setPendingLoans(rs.getInt("pending_loans"));
                    stats.setApprovedLoans(rs.getInt("approved_loans"));
                    stats.setRejectedLoans(rs.getInt("rejected_loans"));
                    stats.setClosedLoans(rs.getInt("closed_loans"));
                    stats.setTotalLoanAmount(nonNull(rs.getBigDecimal("total_loan_amount")));
                    stats.setTotalOutstandingBalance(nonNull(rs.getBigDecimal("total_outstanding")));
                }
            }

            Map<String, Integer> statusMap = new LinkedHashMap<>();
            statusMap.put("ACTIVE", stats.getActiveLoans());
            statusMap.put("PENDING", stats.getPendingLoans());
            statusMap.put("APPROVED", stats.getApprovedLoans());
            statusMap.put("CLOSED", stats.getClosedLoans());
            statusMap.put("REJECTED", stats.getRejectedLoans());
            stats.setLoanStatusCounts(statusMap);

            // 3. Total repayments collected
            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(amount_paid), 0.00) FROM repayments");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalRepaymentsCollected(nonNull(rs.getBigDecimal(1)));
                }
            }

            // 4. Total pledged gold value
            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(estimated_value), 0.00) FROM gold_details WHERE status = 'PLEDGED'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalPledgedGoldValue(nonNull(rs.getBigDecimal(1)));
                }
            }

            // 5. Monthly repayment totals (chronological)
            String monthlySql =
                "SELECT DATE_FORMAT(payment_date, '%Y-%m') AS ym, " +
                "       DATE_FORMAT(payment_date, '%b %Y') AS label, " +
                "       COALESCE(SUM(amount_paid), 0.00) AS total_amt " +
                "FROM repayments " +
                "GROUP BY ym, label " +
                "ORDER BY ym ASC " +
                "LIMIT 12";
            try (PreparedStatement ps = conn.prepareStatement(monthlySql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getMonthlyCollections().add(
                        new DashboardStats.MonthlyCollection(
                            rs.getString("label"),
                            nonNull(rs.getBigDecimal("total_amt"))
                        )
                    );
                }
            }

            // 6. Recently registered customers (top 5)
            String recentCustSql =
                "SELECT customer_id, customer_code, full_name, phone, email, registration_date " +
                "FROM customers ORDER BY customer_id DESC LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(recentCustSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer c = new Customer();
                    c.setCustomerId(rs.getInt("customer_id"));
                    c.setCustomerCode(rs.getString("customer_code"));
                    c.setFullName(rs.getString("full_name"));
                    c.setPhone(rs.getString("phone"));
                    c.setEmail(rs.getString("email"));
                    c.setRegistrationDate(rs.getDate("registration_date"));
                    stats.getRecentCustomers().add(c);
                }
            }

            // 7. Recent repayment transactions (top 6)
            String recentTxnSql =
                "SELECT r.repayment_id, r.transaction_id, r.loan_id, l.loan_number, " +
                "       r.customer_id, c.customer_code, c.full_name AS customer_name, " +
                "       r.amount_paid, r.balance_after, r.payment_mode, r.payment_date " +
                "FROM repayments r " +
                "JOIN loans l ON r.loan_id = l.loan_id " +
                "JOIN customers c ON r.customer_id = c.customer_id " +
                "ORDER BY r.payment_date DESC, r.repayment_id DESC LIMIT 6";
            try (PreparedStatement ps = conn.prepareStatement(recentTxnSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Repayment r = new Repayment();
                    r.setRepaymentId(rs.getInt("repayment_id"));
                    r.setTransactionId(rs.getString("transaction_id"));
                    r.setLoanId(rs.getInt("loan_id"));
                    r.setLoanNumber(rs.getString("loan_number"));
                    r.setCustomerId(rs.getInt("customer_id"));
                    r.setCustomerCode(rs.getString("customer_code"));
                    r.setCustomerName(rs.getString("customer_name"));
                    r.setAmountPaid(nonNull(rs.getBigDecimal("amount_paid")));
                    r.setBalanceAfter(nonNull(rs.getBigDecimal("balance_after")));
                    r.setPaymentMode(rs.getString("payment_mode"));
                    r.setPaymentDate(rs.getTimestamp("payment_date"));
                    stats.getRecentTransactions().add(r);
                }
            }
        }
        return stats;
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
