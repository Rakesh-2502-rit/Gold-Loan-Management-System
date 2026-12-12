package com.goldloan.dao;

import com.goldloan.model.Customer;
import com.goldloan.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Customer> findAll(String search) throws SQLException {
        List<Customer> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT c.*, " +
            "  (SELECT COUNT(*) FROM loans l WHERE l.customer_id = c.customer_id AND l.status IN ('PENDING','APPROVED','ACTIVE')) AS active_loan_count " +
            "FROM customers c "
        );

        boolean hasSearch = search != null && !search.trim().isEmpty();
        if (hasSearch) {
            sql.append("WHERE CAST(c.customer_id AS CHAR) = ? OR c.customer_code LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ? ");
        }
        sql.append("ORDER BY c.customer_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasSearch) {
                String term = search.trim();
                String pattern = "%" + term + "%";
                ps.setString(1, term);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Customer> findByDateRange(Date from, Date to, String search) throws SQLException {
        List<Customer> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT c.*, " +
            "  (SELECT COUNT(*) FROM loans l WHERE l.customer_id = c.customer_id AND l.status IN ('PENDING','APPROVED','ACTIVE')) AS active_loan_count " +
            "FROM customers c WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (from != null) {
            sql.append("AND c.registration_date >= ? ");
            params.add(from);
        }
        if (to != null) {
            sql.append("AND c.registration_date <= ? ");
            params.add(to);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (c.customer_code LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ?) ");
            String p = "%" + search.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY c.registration_date DESC, c.customer_id DESC");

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

    public Customer findById(int customerId) throws SQLException {
        String sql = "SELECT c.*, " +
                     "  (SELECT COUNT(*) FROM loans l WHERE l.customer_id = c.customer_id AND l.status IN ('PENDING','APPROVED','ACTIVE')) AS active_loan_count " +
                     "FROM customers c WHERE c.customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByPhone(String phone, Integer excludeCustomerId) throws SQLException {
        String sql = excludeCustomerId == null
            ? "SELECT 1 FROM customers WHERE phone = ? LIMIT 1"
            : "SELECT 1 FROM customers WHERE phone = ? AND customer_id <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByEmail(String email, Integer excludeCustomerId) throws SQLException {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = excludeCustomerId == null
            ? "SELECT 1 FROM customers WHERE email = ? LIMIT 1"
            : "SELECT 1 FROM customers WHERE email = ? AND customer_id <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasRelatedRecords(int customerId) throws SQLException {
        String sql = "SELECT " +
                     " (SELECT COUNT(*) FROM gold_details WHERE customer_id = ?) + " +
                     " (SELECT COUNT(*) FROM loans WHERE customer_id = ?) + " +
                     " (SELECT COUNT(*) FROM repayments WHERE customer_id = ?) AS total_refs";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, customerId);
            ps.setInt(3, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_refs") > 0;
                }
            }
        }
        return false;
    }

    public String generateNextCustomerCode(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(customer_id), 0) + 1001 AS next_num FROM customers";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return "CUST-" + rs.getInt("next_num");
            }
        }
        return "CUST-1001";
    }

    public int insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (customer_code, full_name, date_of_birth, gender, phone, email, address, id_proof_type, id_proof_ref, registration_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            String code = generateNextCustomerCode(conn);
            customer.setCustomerCode(code);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, code);
                ps.setString(2, customer.getFullName());
                ps.setDate(3, customer.getDateOfBirth());
                ps.setString(4, customer.getGender());
                ps.setString(5, customer.getPhone());
                ps.setString(6, customer.getEmail());
                ps.setString(7, customer.getAddress());
                ps.setString(8, customer.getIdProofType());
                ps.setString(9, customer.getIdProofRef());
                ps.setDate(10, customer.getRegistrationDate());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        customer.setCustomerId(id);
                        return id;
                    }
                }
            }
        }
        return 0;
    }

    public boolean update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET full_name = ?, date_of_birth = ?, gender = ?, phone = ?, email = ?, " +
                     "address = ?, id_proof_type = ?, id_proof_ref = ? WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setDate(2, customer.getDateOfBirth());
            ps.setString(3, customer.getGender());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getEmail());
            ps.setString(6, customer.getAddress());
            ps.setString(7, customer.getIdProofType());
            ps.setString(8, customer.getIdProofRef());
            ps.setInt(9, customer.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int customerId) throws SQLException {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setCustomerCode(rs.getString("customer_code"));
        c.setFullName(rs.getString("full_name"));
        c.setDateOfBirth(rs.getDate("date_of_birth"));
        c.setGender(rs.getString("gender"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        c.setIdProofType(rs.getString("id_proof_type"));
        c.setIdProofRef(rs.getString("id_proof_ref"));
        c.setRegistrationDate(rs.getDate("registration_date"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        try {
            c.setActiveLoanCount(rs.getInt("active_loan_count"));
        } catch (SQLException ignored) {
        }
        return c;
    }
}
