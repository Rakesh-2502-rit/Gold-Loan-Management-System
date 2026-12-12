package com.goldloan.dao;

import com.goldloan.model.GoldDetail;
import com.goldloan.model.Loan;
import com.goldloan.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    private final GoldDAO goldDAO = new GoldDAO();

    public List<Loan> findAll(String search, String status, Date from, Date to) throws SQLException {
        List<Loan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT l.*, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, c.address AS customer_address, " +
            "  a.full_name AS approved_by_name " +
            "FROM loans l " +
            "JOIN customers c ON l.customer_id = c.customer_id " +
            "LEFT JOIN admin a ON l.approved_by_admin_id = a.admin_id " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (l.loan_number LIKE ? OR CAST(l.loan_id AS CHAR) = ? OR c.full_name LIKE ? OR c.customer_code LIKE ? OR c.phone LIKE ?) ");
            String term = search.trim();
            String p = "%" + term + "%";
            params.add(p);
            params.add(term);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND l.status = ? ");
            params.add(status.trim().toUpperCase());
        }
        if (from != null) {
            sql.append("AND l.application_date >= ? ");
            params.add(from);
        }
        if (to != null) {
            sql.append("AND l.application_date <= ? ");
            params.add(to);
        }
        sql.append("ORDER BY l.loan_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Loan> findOutstandingLoans(String search, Date from, Date to) throws SQLException {
        List<Loan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT l.*, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, c.address AS customer_address, " +
            "  a.full_name AS approved_by_name " +
            "FROM loans l " +
            "JOIN customers c ON l.customer_id = c.customer_id " +
            "LEFT JOIN admin a ON l.approved_by_admin_id = a.admin_id " +
            "WHERE l.status IN ('ACTIVE', 'APPROVED') AND l.outstanding_balance > 0 "
        );
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (l.loan_number LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ?) ");
            String p = "%" + search.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (from != null) {
            sql.append("AND l.application_date >= ? ");
            params.add(from);
        }
        if (to != null) {
            sql.append("AND l.application_date <= ? ");
            params.add(to);
        }
        sql.append("ORDER BY l.outstanding_balance DESC, l.loan_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Loan findById(int loanId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            Loan loan = findById(conn, loanId, false);
            if (loan != null) {
                loan.setGoldItems(goldDAO.findByLoanId(conn, loan.getLoanId()));
            }
            return loan;
        }
    }

    public Loan findById(Connection conn, int loanId, boolean forUpdate) throws SQLException {
        String sql = "SELECT l.*, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, c.address AS customer_address, " +
                     "  a.full_name AS approved_by_name " +
                     "FROM loans l " +
                     "JOIN customers c ON l.customer_id = c.customer_id " +
                     "LEFT JOIN admin a ON l.approved_by_admin_id = a.admin_id " +
                     "WHERE l.loan_id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Loan findByLoanNumberOrId(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String trimmed = query.trim();
        String sql = "SELECT l.*, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, c.address AS customer_address, " +
                     "  a.full_name AS approved_by_name " +
                     "FROM loans l " +
                     "JOIN customers c ON l.customer_id = c.customer_id " +
                     "LEFT JOIN admin a ON l.approved_by_admin_id = a.admin_id " +
                     "WHERE l.loan_number = ? OR CAST(l.loan_id AS CHAR) = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmed);
            ps.setString(2, trimmed);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Loan loan = mapRow(rs);
                    loan.setGoldItems(goldDAO.findByLoanId(conn, loan.getLoanId()));
                    return loan;
                }
            }
        }
        return null;
    }

    public String generateNextLoanNumber(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(loan_id), 0) + 1 AS next_seq FROM loans";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int seq = 1;
            if (rs.next()) {
                seq = rs.getInt("next_seq");
            }
            return String.format("GL-%d-%04d", Year.now().getValue(), seq);
        }
    }

    public int insertLoan(Connection conn, Loan loan) throws SQLException {
        String sql = "INSERT INTO loans (loan_number, customer_id, approved_by_admin_id, total_gold_value, ltv_percentage, " +
                     "eligible_amount, principal_amount, interest_rate, duration_months, interest_amount, total_payable, " +
                     "amount_paid, outstanding_balance, status, application_date, remarks) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loan.getLoanNumber());
            ps.setInt(2, loan.getCustomerId());
            if (loan.getApprovedByAdminId() != null) {
                ps.setInt(3, loan.getApprovedByAdminId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            ps.setBigDecimal(4, loan.getTotalGoldValue());
            ps.setBigDecimal(5, loan.getLtvPercentage());
            ps.setBigDecimal(6, loan.getEligibleAmount());
            ps.setBigDecimal(7, loan.getPrincipalAmount());
            ps.setBigDecimal(8, loan.getInterestRate());
            ps.setInt(9, loan.getDurationMonths());
            ps.setBigDecimal(10, loan.getInterestAmount());
            ps.setBigDecimal(11, loan.getTotalPayable());
            ps.setBigDecimal(12, loan.getAmountPaid());
            ps.setBigDecimal(13, loan.getOutstandingBalance());
            ps.setString(14, loan.getStatus());
            ps.setDate(15, loan.getApplicationDate());
            ps.setString(16, loan.getRemarks());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    loan.setLoanId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void insertLoanGoldItems(Connection conn, int loanId, List<GoldDetail> items) throws SQLException {
        String sql = "INSERT INTO loan_gold_items (loan_id, gold_id, pledged_value) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (GoldDetail item : items) {
                ps.setInt(1, loanId);
                ps.setInt(2, item.getGoldId());
                ps.setBigDecimal(3, item.getEstimatedValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void updateApprovalStatus(Connection conn, int loanId, int adminId, String status,
                                     Date approvalDate, Date disbursementDate, Date dueDate, String remarks) throws SQLException {
        String sql = "UPDATE loans SET approved_by_admin_id = ?, status = ?, approval_date = ?, " +
                     "disbursement_date = ?, due_date = ?, remarks = ? WHERE loan_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setString(2, status);
            ps.setDate(3, approvalDate);
            ps.setDate(4, disbursementDate);
            ps.setDate(5, dueDate);
            ps.setString(6, remarks);
            ps.setInt(7, loanId);
            ps.executeUpdate();
        }
    }

    public void updateRepaymentBalances(Connection conn, int loanId, BigDecimal amountPaid,
                                        BigDecimal outstandingBalance, String status, Date closedDate) throws SQLException {
        String sql = "UPDATE loans SET amount_paid = ?, outstanding_balance = ?, status = ?, closed_date = ? WHERE loan_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, amountPaid);
            ps.setBigDecimal(2, outstandingBalance);
            ps.setString(3, status);
            ps.setDate(4, closedDate);
            ps.setInt(5, loanId);
            ps.executeUpdate();
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setLoanId(rs.getInt("loan_id"));
        l.setLoanNumber(rs.getString("loan_number"));
        l.setCustomerId(rs.getInt("customer_id"));
        l.setCustomerCode(rs.getString("customer_code"));
        l.setCustomerName(rs.getString("customer_name"));
        l.setCustomerPhone(rs.getString("customer_phone"));
        l.setCustomerAddress(rs.getString("customer_address"));
        int adminId = rs.getInt("approved_by_admin_id");
        l.setApprovedByAdminId(rs.wasNull() ? null : adminId);
        l.setApprovedByName(rs.getString("approved_by_name"));
        l.setTotalGoldValue(rs.getBigDecimal("total_gold_value"));
        l.setLtvPercentage(rs.getBigDecimal("ltv_percentage"));
        l.setEligibleAmount(rs.getBigDecimal("eligible_amount"));
        l.setPrincipalAmount(rs.getBigDecimal("principal_amount"));
        l.setInterestRate(rs.getBigDecimal("interest_rate"));
        l.setDurationMonths(rs.getInt("duration_months"));
        l.setInterestAmount(rs.getBigDecimal("interest_amount"));
        l.setTotalPayable(rs.getBigDecimal("total_payable"));
        l.setAmountPaid(rs.getBigDecimal("amount_paid"));
        l.setOutstandingBalance(rs.getBigDecimal("outstanding_balance"));
        l.setStatus(rs.getString("status"));
        l.setApplicationDate(rs.getDate("application_date"));
        l.setApprovalDate(rs.getDate("approval_date"));
        l.setDisbursementDate(rs.getDate("disbursement_date"));
        l.setDueDate(rs.getDate("due_date"));
        l.setClosedDate(rs.getDate("closed_date"));
        l.setRemarks(rs.getString("remarks"));
        l.setCreatedAt(rs.getTimestamp("created_at"));
        l.setUpdatedAt(rs.getTimestamp("updated_at"));
        return l;
    }
}
