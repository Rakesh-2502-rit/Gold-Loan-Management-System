package com.goldloan.dao;

import com.goldloan.model.Repayment;
import com.goldloan.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RepaymentDAO {

    private static final DateTimeFormatter TXN_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public List<Repayment> findAll(String search, Date from, Date to) throws SQLException {
        List<Repayment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, l.loan_number, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, " +
            "  a.full_name AS recorded_by_name " +
            "FROM repayments r " +
            "JOIN loans l ON r.loan_id = l.loan_id " +
            "JOIN customers c ON r.customer_id = c.customer_id " +
            "LEFT JOIN admin a ON r.recorded_by_admin_id = a.admin_id " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (r.transaction_id LIKE ? OR l.loan_number LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ?) ");
            String p = "%" + search.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (from != null) {
            sql.append("AND DATE(r.payment_date) >= ? ");
            params.add(from);
        }
        if (to != null) {
            sql.append("AND DATE(r.payment_date) <= ? ");
            params.add(to);
        }
        sql.append("ORDER BY r.payment_date DESC, r.repayment_id DESC");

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

    public List<Repayment> findByLoanId(int loanId) throws SQLException {
        List<Repayment> list = new ArrayList<>();
        String sql = "SELECT r.*, l.loan_number, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, " +
                     "  a.full_name AS recorded_by_name " +
                     "FROM repayments r " +
                     "JOIN loans l ON r.loan_id = l.loan_id " +
                     "JOIN customers c ON r.customer_id = c.customer_id " +
                     "LEFT JOIN admin a ON r.recorded_by_admin_id = a.admin_id " +
                     "WHERE r.loan_id = ? ORDER BY r.payment_date DESC, r.repayment_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Repayment findById(int repaymentId) throws SQLException {
        String sql = "SELECT r.*, l.loan_number, c.customer_code, c.full_name AS customer_name, c.phone AS customer_phone, " +
                     "  a.full_name AS recorded_by_name " +
                     "FROM repayments r " +
                     "JOIN loans l ON r.loan_id = l.loan_id " +
                     "JOIN customers c ON r.customer_id = c.customer_id " +
                     "LEFT JOIN admin a ON r.recorded_by_admin_id = a.admin_id " +
                     "WHERE r.repayment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, repaymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public String generateNextTransactionId(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(repayment_id), 0) + 1 AS next_seq FROM repayments";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int seq = 1;
            if (rs.next()) {
                seq = rs.getInt("next_seq");
            }
            String dateStr = LocalDate.now().format(TXN_DATE_FMT);
            return String.format("TXN-%s-%04d", dateStr, seq);
        }
    }

    public int insert(Connection conn, Repayment r) throws SQLException {
        String sql = "INSERT INTO repayments (transaction_id, loan_id, customer_id, recorded_by_admin_id, " +
                     "amount_paid, balance_before, balance_after, payment_mode, reference_note) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getTransactionId());
            ps.setInt(2, r.getLoanId());
            ps.setInt(3, r.getCustomerId());
            if (r.getRecordedByAdminId() != null) {
                ps.setInt(4, r.getRecordedByAdminId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.setBigDecimal(5, r.getAmountPaid());
            ps.setBigDecimal(6, r.getBalanceBefore());
            ps.setBigDecimal(7, r.getBalanceAfter());
            ps.setString(8, r.getPaymentMode());
            ps.setString(9, r.getReferenceNote());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    r.setRepaymentId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    private Repayment mapRow(ResultSet rs) throws SQLException {
        Repayment r = new Repayment();
        r.setRepaymentId(rs.getInt("repayment_id"));
        r.setTransactionId(rs.getString("transaction_id"));
        r.setLoanId(rs.getInt("loan_id"));
        r.setLoanNumber(rs.getString("loan_number"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setCustomerCode(rs.getString("customer_code"));
        r.setCustomerName(rs.getString("customer_name"));
        r.setCustomerPhone(rs.getString("customer_phone"));
        int adminId = rs.getInt("recorded_by_admin_id");
        r.setRecordedByAdminId(rs.wasNull() ? null : adminId);
        r.setRecordedByName(rs.getString("recorded_by_name"));
        r.setAmountPaid(rs.getBigDecimal("amount_paid"));
        r.setBalanceBefore(rs.getBigDecimal("balance_before"));
        r.setBalanceAfter(rs.getBigDecimal("balance_after"));
        r.setPaymentMode(rs.getString("payment_mode"));
        r.setReferenceNote(rs.getString("reference_note"));
        r.setPaymentDate(rs.getTimestamp("payment_date"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }
}
